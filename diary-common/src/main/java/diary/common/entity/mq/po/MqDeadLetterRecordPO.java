package diary.common.entity.mq.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** RocketMQ Broker 死信的本地归档记录。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MqDeadLetterRecordPO {
    /** 死信归档记录主键。 */
    private Long id;

    /** 产生该死信的原业务消费组。 */
    private String consumerGroup;

    /** 消息进入死信前所属的业务 Topic。 */
    private String originalTopic;

    /** 原业务 Tag，可为空。 */
    private String originalTag;

    /** RocketMQ 消息 ID。 */
    private String messageId;

    /** 业务检索 Key，可为空。 */
    private String messageKey;

    /** 原始消息体文本，重放时直接使用，不重新组装。 */
    private String payload;

    /** 原始消息属性 JSON，可为空。 */
    private String propertiesJson;

    /** RocketMQ 记录的投递次数。 */
    private Integer deliveryAttempt;

    /** 人工治理状态：PENDING 或 REPLAYED。 */
    private String status;

    /** 人工重放后 RocketMQ 返回的新消息 ID。 */
    private String replayedMessageId;

    /** 最近一次人工重放失败原因。 */
    private String lastError;

    /** 人工重放成功时间。 */
    private LocalDateTime replayTime;

    /** 死信被本服务归档的时间。 */
    private LocalDateTime createTime;

    /** 记录最近更新时间。 */
    private LocalDateTime updateTime;

    /** 状态更新版本号，供两个管理员并发操作时做乐观控制。 */
    private Integer versionId;
}
