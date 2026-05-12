package com.aiot.device.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 设备详情响应DTO
 * 用于返回设备详细信息
 */
@Data
@Schema(description = "设备详情响应")
public class DeviceDetailDTO {

    /**
     * 设备ID
     */
    @Schema(description = "设备ID")
    private Long id;

    /**
     * 租户ID
     */
    @Schema(description = "租户ID")
    private Long tenantId;

    /**
     * 设备名称
     */
    @Schema(description = "设备名称")
    private String deviceName;

    /**
     * 设备类型
     */
    @Schema(description = "设备类型")
    private String deviceType;

    /**
     * 协议类型
     */
    @Schema(description = "协议类型")
    private String protocolType;

    /**
     * 设备序列号
     */
    @Schema(description = "设备序列号")
    private String deviceSn;

    /**
     * 设备状态：0-离线，1-在线，2-禁用
     */
    @Schema(description = "设备状态：0-离线，1-在线，2-禁用")
    private Integer status;

    /**
     * 设备分组ID
     */
    @Schema(description = "设备分组ID")
    private Long groupId;

    /**
     * 分组名称
     */
    @Schema(description = "分组名称")
    private String groupName;

    /**
     * 设备标签
     */
    @Schema(description = "设备标签")
    private String tags;

    /**
     * 设备属性
     */
    @Schema(description = "设备属性")
    private String attributes;

    /**
     * 设备凭证
     */
    @Schema(description = "设备凭证")
    private String accessToken;

    /**
     * 最后活跃时间
     */
    @Schema(description = "最后活跃时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastActiveTime;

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
    @Schema(description = "设备描述")
    private String description;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}