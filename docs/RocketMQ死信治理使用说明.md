# RocketMQ 死信治理使用说明

## 1. 这套功能解决什么问题

项目里有两种看起来都叫“死信”的失败，它们发生的位置不同：

| 类型 | 发生位置 | 数据保存位置 | 常见原因 |
| --- | --- | --- | --- |
| `OUTBOX_DEAD` | 消息还没有成功发送到 RocketMQ | `file_mq_outbox` 或 `mq_outbox` | Broker 不可用、网络故障、发送超时 |
| `BROKER_DLQ` | 消息已到 Broker，但消费者反复处理失败 | `mq_dead_letter_record` | OSS、Redis、数据库或 AI 服务长期不可用 |

如果不区分这两类问题，排查时很容易找错方向。例如 `OUTBOX_DEAD` 应先检查发送链路，`BROKER_DLQ` 应先检查消费业务。

## 2. 当前治理范围

共治理三个原业务消费组：

| 模块 | 原消费组 | 原 Topic | Tag |
| --- | --- | --- | --- |
| diary-file | `diary-file-image-ready-consumer` | `diary-file-event` | `IMAGE_UPLOADED` |
| diary-file | `diary-file-image-cleanup-consumer` | `diary-file-event` | `IMAGE_DELETED` |
| diary-AI | `diary-ai-task-workers` | `diary-ai-task` | `NUTRIENT_ANALYSE`、`SENTIMENT_ANALYSIS` |

每个原消费组对应一个 Broker DLQ。归档消费者只负责把 DLQ 内容保存到数据库，不重新执行业务。

## 3. 消息大致流转流程

### 3.1 正常流程和两种死信

```mermaid
flowchart LR
    A[业务事务写数据] --> B[写入Outbox]
    B --> C[Outbox Publisher发送]
    C -->|多次发送失败| D[Outbox状态DEAD]
    C -->|发送成功| E[RocketMQ Broker]
    E --> F[业务Consumer处理]
    F -->|成功| G[ACK结束]
    F -->|临时失败| H[RocketMQ有限重试]
    H -->|后来成功| G
    H -->|重试耗尽| I[Broker DLQ]
    I --> J[DLQ归档Consumer]
    J --> K[mq_dead_letter_record PENDING]
```

### 3.2 人工重放 OUTBOX_DEAD

```text
管理员查询 OUTBOX_DEAD
  → 确认 RocketMQ 已恢复
  → 点击重放
  → 数据库原子地把 DEAD 改成 RETRY_WAIT
  → 现有 Outbox Publisher 再次发送
  → 成功后变成 SENT
```

这种重放不会在 HTTP 请求线程中直接发送 RocketMQ，而是继续复用项目原有的 Outbox 可靠投递流程。

### 3.3 人工重放 BROKER_DLQ

```text
管理员查询 BROKER_DLQ/PENDING
  → 确认消费端故障已修复
  → 点击重放
  → PENDING 原子变成 REPLAYING
  → 使用原 Topic、Tag、Key、payload 重新发送
  → 成功后变成 REPLAYED，并记录新的 messageId
  → 失败则恢复成 PENDING，保留 lastError
```

## 4. 两位管理员同时操作时会怎样

系统不使用 Redis 分布式锁，而是使用数据库条件更新和 `version_id`：

```sql
UPDATE mq_dead_letter_record
SET status = 'REPLAYING', version_id = version_id + 1
WHERE id = ? AND status = 'PENDING' AND version_id = ?;
```

两位管理员同时点击同一条记录时，只有一个请求能更新成功。另一个请求会收到 HTTP `409 Conflict`，提示刷新列表。这个设计足够覆盖当前两位管理员的治理场景，也不会引入额外中间件。

## 5. 上线前必须完成的配置

### 5.1 执行数据库脚本

新部署分别执行：

- `diary-file/src/main/resources/sql/mq_dead_letter_record.sql`
- `diary-AI/src/main/resources/sql/mq_dead_letter_record.sql`

如果已经执行过不含 `version_id` 的旧脚本，再执行对应模块的：

- `mq_dead_letter_record_v2_two_admin.sql`

如果 diary-file 和 diary-AI 共用同一个数据库 Schema，建表脚本只执行一次；如果使用不同 Schema，则分别执行。

### 5.2 配置原消费组的最大重试次数

RocketMQ 5 的 PushConsumer 最大重试次数属于 Consumer Group 元数据，不是 `@RocketMQMessageListener` 注解参数。请在 RocketMQ Dashboard 或管理工具中为三个原业务消费组设置有限重试次数。

当前一般业务量建议从 `3` 次重试开始：首次投递加三次重试，总共最多处理四次。若 OSS 或模型服务经常需要更长恢复时间，再结合监控调整，不建议直接设置很大的次数。

同时需要在 RocketMQ 中创建三个归档消费组，并确保三个 `%DLQ%...` Topic 已存在。RocketMQ 5 新消费组默认从创建时的最新位置开始消费；如果上线前已经有历史 DLQ，请在 Dashboard 中把归档消费组的消费位点重置到需要补录的时间，再启动归档消费者。

### 5.3 Nacos 可选配置

如果生产环境仍使用默认消费组名称，不配置也能工作。修改过消费组名称时，必须同步修改对应 DLQ Topic：

```yaml
diary:
  file:
    dead-letter:
      image-ready-topic: "%DLQ%diary-file-image-ready-consumer"
      image-ready-archive-group: diary-file-image-ready-dlq-archive
      image-cleanup-topic: "%DLQ%diary-file-image-cleanup-consumer"
      image-cleanup-archive-group: diary-file-image-cleanup-dlq-archive
      metrics-interval-ms: 15000

  ai:
    dead-letter:
      task-topic: "%DLQ%diary-ai-task-workers"
      task-archive-group: diary-ai-task-dlq-archive
      metrics-interval-ms: 15000
```

DLQ Topic 中的消费组名称必须和原业务消费者实际使用的 Consumer Group 完全一致。

### 5.4 管理员权限

网关已把以下路径加入 `admin` 角色校验：

- `/file/sys/mq/dead-letters/**`
- `/ai/sys/mq/dead-letters/**`

两个管理员账号都应具有 `admin` 角色。下游服务还会读取网关注入的 `X-Auth-User-Id`，把管理员 ID 写入重放日志。

## 6. 查询和重放接口

### 6.1 查询 file 死信

```http
GET /file/sys/mq/dead-letters?source=BROKER_DLQ&status=PENDING&pageNum=0&pageSize=20
```

### 6.2 查询 AI 死信

```http
GET /ai/sys/mq/dead-letters?source=OUTBOX_DEAD&pageNum=0&pageSize=20
```

查询参数：

| 参数 | 可选值 | 说明 |
| --- | --- | --- |
| `source` | `OUTBOX_DEAD`、`BROKER_DLQ` | 默认 `BROKER_DLQ` |
| `status` | `PENDING`、`REPLAYING`、`REPLAYED` | 只对 `BROKER_DLQ` 生效；不传表示全部 |
| `pageNum` | 大于等于 0 | 从 0 开始 |
| `pageSize` | 1 到 100 | 默认 20 |

### 6.3 人工重放

```http
POST /file/sys/mq/dead-letters/BROKER_DLQ/123/replay
POST /ai/sys/mq/dead-letters/OUTBOX_DEAD/456/replay
```

重放前先修复根因。不要把“点击重放”当成修复动作，否则消息会再次进入 DLQ。

## 7. 日志怎么看

关键日志都带有可以搜索的业务字段：

| 日志场景 | 重要字段 |
| --- | --- |
| DLQ 首次归档 | `consumerGroup`、`originalTopic`、`tag`、`messageId`、`deliveryAttempt` |
| 重复归档 | `consumerGroup`、`messageId` |
| 管理员开始重放 | `deadLetterId`、`originalMessageId`、`operatorId` |
| 重放成功 | `deadLetterId`、`replayedMessageId`、`operatorId` |
| 重放失败 | `deadLetterId`、`operatorId`、异常堆栈 |
| Outbox 恢复 | `outboxId`、`eventId`、AI 场景下的 `taskId`、`operatorId` |

看到告警后，建议先用 `messageId` 或 `eventId` 串联查询生产者、消费者和治理日志。

## 8. 监控与告警

新增指标：

| Prometheus 指标 | 含义 |
| --- | --- |
| `diary_file_mq_outbox_dead_count` | file Outbox DEAD 数量 |
| `diary_file_mq_dead_letter_pending_count` | file 待处理 DLQ 数量 |
| `diary_ai_outbox_status_count{status="DEAD"}` | AI Outbox DEAD 数量 |
| `diary_ai_mq_dead_letter_pending_count` | AI 待处理 DLQ 数量 |

可直接加载 `docs/monitoring/rocketmq-dead-letter-alerts.yml` 到 Prometheus。当前规则在数量持续 1 分钟大于 0 时告警，适合本项目的小流量和人工治理方式。

## 9. 日常治理步骤

1. 收到 DEAD 或 DLQ 告警。
2. 查询对应模块和来源。
3. 根据 `lastError`、`messageId`、日志确认失败原因。
4. 修复 RocketMQ、OSS、Redis、数据库或模型服务故障。
5. 只选择一条消息试重放。
6. 确认业务状态正确后，再处理剩余消息。
7. 查看 PENDING 或 DEAD 指标是否回到 0。

## 10. 当前刻意没有做的复杂能力

- 没有批量重放，避免一次错误操作放大故障。
- 没有审批流；当前只有两位管理员，没有必要增加工单系统。
- 没有自动重放；必须先由管理员确认根因已修复。
- 没有 Redis 分布式锁；数据库原子抢占已经足够。

这些能力只有在死信量明显增加、管理员人数增加或出现审计要求时才值得补充。

## 11. 验证命令

```powershell
mvn -pl diary-file,diary-AI -am test
mvn test
```

测试覆盖 Mapper XML 完整性、状态模型、两个管理员争抢同一记录，以及 DLQ 使用原消息内容重新发送。

## 12. 官方参考

- [Apache RocketMQ：消费重试与 DLQ](https://rocketmq.apache.org/docs/featureBehavior/10consumerretrypolicy/)
- [Apache RocketMQ：Consumer Group](https://rocketmq.apache.org/docs/domainModel/08consumergroup/)
- [Apache RocketMQ：消费位点管理](https://rocketmq.apache.org/docs/featureBehavior/09consumerprogress/)
