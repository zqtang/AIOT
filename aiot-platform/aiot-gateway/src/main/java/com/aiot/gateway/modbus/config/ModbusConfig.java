package com.aiot.gateway.modbus.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * Modbus TCP配置类
 * 用于配置Modbus TCP主站的各项参数
 */
@Configuration
@ConfigurationProperties(prefix = "aiot.modbus")
@Data
public class ModbusConfig {

    /**
     * Modbus TCP服务器主机地址
     */
    private String host = "localhost";

    /**
     * Modbus TCP服务器端口，默认502
     */
    private Integer port = 502;

    /**
     * 连接超时时间（毫秒）
     */
    private Integer connectionTimeout = 5000;

    /**
     * 读取超时时间（毫秒）
     */
    private Integer readTimeout = 3000;

    /**
     * 连接池最大连接数
     */
    private Integer maxConnections = 100;

    /**
     * 连接池最小空闲连接数
     */
    private Integer minIdleConnections = 10;

    /**
     * 轮询间隔（毫秒）
     */
    private Integer pollInterval = 5000;

    /**
     * 最大重试次数
     */
    private Integer maxRetries = 3;

    /**
     * 字节序配置
     * 0=ABCD (Big Endian)，1=DCBA，2=ABCD，3=CBAD
     */
    private Integer byteOrder = 0;

    /**
     * 从设备配置列表
     */
    private List<SlaveDeviceConfig> slaveDevices = new ArrayList<>();

    /**
     * 从设备配置类
     */
    @Data
    public static class SlaveDeviceConfig {
        /**
         * 从设备地址（1-255）
         */
        private Integer slaveId;

        /**
         * 设备名称/标识
         */
        private String name;

        /**
         * 寄存器配置列表
         */
        private List<RegisterConfig> registers = new ArrayList<>();
    }

    /**
     * 寄存器配置类
     */
    @Data
    public static class RegisterConfig {
        /**
         * 寄存器地址
         */
        private Integer address;

        /**
         * 寄存器数量
         */
        private Integer quantity;

        /**
         * 数据类型：bit, int16, uint16, int32, uint32, float32, string
         */
        private String dataType = "int16";

        /**
         * 寄存器功能码：1=读线圈，2=读离散输入，3=读保持寄存器，4=读输入寄存器
         */
        private Integer functionCode;

        /**
         * 映射到平台的指标名称
         */
        private String metricName;

        /**
         * 轮询周期（毫秒），默认使用全局配置
         */
        private Integer pollInterval;

        /**
         * 是否启用
         */
        private Boolean enabled = true;
    }
}