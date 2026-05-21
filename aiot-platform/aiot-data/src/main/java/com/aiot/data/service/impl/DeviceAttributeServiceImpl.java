package com.aiot.data.service.impl;

import com.aiot.data.service.DeviceAttributeService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * 设备属性服务实现类
 * 基于Redis存储设备属性数据
 * 设备属性是指设备的静态配置信息，如型号、厂商、安装位置等
 */
@Service
@RequiredArgsConstructor
public class DeviceAttributeServiceImpl implements DeviceAttributeService {

    private static final Logger log = LoggerFactory.getLogger(DeviceAttributeServiceImpl.class);

    /**
     * Redis模板
     * 用于操作Redis缓存数据库
     */
    private final RedisTemplate<String, String> redisTemplate;

    /**
     * 设备属性键前缀
     * 用于在Redis中区分不同设备的数据
     */
    private static final String ATTRIBUTE_KEY_PREFIX = "device:attribute:";

    /**
     * 属性过期时间（秒）
     * 属性数据7天后过期
     */
    private static final long ATTRIBUTE_EXPIRE_SECONDS = 7 * 24 * 60 * 60;

    /**
     * 获取设备属性
     * 根据设备ID查询设备的完整属性信息
     *
     * @param deviceId 设备唯一标识符
     * @return 设备属性映射
     */
    @Override
    public Map<String, String> getAttributes(String deviceId) {
        if (deviceId == null || deviceId.isEmpty()) {
            throw new IllegalArgumentException("设备ID不能为空");
        }

        String key = buildKey(deviceId);
        Map<Object, Object> entries = redisTemplate.opsForHash().entries(key);

        Map<String, String> attributes = new HashMap<>();
        for (Map.Entry<Object, Object> entry : entries.entrySet()) {
            attributes.put(entry.getKey().toString(), entry.getValue().toString());
        }

        log.debug("获取设备属性 - 设备: {}, 属性数量: {}", deviceId, attributes.size());
        return attributes;
    }

    /**
     * 获取指定属性值
     * 根据设备ID和属性名称获取单个属性值
     *
     * @param deviceId   设备唯一标识符
     * @param attributeName 属性名称
     * @return 属性值
     */
    @Override
    public Optional<String> getAttribute(String deviceId, String attributeName) {
        if (deviceId == null || deviceId.isEmpty()) {
            throw new IllegalArgumentException("设备ID不能为空");
        }
        if (attributeName == null || attributeName.isEmpty()) {
            throw new IllegalArgumentException("属性名称不能为空");
        }

        String key = buildKey(deviceId);
        Object value = redisTemplate.opsForHash().get(key, attributeName);

        if (value != null) {
            log.debug("获取设备属性值 - 设备: {}, 属性: {}, 值: {}",
                    deviceId, attributeName, value);
            return Optional.of(value.toString());
        }

        log.debug("设备属性不存在 - 设备: {}, 属性: {}", deviceId, attributeName);
        return Optional.empty();
    }

    /**
     * 保存设备属性
     * 保存或更新设备的单个属性
     *
     * @param deviceId   设备唯一标识符
     * @param attributeName  属性名称
     * @param attributeValue 属性值
     */
    @Override
    public void saveAttribute(String deviceId, String attributeName, String attributeValue) {
        if (deviceId == null || deviceId.isEmpty()) {
            throw new IllegalArgumentException("设备ID不能为空");
        }
        if (attributeName == null || attributeName.isEmpty()) {
            throw new IllegalArgumentException("属性名称不能为空");
        }

        String key = buildKey(deviceId);
        redisTemplate.opsForHash().put(key, attributeName, attributeValue);
        redisTemplate.expire(key, ATTRIBUTE_EXPIRE_SECONDS, TimeUnit.SECONDS);

        log.info("保存设备属性 - 设备: {}, 属性: {}, 值: {}",
                deviceId, attributeName, attributeValue);
    }

    /**
     * 批量保存设备属性
     * 一次性保存或更新设备的多个属性
     *
     * @param deviceId   设备唯一标识符
     * @param attributes 属性映射
     */
    @Override
    public void saveAttributes(String deviceId, Map<String, String> attributes) {
        if (deviceId == null || deviceId.isEmpty()) {
            throw new IllegalArgumentException("设备ID不能为空");
        }
        if (attributes == null || attributes.isEmpty()) {
            throw new IllegalArgumentException("属性映射不能为空");
        }

        String key = buildKey(deviceId);
        redisTemplate.opsForHash().putAll(key, attributes);
        redisTemplate.expire(key, ATTRIBUTE_EXPIRE_SECONDS, TimeUnit.SECONDS);

        log.info("批量保存设备属性 - 设备: {}, 属性数量: {}",
                deviceId, attributes.size());
    }

    /**
     * 删除设备属性
     * 删除设备的指定属性
     *
     * @param deviceId      设备唯一标识符
     * @param attributeName 属性名称
     */
    @Override
    public void deleteAttribute(String deviceId, String attributeName) {
        if (deviceId == null || deviceId.isEmpty()) {
            throw new IllegalArgumentException("设备ID不能为空");
        }
        if (attributeName == null || attributeName.isEmpty()) {
            throw new IllegalArgumentException("属性名称不能为空");
        }

        String key = buildKey(deviceId);
        redisTemplate.opsForHash().delete(key, attributeName);

        log.info("删除设备属性 - 设备: {}, 属性: {}", deviceId, attributeName);
    }

    /**
     * 批量删除设备属性
     *
     * @param deviceId       设备唯一标识符
     * @param attributeNames 属性名称列表
     */
    @Override
    public void deleteAttributes(String deviceId, List<String> attributeNames) {
        if (deviceId == null || deviceId.isEmpty()) {
            throw new IllegalArgumentException("设备ID不能为空");
        }
        if (attributeNames == null || attributeNames.isEmpty()) {
            throw new IllegalArgumentException("属性名称列表不能为空");
        }

        String key = buildKey(deviceId);
        redisTemplate.opsForHash().delete(key, attributeNames.toArray());

        log.info("批量删除设备属性 - 设备: {}, 属性数量: {}",
                deviceId, attributeNames.size());
    }

    /**
     * 清空设备所有属性
     *
     * @param deviceId 设备唯一标识符
     */
    @Override
    public void clearAttributes(String deviceId) {
        if (deviceId == null || deviceId.isEmpty()) {
            throw new IllegalArgumentException("设备ID不能为空");
        }

        String key = buildKey(deviceId);
        redisTemplate.delete(key);

        log.info("清空设备所有属性 - 设备: {}", deviceId);
    }

    /**
     * 检查属性是否存在
     *
     * @param deviceId      设备唯一标识符
     * @param attributeName 属性名称
     * @return true表示存在，false表示不存在
     */
    @Override
    public boolean hasAttribute(String deviceId, String attributeName) {
        if (deviceId == null || deviceId.isEmpty()) {
            throw new IllegalArgumentException("设备ID不能为空");
        }
        if (attributeName == null || attributeName.isEmpty()) {
            throw new IllegalArgumentException("属性名称不能为空");
        }

        String key = buildKey(deviceId);
        return redisTemplate.opsForHash().hasKey(key, attributeName);
    }

    /**
     * 获取设备属性数量
     *
     * @param deviceId 设备唯一标识符
     * @return 属性数量
     */
    @Override
    public Long getAttributeCount(String deviceId) {
        if (deviceId == null || deviceId.isEmpty()) {
            throw new IllegalArgumentException("设备ID不能为空");
        }

        String key = buildKey(deviceId);
        Long size = redisTemplate.opsForHash().size(key);

        log.debug("获取设备属性数量 - 设备: {}, 数量: {}", deviceId, size);
        return size != null ? size : 0L;
    }

    /**
     * 批量获取多设备属性
     *
     * @param deviceIds 设备ID列表
     * @return 各设备属性映射
     */
    @Override
    public Map<String, Map<String, String>> getAttributesBatch(List<String> deviceIds) {
        if (deviceIds == null || deviceIds.isEmpty()) {
            throw new IllegalArgumentException("设备ID列表不能为空");
        }

        Map<String, Map<String, String>> result = new HashMap<>();
        for (String deviceId : deviceIds) {
            result.put(deviceId, getAttributes(deviceId));
        }

        log.debug("批量获取设备属性 - 设备数量: {}", deviceIds.size());
        return result;
    }

    /**
     * 构建Redis键
     *
     * @param deviceId 设备ID
     * @return Redis键
     */
    private String buildKey(String deviceId) {
        return ATTRIBUTE_KEY_PREFIX + deviceId;
    }
}