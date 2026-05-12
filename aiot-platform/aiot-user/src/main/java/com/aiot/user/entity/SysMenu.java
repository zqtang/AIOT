package com.aiot.user.entity;

import com.aiot.common.core.base.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 菜单实体类
 * 用于存储系统菜单信息，支持动态菜单渲染
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_menu")
public class SysMenu extends BaseEntity {
    
    /**
     * 菜单名称
     */
    private String menuName;
    
    /**
     * 菜单编码（唯一标识）
     */
    private String menuCode;
    
    /**
     * 父菜单ID
     */
    private Long parentId;
    
    /**
     * 菜单类型：1-目录，2-菜单，3-按钮
     */
    private Integer type;
    
    /**
     * 菜单路径（路由地址）
     */
    private String path;
    
    /**
     * 组件路径（前端组件位置）
     */
    private String component;
    
    /**
     * 菜单图标
     */
    private String icon;
    
    /**
     * 排序号
     */
    private Integer sortOrder;
    
    /**
     * 是否显示：0-隐藏，1-显示
     */
    private Integer visible;
    
    /**
     * 是否缓存：0-不缓存，1-缓存
     */
    private Integer keepAlive;
    
    /**
     * 权限标识（用于权限控制）
     */
    private String permission;
}