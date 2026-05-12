package com.aiot.data.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * 遥测数据模型
 * 表示设备一次上报的多条遥测数据
 * 包含设备标识、时间戳和多个数据点
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TelemetryData {

    /**
     * 设备唯一标识符
     * 用于标识数据来源于哪个设备
     */
    private String deviceId;

    /**
     * 数据点时间戳
     * 所有数据点共用的时间戳
     * 如果为null，则使用服务器当前时间
     */
    private Instant timestamp;

    /**
     * 遥测数据点列表
     * 包含多个指标的数据值
     * 例如：温度、湿度、压力等
     */
    private List<TelemetryPoint> points;

    /**
     * 附加属性集合
     * 用于存储额外的上下文信息
     * 例如：设备型号、位置信息等
     */
    private Map<String, String> attributes;

    /**
     * 租户标识
     * 用于多租户数据隔离
     */
    private Long tenantId;

    /**
     * 获取设备ID
     *
     * @return 设备标识
     */
    public String getDeviceId() {
        return deviceId;
    }

    /**
     * 设置设备ID
     *
     * @param deviceId 设备标识
     */
    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    /**
     * 获取时间戳
     *
     * @return 时间戳
     */
    public Instant getTimestamp() {
        return timestamp;
    }

    /**
     * 设置时间戳
     *
     * @param timestamp 时间戳
     */
    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * 获取数据点列表
     *
     * @return 数据点列表
     */
    public List<TelemetryPoint> getPoints() {
        return points;
    }

    /**
     * 设置数据点列表
     *
     * @param points 数据点列表
     */
    public void setPoints(List<TelemetryPoint> points) {
        this.points = points;
    }

    /**
     * 获取附加属性
     *
     * @return 属性映射
     */
    public Map<String, String> getAttributes() {
        return attributes;
    }

    /**
     * 设置附加属性
     *
     * @param attributes 属性映射
     */
    public void setAttributes(Map<String, String> attributes) {
        this.attributes = attributes;
    }

    /**
     * 获取租户标识
     *
     * @return 租户ID
     */
    public Long getTenantId() {
        return tenantId;
    }

    /**
     * 设置租户标识
     *
     * @param tenantId 租户ID
     */
    public void setTenantId(Long tenantId) {
        this.tenantId = tenantId;
    }
}