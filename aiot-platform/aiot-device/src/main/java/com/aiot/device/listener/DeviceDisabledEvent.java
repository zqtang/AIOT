package com.aiot.device.listener;

import org.springframework.context.ApplicationEvent;

/**
 * 设备禁用事件
 * 当设备被禁用时触发
 */
public class DeviceDisabledEvent extends ApplicationEvent {

    private final Long deviceId;

    public DeviceDisabledEvent(Object source, Long deviceId) {
        super(source);
        this.deviceId = deviceId;
    }

    public Long getDeviceId() {
        return deviceId;
    }
}