package com.aiot.user.entity;

import com.aiot.common.core.base.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 租户实体类
 * 用于存储租户信息，支持多租户架构
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tenant")
public class Tenant extends BaseEntity {
    
    /**
     * 租户名称
     */
    private String name;
    
    /**
     * 联系电话
     */
    private String phone;
    
    /**
     * 邮箱地址
     */
    private String email;
    
    /**
     * 租户状态：0-禁用，1-启用
     */
    private Integer status;
    
    /**
     * 租户描述
     */
    private String description;
    
    /**
     * 最大设备数
     */
    private Integer maxDevices;
    
    /**
     * 当前设备数
     */
    private Integer currentDevices;
}