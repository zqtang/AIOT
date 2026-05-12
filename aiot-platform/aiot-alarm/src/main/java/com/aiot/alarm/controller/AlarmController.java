package com.aiot.alarm.controller;

import com.aiot.alarm.dto.AlarmRuleCreateDTO;
import com.aiot.alarm.dto.AlarmRuleDetailDTO;
import com.aiot.alarm.dto.AlarmRecordDetailDTO;
import com.aiot.alarm.dto.AlarmStatisticsDTO;
import com.aiot.alarm.service.AlarmService;
import com.aiot.common.core.result.Result;
import com.aiot.common.core.page.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 告警管理控制器
 * 提供告警规则和告警记录的RESTful API接口
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/alarm")
@Tag(name = "告警管理", description = "告警规则管理和告警记录查询")
public class AlarmController {
    
    private final AlarmService alarmService;
    
    /**
     * 创建告警规则
     */
    @PostMapping("/rule")
    @Operation(summary = "创建告警规则", description = "创建新告警规则")
    public Result<Long> createAlarmRule(@Valid @RequestBody AlarmRuleCreateDTO dto) {
        return Result.success(alarmService.createAlarmRule(dto));
    }
    
    /**
     * 更新告警规则
     */
    @PutMapping("/rule/{id}")
    @Operation(summary = "更新告警规则", description = "更新告警规则配置")
    public Result<Void> updateAlarmRule(@PathVariable Long id, @Valid @RequestBody AlarmRuleCreateDTO dto) {
        alarmService.updateAlarmRule(id, dto);
        return Result.success();
    }
    
    /**
     * 删除告警规则
     */
    @DeleteMapping("/rule/{id}")
    @Operation(summary = "删除告警规则", description = "删除指定告警规则")
    public Result<Void> deleteAlarmRule(@PathVariable Long id) {
        alarmService.deleteAlarmRule(id);
        return Result.success();
    }
    
    /**
     * 获取告警规则详情
     */
    @GetMapping("/rule/{id}")
    @Operation(summary = "获取告警规则详情", description = "根据ID获取告警规则详细信息")
    public Result<AlarmRuleDetailDTO> getAlarmRule(@PathVariable Long id) {
        return Result.success(alarmService.getAlarmRule(id));
    }
    
    /**
     * 查询告警规则列表
     */
    @GetMapping("/rule")
    @Operation(summary = "查询告警规则列表", description = "分页查询告警规则列表")
    public Result<PageResult<AlarmRuleDetailDTO>> listAlarmRules(
            @RequestParam(required = false) String ruleName,
            @RequestParam(required = false) Integer enabled,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(alarmService.listAlarmRules(ruleName, enabled, pageNum, pageSize));
    }
    
    /**
     * 查询告警记录列表
     */
    @GetMapping("/record")
    @Operation(summary = "查询告警记录", description = "分页查询告警记录列表")
    public Result<PageResult<AlarmRecordDetailDTO>> listAlarmRecords(
            @RequestParam(required = false) String deviceId,
            @RequestParam(required = false) String severity,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(alarmService.listAlarmRecords(deviceId, severity, status, pageNum, pageSize));
    }
    
    /**
     * 确认告警
     */
    @PutMapping("/record/{id}/acknowledge")
    @Operation(summary = "确认告警", description = "确认指定告警")
    public Result<Void> acknowledgeAlarm(@PathVariable Long id, @RequestParam Long userId) {
        alarmService.acknowledgeAlarm(id, userId);
        return Result.success();
    }
    
    /**
     * 清除告警
     */
    @PutMapping("/record/{id}/clear")
    @Operation(summary = "清除告警", description = "清除指定告警")
    public Result<Void> clearAlarm(@PathVariable Long id) {
        alarmService.clearAlarm(id);
        return Result.success();
    }
    
    /**
     * 获取告警统计
     */
    @GetMapping("/statistics")
    @Operation(summary = "获取告警统计", description = "获取告警统计数据")
    public Result<List<AlarmStatisticsDTO>> getAlarmStatistics(
            @RequestParam Long startTime,
            @RequestParam Long endTime) {
        return Result.success(alarmService.getAlarmStatistics(startTime, endTime));
    }
}