package com.aiot.data.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * 聚合数据模型
 * 用于存储时序数据的聚合计算结果
 * 支持多种聚合方式：MEAN、SUM、COUNT、MIN、MAX等
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AggregationData {

    /**
     * 设备唯一标识符
     */
    private String deviceId;

    /**
     * 指标/传感器标识
     * 例如：temperature、humidity等
     */
    private String measurement;

    /**
     * 聚合方式
     * 取值：MEAN、SUM、COUNT、MIN、MAX、FIRST、LAST
     */
    private String aggregationType;

    /**
     * 聚合结果值
     * 根据聚合类型返回相应的计算结果
     */
    private Double value;

    /**
     * 聚合时间窗口开始时间
     * 本次聚合计算的时间范围起点
     */
    private Instant startTime;

    /**
     * 聚合时间窗口结束时间
     * 本次聚合计算的时间范围终点
     */
    private Instant endTime;

    /**
     * 数据点数量
     * 聚合计算所使用的数据点总数
     */
    private Long pointCount;

    /**
     * 租户标识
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
     * 获取聚合类型
     *
     * @return 聚合类型
     */
    public String getAggregationType() {
        return aggregationType;
    }

    /**
     * 设置聚合类型
     *
     * @param aggregationType 聚合类型
     */
    public void setAggregationType(String aggregationType) {
        this.aggregationType = aggregationType;
    }

    /**
     * 获取聚合结果值
     *
     * @return 聚合结果
     */
    public Double getValue() {
        return value;
    }

    /**
     * 设置聚合结果值
     *
     * @param value 聚合结果
     */
    public void setValue(Double value) {
        this.value = value;
    }

    /**
     * 获取开始时间
     *
     * @return 开始时间
     */
    public Instant getStartTime() {
        return startTime;
    }

    /**
     * 设置开始时间
     *
     * @param startTime 开始时间
     */
    public void setStartTime(Instant startTime) {
        this.startTime = startTime;
    }

    /**
     * 获取结束时间
     *
     * @return 结束时间
     */
    public Instant getEndTime() {
        return endTime;
    }

    /**
     * 设置结束时间
     *
     * @param endTime 结束时间
     */
    public void setEndTime(Instant endTime) {
        this.endTime = endTime;
    }

    /**
     * 获取数据点数量
     *
     * @return 数据点数量
     */
    public Long getPointCount() {
        return pointCount;
    }

    /**
     * 设置数据点数量
     *
     * @param pointCount 数据点数量
     */
    public void setPointCount(Long pointCount) {
        this.pointCount = pointCount;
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