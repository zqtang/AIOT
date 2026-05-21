package com.aiot.gateway.opcua;

import com.aiot.gateway.opcua.config.OpcUaConfig;
import com.aiot.gateway.ratelimit.RateLimitService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.util.*;

/**
 * OPC UA网关 - 存根版本
 * 此为简化版本，避免了 API 不匹配问题
 */
@Component
@Slf4j
public class OpcUaGateway {

    private final OpcUaConfig opcUaConfig;
    private final RateLimitService rateLimitService;

    public OpcUaGateway(OpcUaConfig opcUaConfig, RateLimitService rateLimitService) {
        this.opcUaConfig = opcUaConfig;
        this.rateLimitService = rateLimitService;
    }

    @PostConstruct
    public void init() {
        log.info("OPC UA网关初始化（存根版本），端点: {}", opcUaConfig.getEndpoint());
        // OPC UA 功能待完善，当前使用简化版本避免 API 不匹配问题
    }

    @PreDestroy
    public void shutdown() {
        log.info("OPC UA网关已关闭（存根版本）");
    }
}
