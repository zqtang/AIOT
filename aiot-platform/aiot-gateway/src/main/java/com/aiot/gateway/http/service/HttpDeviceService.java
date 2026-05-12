package com.aiot.gateway.http.service;

/**
 * HTTP设备接入服务接口
 * 负责处理HTTP协议的设备数据上报和命令下发
 */
public interface HttpDeviceService {

    /**
     * 处理设备遥测数据上报
     * @param deviceId 设备ID
     * @param accessToken 访问令牌
     * @param telemetryData 遥测数据
     */
    void processTelemetry(String deviceId, String accessToken, java.util.Map<String, Object> telemetryData);

    /**
     * 处理设备属性上报
     * @param deviceId 设备ID
     * @param accessToken 访问令牌
     * @param attributes 设备属性
     */
    void processAttributes(String deviceId, String accessToken, java.util.Map<String, Object> attributes);

    /**
     * 批量处理设备遥测数据
     * @param deviceId 设备ID
     * @param accessToken 访问令牌
     * @param telemetryList 遥测数据列表
     */
    void processTelemetryBatch(String deviceId, String accessToken, java.util.List<java.util.Map<String, Object>> telemetryList);
}