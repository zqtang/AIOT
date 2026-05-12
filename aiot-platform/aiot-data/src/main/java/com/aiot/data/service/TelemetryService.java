package com.aiot.data.service;

import com.aiot.data.model.AggregationData;
import com.aiot.data.model.TelemetryData;
import com.aiot.data.model.TelemetryPoint;

import java.time.Instant;
import java.util.List;

/**
 * 遥测数据服务接口
 * 定义设备遥测数据的写入、查询和管理操作
 * 面向设备数据采集场景，提供完整的数据管理能力
 */
public interface TelemetryService {

    /**
     * 上报单个遥测数据点
     * 设备通过API上报单个传感器数据
     *
     * @param deviceId 设备唯一标识符
     * @param point    遥测数据点
     */
    void reportPoint(String deviceId, TelemetryPoint point);

    /**
     * 批量上报遥测数据点
     * 设备一次上报多条遥测数据
     *
     * @param deviceId 设备唯一标识符
     * @param points   遥测数据点列表
     */
    void reportPoints(String deviceId, List<TelemetryPoint> points);

    /**
     * 上报遥测数据
     * 包含多个数据点的遥测数据包
     *
     * @param data 遥测数据
     */
    void reportData(TelemetryData data);

    /**
     * 查询设备时序数据
     * 根据时间范围查询设备的遥测历史数据
     *
     * @param deviceId    设备唯一标识符
     * @param measurement 指标名称（传null表示所有指标）
     * @param startTime   查询开始时间
     * @param endTime     查询结束时间
     * @param limit       返回记录数限制
     * @return 遥测数据点列表
     */
    List<TelemetryPoint> queryTimeSeriesData(String deviceId, String measurement,
                                              Instant startTime, Instant endTime, Integer limit);

    /**
     * 查询设备最新数据
     * 获取设备各指标的最近一次上报值
     *
     * @param deviceId 设备唯一标识符
     * @return 最新遥测数据点列表
     */
    List<TelemetryPoint> queryLatestData(String deviceId);

    /**
     * 查询指定指标的设备最新数据
     *
     * @param deviceId    设备唯一标识符
     * @param measurement 指标名称
     * @return 最新遥测数据点
     */
    TelemetryPoint queryLatestData(String deviceId, String measurement);

    /**
     * 查询设备聚合数据
     * 对指定时间范围内的数据进行聚合计算
     *
     * @param deviceId         设备唯一标识符
     * @param measurement      指标名称
     * @param aggregationType  聚合类型：MEAN、SUM、COUNT、MIN、MAX、FIRST、LAST
     * @param startTime        查询开始时间
     * @param endTime          查询结束时间
     * @param windowInterval   窗口间隔（如：1m、1h、1d）
     * @return 聚合数据结果
     */
    AggregationData queryAggregationData(String deviceId, String measurement,
                                          String aggregationType, Instant startTime,
                                          Instant endTime, String windowInterval);

    /**
     * 批量查询多设备最新数据
     *
     * @param deviceIds 设备ID列表
     * @return 各设备最新遥测数据点列表
     */
    List<TelemetryPoint> queryLatestDataBatch(List<String> deviceIds);

    /**
     * 获取设备数据统计信息
     *
     * @param deviceId    设备唯一标识符
     * @param measurement 指标名称（传null表示所有指标）
     * @param startTime   统计开始时间
     * @param endTime     统计结束时间
     * @return 数据点数量
     */
    Long getDataPointCount(String deviceId, String measurement, Instant startTime, Instant endTime);

    /**
     * 删除设备历史数据
     * 用于数据清理或隐私保护
     *
     * @param deviceId    设备唯一标识符
     * @param measurement 指标名称（传null表示所有指标）
     * @param startTime   删除开始时间
     * @param endTime     删除结束时间
     */
    void deleteDeviceData(String deviceId, String measurement, Instant startTime, Instant endTime);

    /**
     * 检查数据服务健康状态
     *
     * @return true表示服务正常，false表示服务异常
     */
    boolean healthCheck();
}