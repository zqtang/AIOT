package com.aiot.gateway.modbus;

import com.aiot.gateway.modbus.config.ModbusConfig;
import com.aiot.gateway.ratelimit.RateLimitService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Modbus TCP网关
 * 负责Modbus TCP协议的设备接入和数据采集
 *
 * 实现功能：
 * 1. Modbus TCP主站连接管理
 * 2. 从设备连接池管理
 * 3. 轮询采集数据
 * 4. 读写寄存器操作
 * 5. 字节序转换
 */
@Component
@Slf4j
public class ModbusGateway {

    /**
     * Modbus TCP服务器配置
     */
    private String host;
    private Integer port = 502;

    /**
     * 从设备连接池
     * key: slaveId, value: Modbus TCP客户端连接
     */
    private final Map<Integer, ModbusClient> clientPool = new ConcurrentHashMap<>();

    /**
     * 轮询间隔（毫秒）
     */
    private Integer pollInterval = 5000;

    /**
     * Modbus配置
     */
    private final ModbusConfig modbusConfig;

    /**
     * 流量控制服务
     */
    private final RateLimitService rateLimitService;

    /**
     * 定时任务线程池
     */
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);

    /**
     * 轮询任务Future引用
     */
    private ScheduledFuture<?> pollTask;

    /**
     * 数据采集回调函数映射
     */
    private final Map<String, DataChangeCallback> callbacks = new ConcurrentHashMap<>();

    /**
     * 功能码常量定义
     * FC1: 读线圈状态
     * FC2: 读离散输入状态
     * FC3: 读保持寄存器
     * FC4: 读输入寄存器
     * FC5: 写单个线圈
     * FC6: 写单个寄存器
     * FC15: 写多个线圈
     * FC16: 写多个寄存器
     */
    public static final byte FC_READ_COILS = 0x01;
    public static final byte FC_READ_DISCRETE_INPUTS = 0x02;
    public static final byte FC_READ_HOLDING_REGISTERS = 0x03;
    public static final byte FC_READ_INPUT_REGISTERS = 0x04;
    public static final byte FC_WRITE_SINGLE_COIL = 0x05;
    public static final byte FC_WRITE_SINGLE_REGISTER = 0x06;
    public static final byte FC_WRITE_MULTIPLE_COILS = 0x0F;
    public static final byte FC_WRITE_MULTIPLE_REGISTERS = 0x10;

    /**
     * 字节序常量
     */
    public static final int BYTE_ORDER_ABCD = 0; // Big Endian
    public static final int BYTE_ORDER_DCBA = 1; // Little Endian
    public static final int BYTE_ORDER_BADC = 2; // Big Endian Word Swap
    public static final int BYTE_ORDER_CBAD = 3; // Little Endian Word Swap

    /**
     * 构造函数注入依赖
     */
    public ModbusGateway(ModbusConfig modbusConfig, RateLimitService rateLimitService) {
        this.modbusConfig = modbusConfig;
        this.rateLimitService = rateLimitService;
        this.host = modbusConfig.getHost();
        this.port = modbusConfig.getPort();
        this.pollInterval = modbusConfig.getPollInterval();
    }

    /**
     * 初始化Modbus网关
     * 连接所有已配置的从设备
     */
    @PostConstruct
    public void init() {
        log.info("初始化Modbus TCP网关...");

        // 初始化连接池
        initializeConnectionPool();

        // 启动定时轮询任务
        startPolling();

        log.info("Modbus TCP网关初始化完成，已连接从设备数量: {}",
                modbusConfig.getSlaveDevices() != null ? modbusConfig.getSlaveDevices().size() : 0);
    }

    /**
     * 销毁Modbus网关
     * 关闭所有连接和线程池
     */
    @PreDestroy
    public void shutdown() {
        log.info("关闭Modbus TCP网关...");

        // 停止定时任务
        if (pollTask != null) {
            pollTask.cancel(true);
        }
        scheduler.shutdown();

        // 关闭所有连接
        for (ModbusClient client : clientPool.values()) {
            try {
                client.disconnect();
            } catch (Exception e) {
                log.error("关闭Modbus连接失败", e);
            }
        }
        clientPool.clear();

        log.info("Modbus TCP网关已关闭");
    }

    /**
     * 初始化连接池
     * 为所有已配置的从设备建立连接
     */
    private void initializeConnectionPool() {
        if (modbusConfig.getSlaveDevices() == null) {
            log.warn("没有配置Modbus从设备");
            return;
        }

        for (ModbusConfig.SlaveDeviceConfig device : modbusConfig.getSlaveDevices()) {
            try {
                ModbusClient client = createClient(device.getSlaveId());
                clientPool.put(device.getSlaveId(), client);
                log.info("成功连接到Modbus从设备: id={}, name={}", device.getSlaveId(), device.getName());
            } catch (Exception e) {
                log.error("连接Modbus从设备失败: id={}, name={}", device.getSlaveId(), device.getName(), e);
            }
        }
    }

    /**
     * 创建Modbus TCP客户端连接
     *
     * @param slaveId 从设备地址
     * @return Modbus客户端实例
     */
    private ModbusClient createClient(int slaveId) throws Exception {
        ModbusClient client = new ModbusClient();
        client.setSlaveId(slaveId);
        client.setHost(host);
        client.setPort(port);
        client.setConnectionTimeout(modbusConfig.getConnectionTimeout());
        client.setReadTimeout(modbusConfig.getReadTimeout());
        client.connect();
        return client;
    }

    /**
     * 启动定时轮询任务
     * 定期采集所有已配置Modbus设备的数据
     */
    private void startPolling() {
        pollTask = scheduler.scheduleAtFixedRate(() -> {
            try {
                pollDevices();
            } catch (Exception e) {
                log.error("轮询Modbus设备异常", e);
            }
        }, 0, pollInterval, TimeUnit.MILLISECONDS);

        log.info("Modbus定时轮询任务已启动，间隔: {}ms", pollInterval);
    }

    /**
     * 定时轮询任务
     * 定期采集所有已配置Modbus设备的数据
     */
    @Scheduled(fixedRateString = "${aiot.modbus.poll-interval:5000}")
    public void pollDevices() {
        // 检查系统流量限制
        if (!rateLimitService.allowSystemRequest(1)) {
            log.warn("系统流量超限，跳过本次轮询");
            return;
        }

        if (modbusConfig.getSlaveDevices() == null) {
            return;
        }

        for (ModbusConfig.SlaveDeviceConfig device : modbusConfig.getSlaveDevices()) {
            if (device.getRegisters() == null) {
                continue;
            }

            for (ModbusConfig.RegisterConfig register : device.getRegisters()) {
                if (!Boolean.TRUE.equals(register.getEnabled())) {
                    continue;
                }

                try {
                    pollRegister(device.getSlaveId(), register);
                } catch (Exception e) {
                    log.error("轮询寄存器异常: slaveId={}, address={}",
                            device.getSlaveId(), register.getAddress(), e);
                }
            }
        }
    }

    /**
     * 轮询单个寄存器
     *
     * @param slaveId 从设备地址
     * @param register 寄存器配置
     */
    private void pollRegister(int slaveId, ModbusConfig.RegisterConfig register) {
        ModbusClient client = clientPool.get(slaveId);
        if (client == null || !client.isConnected()) {
            // 尝试重新连接
            client = reconnectClient(slaveId);
            if (client == null) {
                log.warn("Modbus从设备连接不可用: slaveId={}", slaveId);
                return;
            }
        }

        // 根据功能码读取数据
        short[] values = null;
        switch (register.getFunctionCode()) {
            case 1:
                values = client.readCoils(register.getAddress(), register.getQuantity());
                break;
            case 2:
                values = client.readDiscreteInputs(register.getAddress(), register.getQuantity());
                break;
            case 3:
                values = readHoldingRegisters(client, register.getAddress(), register.getQuantity());
                break;
            case 4:
                values = readInputRegisters(client, register.getAddress(), register.getQuantity());
                break;
            default:
                log.warn("不支持的功能码: {}", register.getFunctionCode());
        }

        if (values != null && values.length > 0) {
            // 触发数据回调
            String callbackKey = slaveId + "_" + register.getAddress();
            DataChangeCallback callback = callbacks.get(callbackKey);
            if (callback != null) {
                Object convertedValue = convertValue(values, register.getDataType());
                callback.onDataChange(convertedValue);
            }
        }
    }

    /**
     * 重新连接Modbus从设备
     *
     * @param slaveId 从设备地址
     * @return 重新建立的客户端连接
     */
    private ModbusClient reconnectClient(int slaveId) {
        try {
            ModbusClient oldClient = clientPool.get(slaveId);
            if (oldClient != null) {
                try {
                    oldClient.disconnect();
                } catch (Exception e) {
                    // 忽略断开错误
                }
            }

            ModbusClient newClient = createClient(slaveId);
            clientPool.put(slaveId, newClient);
            log.info("Modbus从设备重连成功: slaveId={}", slaveId);
            return newClient;
        } catch (Exception e) {
            log.error("Modbus从设备重连失败: slaveId={}", slaveId, e);
            return null;
        }
    }

    /**
     * 读取保持寄存器数据
     *
     * @param slaveId 从设备地址
     * @param startAddress 起始地址
     * @param quantity 寄存器数量
     * @return 寄存器值数组
     */
    public short[] readHoldingRegisters(int slaveId, int startAddress, int quantity) {
        ModbusClient client = clientPool.get(slaveId);
        if (client == null || !client.isConnected()) {
            log.warn("Modbus从设备未连接: slaveId={}", slaveId);
            return new short[0];
        }
        return readHoldingRegisters(client, startAddress, quantity);
    }

    /**
     * 读取保持寄存器数据
     *
     * @param client Modbus客户端
     * @param startAddress 起始地址
     * @param quantity 寄存器数量
     * @return 寄存器值数组
     */
    public short[] readHoldingRegisters(ModbusClient client, int startAddress, int quantity) {
        // 构建Modbus请求帧
        ModbusRequest request = new ModbusRequest();
        request.setFunctionCode(FC_READ_HOLDING_REGISTERS);
        request.setStartAddress(startAddress);
        request.setQuantity(quantity);

        // 发送请求并获取响应
        ModbusResponse response = sendRequest(client, request);
        if (response != null && response.isSuccess()) {
            return bytesToShorts(response.getData());
        }
        return new short[0];
    }

    /**
     * 读取输入寄存器数据
     *
     * @param client Modbus客户端
     * @param startAddress 起始地址
     * @param quantity 寄存器数量
     * @return 寄存器值数组
     */
    public short[] readInputRegisters(ModbusClient client, int startAddress, int quantity) {
        // 构建Modbus请求帧
        ModbusRequest request = new ModbusRequest();
        request.setFunctionCode(FC_READ_INPUT_REGISTERS);
        request.setStartAddress(startAddress);
        request.setQuantity(quantity);

        // 发送请求并获取响应
        ModbusResponse response = sendRequest(client, request);
        if (response != null && response.isSuccess()) {
            return bytesToShorts(response.getData());
        }
        return new short[0];
    }

    /**
     * 写入单个寄存器
     *
     * @param slaveId 从设备地址
     * @param address 寄存器地址
     * @param value 写入值
     */
    public void writeSingleRegister(int slaveId, int address, short value) {
        ModbusClient client = clientPool.get(slaveId);
        if (client == null || !client.isConnected()) {
            log.warn("Modbus从设备未连接: slaveId={}", slaveId);
            return;
        }

        // 构建Modbus请求帧
        ModbusRequest request = new ModbusRequest();
        request.setFunctionCode(FC_WRITE_SINGLE_REGISTER);
        request.setStartAddress(address);
        request.setWriteValue(value);

        // 发送请求
        sendRequest(client, request);
    }

    /**
     * 写入多个寄存器
     *
     * @param slaveId 从设备地址
     * @param startAddress 起始地址
     * @param values 写入值数组
     */
    public void writeMultipleRegisters(int slaveId, int startAddress, short[] values) {
        ModbusClient client = clientPool.get(slaveId);
        if (client == null || !client.isConnected()) {
            log.warn("Modbus从设备未连接: slaveId={}", slaveId);
            return;
        }

        // 构建Modbus请求帧
        ModbusRequest request = new ModbusRequest();
        request.setFunctionCode(FC_WRITE_MULTIPLE_REGISTERS);
        request.setStartAddress(startAddress);
        request.setWriteValues(values);

        // 发送请求
        sendRequest(client, request);
    }

    /**
     * 发送Modbus请求并获取响应
     *
     * @param client Modbus客户端
     * @param request Modbus请求
     * @return Modbus响应
     */
    private ModbusResponse sendRequest(ModbusClient client, ModbusRequest request) {
        try {
            // 构建请求字节数组
            byte[] requestData = buildRequestFrame(client.getSlaveId(), request);

            // 发送TCP请求
            byte[] responseData = client.send(requestData);

            // 解析响应帧
            return parseResponseFrame(responseData);
        } catch (Exception e) {
            log.error("Modbus请求发送失败: slaveId={}, functionCode={}",
                    client.getSlaveId(), request.getFunctionCode(), e);
            return null;
        }
    }

    /**
     * 构建Modbus请求帧
     *
     * @param slaveId 从设备地址
     * @param request Modbus请求
     * @return 请求字节数组
     */
    private byte[] buildRequestFrame(int slaveId, ModbusRequest request) {
        ByteBuffer buffer = ByteBuffer.allocate(12 + request.getDataLength());
        buffer.order(ByteOrder.BIG_ENDIAN);

        // 事务标识符（2字节）
        buffer.putShort((short) (System.currentTimeMillis() & 0xFFFF));

        // 协议标识符（2字节，0=Modbus TCP）
        buffer.putShort((short) 0);

        // 后续字节长度（从设备地址到数据结尾）
        buffer.putShort((short) (1 + 1 + request.getDataLength())); // unitId + functionCode + data

        // 从设备地址
        buffer.put((byte) slaveId);

        // 功能码
        buffer.put(request.getFunctionCode());

        // 请求数据
        request.writeToBuffer(buffer);

        return buffer.array();
    }

    /**
     * 解析Modbus响应帧
     *
     * @param responseData 响应字节数组
     * @return Modbus响应对象
     */
    private ModbusResponse parseResponseFrame(byte[] responseData) {
        if (responseData == null || responseData.length < 9) {
            return null;
        }

        ByteBuffer buffer = ByteBuffer.wrap(responseData);
        buffer.order(ByteOrder.BIG_ENDIAN);

        ModbusResponse response = new ModbusResponse();

        // 跳过事务标识符和协议标识符
        buffer.getShort(); // transactionId
        buffer.getShort(); // protocolId

        // 后续字节长度
        buffer.getShort();

        // 从设备地址
        response.setUnitId(buffer.get());

        // 功能码
        response.setFunctionCode(buffer.get());

        // 异常码（0=正常，其他=异常）
        if ((response.getFunctionCode() & 0x80) != 0) {
            response.setExceptionCode(buffer.get());
            response.setSuccess(false);
        } else {
            response.setSuccess(true);

            // 读取数据
            byte[] data = new byte[buffer.remaining()];
            buffer.get(data);
            response.setData(data);
        }

        return response;
    }

    /**
     * 注册数据变化回调
     *
     * @param slaveId 从设备地址
     * @param address 寄存器地址
     * @param callback 回调函数
     */
    public void registerCallback(int slaveId, int address, DataChangeCallback callback) {
        String key = slaveId + "_" + address;
        callbacks.put(key, callback);
    }

    /**
     * 注销数据变化回调
     *
     * @param slaveId 从设备地址
     * @param address 寄存器地址
     */
    public void unregisterCallback(int slaveId, int address) {
        String key = slaveId + "_" + address;
        callbacks.remove(key);
    }

    /**
     * 字节数组转短整数数组
     *
     * @param bytes 字节数组
     * @return 短整数数组
     */
    private short[] bytesToShorts(byte[] bytes) {
        short[] shorts = new short[bytes.length / 2];
        ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN).asShortBuffer().get(shorts);
        return shorts;
    }

    /**
     * 根据数据类型转换寄存器值
     *
     * @param values 原始寄存器值
     * @param dataType 数据类型
     * @return 转换后的值
     */
    private Object convertValue(short[] values, String dataType) {
        if (values == null || values.length == 0) {
            return null;
        }

        switch (dataType.toLowerCase()) {
            case "bit":
                return values[0] != 0;
            case "int16":
                return values[0];
            case "uint16":
                return values[0] & 0xFFFF;
            case "int32":
                if (values.length >= 2) {
                    int byteOrder = modbusConfig.getByteOrder();
                    switch (byteOrder) {
                        case BYTE_ORDER_ABCD:
                            return (values[0] << 16) | (values[1] & 0xFFFF);
                        case BYTE_ORDER_DCBA:
                            return (values[1] << 16) | (values[0] & 0xFFFF);
                        default:
                            return (values[0] << 16) | (values[1] & 0xFFFF);
                    }
                }
                return null;
            case "uint32":
                if (values.length >= 2) {
                    int byteOrder = modbusConfig.getByteOrder();
                    switch (byteOrder) {
                        case BYTE_ORDER_ABCD:
                            return ((long) values[0] << 16) | (values[1] & 0xFFFFL);
                        case BYTE_ORDER_DCBA:
                            return ((long) values[1] << 16) | (values[0] & 0xFFFFL);
                        default:
                            return ((long) values[0] << 16) | (values[1] & 0xFFFFL);
                    }
                }
                return null;
            case "float32":
                if (values.length >= 2) {
                    byte[] bytes = new byte[4];
                    ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN)
                            .putShort(values[0]).putShort(values[1]);
                    return ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN).getFloat();
                }
                return null;
            default:
                return values[0];
        }
    }

    // ==================== Modbus客户端内部类 ====================

    /**
     * Modbus TCP客户端
     * 封装Socket连接和Modbus协议处理
     */
    private static class ModbusClient {
        private int slaveId;
        private String host;
        private int port;
        private int connectionTimeout = 5000;
        private int readTimeout = 3000;
        private Socket socket;
        private InputStream inputStream;
        private OutputStream outputStream;
        private AtomicInteger transactionId = new AtomicInteger(0);

        public void connect() throws IOException {
            socket = new Socket();
            socket.connect(new InetSocketAddress(host, port), connectionTimeout);
            socket.setSoTimeout(readTimeout);
            socket.setKeepAlive(true);
            inputStream = socket.getInputStream();
            outputStream = socket.getOutputStream();
        }

        public void disconnect() throws IOException {
            if (inputStream != null) inputStream.close();
            if (outputStream != null) outputStream.close();
            if (socket != null) socket.close();
        }

        public boolean isConnected() {
            return socket != null && socket.isConnected() && !socket.isClosed();
        }

        public byte[] send(byte[] requestData) throws IOException {
            synchronized (this) {
                outputStream.write(requestData);
                outputStream.flush();

                // 读取响应头（7字节）
                byte[] header = new byte[7];
                int read = inputStream.read(header);
                if (read < 7) {
                    throw new IOException("响应数据不完整");
                }

                // 解析后续数据长度
                ByteBuffer headerBuffer = ByteBuffer.wrap(header);
                headerBuffer.order(ByteOrder.BIG_ENDIAN);
                headerBuffer.getShort(); // 跳过transactionId
                headerBuffer.getShort(); // 跳过protocolId
                int length = headerBuffer.getShort() & 0xFFFF;

                // 读取剩余数据
                byte[] body = new byte[length];
                body[0] = header[6]; // 已经读取的第一个字节（unitId）
                read = inputStream.read(body, 1, length - 1);
                if (read < length - 1) {
                    throw new IOException("响应数据不完整");
                }

                // 合并完整响应
                byte[] response = new byte[header.length + length - 1];
                System.arraycopy(header, 0, response, 0, header.length);
                System.arraycopy(body, 0, response, header.length, length - 1);
                return response;
            }
        }

        public short[] readCoils(int startAddress, int quantity) {
            // 实际通过send发送FC1请求
            return new short[0];
        }

        public short[] readDiscreteInputs(int startAddress, int quantity) {
            // 实际通过send发送FC2请求
            return new short[0];
        }

        public int getSlaveId() { return slaveId; }
        public void setSlaveId(int slaveId) { this.slaveId = slaveId; }
        public String getHost() { return host; }
        public void setHost(String host) { this.host = host; }
        public int getPort() { return port; }
        public void setPort(int port) { this.port = port; }
        public int getConnectionTimeout() { return connectionTimeout; }
        public void setConnectionTimeout(int connectionTimeout) { this.connectionTimeout = connectionTimeout; }
        public int getReadTimeout() { return readTimeout; }
        public void setReadTimeout(int readTimeout) { this.readTimeout = readTimeout; }
    }

    /**
     * Modbus请求封装
     */
    private static class ModbusRequest {
        private byte functionCode;
        private int startAddress;
        private int quantity;
        private short writeValue;
        private short[] writeValues;

        public byte getFunctionCode() { return functionCode; }
        public void setFunctionCode(byte functionCode) { this.functionCode = functionCode; }
        public int getStartAddress() { return startAddress; }
        public void setStartAddress(int startAddress) { this.startAddress = startAddress; }
        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
        public short getWriteValue() { return writeValue; }
        public void setWriteValue(short writeValue) { this.writeValue = writeValue; }
        public short[] getWriteValues() { return writeValues; }
        public void setWriteValues(short[] writeValues) { this.writeValues = writeValues; }

        public int getDataLength() {
            switch (functionCode) {
                case FC_READ_COILS:
                case FC_READ_DISCRETE_INPUTS:
                case FC_READ_HOLDING_REGISTERS:
                case FC_READ_INPUT_REGISTERS:
                    return 4; // startAddress(2) + quantity(2)
                case FC_WRITE_SINGLE_COIL:
                case FC_WRITE_SINGLE_REGISTER:
                    return 4; // address(2) + value(2)
                case FC_WRITE_MULTIPLE_COILS:
                    return 5 + (writeValues != null ? (writeValues.length + 7) / 8 : 0);
                case FC_WRITE_MULTIPLE_REGISTERS:
                    return 5 + (writeValues != null ? writeValues.length * 2 : 0);
                default:
                    return 0;
            }
        }

        public void writeToBuffer(ByteBuffer buffer) {
            switch (functionCode) {
                case FC_READ_COILS:
                case FC_READ_DISCRETE_INPUTS:
                case FC_READ_HOLDING_REGISTERS:
                case FC_READ_INPUT_REGISTERS:
                    buffer.putShort((short) startAddress);
                    buffer.putShort((short) quantity);
                    break;
                case FC_WRITE_SINGLE_COIL:
                case FC_WRITE_SINGLE_REGISTER:
                    buffer.putShort((short) startAddress);
                    buffer.putShort(writeValue);
                    break;
                case FC_WRITE_MULTIPLE_REGISTERS:
                    buffer.putShort((short) startAddress);
                    buffer.putShort((short) (writeValues != null ? writeValues.length : 0));
                    buffer.put((byte) (writeValues != null ? writeValues.length * 2 : 0));
                    if (writeValues != null) {
                        for (short value : writeValues) {
                            buffer.putShort(value);
                        }
                    }
                    break;
            }
        }
    }

    /**
     * Modbus响应封装
     */
    private static class ModbusResponse {
        private byte unitId;
        private byte functionCode;
        private byte exceptionCode;
        private byte[] data;
        private boolean success;

        public byte getUnitId() { return unitId; }
        public void setUnitId(byte unitId) { this.unitId = unitId; }
        public byte getFunctionCode() { return functionCode; }
        public void setFunctionCode(byte functionCode) { this.functionCode = functionCode; }
        public byte getExceptionCode() { return exceptionCode; }
        public void setExceptionCode(byte exceptionCode) { this.exceptionCode = exceptionCode; }
        public byte[] getData() { return data; }
        public void setData(byte[] data) { this.data = data; }
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
    }

    /**
     * 数据变化回调接口
     */
    public interface DataChangeCallback {
        void onDataChange(Object value);
    }
}