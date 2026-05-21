package com.aiot.alarm.dto;

import lombok.Data;

/**
 * 告警统计DTO
 */
@Data
public class AlarmStatisticsDTO {
    
    private String severity;
    
    private Long count;
    
    private String timePeriod;
}