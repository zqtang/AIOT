package com.aiot.rule.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 规则链详情响应DTO
 */
@Data
public class RuleChainDetailDTO {
    
    /**
     * 规则链ID
     */
    private Long id;
    
    /**
     * 规则链名称
     */
    private String chainName;
    
    /**
     * 规则链配置JSON
     */
    private String chainJson;
    
    /**
     * 是否启用：0-禁用，1-启用
     */
    private Integer enabled;
    
    /**
     * 规则链描述
     */
    private String description;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}