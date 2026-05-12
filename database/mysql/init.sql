-- ================================================
-- AIOT物联网平台数据库初始化脚本
-- 数据库版本: MySQL 8.0
-- 创建时间: 2024年
-- 描述: AIOT平台核心数据库表结构
-- ================================================

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS aiot_platform
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE aiot_platform;

-- ================================================
-- 1. 租户表 (tenant)
-- 描述: 存储租户信息，支持多租户数据隔离
-- ================================================
DROP TABLE IF EXISTS tenant;
CREATE TABLE tenant (
    id              BIGINT          NOT NULL    COMMENT '租户ID - 主键',
    tenant_code     VARCHAR(50)     NOT NULL    COMMENT '租户编码 - 唯一标识',
    tenant_name     VARCHAR(100)    NOT NULL    COMMENT '租户名称',
    contact_name    VARCHAR(50)                 COMMENT '联系人姓名',
    contact_phone   VARCHAR(20)                 COMMENT '联系人电话',
    contact_email   VARCHAR(100)                COMMENT '联系人邮箱',
    status          TINYINT          NOT NULL    DEFAULT 1 COMMENT '租户状态 - 0:禁用 1:启用',
    expire_time     DATETIME                    COMMENT '到期时间',
    max_devices     INT             NOT NULL    DEFAULT 100 COMMENT '最大设备数量',
    max_users       INT             NOT NULL    DEFAULT 50 COMMENT '最大用户数量',
    package_type    VARCHAR(20)                 COMMENT '套餐类型 - free/pro/enterprise',
    create_time     DATETIME        NOT NULL    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME        NOT NULL    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT          NOT NULL    DEFAULT 0 COMMENT '逻辑删除 - 0:未删除 1:已删除',
    remark          VARCHAR(500)                COMMENT '备注信息',
    PRIMARY KEY (id),
    UNIQUE KEY uk_tenant_code (tenant_code),
    KEY idx_status (status),
    KEY idx_expire_time (expire_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='租户表';

-- ================================================
-- 2. 用户表 (sys_user)
-- 描述: 存储系统用户信息，包括管理员和普通用户
-- ================================================
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id              BIGINT          NOT NULL    COMMENT '用户ID - 主键',
    tenant_id       BIGINT          NOT NULL    COMMENT '租户ID - 外键',
    username        VARCHAR(50)     NOT NULL    COMMENT '用户名 - 登录账号',
    password        VARCHAR(200)    NOT NULL    COMMENT '密码 - 加密存储',
    real_name       VARCHAR(50)                 COMMENT '真实姓名',
    nick_name       VARCHAR(50)                 COMMENT '昵称',
    email           VARCHAR(100)                COMMENT '电子邮箱',
    phone          VARCHAR(20)                 COMMENT '手机号码',
    avatar          VARCHAR(255)                COMMENT '头像URL',
    gender          TINYINT          DEFAULT 0 COMMENT '性别 - 0:未知 1:男 2:女',
    status          TINYINT          NOT NULL    DEFAULT 1 COMMENT '用户状态 - 0:禁用 1:启用',
    user_type       TINYINT          NOT NULL    DEFAULT 1 COMMENT '用户类型 - 1:普通用户 2:管理员 3:超级管理员',
    last_login_ip   VARCHAR(50)                 COMMENT '最后登录IP',
    last_login_time DATETIME                    COMMENT '最后登录时间',
    password_expire_time DATETIME               COMMENT '密码过期时间',
    password_error_count INT         DEFAULT 0 COMMENT '密码错误次数',
    lock_time       DATETIME                    COMMENT '账户锁定时间',
    create_time     DATETIME        NOT NULL    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME        NOT NULL    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by       BIGINT                      COMMENT '创建人ID',
    update_by       BIGINT                      COMMENT '更新人ID',
    deleted         TINYINT          NOT NULL    DEFAULT 0 COMMENT '逻辑删除 - 0:未删除 1:已删除',
    remark          VARCHAR(500)                COMMENT '备注信息',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username, tenant_id),
    KEY idx_tenant_id (tenant_id),
    KEY idx_status (status),
    KEY idx_phone (phone),
    KEY idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ================================================
-- 3. 角色表 (sys_role)
-- 描述: 存储系统角色信息
-- ================================================
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id              BIGINT          NOT NULL    COMMENT '角色ID - 主键',
    tenant_id       BIGINT          NOT NULL    COMMENT '租户ID',
    role_code       VARCHAR(50)     NOT NULL    COMMENT '角色编码',
    role_name       VARCHAR(50)     NOT NULL    COMMENT '角色名称',
    role_type       VARCHAR(20)                 COMMENT '角色类型 - system/custom',
    data_scope      TINYINT          NOT NULL    DEFAULT 1 COMMENT '数据范围 - 1:全部 2:本租户 3:本部门 4:仅本人',
    status          TINYINT          NOT NULL    DEFAULT 1 COMMENT '角色状态 - 0:禁用 1:启用',
    sort            INT              DEFAULT 0 COMMENT '显示顺序',
    create_time     DATETIME        NOT NULL    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME        NOT NULL    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT          NOT NULL    DEFAULT 0 COMMENT '逻辑删除',
    remark          VARCHAR(500)                COMMENT '备注信息',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_code (role_code, tenant_id),
    KEY idx_tenant_id (tenant_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- ================================================
-- 4. 用户角色关联表 (sys_user_role)
-- 描述: 用户和角色的多对多关联表
-- ================================================
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    id              BIGINT          NOT NULL    COMMENT '主键ID',
    user_id         BIGINT          NOT NULL    COMMENT '用户ID',
    role_id         BIGINT          NOT NULL    COMMENT '角色ID',
    create_time     DATETIME        NOT NULL    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_role (user_id, role_id),
    KEY idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

-- ================================================
-- 5. 权限表 (sys_permission)
-- 描述: 存储系统权限信息
-- ================================================
DROP TABLE IF EXISTS sys_permission;
CREATE TABLE sys_permission (
    id              BIGINT          NOT NULL    COMMENT '权限ID - 主键',
    parent_id       BIGINT          NOT NULL    DEFAULT 0 COMMENT '父权限ID',
    permission_code VARCHAR(100)    NOT NULL    COMMENT '权限编码',
    permission_name VARCHAR(100)    NOT NULL    COMMENT '权限名称',
    permission_type VARCHAR(20)     NOT NULL    COMMENT '权限类型 - menu/button/data',
    resource_type   VARCHAR(20)                 COMMENT '资源类型 - url/interface/data',
    resource_path   VARCHAR(255)                COMMENT '资源路径',
    status          TINYINT          NOT NULL    DEFAULT 1 COMMENT '状态 - 0:禁用 1:启用',
    sort            INT              DEFAULT 0 COMMENT '显示顺序',
    icon            VARCHAR(100)                COMMENT '菜单图标',
    component       VARCHAR(255)                COMMENT '前端组件路径',
    redirect        VARCHAR(255)                COMMENT '路由重定向',
    is_cache        TINYINT          DEFAULT 0 COMMENT '是否缓存 - 0:否 1:是',
    is_visible      TINYINT          DEFAULT 1 COMMENT '是否显示 - 0:否 1:是',
    create_time     DATETIME        NOT NULL    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME        NOT NULL    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT          NOT NULL    DEFAULT 0 COMMENT '逻辑删除',
    remark          VARCHAR(500)                COMMENT '备注信息',
    PRIMARY KEY (id),
    UNIQUE KEY uk_permission_code (permission_code),
    KEY idx_parent_id (parent_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='权限表';

-- ================================================
-- 6. 角色权限关联表 (sys_role_permission)
-- 描述: 角色和权限的多对多关联表
-- ================================================
DROP TABLE IF EXISTS sys_role_permission;
CREATE TABLE sys_role_permission (
    id              BIGINT          NOT NULL    COMMENT '主键ID',
    role_id         BIGINT          NOT NULL    COMMENT '角色ID',
    permission_id   BIGINT          NOT NULL    COMMENT '权限ID',
    create_time     DATETIME        NOT NULL    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_permission (role_id, permission_id),
    KEY idx_permission_id (permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色权限关联表';

-- ================================================
-- 7. 设备表 (device)
-- 描述: 存储物联网设备信息
-- ================================================
DROP TABLE IF EXISTS device;
CREATE TABLE device (
    id              BIGINT          NOT NULL    COMMENT '设备ID - 主键',
    tenant_id       BIGINT          NOT NULL    COMMENT '租户ID',
    device_code     VARCHAR(100)    NOT NULL    COMMENT '设备编码 - 唯一标识',
    device_name     VARCHAR(100)    NOT NULL    COMMENT '设备名称',
    device_type     VARCHAR(50)     NOT NULL    COMMENT '设备类型 - sensor/actuator/gateway/camera',
    device_model    VARCHAR(100)                COMMENT '设备型号',
    manufacturer    VARCHAR(100)                COMMENT '生产厂商',
    protocol_type   VARCHAR(50)                 COMMENT '协议类型 - mqtt/coap/http/modbus/opcua',
    ip_address      VARCHAR(50)                 COMMENT '设备IP地址',
    mac_address     VARCHAR(100)                COMMENT 'MAC地址',
    firmware_version VARCHAR(50)                COMMENT '固件版本',
    software_version VARCHAR(50)                COMMENT '软件版本',
    device_status   TINYINT          NOT NULL    DEFAULT 0 COMMENT '设备状态 - 0:离线 1:在线 2:休眠 3:故障',
    connection_status TINYINT        NOT NULL    DEFAULT 0 COMMENT '连接状态 - 0:未连接 1:已连接',
    last_online_time DATETIME                    COMMENT '最后在线时间',
    last_offline_time DATETIME                   COMMENT '最后离线时间',
    location        VARCHAR(200)                COMMENT '设备位置',
    latitude        DECIMAL(10,6)                 COMMENT '纬度',
    longitude       DECIMAL(10,6)                 COMMENT '经度',
    group_id        BIGINT                      COMMENT '设备分组ID',
    parent_id       BIGINT                      COMMENT '父设备ID - 用于网关设备',
    is_online       TINYINT          NOT NULL    DEFAULT 0 COMMENT '是否在线 - 0:离线 1:在线',
    heartbeat_interval INT           DEFAULT 60 COMMENT '心跳间隔(秒)',
    data_interval   INT              DEFAULT 60 COMMENT '数据上报间隔(秒)',
    is_enabled      TINYINT          NOT NULL    DEFAULT 1 COMMENT '是否启用 - 0:禁用 1:启用',
    create_time     DATETIME        NOT NULL    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME        NOT NULL    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by       BIGINT                      COMMENT '创建人ID',
    update_by       BIGINT                      COMMENT '更新人ID',
    deleted         TINYINT          NOT NULL    DEFAULT 0 COMMENT '逻辑删除',
    remark          VARCHAR(500)                COMMENT '备注信息',
    PRIMARY KEY (id),
    UNIQUE KEY uk_device_code (device_code, tenant_id),
    KEY idx_tenant_id (tenant_id),
    KEY idx_device_type (device_type),
    KEY idx_device_status (device_status),
    KEY idx_group_id (group_id),
    KEY idx_parent_id (parent_id),
    KEY idx_is_online (is_online),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='设备表';

-- ================================================
-- 8. 设备分组表 (device_group)
-- 描述: 存储设备分组信息，用于设备分类管理
-- ================================================
DROP TABLE IF EXISTS device_group;
CREATE TABLE device_group (
    id              BIGINT          NOT NULL    COMMENT '分组ID - 主键',
    tenant_id       BIGINT          NOT NULL    COMMENT '租户ID',
    parent_id       BIGINT          NOT NULL    DEFAULT 0 COMMENT '父分组ID - 0为顶级',
    group_code      VARCHAR(50)     NOT NULL    COMMENT '分组编码',
    group_name      VARCHAR(100)    NOT NULL    COMMENT '分组名称',
    group_type      VARCHAR(50)                 COMMENT '分组类型 - area/category/custom',
    sort            INT              DEFAULT 0 COMMENT '显示顺序',
    icon            VARCHAR(100)                COMMENT '分组图标',
    status          TINYINT          NOT NULL    DEFAULT 1 COMMENT '状态 - 0:禁用 1:启用',
    device_count    INT              DEFAULT 0 COMMENT '设备数量',
    create_time     DATETIME        NOT NULL    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME        NOT NULL    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT          NOT NULL    DEFAULT 0 COMMENT '逻辑删除',
    remark          VARCHAR(500)                COMMENT '备注信息',
    PRIMARY KEY (id),
    UNIQUE KEY uk_group_code (group_code, tenant_id),
    KEY idx_tenant_id (tenant_id),
    KEY idx_parent_id (parent_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='设备分组表';

-- ================================================
-- 9. 设备标签表 (device_tag)
-- 描述: 存储设备标签信息，用于设备自定义分类
-- ================================================
DROP TABLE IF EXISTS device_tag;
CREATE TABLE device_tag (
    id              BIGINT          NOT NULL    COMMENT '标签ID - 主键',
    tenant_id       BIGINT          NOT NULL    COMMENT '租户ID',
    tag_code        VARCHAR(50)     NOT NULL    COMMENT '标签编码',
    tag_name        VARCHAR(50)     NOT NULL    COMMENT '标签名称',
    tag_color       VARCHAR(20)                 COMMENT '标签颜色',
    sort            INT              DEFAULT 0 COMMENT '显示顺序',
    create_time     DATETIME        NOT NULL    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME        NOT NULL    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT          NOT NULL    DEFAULT 0 COMMENT '逻辑删除',
    remark          VARCHAR(500)                COMMENT '备注信息',
    PRIMARY KEY (id),
    UNIQUE KEY uk_tag_code (tag_code, tenant_id),
    KEY idx_tenant_id (tenant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='设备标签表';

-- ================================================
-- 10. 设备标签关联表 (device_tag_relation)
-- 描述: 设备和标签的多对多关联表
-- ================================================
DROP TABLE IF EXISTS device_tag_relation;
CREATE TABLE device_tag_relation (
    id              BIGINT          NOT NULL    COMMENT '主键ID',
    device_id       BIGINT          NOT NULL    COMMENT '设备ID',
    tag_id          BIGINT          NOT NULL    COMMENT '标签ID',
    create_time     DATETIME        NOT NULL    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_device_tag (device_id, tag_id),
    KEY idx_tag_id (tag_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='设备标签关联表';

-- ================================================
-- 11. 设备属性表 (device_property)
-- 描述: 存储设备属性/遥测数据
-- ================================================
DROP TABLE IF EXISTS device_property;
CREATE TABLE device_property (
    id              BIGINT          NOT NULL    COMMENT '属性ID - 主键',
    tenant_id       BIGINT          NOT NULL    COMMENT '租户ID',
    device_id       BIGINT          NOT NULL    COMMENT '设备ID',
    property_code   VARCHAR(100)    NOT NULL    COMMENT '属性编码',
    property_name   VARCHAR(100)    NOT NULL    COMMENT '属性名称',
    property_type   VARCHAR(50)     NOT NULL    COMMENT '数据类型 - int/float/double/string/boolean/json',
    unit            VARCHAR(20)                 COMMENT '单位',
    min_value       DECIMAL(20,4)                COMMENT '最小值',
    max_value       DECIMAL(20,4)                COMMENT '最大值',
    step           DECIMAL(20,4)                COMMENT '步长',
    default_value   VARCHAR(255)                COMMENT '默认值',
    is_readonly     TINYINT          DEFAULT 1 COMMENT '是否只读 - 0:否 1:是',
    is_required     TINYINT          DEFAULT 0 COMMENT '是否必填 - 0:否 1:是',
    is_history      TINYINT          DEFAULT 1 COMMENT '是否存储历史 - 0:否 1:是',
    is_alarm        TINYINT          DEFAULT 0 COMMENT '是否告警 - 0:否 1:是',
    create_time     DATETIME        NOT NULL    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME        NOT NULL    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT          NOT NULL    DEFAULT 0 COMMENT '逻辑删除',
    remark          VARCHAR(500)                COMMENT '备注信息',
    PRIMARY KEY (id),
    UNIQUE KEY uk_device_property (device_id, property_code),
    KEY idx_tenant_id (tenant_id),
    KEY idx_device_id (device_id),
    KEY idx_property_code (property_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='设备属性表';

-- ================================================
-- 12. 设备数据表 (device_data)
-- 描述: 存储设备上报的数据
-- ================================================
DROP TABLE IF EXISTS device_data;
CREATE TABLE device_data (
    id              BIGINT          NOT NULL    COMMENT '数据ID - 主键',
    tenant_id       BIGINT          NOT NULL    COMMENT '租户ID',
    device_id       BIGINT          NOT NULL    COMMENT '设备ID',
    property_code   VARCHAR(100)    NOT NULL    COMMENT '属性编码',
    property_value  VARCHAR(1000)               COMMENT '属性值',
    data_type       VARCHAR(50)                 COMMENT '数据类型 - telemetry/attribute/event',
    event_type      VARCHAR(50)                 COMMENT '事件类型',
    event_level     VARCHAR(20)                 COMMENT '事件级别 - info/warning/error',
    timestamp       DATETIME        NOT NULL    COMMENT '数据时间戳',
    create_time     DATETIME        NOT NULL    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_tenant_id (tenant_id),
    KEY idx_device_id (device_id),
    KEY idx_property_code (property_code),
    KEY idx_timestamp (timestamp),
    KEY idx_device_timestamp (device_id, timestamp)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='设备数据表';

-- ================================================
-- 13. 告警规则表 (alarm_rule)
-- 描述: 存储告警规则配置
-- ================================================
DROP TABLE IF EXISTS alarm_rule;
CREATE TABLE alarm_rule (
    id              BIGINT          NOT NULL    COMMENT '规则ID - 主键',
    tenant_id       BIGINT          NOT NULL    COMMENT '租户ID',
    rule_code       VARCHAR(100)    NOT NULL    COMMENT '规则编码',
    rule_name       VARCHAR(100)    NOT NULL    COMMENT '规则名称',
    rule_type       VARCHAR(50)     NOT NULL    COMMENT '规则类型 - threshold/change/trend/multi',
    device_type     VARCHAR(50)                 COMMENT '适用设备类型',
    device_ids      VARCHAR(500)                COMMENT '适用设备ID列表',
    property_code   VARCHAR(100)                COMMENT '监测属性编码',
    condition_type  VARCHAR(50)                 COMMENT '条件类型 - gt/lt/eq/between',
    threshold_value VARCHAR(200)                COMMENT '阈值',
    trigger_type    VARCHAR(50)                 COMMENT '触发类型 - once/continual',
    trigger_count   INT              DEFAULT 1 COMMENT '触发次数',
    severity_level  VARCHAR(20)     NOT NULL    COMMENT '严重级别 - info/warning/critical',
    alarm_message   VARCHAR(500)                COMMENT '告警消息模板',
    is_enabled      TINYINT          NOT NULL    DEFAULT 1 COMMENT '是否启用 - 0:禁用 1:启用',
    is_auto_clear   TINYINT          DEFAULT 1 COMMENT '是否自动清除 - 0:否 1:是',
    auto_clear_time  INT              DEFAULT 60 COMMENT '自动清除时间(分钟)',
    notification_enabled TINYINT    DEFAULT 1 COMMENT '是否发送通知 - 0:否 1:是',
    sort            INT              DEFAULT 0 COMMENT '显示顺序',
    create_time     DATETIME        NOT NULL    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME        NOT NULL    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT          NOT NULL    DEFAULT 0 COMMENT '逻辑删除',
    remark          VARCHAR(500)                COMMENT '备注信息',
    PRIMARY KEY (id),
    UNIQUE KEY uk_rule_code (rule_code, tenant_id),
    KEY idx_tenant_id (tenant_id),
    KEY idx_rule_type (rule_type),
    KEY idx_severity_level (severity_level),
    KEY idx_is_enabled (is_enabled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='告警规则表';

-- ================================================
-- 14. 告警记录表 (alarm_record)
-- 描述: 存储触发的告警记录
-- ================================================
DROP TABLE IF EXISTS alarm_record;
CREATE TABLE alarm_record (
    id              BIGINT          NOT NULL    COMMENT '告警ID - 主键',
    tenant_id       BIGINT          NOT NULL    COMMENT '租户ID',
    rule_id         BIGINT          NOT NULL    COMMENT '规则ID',
    rule_name       VARCHAR(100)                COMMENT '规则名称',
    device_id       BIGINT          NOT NULL    COMMENT '设备ID',
    device_name     VARCHAR(100)                COMMENT '设备名称',
    alarm_type      VARCHAR(50)     NOT NULL    COMMENT '告警类型',
    severity_level  VARCHAR(20)     NOT NULL    COMMENT '严重级别',
    alarm_message   VARCHAR(500)    NOT NULL    COMMENT '告警消息',
    trigger_value   VARCHAR(200)                COMMENT '触发值',
    threshold_value VARCHAR(200)                COMMENT '阈值',
    alarm_status    TINYINT          NOT NULL    DEFAULT 0 COMMENT '告警状态 - 0:活跃 1:已确认 2:已处理 3:已清除',
    confirm_user_id BIGINT                      COMMENT '确认人ID',
    confirm_time    DATETIME                    COMMENT '确认时间',
    confirm_remark  VARCHAR(500)                COMMENT '确认备注',
    handle_user_id  BIGINT                      COMMENT '处理人ID',
    handle_time     DATETIME                    COMMENT '处理时间',
    handle_remark   VARCHAR(500)                COMMENT '处理备注',
    alarm_time      DATETIME        NOT NULL    COMMENT '告警发生时间',
    clear_time      DATETIME                    COMMENT '清除时间',
    is_notified     TINYINT          DEFAULT 0 COMMENT '是否已通知 - 0:否 1:是',
    notification_count INT         DEFAULT 0 COMMENT '通知次数',
    create_time     DATETIME        NOT NULL    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME        NOT NULL    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT          NOT NULL    DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_tenant_id (tenant_id),
    KEY idx_rule_id (rule_id),
    KEY idx_device_id (device_id),
    KEY idx_alarm_type (alarm_type),
    KEY idx_severity_level (severity_level),
    KEY idx_alarm_status (alarm_status),
    KEY idx_alarm_time (alarm_time),
    KEY idx_is_notified (is_notified)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='告警记录表';

-- ================================================
-- 15. 规则链表 (rule_chain)
-- 描述: 存储规则链配置，用于场景联动
-- ================================================
DROP TABLE IF EXISTS rule_chain;
CREATE TABLE rule_chain (
    id              BIGINT          NOT NULL    COMMENT '规则链ID - 主键',
    tenant_id       BIGINT          NOT NULL    COMMENT '租户ID',
    chain_code      VARCHAR(100)    NOT NULL    COMMENT '规则链编码',
    chain_name      VARCHAR(100)    NOT NULL    COMMENT '规则链名称',
    chain_type      VARCHAR(50)     NOT NULL    COMMENT '规则链类型 - trigger/action/scene',
    trigger_type    VARCHAR(50)                 COMMENT '触发类型 - schedule/device_data/alarm',
    trigger_config  TEXT                        COMMENT '触发配置JSON',
    condition_config TEXT                       COMMENT '条件配置JSON',
    action_config   TEXT                        COMMENT '动作配置JSON',
    execution_mode  VARCHAR(20)     DEFAULT 'sync' COMMENT '执行模式 - sync/async',
    is_enabled      TINYINT          NOT NULL    DEFAULT 1 COMMENT '是否启用 - 0:禁用 1:启用',
    priority        INT              DEFAULT 0 COMMENT '执行优先级',
    max_execution_time INT           DEFAULT 30 COMMENT '最大执行时间(秒)',
    retry_count     INT              DEFAULT 3 COMMENT '重试次数',
    is_cascade      TINYINT          DEFAULT 0 COMMENT '是否允许级联触发',
    status          TINYINT          DEFAULT 0 COMMENT '运行状态 - 0:停止 1:运行中 2:异常',
    last_execute_time DATETIME                   COMMENT '最后执行时间',
    execute_count   INT              DEFAULT 0 COMMENT '执行次数',
    error_count     INT              DEFAULT 0 COMMENT '错误次数',
    is_visible      TINYINT          DEFAULT 1 COMMENT '是否可见',
    create_time     DATETIME        NOT NULL    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME        NOT NULL    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT          NOT NULL    DEFAULT 0 COMMENT '逻辑删除',
    remark          VARCHAR(500)                COMMENT '备注信息',
    PRIMARY KEY (id),
    UNIQUE KEY uk_chain_code (chain_code, tenant_id),
    KEY idx_tenant_id (tenant_id),
    KEY idx_chain_type (chain_type),
    KEY idx_trigger_type (trigger_type),
    KEY idx_is_enabled (is_enabled),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='规则链表';

-- ================================================
-- 16. 仪表盘表 (dashboard)
-- 描述: 存储仪表盘配置
-- ================================================
DROP TABLE IF EXISTS dashboard;
CREATE TABLE dashboard (
    id              BIGINT          NOT NULL    COMMENT '仪表盘ID - 主键',
    tenant_id       BIGINT          NOT NULL    COMMENT '租户ID',
    dashboard_code  VARCHAR(100)    NOT NULL    COMMENT '仪表盘编码',
    dashboard_name  VARCHAR(100)    NOT NULL    COMMENT '仪表盘名称',
    dashboard_type  VARCHAR(50)     NOT NULL    COMMENT '仪表盘类型 - monitoring/analysis/custom',
    layout_config   TEXT                        COMMENT '布局配置JSON',
    data_source_config TEXT                      COMMENT '数据源配置JSON',
    refresh_interval INT           DEFAULT 30 COMMENT '刷新间隔(秒)',
    is_public       TINYINT          DEFAULT 0 COMMENT '是否公开 - 0:私有 1:公开',
    is_default      TINYINT          DEFAULT 0 COMMENT '是否默认 - 0:否 1:是',
    status          TINYINT          NOT NULL    DEFAULT 1 COMMENT '状态 - 0:禁用 1:启用',
    view_count      INT              DEFAULT 0 COMMENT '浏览次数',
    sort            INT              DEFAULT 0 COMMENT '显示顺序',
    cover_image     VARCHAR(255)                COMMENT '封面图片',
    tags            VARCHAR(200)                COMMENT '标签列表',
    create_time     DATETIME        NOT NULL    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME        NOT NULL    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by       BIGINT                      COMMENT '创建人ID',
    deleted         TINYINT          NOT NULL    DEFAULT 0 COMMENT '逻辑删除',
    remark          VARCHAR(500)                COMMENT '备注信息',
    PRIMARY KEY (id),
    UNIQUE KEY uk_dashboard_code (dashboard_code, tenant_id),
    KEY idx_tenant_id (tenant_id),
    KEY idx_dashboard_type (dashboard_type),
    KEY idx_is_public (is_public),
    KEY idx_is_default (is_default),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='仪表盘表';

-- ================================================
-- 17. 图表配置表 (chart_config)
-- 描述: 存储图表配置信息
-- ================================================
DROP TABLE IF EXISTS chart_config;
CREATE TABLE chart_config (
    id              BIGINT          NOT NULL    COMMENT '图表ID - 主键',
    tenant_id       BIGINT          NOT NULL    COMMENT '租户ID',
    dashboard_id    BIGINT          NOT NULL    COMMENT '仪表盘ID',
    chart_code      VARCHAR(100)    NOT NULL    COMMENT '图表编码',
    chart_name      VARCHAR(100)    NOT NULL    COMMENT '图表名称',
    chart_type      VARCHAR(50)     NOT NULL    COMMENT '图表类型 - line/bar/pie/table/gauge/map',
    data_source_type VARCHAR(50)               COMMENT '数据源类型 - device/alarm/statistics',
    data_source_config TEXT                      COMMENT '数据源配置JSON',
    chart_config    TEXT                        COMMENT '图表配置JSON',
    position_x       INT              DEFAULT 0 COMMENT 'X坐标',
    position_y       INT              DEFAULT 0 COMMENT 'Y坐标',
    width           INT              DEFAULT 12 COMMENT '宽度',
    height          INT              DEFAULT 8 COMMENT '高度',
    is_enabled      TINYINT          NOT NULL    DEFAULT 1 COMMENT '是否启用',
    refresh_interval INT           DEFAULT 30 COMMENT '刷新间隔(秒)',
    sort            INT              DEFAULT 0 COMMENT '显示顺序',
    create_time     DATETIME        NOT NULL    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME        NOT NULL    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT          NOT NULL    DEFAULT 0 COMMENT '逻辑删除',
    remark          VARCHAR(500)                COMMENT '备注信息',
    PRIMARY KEY (id),
    UNIQUE KEY uk_chart_code (chart_code, tenant_id),
    KEY idx_tenant_id (tenant_id),
    KEY idx_dashboard_id (dashboard_id),
    KEY idx_chart_type (chart_type),
    KEY idx_is_enabled (is_enabled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图表配置表';

-- ================================================
-- 18. 审计日志表 (audit_log)
-- 描述: 存储用户操作审计日志
-- ================================================
DROP TABLE IF EXISTS audit_log;
CREATE TABLE audit_log (
    id              BIGINT          NOT NULL    COMMENT '日志ID - 主键',
    tenant_id       BIGINT          NOT NULL    COMMENT '租户ID',
    user_id         BIGINT                      COMMENT '用户ID',
    username        VARCHAR(50)                 COMMENT '用户名',
    operation_type  VARCHAR(50)     NOT NULL    COMMENT '操作类型',
    operation_module VARCHAR(50)    NOT NULL    COMMENT '操作模块',
    operation_desc  VARCHAR(200)                COMMENT '操作描述',
    request_method  VARCHAR(10)                 COMMENT '请求方法',
    request_url     VARCHAR(255)                COMMENT '请求URL',
    request_params  TEXT                        COMMENT '请求参数',
    request_body    TEXT                        COMMENT '请求体',
    response_data   TEXT                        COMMENT '响应数据',
    response_code   VARCHAR(10)                 COMMENT '响应码',
    ip_address      VARCHAR(50)                 COMMENT 'IP地址',
    location        VARCHAR(100)                COMMENT '地理位置',
    user_agent      VARCHAR(500)                COMMENT 'User-Agent',
    execution_time  INT                         COMMENT '执行时间(毫秒)',
    status          TINYINT          NOT NULL    DEFAULT 1 COMMENT '状态 - 0:失败 1:成功',
    error_message   VARCHAR(500)                COMMENT '错误消息',
    device_id       BIGINT                      COMMENT '关联设备ID',
    device_name     VARCHAR(100)                COMMENT '关联设备名称',
    operate_time    DATETIME        NOT NULL    COMMENT '操作时间',
    create_time     DATETIME        NOT NULL    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_tenant_id (tenant_id),
    KEY idx_user_id (user_id),
    KEY idx_operation_type (operation_type),
    KEY idx_operation_module (operation_module),
    KEY idx_status (status),
    KEY idx_operate_time (operate_time),
    KEY idx_request_url (request_url)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='审计日志表';

-- ================================================
-- 19. 通知配置表 (notification_config)
-- 描述: 存储通知渠道配置
-- ================================================
DROP TABLE IF EXISTS notification_config;
CREATE TABLE notification_config (
    id              BIGINT          NOT NULL    COMMENT '配置ID - 主键',
    tenant_id       BIGINT          NOT NULL    COMMENT '租户ID',
    config_code     VARCHAR(100)    NOT NULL    COMMENT '配置编码',
    config_name     VARCHAR(100)    NOT NULL    COMMENT '配置名称',
    channel_type    VARCHAR(50)     NOT NULL    COMMENT '通知渠道 - email/sms/wechat/webhook',
    channel_config  TEXT                        COMMENT '渠道配置JSON',
    is_enabled      TINYINT          NOT NULL    DEFAULT 1 COMMENT '是否启用',
    is_default      TINYINT          DEFAULT 0 COMMENT '是否默认',
    sort            INT              DEFAULT 0 COMMENT '显示顺序',
    create_time     DATETIME        NOT NULL    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME        NOT NULL    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT          NOT NULL    DEFAULT 0 COMMENT '逻辑删除',
    remark          VARCHAR(500)                COMMENT '备注信息',
    PRIMARY KEY (id),
    UNIQUE KEY uk_config_code (config_code, tenant_id),
    KEY idx_tenant_id (tenant_id),
    KEY idx_channel_type (channel_type),
    KEY idx_is_enabled (is_enabled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知配置表';

-- ================================================
-- 20. 通知记录表 (notification_record)
-- 描述: 存储发送的通知记录
-- ================================================
DROP TABLE IF EXISTS notification_record;
CREATE TABLE notification_record (
    id              BIGINT          NOT NULL    COMMENT '记录ID - 主键',
    tenant_id       BIGINT          NOT NULL    COMMENT '租户ID',
    alarm_record_id BIGINT                      COMMENT '告警记录ID',
    channel_type    VARCHAR(50)     NOT NULL    COMMENT '通知渠道',
    recipient       VARCHAR(200)    NOT NULL    COMMENT '接收人',
    notification_title VARCHAR(200)             COMMENT '通知标题',
    notification_content TEXT                    COMMENT '通知内容',
    send_status     TINYINT          NOT NULL    DEFAULT 0 COMMENT '发送状态 - 0:待发送 1:发送中 2:成功 3:失败',
    send_time       DATETIME                    COMMENT '发送时间',
    read_status     TINYINT          DEFAULT 0 COMMENT '阅读状态 - 0:未读 1:已读',
    read_time       DATETIME                    COMMENT '阅读时间',
    error_message   VARCHAR(500)                COMMENT '错误消息',
    retry_count     INT              DEFAULT 0 COMMENT '重试次数',
    create_time     DATETIME        NOT NULL    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_tenant_id (tenant_id),
    KEY idx_alarm_record_id (alarm_record_id),
    KEY idx_channel_type (channel_type),
    KEY idx_send_status (send_status),
    KEY idx_recipient (recipient),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知记录表';

-- ================================================
-- 初始化数据
-- ================================================

-- 插入超级管理员租户
INSERT INTO tenant (id, tenant_code, tenant_name, contact_name, contact_phone, contact_email, status, max_devices, max_users, package_type)
VALUES (1, 'SUPER', '系统超级租户', '系统管理员', '13800138000', 'admin@aiot.com', 1, 999999, 999999, 'enterprise');

-- 插入超级管理员用户 (密码: admin123)
INSERT INTO sys_user (id, tenant_id, username, password, real_name, email, phone, status, user_type)
VALUES (1, 1, 'admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE/TU8Uq3YUL8W', '超级管理员', 'admin@aiot.com', '13800138000', 1, 3);

-- 插入超级管理员角色
INSERT INTO sys_role (id, tenant_id, role_code, role_name, role_type, data_scope, status)
VALUES (1, 1, 'SUPER_ADMIN', '超级管理员', 'system', 1, 1);

-- 插入管理员角色
INSERT INTO sys_role (id, tenant_id, role_code, role_name, role_type, data_scope, status)
VALUES (2, 1, 'ADMIN', '管理员', 'system', 2, 1);

-- 插入普通用户角色
INSERT INTO sys_role (id, tenant_id, role_code, role_name, role_type, data_scope, status)
VALUES (3, 1, 'USER', '普通用户', 'system', 4, 1);

-- 给超级管理员分配角色
INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1);

-- ================================================
-- 创建索引优化（可选）
-- ================================================

-- 分析表
ANALYZE TABLE tenant;
ANALYZE TABLE sys_user;
ANALYZE TABLE sys_role;
ANALYZE TABLE device;
ANALYZE TABLE device_group;
ANALYZE TABLE alarm_rule;
ANALYZE TABLE alarm_record;
ANALYZE TABLE rule_chain;
ANALYZE TABLE dashboard;
ANALYZE TABLE audit_log;

-- ================================================
-- 完成提示
-- ================================================
SELECT 'AIOT平台数据库初始化完成!' AS message;
