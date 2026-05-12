package com.aiot.user.entity;

import com.aiot.common.core.base.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 角色实体类
 * 用于存储系统角色信息，支持RBAC权限管理
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_role")
public class SysRole extends BaseEntity {
    
    /**
     * 角色名称
     */
    private String roleName;
    
    /**
     * 角色编码（唯一标识）
     */
    private String roleCode;
    
    /**
     * 角色描述
     */
    private String description;
    
    /**
     * 角色状态：0-禁用，1-启用
     */
    private Integer status;
    
    /**
     * 是否为系统预置角色：0-否，1-是
     */
    private Integer isSystem;
}