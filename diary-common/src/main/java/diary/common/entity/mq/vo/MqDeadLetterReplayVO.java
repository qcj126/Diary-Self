package diary.common.entity.mq.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 人工重放操作结果。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MqDeadLetterReplayVO {
    /** 来源：OUTBOX_DEAD 或 BROKER_DLQ。 */
    private String source;
    /** 被操作记录主键。 */
    private Long id;
    /** 当前结果状态。 */
    private String status;
    /** 便于管理员理解的结果说明。 */
    private String message;
    /** DLQ 重放产生的新 Broker 消息 ID。 */
    private String replayedMessageId;
}
