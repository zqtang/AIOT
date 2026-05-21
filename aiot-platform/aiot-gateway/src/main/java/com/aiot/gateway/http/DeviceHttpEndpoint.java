package com.aiot.gateway.http;

import com.aiot.gateway.http.service.HttpDeviceService;
import com.aiot.common.core.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.web.bind.annotation.*;
import java.util.Map;

/**
 * HTTP设备接入端点
 * 提供RESTful API供HTTP协议设备接入使用
 *
 * 提供以下功能：
 * 1. 设备遥测数据上报
 * 2. 设备属性上报
 * 3. 批量数据上报
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
@Slf4j
@Tag(name = "HTTP设备接入", description = "提供HTTP协议设备数据上报和命令下发接口")
public class DeviceHttpEndpoint {

    /**
     * HTTP设备服务
     */
    private final HttpDeviceService httpDeviceService;

    /**
     * 设备遥测数据上报
     * 设备通过HTTP POST请求上报遥测数据
     *
     * 请求路径: POST /api/v1/devices/{deviceId}/telemetry
     * 请求头: X-Access-Token: 设备访问令牌
     * 请求体: JSON格式的遥测数据 {"temperature": 25.5, "humidity": 60}
     *
     * @param deviceId 设备ID
     * @param accessToken 访问令牌（从请求头获取）
     * @param telemetryData 遥测数据
     * @return 统一响应结果
     */
    @PostMapping("/devices/{deviceId}/telemetry")
    @Operation(summary = "上报遥测数据",
               description = "设备上报传感器数据到平台，支持单条数据上报")
    public Result<Void> postTelemetry(
            @PathVariable String deviceId,
            @RequestHeader("X-Access-Token") String accessToken,
            @RequestBody Map<String, Object> telemetryData) {

        // 参数日志记录
        if (log.isDebugEnabled()) {
            log.debug("收到遥测数据上报请求: deviceId={}, data={}",
                    deviceId, telemetryData);
        }

        // 调用服务处理遥测数据
        httpDeviceService.processTelemetry(deviceId, accessToken, telemetryData);

        return Result.success();
    }

    /**
     * 设备属性上报
     * 设备上报当前属性状态
     *
     * 请求路径: POST /api/v1/devices/{deviceId}/attributes
     * 请求头: X-Access-Token: 设备访问令牌
     * 请求体: JSON格式的属性数据 {"firmware_version": "1.0.0", "status": "online"}
     *
     * @param deviceId 设备ID
     * @param accessToken 访问令牌（从请求头获取）
     * @param attributes 设备属性
     * @return 统一响应结果
     */
    @PostMapping("/devices/{deviceId}/attributes")
    @Operation(summary = "上报设备属性",
               description = "设备上报当前属性状态，如固件版本、运行状态等")
    public Result<Void> postAttributes(
            @PathVariable String deviceId,
            @RequestHeader("X-Access-Token") String accessToken,
            @RequestBody Map<String, Object> attributes) {

        // 参数日志记录
        if (log.isDebugEnabled()) {
            log.debug("收到属性上报请求: deviceId={}, attributes={}",
                    deviceId, attributes);
        }

        // 调用服务处理属性数据
        httpDeviceService.processAttributes(deviceId, accessToken, attributes);

        return Result.success();
    }

    /**
     * 批量数据上报
     * 设备批量上报多条遥测数据
     *
     * 请求路径: POST /api/v1/devices/{deviceId}/telemetry/batch
     * 请求头: X-Access-Token: 设备访问令牌
     * 请求体: JSON数组格式的遥测数据列表
     * [
     *   {"temperature": 25.5, "humidity": 60, "timestamp": 1234567890},
     *   {"temperature": 26.0, "humidity": 58, "timestamp": 1234567891}
     * ]
     *
     * @param deviceId 设备ID
     * @param accessToken 访问令牌（从请求头获取）
     * @param telemetryList 遥测数据列表
     * @return 统一响应结果
     */
    @PostMapping("/devices/{deviceId}/telemetry/batch")
    @Operation(summary = "批量上报遥测数据",
               description = "设备批量上报多条遥测数据，适用于高频数据采集场景")
    public Result<Void> postTelemetryBatch(
            @PathVariable String deviceId,
            @RequestHeader("X-Access-Token") String accessToken,
            @RequestBody java.util.List<Map<String, Object>> telemetryList) {

        // 参数日志记录
        if (log.isDebugEnabled()) {
            log.debug("收到批量遥测数据上报请求: deviceId={}, count={}",
                    deviceId, telemetryList != null ? telemetryList.size() : 0);
        }

        // 调用服务处理批量遥测数据
        httpDeviceService.processTelemetryBatch(deviceId, accessToken, telemetryList);

        return Result.success();
    }
}