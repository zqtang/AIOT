# 工业物联网平台 - 完整规格说明书

## 一、项目概述

### 1.1 项目定位
本项目旨在开发一款**工业生产级物联网平台**，对标 ThingsBoard 核心能力，具有完全自主知识产权，适配国产化环境，全中文界面，全中文代码注释，可直接部署运行。

### 1.2 核心能力对标
| ThingsBoard 能力 | 本项目实现 | 优先级 |
|-----------------|-----------|--------|
| 设备管理 | 设备注册/分组/标签/状态监控/远程配置/固件升级 | P0 |
| 协议接入 | MQTT/HTTP/Modbus TCP/OPC UA 网关 | P0 |
| 数据管理 | 遥测数据/属性/事件/告警/InfluxDB 存储 | P0 |
| 规则引擎 | 可视化节点编排/数据转发/告警触发/设备联动 | P0 |
| 可视化 | 仪表盘/组态大屏/报表/实时曲线 | P0 |
| 用户权限 | 多租户/RBAC/审计日志 | P0 |
| 边缘协同 | 边缘节点/本地规则/断网续传 | P1 |
| AI 集成 | 异常检测/预测性维护/趋势分析 | P1 |

### 1.3 技术栈（强制，不可更改）

#### 后端技术栈
- **语言版本**: Java 17
- **框架**: Spring Boot 3.2.x + Spring Cloud Alibaba 2023.x
- **数据库**: MySQL 8.0（关系数据）+ InfluxDB 2.x（时序数据）
- **缓存**: Redis 7.x
- **消息队列**: Kafka 3.6.x
- **协议支持**: MQTT、HTTP、Modbus TCP、OPC UA

#### 前端技术栈
- **框架**: Vue3 + Vite
- **UI 组件**: Element Plus（全中文）
- **图表**: ECharts
- **状态管理**: Pinia
- **路由**: Vue Router

#### 部署技术栈
- **容器化**: Docker + Docker Compose
- **编排**: Kubernetes（可选，生产高可用）

---

## 二、架构设计

### 2.1 整体架构分层

```
┌─────────────────────────────────────────────────────────────────┐
│                         前端层 (Vue3 + Vite)                     │
│  ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐   │
│  │设备管理 │ │监控大屏 │ │规则引擎 │ │报表中心 │ │系统管理 │   │
│  └─────────┘ └─────────┘ └─────────┘ └─────────┘ └─────────┘   │
└─────────────────────────────────────────────────────────────────┘
                                │
                                ▼
┌─────────────────────────────────────────────────────────────────┐
│                      网关层 (Spring Cloud Gateway)               │
│  ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐               │
│  │MQTT代理 │ │  HTTP   │ │Modbus网关│ │OPC UA  │               │
│  └─────────┘ └─────────┘ └─────────┘ └─────────┘               │
└─────────────────────────────────────────────────────────────────┘
                                │
                                ▼
┌─────────────────────────────────────────────────────────────────┐
│                     服务层 (Spring Cloud Alibaba)                │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐            │
│  │设备服务   │ │数据服务   │ │规则服务   │ │告警服务   │            │
│  ├──────────┤ ├──────────┤ ├──────────┤ ├──────────┤            │
│  │用户服务   │ │租户服务   │ │消息服务   │ │AI分析服务 │            │
│  └──────────┘ └──────────┘ └──────────┘ └──────────┘            │
└─────────────────────────────────────────────────────────────────┘
                                │
              ┌─────────────────┼─────────────────┐
              ▼                 ▼                 ▼
┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐
│    MySQL 8.0    │  │   InfluxDB 2.x  │  │    Redis 7.x    │
│  (关系数据存储)  │  │  (时序数据存储)  │  │    (缓存/会话)   │
└─────────────────┘  └─────────────────┘  └─────────────────┘
                                │
                                ▼
┌─────────────────────────────────────────────────────────────────┐
│                    Kafka 3.6.x (消息队列)                        │
│  ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐               │
│  │设备上行  │ │设备下行  │ │规则事件  │ │告警事件  │               │
│  └─────────┘ └─────────┘ └─────────┘ └─────────┘               │
└─────────────────────────────────────────────────────────────────┘
```

### 2.2 模块划分

#### 后端模块结构
```
aiot-platform/
├── aiot-gateway/              # API网关模块
│   ├── mqtt-broker/          # MQTT Broker (Moquette)
│   ├── http-gateway/         # HTTP设备接入
│   ├── modbus-gateway/       # Modbus TCP网关
│   └── opcua-gateway/        # OPC UA网关
├── aiot-device/              # 设备管理服务
├── aiot-data/                # 数据管理服务
├── aiot-rule/                # 规则引擎服务
├── aiot-alarm/               # 告警管理服务
├── aiot-user/                # 用户权限服务
├── aiot-tenant/              # 多租户服务
├── aiot-message/              # 消息中心服务
├── aiot-ai/                  # AI分析服务
├── aiot-visual/              # 可视化服务
└── aiot-common/              # 公共组件
    ├── common-core/          # 核心工具
    ├── common-security/     # 安全组件
    ├── common-redis/        # Redis组件
    └── common-kafka/        # Kafka组件
```

#### 前端模块结构
```
aiot-web/
├── src/
│   ├── api/                  # API接口
│   ├── assets/              # 静态资源
│   ├── components/          # 公共组件
│   │   ├── common/          # 通用组件
│   │   ├── device/          # 设备相关组件
│   │   ├── dashboard/       # 仪表盘组件
│   │   └── visual/          # 可视化组件
│   ├── composables/         # 组合式函数
│   ├── directives/          # 指令
│   ├── layouts/             # 布局
│   ├── plugins/             # 插件
│   ├── router/              # 路由
│   ├── stores/              # 状态管理
│   ├── utils/               # 工具函数
│   ├── views/               # 页面
│   │   ├── device/          # 设备管理
│   │   ├── monitor/         # 监控大屏
│   │   ├── rule/            # 规则引擎
│   │   ├── report/          # 报表中心
│   │   ├── system/          # 系统管理
│   │   └── ai/              # AI分析
│   ├── App.vue
│   └── main.js
```

### 2.3 数据库设计

#### MySQL 8.0 核心表结构

```sql
-- 租户表
CREATE TABLE tenant (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL COMMENT '租户名称',
    phone VARCHAR(20) COMMENT '联系电话',
    status TINYINT DEFAULT 1 COMMENT '状态:0禁用,1启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 用户表
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL COMMENT '租户ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    password VARCHAR(200) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    role_id BIGINT COMMENT '角色ID',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 设备表
CREATE TABLE device (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL COMMENT '租户ID',
    device_name VARCHAR(100) NOT NULL COMMENT '设备名称',
    device_type VARCHAR(50) COMMENT '设备类型',
    protocol_type VARCHAR(20) COMMENT '协议类型:MQTT/HTTP/MODBUS/OPCUA',
    device_sn VARCHAR(100) UNIQUE COMMENT '设备序列号',
    status TINYINT DEFAULT 1 COMMENT '状态:0离线,1在线,2禁用',
    group_id BIGINT COMMENT '设备分组ID',
    tags JSON COMMENT '设备标签',
    attributes JSON COMMENT '设备属性',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 设备分组表
CREATE TABLE device_group (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL COMMENT '租户ID',
    group_name VARCHAR(100) NOT NULL COMMENT '分组名称',
    parent_id BIGINT COMMENT '父分组ID',
    description VARCHAR(500) COMMENT '描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 告警规则表
CREATE TABLE alarm_rule (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL COMMENT '租户ID',
    rule_name VARCHAR(100) NOT NULL COMMENT '规则名称',
    device_group_id BIGINT COMMENT '设备分组ID',
    metric_name VARCHAR(100) NOT NULL COMMENT '指标名称',
    condition_type VARCHAR(20) NOT NULL COMMENT '条件类型:GT/LT/EQ/NE/GE/LE',
    threshold_value DOUBLE NOT NULL COMMENT '阈值',
    severity VARCHAR(20) DEFAULT 'WARNING' COMMENT '严重程度',
    message_template VARCHAR(500) COMMENT '消息模板',
    enabled TINYINT DEFAULT 1 COMMENT '是否启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 规则链表
CREATE TABLE rule_chain (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL COMMENT '租户ID',
    chain_name VARCHAR(100) NOT NULL COMMENT '规则链名称',
    chain_json JSON NOT NULL COMMENT '规则链配置JSON',
    enabled TINYINT DEFAULT 1 COMMENT '是否启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 仪表盘表
CREATE TABLE dashboard (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL COMMENT '租户ID',
    dashboard_name VARCHAR(100) NOT NULL COMMENT '仪表盘名称',
    dashboard_json JSON NOT NULL COMMENT '仪表盘配置',
    is_public TINYINT DEFAULT 0 COMMENT '是否公开',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 审计日志表
CREATE TABLE audit_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT COMMENT '租户ID',
    user_id BIGINT COMMENT '用户ID',
    username VARCHAR(50) COMMENT '用户名',
    operation VARCHAR(100) COMMENT '操作类型',
    resource_type VARCHAR(50) COMMENT '资源类型',
    resource_id BIGINT COMMENT '资源ID',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    user_agent VARCHAR(500) COMMENT '用户代理',
    request_params TEXT COMMENT '请求参数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);
```

#### InfluxDB 2.x 测量设计

```influxql
-- 设备遥测数据测量
CREATE MEASUREMENT device_telemetry {
    TAGS: [device_id, device_name, tenant_id, device_type, group_id],
    FIELDS: [temperature, humidity, pressure, voltage, current, power, ...],
    TIMESTAMP: timestamp
}

-- 设备事件测量
CREATE MEASUREMENT device_event {
    TAGS: [device_id, event_type, severity, tenant_id],
    FIELDS: [message, details],
    TIMESTAMP: timestamp
}
```

### 2.4 Kafka Topic 设计

| Topic 名称 | 用途 | Partition | Key |
|-----------|------|-----------|-----|
| device-telemetry | 设备遥测数据上报 | 16 | device_id |
| device-attributes | 设备属性变更 | 8 | device_id |
| device-events | 设备事件上报 | 8 | device_id |
| device-commands | 设备控制命令下发 | 16 | device_id |
| alarm-events | 告警事件 | 8 | alarm_id |
| rule-events | 规则触发事件 | 8 | rule_id |
| ai-analysis | AI分析任务 | 8 | task_id |

---

## 三、功能模块详细规格

### 3.1 设备管理模块

#### 核心功能
1. **设备注册**
   - 支持 MQTT、HTTP、Modbus TCP、OPC UA 四种协议设备接入
   - 自动生成设备凭证（Access Token / 证书）
   - 设备批量导入/导出（Excel/CSV）

2. **设备分组**
   - 树形分组结构
   - 支持分组嵌套（最多5级）
   - 分组批量操作

3. **设备标签**
   - 自定义标签键值对
   - 标签筛选设备
   - 标签批量管理

4. **设备状态监控**
   - 实时在线/离线状态
   - 最后活跃时间
   - 设备心跳监控（可配置间隔）
   - 状态变更事件记录

5. **远程配置**
   - 下发设备配置参数
   - 配置模板管理
   - 配置历史记录

6. **固件升级**
   - 固件包上传管理
   - 批量升级任务
   - 升级进度实时监控
   - 升级失败自动回滚

#### API 接口

| 接口 | 方法 | 说明 |
|-----|------|-----|
| /api/device | POST | 创建设备 |
| /api/device/{id} | GET | 获取设备详情 |
| /api/device | GET | 查询设备列表 |
| /api/device/{id} | PUT | 更新设备 |
| /api/device/{id} | DELETE | 删除设备 |
| /api/device/{id}/credentials | POST | 重置设备凭证 |
| /api/device/{id}/telemetry | POST | 上报遥测数据 |
| /api/device/{id}/attributes | POST | 更新设备属性 |
| /api/device/{id}/rpc/{method} | POST | 发送RPC命令 |
| /api/device/{id}/firmware | POST | 升级固件 |

#### 数据模型
```java
// 设备实体
public class Device {
    private Long id;
    private Long tenantId;
    private String deviceName;
    private String deviceType;
    private String protocolType;  // MQTT, HTTP, MODBUS, OPCUA
    private String deviceSn;
    private Integer status;  // 0-离线, 1-在线, 2-禁用
    private Long groupId;
    private Map<String, String> tags;
    private Map<String, Object> attributes;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private LocalDateTime lastActiveTime;
}
```

### 3.2 协议接入模块

#### 3.2.1 MQTT 网关
- **Broker**: Moquette (嵌入式 MQTT Broker)
- **版本**: MQTT 3.1.1 / 5.0
- **认证**: 用户名/密码 + JWT Token
- **TLS**: 支持 SSL/TLS 加密
- **主题结构**:
  - 遥测: `devices/{deviceId}/telemetry`
  - 属性: `devices/{deviceId}/attributes`
  - 命令: `devices/{deviceId}/commands`
  - 响应: `devices/{deviceId}/responses`

#### 3.2.2 HTTP 网关
- **RESTful API**: 标准 REST 接口
- **认证**: API Key / JWT Token
- **数据格式**: JSON
- **批量接口**: 支持批量数据上报

#### 3.2.3 Modbus TCP 网关
- **功能码**: FC1, FC2, FC3, FC4, FC5, FC6, FC15, FC16
- **数据转换**: 字节序处理（Big Endian / Little Endian）
- **轮询策略**: 可配置轮询间隔
- **从设备**: 支持多个从设备地址

#### 3.2.4 OPC UA 网关
- **安全策略**: None, Basic128Rsa15, Basic256, Basic256Rsa256
- **认证模式**: Anonymous, Username/Password, Certificate
- **节点浏览**: 自动发现服务器节点
- **订阅方式**: 监控项订阅 / 定期轮询

### 3.3 数据管理模块

#### 核心功能
1. **遥测数据**
   - 时序数据存储（InfluxDB）
   - 数据压缩（snappy）
   - 数据保留策略（RP）配置
   - 数据降采样（Downsampling）

2. **设备属性**
   - 静态属性存储（MySQL）
   - 客户端/服务端属性
   - 属性变更历史

3. **事件管理**
   - 设备事件上报
   - 事件分类（信息/警告/错误）
   - 事件关联设备

4. **告警管理**
   - 告警规则配置
   - 告警级别（信息/警告/严重/紧急）
   - 告警抑制（去重/合并）
   - 告警通知（邮件/短信/钉钉/微信）

5. **数据清洗**
   - 数据过滤规则
   - 数据转换（单位转换/计算）
   - 异常值标记

### 3.4 规则引擎模块

#### 核心功能
1. **可视化规则编排**
   - 拖拽式节点配置
   - 节点类型:
     - **输入节点**: 设备属性、遥测数据、定时触发
     - **逻辑节点**: 过滤、转换、分支、聚合
     - **输出节点**: 存储、转发、告警、设备控制
     - **AI节点**: 异常检测、预测

2. **数据转发**
   - HTTP Webhook
   - Kafka 消息
   - MQTT 消息
   - 数据库写入

3. **告警触发**
   - 条件判断
   - 阈值告警
   - 趋势告警
   - 复合条件告警

4. **设备联动**
   - 条件触发设备控制
   - 批量设备控制
   - 控制链编排

5. **脚本执行**
   - JavaScript 脚本
   - Groovy 脚本
   - 自定义函数库

#### 规则链节点定义
```javascript
// 节点类型枚举
const NodeType = {
    // 输入节点
    DEVICE_TELEMETRY: 'device_telemetry',      // 设备遥测
    DEVICE_ATTRIBUTE: 'device_attribute',      // 设备属性
    TIMER: 'timer',                            // 定时触发
    API: 'api_input',                          // API输入

    // 逻辑节点
    FILTER: 'filter',                          // 数据过滤
    TRANSFORM: 'transform',                    // 数据转换
    SWITCH: 'switch',                          // 分支路由
    AGGREGATE: 'aggregate',                    // 数据聚合

    // 输出节点
    SAVE_TO_DB: 'save_to_db',                  // 存储到数据库
    SEND_ALARM: 'send_alarm',                  // 发送告警
    RPC_CALL: 'rpc_call',                      // RPC调用
    WEBHOOK: 'webhook',                        // HTTP回调
    KAFKA: 'kafka',                            // Kafka消息
    MQTT_PUBLISH: 'mqtt_publish',              // MQTT发布

    // AI节点
    ANOMALY_DETECTION: 'anomaly_detection',   // 异常检测
    PREDICTION: 'prediction'                   // 预测
};
```

### 3.5 可视化模块

#### 核心功能
1. **仪表盘**
   - 拖拽式布局
   - 多种组件库:
     - 实时数据卡片
     - 折线图/柱状图/饼图
     - 设备地图
     - 状态列表
     - 告警面板
     - 设备列表
   - 权限控制（私有/公开/租户共享）
   - 自动刷新（可配置间隔）

2. **组态大屏**
   - 工业级组态组件
   - 支持 SVG/图片背景
   - 动态数据绑定
   - 动画效果
   - 告警闪烁/颜色变化

3. **报表管理**
   - 报表模板
   - 数据查询配置
   - 定时生成报表
   - 导出（PDF/Excel）

4. **实时曲线**
   - 多曲线叠加
   - 缩放/平移
   - 数据点标注
   - 导出数据

### 3.6 用户权限模块

#### 核心功能
1. **多租户管理**
   - 租户创建/编辑/禁用
   - 租户配额管理
   - 租户资源隔离

2. **用户管理**
   - 用户CRUD
   - 密码策略（复杂度/过期）
   - 登录限制（IP白名单）
   - 多因素认证（MFA）

3. **角色权限**
   - 预置角色（超级管理员/租户管理员/普通用户/访客）
   - 自定义角色
   - 权限粒度:
     - 菜单权限
     - 按钮权限
     - 数据权限（租户/分组/设备）

4. **审计日志**
   - 用户操作日志
   - 设备操作日志
   - 系统日志
   - 日志查询/导出

#### 权限模型
```java
// 权限定义
public class Permission {
    private String menuCode;      // 菜单编码
    private String buttonCode;    // 按钮编码
    private String dataScope;     // 数据范围: ALL/TENANT/GROUP/DEVICE
    private List<Long> dataIds;   // 数据ID列表
}

// 角色定义
public class Role {
    private Long id;
    private String roleName;
    private String roleCode;
    private String description;
    private List<Permission> permissions;
}
```

### 3.7 边缘协同模块

#### 核心功能
1. **边缘节点管理**
   - 边缘节点注册
   - 节点状态监控
   - 远程管理（重启/升级）
   - 节点分组

2. **本地规则**
   - 本地规则链部署
   - 离线规则执行
   - 规则同步

3. **断网续传**
   - 本地数据缓存
   - 自动重连
   - 数据批量同步
   - 同步状态监控

4. **云端同步**
   - 配置同步
   - 固件同步
   - 双向数据同步

### 3.8 AI 集成模块

#### 核心功能
1. **异常检测**
   - 基于统计的异常检测
   - 基于机器学习的异常检测
   - 实时异常告警

2. **预测性维护**
   - 设备寿命预测
   - 故障预测
   - 维护计划优化

3. **趋势分析**
   - 时间序列预测
   - 趋势可视化
   - 预测置信区间

4. **故障诊断**
   - 故障根因分析
   - 故障知识库
   - 诊断建议

---

## 四、非功能需求规格

### 4.1 高可用性
- **集群部署**: 支持多节点集群
- **无单点故障**: 所有组件高可用
- **故障自动切换**: 负载均衡 + 健康检查
- **目标可用性**: 99.99%

### 4.2 高并发
- **设备容量**: 10万+ 设备同时在线
- **消息吞吐**: 万级 TPS
- **响应时间**: 99% 请求 < 100ms
- **并发用户**: 1000+ 并发用户

### 4.3 安全性
- **认证**: JWT Token / OAuth2 / 设备证书
- **加密**: TLS/SSL 全链路加密
- **权限**: RBAC + 数据权限
- **审计**: 完整操作日志
- **数据保护**: 敏感数据脱敏

### 4.4 可观测性
- **日志**: 结构化日志 + 日志聚合（ELK）
- **指标**: Prometheus + Grafana
- **链路追踪**: SkyWalking / Zipkin
- **告警**: 指标告警 + 日志告警

### 4.5 稳定性
- **7×24h** 无崩溃运行
- **无内存泄漏**
- **无数据丢失**
- **自动故障恢复**

---

## 五、部署架构

### 5.1 Docker Compose 单机部署

```yaml
version: '3.8'

services:
  # MySQL 8.0
  mysql:
    image: mysql:8.0
    container_name: aiot-mysql
    environment:
      MYSQL_ROOT_PASSWORD: ${MYSQL_ROOT_PASSWORD}
      MYSQL_DATABASE: ${MYSQL_DATABASE}
    volumes:
      - mysql_data:/var/lib/mysql
    ports:
      - "3306:3306"
    networks:
      - aiot-network

  # InfluxDB 2.x
  influxdb:
    image: influxdb:2.7
    container_name: aiot-influxdb
    environment:
      DOCKER_INFLUXDB_INIT_MODE: setup
      DOCKER_INFLUXDB_INIT_USERNAME: admin
      DOCKER_INFLUXDB_INIT_PASSWORD: ${INFLUXDB_PASSWORD}
      DOCKER_INFLUXDB_INIT_ORG: aiot
      DOCKER_INFLUXDB_INIT_BUCKET: telemetry
    volumes:
      - influxdb_data:/var/lib/influxdb2
    ports:
      - "8086:8086"
    networks:
      - aiot-network

  # Redis 7.x
  redis:
    image: redis:7-alpine
    container_name: aiot-redis
    command: redis-server --appendonly yes
    volumes:
      - redis_data:/data
    ports:
      - "6379:6379"
    networks:
      - aiot-network

  # Kafka 3.6.x
  zookeeper:
    image: confluentinc/cp-zookeeper:7.5.0
    container_name: aiot-zookeeper
    environment:
      ZOOKEEPER_CLIENT_PORT: 2181
      ZOOKEEPER_TICK_TIME: 2000
    networks:
      - aiot-network

  kafka:
    image: confluentinc/cp-kafka:7.5.0
    container_name: aiot-kafka
    depends_on:
      - zookeeper
    environment:
      KAFKA_BROKER_ID: 1
      KAFKA_ZOOKEEPER_CONNECT: zookeeper:2181
      KAFKA_ADVERTISED_LISTENERS: PLAINTEXT://kafka:9092
      KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR: 1
    volumes:
      - kafka_data:/var/lib/kafka/data
    ports:
      - "9092:9092"
    networks:
      - aiot-network

  # 后端服务
  aiot-gateway:
    build: ./aiot-gateway
    container_name: aiot-gateway
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
    depends_on:
      - mysql
      - redis
      - kafka
    networks:
      - aiot-network

  aiot-backend:
    build: ./aiot-backend
    container_name: aiot-backend
    ports:
      - "8081:8081"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
    depends_on:
      - mysql
      - redis
      - kafka
      - influxdb
    networks:
      - aiot-network

  # 前端服务
  aiot-frontend:
    build: ./aiot-web
    container_name: aiot-frontend
    ports:
      - "80:80"
    depends_on:
      - aiot-gateway
    networks:
      - aiot-network

networks:
  aiot-network:
    driver: bridge

volumes:
  mysql_data:
  influxdb_data:
  redis_data:
  kafka_data:
```

### 5.2 生产环境高可用部署

```
                           ┌─────────────────┐
                           │   Nginx/LB      │
                           │  (负载均衡)      │
                           └────────┬────────┘
                                    │
              ┌────────────────────┼────────────────────┐
              │                    │                    │
     ┌────────▼────────┐  ┌────────▼────────┐  ┌────────▼────────┐
     │  API Gateway 1  │  │  API Gateway 2  │  │  API Gateway 3  │
     │   (Spring Cloud)│  │   (Spring Cloud)│  │   (Spring Cloud)│
     └────────┬────────┘  └────────┬────────┘  └────────┬────────┘
              │                    │                    │
     ┌────────┴────────────────────┴────────────────────┴────────┐
     │                      Kafka Cluster (3节点)                  │
     └────────┬────────────────────┬────────────────────┬────────┘
              │                    │                    │
     ┌────────▼────────┐  ┌────────▼────────┐  ┌────────▼────────┐
     │   Service 1     │  │   Service 2     │  │   Service N     │
     │  (微服务节点)     │  │  (微服务节点)     │  │  (微服务节点)     │
     └────────┬────────┘  └────────┬────────┘  └────────┬────────┘
              │                    │                    │
     ┌────────┴────────┐  ┌────────┴────────┐  ┌────────┴────────┐
     │    MySQL       │  │   InfluxDB      │  │     Redis       │
     │  (主从复制)      │  │  (集群模式)      │  │   (哨兵模式)      │
     └─────────────────┘  └─────────────────┘  └─────────────────┘
```

---

## 六、项目目录结构

```
aiot-platform/
├── 文档/
│   ├── 开发指南/
│   ├── 运维手册/
│   ├── API文档/
│   └── 用户手册/
├── 前端/
│   └── aiot-web/                 # Vue3 前端项目
├── 后端/
│   ├── aiot-gateway/             # API网关
│   ├── aiot-common/              # 公共模块
│   ├── aiot-device/              # 设备服务
│   ├── aiot-data/                # 数据服务
│   ├── aiot-rule/                # 规则服务
│   ├── aiot-alarm/               # 告警服务
│   ├── aiot-user/                # 用户服务
│   └── aiot-visual/              # 可视化服务
├── 部署/
│   ├── docker/
│   │   ├── docker-compose.yml
│   │   └── production/
│   └── kubernetes/
├── 数据库/
│   ├── mysql/
│   │   └── init.sql
│   └── influxdb/
│       └── init.influx
└── 脚本/
    ├── build.sh
    └── deploy.sh
```

---

## 七、开发里程碑

### 阶段一：基础框架搭建
- [ ] 项目脚手架搭建
- [ ] 后端微服务框架
- [ ] 前端框架搭建
- [ ] 数据库初始化脚本
- [ ] Docker Compose 本地开发环境

### 阶段二：核心功能开发
- [ ] 设备管理 CRUD
- [ ] 四种协议网关
- [ ] 数据存储（MySQL + InfluxDB）
- [ ] 用户权限系统
- [ ] 基础监控

### 阶段三：高级功能开发
- [ ] 规则引擎
- [ ] 告警管理
- [ ] 仪表盘/可视化
- [ ] 设备远程控制

### 阶段四：AI与边缘计算
- [ ] AI异常检测
- [ ] 预测性维护
- [ ] 边缘节点管理

### 阶段五：生产部署
- [ ] 高可用集群部署
- [ ] 性能优化
- [ ] 安全加固
- [ ] 全量测试

---

## 八、验收标准

### 8.1 功能验收
- [ ] 所有功能模块完整实现
- [ ] 中文界面覆盖率 100%
- [ ] 代码注释中文覆盖率 100%
- [ ] 所有 API 接口可正常调用

### 8.2 性能验收
- [ ] 支持 10 万设备同时在线
- [ ] 消息处理能力达到万级 TPS
- [ ] API 响应时间 < 100ms

### 8.3 安全性验收
- [ ] 认证授权机制完善
- [ ] 敏感数据加密存储
- [ ] 完整审计日志

### 8.4 部署验收
- [ ] Docker Compose 一键部署成功
- [ ] 所有服务正常启动
- [ ] 无编译/运行错误

---

**文档版本**: v1.0
**创建日期**: 2026-04-30
**架构师**: AIOT 平台开发团队
