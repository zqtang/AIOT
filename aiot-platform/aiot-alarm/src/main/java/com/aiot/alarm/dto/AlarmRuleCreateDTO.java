package com.aiot.alarm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 创建告警规则请求DTO
 */
@Data
public class AlarmRuleCreateDTO {
    
    /**
     * 规则名称
     */
    @NotBlank(message = "规则名称不能为空")
    @Size(max = 100, message = "规则名称长度不能超过100个字符")
    private String ruleName;
    
    /**
     * 设备分组ID
     */
    private Long deviceGroupId;
    
    /**
     * 指标名称
     */
    @NotBlank(message = "指标名称不能为空")
    private String metricName;
    
    /**
     * 条件类型
     */
    @NotBlank(message = "条件类型不能为空")
    private String conditionType;
    
    /**
     * 阈值
     */
    @NotNull(message = "阈值不能为空")
    private Double thresholdValue;
    
    /**
     * 严重程度
     */
    private String severity = "WARNING";
    
    /**
     * 消息模板
     */
    @Size(max = 500, message = "消息模板长度不能超过500个字符")
    private String messageTemplate;
    
    /**
     * 是否启用
     */
    private Integer enabled = 1;
    
    /**
     * 告警抑制时间（秒）
     */
    private Integer suppressDuration = 60;
}