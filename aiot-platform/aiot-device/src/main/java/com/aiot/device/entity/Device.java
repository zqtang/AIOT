package com.aiot.device.entity;

import com.aiot.device.common.core.base.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;

import java.time.LocalDateTime;

/**
 * 设备实体类
 * 用于存储设备基本信息，包括设备名称、类型、协议、状态等
 */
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

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }

    public String getProtocolType() {
        return protocolType;
    }

    public void setProtocolType(String protocolType) {
        this.protocolType = protocolType;
    }

    public String getDeviceSn() {
        return deviceSn;
    }

    public void setDeviceSn(String deviceSn) {
        this.deviceSn = deviceSn;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Long getGroupId() {
        return groupId;
    }

    public void setGroupId(Long groupId) {
        this.groupId = groupId;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public String getAttributes() {
        return attributes;
    }

    public void setAttributes(String attributes) {
        this.attributes = attributes;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public LocalDateTime getLastActiveTime() {
        return lastActiveTime;
    }

    public void setLastActiveTime(LocalDateTime lastActiveTime) {
        this.lastActiveTime = lastActiveTime;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getFirmwareVersion() {
        return firmwareVersion;
    }

    public void setFirmwareVersion(String firmwareVersion) {
        this.firmwareVersion = firmwareVersion;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}