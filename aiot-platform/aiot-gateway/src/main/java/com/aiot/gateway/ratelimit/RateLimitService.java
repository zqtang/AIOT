package com.aiot.gateway.ratelimit;

/**
 * 流量控制服务接口
 * 实现设备级别和系统级别的流量控制
 *
 * 支持：
 * 1. 设备级别流量限制 - 控制单个设备的消息发送频率
 * 2. 系统级别流量限制 - 控制整个网关的请求处理能力
 * 3. 配额管理 - 管理设备和系统的使用配额
 */
public interface RateLimitService {

    /**
     * 检查设备是否可以发送消息
     * 根据设备的流量配额和使用情况判断是否允许发送
     *
     * @param deviceId 设备ID
     * @param messageSize 消息大小（字节）
     * @return 是否允许发送
     */
    boolean allowDeviceMessage(String deviceId, int messageSize);

    /**
     * 检查系统是否可以处理请求
     * 根据系统的整体负载和容量判断是否允许处理
     *
     * @param requestSize 请求数量
     * @return 是否允许处理
     */
    boolean allowSystemRequest(int requestSize);

    /**
     * 获取设备当前使用配额
     * 返回设备在当前时间窗口内已使用的消息配额
     *
     * @param deviceId 设备ID
     * @return 已使用配额
     */
    long getDeviceUsedQuota(String deviceId);

    /**
     * 获取设备配额限制
     * 返回设备在当前时间窗口内的最大消息配额
     *
     * @param deviceId 设备ID
     * @return 配额限制
     */
    long getDeviceQuotaLimit(String deviceId);

    /**
     * 重置设备配额
     * 清除设备的已使用配额，重新开始计算
     *
     * @param deviceId 设备ID
     */
    void resetDeviceQuota(String deviceId);

    /**
     * 获取系统当前使用配额
     * 返回系统在当前时间窗口内已处理的请求配额
     *
     * @return 已使用配额
     */
    long getSystemUsedQuota();

    /**
     * 获取系统配额限制
     * 返回系统在当前时间窗口内的最大请求配额
     *
     * @return 配额限制
     */
    long getSystemQuotaLimit();
}