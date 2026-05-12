package com.aiot.gateway.mqtt.service.impl;

import com.aiot.gateway.mqtt.config.MqttBrokerConfig;
import com.aiot.gateway.mqtt.service.MqttDeviceService;
import com.aiot.gateway.ratelimit.RateLimitService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.moquette.BrokerConstants;
import io.moquette.persistence.MapDBPersistentStore;
import io.moquette.server.Server;
import io.moquette.server.config.MemoryConfig;
import io.moquette.server.config.RetentionStrategy;
import io.moquette.server.config.TopicAliasConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * MQTT设备接入服务实现类
 * 负责处理MQTT协议的设备连接、消息收发、认证授权
 *
 * 实现功能：
 * 1. 设备连接认证
 * 2. 设备断开处理
 * 3. 遥测数据接收
 * 4. 属性数据接收
 * 5. RPC命令下发
 * 6. 主题订阅管理
 */
@Service
@Slf4j
public class MqttDeviceServiceImpl implements MqttDeviceService {

    /**
     * MQTT Broker服务器实例
     */
    private Server mqttServer;

    /**
     * MQTT配置类
     */
    private final MqttBrokerConfig mqttConfig;

    /**
     * 流量控制服务
     */
    private final RateLimitService rateLimitService;

    /**
     * JSON序列化工具
     */
    private final ObjectMapper objectMapper;

    /**
     * 设备连接会话存储
     * key: deviceId, value: 会话信息
     */
    private final Map<String, DeviceSession> deviceSessions = new ConcurrentHashMap<>();

    /**
     * 设备订阅主题存储
     * key: deviceId, value: 订阅的主题集合
     */
    private final Map<String, Set<String>> deviceSubscriptions = new ConcurrentHashMap<>();

    /**
     * RPC命令跟踪存储
     * key: commandId, value: RPC命令信息
     */
    private final Map<String, RpcCommand> pendingCommands = new ConcurrentHashMap<>();

    /**
     * 消息处理线程池
     */
    private final ExecutorService messageExecutor = Executors.newFixedThreadPool(
            Runtime.getRuntime().availableProcessors() * 2
    );

    /**
     * 构造函数注入依赖
     */
    public MqttDeviceServiceImpl(MqttBrokerConfig mqttConfig,
                                  RateLimitService rateLimitService,
                                  ObjectMapper objectMapper) {
        this.mqttConfig = mqttConfig;
        this.rateLimitService = rateLimitService;
        this.objectMapper = objectMapper;
    }

    /**
     * 初始化MQTT Broker服务器
     * 配置端口、认证、消息处理等参数
     */
    @PostConstruct
    public void initMqttServer() {
        try {
            // 创建服务器配置
            MemoryConfig config = new MemoryConfig();

            // 设置端口
            config.setProperty(BrokerConstants.PORT_PROPERTY_NAME, String.valueOf(mqttConfig.getPort()));

            // 设置最大连接数
            config.setProperty(BrokerConstants.MAX_CONNECTIONS_PROPERTY_NAME,
                    String.valueOf(mqttConfig.getMaxConnections()));

            // 设置最大消息大小
            config.setProperty(BrokerConstants.MAX_MESSAGE_SIZE_PROPERTY_NAME,
                    String.valueOf(mqttConfig.getMaxMessageSize()));

            // 设置心跳间隔
            config.setProperty(BrokerConstants.HEARTBEAT_INTERVAL_PROPERTY_NAME,
                    String.valueOf(mqttConfig.getHeartbeatInterval()));

            // 设置会话超时
            config.setProperty(BrokerConstants.PERSISTENCE_TIMEOUT_PROPERTY_NAME,
                    String.valueOf(mqttConfig.getPersistenceTimeout()));

            // 配置持久化存储
            MapDBPersistentStore mapStore = new MapDBPersistentStore(new java.io.File("."));
            config.setProperty(BrokerConstants.PERSISTENCE_PATH_PROPERTY_NAME, ".");

            // 启用或禁用认证
            if (mqttConfig.getAuth().isEnabled()) {
                config.setProperty(BrokerConstants.ALLOW_ANONYMOUS_PROPERTY_NAME, "false");
            } else {
                config.setProperty(BrokerConstants.ALLOW_ANONYMOUS_PROPERTY_NAME, "true");
            }

            // 创建并启动MQTT服务器
            mqttServer = new Server();
            mqttServer.startServer(config);

            log.info("MQTT Broker启动成功，端口: {}", mqttConfig.getPort());

        } catch (IOException e) {
            log.error("MQTT Broker启动失败", e);
            throw new RuntimeException("MQTT Broker启动失败", e);
        }
    }

    /**
     * 销毁MQTT服务器
     * 关闭所有连接和线程池
     */
    @PreDestroy
    public void shutdownMqttServer() {
        if (mqttServer != null) {
            mqttServer.stopServer();
            log.info("MQTT Broker已停止");
        }
        messageExecutor.shutdown();
    }

    /**
     * 处理设备连接认证
     * 验证设备身份信息和访问令牌
     *
     * @param deviceId 设备ID
     * @param username 用户名（通常是access token）
     * @param password 密码（设备密钥）
     * @return 是否允许连接
     */
    @Override
    public boolean handleDeviceConnect(String deviceId, String username, String password) {
        log.info("处理设备连接请求: deviceId={}, username={}", deviceId, username);

        try {
            // 参数校验
            if (deviceId == null || deviceId.isEmpty()) {
                log.warn("设备ID无效");
                return false;
            }

            // 检查流量限制
            if (!rateLimitService.allowDeviceMessage(deviceId, 0)) {
                log.warn("设备[{}]流量超限，连接被拒绝", deviceId);
                return false;
            }

            // TODO: 调用设备服务验证设备信息和认证信息
            // 这里应该调用远程服务验证设备状态
            boolean authenticated = authenticateDevice(deviceId, username, password);

            if (authenticated) {
                // 创建设备会话
                DeviceSession session = new DeviceSession();
                session.setDeviceId(deviceId);
                session.setUsername(username);
                session.setConnected(true);
                session.setConnectedAt(Instant.now());
                deviceSessions.put(deviceId, session);

                // 自动订阅默认主题
                subscribeDefaultTopics(deviceId);

                log.info("设备[{}]连接成功", deviceId);
                return true;
            } else {
                log.warn("设备[{}]认证失败", deviceId);
                return false;
            }

        } catch (Exception e) {
            log.error("处理设备连接异常: deviceId={}", deviceId, e);
            return false;
        }
    }

    /**
     * 处理设备断开连接
     * 清理会话信息和订阅关系
     *
     * @param deviceId 设备ID
     */
    @Override
    public void handleDeviceDisconnect(String deviceId) {
        log.info("处理设备断开连接: deviceId={}", deviceId);

        try {
            // 移除设备会话
            DeviceSession removed = deviceSessions.remove(deviceId);
            if (removed != null) {
                // 取消订阅所有主题
                Set<String> subscriptions = deviceSubscriptions.remove(deviceId);
                if (subscriptions != null) {
                    for (String topic : subscriptions) {
                        unsubscribeTopic(deviceId, topic);
                    }
                }

                // 处理未完成的RPC命令
                pendingCommands.entrySet().removeIf(entry -> {
                    if (entry.getValue().getDeviceId().equals(deviceId)) {
                        entry.getValue().setExpired(true);
                        return true;
                    }
                    return false;
                });

                log.info("设备[{}]断开连接处理完成", deviceId);
            }
        } catch (Exception e) {
            log.error("处理设备断开连接异常: deviceId={}", deviceId, e);
        }
    }

    /**
     * 处理设备遥测数据上报
     * 解析消息格式并转发到数据处理服务
     *
     * @param deviceId 设备ID
     * @param payload 数据载荷（JSON格式）
     */
    @Override
    public void handleTelemetry(String deviceId, String payload) {
        log.debug("处理遥测数据: deviceId={}, payload={}", deviceId, payload);

        messageExecutor.execute(() -> {
            try {
                // 参数校验
                if (deviceId == null || payload == null || payload.isEmpty()) {
                    log.warn("遥测数据参数无效");
                    return;
                }

                // 检查流量限制
                if (!rateLimitService.allowDeviceMessage(deviceId, payload.getBytes().length)) {
                    log.warn("设备[{}]流量超限，遥测数据被丢弃", deviceId);
                    return;
                }

                // 验证设备会话是否存在
                if (!deviceSessions.containsKey(deviceId)) {
                    log.warn("设备[{}]会话不存在，遥测数据被丢弃", deviceId);
                    return;
                }

                // 解析消息格式
                TelemetryMessage message = parseTelemetryMessage(payload);
                if (message == null) {
                    log.warn("遥测数据格式解析失败: {}", payload);
                    return;
                }

                // 设置设备ID和时间戳
                message.setDeviceId(deviceId);
                message.setTimestamp(Instant.now().toEpochMilli());

                // 验证数据格式
                if (!validateTelemetryData(message)) {
                    log.warn("遥测数据验证失败: deviceId={}", deviceId);
                    return;
                }

                // TODO: 发送到Kafka或转发到数据处理服务
                // processTelemetryData(message);

                log.debug("遥测数据处理成功: deviceId={}, metrics={}",
                        deviceId, message.getMetrics() != null ? message.getMetrics().size() : 0);

            } catch (Exception e) {
                log.error("处理遥测数据异常: deviceId={}", deviceId, e);
            }
        });
    }

    /**
     * 处理设备属性上报
     * 解析属性消息并更新设备状态
     *
     * @param deviceId 设备ID
     * @param payload 属性载荷（JSON格式）
     */
    @Override
    public void handleAttributes(String deviceId, String payload) {
        log.debug("处理设备属性: deviceId={}, payload={}", deviceId, payload);

        messageExecutor.execute(() -> {
            try {
                // 参数校验
                if (deviceId == null || payload == null || payload.isEmpty()) {
                    log.warn("属性数据参数无效");
                    return;
                }

                // 检查流量限制
                if (!rateLimitService.allowDeviceMessage(deviceId, payload.getBytes().length)) {
                    log.warn("设备[{}]流量超限，属性数据被丢弃", deviceId);
                    return;
                }

                // 验证设备会话是否存在
                if (!deviceSessions.containsKey(deviceId)) {
                    log.warn("设备[{}]会话不存在，属性数据被丢弃", deviceId);
                    return;
                }

                // 解析属性消息
                AttributesMessage message = parseAttributesMessage(payload);
                if (message == null) {
                    log.warn("属性数据格式解析失败: {}", payload);
                    return;
                }

                // 设置设备ID
                message.setDeviceId(deviceId);
                message.setTimestamp(Instant.now().toEpochMilli());

                // TODO: 更新设备属性到数据库
                // updateDeviceAttributes(message);

                log.debug("属性数据处理成功: deviceId={}", deviceId);

            } catch (Exception e) {
                log.error("处理属性数据异常: deviceId={}", deviceId, e);
            }
        });
    }

    /**
     * 下发RPC命令到设备
     * 通过MQTT主题发布命令并等待设备响应
     *
     * @param deviceId 设备ID
     * @param method 方法名
     * @param params 参数
     * @return 命令ID
     */
    @Override
    public String sendRpcCommand(String deviceId, String method, Object params) {
        log.info("下发RPC命令: deviceId={}, method={}, params={}", deviceId, method, params);

        try {
            // 生成命令ID
            String commandId = UUID.randomUUID().toString();

            // 构建RPC命令消息
            RpcCommand command = new RpcCommand();
            command.setCommandId(commandId);
            command.setDeviceId(deviceId);
            command.setMethod(method);
            command.setParams(params);
            command.setIssuedAt(Instant.now());
            command.setExpired(false);

            // 设置命令过期时间（默认30秒）
            command.setExpiresAt(Instant.now().plusSeconds(30));

            // 存储命令以便跟踪响应
            pendingCommands.put(commandId, command);

            // 构建MQTT主题和消息
            String rpcTopic = mqttConfig.getTopic().getRpc().replace("{deviceId}", deviceId);
            String rpcMessage = buildRpcMessage(command);

            // 发布RPC命令到设备
            publishMessage(rpcTopic, rpcMessage, 1); // QoS 1

            // 启动命令超时检查
            scheduleCommandTimeoutCheck(commandId);

            log.info("RPC命令已下发: commandId={}, deviceId={}, method={}",
                    commandId, deviceId, method);

            return commandId;

        } catch (Exception e) {
            log.error("下发RPC命令异常: deviceId={}, method={}", deviceId, method, e);
            return null;
        }
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 设备身份认证
     * 验证设备用户名和密码是否合法
     *
     * @param deviceId 设备ID
     * @param username 用户名
     * @param password 密码
     * @return 是否认证成功
     */
    private boolean authenticateDevice(String deviceId, String username, String password) {
        // TODO: 实现实际的设备认证逻辑
        // 应该调用设备服务验证设备信息

        // 模拟认证逻辑：用户名不能为空，密码长度至少6位
        if (username == null || username.isEmpty()) {
            return false;
        }
        if (password == null || password.length() < 6) {
            return false;
        }

        // 实际生产环境应该：
        // 1. 从设备注册表查询设备信息
        // 2. 验证设备密钥是否匹配
        // 3. 检查设备是否已被禁用

        return true;
    }

    /**
     * 订阅默认主题
     * 设备连接成功后自动订阅必要的主题
     *
     * @param deviceId 设备ID
     */
    private void subscribeDefaultTopics(String deviceId) {
        Set<String> subscriptions = deviceSubscriptions.computeIfAbsent(deviceId,
                k -> ConcurrentHashMap.newKeySet());

        // 订阅RPC响应主题
        String rpcResponseTopic = mqttConfig.getTopic().getRpcResponse()
                .replace("{deviceId}", deviceId);
        subscriptions.add(rpcResponseTopic);
        // TODO: 调用MQTT服务器订阅主题
        // mqttServer.subscribe(rpcResponseTopic, deviceId);

        log.debug("设备[{}]订阅默认主题完成", deviceId);
    }

    /**
     * 取消订阅主题
     *
     * @param deviceId 设备ID
     * @param topic 主题名称
     */
    private void unsubscribeTopic(String deviceId, String topic) {
        // TODO: 调用MQTT服务器取消订阅
        // mqttServer.unsubscribe(topic, deviceId);
        log.debug("设备[{}]取消订阅主题: {}", deviceId, topic);
    }

    /**
     * 发布MQTT消息
     *
     * @param topic 主题名称
     * @param payload 消息内容
     * @param qos QoS级别
     */
    private void publishMessage(String topic, String payload, int qos) {
        // TODO: 调用MQTT服务器发布消息
        // mqttServer.publish(topic, payload.getBytes(), qos, false);
        log.debug("发布MQTT消息: topic={}, qos={}", topic, qos);
    }

    /**
     * 解析遥测消息
     * 支持两种格式：
     * 1. 简单格式: {"temperature": 25.5, "humidity": 60}
     * 2. 标准格式: {"metrics": {...}, "timestamp": 1234567890}
     *
     * @param payload 消息载荷
     * @return 解析后的遥测消息对象
     */
    private TelemetryMessage parseTelemetryMessage(String payload) {
        try {
            // 首先尝试解析为标准格式
            return objectMapper.readValue(payload, TelemetryMessage.class);
        } catch (JsonProcessingException e) {
            // 如果失败，尝试解析为简单格式并转换
            try {
                @SuppressWarnings("unchecked")
                Map<String, Object> simpleData = objectMapper.readValue(payload, Map.class);
                TelemetryMessage message = new TelemetryMessage();
                message.setMetrics(simpleData);
                return message;
            } catch (JsonProcessingException ex) {
                log.warn("遥测消息解析失败: {}", payload);
                return null;
            }
        }
    }

    /**
     * 解析属性消息
     *
     * @param payload 消息载荷
     * @return 解析后的属性消息对象
     */
    private AttributesMessage parseAttributesMessage(String payload) {
        try {
            return objectMapper.readValue(payload, AttributesMessage.class);
        } catch (JsonProcessingException e) {
            log.warn("属性消息解析失败: {}", payload);
            return null;
        }
    }

    /**
     * 验证遥测数据
     *
     * @param message 遥测消息
     * @return 是否验证通过
     */
    private boolean validateTelemetryData(TelemetryMessage message) {
        // 遥测数据验证：metrics不能为空
        return message.getMetrics() != null && !message.getMetrics().isEmpty();
    }

    /**
     * 构建RPC命令消息
     *
     * @param command RPC命令
     * @return JSON格式的消息字符串
     */
    private String buildRpcMessage(RpcCommand command) {
        try {
            return objectMapper.writeValueAsString(command);
        } catch (JsonProcessingException e) {
            log.error("RPC消息构建失败", e);
            return "{}";
        }
    }

    /**
     * 调度命令超时检查
     * 命令在指定时间后如果还没有收到响应则标记为过期
     *
     * @param commandId 命令ID
     */
    private void scheduleCommandTimeoutCheck(String commandId) {
        messageExecutor.execute(() -> {
            try {
                // 等待命令过期（30秒）
                Thread.sleep(30000);

                // 检查命令状态
                RpcCommand command = pendingCommands.get(commandId);
                if (command != null && !command.isExpired() && !command.isResponsed()) {
                    command.setExpired(true);
                    log.warn("RPC命令超时: commandId={}, deviceId={}",
                            commandId, command.getDeviceId());

                    // TODO: 通知上层RPC命令超时
                    // onRpcCommandTimeout(command);
                }

                // 移除已过期或已响应的命令
                pendingCommands.remove(commandId);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("RPC命令超时检查被中断", e);
            }
        });
    }

    // ==================== 内部类定义 ====================

    /**
     * 设备会话信息
     */
    private static class DeviceSession {
        private String deviceId;
        private String username;
        private boolean connected;
        private Instant connectedAt;

        public String getDeviceId() { return deviceId; }
        public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public boolean isConnected() { return connected; }
        public void setConnected(boolean connected) { this.connected = connected; }
        public Instant getConnectedAt() { return connectedAt; }
        public void setConnectedAt(Instant connectedAt) { this.connectedAt = connectedAt; }
    }

    /**
     * 遥测消息
     */
    private static class TelemetryMessage {
        private String deviceId;
        private Map<String, Object> metrics;
        private Long timestamp;

        public String getDeviceId() { return deviceId; }
        public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
        public Map<String, Object> getMetrics() { return metrics; }
        public void setMetrics(Map<String, Object> metrics) { this.metrics = metrics; }
        public Long getTimestamp() { return timestamp; }
        public void setTimestamp(Long timestamp) { this.timestamp = timestamp; }
    }

    /**
     * 属性消息
     */
    private static class AttributesMessage {
        private String deviceId;
        private Map<String, Object> attributes;
        private Long timestamp;

        public String getDeviceId() { return deviceId; }
        public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
        public Map<String, Object> getAttributes() { return attributes; }
        public void setAttributes(Map<String, Object> attributes) { this.attributes = attributes; }
        public Long getTimestamp() { return timestamp; }
        public void setTimestamp(Long timestamp) { this.timestamp = timestamp; }
    }

    /**
     * RPC命令
     */
    private static class RpcCommand {
        private String commandId;
        private String deviceId;
        private String method;
        private Object params;
        private Instant issuedAt;
        private Instant expiresAt;
        private boolean expired;
        private boolean responsed;

        public String getCommandId() { return commandId; }
        public void setCommandId(String commandId) { this.commandId = commandId; }
        public String getDeviceId() { return deviceId; }
        public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
        public String getMethod() { return method; }
        public void setMethod(String method) { this.method = method; }
        public Object getParams() { return params; }
        public void setParams(Object params) { this.params = params; }
        public Instant getIssuedAt() { return issuedAt; }
        public void setIssuedAt(Instant issuedAt) { this.issuedAt = issuedAt; }
        public Instant getExpiresAt() { return expiresAt; }
        public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }
        public boolean isExpired() { return expired; }
        public void setExpired(boolean expired) { this.expired = expired; }
        public boolean isResponsed() { return responsed; }
        public void setResponsed(boolean responsed) { this.responsed = responsed; }
    }
}