package com.videoz.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Redis 配置类。
 *
 * <p>为什么需要自定义 RedisTemplate？Spring Boot 默认注入的 RedisTemplate 使用 JDK 自带的
 * 序列化方式，存进去的 key/value 会是类似 \xAC\xED\x00... 的二进制乱码，而且对象必须实现
 * Serializable。这里改成：
 * <ul>
 *   <li>key 用 String 序列化 —— 在 redis-cli 里能直接看到可读的 key</li>
 *   <li>value 用 JSON 序列化 —— 存对象时自动转 JSON，取出来自动转回对象，直观且通用</li>
 * </ul>
 */
@Configuration
public class RedisConfig {

    /**
     * 自定义 RedisTemplate。参数 RedisConnectionFactory 由 Spring Boot 自动注入（来自配置文件的连接信息）。
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);

        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer();

        // key 和 hash 的 key 用字符串序列化（可读）
        template.setKeySerializer(stringSerializer);
        template.setHashKeySerializer(stringSerializer);
        // value 和 hash 的 value 用 JSON 序列化
        template.setValueSerializer(jsonSerializer);
        template.setHashValueSerializer(jsonSerializer);

        template.afterPropertiesSet();   // 初始化完成后生效
        return template;
    }
}
