package com.aiot.data.service;

import java.time.Instant;
import java.util.List;

/**
 * 设备事件服务接口
 * 定义设备事件的记录、查询和管理操作
 * 设备事件是指设备产生的各类业务事件，如告警、故障、状态变更等
 */
public interface DeviceEventService {

    /**
     * 记录设备事件
     * 将设备产生的事件写入事件存储
     *
     * @param deviceId  设备唯一标识符
     * @param eventType 事件类型（如：ALARM、FAULT、STATUS_CHANGE等）
     * @param eventData 事件数据（JSON格式）
     */
    void recordEvent(String deviceId, String eventType, String eventData);

    /**
     * 记录设备事件（带时间戳）
     *
     * @param deviceId  设备唯一标识符
     * @param eventType 事件类型
     * @param eventData 事件数据
     * @param timestamp 事件时间戳
     */
    void recordEvent(String deviceId, String eventType, String eventData, Instant timestamp);

    /**
     * 查询设备事件列表
     * 根据设备ID和时间范围查询设备事件
     *
     * @param deviceId  设备唯一标识符
     * @param eventType 事件类型（传null表示所有类型）
     * @param startTime 查询开始时间
     * @param endTime   查询结束时间
     * @param limit     返回记录数限制
     * @return 事件列表
     */
    List<DeviceEvent> queryEvents(String deviceId, String eventType,
                                  Instant startTime, Instant endTime, Integer limit);

    /**
     * 查询设备最新事件
     *
     * @param deviceId 设备唯一标识符
     * @param limit    返回记录数限制
     * @return 事件列表
     */
    List<DeviceEvent> queryLatestEvents(String deviceId, Integer limit);

    /**
     * 获取设备事件数量
     *
     * @param deviceId  设备唯一标识符
     * @param eventType 事件类型（传null表示所有类型）
     * @param startTime 查询开始时间
     * @param endTime   查询结束时间
     * @return 事件数量
     */
    Long getEventCount(String deviceId, String eventType, Instant startTime, Instant endTime);

    /**
     * 删除设备事件
     *
     * @param deviceId  设备唯一标识符
     * @param eventType 事件类型（传null表示所有类型）
     * @param startTime 删除开始时间
     * @param endTime   删除结束时间
     */
    void deleteEvents(String deviceId, String eventType, Instant startTime, Instant endTime);

    /**
     * 设备事件模型
     */
    class DeviceEvent {
        /**
         * 事件唯一标识符
         */
        private String eventId;

        /**
         * 设备唯一标识符
         */
        private String deviceId;

        /**
         * 事件类型
         */
        private String eventType;

        /**
         * 事件数据
         */
        private String eventData;

        /**
         * 事件时间戳
         */
        private Instant timestamp;

        /**
         * 租户标识
         */
        private Long tenantId;

        public String getEventId() {
            return eventId;
        }

        public void setEventId(String eventId) {
            this.eventId = eventId;
        }

        public String getDeviceId() {
            return deviceId;
        }

        public void setDeviceId(String deviceId) {
            this.deviceId = deviceId;
        }

        public String getEventType() {
            return eventType;
        }

        public void setEventType(String eventType) {
            this.eventType = eventType;
        }

        public String getEventData() {
            return eventData;
        }

        public void setEventData(String eventData) {
            this.eventData = eventData;
        }

        public Instant getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(Instant timestamp) {
            this.timestamp = timestamp;
        }

        public Long getTenantId() {
            return tenantId;
        }

        public void setTenantId(Long tenantId) {
            this.tenantId = tenantId;
        }
    }
}