package com.aiot.common;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * AIOT公共模块主类
 * 公共模块是所有微服务的基础依赖，提供通用工具类、安全组件、Redis和Kafka封装
 * 此类主要用于模块内测试，实际使用时各服务模块会依赖此模块而非直接启动
 *
 * @EnableDiscoveryClient 启用服务注册与发现客户端
 */
@SpringBootApplication
@EnableDiscoveryClient
public class AiotCommonApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiotCommonApplication.class, args);
    }
}
