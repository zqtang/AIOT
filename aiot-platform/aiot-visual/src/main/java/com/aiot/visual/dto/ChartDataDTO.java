package com.aiot.visual.dto;

import lombok.Data;

import java.util.List;

/**
 * 图表数据响应DTO
 */
@Data
public class ChartDataDTO {
    
    /**
     * 设备ID
     */
    private String deviceId;
    
    /**
     * 设备名称
     */
    private String deviceName;
    
    /**
     * 时间戳列表
     */
    private List<Long> timestamps;
    
    /**
     * 指标数据映射（指标名 -> 数值列表）
     */
    private java.util.Map<String, List<Double>> metrics;
}