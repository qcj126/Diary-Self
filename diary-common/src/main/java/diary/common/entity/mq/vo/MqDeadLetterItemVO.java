package diary.common.entity.mq.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** 管理员查询到的一条 Outbox DEAD 或 Broker DLQ 记录。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MqDeadLetterItemVO {
    /** 来源：OUTBOX_DEAD 或 BROKER_DLQ。 */
    private String source;
    /** 来源表主键。 */
    private Long id;
    /** 原业务消费组；Outbox DEAD 没有该值。 */
    private String consumerGroup;
    /** 原业务 Topic。 */
    private String topic;
    /** 原业务 Tag。 */
    private String tag;
    /** Broker 消息 ID。 */
    private String messageId;
    /** 业务检索 Key。 */
    private String messageKey;
    /** 业务事件类型。 */
    private String eventType;
    /** 原始消息体。 */
    private String payload;
    /** DEAD、PENDING、REPLAYING 或 REPLAYED。 */
    private String status;
    /** Outbox 重试次数或 DLQ 投递次数。 */
    private Integer attemptCount;
    /** 最近一次失败原因。 */
    private String lastError;
    /** 记录创建时间。 */
    private LocalDateTime createTime;
    /** 最近更新时间。 */
    private LocalDateTime updateTime;
    /** DLQ 人工重放成功时间。 */
    private LocalDateTime replayTime;
}
