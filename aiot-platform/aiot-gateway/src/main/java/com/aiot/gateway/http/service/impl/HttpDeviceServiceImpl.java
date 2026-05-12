package com.aiot.gateway.http.service.impl;

import com.aiot.gateway.http.service.HttpDeviceService;
import com.aiot.gateway.ratelimit.RateLimitService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * HTTP设备接入服务实现类
 * 负责处理HTTP协议的设备数据上报和命令下发
 *
 * 实现功能：
 * 1. 设备访问令牌认证
 * 2. 遥测数据接收和验证
 * 3. 属性数据接收和更新
 * 4. 批量数据处理
 */
@Service
@Slf4j
public class HttpDeviceServiceImpl implements HttpDeviceService {

    /**
     * 流量控制服务
     */
    private final RateLimitService rateLimitService;

    /**
     * JSON序列化工具
     */
    private final ObjectMapper objectMapper;

    /**
     * 消息处理线程池
     */
    private final ExecutorService httpExecutor = Executors.newFixedThreadPool(
            Runtime.getRuntime().availableProcessors() * 2
    );

    /**
     * 设备会话存储（实际应该分布式存储）
     */
    private final Map<String, HttpDeviceSession> deviceSessions = new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * 构造函数注入依赖
     */
    public HttpDeviceServiceImpl(RateLimitService rateLimitService, ObjectMapper objectMapper) {
        this.rateLimitService = rateLimitService;
        this.objectMapper = objectMapper;
    }

    /**
     * 处理设备遥测数据上报
     * 接收设备通过HTTP POST上传的传感器数据
     *
     * @param deviceId 设备ID
     * @param accessToken 访问令牌
     * @param telemetryData 遥测数据（键值对形式）
     */
    @Override
    public void processTelemetry(String deviceId, String accessToken, Map<String, Object> telemetryData) {
        log.debug("处理HTTP遥测数据: deviceId={}, data={}", deviceId, telemetryData);

        httpExecutor.execute(() -> {
            try {
                // 参数校验
                if (deviceId == null || deviceId.isEmpty()) {
                    log.warn("设备ID不能为空");
                    return;
                }
                if (accessToken == null || accessToken.isEmpty()) {
                    log.warn("访问令牌不能为空");
                    return;
                }
                if (telemetryData == null || telemetryData.isEmpty()) {
                    log.warn("遥测数据不能为空");
                    return;
                }

                // 验证访问令牌
                if (!validateAccessToken(deviceId, accessToken)) {
                    log.warn("访问令牌验证失败: deviceId={}", deviceId);
                    return;
                }

                // 检查流量限制
                String dataJson = objectMapper.writeValueAsString(telemetryData);
                if (!rateLimitService.allowDeviceMessage(deviceId, dataJson.getBytes().length)) {
                    log.warn("设备[{}]流量超限，遥测数据被丢弃", deviceId);
                    return;
                }

                // 构建遥测消息
                HttpTelemetryMessage message = new HttpTelemetryMessage();
                message.setDeviceId(deviceId);
                message.setData(telemetryData);
                message.setTimestamp(Instant.now().toEpochMilli());

                // 验证数据格式
                if (!validateTelemetryData(message)) {
                    log.warn("遥测数据验证失败: deviceId={}", deviceId);
                    return;
                }

                // TODO: 发送到Kafka或转发到数据处理服务
                // sendToDataProcessing(message);

                log.debug("HTTP遥测数据处理成功: deviceId={}, metrics={}",
                        deviceId, telemetryData.size());

            } catch (Exception e) {
                log.error("处理HTTP遥测数据异常: deviceId={}", deviceId, e);
            }
        });
    }

    /**
     * 处理设备属性上报
     * 接收设备通过HTTP POST上传的当前属性状态
     *
     * @param deviceId 设备ID
     * @param accessToken 访问令牌
     * @param attributes 设备属性（键值对形式）
     */
    @Override
    public void processAttributes(String deviceId, String accessToken, Map<String, Object> attributes) {
        log.debug("处理HTTP属性数据: deviceId={}, attributes={}", deviceId, attributes);

        httpExecutor.execute(() -> {
            try {
                // 参数校验
                if (deviceId == null || deviceId.isEmpty()) {
                    log.warn("设备ID不能为空");
                    return;
                }
                if (accessToken == null || accessToken.isEmpty()) {
                    log.warn("访问令牌不能为空");
                    return;
                }
                if (attributes == null || attributes.isEmpty()) {
                    log.warn("属性数据不能为空");
                    return;
                }

                // 验证访问令牌
                if (!validateAccessToken(deviceId, accessToken)) {
                    log.warn("访问令牌验证失败: deviceId={}", deviceId);
                    return;
                }

                // 检查流量限制
                String dataJson = objectMapper.writeValueAsString(attributes);
                if (!rateLimitService.allowDeviceMessage(deviceId, dataJson.getBytes().length)) {
                    log.warn("设备[{}]流量超限，属性数据被丢弃", deviceId);
                    return;
                }

                // 构建属性消息
                HttpAttributesMessage message = new HttpAttributesMessage();
                message.setDeviceId(deviceId);
                message.setAttributes(attributes);
                message.setTimestamp(Instant.now().toEpochMilli());

                // TODO: 更新设备属性到数据库
                // updateDeviceAttributes(message);

                log.debug("HTTP属性数据处理成功: deviceId={}, attributes={}",
                        deviceId, attributes.size());

            } catch (Exception e) {
                log.error("处理HTTP属性数据异常: deviceId={}", deviceId, e);
            }
        });
    }

    /**
     * 批量处理设备遥测数据
     * 接收设备批量上传的多条遥测数据
     *
     * @param deviceId 设备ID
     * @param accessToken 访问令牌
     * @param telemetryList 遥测数据列表
     */
    @Override
    public void processTelemetryBatch(String deviceId, String accessToken, List<Map<String, Object>> telemetryList) {
        log.debug("处理HTTP批量遥测数据: deviceId={}, count={}", deviceId,
                telemetryList != null ? telemetryList.size() : 0);

        httpExecutor.execute(() -> {
            try {
                // 参数校验
                if (deviceId == null || deviceId.isEmpty()) {
                    log.warn("设备ID不能为空");
                    return;
                }
                if (accessToken == null || accessToken.isEmpty()) {
                    log.warn("访问令牌不能为空");
                    return;
                }
                if (telemetryList == null || telemetryList.isEmpty()) {
                    log.warn("批量遥测数据列表为空");
                    return;
                }

                // 验证访问令牌
                if (!validateAccessToken(deviceId, accessToken)) {
                    log.warn("访问令牌验证失败: deviceId={}", deviceId);
                    return;
                }

                // 计算总数据大小
                StringBuilder allData = new StringBuilder();
                int validCount = 0;

                for (Map<String, Object> telemetry : telemetryList) {
                    if (telemetry != null && !telemetry.isEmpty()) {
                        // 验证单条数据
                        HttpTelemetryMessage message = new HttpTelemetryMessage();
                        message.setDeviceId(deviceId);
                        message.setData(telemetry);
                        message.setTimestamp(Instant.now().toEpochMilli());

                        if (validateTelemetryData(message)) {
                            validCount++;
                            allData.append(objectMapper.writeValueAsString(telemetry));
                        }
                    }
                }

                // 检查总流量限制
                if (!rateLimitService.allowDeviceMessage(deviceId, allData.toString().getBytes().length)) {
                    log.warn("设备[{}]批量数据流量超限", deviceId);
                    return;
                }

                // 构建批量消息
                HttpBatchTelemetryMessage batchMessage = new HttpBatchTelemetryMessage();
                batchMessage.setDeviceId(deviceId);
                batchMessage.setDataList(telemetryList);
                batchMessage.setTimestamp(Instant.now().toEpochMilli());
                batchMessage.setCount(validCount);

                // TODO: 批量发送到Kafka或转发到数据处理服务
                // sendBatchToDataProcessing(batchMessage);

                log.info("HTTP批量遥测数据处理完成: deviceId={}, validCount={}/{}",
                        deviceId, validCount, telemetryList.size());

            } catch (Exception e) {
                log.error("处理HTTP批量遥测数据异常: deviceId={}", deviceId, e);
            }
        });
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 验证设备访问令牌
     * 检查令牌是否有效且属于指定设备
     *
     * @param deviceId 设备ID
     * @param accessToken 访问令牌
     * @return 是否验证通过
     */
    private boolean validateAccessToken(String deviceId, String accessToken) {
        // TODO: 实现实际的令牌验证逻辑
        // 应该从Redis或数据库查询令牌信息

        // 模拟验证：令牌长度至少10位
        if (accessToken == null || accessToken.length() < 10) {
            return false;
        }

        // 实际生产环境应该：
        // 1. 从Redis缓存查询令牌
        // 2. 验证令牌是否过期
        // 3. 验证令牌绑定的设备ID是否匹配

        // 记录设备会话
        HttpDeviceSession session = deviceSessions.computeIfAbsent(deviceId, k -> {
            HttpDeviceSession newSession = new HttpDeviceSession();
            newSession.setDeviceId(deviceId);
            newSession.setLastAccessTime(Instant.now());
            return newSession;
        });
        session.setLastAccessTime(Instant.now());

        return true;
    }

    /**
     * 验证遥测数据格式
     *
     * @param message 遥测消息
     * @return 是否验证通过
     */
    private boolean validateTelemetryData(HttpTelemetryMessage message) {
        // 遥测数据验证：数据不能为空
        return message.getData() != null && !message.getData().isEmpty();
    }

    // ==================== 内部类定义 ====================

    /**
     * HTTP设备会话信息
     */
    private static class HttpDeviceSession {
        private String deviceId;
        private Instant lastAccessTime;
        private Map<String, Object> cachedAttributes;

        public String getDeviceId() { return deviceId; }
        public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
        public Instant getLastAccessTime() { return lastAccessTime; }
        public void setLastAccessTime(Instant lastAccessTime) { this.lastAccessTime = lastAccessTime; }
        public Map<String, Object> getCachedAttributes() { return cachedAttributes; }
        public void setCachedAttributes(Map<String, Object> cachedAttributes) { this.cachedAttributes = cachedAttributes; }
    }

    /**
     * HTTP遥测消息
     */
    private static class HttpTelemetryMessage {
        private String deviceId;
        private Map<String, Object> data;
        private Long timestamp;

        public String getDeviceId() { return deviceId; }
        public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
        public Map<String, Object> getData() { return data; }
        public void setData(Map<String, Object> data) { this.data = data; }
        public Long getTimestamp() { return timestamp; }
        public void setTimestamp(Long timestamp) { this.timestamp = timestamp; }
    }

    /**
     * HTTP属性消息
     */
    private static class HttpAttributesMessage {
        private String deviceId;
        private Map<String, Object> attributes;
        private Long timestamp;

        public String getDeviceId() { return deviceId; }
        public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
        public Map<String, Object> getAttributes() { return attributes; }
        public void setAttributes(Map<String, Object> attributes) { this.attributes = attributes; }
        public Long getTimestamp() { return timestamp; }
        public void setTimestamp(Long timestamp) { this.timestamp = timestamp; }
    }

    /**
     * HTTP批量遥测消息
     */
    private static class HttpBatchTelemetryMessage {
        private String deviceId;
        private List<Map<String, Object>> dataList;
        private Long timestamp;
        private Integer count;

        public String getDeviceId() { return deviceId; }
        public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
        public List<Map<String, Object>> getDataList() { return dataList; }
        public void setDataList(List<Map<String, Object>> dataList) { this.dataList = dataList; }
        public Long getTimestamp() { return timestamp; }
        public void setTimestamp(Long timestamp) { this.timestamp = timestamp; }
        public Integer getCount() { return count; }
        public void setCount(Integer count) { this.count = count; }
    }
}