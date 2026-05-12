package com.aiot.device.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.Size;

/**
 * 设备分组更新请求DTO
 * 用于更新设备分组信息时的请求参数封装
 */
@Data
@Schema(description = "更新设备分组请求")
public class DeviceGroupUpdateDTO {

    /**
     * 分组ID
     */
    @Schema(description = "分组ID")
    private Long id;

    /**
     * 分组名称
     */
    @Size(max = 50, message = "分组名称长度不能超过50个字符")
    @Schema(description = "分组名称")
    private String groupName;

    /**
     * 分组编码
     */
    @Size(max = 50, message = "分组编码长度不能超过50个字符")
    @Schema(description = "分组编码")
    private String groupCode;

    /**
     * 父分组ID
     */
    @Schema(description = "父分组ID")
    private Long parentId;

    /**
     * 分组描述
     */
    @Size(max = 200, message = "分组描述长度不能超过200个字符")
    @Schema(description = "分组描述")
    private String description;

    /**
     * 排序号
     */
    @Schema(description = "排序号")
    private Integer sortOrder;

    /**
     * 分组状态：0-禁用，1-启用
     */
    @Schema(description = "分组状态：0-禁用，1-启用")
    private Integer status;
}