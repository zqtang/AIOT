package com.aiot.device.controller;

import com.aiot.device.dto.*;
import com.aiot.device.service.DeviceService;
import com.aiot.device.common.core.result.Result;
import com.aiot.device.common.core.page.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 设备管理控制器
 * 提供设备相关的RESTful API接口
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/device")
@Tag(name = "设备管理", description = "设备注册、分组、标签、状态监控等")
public class DeviceController {

    private final DeviceService deviceService;

    /**
     * 创建设备
     * 注册新设备到平台
     * @param dto 创建设备请求参数
     * @return 设备ID
     */
    @PostMapping
    @Operation(summary = "创建设备", description = "注册新设备到平台")
    public Result<Long> createDevice(@Validated @RequestBody DeviceCreateDTO dto) {
        return Result.success(deviceService.createDevice(dto));
    }

    /**
     * 更新设备
     * 更新指定设备的信息
     * @param id 设备ID
     * @param dto 更新设备请求参数
     * @return 无
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新设备", description = "更新设备信息")
    public Result<Void> updateDevice(@PathVariable Long id, @Validated @RequestBody DeviceUpdateDTO dto) {
        dto.setId(id);
        deviceService.updateDevice(dto);
        return Result.success();
    }

    /**
     * 删除设备
     * 删除指定设备
     * @param id 设备ID
     * @return 无
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除设备", description = "删除指定设备")
    public Result<Void> deleteDevice(@PathVariable Long id) {
        deviceService.deleteDevice(id);
        return Result.success();
    }

    /**
     * 获取设备详情
     * 根据设备ID获取设备详细信息
     * @param id 设备ID
     * @return 设备详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取设备详情", description = "根据ID获取设备详细信息")
    public Result<DeviceDetailDTO> getDevice(@PathVariable Long id) {
        return Result.success(deviceService.getDevice(id));
    }

    /**
     * 查询设备列表
     * 分页查询设备列表，支持按名称模糊搜索和状态过滤
     * @param deviceName 设备名称（可选，用于模糊搜索）
     * @param status 设备状态（可选，0-离线，1-在线，2-禁用）
     * @param pageNum 页码（默认1）
     * @param pageSize 每页数量（默认10）
     * @return 设备分页列表
     */
    @GetMapping
    @Operation(summary = "查询设备列表", description = "分页查询设备列表")
    public Result<PageResult<DeviceListDTO>> listDevices(
            @RequestParam(required = false) String deviceName,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(deviceService.listDevices(deviceName, status, pageNum, pageSize));
    }

    /**
     * 根据分组查询设备列表
     * 查询指定分组的设备列表
     * @param groupId 分组ID
     * @return 设备列表
     */
    @GetMapping("/group/{groupId}")
    @Operation(summary = "按分组查询设备", description = "查询指定分组的设备列表")
    public Result<List<DeviceListDTO>> listDevicesByGroup(@PathVariable Long groupId) {
        return Result.success(deviceService.listDevicesByGroup(groupId));
    }

    /**
     * 重置设备凭证
     * 重新生成设备访问凭证
     * @param id 设备ID
     * @return 新凭证
     */
    @PostMapping("/{id}/credentials")
    @Operation(summary = "重置设备凭证", description = "重新生成设备访问凭证")
    public Result<String> resetCredentials(@PathVariable Long id) {
        return Result.success(deviceService.resetCredentials(id));
    }

    /**
     * 批量更新设备状态
     * 批量修改设备状态
     * @param ids 设备ID列表
     * @param status 新状态
     * @return 无
     */
    @PutMapping("/batch/status")
    @Operation(summary = "批量更新设备状态", description = "批量修改设备状态")
    public Result<Void> batchUpdateDeviceStatus(@RequestParam List<Long> ids, @RequestParam Integer status) {
        deviceService.batchUpdateDeviceStatus(ids, status);
        return Result.success();
    }
}