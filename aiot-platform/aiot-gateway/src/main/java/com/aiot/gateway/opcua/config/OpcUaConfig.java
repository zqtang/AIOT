package com.aiot.gateway.opcua.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * OPC UA配置类
 * 用于配置OPC UA客户端的各项参数
 */
@Configuration
@ConfigurationProperties(prefix = "aiot.opcua")
@Data
public class OpcUaConfig {

    /**
     * OPC UA服务器端点URL
     */
    private String endpoint = "opc.tcp://localhost:4840";

    /**
     * 连接超时时间（毫秒）
     */
    private Integer connectionTimeout = 5000;

    /**
     * 会话超时时间（毫秒）
     */
    private Integer sessionTimeout = 60000;

    /**
     * 请求超时时间（毫秒）
     */
    private Integer requestTimeout = 30000;

    /**
     * 线程池大小
     */
    private Integer threadPoolSize = 10;

    /**
     * 最大并发订阅数
     */
    private Integer maxSubscriptions = 100;

    /**
     * 最大并发监控项数
     */
    private Integer maxMonitoredItems = 1000;

    /**
     * 发布间隔（毫秒）
     */
    private Integer publishingInterval = 1000;

    /**
     * 安全策略配置
     */
    private SecurityPolicyConfig securityPolicy = new SecurityPolicyConfig();

    /**
     * 认证配置
     */
    private AuthConfig auth = new AuthConfig();

    /**
     * 节点配置列表
     */
    private List<NodeConfig> nodes = new ArrayList<>();

    /**
     * 安全策略配置类
     */
    @Data
    public static class SecurityPolicyConfig {
        /**
         * 安全策略类型
         * None: 无安全
         * Basic128Rsa15: 128位RSA加密
         * Basic256: 256位加密
         * Basic256Rsa256: 256位RSA加密
         */
        private String type = "None";

        /**
         * 安全模式
         * None: 无安全
         * Sign: 只签名
         * SignAndEncrypt: 签名并加密
         */
        private String mode = "None";
    }

    /**
     * 认证配置类
     */
    @Data
    public static class AuthConfig {
        /**
         * 认证模式
         * Anonymous: 匿名认证
         * Username: 用户名密码认证
         * Certificate: 证书认证
         */
        private String mode = "Anonymous";

        /**
         * 用户名
         */
        private String username;

        /**
         * 密码
         */
        private String password;

        /**
         * 证书路径
         */
        private String certificatePath;

        /**
         * 私钥路径
         */
        private String privateKeyPath;
    }

    /**
     * 节点配置类
     */
    @Data
    public static class NodeConfig {
        /**
         * 节点ID（ns=d;s=xxx格式）
         */
        private String nodeId;

        /**
         * 节点名称
         */
        private String name;

        /**
         * 数据类型
         */
        private String dataType;

        /**
         * 是否启用
         */
        private Boolean enabled = true;

        /**
         * 采集间隔（毫秒），默认使用全局配置
         */
        private Integer samplingInterval;
    }
}