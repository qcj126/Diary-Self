-- 在 diary-file 使用的数据库中执行。
-- 仅归档 Broker DLQ；生产侧发送耗尽仍以 file_mq_outbox.status = 'DEAD' 为准。
create table mq_dead_letter_record
(
    id                  bigint auto_increment comment '死信归档记录主键'
        primary key,
    consumer_group      varchar(128)                       not null comment '产生死信的原业务消费组',
    original_topic      varchar(128)                       not null comment '原业务 Topic',
    original_tag        varchar(64)                        null comment '原业务 Tag',
    message_id          varchar(128)                       not null comment 'RocketMQ 消息 ID',
    message_key         varchar(128)                       null comment '业务检索 Key',
    payload             longtext                           not null comment '原始消息体文本，重放时直接使用',
    properties_json     longtext                           null comment '原始消息属性 JSON',
    delivery_attempt    int                                not null comment 'RocketMQ 记录的投递次数',
    status              varchar(32) default 'PENDING'      not null comment '治理状态：PENDING、REPLAYING、REPLAYED',
    replayed_message_id varchar(128)                       null comment '人工重放后返回的新消息 ID',
    last_error          varchar(500)                       null comment '最近一次人工重放失败原因',
    replay_time         datetime                           null comment '人工重放成功时间',
    create_time         datetime    default CURRENT_TIMESTAMP not null comment '死信归档时间',
    update_time         datetime    default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '最近更新时间',
    version_id          int         default 0                not null comment '双管理员并发操作版本号',
    constraint uk_mq_dead_letter_group_message
        unique (consumer_group, message_id)
)
    comment 'diary-file RocketMQ Broker 死信归档' charset = utf8mb4;

create index idx_mq_dead_letter_status_time
    on mq_dead_letter_record (status, create_time, id);
