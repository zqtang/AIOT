package com.aiot.data;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

/**
 * AIOT数据服务主类
 * 负责设备数据采集、存储、分析计算等核心功能
 *
 * @EnableDiscoveryClient 启用服务注册与发现
 * @EnableFeignClients 启用Feign远程服务调用
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@ComponentScan(basePackages = {"com.aiot.data", "com.aiot.common"})
public class AiotDataApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiotDataApplication.class, args);
    }
}
