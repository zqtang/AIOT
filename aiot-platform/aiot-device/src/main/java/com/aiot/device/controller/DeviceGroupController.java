package com.aiot.device.controller;

import com.aiot.device.dto.*;
import com.aiot.device.service.DeviceGroupService;
import com.aiot.device.common.core.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 设备分组管理控制器
 * 提供设备分组相关的RESTful API接口
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/device/group")
@Tag(name = "设备分组管理", description = "设备分组CRUD、分组下的设备管理")
public class DeviceGroupController {

    private final DeviceGroupService deviceGroupService;

    /**
     * 创建设备分组
     * @param dto 创建设备分组请求参数
     * @return 分组ID
     */
    @PostMapping
    @Operation(summary = "创建设备分组", description = "创建设备分组")
    public Result<Long> createDeviceGroup(@Validated @RequestBody DeviceGroupCreateDTO dto) {
        return Result.success(deviceGroupService.createDeviceGroup(dto));
    }

    /**
     * 更新设备分组
     * @param id 分组ID
     * @param dto 更新设备分组请求参数
     * @return 无
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新设备分组", description = "更新设备分组信息")
    public Result<Void> updateDeviceGroup(@PathVariable Long id, @Validated @RequestBody DeviceGroupUpdateDTO dto) {
        dto.setId(id);
        deviceGroupService.updateDeviceGroup(dto);
        return Result.success();
    }

    /**
     * 删除设备分组
     * @param id 分组ID
     * @return 无
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除设备分组", description = "删除指定设备分组")
    public Result<Void> deleteDeviceGroup(@PathVariable Long id) {
        deviceGroupService.deleteDeviceGroup(id);
        return Result.success();
    }

    /**
     * 获取设备分组详情
     * @param id 分组ID
     * @return 设备分组详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取设备分组详情", description = "根据ID获取设备分组详细信息")
    public Result<DeviceGroupDetailDTO> getDeviceGroup(@PathVariable Long id) {
        return Result.success(deviceGroupService.getDeviceGroup(id));
    }

    /**
     * 查询设备分组列表
     * @return 设备分组列表
     */
    @GetMapping
    @Operation(summary = "查询设备分组列表", description = "查询所有设备分组")
    public Result<List<DeviceGroupDetailDTO>> listDeviceGroups() {
        return Result.success(deviceGroupService.listDeviceGroups());
    }

    /**
     * 查询子分组列表
     * @param parentId 父分组ID
     * @return 子分组列表
     */
    @GetMapping("/children/{parentId}")
    @Operation(summary = "查询子分组列表", description = "查询指定父分组下的子分组")
    public Result<List<DeviceGroupDetailDTO>> listChildDeviceGroups(@PathVariable Long parentId) {
        return Result.success(deviceGroupService.listChildDeviceGroups(parentId));
    }

    /**
     * 查询分组下的设备列表
     * @param id 分组ID
     * @return 设备列表
     */
    @GetMapping("/{id}/devices")
    @Operation(summary = "查询分组下的设备列表", description = "查询指定分组下的所有设备")
    public Result<List<DeviceListDTO>> listDevicesByGroup(@PathVariable Long id) {
        return Result.success(deviceGroupService.listDevicesByGroup(id));
    }

    /**
     * 检查分组编码是否存在
     * @param groupCode 分组编码
     * @return 是否存在
     */
    @GetMapping("/check/{groupCode}")
    @Operation(summary = "检查分组编码", description = "检查分组编码是否已存在")
    public Result<Boolean> checkGroupCodeExists(@PathVariable String groupCode) {
        return Result.success(deviceGroupService.checkGroupCodeExists(groupCode));
    }
}