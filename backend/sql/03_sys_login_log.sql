-- 登录日志表
CREATE TABLE `sys_login_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID',
    `phone` VARCHAR(16) DEFAULT NULL COMMENT '手机号',
    `login_type` TINYINT NOT NULL COMMENT '登录类型：1-微信 2-密码',
    `ip` VARCHAR(64) DEFAULT NULL COMMENT 'IP地址',
    `user_agent` VARCHAR(255) DEFAULT NULL COMMENT 'UserAgent',
    `status` TINYINT DEFAULT 1 COMMENT '登录状态：0-失败 1-成功',
    `fail_reason` VARCHAR(128) DEFAULT NULL COMMENT '失败原因',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_phone_time` (`phone`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录日志表';
