CREATE TABLE `foot_print` (
                              `id`            BIGINT UNSIGNED NOT NULL COMMENT '主键id（雪花算法）',
                              `couple_id`     BIGINT UNSIGNED NOT NULL COMMENT '情侣关系id',
                              `site_name`     VARCHAR(255)    NOT NULL COMMENT '地点名称',
                              `address`       VARCHAR(512)    DEFAULT NULL COMMENT '详细地址',
                              `longitude`     DECIMAL(10, 7)  DEFAULT NULL COMMENT '经度',
                              `latitude`      DECIMAL(10, 7)  DEFAULT NULL COMMENT '纬度',
                              `province_name` VARCHAR(64)     DEFAULT NULL COMMENT '省份',
                              `city_name`     VARCHAR(64)     DEFAULT NULL COMMENT '城市',
                              `visit_time`    DATETIME        DEFAULT NULL COMMENT '到访日期',
                              `image_id`      BIGINT          DEFAULT NULL COMMENT '图片id',
                              `client_req_id` VARCHAR(64)     DEFAULT NULL COMMENT '幂等请求code',
                              `worker_id`     VARCHAR(64)     DEFAULT NULL COMMENT '应用实例id',
                              `sha256`        CHAR(64)        DEFAULT NULL COMMENT 'sha256检测内容一致',
                              `version_id`    INT UNSIGNED    NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
                              `create_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                              `update_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                              PRIMARY KEY (`id`),
                              UNIQUE KEY `uk_couple_client_req` (`couple_id`, `client_req_id`),
                              KEY `idx_couple_id_visit_time` (`couple_id`, `visit_time`),
                              KEY `idx_sha256` (`sha256`),
                              KEY `idx_image_id` (`image_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT ='恋爱足迹地点';
