package com.aiot.alarm.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 告警规则详情响应DTO
 */
@Data
public class AlarmRuleDetailDTO {
    
    /**
     * 规则ID
     */
    private Long id;
    
    /**
     * 规则名称
     */
    private String ruleName;
    
    /**
     * 设备分组ID
     */
    private Long deviceGroupId;
    
    /**
     * 设备分组名称
     */
    private String deviceGroupName;
    
    /**
     * 指标名称
     */
    private String metricName;
    
    /**
     * 条件类型
     */
    private String conditionType;
    
    /**
     * 条件类型文本
     */
    private String conditionTypeText;
    
    /**
     * 阈值
     */
    private Double thresholdValue;
    
    /**
     * 严重程度
     */
    private String severity;
    
    /**
     * 严重程度文本
     */
    private String severityText;
    
    /**
     * 消息模板
     */
    private String messageTemplate;
    
    /**
     * 是否启用
     */
    private Integer enabled;
    
    /**
     * 告警抑制时间（秒）
     */
    private Integer suppressDuration;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}