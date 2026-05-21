package com.aiot.data.service.impl;

import com.aiot.data.model.AggregationData;
import com.aiot.data.model.TelemetryData;
import com.aiot.data.model.TelemetryPoint;
import com.aiot.data.service.InfluxDbService;
import com.aiot.data.service.TelemetryService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

/**
 * 遥测数据服务实现类
 * 实现设备遥测数据的采集、存储、查询和管理
 * 基于InfluxDB时序数据库提供高效的数据存取能力
 */
@Service
@RequiredArgsConstructor
public class TelemetryServiceImpl implements TelemetryService {

    private static final Logger log = LoggerFactory.getLogger(TelemetryServiceImpl.class);

    /**
     * InfluxDB服务
     * 提供底层时序数据库操作能力
     */
    private final InfluxDbService influxDbService;

    /**
     * 上报单个遥测数据点
     * 将设备采集的单个传感器数据写入时序数据库
     *
     * @param deviceId 设备唯一标识符
     * @param point    遥测数据点
     */
    @Override
    public void reportPoint(String deviceId, TelemetryPoint point) {
        if (deviceId == null || deviceId.isEmpty()) {
            throw new IllegalArgumentException("设备ID不能为空");
        }
        if (point == null) {
            throw new IllegalArgumentException("数据点不能为空");
        }

        point.setDeviceId(deviceId);
        if (point.getTimestamp() == null) {
            point.setTimestamp(Instant.now());
        }

        influxDbService.writePoint(point);
        log.info("遥测数据点上报成功 - 设备: {}, 指标: {}, 值: {}",
                deviceId, point.getMeasurement(), point.getValue());
    }

    /**
     * 批量上报遥测数据点
     * 将设备一次上报的多条遥测数据写入时序数据库
     *
     * @param deviceId 设备唯一标识符
     * @param points  遥测数据点列表
     */
    @Override
    public void reportPoints(String deviceId, List<TelemetryPoint> points) {
        if (deviceId == null || deviceId.isEmpty()) {
            throw new IllegalArgumentException("设备ID不能为空");
        }
        if (points == null || points.isEmpty()) {
            throw new IllegalArgumentException("数据点列表不能为空");
        }

        for (TelemetryPoint point : points) {
            point.setDeviceId(deviceId);
            if (point.getTimestamp() == null) {
                point.setTimestamp(Instant.now());
            }
        }

        influxDbService.writePoints(points);
        log.info("批量遥测数据上报成功 - 设备: {}, 数据点数: {}",
                deviceId, points.size());
    }

    /**
     * 上报遥测数据
     * 将包含多个数据点的遥测数据包写入时序数据库
     *
     * @param data 遥测数据
     */
    @Override
    public void reportData(TelemetryData data) {
        if (data == null) {
            throw new IllegalArgumentException("遥测数据不能为空");
        }
        if (data.getDeviceId() == null || data.getDeviceId().isEmpty()) {
            throw new IllegalArgumentException("设备ID不能为空");
        }
        if (data.getPoints() == null || data.getPoints().isEmpty()) {
            throw new IllegalArgumentException("数据点列表不能为空");
        }

        if (data.getTimestamp() == null) {
            data.setTimestamp(Instant.now());
        }

        for (TelemetryPoint point : data.getPoints()) {
            if (point.getDeviceId() == null) {
                point.setDeviceId(data.getDeviceId());
            }
            if (point.getTimestamp() == null) {
                point.setTimestamp(data.getTimestamp());
            }
        }

        influxDbService.writeData(data);
        log.info("遥测数据包上报成功 - 设备: {}, 数据点数: {}",
                data.getDeviceId(), data.getPoints().size());
    }

    /**
     * 查询设备时序数据
     * 根据设备ID、时间范围和指标名称查询历史遥测数据
     *
     * @param deviceId    设备唯一标识符
     * @param measurement 指标名称
     * @param startTime   查询开始时间
     * @param endTime     查询结束时间
     * @param limit       返回记录数限制
     * @return 遥测数据点列表
     */
    @Override
    public List<TelemetryPoint> queryTimeSeriesData(String deviceId, String measurement,
                                                     Instant startTime, Instant endTime, Integer limit) {
        if (deviceId == null || deviceId.isEmpty()) {
            throw new IllegalArgumentException("设备ID不能为空");
        }
        if (startTime == null) {
            startTime = Instant.EPOCH;
        }
        if (endTime == null) {
            endTime = Instant.now();
        }
        if (limit == null || limit <= 0) {
            limit = 1000;
        }

        List<TelemetryPoint> points = influxDbService.queryTimeSeriesData(
                deviceId, measurement, startTime, endTime, limit);

        log.debug("时序数据查询完成 - 设备: {}, 指标: {}, 返回记录数: {}",
                deviceId, measurement, points.size());

        return points;
    }

    /**
     * 查询设备最新数据
     * 获取设备各指标的最近一次上报值
     *
     * @param deviceId 设备唯一标识符
     * @return 最新遥测数据点列表
     */
    @Override
    public List<TelemetryPoint> queryLatestData(String deviceId) {
        if (deviceId == null || deviceId.isEmpty()) {
            throw new IllegalArgumentException("设备ID不能为空");
        }

        List<TelemetryPoint> points = influxDbService.queryLatestData(deviceId);
        log.debug("最新数据查询完成 - 设备: {}, 返回记录数: {}",
                deviceId, points.size());

        return points;
    }

    /**
     * 查询指定指标的设备最新数据
     *
     * @param deviceId    设备唯一标识符
     * @param measurement 指标名称
     * @return 最新遥测数据点
     */
    @Override
    public TelemetryPoint queryLatestData(String deviceId, String measurement) {
        if (deviceId == null || deviceId.isEmpty()) {
            throw new IllegalArgumentException("设备ID不能为空");
        }
        if (measurement == null || measurement.isEmpty()) {
            throw new IllegalArgumentException("指标名称不能为空");
        }

        TelemetryPoint point = influxDbService.queryLatestData(deviceId, measurement);
        log.debug("最新数据查询完成 - 设备: {}, 指标: {}", deviceId, measurement);

        return point;
    }

    /**
     * 查询设备聚合数据
     * 对指定时间范围内的数据进行聚合计算
     *
     * @param deviceId         设备唯一标识符
     * @param measurement      指标名称
     * @param aggregationType  聚合类型
     * @param startTime        查询开始时间
     * @param endTime          查询结束时间
     * @param windowInterval   窗口间隔
     * @return 聚合数据结果
     */
    @Override
    public AggregationData queryAggregationData(String deviceId, String measurement,
                                                  String aggregationType, Instant startTime,
                                                  Instant endTime, String windowInterval) {
        if (deviceId == null || deviceId.isEmpty()) {
            throw new IllegalArgumentException("设备ID不能为空");
        }
        if (measurement == null || measurement.isEmpty()) {
            throw new IllegalArgumentException("指标名称不能为空");
        }
        if (aggregationType == null || aggregationType.isEmpty()) {
            throw new IllegalArgumentException("聚合类型不能为空");
        }
        if (startTime == null) {
            startTime = Instant.EPOCH;
        }
        if (endTime == null) {
            endTime = Instant.now();
        }

        AggregationData result = influxDbService.queryAggregationData(
                deviceId, measurement, aggregationType, startTime, endTime, windowInterval);

        log.debug("聚合数据查询完成 - 设备: {}, 指标: {}, 聚合类型: {}, 结果: {}",
                deviceId, measurement, aggregationType, result.getValue());

        return result;
    }

    /**
     * 批量查询多设备最新数据
     *
     * @param deviceIds 设备ID列表
     * @return 各设备最新遥测数据点列表
     */
    @Override
    public List<TelemetryPoint> queryLatestDataBatch(List<String> deviceIds) {
        if (deviceIds == null || deviceIds.isEmpty()) {
            throw new IllegalArgumentException("设备ID列表不能为空");
        }

        List<TelemetryPoint> points = influxDbService.queryLatestDataBatch(deviceIds);
        log.debug("批量最新数据查询完成 - 设备数: {}, 返回记录数: {}",
                deviceIds.size(), points.size());

        return points;
    }

    /**
     * 获取设备数据统计信息
     *
     * @param deviceId    设备唯一标识符
     * @param measurement 指标名称
     * @param startTime   统计开始时间
     * @param endTime     统计结束时间
     * @return 数据点数量
     */
    @Override
    public Long getDataPointCount(String deviceId, String measurement, Instant startTime, Instant endTime) {
        if (deviceId == null || deviceId.isEmpty()) {
            throw new IllegalArgumentException("设备ID不能为空");
        }
        if (startTime == null) {
            startTime = Instant.EPOCH;
        }
        if (endTime == null) {
            endTime = Instant.now();
        }

        Long count = influxDbService.countDataPoints(deviceId, measurement, startTime, endTime);
        log.debug("数据点统计完成 - 设备: {}, 指标: {}, 数据点数: {}",
                deviceId, measurement, count);

        return count;
    }

    /**
     * 删除设备历史数据
     *
     * @param deviceId    设备唯一标识符
     * @param measurement 指标名称
     * @param startTime   删除开始时间
     * @param endTime     删除结束时间
     */
    @Override
    public void deleteDeviceData(String deviceId, String measurement, Instant startTime, Instant endTime) {
        if (deviceId == null || deviceId.isEmpty()) {
            throw new IllegalArgumentException("设备ID不能为空");
        }
        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException("时间范围不能为空");
        }

        influxDbService.deleteData(deviceId, measurement, startTime, endTime);
        log.info("设备历史数据删除完成 - 设备: {}, 指标: {}, 时间范围: {} 至 {}",
                deviceId, measurement, startTime, endTime);
    }

    /**
     * 检查数据服务健康状态
     *
     * @return true表示服务正常，false表示服务异常
     */
    @Override
    public boolean healthCheck() {
        return influxDbService.healthCheck();
    }
}