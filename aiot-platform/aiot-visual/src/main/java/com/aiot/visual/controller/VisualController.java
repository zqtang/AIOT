package com.aiot.visual.controller;

import com.aiot.visual.dto.ChartDataDTO;
import com.aiot.visual.dto.DashboardCreateDTO;
import com.aiot.visual.dto.DashboardDetailDTO;
import com.aiot.visual.service.DashboardService;
import com.aiot.common.core.result.Result;
import com.aiot.common.core.page.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 可视化控制器
 * 提供仪表盘和图表数据的RESTful API接口
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/visual")
@Tag(name = "可视化", description = "仪表盘管理和图表数据查询")
public class VisualController {
    
    private final DashboardService dashboardService;
    
    /**
     * 创建仪表盘
     */
    @PostMapping("/dashboard")
    @Operation(summary = "创建仪表盘", description = "创建新仪表盘")
    public Result<Long> createDashboard(@Valid @RequestBody DashboardCreateDTO dto) {
        return Result.success(dashboardService.createDashboard(dto));
    }
    
    /**
     * 更新仪表盘
     */
    @PutMapping("/dashboard/{id}")
    @Operation(summary = "更新仪表盘", description = "更新仪表盘配置")
    public Result<Void> updateDashboard(@PathVariable Long id, @Valid @RequestBody DashboardCreateDTO dto) {
        dashboardService.updateDashboard(id, dto);
        return Result.success();
    }
    
    /**
     * 删除仪表盘
     */
    @DeleteMapping("/dashboard/{id}")
    @Operation(summary = "删除仪表盘", description = "删除指定仪表盘")
    public Result<Void> deleteDashboard(@PathVariable Long id) {
        dashboardService.deleteDashboard(id);
        return Result.success();
    }
    
    /**
     * 获取仪表盘详情
     */
    @GetMapping("/dashboard/{id}")
    @Operation(summary = "获取仪表盘详情", description = "根据ID获取仪表盘详细信息")
    public Result<DashboardDetailDTO> getDashboard(@PathVariable Long id) {
        return Result.success(dashboardService.getDashboard(id));
    }
    
    /**
     * 查询仪表盘列表
     */
    @GetMapping("/dashboard")
    @Operation(summary = "查询仪表盘列表", description = "分页查询仪表盘列表")
    public Result<PageResult<DashboardDetailDTO>> listDashboards(
            @RequestParam(required = false) String dashboardName,
            @RequestParam(required = false) Integer isPublic,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(dashboardService.listDashboards(dashboardName, isPublic, pageNum, pageSize));
    }
    
    /**
     * 查询图表数据
     */
    @GetMapping("/chart")
    @Operation(summary = "查询图表数据", description = "查询设备指标的时序数据")
    public Result<ChartDataDTO> queryChartData(
            @RequestParam String deviceId,
            @RequestParam List<String> metricNames,
            @RequestParam Long startTime,
            @RequestParam Long endTime,
            @RequestParam(defaultValue = "5m") String interval) {
        return Result.success(dashboardService.queryChartData(deviceId, metricNames, startTime, endTime, interval));
    }
    
    /**
     * 获取设备实时数据
     */
    @GetMapping("/realtime/{deviceId}")
    @Operation(summary = "获取实时数据", description = "获取设备的实时数据")
    public Result<Map<String, Object>> getDeviceRealTimeData(@PathVariable String deviceId) {
        return Result.success(dashboardService.getDeviceRealTimeData(deviceId));
    }
    
    /**
     * 获取统计数据
     */
    @GetMapping("/statistics")
    @Operation(summary = "获取统计数据", description = "获取指定类型的统计数据")
    public Result<Map<String, Object>> getStatistics(
            @RequestParam String type,
            @RequestParam Long startTime,
            @RequestParam Long endTime) {
        return Result.success(dashboardService.getStatistics(type, startTime, endTime));
    }
}