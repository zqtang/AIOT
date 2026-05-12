package com.aiot.device.entity;

import com.aiot.device.common.core.base.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 设备实体类
 * 用于存储设备基本信息，包括设备名称、类型、协议、状态等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("device")
public class Device extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 设备ID，唯一标识
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 租户ID，用于多租户隔离
     */
    private Long tenantId;

    /**
     * 设备名称，用于展示
     */
    private String deviceName;

    /**
     * 设备类型，如：传感器、执行器、控制器等
     */
    private String deviceType;

    /**
     * 协议类型：MQTT、HTTP、MODBUS、OPCUA
     */
    private String protocolType;

    /**
     * 设备序列号，用于设备唯一标识
     */
    private String deviceSn;

    /**
     * 设备状态：0-离线，1-在线，2-禁用
     */
    private Integer status;

    /**
     * 设备分组ID，用于分组管理
     */
    private Long groupId;

    /**
     * 设备标签，JSON格式存储
     */
    private String tags;

    /**
     * 设备属性，JSON格式存储
     */
    private String attributes;

    /**
     * 设备凭证（AccessToken）
     */
    private String accessToken;

    /**
     * 最后活跃时间
     */
    private LocalDateTime lastActiveTime;

    /**
     * 设备IP地址
     */
    private String ipAddress;

    /**
     * 设备固件版本
     */
    private String firmwareVersion;

    /**
     * 设备描述
     */
    private String description;
}