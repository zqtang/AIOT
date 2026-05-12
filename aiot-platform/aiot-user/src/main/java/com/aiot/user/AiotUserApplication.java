package com.aiot.user;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

/**
 * AIOT用户管理服务主类
 * 负责用户、角色、权限、租户管理等核心功能
 *
 * @EnableDiscoveryClient 启用服务注册与发现
 * @EnableFeignClients 启用Feign远程服务调用
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@ComponentScan(basePackages = {"com.aiot.user", "com.aiot.common"})
public class AiotUserApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiotUserApplication.class, args);
    }
}
