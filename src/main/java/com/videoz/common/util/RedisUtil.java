package com.videoz.common.util;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Redis 常用操作封装。
 *
 * <p>把常用的 set/get/delete 等方法封装起来，业务代码不用直接操作 RedisTemplate，
 * 调用更简洁、语义更清晰。后续可继续补充 list/hash/set 等数据结构的封装。
 */
@Component
@RequiredArgsConstructor   // Lombok：为 final 字段生成构造器，Spring 用它完成依赖注入
public class RedisUtil {

    private final RedisTemplate<String, Object> redisTemplate;

    /** 写入缓存，并设置过期时间（常用于验证码、Token、热点数据） */
    public void set(String key, Object value, long timeout, TimeUnit unit) {
        redisTemplate.opsForValue().set(key, value, timeout, unit);
    }

    /** 读取缓存 */
    public Object get(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    /** 删除缓存 */
    public void delete(String key) {
        redisTemplate.delete(key);
    }

    /** 判断 key 是否存在 */
    public boolean hasKey(String key) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    /**
     * 只有当 key 不存在时才写入（setIfAbsent = SETNX），并设置过期时间。
     * 常用于实现「分布式锁」「幂等控制」「防止重复提交」等场景。
     * 返回 true 表示写入成功（说明之前没有这个 key）。
     */
    public boolean setIfAbsent(String key, Object value, long timeout, TimeUnit unit) {
        return Boolean.TRUE.equals(redisTemplate.opsForValue().setIfAbsent(key, value, timeout, unit));
    }
}
