package com.aiot.data.config;

import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.InfluxDBClientFactory;
import com.influxdb.client.WriteApiBlocking;
import com.influxdb.client.domain.WritePrecision;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
public class InfluxDbConfig {

    private static final Logger log = LoggerFactory.getLogger(InfluxDbConfig.class);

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

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getOrg() {
        return org;
    }

    public void setOrg(String org) {
        this.org = org;
    }

    public String getBucket() {
        return bucket;
    }

    public void setBucket(String bucket) {
        this.bucket = bucket;
    }

    public Integer getTimeout() {
        return timeout;
    }

    public void setTimeout(Integer timeout) {
        this.timeout = timeout;
    }

    public Integer getBatchSize() {
        return batchSize;
    }

    public void setBatchSize(Integer batchSize) {
        this.batchSize = batchSize;
    }

    public Integer getFlushInterval() {
        return flushInterval;
    }

    public void setFlushInterval(Integer flushInterval) {
        this.flushInterval = flushInterval;
    }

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