package com.aiot.visual.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 创建仪表盘请求DTO
 */
@Data
public class DashboardCreateDTO {
    
    /**
     * 仪表盘名称
     */
    @NotBlank(message = "仪表盘名称不能为空")
    @Size(max = 100, message = "仪表盘名称长度不能超过100个字符")
    private String dashboardName;
    
    /**
     * 仪表盘配置JSON
     */
    @NotBlank(message = "仪表盘配置不能为空")
    private String dashboardJson;
    
    /**
     * 是否公开：0-私有，1-公开
     */
    private Integer isPublic = 0;
    
    /**
     * 仪表盘描述
     */
    @Size(max = 500, message = "仪表盘描述长度不能超过500个字符")
    private String description;
    
    /**
     * 排序号
     */
    private Integer sortOrder = 0;
}