package com.aiot.user.dto;

import lombok.Data;

/**
 * 角色信息DTO
 */
@Data
public class RoleDTO {

    /**
     * 角色ID
     */
    private Long id;

    /**
     * 角色编码
     */
    private String roleCode;

    /**
     * 角色名称
     */
    private String roleName;

    /**
     * 角色类型 - 1:系统角色 2:租户角色
     */
    private Integer roleType;

    /**
     * 角色类型名称
     */
    private String roleTypeName;

    /**
     * 角色状态 - 0:禁用 1:正常
     */
    private Integer status;

    /**
     * 角色状态名称
     */
    private String statusName;

    /**
     * 排序号
     */
    private Integer sortOrder;
}