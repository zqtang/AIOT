package com.aiot.common.kafka.config;

import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin;

import java.util.HashMap;
import java.util.Map;

/**
 * Kafka配置类
 * 配置Kafka管理员和主题信息
 */
@Configuration
public class KafkaConfig {

    /**
     * Kafka服务器地址
     */
    @Value("${spring.kafka.bootstrap-servers:localhost:9092}")
    private String bootstrapServers;

    /**
     * 设备数据主题
     */
    @Value("${spring.kafka.topic.device-data:aiot-device-data}")
    private String deviceDataTopic;

    /**
     * 告警通知主题
     */
    @Value("${spring.kafka.topic.alarm-notify:aiot-alarm-notify}")
    private String alarmNotifyTopic;

    /**
     * 规则引擎主题
     */
    @Value("${spring.kafka.topic.rule-engine:aiot-rule-engine}")
    private String ruleEngineTopic;

    /**
     * 设备状态变化主题
     */
    @Value("${spring.kafka.topic.device-status:aiot-device-status}")
    private String deviceStatusTopic;

    /**
     * 配置Kafka管理员
     *
     * @return KafkaAdmin实例
     */
    @Bean
    public KafkaAdmin kafkaAdmin() {
        Map<String, Object> configs = new HashMap<>();
        configs.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        configs.put(AdminClientConfig.REQUEST_TIMEOUT_MS_CONFIG, 30000);
        configs.put(AdminClientConfig.DEFAULT_API_TIMEOUT_MS_CONFIG, 30000);
        return new KafkaAdmin(configs);
    }

    /**
     * 创建设备数据主题
     *
     * @return NewTopic实例
     */
    @Bean
    public NewTopic deviceDataTopic() {
        return TopicBuilder.name(deviceDataTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    /**
     * 创建告警通知主题
     *
     * @return NewTopic实例
     */
    @Bean
    public NewTopic alarmNotifyTopic() {
        return TopicBuilder.name(alarmNotifyTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    /**
     * 创建规则引擎主题
     *
     * @return NewTopic实例
     */
    @Bean
    public NewTopic ruleEngineTopic() {
        return TopicBuilder.name(ruleEngineTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    /**
     * 创建设备状态变化主题
     *
     * @return NewTopic实例
     */
    @Bean
    public NewTopic deviceStatusTopic() {
        return TopicBuilder.name(deviceStatusTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
