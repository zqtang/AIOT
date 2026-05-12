package com.aiot.visual.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 仪表盘详情响应DTO
 */
@Data
public class DashboardDetailDTO {
    
    /**
     * 仪表盘ID
     */
    private Long id;
    
    /**
     * 仪表盘名称
     */
    private String dashboardName;
    
    /**
     * 仪表盘配置JSON
     */
    private String dashboardJson;
    
    /**
     * 是否公开
     */
    private Integer isPublic;
    
    /**
     * 仪表盘描述
     */
    private String description;
    
    /**
     * 排序号
     */
    private Integer sortOrder;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}