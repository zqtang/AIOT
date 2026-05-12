package com.aiot.visual;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

/**
 * AIOT数据可视化服务主类
 * 负责仪表盘、图表配置、数据展示等核心功能
 *
 * @EnableDiscoveryClient 启用服务注册与发现
 * @EnableFeignClients 启用Feign远程服务调用
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@ComponentScan(basePackages = {"com.aiot.visual", "com.aiot.common"})
public class AiotVisualApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiotVisualApplication.class, args);
    }
}
