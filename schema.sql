-- 单词背诵打卡管理系统 数据库脚本（MySQL 9.7）
CREATE DATABASE IF NOT EXISTS vocab_checkin
    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE vocab_checkin;

DROP TABLE IF EXISTS words;
CREATE TABLE words (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '单词编号，自增主键',
    english VARCHAR(100) NOT NULL UNIQUE COMMENT '英文单词，唯一约束防重复',
    chinese VARCHAR(255) NOT NULL COMMENT '中文释义',
    mastered TINYINT(1) NOT NULL DEFAULT 0 COMMENT '掌握状态：0 未掌握，1 已掌握',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '录入时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 初始示例数据（可选）
INSERT INTO words(english, chinese, mastered) VALUES
    ('apple', '苹果', 1),
    ('banana', '香蕉', 0),
    ('orange', '橙子', 1),
    ('water', '水', 0),
    ('book', '书', 0);
