package com.example.quiz.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * 轻量缓存封装：
 * 1. Redis 不可用 / 被关闭时自动降级为「直接查库」，不影响功能
 * 2. 统一 JSON 序列化，避免 JDK 序列化在不同版本间不兼容
 */
@Component
public class CacheClient {

    private static final Logger log = LoggerFactory.getLogger(CacheClient.class);

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;
    private final boolean enabled;

    public CacheClient(StringRedisTemplate redis,
                       ObjectMapper objectMapper,
                       @Value("${app.cache.enabled:true}") boolean enabled) {
        this.redis = redis;
        this.objectMapper = objectMapper;
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void set(String key, Object value, Duration ttl) {
        if (!enabled) {
            return;
        }
        try {
            redis.opsForValue().set(key, objectMapper.writeValueAsString(value), ttl);
        } catch (Exception e) {
            // 缓存写失败不能影响主流程
            log.warn("缓存写入失败 key={}, 原因={}", key, e.getMessage());
        }
    }

    public <T> T get(String key, Class<T> type) {
        if (!enabled) {
            return null;
        }
        try {
            String json = redis.opsForValue().get(key);
            return json == null ? null : objectMapper.readValue(json, type);
        } catch (Exception e) {
            log.warn("缓存读取失败 key={}, 原因={}", key, e.getMessage());
            return null;
        }
    }

    public void delete(String key) {
        if (!enabled) {
            return;
        }
        try {
            redis.delete(key);
        } catch (Exception e) {
            log.warn("缓存删除失败 key={}, 原因={}", key, e.getMessage());
        }
    }

    /**
     * 按前缀批量失效。用 SCAN 而不是 KEYS，避免大 key 空间阻塞 Redis
     */
    public void deleteByPrefix(String prefix) {
        if (!enabled) {
            return;
        }
        try (Cursor<String> cursor = redis.scan(
                ScanOptions.scanOptions().match(prefix + "*").count(200).build())) {
            List<String> keys = new ArrayList<>();
            cursor.forEachRemaining(keys::add);
            if (!keys.isEmpty()) {
                redis.delete(keys);
            }
        } catch (Exception e) {
            log.warn("缓存批量删除失败 prefix={}, 原因={}", prefix, e.getMessage());
        }
    }
}
