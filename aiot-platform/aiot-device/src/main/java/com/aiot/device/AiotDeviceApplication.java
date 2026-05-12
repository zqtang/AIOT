package com.aiot.device;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

/**
 * AIOT设备管理服务主类
 * 负责设备注册、分组、标签、状态监控等核心功能
 *
 * @EnableDiscoveryClient 启用服务注册与发现
 * @EnableFeignClients 启用Feign远程服务调用
 * @ComponentScan 组件扫描配置
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@ComponentScan(basePackages = {"com.aiot.device", "com.aiot.common"})
public class AiotDeviceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiotDeviceApplication.class, args);
    }
}
