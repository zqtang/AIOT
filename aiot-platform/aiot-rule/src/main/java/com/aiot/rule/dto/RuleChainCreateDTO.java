package com.aiot.rule.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 创建规则链请求DTO
 */
@Data
public class RuleChainCreateDTO {
    
    /**
     * 规则链名称
     */
    @NotBlank(message = "规则链名称不能为空")
    @Size(max = 100, message = "规则链名称长度不能超过100个字符")
    private String chainName;
    
    /**
     * 规则链配置JSON
     */
    @NotBlank(message = "规则链配置不能为空")
    private String chainJson;
    
    /**
     * 是否启用：0-禁用，1-启用
     */
    private Integer enabled = 1;
    
    /**
     * 规则链描述
     */
    @Size(max = 500, message = "规则链描述长度不能超过500个字符")
    private String description;
}