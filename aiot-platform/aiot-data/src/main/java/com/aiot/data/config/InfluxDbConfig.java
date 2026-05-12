package com.aiot.data.config;

import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.InfluxDBClientFactory;
import com.influxdb.client.WriteApi;
import com.influxdb.client.WriteApiBlocking;
import com.influxdb.client.domain.WritePrecision;
import com.influxdb.client.service.BucketsService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * InfluxDB时序数据库配置类
 * 负责配置InfluxDB客户端连接、写入API和查询API
 * 支持批量写入优化和精确的时间戳控制
 */
@Configuration
@ConfigurationProperties(prefix = "influxdb")
@Data
@Slf4j
public class InfluxDbConfig {

    /**
     * InfluxDB服务器地址
     * 格式：http://host:port 或 https://host:port
     */
    private String url;

    /**
     * 认证令牌
     * 用于API访问的认证token
     */
    private String token;

    /**
     * 组织名称
     * InfluxDB 2.x中的组织标识
     */
    private String org;

    /**
     * 存储桶名称
     * 用于存储时序数据的容器
     */
    private String bucket;

    /**
     * 连接超时时间（毫秒）
     * 客户端等待服务器响应的最大时间
     */
    private Integer timeout;

    /**
     * 批量写入的点数阈值
     * 当缓冲的点数达到此数量时触发写入
     */
    private Integer batchSize;

    /**
     * 批量写入间隔（毫秒）
     * 即使缓冲未满，也会按此间隔触发写入
     */
    private Integer flushInterval;

    /**
     * 创建InfluxDB客户端实例
     * 使用配置参数建立与InfluxDB服务器的连接
     *
     * @return InfluxDBClient客户端实例
     */
    @Bean
    public InfluxDBClient influxDBClient() {
        log.info("初始化InfluxDB客户端 - URL: {}, 组织: {}, 存储桶: {}",
                url, org, bucket);

        InfluxDBClient client = InfluxDBClientFactory.create(url, token.toCharArray(), org, bucket);

        log.info("InfluxDB客户端初始化完成");
        return client;
    }

    /**
     * 创建阻塞式写入API实例
     * 适用于低频数据写入场景
     *
     * @param client InfluxDB客户端
     * @return WriteApiBlocking阻塞式写入API
     */
    @Bean
    public WriteApiBlocking writeApiBlocking(InfluxDBClient client) {
        return client.getWriteApiBlocking();
    }

    /**
     * 创建非阻塞式写入API实例
     * 适用于高频数据写入场景，支持批量写入优化
     *
     * @param client InfluxDB客户端
     * @return WriteApi非阻塞式写入API
     */
    @Bean
    public WriteApi writeApi(InfluxDBClient client) {
        WriteApi writeApi = client.getWriteApi();

        if (batchSize != null) {
            writeApi.setBatchSize(batchSize);
        }

        if (flushInterval != null) {
            writeApi.setFlushInterval(flushInterval);
        }

        log.info("InfluxDB写入API初始化完成 - 批量大小: {}, 刷新间隔: {}ms",
                batchSize, flushInterval);

        return writeApi;
    }

    /**
     * 创建存储桶服务实例
     * 用于存储桶管理和查询操作
     *
     * @param client InfluxDB客户端
     * @return BucketsService存储桶服务
     */
    @Bean
    public BucketsService bucketsService(InfluxDBClient client) {
        return client.getBucketsService();
    }

    /**
     * 获取默认写入精度
     * 根据应用场景选择合适的时间戳精度
     *
     * @return WritePrecision写入精度（纳秒级）
     */
    @Bean
    public WritePrecision defaultWritePrecision() {
        return WritePrecision.NS;
    }
}