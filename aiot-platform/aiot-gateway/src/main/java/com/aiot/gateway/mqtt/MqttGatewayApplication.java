package com.aiot.gateway.mqtt;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.scheduling.annotation.EnableScheduling;

import com.aiot.gateway.mqtt.config.MqttBrokerConfig;

/**
 * MQTT网关应用主类
 * 集成Moquette MQTT Broker，实现设备接入
 *
 * @EnableDiscoveryClient 启用服务注册与发现
 * @EnableScheduling 启用定时任务调度
 * @EnableConfigurationProperties 启用配置属性绑定
 */
@SpringBootApplication(scanBasePackages = "com.aiot.gateway")
@EnableDiscoveryClient
@EnableScheduling
@EnableConfigurationProperties(MqttBrokerConfig.class)
public class MqttGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(MqttGatewayApplication.class, args);
    }
}