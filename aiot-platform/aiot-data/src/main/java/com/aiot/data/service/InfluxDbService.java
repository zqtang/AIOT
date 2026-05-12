package com.aiot.data.service;

import com.aiot.data.model.AggregationData;
import com.aiot.data.model.TelemetryData;
import com.aiot.data.model.TelemetryPoint;

import java.time.Instant;
import java.util.List;

/**
 * InfluxDB时序数据库服务接口
 * 定义InfluxDB数据写入和查询的完整操作
 * 支持单点写入、批量写入、时序查询和聚合计算
 */
public interface InfluxDbService {

    /**
     * 写入单个遥测数据点
     * 用于低频数据写入场景
     *
     * @param point 遥测数据点
     */
    void writePoint(TelemetryPoint point);

    /**
     * 写入遥测数据
     * 单次调用写入多条数据点
     *
     * @param data 遥测数据（包含多个数据点）
     */
    void writeData(TelemetryData data);

    /**
     * 批量写入遥测数据点列表
     * 用于高频数据写入场景，自动进行批量优化
     *
     * @param points 遥测数据点列表
     */
    void writePoints(List<TelemetryPoint> points);

    /**
     * 查询时序数据
     * 根据设备ID、时间范围和指标名称查询原始数据
     *
     * @param deviceId    设备唯一标识符
     * @param measurement 指标名称（传null表示查询所有指标）
     * @param startTime   查询开始时间
     * @param endTime     查询结束时间
     * @param limit       返回记录数限制
     * @return 遥测数据点列表
     */
    List<TelemetryPoint> queryTimeSeriesData(String deviceId, String measurement,
                                              Instant startTime, Instant endTime, Integer limit);

    /**
     * 查询指定设备的最新数据
     * 返回每个指标的最新值
     *
     * @param deviceId 设备唯一标识符
     * @return 最新遥测数据点列表
     */
    List<TelemetryPoint> queryLatestData(String deviceId);

    /**
     * 查询指定设备和指标的的最新数据
     *
     * @param deviceId    设备唯一标识符
     * @param measurement 指标名称
     * @return 最新遥测数据点
     */
    TelemetryPoint queryLatestData(String deviceId, String measurement);

    /**
     * 查询聚合数据
     * 支持多种聚合方式：MEAN、SUM、COUNT、MIN、MAX、FIRST、LAST
     *
     * @param deviceId         设备唯一标识符
     * @param measurement      指标名称
     * @param aggregationType   聚合类型：MEAN、SUM、COUNT、MIN、MAX、FIRST、LAST
     * @param startTime        查询开始时间
     * @param endTime          查询结束时间
     * @param windowInterval   窗口间隔（如：1m、1h、1d）
     * @return 聚合数据结果
     */
    AggregationData queryAggregationData(String deviceId, String measurement,
                                          String aggregationType, Instant startTime,
                                          Instant endTime, String windowInterval);

    /**
     * 查询多个设备的最新数据
     * 批量查询多个设备的最新数据点
     *
     * @param deviceIds 设备ID列表
     * @return 各设备的最新遥测数据点映射
     */
    List<TelemetryPoint> queryLatestDataBatch(List<String> deviceIds);

    /**
     * 查询指定时间范围内的数据点数量
     *
     * @param deviceId    设备唯一标识符
     * @param measurement 指标名称
     * @param startTime   查询开始时间
     * @param endTime     查询结束时间
     * @return 数据点数量
     */
    Long countDataPoints(String deviceId, String measurement, Instant startTime, Instant endTime);

    /**
     * 删除指定时间范围内的数据
     * 用于数据清理或过期数据处理
     *
     * @param deviceId    设备唯一标识符
     * @param measurement 指标名称（传null表示删除所有指标）
     * @param startTime   删除开始时间
     * @param endTime     删除结束时间
     */
    void deleteData(String deviceId, String measurement, Instant startTime, Instant endTime);

    /**
     * 检查InfluxDB连接状态
     *
     * @return true表示连接正常，false表示连接失败
     */
    boolean healthCheck();
}