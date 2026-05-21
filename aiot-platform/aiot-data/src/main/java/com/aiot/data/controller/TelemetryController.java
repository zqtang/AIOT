package com.aiot.data.controller;

import com.aiot.common.core.result.Result;
import com.aiot.data.model.AggregationData;
import com.aiot.data.model.TelemetryData;
import com.aiot.data.model.TelemetryPoint;
import com.aiot.data.service.TelemetryService;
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
 * 遥测数据控制器
 * 提供设备遥测数据的RESTful API接口
 * 支持数据上报、查询、聚合计算等操作
 */
@Tag(name = "遥测数据管理")
@RestController
@RequestMapping("/api/telemetry")
@RequiredArgsConstructor
@Slf4j
public class TelemetryController {

    /**
     * 遥测数据服务
     */
    private final TelemetryService telemetryService;

    /**
     * 上报单个遥测数据点
     *
     * @param deviceId 设备唯一标识符
     * @param point   遥测数据点
     * @return 操作结果
     */
    @Operation(summary = "上报单个遥测数据点")
    @PostMapping("/device/{deviceId}/point")
    public Result<Void> reportPoint(
            @Parameter(description = "设备ID") @PathVariable String deviceId,
            @RequestBody TelemetryPoint point) {
        telemetryService.reportPoint(deviceId, point);
        return Result.success("数据点上报成功");
    }

    /**
     * 批量上报遥测数据点
     *
     * @param deviceId 设备唯一标识符
     * @param points  遥测数据点列表
     * @return 操作结果
     */
    @Operation(summary = "批量上报遥测数据点")
    @PostMapping("/device/{deviceId}/points")
    public Result<Void> reportPoints(
            @Parameter(description = "设备ID") @PathVariable String deviceId,
            @RequestBody List<TelemetryPoint> points) {
        telemetryService.reportPoints(deviceId, points);
        return Result.success("批量数据上报成功");
    }

    /**
     * 上报遥测数据包
     *
     * @param data 遥测数据包
     * @return 操作结果
     */
    @Operation(summary = "上报遥测数据包")
    @PostMapping("/data")
    public Result<Void> reportData(@RequestBody TelemetryData data) {
        telemetryService.reportData(data);
        return Result.success("遥测数据包上报成功");
    }

    /**
     * 查询设备时序数据
     *
     * @param deviceId    设备ID
     * @param measurement 指标名称（可选）
     * @param startTime   开始时间
     * @param endTime     结束时间
     * @param limit       返回记录数限制
     * @return 遥测数据点列表
     */
    @Operation(summary = "查询设备时序数据")
    @GetMapping("/device/{deviceId}/timeseries")
    public Result<List<TelemetryPoint>> queryTimeSeriesData(
            @Parameter(description = "设备ID") @PathVariable String deviceId,
            @Parameter(description = "指标名称") @RequestParam(required = false) String measurement,
            @Parameter(description = "开始时间") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @Parameter(description = "返回记录数") @RequestParam(required = false, defaultValue = "1000") Integer limit) {

        Instant start = startTime != null ? startTime.toInstant(ZoneOffset.of("+8")) : Instant.EPOCH;
        Instant end = endTime != null ? endTime.toInstant(ZoneOffset.of("+8")) : Instant.now();

        List<TelemetryPoint> points = telemetryService.queryTimeSeriesData(
                deviceId, measurement, start, end, limit);

        return Result.success(points);
    }

    /**
     * 查询设备最新数据
     *
     * @param deviceId 设备ID
     * @return 最新遥测数据点列表
     */
    @Operation(summary = "查询设备最新数据")
    @GetMapping("/device/{deviceId}/latest")
    public Result<List<TelemetryPoint>> queryLatestData(
            @Parameter(description = "设备ID") @PathVariable String deviceId) {
        List<TelemetryPoint> points = telemetryService.queryLatestData(deviceId);
        return Result.success(points);
    }

    /**
     * 查询指定指标的设备最新数据
     *
     * @param deviceId    设备ID
     * @param measurement 指标名称
     * @return 最新遥测数据点
     */
    @Operation(summary = "查询指定指标的最新数据")
    @GetMapping("/device/{deviceId}/measurement/{measurement}/latest")
    public Result<TelemetryPoint> queryLatestDataByMeasurement(
            @Parameter(description = "设备ID") @PathVariable String deviceId,
            @Parameter(description = "指标名称") @PathVariable String measurement) {
        TelemetryPoint point = telemetryService.queryLatestData(deviceId, measurement);
        return Result.success(point);
    }

    /**
     * 查询设备聚合数据
     *
     * @param deviceId         设备ID
     * @param measurement      指标名称
     * @param aggregationType 聚合类型：MEAN、SUM、COUNT、MIN、MAX、FIRST、LAST
     * @param startTime        开始时间
     * @param endTime          结束时间
     * @param windowInterval   窗口间隔（如：1m、1h、1d）
     * @return 聚合数据结果
     */
    @Operation(summary = "查询设备聚合数据")
    @GetMapping("/device/{deviceId}/measurement/{measurement}/aggregation")
    public Result<AggregationData> queryAggregationData(
            @Parameter(description = "设备ID") @PathVariable String deviceId,
            @Parameter(description = "指标名称") @PathVariable String measurement,
            @Parameter(description = "聚合类型") @RequestParam String aggregationType,
            @Parameter(description = "开始时间") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @Parameter(description = "窗口间隔") @RequestParam(required = false) String windowInterval) {

        Instant start = startTime != null ? startTime.toInstant(ZoneOffset.of("+8")) : Instant.EPOCH;
        Instant end = endTime != null ? endTime.toInstant(ZoneOffset.of("+8")) : Instant.now();

        AggregationData data = telemetryService.queryAggregationData(
                deviceId, measurement, aggregationType, start, end, windowInterval);

        return Result.success(data);
    }

    /**
     * 批量查询多设备最新数据
     *
     * @param deviceIds 设备ID列表
     * @return 各设备最新遥测数据点列表
     */
    @Operation(summary = "批量查询多设备最新数据")
    @PostMapping("/devices/latest")
    public Result<List<TelemetryPoint>> queryLatestDataBatch(
            @Parameter(description = "设备ID列表") @RequestBody List<String> deviceIds) {
        List<TelemetryPoint> points = telemetryService.queryLatestDataBatch(deviceIds);
        return Result.success(points);
    }

    /**
     * 获取设备数据统计信息
     *
     * @param deviceId    设备ID
     * @param measurement 指标名称（可选）
     * @param startTime   统计开始时间
     * @param endTime     统计结束时间
     * @return 数据点数量
     */
    @Operation(summary = "获取设备数据统计信息")
    @GetMapping("/device/{deviceId}/count")
    public Result<Long> getDataPointCount(
            @Parameter(description = "设备ID") @PathVariable String deviceId,
            @Parameter(description = "指标名称") @RequestParam(required = false) String measurement,
            @Parameter(description = "开始时间") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {

        Instant start = startTime != null ? startTime.toInstant(ZoneOffset.of("+8")) : Instant.EPOCH;
        Instant end = endTime != null ? endTime.toInstant(ZoneOffset.of("+8")) : Instant.now();

        Long count = telemetryService.getDataPointCount(deviceId, measurement, start, end);
        return Result.success(count);
    }

    /**
     * 删除设备历史数据
     *
     * @param deviceId    设备ID
     * @param measurement 指标名称（可选，为空表示所有指标）
     * @param startTime   删除开始时间
     * @param endTime     删除结束时间
     * @return 操作结果
     */
    @Operation(summary = "删除设备历史数据")
    @DeleteMapping("/device/{deviceId}/data")
    public Result<Void> deleteDeviceData(
            @Parameter(description = "设备ID") @PathVariable String deviceId,
            @Parameter(description = "指标名称") @RequestParam(required = false) String measurement,
            @Parameter(description = "开始时间") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {

        Instant start = startTime.toInstant(ZoneOffset.of("+8"));
        Instant end = endTime.toInstant(ZoneOffset.of("+8"));

        telemetryService.deleteDeviceData(deviceId, measurement, start, end);
        return Result.success("历史数据删除成功");
    }

    /**
     * 健康检查
     *
     * @return 服务状态
     */
    @Operation(summary = "健康检查")
    @GetMapping("/health")
    public Result<Boolean> healthCheck() {
        boolean healthy = telemetryService.healthCheck();
        if (healthy) {
            return Result.success(true);
        } else {
            return Result.error("数据服务不可用");
        }
    }
}