-- 在 diary-ledger 数据库中手动执行，不修改已有业务表。
CREATE TABLE IF NOT EXISTS ledger_tag (
    id VARCHAR(32) NOT NULL COMMENT '分类ID',
    couple_id BIGINT NOT NULL COMMENT '情侣ID，0表示内置分类',
    name VARCHAR(12) NOT NULL COMMENT '分类名称',
    icon VARCHAR(16) NOT NULL COMMENT '分类图标',
    color CHAR(7) NOT NULL COMMENT '分类颜色',
    PRIMARY KEY (id),
    UNIQUE KEY uk_couple_name (couple_id, name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='记账分类';

CREATE TABLE IF NOT EXISTS ledger_bill (
    id BIGINT NOT NULL COMMENT '账单ID',
    couple_id BIGINT NOT NULL COMMENT '情侣ID',
    bill_date DATE NOT NULL COMMENT '记账日期',
    tag_id VARCHAR(32) NOT NULL COMMENT '分类ID',
    title VARCHAR(64) NOT NULL COMMENT '消费事项',
    payer VARCHAR(32) NOT NULL COMMENT '付款人称呼',
    payment VARCHAR(16) NOT NULL COMMENT '支付方式',
    amount DECIMAL(14,2) NOT NULL COMMENT '金额',
    type VARCHAR(7) NOT NULL COMMENT 'expense支出/income收入',
    note VARCHAR(255) NOT NULL DEFAULT '' COMMENT '备注',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_couple_date (couple_id, bill_date, id),
    KEY idx_couple_tag (couple_id, tag_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='共同记账账单，硬删除';

-- 重复执行时保留已存在的分类。
INSERT INTO ledger_tag (id,couple_id,name,icon,color) VALUES
('food',0,'饮食','🍓','#ff7898'),('clothes',0,'衣物','🎀','#c987e8'),
('home',0,'居住','🏠','#ffad6b'),('travel',0,'出行','🚗','#67b9e8'),
('fun',0,'娱乐','🎡','#ff8ebe'),('health',0,'医疗','💊','#65c5a8'),
('study',0,'学习','📚','#8e9aee'),('gift',0,'礼物','🎁','#ef6f83'),
('daily',0,'日用','🧴','#b99178'),('other',0,'其他','✨','#9b91aa')
ON DUPLICATE KEY UPDATE id = ledger_tag.id;
