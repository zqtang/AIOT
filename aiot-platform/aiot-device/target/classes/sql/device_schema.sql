-- AIOT平台设备管理模块数据库脚本
-- 用于创建设备表和设备分组表

-- 创建设备表
CREATE TABLE IF NOT EXISTS `device` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '设备ID',
    `tenant_id` BIGINT NOT NULL DEFAULT 1 COMMENT '租户ID',
    `device_name` VARCHAR(100) NOT NULL COMMENT '设备名称',
    `device_type` VARCHAR(50) NOT NULL COMMENT '设备类型',
    `protocol_type` VARCHAR(20) NOT NULL COMMENT '协议类型：MQTT、HTTP、MODBUS、OPCUA',
    `device_sn` VARCHAR(100) NOT NULL COMMENT '设备序列号',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '设备状态：0-离线，1-在线，2-禁用',
    `group_id` BIGINT DEFAULT NULL COMMENT '设备分组ID',
    `tags` TEXT COMMENT '设备标签，JSON格式',
    `attributes` TEXT COMMENT '设备属性，JSON格式',
    `access_token` VARCHAR(64) DEFAULT NULL COMMENT '设备凭证',
    `last_active_time` DATETIME DEFAULT NULL COMMENT '最后活跃时间',
    `ip_address` VARCHAR(50) DEFAULT NULL COMMENT '设备IP地址',
    `firmware_version` VARCHAR(50) DEFAULT NULL COMMENT '设备固件版本',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '设备描述',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建者',
    `update_by` BIGINT DEFAULT NULL COMMENT '更新者',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标志（0-未删除，1-已删除）',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_device_sn_tenant` (`device_sn`, `tenant_id`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_device_name` (`device_name`),
    KEY `idx_status` (`status`),
    KEY `idx_group_id` (`group_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='设备表';

-- 创建设备分组表
CREATE TABLE IF NOT EXISTS `device_group` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分组ID',
    `tenant_id` BIGINT NOT NULL DEFAULT 1 COMMENT '租户ID',
    `group_name` VARCHAR(50) NOT NULL COMMENT '分组名称',
    `group_code` VARCHAR(50) NOT NULL COMMENT '分组编码',
    `parent_id` BIGINT DEFAULT NULL COMMENT '父分组ID',
    `description` VARCHAR(200) DEFAULT NULL COMMENT '分组描述',
    `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序号',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '分组状态：0-禁用，1-启用',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建者',
    `update_by` BIGINT DEFAULT NULL COMMENT '更新者',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标志（0-未删除，1-已删除）',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_group_code_tenant` (`group_code`, `tenant_id`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_sort_order` (`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='设备分组表';

-- 设备状态变更记录表（用于审计）
CREATE TABLE IF NOT EXISTS `device_status_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `device_id` BIGINT NOT NULL COMMENT '设备ID',
    `old_status` TINYINT DEFAULT NULL COMMENT '原状态',
    `new_status` TINYINT NOT NULL COMMENT '新状态',
    `change_reason` VARCHAR(200) DEFAULT NULL COMMENT '变更原因',
    `operator_id` BIGINT DEFAULT NULL COMMENT '操作人ID',
    `operator_type` VARCHAR(20) DEFAULT NULL COMMENT '操作类型：SYSTEM、MANUAL',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_device_id` (`device_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='设备状态变更记录表';

-- 设备分组关系表（用于多对多关系，如需要）
CREATE TABLE IF NOT EXISTS `device_group_relation` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '关系ID',
    `device_id` BIGINT NOT NULL COMMENT '设备ID',
    `group_id` BIGINT NOT NULL COMMENT '分组ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_device_group` (`device_id`, `group_id`),
    KEY `idx_device_id` (`device_id`),
    KEY `idx_group_id` (`group_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='设备分组关系表';
