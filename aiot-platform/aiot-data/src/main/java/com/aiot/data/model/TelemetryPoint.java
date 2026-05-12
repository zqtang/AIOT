package com.aiot.data.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

/**
 * 遥测数据点模型
 * 表示一个设备上报的单个数据点
 * 包含设备标识、指标标识、数据值和时间戳
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TelemetryPoint {

    /**
     * 设备唯一标识符
     * 用于标识数据来源于哪个设备
     */
    private String deviceId;

    /**
     * 指标/传感器标识
     * 例如：temperature、humidity、pressure等
     */
    private String measurement;

    /**
     * 数据点值
     * 支持多种数据类型：数字（温度、湿度）、字符串（状态）等
     */
    private Object value;

    /**
     * 时间戳
     * 数据产生的时间，UTC时区
     * 如果为null，则使用服务器当前时间
     */
    private Instant timestamp;

    /**
     * 标签集合
     * 用于数据筛选和分组
     * 例如：location=Beijing、device_type=sensor
     */
    private Map<String, String> tags;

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
     * 获取指标名称
     *
     * @return 指标名称
     */
    public String getMeasurement() {
        return measurement;
    }

    /**
     * 设置指标名称
     *
     * @param measurement 指标名称
     */
    public void setMeasurement(String measurement) {
        this.measurement = measurement;
    }

    /**
     * 获取数据值
     *
     * @return 数据值（可能是数字、字符串等）
     */
    public Object getValue() {
        return value;
    }

    /**
     * 设置数据值
     *
     * @param value 数据值
     */
    public void setValue(Object value) {
        this.value = value;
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
     * 获取标签集合
     *
     * @return 标签映射
     */
    public Map<String, String> getTags() {
        return tags;
    }

    /**
     * 设置标签集合
     *
     * @param tags 标签映射
     */
    public void setTags(Map<String, String> tags) {
        this.tags = tags;
    }
}