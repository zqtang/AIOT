package com.aiot.gateway.mqtt.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * MQTT Broker配置类
 * 用于配置MQTT服务的各项参数
 */
@Configuration
@ConfigurationProperties(prefix = "aiot.mqtt")
public class MqttBrokerConfig {

    /**
     * MQTT服务端口，默认1883
     */
    private Integer port = 1883;

    /**
     * 最大连接数
     */
    private Integer maxConnections = 100000;

    /**
     * 消息最大大小（字节）
     */
    private Integer maxMessageSize = 65536;

    /**
     * 心跳间隔（秒）
     */
    private Integer heartbeatInterval = 60;

    /**
     * 持久化会话超时时间（秒）
     */
    private Integer persistenceTimeout = 3600;

    /**
     * SSL/TLS配置
     */
    private SslConfig ssl = new SslConfig();

    /**
     * 认证配置
     */
    private AuthConfig auth = new AuthConfig();

    /**
     * 主题配置
     */
    private TopicConfig topic = new TopicConfig();

    /**
     * 消息处理配置
     */
    private MessageConfig message = new MessageConfig();

    /**
     * SSL配置内部类
     */
    public static class SslConfig {
        /**
         * 是否启用SSL/TLS
         */
        private boolean enabled = false;

        /**
         * 密钥库路径
         */
        private String keystorePath;

        /**
         * 密钥库密码
         */
        private String keystorePassword;

        /**
         * 信任库路径
         */
        private String truststorePath;

        /**
         * 信任库密码
         */
        private String truststorePassword;

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public String getKeystorePath() { return keystorePath; }
        public void setKeystorePath(String keystorePath) { this.keystorePath = keystorePath; }
        public String getKeystorePassword() { return keystorePassword; }
        public void setKeystorePassword(String keystorePassword) { this.keystorePassword = keystorePassword; }
        public String getTruststorePath() { return truststorePath; }
        public void setTruststorePath(String truststorePath) { this.truststorePath = truststorePath; }
        public String getTruststorePassword() { return truststorePassword; }
        public void setTruststorePassword(String truststorePassword) { this.truststorePassword = truststorePassword; }
    }

    /**
     * 认证配置内部类
     */
    public static class AuthConfig {
        /**
         * 是否启用认证
         */
        private boolean enabled = true;

        /**
         * 认证类型：internal=内置认证，ldap=LDAP认证
         */
        private String type = "internal";

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
    }

    /**
     * 主题配置内部类
     */
    public static class TopicConfig {
        /**
         * 遥测数据主题模板
         */
        private String telemetry = "devices/{deviceId}/telemetry";

        /**
         * 属性上报主题模板
         */
        private String attributes = "devices/{deviceId}/attributes";

        /**
         * RPC命令主题模板
         */
        private String rpc = "devices/{deviceId}/rpc";

        /**
         * RPC响应主题模板
         */
        private String rpcResponse = "devices/{deviceId}/rpc/response";

        /**
         * 心跳主题模板
         */
        private String heartbeat = "devices/{deviceId}/heartbeat";

        public String getTelemetry() { return telemetry; }
        public void setTelemetry(String telemetry) { this.telemetry = telemetry; }
        public String getAttributes() { return attributes; }
        public void setAttributes(String attributes) { this.attributes = attributes; }
        public String getRpc() { return rpc; }
        public void setRpc(String rpc) { this.rpc = rpc; }
        public String getRpcResponse() { return rpcResponse; }
        public void setRpcResponse(String rpcResponse) { this.rpcResponse = rpcResponse; }
        public String getHeartbeat() { return heartbeat; }
        public void setHeartbeat(String heartbeat) { this.heartbeat = heartbeat; }
    }

    /**
     * 消息处理配置内部类
     */
    public static class MessageConfig {
        /**
         * 消息最大重试次数
         */
        private int maxRetries = 3;

        /**
         * 消息过期时间（秒）
         */
        private int expiration = 3600;

        /**
         * 默认QoS级别
         */
        private int defaultQos = 1;

        public int getMaxRetries() { return maxRetries; }
        public void setMaxRetries(int maxRetries) { this.maxRetries = maxRetries; }
        public int getExpiration() { return expiration; }
        public void setExpiration(int expiration) { this.expiration = expiration; }
        public int getDefaultQos() { return defaultQos; }
        public void setDefaultQos(int defaultQos) { this.defaultQos = defaultQos; }
    }

    // Getter和Setter方法
    public Integer getPort() { return port; }
    public void setPort(Integer port) { this.port = port; }
    public Integer getMaxConnections() { return maxConnections; }
    public void setMaxConnections(Integer maxConnections) { this.maxConnections = maxConnections; }
    public Integer getMaxMessageSize() { return maxMessageSize; }
    public void setMaxMessageSize(Integer maxMessageSize) { this.maxMessageSize = maxMessageSize; }
    public Integer getHeartbeatInterval() { return heartbeatInterval; }
    public void setHeartbeatInterval(Integer heartbeatInterval) { this.heartbeatInterval = heartbeatInterval; }
    public Integer getPersistenceTimeout() { return persistenceTimeout; }
    public void setPersistenceTimeout(Integer persistenceTimeout) { this.persistenceTimeout = persistenceTimeout; }
    public SslConfig getSsl() { return ssl; }
    public void setSsl(SslConfig ssl) { this.ssl = ssl; }
    public AuthConfig getAuth() { return auth; }
    public void setAuth(AuthConfig auth) { this.auth = auth; }
    public TopicConfig getTopic() { return topic; }
    public void setTopic(TopicConfig topic) { this.topic = topic; }
    public MessageConfig getMessage() { return message; }
    public void setMessage(MessageConfig message) { this.message = message; }
}