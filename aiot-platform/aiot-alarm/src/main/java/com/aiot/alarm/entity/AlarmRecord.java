package com.aiot.alarm.entity;

import com.aiot.common.core.base.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 告警事件实体类
 * 用于存储告警触发记录
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("alarm_record")
public class AlarmRecord extends BaseEntity {
    
    /**
     * 设备ID
     */
    private String deviceId;
    
    /**
     * 设备名称
     */
    private String deviceName;
    
    /**
     * 告警规则ID
     */
    private Long ruleId;
    
    /**
     * 告警规则名称
     */
    private String ruleName;
    
    /**
     * 指标名称
     */
    private String metricName;
    
    /**
     * 指标值
     */
    private Double metricValue;
    
    /**
     * 阈值
     */
    private Double thresholdValue;
    
    /**
     * 严重程度
     */
    private String severity;
    
    /**
     * 告警消息
     */
    private String message;
    
    /**
     * 告警状态：ACTIVE-活跃，ACKNOWLEDGED-已确认，CLEARED-已清除
     */
    private String status;
    
    /**
     * 确认时间
     */
    private java.time.LocalDateTime acknowledgeTime;
    
    /**
     * 确认人
     */
    private Long acknowledgeBy;
    
    /**
     * 清除时间
     */
    private java.time.LocalDateTime clearTime;
}