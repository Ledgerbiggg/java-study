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
-- 建表语句怎么读：
--   类型后带 NOT NULL = 必填；不带 = 允许为 NULL
--   DEFAULT xxx = 不写这一列时数据库自动填的值
--   COMMENT = 这一列的说明，SHOW CREATE TABLE 时能看到
-- ============================================================

-- 本连接的字符集设为 utf8mb4：这样本文件里的中文（昵称、注释）不会存成乱码
SET NAMES utf8mb4;

-- 建库。IF NOT EXISTS：库已存在就跳过，不会报错，脚本可以反复执行
-- utf8mb4 = 真正完整的 UTF-8（最多 4 字节），能存 emoji；老的 utf8 只支持 3 字节
-- utf8mb4_0900_ai_ci 是 MySQL 8 默认的排序规则：ai 不区分重音、ci 不区分大小写
CREATE DATABASE IF NOT EXISTS `test`
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_0900_ai_ci;

-- 切换到 test 库，后面所有没写库名前缀的表都建在它里面
USE `test`;

-- ----------------------------
-- 用户表（归 ms-user 服务所有）
-- ----------------------------
-- IF NOT EXISTS 同样是"已存在就跳过"
CREATE TABLE IF NOT EXISTS `ms_user` (
    `id`         int          NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    -- AUTO_INCREMENT：自增主键，插入时不写 id，数据库自动从 1 往上加
    `username`   varchar(64)  NOT NULL COMMENT '登录名',
    -- varchar(n)：变长字符串，最多 n 个字符
    `password`   varchar(255) NOT NULL COMMENT '密码（BCrypt 哈希，不存明文）',
    -- 存的是 BCrypt 哈希值（60 个字符，以 $2a$10$ 开头），留 255 是为以后换算法留余地
    `nickname`   varchar(64)  NOT NULL DEFAULT '' COMMENT '昵称',
    `email`      varchar(128) NOT NULL DEFAULT '' COMMENT '邮箱',
    -- NOT NULL + DEFAULT ''：必填，但允许不传，不传时存空串（而不是 NULL，查询时不用判 NULL）
    `enabled`    tinyint(1)   NOT NULL DEFAULT 1 COMMENT '是否启用：1 是 0 否',
    -- tinyint(1)：1 字节整数，习惯上用来表示布尔值（MySQL 没有真正的 boolean 类型）
    `deleted`    tinyint(1)   NOT NULL DEFAULT 0 COMMENT '逻辑删除：1 已删 0 正常',
    -- 逻辑删除：删数据时不真删，只把它改成 1，查询时再过滤掉 deleted = 0
    `created_at` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    -- CURRENT_TIMESTAMP：插入时不写这一列，数据库自动填当前时间
    `updated_at` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    -- ON UPDATE CURRENT_TIMESTAMP：这一行任何一列被更新时，自动刷成当前时间（代码里不用手动改）
    PRIMARY KEY (`id`),
    -- 主键：唯一标识一行，自动建索引，按 id 查询最快
    UNIQUE KEY `uk_username` (`username`)
    -- 唯一索引：username 不允许重复，重复插入直接报错；同时它也是普通索引，按用户名登录时查得快
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户表（ms-user 服务）';
-- ENGINE = InnoDB：MySQL 默认存储引擎，支持事务和行级锁
-- 表级 CHARSET / COLLATE：没单独指定时，表里每一列都用它（和库的保持一致）
-- 最后的 COMMENT 是表注释

-- ----------------------------
-- 订单表（归 ms-order 服务所有）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `ms_order` (
    `id`            int          NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    `order_no`      varchar(32)  NOT NULL COMMENT '订单编号（对外展示用）',
    -- 对外暴露的是订单编号而不是自增 id：自增 id 会泄露业务量，也容易被人按顺序枚举
    `user_id`       int          NOT NULL COMMENT '下单用户ID（只存ID，用户名通过 user 服务获取）',
    -- 相当于逻辑上的外键。故意没写 FOREIGN KEY 约束：微服务下 user / order 可能各用各的库，跨库没法建外键
    `product_name`  varchar(128) NOT NULL COMMENT '商品名',
    `amount`        decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '订单金额',
    -- decimal(10,2)：精确小数，一共 10 位、其中 2 位小数（最大 99999999.99）
    -- 金额不能用 float / double：二进制存不下 0.1 这类小数，加减会出差错；decimal 是按十进制精确存的
    `status`        tinyint      NOT NULL DEFAULT 0 COMMENT '状态：0 待支付 1 已支付 2 已取消',
    -- 状态用数字而不是字符串：省空间、好比较；数字的含义靠注释和代码里的常量/枚举约定
    `deleted`       tinyint(1)   NOT NULL DEFAULT 0 COMMENT '逻辑删除：1 已删 0 正常',
    `created_at`    datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`    datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    -- 唯一索引：订单编号不能重复，按订单号查订单走它
    KEY `idx_user_id` (`user_id`)
    -- 普通索引：一个用户有很多订单，user_id 会大量重复，不能建唯一索引，所以用普通 KEY
    -- "查我的订单"是按 user_id 过滤（WHERE user_id = ?），有索引就不用全表扫描
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '订单表（ms-order 服务）';

-- ----------------------------
-- 初始数据：一个测试账号
-- 密码是 "123456" 的 BCrypt 哈希，登录接口用它验证
-- ----------------------------
-- id 显式写成 1，是为了让测试账号的 id 固定（后面的例子都默认"当前用户 id = 1"）
-- 没有写的列（enabled / deleted / 时间）由各自的 DEFAULT 填充
INSERT INTO `ms_user` (`id`, `username`, `password`, `nickname`, `email`)
VALUES (1, 'admin', '$2a$10$iDonVYYQ90eq6oi0jpeZbeGe8m1c35zd.a3XaN0VhQ2H2dc1LxNZu', '管理员', 'admin@example.com')
-- ON DUPLICATE KEY UPDATE：username 已存在（撞了唯一索引 uk_username）时不报错，
-- 改成执行后面的 UPDATE（只更新 nickname，其余列保持原样）。这样脚本可以重复执行
-- VALUES(`nickname`) = 取本次 INSERT 想要插入的那个 nickname 值
ON DUPLICATE KEY UPDATE `nickname` = VALUES(`nickname`);
