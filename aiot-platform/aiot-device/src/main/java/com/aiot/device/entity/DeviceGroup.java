package com.aiot.device.entity;

import com.aiot.device.common.core.base.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 设备分组实体类
 * 用于设备分组管理，如按照区域、功能等维度对设备进行分组
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("device_group")
public class DeviceGroup extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 分组ID，唯一标识
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 租户ID，用于多租户隔离
     */
    private Long tenantId;

    /**
     * 分组名称
     */
    private String groupName;

    /**
     * 分组编码，唯一标识
     */
    private String groupCode;

    /**
     * 父分组ID，用于支持多级分组
     */
    private Long parentId;

    /**
     * 分组描述
     */
    private String description;

    /**
     * 排序号
     */
    private Integer sortOrder;

    /**
     * 分组状态：0-禁用，1-启用
     */
    private Integer status;
}