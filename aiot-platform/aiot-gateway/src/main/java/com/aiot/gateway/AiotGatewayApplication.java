package com.aiot.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * AIOT API网关主类
 * 统一入口，负责路由转发、限流熔断、身份认证
 *
 * @EnableDiscoveryClient 启用服务注册与发现
 */
@SpringBootApplication
@EnableDiscoveryClient
public class AiotGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiotGatewayApplication.class, args);
    }
}
