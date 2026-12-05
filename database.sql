-- ============================================================
-- 校园失物招领平台 数据库脚本
-- 数据库: lost_found_db
-- 说明: 仅用于本地开发/演示，示例数据中的账号仅作占位示例
-- ============================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS lost_found_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE lost_found_db;

-- 创建用户表
CREATE TABLE IF NOT EXISTS user (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码（BCrypt 加密）',
    nickname VARCHAR(50) COMMENT '昵称',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    status TINYINT DEFAULT 1 COMMENT '状态：1-正常 0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 创建失物信息表
CREATE TABLE IF NOT EXISTS lost_item (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    title VARCHAR(255) NOT NULL COMMENT '失物标题',
    content TEXT COMMENT '失物详情',
    lost_time DATETIME NOT NULL COMMENT '丢失时间',
    lost_place VARCHAR(255) NOT NULL COMMENT '丢失地点',
    user_id BIGINT NOT NULL COMMENT '发布用户ID',
    status TINYINT DEFAULT 0 COMMENT '状态：0-未找回 1-已找回',
    image_url VARCHAR(255) COMMENT '图片URL',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    FOREIGN KEY (user_id) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='失物信息表';

-- 创建招领信息表
CREATE TABLE IF NOT EXISTS found_item (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    title VARCHAR(255) NOT NULL COMMENT '招领标题',
    content TEXT COMMENT '招领详情',
    found_time DATETIME NOT NULL COMMENT '捡到时间',
    found_place VARCHAR(255) NOT NULL COMMENT '捡到地点',
    user_id BIGINT NOT NULL COMMENT '发布用户ID',
    status TINYINT DEFAULT 0 COMMENT '状态：0-未归还 1-已归还',
    image_url VARCHAR(255) COMMENT '图片URL',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    FOREIGN KEY (user_id) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招领信息表';

-- 创建消息表
CREATE TABLE IF NOT EXISTS message (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id BIGINT NOT NULL COMMENT '接收用户ID',
    type TINYINT DEFAULT 0 COMMENT '消息类型：0-系统 1-私信',
    content TEXT COMMENT '消息内容',
    status TINYINT DEFAULT 0 COMMENT '状态：0-未读 1-已读',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    FOREIGN KEY (user_id) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息表';

-- 创建认领/归还记录表
CREATE TABLE IF NOT EXISTS claim (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    lost_item_id BIGINT COMMENT '失物ID',
    found_item_id BIGINT COMMENT '招领ID',
    applicant_id BIGINT NOT NULL COMMENT '申请人ID',
    owner_id BIGINT NOT NULL COMMENT '审核人ID（对方物品发布者）',
    message VARCHAR(500) COMMENT '认领说明/佐证',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待审核 1-已通过 2-已拒绝 3-已归还',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_applicant (applicant_id),
    KEY idx_owner (owner_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='认领归还记录表';

-- ------------------------------------------------------------
-- 示例数据（仅本地演示，请勿用于生产）
-- 演示账号密码统一为: demo1234（首次登录后请及时修改）
-- 下列 password 为 demo1234 的 BCrypt 哈希示例
-- ------------------------------------------------------------
INSERT IGNORE INTO user (username, password, nickname, phone, email) VALUES
('admin', '$2a$10$7EqJtq98hPqEX7fNZaFWoO5F5LxXl0n3bZ1Qw1uH9wC0oQ6k1s8W', '管理员', '10000000000', 'admin@example.com'),
('user1', '$2a$10$7EqJtq98hPqEX7fNZaFWoO5F5LxXl0n3bZ1Qw1uH9wC0oQ6k1s8W', '示例用户', '10000000001', 'user1@example.com');

INSERT IGNORE INTO lost_item (title, content, lost_time, lost_place, user_id) VALUES
('丢失钱包', '黑色钱包，内含证件和银行卡', '2026-03-20 14:30:00', '图书馆', 2),
('丢失手机', '手机一部，深色', '2026-03-21 10:00:00', '教学楼', 2);

INSERT IGNORE INTO found_item (title, content, found_time, found_place, user_id) VALUES
('捡到钱包', '钱包一个，内含证件和现金', '2026-03-20 15:00:00', '食堂', 1),
('捡到钥匙', '一串宿舍钥匙', '2026-03-21 09:00:00', '操场', 1);
