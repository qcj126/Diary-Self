CREATE TABLE record
(
    id            BIGINT UNSIGNED NOT NULL COMMENT '主键（雪花算法生成）',
    couple_id     BIGINT UNSIGNED NOT NULL COMMENT '情侣ID',
    worker_id     VARCHAR(64)     NOT NULL COMMENT '处理实例/worker标识',
    client_req_id VARCHAR(64)     NOT NULL COMMENT '客户端请求ID，与couple_id构成唯一键',
    address       VARCHAR(255)    NULL COMMENT '地址',
    city_name     VARCHAR(128)    NULL COMMENT '城市名称',
    description   TEXT            NULL COMMENT '描述',
    mood_index    INT             NULL COMMENT '心情索引',
    event_time    DATETIME        NULL COMMENT '事件时间',
    sha256        CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NULL COMMENT '业务内容SHA-256(hex)，用于幂等比对',
    version_id    INT UNSIGNED DEFAULT 0 NOT NULL COMMENT '乐观锁版本号',
    create_time   DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    update_time   DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP NOT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    CONSTRAINT uk_record_client_req_couple UNIQUE (client_req_id, couple_id)
)
    COMMENT '记录表' CHARSET = utf8mb4;

CREATE INDEX idx_record_couple_id ON record (couple_id);


CREATE TABLE record_image
(
    id          BIGINT UNSIGNED NOT NULL COMMENT '主键（雪花算法生成）',
    couple_id   BIGINT UNSIGNED NOT NULL COMMENT '情侣ID',
    record_id   BIGINT UNSIGNED NOT NULL COMMENT '记录ID',
    image_id    BIGINT UNSIGNED NOT NULL COMMENT '图片ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP NOT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    CONSTRAINT uk_record_image_record_image UNIQUE (record_id, image_id)
)
    COMMENT '记录与图片关联表' CHARSET = utf8mb4;

CREATE INDEX idx_record_image_record_id ON record_image (record_id);
CREATE INDEX idx_record_image_image_id ON record_image (image_id);
