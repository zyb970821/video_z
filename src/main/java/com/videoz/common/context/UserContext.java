package com.videoz.common.context;

/**
 * 当前登录用户上下文（基于 ThreadLocal）。
 *
 * <h3>ThreadLocal 是什么？</h3>
 * 每个请求在 Tomcat 中由独立线程处理，ThreadLocal 为每个线程提供一份独立的数据副本，
 * 因此往 ThreadLocal 里存「当前用户 ID」，在当前请求的任意方法里都能取到，且互不串扰。
 *
 * <h3>为什么要用它？</h3>
 * 如果没有它，想要在 Service 层知道「是谁在操作」，就得把 userId 一层层作为参数传下去，
 * 代码会非常啰嗦。用 ThreadLocal + 拦截器，在请求进入时写入一次，后续随时可取。
 *
 * <p>⚠️ 关键：使用完必须 clear()，否则线程被线程池复用后，可能读到上一个请求残留的数据
 * （内存泄漏 + 数据串号）。这里在 AuthInterceptor.afterCompletion 中统一清理。
 */
public class UserContext {

    private static final ThreadLocal<Long> CURRENT_USER = new ThreadLocal<>();

    /** 写入当前用户 ID（由 AuthInterceptor 在请求进入时调用） */
    public static void setUserId(Long userId) {
        CURRENT_USER.set(userId);
    }

    /** 获取当前用户 ID；未登录时返回 null */
    public static Long getUserId() {
        return CURRENT_USER.get();
    }

    /** 清除数据，防止线程复用导致的数据污染（由 AuthInterceptor 在请求结束时调用） */
    public static void clear() {
        CURRENT_USER.remove();
    }
}
