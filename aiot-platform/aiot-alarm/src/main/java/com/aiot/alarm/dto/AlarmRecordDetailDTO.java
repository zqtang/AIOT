package com.aiot.alarm.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 告警记录详情DTO
 */
@Data
public class AlarmRecordDetailDTO {
    
    private Long id;
    
    private String deviceId;
    
    private String deviceName;
    
    private Long ruleId;
    
    private String ruleName;
    
    private String metricName;
    
    private Double metricValue;
    
    private Double thresholdValue;
    
    private String severity;
    
    private String message;
    
    private String status;
    
    private LocalDateTime acknowledgeTime;
    
    private Long acknowledgeBy;
    
    private LocalDateTime clearTime;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}