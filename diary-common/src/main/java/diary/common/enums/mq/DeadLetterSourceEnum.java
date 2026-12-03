package diary.common.enums.mq;

/** 死信来源，用于区分生产侧发送耗尽与消费侧重试耗尽。 */
public enum DeadLetterSourceEnum {
    /** Outbox 多次发送仍未到达 Broker。 */
    OUTBOX_DEAD,
    /** 消息到达 Broker 后消费重试耗尽。 */
    BROKER_DLQ
}
