package com.aiot.device.listener;

import org.springframework.context.ApplicationEvent;

/**
 * 设备上线事件
 * 当设备连接到平台时触发
 */
public class DeviceOnlineEvent extends ApplicationEvent {

    private final Long deviceId;

    public DeviceOnlineEvent(Object source, Long deviceId) {
        super(source);
        this.deviceId = deviceId;
    }

    public Long getDeviceId() {
        return deviceId;
    }
}