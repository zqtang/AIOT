package com.aiot.device.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 设备分组详情响应DTO
 * 用于返回设备分组详细信息
 */
@Data
@Schema(description = "设备分组详情响应")
public class DeviceGroupDetailDTO {

    /**
     * 分组ID
     */
    @Schema(description = "分组ID")
    private Long id;

    /**
     * 租户ID
     */
    @Schema(description = "租户ID")
    private Long tenantId;

    /**
     * 分组名称
     */
    @Schema(description = "分组名称")
    private String groupName;

    /**
     * 分组编码
     */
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

    /**
     * 设备数量
     */
    @Schema(description = "设备数量")
    private Integer deviceCount;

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