package com.aiot.data.controller;

import com.aiot.common.core.result.Result;
import com.aiot.data.service.DeviceAttributeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 设备属性控制器
 * 提供设备属性的RESTful API接口
 * 支持属性的增删改查操作
 */
@Tag(name = "设备属性管理")
@RestController
@RequestMapping("/api/device/attribute")
@RequiredArgsConstructor
@Slf4j
public class DeviceAttributeController {

    /**
     * 设备属性服务
     */
    private final DeviceAttributeService deviceAttributeService;

    /**
     * 获取设备所有属性
     *
     * @param deviceId 设备ID
     * @return 设备属性映射
     */
    @Operation(summary = "获取设备所有属性")
    @GetMapping("/device/{deviceId}")
    public Result<Map<String, String>> getAttributes(
            @Parameter(description = "设备ID") @PathVariable String deviceId) {
        Map<String, String> attributes = deviceAttributeService.getAttributes(deviceId);
        return Result.success(attributes);
    }

    /**
     * 获取指定属性值
     *
     * @param deviceId      设备ID
     * @param attributeName 属性名称
     * @return 属性值
     */
    @Operation(summary = "获取指定属性值")
    @GetMapping("/device/{deviceId}/attribute/{attributeName}")
    public Result<String> getAttribute(
            @Parameter(description = "设备ID") @PathVariable String deviceId,
            @Parameter(description = "属性名称") @PathVariable String attributeName) {
        var attribute = deviceAttributeService.getAttribute(deviceId, attributeName);
        if (attribute.isPresent()) {
            return Result.success(attribute.get());
        }
        return Result.error("属性不存在");
    }

    /**
     * 保存设备属性
     *
     * @param deviceId      设备ID
     * @param attributeName 属性名称
     * @param attributeValue 属性值
     * @return 操作结果
     */
    @Operation(summary = "保存设备属性")
    @PostMapping("/device/{deviceId}/attribute/{attributeName}")
    public Result<Void> saveAttribute(
            @Parameter(description = "设备ID") @PathVariable String deviceId,
            @Parameter(description = "属性名称") @PathVariable String attributeName,
            @Parameter(description = "属性值") @RequestParam String attributeValue) {
        deviceAttributeService.saveAttribute(deviceId, attributeName, attributeValue);
        return Result.success("属性保存成功");
    }

    /**
     * 批量保存设备属性
     *
     * @param deviceId   设备ID
     * @param attributes 属性映射
     * @return 操作结果
     */
    @Operation(summary = "批量保存设备属性")
    @PostMapping("/device/{deviceId}")
    public Result<Void> saveAttributes(
            @Parameter(description = "设备ID") @PathVariable String deviceId,
            @RequestBody Map<String, String> attributes) {
        deviceAttributeService.saveAttributes(deviceId, attributes);
        return Result.success("属性批量保存成功");
    }

    /**
     * 删除设备属性
     *
     * @param deviceId      设备ID
     * @param attributeName 属性名称
     * @return 操作结果
     */
    @Operation(summary = "删除设备属性")
    @DeleteMapping("/device/{deviceId}/attribute/{attributeName}")
    public Result<Void> deleteAttribute(
            @Parameter(description = "设备ID") @PathVariable String deviceId,
            @Parameter(description = "属性名称") @PathVariable String attributeName) {
        deviceAttributeService.deleteAttribute(deviceId, attributeName);
        return Result.success("属性删除成功");
    }

    /**
     * 批量删除设备属性
     *
     * @param deviceId       设备ID
     * @param attributeNames 属性名称列表
     * @return 操作结果
     */
    @Operation(summary = "批量删除设备属性")
    @DeleteMapping("/device/{deviceId}")
    public Result<Void> deleteAttributes(
            @Parameter(description = "设备ID") @PathVariable String deviceId,
            @Parameter(description = "属性名称列表") @RequestBody List<String> attributeNames) {
        deviceAttributeService.deleteAttributes(deviceId, attributeNames);
        return Result.success("属性批量删除成功");
    }

    /**
     * 清空设备所有属性
     *
     * @param deviceId 设备ID
     * @return 操作结果
     */
    @Operation(summary = "清空设备所有属性")
    @DeleteMapping("/device/{deviceId}/all")
    public Result<Void> clearAttributes(
            @Parameter(description = "设备ID") @PathVariable String deviceId) {
        deviceAttributeService.clearAttributes(deviceId);
        return Result.success("属性已全部清空");
    }

    /**
     * 检查属性是否存在
     *
     * @param deviceId      设备ID
     * @param attributeName 属性名称
     * @return 是否存在
     */
    @Operation(summary = "检查属性是否存在")
    @GetMapping("/device/{deviceId}/attribute/{attributeName}/exists")
    public Result<Boolean> hasAttribute(
            @Parameter(description = "设备ID") @PathVariable String deviceId,
            @Parameter(description = "属性名称") @PathVariable String attributeName) {
        boolean exists = deviceAttributeService.hasAttribute(deviceId, attributeName);
        return Result.success(exists);
    }

    /**
     * 获取设备属性数量
     *
     * @param deviceId 设备ID
     * @return 属性数量
     */
    @Operation(summary = "获取设备属性数量")
    @GetMapping("/device/{deviceId}/count")
    public Result<Long> getAttributeCount(
            @Parameter(description = "设备ID") @PathVariable String deviceId) {
        Long count = deviceAttributeService.getAttributeCount(deviceId);
        return Result.success(count);
    }

    /**
     * 批量获取多设备属性
     *
     * @param deviceIds 设备ID列表
     * @return 各设备属性映射
     */
    @Operation(summary = "批量获取多设备属性")
    @PostMapping("/devices")
    public Result<Map<String, Map<String, String>>> getAttributesBatch(
            @Parameter(description = "设备ID列表") @RequestBody List<String> deviceIds) {
        Map<String, Map<String, String>> result = deviceAttributeService.getAttributesBatch(deviceIds);
        return Result.success(result);
    }
}