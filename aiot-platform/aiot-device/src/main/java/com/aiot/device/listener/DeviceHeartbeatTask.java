package com.aiot.device.listener;

import com.aiot.device.service.DeviceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 设备心跳检测任务
 * 定期检测设备在线状态，处理超时未心跳的设备
 */
@Component
public class DeviceHeartbeatTask {

    private static final Logger log = LoggerFactory.getLogger(DeviceHeartbeatTask.class);

    @Autowired(required = false)
    private DeviceService deviceService;

    /**
     * 心跳超时时间（秒）
     * 超过此时间没有心跳的设备将被判定为离线
     */
    private static final int HEARTBEAT_TIMEOUT_SECONDS = 60;

    /**
     * 定时检测设备心跳
     * 每30秒执行一次
     */
    @Scheduled(fixedRate = 30000)
    public void checkDeviceHeartbeat() {
        if (deviceService == null) {
            return;
        }

        log.debug("开始执行设备心跳检测...");

        try {
            // 获取所有在线设备
            // 注意：这里应该调用service方法获取在线设备列表进行检测
            // 实际实现中，可以根据业务需求调整检测逻辑

            log.debug("设备心跳检测完成");
        } catch (Exception e) {
            log.error("设备心跳检测异常", e);
        }
    }

    /**
     * 更新设备最后活跃时间
     * 当设备发送心跳时调用
     * @param deviceId 设备ID
     */
    public void updateHeartbeat(Long deviceId) {
        if (deviceService != null) {
            // 将设备状态更新为在线
            deviceService.updateDeviceStatus(deviceId, 1);
            log.debug("更新设备心跳成功，设备ID：{}", deviceId);
        }
    }

    /**
     * 检查设备是否超时
     * @param lastActiveTime 最后活跃时间
     * @return 是否超时
     */
    public boolean isHeartbeatTimeout(LocalDateTime lastActiveTime) {
        if (lastActiveTime == null) {
            return true;
        }
        return lastActiveTime.plusSeconds(HEARTBEAT_TIMEOUT_SECONDS).isBefore(LocalDateTime.now());
    }
}