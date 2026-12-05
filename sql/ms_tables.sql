-- ============================================================
-- my-study 微服务学习项目 · 学习专用表（test 库版本）
--
-- 设计原则：一个服务只拥有自己的表，两个服务不共享表。
--   ms-user 服务  -> ms_user   （只它自己读写）
--   ms-order 服务 -> ms_order  （只它自己读写，表里只存 user_id，不冗余用户名）
-- 订单要显示用户名时，由 order 服务通过 Feign 调用 user 服务获取，
-- 而不是直接 join ms_user —— 这就是"数据库随服务拆分"。
--
-- 执行方式：mysql -h<地址> -uroot -p < sql/ms_tables.sql
-- 说明：脚本自己建 test 库并 USE 它，不需要先手工建库。
-- ============================================================

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS `test`
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE `test`;

-- ----------------------------
-- 用户表（归 ms-user 服务所有）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `ms_user` (
    `id`         int          NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username`   varchar(64)  NOT NULL COMMENT '登录名',
    `password`   varchar(255) NOT NULL COMMENT '密码（BCrypt 哈希，不存明文）',
    `nickname`   varchar(64)  NOT NULL DEFAULT '' COMMENT '昵称',
    `email`      varchar(128) NOT NULL DEFAULT '' COMMENT '邮箱',
    `enabled`    tinyint(1)   NOT NULL DEFAULT 1 COMMENT '是否启用：1 是 0 否',
    `deleted`    tinyint(1)   NOT NULL DEFAULT 0 COMMENT '逻辑删除：1 已删 0 正常',
    `created_at` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户表（ms-user 服务）';

-- ----------------------------
-- 订单表（归 ms-order 服务所有）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `ms_order` (
    `id`            int          NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    `order_no`      varchar(32)  NOT NULL COMMENT '订单编号（对外展示用）',
    `user_id`       int          NOT NULL COMMENT '下单用户ID（只存ID，用户名通过 user 服务获取）',
    `product_name`  varchar(128) NOT NULL COMMENT '商品名',
    `amount`        decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '订单金额',
    `status`        tinyint      NOT NULL DEFAULT 0 COMMENT '状态：0 待支付 1 已支付 2 已取消',
    `deleted`       tinyint(1)   NOT NULL DEFAULT 0 COMMENT '逻辑删除：1 已删 0 正常',
    `created_at`    datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`    datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '订单表（ms-order 服务）';

-- ----------------------------
-- 初始数据：一个测试账号
-- 密码是 "123456" 的 BCrypt 哈希，登录接口用它验证
-- ----------------------------
INSERT INTO `ms_user` (`id`, `username`, `password`, `nickname`, `email`)
VALUES (1, 'admin', '$2a$10$iDonVYYQ90eq6oi0jpeZbeGe8m1c35zd.a3XaN0VhQ2H2dc1LxNZu', '管理员', 'admin@example.com')
ON DUPLICATE KEY UPDATE `nickname` = VALUES(`nickname`);
