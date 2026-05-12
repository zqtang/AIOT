package com.aiot.common.kafka.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

/**
 * Kafka消息服务类
 * 提供消息发送功能
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaProducerService {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * 发送消息（无key）
     *
     * @param topic 主题名称
     * @param message 消息内容
     */
    public void sendMessage(String topic, Object message) {
        CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(topic, message);
        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("消息发送成功 - Topic: {}, Partition: {}, Offset: {}",
                        result.getRecordMetadata().topic(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            } else {
                log.error("消息发送失败 - Topic: {}, Error: {}", topic, ex.getMessage());
            }
        });
    }

    /**
     * 发送消息（带key）
     *
     * @param topic 主题名称
     * @param key 消息key
     * @param message 消息内容
     */
    public void sendMessage(String topic, String key, Object message) {
        CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(topic, key, message);
        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("消息发送成功 - Topic: {}, Key: {}, Partition: {}, Offset: {}",
                        result.getRecordMetadata().topic(),
                        key,
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            } else {
                log.error("消息发送失败 - Topic: {}, Key: {}, Error: {}", topic, key, ex.getMessage());
            }
        });
    }

    /**
     * 发送消息（同步）
     *
     * @param topic 主题名称
     * @param message 消息内容
     * @return 发送结果
     */
    public SendResult<String, Object> sendMessageSync(String topic, Object message) {
        try {
            SendResult<String, Object> result = kafkaTemplate.send(topic, message).get();
            log.info("同步消息发送成功 - Topic: {}, Partition: {}, Offset: {}",
                    result.getRecordMetadata().topic(),
                    result.getRecordMetadata().partition(),
                    result.getRecordMetadata().offset());
            return result;
        } catch (Exception e) {
            log.error("同步消息发送失败 - Topic: {}, Error: {}", topic, e.getMessage());
            throw new RuntimeException("消息发送失败", e);
        }
    }

    /**
     * 发送消息（同步，带key）
     *
     * @param topic 主题名称
     * @param key 消息key
     * @param message 消息内容
     * @return 发送结果
     */
    public SendResult<String, Object> sendMessageSync(String topic, String key, Object message) {
        try {
            SendResult<String, Object> result = kafkaTemplate.send(topic, key, message).get();
            log.info("同步消息发送成功 - Topic: {}, Key: {}, Partition: {}, Offset: {}",
                    result.getRecordMetadata().topic(),
                    key,
                    result.getRecordMetadata().partition(),
                    result.getRecordMetadata().offset());
            return result;
        } catch (Exception e) {
            log.error("同步消息发送失败 - Topic: {}, Key: {}, Error: {}", topic, key, e.getMessage());
            throw new RuntimeException("消息发送失败", e);
        }
    }
}
