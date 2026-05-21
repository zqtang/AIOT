package com.aiot.data.service.impl;

import com.aiot.data.model.AggregationData;
import com.aiot.data.model.TelemetryData;
import com.aiot.data.model.TelemetryPoint;
import com.aiot.data.service.InfluxDbService;
import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.WriteApiBlocking;
import com.influxdb.client.domain.WritePrecision;
import com.influxdb.client.write.Point;
import com.influxdb.query.FluxRecord;
import com.influxdb.query.FluxTable;
import com.influxdb.exceptions.InfluxException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * InfluxDB时序数据库服务实现类
 * 负责与InfluxDB服务器通信，执行数据写入和查询操作
 * 支持单点写入、批量写入、时序查询和聚合计算
 */
@Service
public class InfluxDbServiceImpl implements InfluxDbService {

    private static final Logger log = LoggerFactory.getLogger(InfluxDbServiceImpl.class);

    /**
     * InfluxDB客户端
     * 用于与InfluxDB服务器建立连接
     */
    private final InfluxDBClient influxDBClient;

    /**
     * 阻塞式写入API
     * 用于执行数据写入操作
     */
    private final WriteApiBlocking writeApiBlocking;

    /**
     * InfluxDB存储桶名称
     */
    private final String bucket;

    /**
     * InfluxDB组织名称
     */
    private final String org;

    public InfluxDbServiceImpl(InfluxDBClient influxDBClient, WriteApiBlocking writeApiBlocking,
                               @Value("${influxdb.bucket}") String bucket,
                               @Value("${influxdb.org}") String org) {
        this.influxDBClient = influxDBClient;
        this.writeApiBlocking = writeApiBlocking;
        this.bucket = bucket;
        this.org = org;
    }

    /**
     * 日期时间格式化器
     * 用于将时间戳格式化为InfluxQL可识别的格式
     */
    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'").withZone(ZoneOffset.UTC);

    /**
     * 默认时间精度
     */
    private static final WritePrecision DEFAULT_PRECISION = WritePrecision.NS;

    /**
     * 设备ID标签名称
     * 用于在InfluxDB中标识数据来源设备
     */
    private static final String DEVICE_ID_TAG = "device_id";

    /**
     * 服务初始化标识
     */
    private volatile boolean initialized = false;

    /**
     * 初始化方法
     * 验证InfluxDB连接是否正常
     */
    @PostConstruct
    public void init() {
        try {
            if (healthCheck()) {
                log.info("InfluxDB服务初始化成功");
                initialized = true;
            } else {
                log.warn("InfluxDB服务初始化失败，连接可能不可用");
            }
        } catch (Exception e) {
            log.error("InfluxDB服务初始化异常", e);
        }
    }

    /**
     * 写入单个遥测数据点
     * 将单个数据点写入InfluxDB数据库
     *
     * @param point 遥测数据点
     */
    @Override
    public void writePoint(TelemetryPoint point) {
        try {
            Point influxPoint = buildInfluxPoint(point);
            writeApiBlocking.writePoint(influxPoint);
            log.debug("单点数据写入成功 - 设备: {}, 指标: {}",
                    point.getDeviceId(), point.getMeasurement());
        } catch (Exception e) {
            log.error("单点数据写入失败 - 设备: {}, 指标: {}, 错误: {}",
                    point.getDeviceId(), point.getMeasurement(), e.getMessage());
            throw new RuntimeException("数据写入失败", e);
        }
    }

    /**
     * 写入遥测数据
     * 将包含多个数据点的遥测数据写入InfluxDB
     *
     * @param data 遥测数据
     */
    @Override
    public void writeData(TelemetryData data) {
        try {
            List<Point> points = new ArrayList<>();
            Instant timestamp = data.getTimestamp() != null ? data.getTimestamp() : Instant.now();

            for (TelemetryPoint point : data.getPoints()) {
                if (point.getTimestamp() == null) {
                    point.setTimestamp(timestamp);
                }

                Point influxPoint = buildInfluxPoint(point);
                points.add(influxPoint);
            }

            writeApiBlocking.writePoints(points);
            log.info("遥测数据批量写入成功 - 设备: {}, 数据点数: {}",
                    data.getDeviceId(), data.getPoints().size());
        } catch (Exception e) {
            log.error("遥测数据写入失败 - 设备: {}, 错误: {}",
                    data.getDeviceId(), e.getMessage());
            throw new RuntimeException("数据写入失败", e);
        }
    }

    /**
     * 批量写入遥测数据点列表
     * 优化批量写入性能，适用于高频数据采集场景
     *
     * @param points 遥测数据点列表
     */
    @Override
    public void writePoints(List<TelemetryPoint> points) {
        try {
            if (points == null || points.isEmpty()) {
                log.warn("批量写入数据点列表为空");
                return;
            }

            List<Point> influxPoints = new ArrayList<>();
            for (TelemetryPoint point : points) {
                Point influxPoint = buildInfluxPoint(point);
                influxPoints.add(influxPoint);
            }

            writeApiBlocking.writePoints(influxPoints);
            log.info("批量写入成功 - 数据点数: {}", points.size());
        } catch (Exception e) {
            log.error("批量写入失败 - 错误: {}", e.getMessage());
            throw new RuntimeException("批量数据写入失败", e);
        }
    }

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
    @Override
    public List<TelemetryPoint> queryTimeSeriesData(String deviceId, String measurement,
                                                     Instant startTime, Instant endTime, Integer limit) {
        try {
            String fluxQuery = buildTimeSeriesQuery(deviceId, measurement, startTime, endTime, limit);
            log.debug("执行时序数据查询 - Flux查询: {}", fluxQuery);

            List<FluxTable> tables = influxDBClient.getQueryApi().query(fluxQuery);
            return parseQueryResult(tables);
        } catch (Exception e) {
            log.error("时序数据查询失败 - 设备: {}, 指标: {}, 错误: {}",
                    deviceId, measurement, e.getMessage());
            throw new RuntimeException("数据查询失败", e);
        }
    }

    /**
     * 查询指定设备的最新数据
     * 使用last()函数获取每个指标的最新值
     *
     * @param deviceId 设备唯一标识符
     * @return 最新遥测数据点列表
     */
    @Override
    public List<TelemetryPoint> queryLatestData(String deviceId) {
        try {
            String fluxQuery = String.format(
                    "from(bucket: \"%s\") " +
                            "|> range(start: 0) " +
                            "|> filter(fn: (r) => r[\"%s\"] == \"%s\") " +
                            "|> last()",
                    getBucket(), DEVICE_ID_TAG, deviceId);

            log.debug("执行最新数据查询 - 设备: {}", deviceId);

            List<FluxTable> tables = influxDBClient.getQueryApi().query(fluxQuery);
            return parseQueryResult(tables);
        } catch (Exception e) {
            log.error("最新数据查询失败 - 设备: {}, 错误: {}", deviceId, e.getMessage());
            throw new RuntimeException("数据查询失败", e);
        }
    }

    /**
     * 查询指定设备和指标的最新数据
     *
     * @param deviceId    设备唯一标识符
     * @param measurement 指标名称
     * @return 最新遥测数据点
     */
    @Override
    public TelemetryPoint queryLatestData(String deviceId, String measurement) {
        List<TelemetryPoint> points = queryTimeSeriesData(deviceId, measurement,
                Instant.EPOCH, Instant.now(), 1);

        if (points != null && !points.isEmpty()) {
            return points.get(0);
        }
        return null;
    }

    /**
     * 查询聚合数据
     * 支持多种聚合方式和时间窗口聚合
     *
     * @param deviceId         设备唯一标识符
     * @param measurement      指标名称
     * @param aggregationType  聚合类型：MEAN、SUM、COUNT、MIN、MAX、FIRST、LAST
     * @param startTime        查询开始时间
     * @param endTime          查询结束时间
     * @param windowInterval   窗口间隔（如：1m、1h、1d）
     * @return 聚合数据结果
     */
    @Override
    public AggregationData queryAggregationData(String deviceId, String measurement,
                                                  String aggregationType, Instant startTime,
                                                  Instant endTime, String windowInterval) {
        try {
            String aggregationFunc = getAggregationFunction(aggregationType);
            String fluxQuery;

            if (windowInterval != null && !windowInterval.isEmpty()) {
                fluxQuery = String.format(
                        "from(bucket: \"%s\") " +
                                "|> range(start: %s, stop: %s) " +
                                "|> filter(fn: (r) => r[\"%s\"] == \"%s\") " +
                                "|> filter(fn: (r) => r[\"_measurement\"] == \"%s\") " +
                                "|> aggregateWindow(every: %s, fn: %s, createEmpty: false) " +
                                "|> yield(name: \"%s\")",
                        getBucket(),
                        formatTime(startTime),
                        formatTime(endTime),
                        DEVICE_ID_TAG, deviceId,
                        measurement,
                        windowInterval,
                        aggregationFunc,
                        aggregationType);
            } else {
                fluxQuery = String.format(
                        "from(bucket: \"%s\") " +
                                "|> range(start: %s, stop: %s) " +
                                "|> filter(fn: (r) => r[\"%s\"] == \"%s\") " +
                                "|> filter(fn: (r) => r[\"_measurement\"] == \"%s\") " +
                                "|> %s() " +
                                "|> yield(name: \"%s\")",
                        getBucket(),
                        formatTime(startTime),
                        formatTime(endTime),
                        DEVICE_ID_TAG, deviceId,
                        measurement,
                        aggregationFunc,
                        aggregationType);
            }

            log.debug("执行聚合数据查询 - 设备: {}, 指标: {}, 聚合类型: {}, 窗口: {}",
                    deviceId, measurement, aggregationType, windowInterval);

            List<FluxTable> tables = influxDBClient.getQueryApi().query(fluxQuery);
            return parseAggregationResult(tables, deviceId, measurement, aggregationType,
                    startTime, endTime);
        } catch (Exception e) {
            log.error("聚合数据查询失败 - 设备: {}, 指标: {}, 聚合类型: {}, 错误: {}",
                    deviceId, measurement, aggregationType, e.getMessage());
            throw new RuntimeException("聚合数据查询失败", e);
        }
    }

    /**
     * 批量查询多个设备的最新数据
     *
     * @param deviceIds 设备ID列表
     * @return 各设备的最新遥测数据点列表
     */
    @Override
    public List<TelemetryPoint> queryLatestDataBatch(List<String> deviceIds) {
        List<TelemetryPoint> result = new ArrayList<>();
        for (String deviceId : deviceIds) {
            List<TelemetryPoint> points = queryLatestData(deviceId);
            if (points != null) {
                result.addAll(points);
            }
        }
        return result;
    }

    /**
     * 查询指定时间范围内的数据点数量
     *
     * @param deviceId    设备唯一标识符
     * @param measurement 指标名称
     * @param startTime   查询开始时间
     * @param endTime     查询结束时间
     * @return 数据点数量
     */
    @Override
    public Long countDataPoints(String deviceId, String measurement, Instant startTime, Instant endTime) {
        try {
            String fluxQuery;
            if (measurement != null && !measurement.isEmpty()) {
                fluxQuery = String.format(
                        "from(bucket: \"%s\") " +
                                "|> range(start: %s, stop: %s) " +
                                "|> filter(fn: (r) => r[\"%s\"] == \"%s\") " +
                                "|> filter(fn: (r) => r[\"_measurement\"] == \"%s\") " +
                                "|> count()",
                        getBucket(),
                        formatTime(startTime),
                        formatTime(endTime),
                        DEVICE_ID_TAG, deviceId,
                        measurement);
            } else {
                fluxQuery = String.format(
                        "from(bucket: \"%s\") " +
                                "|> range(start: %s, stop: %s) " +
                                "|> filter(fn: (r) => r[\"%s\"] == \"%s\") " +
                                "|> count()",
                        getBucket(),
                        formatTime(startTime),
                        formatTime(endTime),
                        DEVICE_ID_TAG, deviceId);
            }

            List<FluxTable> tables = influxDBClient.getQueryApi().query(fluxQuery);
            return parseCountResult(tables);
        } catch (Exception e) {
            log.error("数据点计数查询失败 - 设备: {}, 指标: {}, 错误: {}",
                    deviceId, measurement, e.getMessage());
            throw new RuntimeException("数据点计数查询失败", e);
        }
    }

    /**
     * 删除指定时间范围内的数据
     *
     * @param deviceId    设备唯一标识符
     * @param measurement 指标名称（传null表示删除所有指标）
     * @param startTime   删除开始时间
     * @param endTime     删除结束时间
     */
    @Override
    public void deleteData(String deviceId, String measurement, Instant startTime, Instant endTime) {
        try {
            String predicate;
            if (measurement != null && !measurement.isEmpty()) {
                predicate = String.format("%s='%s' AND _measurement='%s'",
                        DEVICE_ID_TAG, deviceId, measurement);
            } else {
                predicate = String.format("%s='%s'", DEVICE_ID_TAG, deviceId);
            }

            OffsetDateTime start = OffsetDateTime.ofInstant(startTime, ZoneOffset.UTC);
            OffsetDateTime end = OffsetDateTime.ofInstant(endTime, ZoneOffset.UTC);
            influxDBClient.getDeleteApi().delete(start, end, predicate, bucket, org);
            log.info("数据删除成功 - 设备: {}, 指标: {}, 时间范围: {} 至 {}",
                    deviceId, measurement, startTime, endTime);
        } catch (Exception e) {
            log.error("数据删除失败 - 设备: {}, 指标: {}, 错误: {}",
                    deviceId, measurement, e.getMessage());
            throw new RuntimeException("数据删除失败", e);
        }
    }

    /**
     * 检查InfluxDB连接状态
     *
     * @return true表示连接正常，false表示连接失败
     */
    @Override
    public boolean healthCheck() {
        try {
            influxDBClient.ping();
            return true;
        } catch (Exception e) {
            log.error("InfluxDB健康检查失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 构建InfluxDB数据点对象
     * 将遥测数据点转换为InfluxDB Point格式
     *
     * @param point 遥测数据点
     * @return InfluxDB Point对象
     */
    private Point buildInfluxPoint(TelemetryPoint point) {
        Point influxPoint = Point
                .measurement(point.getMeasurement())
                .addTag(DEVICE_ID_TAG, point.getDeviceId());

        if (point.getTimestamp() != null) {
            influxPoint.time(point.getTimestamp().toEpochMilli(), WritePrecision.MS);
        } else {
            influxPoint.time(System.currentTimeMillis(), WritePrecision.MS);
        }

        if (point.getTags() != null) {
            for (Map.Entry<String, String> entry : point.getTags().entrySet()) {
                influxPoint.addTag(entry.getKey(), entry.getValue());
            }
        }

        if (point.getValue() instanceof Number) {
            influxPoint.addField("value", ((Number) point.getValue()).doubleValue());
        } else if (point.getValue() instanceof String) {
            influxPoint.addField("value", point.getValue().toString());
        } else if (point.getValue() instanceof Boolean) {
            influxPoint.addField("value", (Boolean) point.getValue());
        } else {
            influxPoint.addField("value", point.getValue().toString());
        }

        return influxPoint;
    }

    /**
     * 构建时序数据查询Flux语句
     *
     * @param deviceId    设备ID
     * @param measurement 指标名称
     * @param startTime   开始时间
     * @param endTime     结束时间
     * @param limit       记录数限制
     * @return Flux查询语句
     */
    private String buildTimeSeriesQuery(String deviceId, String measurement,
                                        Instant startTime, Instant endTime, Integer limit) {
        StringBuilder query = new StringBuilder();
        query.append("from(bucket: \"").append(getBucket()).append("\") ");
        query.append("|> range(start: ").append(formatTime(startTime))
                .append(", stop: ").append(formatTime(endTime)).append(") ");
        query.append("|> filter(fn: (r) => r[\"").append(DEVICE_ID_TAG)
                .append("\"] == \"").append(deviceId).append("\") ");

        if (measurement != null && !measurement.isEmpty()) {
            query.append("|> filter(fn: (r) => r[\"_measurement\"] == \"")
                    .append(measurement).append("\") ");
        }

        if (limit != null && limit > 0) {
            query.append("|> limit(n: ").append(limit).append(") ");
        }

        query.append("|> sort(columns: [\"_time\"])");

        return query.toString();
    }

    /**
     * 解析查询结果为遥测数据点列表
     *
     * @param tables Flux查询结果表
     * @return 遥测数据点列表
     */
    private List<TelemetryPoint> parseQueryResult(List<FluxTable> tables) {
        List<TelemetryPoint> points = new ArrayList<>();

        if (tables == null || tables.isEmpty()) {
            return points;
        }

        for (FluxTable table : tables) {
            for (FluxRecord record : table.getRecords()) {
                TelemetryPoint point = new TelemetryPoint();
                point.setDeviceId(String.valueOf(record.getValueByKey(DEVICE_ID_TAG)));
                point.setMeasurement(record.getMeasurement());
                point.setTimestamp(record.getTime());
                point.setValue(record.getValue());
                points.add(point);
            }
        }

        return points;
    }

    /**
     * 解析聚合查询结果
     *
     * @param tables          Flux查询结果表
     * @param deviceId        设备ID
     * @param measurement     指标名称
     * @param aggregationType  聚合类型
     * @param startTime       开始时间
     * @param endTime         结束时间
     * @return 聚合数据结果
     */
    private AggregationData parseAggregationResult(List<FluxTable> tables, String deviceId,
                                                    String measurement, String aggregationType,
                                                    Instant startTime, Instant endTime) {
        AggregationData aggregationData = new AggregationData();
        aggregationData.setDeviceId(deviceId);
        aggregationData.setMeasurement(measurement);
        aggregationData.setAggregationType(aggregationType);
        aggregationData.setStartTime(startTime);
        aggregationData.setEndTime(endTime);
        aggregationData.setPointCount(0L);

        if (tables == null || tables.isEmpty()) {
            aggregationData.setValue(0.0);
            return aggregationData;
        }

        double resultValue = 0.0;
        long count = 0;

        for (FluxTable table : tables) {
            for (FluxRecord record : table.getRecords()) {
                if (record.getValue() instanceof Number) {
                    resultValue = ((Number) record.getValue()).doubleValue();
                }
                count++;
            }
        }

        aggregationData.setValue(resultValue);
        aggregationData.setPointCount(count);
        return aggregationData;
    }

    /**
     * 解析计数查询结果
     *
     * @param tables 查询结果表
     * @return 数据点数量
     */
    private Long parseCountResult(List<FluxTable> tables) {
        if (tables == null || tables.isEmpty()) {
            return 0L;
        }

        for (FluxTable table : tables) {
            for (FluxRecord record : table.getRecords()) {
                if (record.getValue() instanceof Number) {
                    return ((Number) record.getValue()).longValue();
                }
            }
        }
        return 0L;
    }

    /**
     * 获取聚合函数名称
     *
     * @param aggregationType 聚合类型
     * @return 聚合函数名称
     */
    private String getAggregationFunction(String aggregationType) {
        switch (aggregationType.toUpperCase()) {
            case "MEAN":
                return "mean";
            case "SUM":
                return "sum";
            case "COUNT":
                return "count";
            case "MIN":
                return "min";
            case "MAX":
                return "max";
            case "FIRST":
                return "first";
            case "LAST":
                return "last";
            default:
                return "mean";
        }
    }

    /**
     * 格式化时间戳为InfluxQL可识别的格式
     *
     * @param time 时间戳
     * @return 格式化后的时间字符串
     */
    private String formatTime(Instant time) {
        if (time == null) {
            return "0";
        }
        return String.valueOf(time.toEpochMilli());
    }

    /**
     * 获取存储桶名称
     *
     * @return 存储桶名称
     */
    private String getBucket() {
        return bucket;
    }

    /**
     * 获取组织名称
     *
     * @return 组织名称
     */
    private String getOrg() {
        return org;
    }
}