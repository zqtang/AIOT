package com.aiot.alarm.entity;

import com.aiot.common.core.base.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 告警规则实体类
 * 用于存储告警规则配置信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("alarm_rule")
public class AlarmRule extends BaseEntity {
    
    /**
     * 规则名称
     */
    private String ruleName;
    
    /**
     * 设备分组ID（可为空，表示所有设备）
     */
    private Long deviceGroupId;
    
    /**
     * 指标名称（如：temperature, humidity）
     */
    private String metricName;
    
    /**
     * 条件类型：GT-大于，LT-小于，EQ-等于，NE-不等于，GE-大于等于，LE-小于等于
     */
    private String conditionType;
    
    /**
     * 阈值
     */
    private Double thresholdValue;
    
    /**
     * 严重程度：INFO-信息，WARNING-警告，CRITICAL-严重，EMERGENCY-紧急
     */
    private String severity;
    
    /**
     * 消息模板
     */
    private String messageTemplate;
    
    /**
     * 是否启用：0-禁用，1-启用
     */
    private Integer enabled;
    
    /**
     * 告警抑制时间（秒）
     */
    private Integer suppressDuration;
}