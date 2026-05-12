package com.aiot.visual.entity;

import com.aiot.common.core.base.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 仪表盘实体类
 * 用于存储仪表盘配置信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dashboard")
public class Dashboard extends BaseEntity {
    
    /**
     * 仪表盘名称
     */
    private String dashboardName;
    
    /**
     * 仪表盘配置JSON
     */
    private String dashboardJson;
    
    /**
     * 是否公开：0-私有，1-公开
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
}