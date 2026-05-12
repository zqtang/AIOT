package com.aiot.device.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.Size;

/**
 * 设备更新请求DTO
 * 用于更新设备信息时的请求参数封装
 */
@Data
@Schema(description = "更新设备请求")
public class DeviceUpdateDTO {

    /**
     * 设备ID
     */
    @Schema(description = "设备ID")
    private Long id;

    /**
     * 设备名称
     */
    @Size(max = 100, message = "设备名称长度不能超过100个字符")
    @Schema(description = "设备名称")
    private String deviceName;

    /**
     * 设备类型
     */
    @Size(max = 50, message = "设备类型长度不能超过50个字符")
    @Schema(description = "设备类型，如：传感器、执行器、控制器")
    private String deviceType;

    /**
     * 协议类型
     */
    @Schema(description = "协议类型：MQTT、HTTP、MODBUS、OPCUA")
    private String protocolType;

    /**
     * 设备序列号
     */
    @Size(max = 100, message = "设备序列号长度不能超过100个字符")
    @Schema(description = "设备序列号")
    private String deviceSn;

    /**
     * 设备分组ID
     */
    @Schema(description = "设备分组ID")
    private Long groupId;

    /**
     * 设备状态：0-离线，1-在线，2-禁用
     */
    @Schema(description = "设备状态：0-离线，1-在线，2-禁用")
    private Integer status;

    /**
     * 设备标签
     */
    @Schema(description = "设备标签，JSON格式")
    private String tags;

    /**
     * 设备属性
     */
    @Schema(description = "设备属性，JSON格式")
    private String attributes;

    /**
     * 设备IP地址
     */
    @Schema(description = "设备IP地址")
    private String ipAddress;

    /**
     * 设备固件版本
     */
    @Schema(description = "设备固件版本")
    private String firmwareVersion;

    /**
     * 设备描述
     */
    @Size(max = 500, message = "设备描述长度不能超过500个字符")
    @Schema(description = "设备描述")
    private String description;
}