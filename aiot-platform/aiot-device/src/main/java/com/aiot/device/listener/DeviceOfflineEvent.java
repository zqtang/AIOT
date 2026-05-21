package com.aiot.device.listener;

import org.springframework.context.ApplicationEvent;

/**
 * 设备离线事件
 * 当设备断开连接时触发
 */
public class DeviceOfflineEvent extends ApplicationEvent {

    private final Long deviceId;

    public DeviceOfflineEvent(Object source, Long deviceId) {
        super(source);
        this.deviceId = deviceId;
    }

    public Long getDeviceId() {
        return deviceId;
    }
}