package com.videoz.common.util;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.experimental.UtilityClass;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

/**
 * Cookie 工具类：统一封装「写入」和「清除」HttpOnly Cookie。
 *
 * 用途：refresh token 走 HttpOnly Cookie 下发，登录和刷新接口都要用到，
 * 抽成工具类避免重复代码。
 */
@Component
public final class CookieUtil {

    /** refresh token 的 Cookie 名字 */
    private static final String REFRESH_COOKIE_NAME = "refreshToken";

    /** refresh token 有效期：7 天（单位秒） */
    private static final int REFRESH_MAX_AGE = 7 * 24 * 3600;

    /** Cookie 生效路径：只在 /auth 下携带 */
    private static final String REFRESH_PATH = "/auth";

    // 私有构造器：工具类禁止实例化
    private CookieUtil() {
    }

    /**
     * 写入 refresh token Cookie（HttpOnly，登录/刷新成功时调用）。
     */
    public static void addRefreshCookie(HttpServletResponse response, String refreshToken) {
        ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE_NAME, refreshToken)
                .httpOnly(true)              // JS 读不到，防 XSS
                .secure(false)               // 本地 http 开发环境用 false，上线改 true
                .sameSite("Lax")             // 防 CSRF
                .path(REFRESH_PATH)
                .maxAge(REFRESH_MAX_AGE)     // 7 天
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    /**
     * 清除 refresh token Cookie（登出时调用）。
     * 注意：path 必须和写入时完全一致，否则清不掉。
     */
    public static void clearRefreshCookie(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE_NAME, "")
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .path(REFRESH_PATH)
                .maxAge(0)                   // maxAge=0 表示立即删除
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
    /**
     * 从请求读取RefreshToken
     *
     * @param request
     */
    public static String getRefreshCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (REFRESH_COOKIE_NAME.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }

}
