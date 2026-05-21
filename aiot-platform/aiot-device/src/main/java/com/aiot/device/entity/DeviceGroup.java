package com.aiot.device.entity;

import com.aiot.device.common.core.base.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;

/**
 * 设备分组实体类
 * 用于设备分组管理，如按照区域、功能等维度对设备进行分组
 */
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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTenantId() {
        return tenantId;
    }

    public void setTenantId(Long tenantId) {
        this.tenantId = tenantId;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public String getGroupCode() {
        return groupCode;
    }

    public void setGroupCode(String groupCode) {
        this.groupCode = groupCode;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}