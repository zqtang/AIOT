package com.aiot.data.service.impl;

import com.aiot.data.service.DeviceEventService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 设备事件服务实现类
 * 基于Redis存储设备事件数据
 * 设备事件是指设备产生的各类业务事件，如告警、故障、状态变更等
 */
@Service
@RequiredArgsConstructor
public class DeviceEventServiceImpl implements DeviceEventService {

    private static final Logger log = LoggerFactory.getLogger(DeviceEventServiceImpl.class);

    /**
     * Redis模板
     */
    private final RedisTemplate<String, String> redisTemplate;

    /**
     * JSON序列化工具
     */
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 设备事件列表键前缀
     * 存储设备的事件列表（按时间排序）
     */
    private static final String EVENT_LIST_KEY_PREFIX = "device:events:list:";

    /**
     * 设备事件详情键前缀
     * 存储单个事件的详细信息
     */
    private static final String EVENT_DETAIL_KEY_PREFIX = "device:events:detail:";

    /**
     * 事件列表最大长度
     * 超过此长度会清理旧事件
     */
    private static final int MAX_EVENT_LIST_SIZE = 10000;

    /**
     * 事件数据过期时间（秒）
     * 事件数据30天后过期
     */
    private static final long EVENT_EXPIRE_SECONDS = 30 * 24 * 60 * 60;

    /**
     * 记录设备事件
     * 将设备产生的事件写入事件存储
     *
     * @param deviceId  设备唯一标识符
     * @param eventType 事件类型
     * @param eventData 事件数据
     */
    @Override
    public void recordEvent(String deviceId, String eventType, String eventData) {
        recordEvent(deviceId, eventType, eventData, Instant.now());
    }

    /**
     * 记录设备事件（带时间戳）
     *
     * @param deviceId  设备唯一标识符
     * @param eventType 事件类型
     * @param eventData 事件数据
     * @param timestamp 事件时间戳
     */
    @Override
    public void recordEvent(String deviceId, String eventType, String eventData, Instant timestamp) {
        if (deviceId == null || deviceId.isEmpty()) {
            throw new IllegalArgumentException("设备ID不能为空");
        }
        if (eventType == null || eventType.isEmpty()) {
            throw new IllegalArgumentException("事件类型不能为空");
        }

        String eventId = UUID.randomUUID().toString();

        DeviceEvent event = new DeviceEvent();
        event.setEventId(eventId);
        event.setDeviceId(deviceId);
        event.setEventType(eventType);
        event.setEventData(eventData);
        event.setTimestamp(timestamp);

        try {
            String eventJson = objectMapper.writeValueAsString(event);

            String detailKey = EVENT_DETAIL_KEY_PREFIX + eventId;
            redisTemplate.opsForValue().set(detailKey, eventJson, EVENT_EXPIRE_SECONDS, TimeUnit.SECONDS);

            String listKey = EVENT_LIST_KEY_PREFIX + deviceId;
            redisTemplate.opsForList().leftPush(listKey, eventId);
            redisTemplate.expire(listKey, EVENT_EXPIRE_SECONDS, TimeUnit.SECONDS);

            Long listSize = redisTemplate.opsForList().size(listKey);
            if (listSize != null && listSize > MAX_EVENT_LIST_SIZE) {
                redisTemplate.opsForList().trim(listKey, 0, MAX_EVENT_LIST_SIZE - 1);
            }

            log.info("记录设备事件 - 事件ID: {}, 设备: {}, 类型: {}",
                    eventId, deviceId, eventType);

        } catch (JsonProcessingException e) {
            log.error("事件数据序列化失败 - 设备: {}, 错误: {}", deviceId, e.getMessage());
            throw new RuntimeException("事件数据序列化失败", e);
        }
    }

    /**
     * 查询设备事件列表
     *
     * @param deviceId  设备唯一标识符
     * @param eventType 事件类型（传null表示所有类型）
     * @param startTime 查询开始时间
     * @param endTime   查询结束时间
     * @param limit     返回记录数限制
     * @return 事件列表
     */
    @Override
    public List<DeviceEvent> queryEvents(String deviceId, String eventType,
                                         Instant startTime, Instant endTime, Integer limit) {
        if (deviceId == null || deviceId.isEmpty()) {
            throw new IllegalArgumentException("设备ID不能为空");
        }
        if (startTime == null) {
            startTime = Instant.EPOCH;
        }
        if (endTime == null) {
            endTime = Instant.now();
        }
        if (limit == null || limit <= 0) {
            limit = 100;
        }

        String listKey = EVENT_LIST_KEY_PREFIX + deviceId;
        List<String> eventIds = redisTemplate.opsForList().range(listKey, 0, -1);

        List<DeviceEvent> events = new ArrayList<>();
        if (eventIds == null || eventIds.isEmpty()) {
            return events;
        }

        int count = 0;
        for (String eventId : eventIds) {
            if (count >= limit) {
                break;
            }

            DeviceEvent event = getEventById(eventId);
            if (event == null) {
                continue;
            }

            if (event.getTimestamp().isBefore(startTime) || event.getTimestamp().isAfter(endTime)) {
                continue;
            }

            if (eventType != null && !eventType.isEmpty() && !eventType.equals(event.getEventType())) {
                continue;
            }

            events.add(event);
            count++;
        }

        log.debug("查询设备事件 - 设备: {}, 类型: {}, 返回数量: {}",
                deviceId, eventType, events.size());

        return events;
    }

    /**
     * 查询设备最新事件
     *
     * @param deviceId 设备唯一标识符
     * @param limit    返回记录数限制
     * @return 事件列表
     */
    @Override
    public List<DeviceEvent> queryLatestEvents(String deviceId, Integer limit) {
        if (deviceId == null || deviceId.isEmpty()) {
            throw new IllegalArgumentException("设备ID不能为空");
        }
        if (limit == null || limit <= 0) {
            limit = 10;
        }

        String listKey = EVENT_LIST_KEY_PREFIX + deviceId;
        List<String> eventIds = redisTemplate.opsForList().range(listKey, 0, limit - 1);

        List<DeviceEvent> events = new ArrayList<>();
        if (eventIds == null || eventIds.isEmpty()) {
            return events;
        }

        for (String eventId : eventIds) {
            DeviceEvent event = getEventById(eventId);
            if (event != null) {
                events.add(event);
            }
        }

        log.debug("查询设备最新事件 - 设备: {}, 返回数量: {}",
                deviceId, events.size());

        return events;
    }

    /**
     * 获取设备事件数量
     *
     * @param deviceId  设备唯一标识符
     * @param eventType 事件类型（传null表示所有类型）
     * @param startTime 查询开始时间
     * @param endTime   查询结束时间
     * @return 事件数量
     */
    @Override
    public Long getEventCount(String deviceId, String eventType, Instant startTime, Instant endTime) {
        if (deviceId == null || deviceId.isEmpty()) {
            throw new IllegalArgumentException("设备ID不能为空");
        }
        if (startTime == null) {
            startTime = Instant.EPOCH;
        }
        if (endTime == null) {
            endTime = Instant.now();
        }

        List<DeviceEvent> events = queryEvents(deviceId, eventType, startTime, endTime, Integer.MAX_VALUE);
        return (long) events.size();
    }

    /**
     * 删除设备事件
     *
     * @param deviceId  设备唯一标识符
     * @param eventType 事件类型（传null表示所有类型）
     * @param startTime 删除开始时间
     * @param endTime   删除结束时间
     */
    @Override
    public void deleteEvents(String deviceId, String eventType, Instant startTime, Instant endTime) {
        if (deviceId == null || deviceId.isEmpty()) {
            throw new IllegalArgumentException("设备ID不能为空");
        }
        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException("时间范围不能为空");
        }

        String listKey = EVENT_LIST_KEY_PREFIX + deviceId;
        List<String> eventIds = redisTemplate.opsForList().range(listKey, 0, -1);

        if (eventIds == null || eventIds.isEmpty()) {
            return;
        }

        List<String> toDelete = new ArrayList<>();
        for (String eventId : eventIds) {
            DeviceEvent event = getEventById(eventId);
            if (event == null) {
                continue;
            }

            if (event.getTimestamp().isBefore(startTime) || event.getTimestamp().isAfter(endTime)) {
                continue;
            }

            if (eventType != null && !eventType.isEmpty() && !eventType.equals(event.getEventType())) {
                continue;
            }

            toDelete.add(eventId);
            redisTemplate.delete(EVENT_DETAIL_KEY_PREFIX + eventId);
        }

        for (String eventId : toDelete) {
            redisTemplate.opsForList().remove(listKey, 1, eventId);
        }

        log.info("删除设备事件 - 设备: {}, 类型: {}, 删除数量: {}",
                deviceId, eventType, toDelete.size());
    }

    /**
     * 根据事件ID获取事件详情
     *
     * @param eventId 事件ID
     * @return 事件对象
     */
    private DeviceEvent getEventById(String eventId) {
        String detailKey = EVENT_DETAIL_KEY_PREFIX + eventId;
        String eventJson = redisTemplate.opsForValue().get(detailKey);

        if (eventJson == null) {
            return null;
        }

        try {
            return objectMapper.readValue(eventJson, DeviceEvent.class);
        } catch (JsonProcessingException e) {
            log.error("事件数据反序列化失败 - 事件ID: {}, 错误: {}", eventId, e.getMessage());
            return null;
        }
    }
}