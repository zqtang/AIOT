package com.aiot.device.listener;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 设备离线事件
 * 当设备断开连接时触发
 */
@Getter
public class DeviceOfflineEvent extends ApplicationEvent {

    private final Long deviceId;

    public DeviceOfflineEvent(Object source, Long deviceId) {
        super(source);
        this.deviceId = deviceId;
    }
}