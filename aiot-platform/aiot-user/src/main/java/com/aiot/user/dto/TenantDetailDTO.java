package com.aiot.user.dto;

import lombok.Data;

/**
 * 租户详情DTO
 */
@Data
public class TenantDetailDTO {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 租户编码
     */
    private String tenantCode;

    /**
     * 租户名称
     */
    private String tenantName;

    /**
     * 租户类型 - 1:平台租户 2:企业租户 3:个人租户
     */
    private Integer tenantType;

    /**
     * 租户类型名称
     */
    private String tenantTypeName;

    /**
     * 联系人姓名
     */
    private String contactName;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 联系邮箱
     */
    private String contactEmail;

    /**
     * 租户地址
     */
    private String address;

    /**
     * 租户logo URL
     */
    private String logoUrl;

    /**
     * 租户状态 - 0:禁用 1:正常 2:过期
     */
    private Integer status;

    /**
     * 租户状态名称
     */
    private String statusName;

    /**
     * 租户有效期开始时间
     */
    private String expireStart;

    /**
     * 租户有效期结束时间
     */
    private String expireEnd;

    /**
     * 用户数量上限
     */
    private Integer userLimit;

    /**
     * 设备数量上限
     */
    private Integer deviceLimit;

    /**
     * 存储空间上限(MB)
     */
    private Long storageLimit;

    /**
     * 当前用户数量
     */
    private Integer userCount;

    /**
     * 当前设备数量
     */
    private Integer deviceCount;

    /**
     * 描述信息
     */
    private String description;

    /**
     * 创建时间
     */
    private String createTime;
}