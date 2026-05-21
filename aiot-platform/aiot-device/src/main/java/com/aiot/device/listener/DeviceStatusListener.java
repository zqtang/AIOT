package com.aiot.device.listener;

import com.aiot.device.entity.Device;
import com.aiot.device.mapper.DeviceMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 设备状态监听器
 * 处理设备上线、下线事件
 */
@Component
@RequiredArgsConstructor
public class DeviceStatusListener {

    private static final Logger log = LoggerFactory.getLogger(DeviceStatusListener.class);

    private final DeviceMapper deviceMapper;

    /**
     * 处理设备上线事件
     * @param event 设备上线事件
     */
    @EventListener
    public void handleDeviceOnlineEvent(DeviceOnlineEvent event) {
        Long deviceId = event.getDeviceId();
        log.info("处理设备上线事件，设备ID：{}", deviceId);

        Device device = deviceMapper.selectById(deviceId);
        if (device != null) {
            device.setStatus(1); // 在线
            device.setLastActiveTime(LocalDateTime.now());
            device.setUpdateTime(LocalDateTime.now());
            deviceMapper.updateById(device);

            log.info("设备状态已更新为在线，设备ID：{}，最后活跃时间：{}", deviceId, device.getLastActiveTime());
        }
    }

    /**
     * 处理设备离线事件
     * @param event 设备离线事件
     */
    @EventListener
    public void handleDeviceOfflineEvent(DeviceOfflineEvent event) {
        Long deviceId = event.getDeviceId();
        log.info("处理设备离线事件，设备ID：{}", deviceId);

        Device device = deviceMapper.selectById(deviceId);
        if (device != null) {
            device.setStatus(0); // 离线
            device.setUpdateTime(LocalDateTime.now());
            deviceMapper.updateById(device);

            log.info("设备状态已更新为离线，设备ID：{}", deviceId);
        }
    }

    /**
     * 处理设备禁用事件
     * @param event 设备禁用事件
     */
    @EventListener
    public void handleDeviceDisabledEvent(DeviceDisabledEvent event) {
        Long deviceId = event.getDeviceId();
        log.info("处理设备禁用事件，设备ID：{}", deviceId);

        Device device = deviceMapper.selectById(deviceId);
        if (device != null) {
            device.setStatus(2); // 禁用
            device.setUpdateTime(LocalDateTime.now());
            deviceMapper.updateById(device);

            log.info("设备状态已更新为禁用，设备ID：{}", deviceId);
        }
    }
}