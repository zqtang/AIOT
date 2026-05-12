package com.aiot.gateway.opcua;

import com.aiot.gateway.opcua.config.OpcUaConfig;
import com.aiot.gateway.ratelimit.RateLimitService;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.milo.opcua.sdk.client.OpcUaClient;
import org.eclipse.milo.opcua.sdk.client.api.subscriptions.UaSubscription;
import org.eclipse.milo.opcua.stack.core.AttributeId;
import org.eclipse.milo.opcua.stack.core.types.builtin.*;
import org.eclipse.milo.opcua.stack.core.types.enumerated.ServerState;
import org.eclipse.milo.opcua.stack.core.types.enumerated.SecurityMode;
import org.eclipse.milo.opcua.stack.core.types.enumerated.TimestampsToReturn;
import org.eclipse.milo.opcua.stack.core.types.structured.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyPair;
import java.security.certificate.X509Certificate;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * OPC UA网关
 * 负责OPC UA协议的设备接入和数据采集
 *
 * 实现功能：
 * 1. OPC UA客户端连接管理
 * 2. 安全策略配置
 * 3. 节点订阅和数据采集
 * 4. 节点值读写操作
 * 5. 服务器节点浏览
 */
@Component
@Slf4j
public class OpcUaGateway {

    /**
     * OPC UA客户端配置
     */
    private String endpoint;
    private String username;
    private String password;

    /**
     * OPC UA客户端实例
     */
    private OpcUaClient opcUaClient;

    /**
     * OPC UA配置
     */
    private final OpcUaConfig opcUaConfig;

    /**
     * 流量控制服务
     */
    private final RateLimitService rateLimitService;

    /**
     * 定时任务线程池
     */
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);

    /**
     * 订阅管理映射
     * key: 节点ID, value: 订阅信息
     */
    private final Map<String, SubscriptionInfo> subscriptions = new ConcurrentHashMap<>();

    /**
     * 客户端连接池
     */
    private final Map<String, OpcUaClient> clientPool = new ConcurrentHashMap<>();

    /**
     * 数据变化回调映射
     * key: 节点ID, value: 回调函数
     */
    private final Map<String, DataChangeCallback> callbacks = new ConcurrentHashMap<>();

    /**
     * 安全策略枚举
     * None: 无安全
     * Basic128Rsa15: 128位RSA加密
     * Basic256: 256位加密
     * Basic256Rsa256: 256位RSA加密
     */
    public enum SecurityPolicy {
        NONE("http://opcfoundation.org/UA/SecurityPolicy#None"),
        BASIC128RSA15("http://opcfoundation.org/UA/SecurityPolicy#Basic128Rsa15"),
        BASIC256("http://opcfoundation.org/UA/SecurityPolicy#Basic256"),
        BASIC256RSA256("http://opcfoundation.org/UA/SecurityPolicy#Basic256Rsa256");

        private final String uri;
        SecurityPolicy(String uri) { this.uri = uri; }
        public String getUri() { return uri; }
    }

    /**
     * 认证模式枚举
     * Anonymous: 匿名认证
     * USERNAME: 用户名密码认证
     * CERTIFICATE: 证书认证
     */
    public enum AuthMode {
        ANONYMOUS,
        USERNAME,
        CERTIFICATE
    }

    /**
     * 构造函数注入依赖
     */
    public OpcUaGateway(OpcUaConfig opcUaConfig, RateLimitService rateLimitService) {
        this.opcUaConfig = opcUaConfig;
        this.rateLimitService = rateLimitService;
        this.endpoint = opcUaConfig.getEndpoint();
        this.username = opcUaConfig.getAuth().getUsername();
        this.password = opcUaConfig.getAuth().getPassword();
    }

    /**
     * 初始化OPC UA网关
     * 建立与OPC UA服务器的连接
     */
    @PostConstruct
    public void init() {
        log.info("初始化OPC UA网关...");

        try {
            // 创建OPC UA客户端
            opcUaClient = createClient(endpoint, parseSecurityPolicy(), parseAuthMode());

            // 连接服务器
            connect(opcUaClient);

            // 初始化订阅
            initSubscriptions();

            // 启动定时任务
            startScheduledTasks();

            log.info("OPC UA网关初始化完成，端点: {}", endpoint);

        } catch (Exception e) {
            log.error("OPC UA网关初始化失败", e);
        }
    }

    /**
     * 销毁OPC UA网关
     * 关闭所有连接和线程池
     */
    @PreDestroy
    public void shutdown() {
        log.info("关闭OPC UA网关...");

        // 关闭定时任务
        scheduler.shutdown();

        // 断开所有客户端连接
        for (OpcUaClient client : clientPool.values()) {
            try {
                client.disconnect().get();
            } catch (Exception e) {
                log.error("断开OPC UA连接失败", e);
            }
        }
        clientPool.clear();

        // 断开主客户端
        if (opcUaClient != null) {
            try {
                opcUaClient.disconnect().get();
            } catch (Exception e) {
                log.error("断开OPC UA客户端失败", e);
            }
        }

        log.info("OPC UA网关已关闭");
    }

    /**
     * 解析安全策略配置
     *
     * @return 安全策略枚举
     */
    private SecurityPolicy parseSecurityPolicy() {
        String type = opcUaConfig.getSecurityPolicy().getType();
        try {
            return SecurityPolicy.valueOf(type);
        } catch (Exception e) {
            return SecurityPolicy.NONE;
        }
    }

    /**
     * 解析认证模式配置
     *
     * @return 认证模式枚举
     */
    private AuthMode parseAuthMode() {
        String mode = opcUaConfig.getAuth().getMode();
        try {
            return AuthMode.valueOf(mode);
        } catch (Exception e) {
            return AuthMode.ANONYMOUS;
        }
    }

    /**
     * 创建OPC UA客户端
     *
     * @param endpointUrl OPC UA服务器端点URL
     * @param securityPolicy 安全策略
     * @param authMode 认证模式
     * @return OPC UA客户端实例
     */
    public OpcUaClient createClient(String endpointUrl, SecurityPolicy securityPolicy, AuthMode authMode) {
        try {
            // 根据认证模式构建客户端
            OpcUaClient client;

            switch (authMode) {
                case USERNAME:
                    // 用户名密码认证
                    client = OpcUaClient.create(
                            endpointUrl,
                            endpoints -> {
                                // 选择端点
                                Optional<EndpointDescription> selected = endpoints.stream()
                                        .filter(e -> e.getSecurityPolicyUri().equals(securityPolicy.getUri()))
                                        .findFirst();
                                return selected.orElse(endpoints.get(0));
                            },
                            config -> {
                                // 配置安全策略和模式
                                SecurityMode mode = parseSecurityMode();
                                config.setSecurityPolicy(securityPolicy.getUri())
                                      .setSecurityMode(mode);
                            },
                            credentials -> {
                                // 设置用户名密码凭证
                                return new UserIdentity(username, password);
                            }
                    );
                    break;

                case CERTIFICATE:
                    // 证书认证
                    KeyPair keyPair = loadKeyPair();
                    X509Certificate certificate = loadCertificate();
                    client = OpcUaClient.create(
                            endpointUrl,
                            endpoints -> {
                                Optional<EndpointDescription> selected = endpoints.stream()
                                        .filter(e -> e.getSecurityPolicyUri().equals(securityPolicy.getUri()))
                                        .findFirst();
                                return selected.orElse(endpoints.get(0));
                            },
                            config -> {
                                SecurityMode mode = parseSecurityMode();
                                config.setSecurityPolicy(securityPolicy.getUri())
                                      .setSecurityMode(mode);
                            },
                            credentials -> {
                                return new UserIdentity(certificate, keyPair);
                            }
                    );
                    break;

                case ANONYMOUS:
                default:
                    // 匿名认证
                    client = OpcUaClient.create(
                            endpointUrl,
                            endpoints -> {
                                Optional<EndpointDescription> selected = endpoints.stream()
                                        .filter(e -> e.getSecurityPolicyUri().equals(securityPolicy.getUri()))
                                        .findFirst();
                                return selected.orElse(endpoints.get(0));
                            },
                            config -> {
                                SecurityMode mode = parseSecurityMode();
                                config.setSecurityPolicy(securityPolicy.getUri())
                                      .setSecurityMode(mode);
                            }
                    );
                    break;
            }

            return client;

        } catch (Exception e) {
            log.error("创建OPC UA客户端失败", e);
            throw new RuntimeException("创建OPC UA客户端失败", e);
        }
    }

    /**
     * 解析安全模式配置
     *
     * @return OPC UA安全模式
     */
    private SecurityMode parseSecurityMode() {
        String mode = opcUaConfig.getSecurityPolicy().getMode();
        switch (mode.toLowerCase()) {
            case "sign":
                return SecurityMode.SIGN;
            case "signandencrypt":
                return SecurityMode.SIGNANDENCRYPT;
            case "none":
            default:
                return SecurityMode.NONE;
        }
    }

    /**
     * 加载密钥对
     *
     * @return 密钥对
     */
    private KeyPair loadKeyPair() throws Exception {
        // TODO: 实现从配置路径加载密钥对
        return null;
    }

    /**
     * 加载证书
     *
     * @return X509证书
     */
    private X509Certificate loadCertificate() throws Exception {
        // TODO: 实现从配置路径加载证书
        return null;
    }

    /**
     * 连接到OPC UA服务器
     *
     * @param client OPC UA客户端
     */
    private void connect(OpcUaClient client) {
        try {
            // 建立安全通道
            client.getSecureChannel().future().get();

            // 创建会话
            client.getSession().future().get();

            log.info("OPC UA连接成功: endpoint={}", endpoint);

        } catch (Exception e) {
            log.error("OPC UA连接失败: endpoint={}", endpoint, e);
            throw new RuntimeException("OPC UA连接失败", e);
        }
    }

    /**
     * 初始化订阅
     * 为所有配置的节点建立订阅
     */
    private void initSubscriptions() {
        if (opcUaConfig.getNodes() == null || opcUaConfig.getNodes().isEmpty()) {
            log.warn("没有配置OPC UA节点");
            return;
        }

        for (OpcUaConfig.NodeConfig nodeConfig : opcUaConfig.getNodes()) {
            if (!Boolean.TRUE.equals(nodeConfig.getEnabled())) {
                continue;
            }

            try {
                subscribeDataChange(opcUaClient, nodeConfig.getNodeId(), new DefaultDataChangeCallback());
                log.info("订阅OPC UA节点: nodeId={}, name={}",
                        nodeConfig.getNodeId(), nodeConfig.getName());
            } catch (Exception e) {
                log.error("订阅OPC UA节点失败: nodeId={}", nodeConfig.getNodeId(), e);
            }
        }
    }

    /**
     * 启动定时任务
     */
    private void startScheduledTasks() {
        // 定时检查连接状态
        scheduler.scheduleAtFixedRate(() -> {
            try {
                checkConnectionHealth();
            } catch (Exception e) {
                log.error("检查OPC UA连接状态异常", e);
            }
        }, 30, 30, TimeUnit.SECONDS);
    }

    /**
     * 检查连接健康状态
     */
    private void checkConnectionHealth() {
        if (opcUaClient != null) {
            try {
                // 读取服务器状态
                NodeId serverStateNodeId = new NodeId(2, "Server_ServerStatus_State");
                DataValue value = opcUaClient.getAddressSpace()
                        .getVariableNode(serverStateNodeId)
                        .readValue()
                        .get();

                if (value != null && value.getValue() != null) {
                    Integer stateValue = (Integer) value.getValue().getValue();
                    if (stateValue != ServerState.RUNNING.getValue()) {
                        log.warn("OPC UA服务器状态异常: {}", stateValue);
                        // 尝试重连
                        reconnect();
                    }
                }
            } catch (Exception e) {
                log.error("读取OPC UA服务器状态失败", e);
                // 尝试重连
                reconnect();
            }
        }
    }

    /**
     * 重新连接OPC UA服务器
     */
    private void reconnect() {
        log.info("尝试重新连接OPC UA服务器...");

        try {
            if (opcUaClient != null) {
                opcUaClient.disconnect().get();
            }

            opcUaClient = createClient(endpoint, parseSecurityPolicy(), parseAuthMode());
            connect(opcUaClient);
            initSubscriptions();

            log.info("OPC UA重连成功");

        } catch (Exception e) {
            log.error("OPC UA重连失败", e);
        }
    }

    /**
     * 订阅数据变化
     *
     * @param client OPC UA客户端
     * @param nodeId 节点ID
     * @param callback 数据变化回调
     */
    public void subscribeDataChange(OpcUaClient client, String nodeId, DataChangeCallback callback) {
        try {
            // 创建订阅
            UaSubscription subscription = client.getSubscriptionManager()
                    .createSubscription(opcUaConfig.getPublishingInterval())
                    .get();

            // 解析节点ID
            NodeId targetNodeId = NodeId.parse(nodeId);

            // 创建监控项
            ReadValueId readValueId = new ReadValueId(
                    targetNodeId,
                    AttributeId.Value.uid(),
                    null,
                    TimestampsToReturn.Both
            );

            // 建立监控
            subscription.monitor(
                    DataChangeFilter.FILTER,
                    new ReadValueId[] { readValueId },
                    new UaSubscription.ItemListener() {
                        @Override
                        public void onValueChanged(UaSubscription subscription, DataValue value) {
                            // 检查系统流量限制
                            if (!rateLimitService.allowSystemRequest(1)) {
                                log.warn("系统流量超限，跳过数据处理");
                                return;
                            }

                            // 触发回调
                            if (callback != null) {
                                callback.onDataChange(nodeId, value.getValue().getValue());
                            }

                            // 存储订阅信息
                            SubscriptionInfo info = new SubscriptionInfo();
                            info.setNodeId(nodeId);
                            info.setLastValue(value.getValue().getValue());
                            info.setLastUpdateTime(System.currentTimeMillis());
                            subscriptions.put(nodeId, info);

                            log.debug("OPC UA数据变化: nodeId={}, value={}", nodeId, value.getValue().getValue());
                        }
                    }
            );

            // 注册回调
            callbacks.put(nodeId, callback);

            log.debug("订阅OPC UA节点数据变化: nodeId={}", nodeId);

        } catch (Exception e) {
            log.error("订阅OPC UA节点数据变化失败: nodeId={}", nodeId, e);
            throw new RuntimeException("订阅OPC UA节点数据变化失败", e);
        }
    }

    /**
     * 读取节点值
     *
     * @param client OPC UA客户端
     * @param nodeId 节点ID
     * @return 节点值
     */
    public Object readNodeValue(OpcUaClient client, String nodeId) {
        try {
            // 解析节点ID
            NodeId targetNodeId = NodeId.parse(nodeId);

            // 读取节点值
            DataValue value = client.getAddressSpace()
                    .getVariableNode(targetNodeId)
                    .readValue()
                    .get();

            if (value != null && value.getValue() != null) {
                log.debug("读取OPC UA节点值: nodeId={}, value={}", nodeId, value.getValue().getValue());
                return value.getValue().getValue();
            }

            return null;

        } catch (Exception e) {
            log.error("读取OPC UA节点值失败: nodeId={}", nodeId, e);
            return null;
        }
    }

    /**
     * 写入节点值
     *
     * @param client OPC UA客户端
     * @param nodeId 节点ID
     * @param value 写入值
     */
    public void writeNodeValue(OpcUaClient client, String nodeId, Object value) {
        try {
            // 解析节点ID
            NodeId targetNodeId = NodeId.parse(nodeId);

            // 将值转换为Variant
            Variant variant = new Variant(value);

            // 创建数据值
            DataValue dataValue = new DataValue(variant, null, null);

            // 写入节点值
            client.getWriteClient().write(
                    new WriteValue(targetNodeId, AttributeId.Value.uid(), dataValue)
            ).get();

            log.info("写入OPC UA节点值成功: nodeId={}, value={}", nodeId, value);

        } catch (Exception e) {
            log.error("写入OPC UA节点值失败: nodeId={}, value={}", nodeId, value, e);
            throw new RuntimeException("写入OPC UA节点值失败", e);
        }
    }

    /**
     * 浏览服务器节点
     *
     * @param client OPC UA客户端
     * @return 节点描述符列表
     */
    public List<NodeDescriptor> browseNodes(OpcUaClient client) {
        List<NodeDescriptor> result = new ArrayList<>();

        try {
            // 浏览根节点
            BrowseResult browseResult = client.getBrowseClient().browse(
                    new BrowseRequest(
                            null,
                            null,
                            ObjectIds.ObjectsFolder,
                            BrowseDirection.Forward,
                            BrowseNodeIds.References,
                            true,  // includeSubtypes
                            0xFFFFFFFFL,  // nodeClassMask - 所有类型
                            null,  // resultMask - 返回所有信息
                            null   // additionalHeader
                    )
            ).get();

            // 处理浏览结果
            for (BrowseResult resultItem : browseResult.getResults()) {
                for (ReferenceDescription ref : resultItem.getReferences()) {
                    NodeDescriptor descriptor = new NodeDescriptor();
                    descriptor.setNodeId(ref.getNodeId().toParseableString());
                    descriptor.setBrowseName(ref.getBrowseName().toString());
                    descriptor.setDisplayName(ref.getDisplayName().toString());
                    descriptor.setNodeClass(ref.getNodeClass().toString());
                    result.add(descriptor);
                }
            }

            log.debug("浏览OPC UA节点完成，节点数: {}", result.size());

        } catch (Exception e) {
            log.error("浏览OPC UA节点失败", e);
        }

        return result;
    }

    /**
     * 批量读取节点值
     *
     * @param client OPC UA客户端
     * @param nodeIds 节点ID列表
     * @return 节点值映射
     */
    public Map<String, Object> readMultipleNodeValues(OpcUaClient client, List<String> nodeIds) {
        Map<String, Object> results = new ConcurrentHashMap<>();

        for (String nodeId : nodeIds) {
            try {
                Object value = readNodeValue(client, nodeId);
                results.put(nodeId, value);
            } catch (Exception e) {
                log.error("批量读取节点值失败: nodeId={}", nodeId, e);
                results.put(nodeId, null);
            }
        }

        return results;
    }

    /**
     * 定时轮询任务
     * 定期采集所有已配置OPC UA节点的数据
     */
    @Scheduled(fixedRateString = "${aiot.opcua.poll-interval:5000}")
    public void pollNodes() {
        // 检查系统流量限制
        if (!rateLimitService.allowSystemRequest(1)) {
            log.warn("系统流量超限，跳过本次轮询");
            return;
        }

        if (opcUaClient == null || opcUaConfig.getNodes() == null) {
            return;
        }

        for (OpcUaConfig.NodeConfig nodeConfig : opcUaConfig.getNodes()) {
            if (!Boolean.TRUE.equals(nodeConfig.getEnabled())) {
                continue;
            }

            try {
                Object value = readNodeValue(opcUaClient, nodeConfig.getNodeId());
                if (value != null) {
                    log.debug("轮询OPC UA节点: nodeId={}, value={}", nodeConfig.getNodeId(), value);
                }
            } catch (Exception e) {
                log.error("轮询OPC UA节点异常: nodeId={}", nodeConfig.getNodeId(), e);
            }
        }
    }

    /**
     * 获取订阅信息
     *
     * @param nodeId 节点ID
     * @return 订阅信息
     */
    public SubscriptionInfo getSubscriptionInfo(String nodeId) {
        return subscriptions.get(nodeId);
    }

    /**
     * 获取所有订阅信息
     *
     * @return 订阅信息映射
     */
    public Map<String, SubscriptionInfo> getAllSubscriptionInfo() {
        return new HashMap<>(subscriptions);
    }

    // ==================== 内部类和回调接口 ====================

    /**
     * 数据变化回调接口
     */
    public interface DataChangeCallback {
        /**
         * 数据变化回调方法
         *
         * @param nodeId 节点ID
         * @param value 变化后的值
         */
        void onDataChange(String nodeId, Object value);
    }

    /**
     * 默认数据变化回调
     */
    private class DefaultDataChangeCallback implements DataChangeCallback {
        @Override
        public void onDataChange(String nodeId, Object value) {
            log.info("OPC UA数据变化: nodeId={}, value={}", nodeId, value);
            // TODO: 发送数据到Kafka或数据处理服务
        }
    }

    /**
     * 节点描述符
     */
    public static class NodeDescriptor {
        private String nodeId;
        private String browseName;
        private String displayName;
        private String nodeClass;

        public String getNodeId() { return nodeId; }
        public void setNodeId(String nodeId) { this.nodeId = nodeId; }
        public String getBrowseName() { return browseName; }
        public void setBrowseName(String browseName) { this.browseName = browseName; }
        public String getDisplayName() { return displayName; }
        public void setDisplayName(String displayName) { this.displayName = displayName; }
        public String getNodeClass() { return nodeClass; }
        public void setNodeClass(String nodeClass) { this.nodeClass = nodeClass; }
    }

    /**
     * 订阅信息
     */
    public static class SubscriptionInfo {
        private String nodeId;
        private Object lastValue;
        private Long lastUpdateTime;

        public String getNodeId() { return nodeId; }
        public void setNodeId(String nodeId) { this.nodeId = nodeId; }
        public Object getLastValue() { return lastValue; }
        public void setLastValue(Object lastValue) { this.lastValue = lastValue; }
        public Long getLastUpdateTime() { return lastUpdateTime; }
        public void setLastUpdateTime(Long lastUpdateTime) { this.lastUpdateTime = lastUpdateTime; }
    }
}