package com.videoz.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码加密配置。
 *
 * 把 BCryptPasswordEncoder 注册为 Spring Bean，供认证等模块统一注入使用。
 * 它是线程安全的、无状态的，单例共享即可。
 *
 * 为什么用 BCrypt 而不是 MD5？
 * - MD5 无盐且计算快，容易被彩虹表/暴力破解；
 * - BCrypt 内置随机盐，且计算开销可控（可配置 cost 因子），
 *   同一个密码每次加密结果都不同，只能通过 matches 比对，不能直接 equals。
 */
@Configuration
public class PasswordConfig {

    /**
     * 默认 cost=10；可根据安全需求调整，cost 越大越慢也越安全。
     */
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
