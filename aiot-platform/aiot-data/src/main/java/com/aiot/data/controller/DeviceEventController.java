package com.aiot.data.controller;

import com.aiot.common.core.result.Result;
import com.aiot.data.service.DeviceEventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

/**
 * 设备事件控制器
 * 提供设备事件的RESTful API接口
 * 支持事件的记录、查询和管理操作
 */
@Tag(name = "设备事件管理")
@RestController
@RequestMapping("/api/device/event")
@RequiredArgsConstructor
@Slf4j
public class DeviceEventController {

    /**
     * 设备事件服务
     */
    private final DeviceEventService deviceEventService;

    /**
     * 记录设备事件
     *
     * @param deviceId  设备ID
     * @param eventType 事件类型
     * @param eventData 事件数据（JSON格式）
     * @return 操作结果
     */
    @Operation(summary = "记录设备事件")
    @PostMapping("/device/{deviceId}")
    public Result<Void> recordEvent(
            @Parameter(description = "设备ID") @PathVariable String deviceId,
            @Parameter(description = "事件类型") @RequestParam String eventType,
            @Parameter(description = "事件数据") @RequestParam String eventData) {
        deviceEventService.recordEvent(deviceId, eventType, eventData);
        return Result.success("事件记录成功");
    }

    /**
     * 记录设备事件（带时间戳）
     *
     * @param deviceId  设备ID
     * @param eventType 事件类型
     * @param eventData 事件数据
     * @param timestamp 事件时间戳
     * @return 操作结果
     */
    @Operation(summary = "记录设备事件（带时间戳）")
    @PostMapping("/device/{deviceId}/with-timestamp")
    public Result<Void> recordEventWithTimestamp(
            @Parameter(description = "设备ID") @PathVariable String deviceId,
            @Parameter(description = "事件类型") @RequestParam String eventType,
            @Parameter(description = "事件数据") @RequestParam String eventData,
            @Parameter(description = "事件时间戳") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime timestamp) {
        Instant instant = timestamp.toInstant(ZoneOffset.of("+8"));
        deviceEventService.recordEvent(deviceId, eventType, eventData, instant);
        return Result.success("事件记录成功");
    }

    /**
     * 查询设备事件列表
     *
     * @param deviceId  设备ID
     * @param eventType 事件类型（可选）
     * @param startTime 查询开始时间
     * @param endTime   查询结束时间
     * @param limit     返回记录数限制
     * @return 事件列表
     */
    @Operation(summary = "查询设备事件列表")
    @GetMapping("/device/{deviceId}")
    public Result<List<DeviceEventService.DeviceEvent>> queryEvents(
            @Parameter(description = "设备ID") @PathVariable String deviceId,
            @Parameter(description = "事件类型") @RequestParam(required = false) String eventType,
            @Parameter(description = "开始时间") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @Parameter(description = "返回记录数") @RequestParam(required = false, defaultValue = "100") Integer limit) {

        Instant start = startTime != null ? startTime.toInstant(ZoneOffset.of("+8")) : Instant.EPOCH;
        Instant end = endTime != null ? endTime.toInstant(ZoneOffset.of("+8")) : Instant.now();

        List<DeviceEventService.DeviceEvent> events = deviceEventService.queryEvents(
                deviceId, eventType, start, end, limit);

        return Result.success(events);
    }

    /**
     * 查询设备最新事件
     *
     * @param deviceId 设备ID
     * @param limit    返回记录数限制
     * @return 最新事件列表
     */
    @Operation(summary = "查询设备最新事件")
    @GetMapping("/device/{deviceId}/latest")
    public Result<List<DeviceEventService.DeviceEvent>> queryLatestEvents(
            @Parameter(description = "设备ID") @PathVariable String deviceId,
            @Parameter(description = "返回记录数") @RequestParam(required = false, defaultValue = "10") Integer limit) {
        List<DeviceEventService.DeviceEvent> events = deviceEventService.queryLatestEvents(deviceId, limit);
        return Result.success(events);
    }

    /**
     * 获取设备事件数量
     *
     * @param deviceId  设备ID
     * @param eventType 事件类型（可选）
     * @param startTime 查询开始时间
     * @param endTime   查询结束时间
     * @return 事件数量
     */
    @Operation(summary = "获取设备事件数量")
    @GetMapping("/device/{deviceId}/count")
    public Result<Long> getEventCount(
            @Parameter(description = "设备ID") @PathVariable String deviceId,
            @Parameter(description = "事件类型") @RequestParam(required = false) String eventType,
            @Parameter(description = "开始时间") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {

        Instant start = startTime != null ? startTime.toInstant(ZoneOffset.of("+8")) : Instant.EPOCH;
        Instant end = endTime != null ? endTime.toInstant(ZoneOffset.of("+8")) : Instant.now();

        Long count = deviceEventService.getEventCount(deviceId, eventType, start, end);
        return Result.success(count);
    }

    /**
     * 删除设备事件
     *
     * @param deviceId  设备ID
     * @param eventType 事件类型（可选）
     * @param startTime 删除开始时间
     * @param endTime   删除结束时间
     * @return 操作结果
     */
    @Operation(summary = "删除设备事件")
    @DeleteMapping("/device/{deviceId}")
    public Result<Void> deleteEvents(
            @Parameter(description = "设备ID") @PathVariable String deviceId,
            @Parameter(description = "事件类型") @RequestParam(required = false) String eventType,
            @Parameter(description = "开始时间") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {

        Instant start = startTime.toInstant(ZoneOffset.of("+8"));
        Instant end = endTime.toInstant(ZoneOffset.of("+8"));

        deviceEventService.deleteEvents(deviceId, eventType, start, end);
        return Result.success("事件删除成功");
    }
}