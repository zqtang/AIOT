package com.aiot.gateway.ratelimit.impl;

import com.aiot.gateway.ratelimit.RateLimitService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 流量控制服务实现类
 * 基于令牌桶算法和滑动窗口算法实现流量控制
 *
 * 实现功能：
 * 1. 设备级别流量限制 - 使用令牌桶算法
 * 2. 系统级别流量限制 - 使用滑动窗口算法
 * 3. 配额统计和管理
 * 4. Redis分布式存储支持
 */
@Service
@Slf4j
public class RateLimitServiceImpl implements RateLimitService {

    /**
     * Redis模板 - 用于分布式存储
     */
    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 设备配额本地缓存
     * key: deviceId, value: 设备配额信息
     */
    private final ConcurrentHashMap<String, DeviceQuota> deviceQuotaCache = new ConcurrentHashMap<>();

    /**
     * 系统配额信息
     */
    private SystemQuota systemQuota;

    /**
     * 默认设备每分钟最大消息数
     */
    private static final long DEFAULT_DEVICE_QUOTA_LIMIT = 1000;

    /**
     * 默认系统每分钟最大请求数
     */
    private static final long DEFAULT_SYSTEM_QUOTA_LIMIT = 100000;

    /**
     * 时间窗口大小（分钟）
     */
    private static final int TIME_WINDOW_MINUTES = 1;

    /**
     * Redis键前缀
     */
    private static final String REDIS_KEY_PREFIX = "aiot:ratelimit:";

    /**
     * 设备配额缓存键
     */
    private static final String DEVICE_QUOTA_KEY = REDIS_KEY_PREFIX + "device:";

    /**
     * 系统配额缓存键
     */
    private static final String SYSTEM_QUOTA_KEY = REDIS_KEY_PREFIX + "system";

    /**
     * 构造函数注入依赖
     */
    public RateLimitServiceImpl(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * 初始化流量控制服务
     * 加载配置并初始化配额信息
     */
    @PostConstruct
    public void init() {
        // 初始化系统配额
        systemQuota = new SystemQuota();
        systemQuota.setQuotaLimit(DEFAULT_SYSTEM_QUOTA_LIMIT);
        systemQuota.setUsedQuota(new AtomicLong(0));
        systemQuota.setWindowStart(System.currentTimeMillis());

        log.info("流量控制服务初始化完成，设备配额限制: {}/分钟，系统配额限制: {}/分钟",
                DEFAULT_DEVICE_QUOTA_LIMIT, DEFAULT_SYSTEM_QUOTA_LIMIT);
    }

    /**
     * 检查设备是否可以发送消息
     * 基于令牌桶算法，每分钟补充令牌
     *
     * @param deviceId 设备ID
     * @param messageSize 消息大小（字节）
     * @return 是否允许发送
     */
    @Override
    public boolean allowDeviceMessage(String deviceId, int messageSize) {
        // 参数校验
        if (deviceId == null || deviceId.isEmpty()) {
            log.warn("设备ID无效");
            return false;
        }

        try {
            // 检查系统级别限制
            if (!allowSystemRequest(1)) {
                log.warn("系统流量超限，设备[{}]消息被限制", deviceId);
                return false;
            }

            // 获取或创建设备配额
            DeviceQuota quota = getOrCreateDeviceQuota(deviceId);

            // 检查时间窗口，如果超时则重置
            long currentTime = System.currentTimeMillis();
            if (currentTime - quota.getWindowStart() > TIME_WINDOW_MINUTES * 60 * 1000) {
                synchronized (quota) {
                    if (currentTime - quota.getWindowStart() > TIME_WINDOW_MINUTES * 60 * 1000) {
                        quota.getUsedQuota().set(0);
                        quota.setWindowStart(currentTime);
                    }
                }
            }

            // 计算需要消耗的令牌数（每1KB一个令牌，不足1KB按1个令牌计算）
            long tokens = Math.max(1, messageSize / 1024);

            // 检查配额是否足够
            long currentUsed = quota.getUsedQuota().get();
            long limit = quota.getQuotaLimit();

            if (currentUsed + tokens <= limit) {
                // 配额足够，增加已使用量
                quota.getUsedQuota().addAndGet(tokens);
                systemQuota.getUsedQuota().incrementAndGet();

                // 尝试更新到Redis
                updateRedisDeviceQuota(deviceId, quota);

                log.debug("设备[{}]消息允许通过，已使用配额: {}/{}", deviceId, currentUsed + tokens, limit);
                return true;
            } else {
                // 配额不足，限流
                log.warn("设备[{}]流量超限，已使用配额: {}/{}", deviceId, currentUsed, limit);
                return false;
            }

        } catch (Exception e) {
            log.error("检查设备流量异常: deviceId={}", deviceId, e);
            // 异常时允许通过，避免影响正常业务
            return true;
        }
    }

    /**
     * 检查系统是否可以处理请求
     * 基于滑动窗口算法实现
     *
     * @param requestSize 请求数量
     * @return 是否允许处理
     */
    @Override
    public boolean allowSystemRequest(int requestSize) {
        try {
            long currentTime = System.currentTimeMillis();

            // 检查时间窗口，如果超时则重置
            synchronized (systemQuota) {
                if (currentTime - systemQuota.getWindowStart() > TIME_WINDOW_MINUTES * 60 * 1000) {
                    systemQuota.getUsedQuota().set(0);
                    systemQuota.setWindowStart(currentTime);
                }
            }

            // 检查系统配额
            long currentUsed = systemQuota.getUsedQuota().get();
            long limit = systemQuota.getQuotaLimit();

            if (currentUsed + requestSize <= limit) {
                // 系统配额足够
                log.debug("系统请求允许通过，已使用配额: {}/{}", currentUsed + requestSize, limit);
                return true;
            } else {
                // 系统配额不足，限流
                log.warn("系统流量超限，已使用配额: {}/{}", currentUsed, limit);
                return false;
            }

        } catch (Exception e) {
            log.error("检查系统流量异常", e);
            // 异常时允许通过
            return true;
        }
    }

    /**
     * 获取设备当前使用配额
     *
     * @param deviceId 设备ID
     * @return 已使用配额
     */
    @Override
    public long getDeviceUsedQuota(String deviceId) {
        if (deviceId == null || deviceId.isEmpty()) {
            return 0;
        }

        try {
            DeviceQuota quota = deviceQuotaCache.get(deviceId);
            if (quota != null) {
                // 检查时间窗口
                long currentTime = System.currentTimeMillis();
                if (currentTime - quota.getWindowStart() > TIME_WINDOW_MINUTES * 60 * 1000) {
                    return 0;
                }
                return quota.getUsedQuota().get();
            }

            // 尝试从Redis获取
            String redisKey = DEVICE_QUOTA_KEY + deviceId;
            Object usedQuota = redisTemplate.opsForValue().get(redisKey + ":used");
            if (usedQuota != null) {
                return ((Number) usedQuota).longValue();
            }

            return 0;

        } catch (Exception e) {
            log.error("获取设备已使用配额异常: deviceId={}", deviceId, e);
            return 0;
        }
    }

    /**
     * 获取设备配额限制
     *
     * @param deviceId 设备ID
     * @return 配额限制
     */
    @Override
    public long getDeviceQuotaLimit(String deviceId) {
        if (deviceId == null || deviceId.isEmpty()) {
            return DEFAULT_DEVICE_QUOTA_LIMIT;
        }

        try {
            DeviceQuota quota = deviceQuotaCache.get(deviceId);
            if (quota != null) {
                return quota.getQuotaLimit();
            }

            // 尝试从Redis获取
            String redisKey = DEVICE_QUOTA_KEY + deviceId;
            Object limit = redisTemplate.opsForValue().get(redisKey + ":limit");
            if (limit != null) {
                return ((Number) limit).longValue();
            }

            return DEFAULT_DEVICE_QUOTA_LIMIT;

        } catch (Exception e) {
            log.error("获取设备配额限制异常: deviceId={}", deviceId, e);
            return DEFAULT_DEVICE_QUOTA_LIMIT;
        }
    }

    /**
     * 重置设备配额
     *
     * @param deviceId 设备ID
     */
    @Override
    public void resetDeviceQuota(String deviceId) {
        if (deviceId == null || deviceId.isEmpty()) {
            return;
        }

        try {
            // 重置本地缓存
            DeviceQuota quota = deviceQuotaCache.get(deviceId);
            if (quota != null) {
                synchronized (quota) {
                    quota.getUsedQuota().set(0);
                    quota.setWindowStart(System.currentTimeMillis());
                }
            }

            // 清除Redis缓存
            String redisKey = DEVICE_QUOTA_KEY + deviceId;
            redisTemplate.delete(redisKey + ":used");
            redisTemplate.delete(redisKey + ":window");

            log.info("设备[{}]配额已重置", deviceId);

        } catch (Exception e) {
            log.error("重置设备配额异常: deviceId={}", deviceId, e);
        }
    }

    /**
     * 获取系统当前使用配额
     *
     * @return 已使用配额
     */
    @Override
    public long getSystemUsedQuota() {
        // 检查时间窗口
        long currentTime = System.currentTimeMillis();
        if (currentTime - systemQuota.getWindowStart() > TIME_WINDOW_MINUTES * 60 * 1000) {
            return 0;
        }
        return systemQuota.getUsedQuota().get();
    }

    /**
     * 获取系统配额限制
     *
     * @return 配额限制
     */
    @Override
    public long getSystemQuotaLimit() {
        return systemQuota.getQuotaLimit();
    }

    /**
     * 获取或创建设备配额
     *
     * @param deviceId 设备ID
     * @return 设备配额
     */
    private DeviceQuota getOrCreateDeviceQuota(String deviceId) {
        DeviceQuota quota = deviceQuotaCache.get(deviceId);
        if (quota == null) {
            quota = new DeviceQuota();
            quota.setDeviceId(deviceId);
            quota.setQuotaLimit(DEFAULT_DEVICE_QUOTA_LIMIT);
            quota.setUsedQuota(new AtomicLong(0));
            quota.setWindowStart(System.currentTimeMillis());

            DeviceQuota existing = deviceQuotaCache.putIfAbsent(deviceId, quota);
            if (existing != null) {
                quota = existing;
            }
        }
        return quota;
    }

    /**
     * 更新Redis中的设备配额
     *
     * @param deviceId 设备ID
     * @param quota 配额信息
     */
    private void updateRedisDeviceQuota(String deviceId, DeviceQuota quota) {
        try {
            String redisKey = DEVICE_QUOTA_KEY + deviceId;

            // 计算过期时间
            long ttl = TIME_WINDOW_MINUTES * 60L;
            Duration expireDuration = Duration.ofSeconds(ttl);

            // 更新已使用配额
            redisTemplate.opsForValue().set(redisKey + ":used", quota.getUsedQuota().get(), expireDuration);

            // 更新配额限制
            redisTemplate.opsForValue().set(redisKey + ":limit", quota.getQuotaLimit(), expireDuration);

            // 更新时间窗口
            redisTemplate.opsForValue().set(redisKey + ":window", quota.getWindowStart(), expireDuration);

        } catch (Exception e) {
            log.error("更新Redis设备配额失败: deviceId={}", deviceId, e);
        }
    }

    // ==================== 内部类定义 ====================

    /**
     * 设备配额信息
     */
    private static class DeviceQuota {
        private String deviceId;
        private long quotaLimit;
        private AtomicLong usedQuota;
        private long windowStart;

        public String getDeviceId() { return deviceId; }
        public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
        public long getQuotaLimit() { return quotaLimit; }
        public void setQuotaLimit(long quotaLimit) { this.quotaLimit = quotaLimit; }
        public AtomicLong getUsedQuota() { return usedQuota; }
        public void setUsedQuota(AtomicLong usedQuota) { this.usedQuota = usedQuota; }
        public long getWindowStart() { return windowStart; }
        public void setWindowStart(long windowStart) { this.windowStart = windowStart; }
    }

    /**
     * 系统配额信息
     */
    private static class SystemQuota {
        private long quotaLimit;
        private AtomicLong usedQuota;
        private long windowStart;

        public long getQuotaLimit() { return quotaLimit; }
        public void setQuotaLimit(long quotaLimit) { this.quotaLimit = quotaLimit; }
        public AtomicLong getUsedQuota() { return usedQuota; }
        public void setUsedQuota(AtomicLong usedQuota) { this.usedQuota = usedQuota; }
        public long getWindowStart() { return windowStart; }
        public void setWindowStart(long windowStart) { this.windowStart = windowStart; }
    }
}