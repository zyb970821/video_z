package com.videoz.common.interceptor;

import com.videoz.common.context.UserContext;
import com.videoz.common.security.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 登录拦截器：在每个请求进入 Controller 之前，解析请求头里的 Token，把用户 ID 写入 UserContext。
 *
 * <h3>拦截器（Interceptor）是什么？</h3>
 * 它是 Spring MVC 的组件，作用类似于 Servlet 的 Filter，可以在请求到达 Controller 之前、
 * 以及响应返回之前插入自定义逻辑。这里用它做登录态的统一处理。
 *
 * <p>执行时机：
 * <ul>
 *   <li>preHandle —— Controller 执行前</li>
 *   <li>postHandle —— Controller 执行后、视图渲染前</li>
 *   <li>afterCompletion —— 整个请求结束后（无论是否抛异常都会执行）</li>
 * </ul>
 *
 * <p>本拦截器只是「尝试解析」Token：能解析就写入 UserContext，不能就保持为空。
 * 至于哪些接口需要强制登录，由具体 Controller/Service 判断 UserContext.getUserId() 是否为 null。
 */
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String token = jwtUtil.resolveToken(request);       // 1. 从请求头取出 Token
        if (token != null && jwtUtil.validateToken(token)) { // 2. 校验是否合法
            UserContext.setUserId(jwtUtil.getUserId(token)); // 3. 合法则把用户 ID 存入上下文
        }
        return true;   // 返回 true 表示放行，继续后续流程
    }

    /**
     * 请求结束后清理 ThreadLocal，防止线程复用导致数据串号（必须做！）。
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }
}
