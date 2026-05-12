package com.aiot.device.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 设备分组创建请求DTO
 * 用于创建设备分组时的请求参数封装
 */
@Data
@Schema(description = "创建设备分组请求")
public class DeviceGroupCreateDTO {

    /**
     * 分组名称
     */
    @NotBlank(message = "分组名称不能为空")
    @Size(max = 50, message = "分组名称长度不能超过50个字符")
    @Schema(description = "分组名称")
    private String groupName;

    /**
     * 分组编码
     */
    @NotBlank(message = "分组编码不能为空")
    @Size(max = 50, message = "分组编码长度不能超过50个字符")
    @Schema(description = "分组编码，用于唯一标识")
    private String groupCode;

    /**
     * 父分组ID
     */
    @Schema(description = "父分组ID，用于多级分组")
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