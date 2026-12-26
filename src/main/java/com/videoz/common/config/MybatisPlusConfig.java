package com.videoz.common.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 配置类。
 *
 * <p>MyBatis-Plus 的分页、乐观锁等功能都是通过「插件」实现的。
 * 这里配置的是分页插件：注册 PaginationInnerInterceptor，并指定数据库类型为 MySQL，
 * 之后使用 Page 对象调用 Mapper 时，MyBatis-Plus 会自动在 SQL 末尾拼接 LIMIT 实现物理分页。
 */
@Configuration   // 标记这是一个配置类，里面的 @Bean 方法会被 Spring 执行并把返回值放进容器
public class MybatisPlusConfig {

    /**
     * @Bean 的作用：把方法返回值注册为 Spring Bean，由 Spring 管理生命周期。
     * 返回 MybatisPlusInterceptor，并往里面添加分页内部拦截器。
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // DbType.MYSQL 让分页插件生成 MySQL 方言的分页 SQL
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }
}
