package com.aiot.user.entity;

import com.aiot.common.core.base.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 权限实体类
 * 用于存储系统权限信息，支持细粒度权限控制
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_permission")
public class SysPermission extends BaseEntity {
    
    /**
     * 权限名称
     */
    private String permissionName;
    
    /**
     * 权限编码（唯一标识）
     */
    private String permissionCode;
    
    /**
     * 权限类型：1-菜单，2-按钮，3-API
     */
    private Integer type;
    
    /**
     * 父权限ID
     */
    private Long parentId;
    
    /**
     * 菜单路径（用于路由）
     */
    private String path;
    
    /**
     * 权限描述
     */
    private String description;
}