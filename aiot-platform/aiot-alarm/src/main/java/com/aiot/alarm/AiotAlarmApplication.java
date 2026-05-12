package com.aiot.alarm;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

/**
 * AIOT告警管理服务主类
 * 负责告警规则、告警记录、通知管理等核心功能
 *
 * @EnableDiscoveryClient 启用服务注册与发现
 * @EnableFeignClients 启用Feign远程服务调用
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@ComponentScan(basePackages = {"com.aiot.alarm", "com.aiot.common"})
public class AiotAlarmApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiotAlarmApplication.class, args);
    }
}
