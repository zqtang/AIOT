package com.aiot.gateway.mqtt.service;

/**
 * MQTT设备接入服务
 * 负责处理MQTT协议的设备连接、消息收发、认证授权
 */
public interface MqttDeviceService {

    /**
     * 处理设备连接
     * @param deviceId 设备ID
     * @param username 用户名
     * @param password 密码
     * @return 是否允许连接
     */
    boolean handleDeviceConnect(String deviceId, String username, String password);

    /**
     * 处理设备断开连接
     * @param deviceId 设备ID
     */
    void handleDeviceDisconnect(String deviceId);

    /**
     * 处理设备遥测数据上报
     * @param deviceId 设备ID
     * @param payload 数据载荷
     */
    void handleTelemetry(String deviceId, String payload);

    /**
     * 处理设备属性上报
     * @param deviceId 设备ID
     * @param payload 属性载荷
     */
    void handleAttributes(String deviceId, String payload);

    /**
     * 下发RPC命令到设备
     * @param deviceId 设备ID
     * @param method 方法名
     * @param params 参数
     * @return 命令ID
     */
    String sendRpcCommand(String deviceId, String method, Object params);
}