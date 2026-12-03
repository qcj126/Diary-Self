-- 仅当旧版 mq_dead_letter_record 已经创建时执行；新部署直接执行 mq_dead_letter_record.sql 即可。
ALTER TABLE mq_dead_letter_record
    MODIFY COLUMN status varchar(32) default 'PENDING' not null
        comment '治理状态：PENDING、REPLAYING、REPLAYED',
    ADD COLUMN version_id int default 0 not null comment '双管理员并发操作版本号' AFTER update_time;
