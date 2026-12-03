package diary.common.enums.mq;

/** Broker 死信归档后的人工治理状态。 */
public enum DeadLetterStatusEnum {
    /** 尚未人工重放。 */
    PENDING,
    /** 已被一名管理员抢占，正在向原 Topic 重新发送。 */
    REPLAYING,
    /** 已成功重新投递到原业务 Topic。 */
    REPLAYED
}
