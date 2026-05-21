package com.aiot.user.entity;

import com.aiot.common.core.base.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tenant")
public class Tenant extends BaseEntity {

    private String tenantCode;

    private String tenantName;

    private Integer tenantType;

    private String contactName;

    private String contactPhone;

    private String contactEmail;

    private String address;

    private String logoUrl;

    private Integer status;

    private String expireStart;

    private String expireEnd;

    private Integer userLimit;

    private Integer deviceLimit;

    private Long storageLimit;

    private Integer userCount;

    private Integer deviceCount;

    private String description;
}