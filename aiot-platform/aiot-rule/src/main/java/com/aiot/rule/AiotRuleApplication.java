package com.aiot.rule;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

/**
 * AIOT规则引擎服务主类
 * 负责规则配置、场景联动、事件处理等核心功能
 *
 * @EnableDiscoveryClient 启用服务注册与发现
 * @EnableFeignClients 启用Feign远程服务调用
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@ComponentScan(basePackages = {"com.aiot.rule", "com.aiot.common"})
public class AiotRuleApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiotRuleApplication.class, args);
    }
}
