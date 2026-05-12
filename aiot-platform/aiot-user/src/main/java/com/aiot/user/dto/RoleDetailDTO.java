package com.aiot.user.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 角色详情响应DTO
 */
@Data
public class RoleDetailDTO {
    
    /**
     * 角色ID
     */
    private Long id;
    
    /**
     * 角色名称
     */
    private String roleName;
    
    /**
     * 角色编码
     */
    private String roleCode;
    
    /**
     * 角色描述
     */
    private String description;
    
    /**
     * 角色状态
     */
    private Integer status;
    
    /**
     * 是否为系统预置角色：0-否，1-是
     */
    private Integer isSystem;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}