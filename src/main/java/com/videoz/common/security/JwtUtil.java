package com.videoz.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;

/**
 * JWT 工具类：负责 Token 的生成、解析、校验。
 *
 * 什么是 JWT？
 * JWT（Json Web Token）是一种无状态的认证方式。登录成功后服务端颁发一个 Token 给客户端，
 * 之后客户端每次请求都带上它，服务端校验 Token 即可确认身份，服务端不需要保存会话，
 * 特别适合 App + Web 多端同时使用的场景。
 *
 * 一个 JWT 由三部分组成，用「点」连接：header.payload.signature
 * - header —— 声明签名算法（这里是 HS256）
 * - payload —— 载荷，存放业务数据（这里存了用户 ID 作为 subject）
 * - signature —— 用密钥对前两部分做签名，防止被篡改
 * 注意：payload 只是 Base64 编码，任何人都能解开看，所以不要把密码等敏感信息放进 Token。
 */
@Component   // 注册为 Spring Bean，供拦截器、登录服务注入使用
public class JwtUtil {

    // 以下 4 个值通过 @Value 从 application.yml 的 videoz.jwt.* 配置中注入
    @Value("${videoz.jwt.secret}")
    private String secret;

    @Value("${videoz.jwt.header}")
    private String header;

    @Value("${videoz.jwt.prefix}")
    private String prefix;

    @Value("${videoz.jwt.access-expire-minutes}")
    private long accessExpireMinutes;

    @Value("${videoz.jwt.refresh-expire-days}")
    private long refreshExpireDays;

    /** token 类型常量：access / refresh */
    public static final String TYPE_ACCESS = "access";
    public static final String TYPE_REFRESH = "refresh";

    /** 签名密钥对象（由 secret 字符串转换而来，HMAC 算法需用 SecretKey 类型） */
    private SecretKey key;

    /**
     * @PostConstruct：Spring 在完成依赖注入后、Bean 使用前会自动调用一次该方法。
     * 这里把配置里的 secret 字符串转成 HMAC 签名所需的 Key 对象。
     */
    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 生成 Token。
     * subject（主题）字段存放用户 ID，并设置签发时间和过期时间。
     */
    // access token：短时效（15 分钟），给业务接口鉴权用
    public String generateAccessToken(Long userId) {
        return buildToken(userId, accessExpireMinutes * 60 * 1000, TYPE_ACCESS);
    }

    // refresh token：长时效（7 天），专门用来换新 access
    public String generateRefreshToken(Long userId) {
        return buildToken(userId, refreshExpireDays * 24 * 3600 * 1000, TYPE_REFRESH);
    }

    // 公共的构建方法（避免两个方法重复代码）
    private String buildToken(Long userId, long expireMillis, String type) {
        Date now = new Date();
        Date expire = new Date(now.getTime() + expireMillis);
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("type", type)              // 加 type 字段区分
                .issuedAt(now)
                .expiration(expire)
                .signWith(key)                    // 新版 API：算法由密钥自动推断
                .compact();
    }


    /**
     * 从 Access Token 中解析出用户 ID，并校验 type 必须为 access。
     */
    public Long getUserIdFromAccessToken(String token) {
        return getUserId(token, TYPE_ACCESS);
    }

    /**
     * 从 Refresh Token 中解析出用户 ID，并校验 type 必须为 refresh。
     */
    public Long getUserIdFromRefreshToken(String token) {
        return getUserId(token, TYPE_REFRESH);
    }

    /**
     * 解析 Token 并校验类型，返回用户 ID。
     * 如果签名不对、过期、或 type 与期望不符，都会抛出异常，由调用方处理。
     */
    private Long getUserId(String token, String expectedType) {
        Claims claims = parseClaims(token);
        String type = claims.get("type", String.class);
        if (!expectedType.equals(type)) {
            throw new JwtException("token 类型不匹配");
        }
        return Long.valueOf(claims.getSubject());
    }

    /**
     * 校验 Token 是否合法。
     * 只要解析过程抛出任何异常（签名不对、已过期、格式错误等），都判定为不合法。
     */
    public boolean validateToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 从请求头中提取 Token。
     * 标准格式：Authorization: Bearer xxxxx，这里去掉 "Bearer " 前缀，只返回后面的部分。
     */
    public String resolveToken(HttpServletRequest request) {
        String bearer = request.getHeader(header);
        if (StringUtils.hasText(bearer) && bearer.startsWith(prefix)) {
            return bearer.substring(prefix.length());
        }
        return null;
    }

    /**
     * 解析 Token，拿到 payload 里的所有声明（Claims）。
     * 新版 API：verifyWith 指定密钥验签，parseSignedClaims 解析并校验，失败抛异常。
     */
    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)            // 用同一个密钥验证签名
                .build()
                .parseSignedClaims(token)   // 解析并校验，失败抛异常
                .getPayload();              // 返回 payload
    }
}
