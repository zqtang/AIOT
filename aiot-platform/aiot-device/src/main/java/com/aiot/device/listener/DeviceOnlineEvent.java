package com.aiot.device.listener;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 设备上线事件
 * 当设备连接到平台时触发
 */
@Getter
public class DeviceOnlineEvent extends ApplicationEvent {

    private final Long deviceId;

    public DeviceOnlineEvent(Object source, Long deviceId) {
        super(source);
        this.deviceId = deviceId;
    }
}