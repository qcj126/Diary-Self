-- 上线前先确认同一用户、同一 sha256 没有因旧 type 维度产生重复数据；有重复时先合并 image_id。
SELECT user_id, sha256, COUNT(*) AS duplicate_count
FROM image
WHERE sha256 IS NOT NULL
GROUP BY user_id, sha256
HAVING COUNT(*) > 1;

ALTER TABLE image
    DROP INDEX uk_image_user_type_sha256,
    DROP COLUMN type,
    ADD UNIQUE KEY uk_image_user_sha256 (user_id, sha256);

ALTER TABLE thumbnail
    DROP COLUMN type;

CREATE TABLE image_reference
(
    id                 BIGINT UNSIGNED NOT NULL COMMENT '主键（雪花算法）',
    user_id            BIGINT UNSIGNED NOT NULL COMMENT '图片所属用户',
    image_id           BIGINT UNSIGNED NOT NULL COMMENT '原图ID',
    business_type      VARCHAR(32) NOT NULL COMMENT '业务类型：RECORD/FOOTPRINT',
    business_id        BIGINT UNSIGNED NOT NULL COMMENT '业务主键',
    usage_type         VARCHAR(32) NOT NULL COMMENT '引用用途：COVER/CONTENT',
    cover_business_key VARCHAR(100)
        GENERATED ALWAYS AS (
            CASE WHEN usage_type = 'COVER'
                THEN CONCAT(business_type, ':', business_id)
                ELSE NULL END
            ) STORED COMMENT '封面唯一约束辅助列',
    create_time        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_image_business_usage
        (image_id, business_type, business_id, usage_type),
    UNIQUE KEY uk_one_cover_per_business (user_id, cover_business_key),
    KEY idx_reference_business (business_type, business_id),
    KEY idx_reference_image_id (image_id),
    KEY idx_reference_user_id (user_id)
) COMMENT '图片统一业务引用表' CHARSET = utf8mb4;

-- 统一引用表启用后，记录封面不再使用独立关系表。
DROP TABLE IF EXISTS record_thumbnail;
