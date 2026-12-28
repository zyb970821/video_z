package com.videoz.common.config;

import com.videoz.common.interceptor.AuthInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web 配置类：注册拦截器 + 配置跨域。
 *
 * 实现 WebMvcConfigurer 接口，可以自定义 Spring MVC 的各种行为（拦截器、跨域、静态资源映射、参数解析等），
 * 而不需要写 XML 配置。
 */
@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    /**
     * 注册登录拦截器。
     * - addPathPatterns("/**") —— 拦截所有路径
     * - excludePathPatterns(...) —— 排除不需要登录态的路径（登录/注册接口、接口文档等）
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/auth/login",
                        "/auth/register",
                        "/auth/refresh",          // 登录、注册接口无需登录态
                        "/doc.html",         // Knife4j 接口文档页面
                        "/webjars/**",       // Knife4j 静态资源
                        "/swagger-ui/**",
                        "/v3/api-docs/**",
                        "/error"             // Spring 默认错误页
                );
    }

    /**
     * 配置跨域（CORS）。
     * 因为 App 是原生请求、Web 前端通常跑在独立域名/端口上，浏览器会限制跨域访问，
     * 这里允许所有来源跨域调用后端接口。
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")                    // 所有接口都允许跨域
                .allowedOriginPatterns("*")           // 允许任意来源（生产环境建议收紧为具体域名）
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")  // 允许的请求方法
                .allowedHeaders("*")                  // 允许任意请求头
                .allowCredentials(true)               // 允许携带 Cookie/凭证
                .maxAge(3600);                        // 预检请求结果缓存 1 小时
    }
}
