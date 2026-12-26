package com.videoz.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

/**
 * JWT 工具类：负责 Token 的生成、解析、校验。
 *
 * <h3>什么是 JWT？</h3>
 * JWT（Json Web Token）是一种无状态的认证方式。登录成功后服务端颁发一个 Token 给客户端，
 * 之后客户端每次请求都带上它，服务端校验 Token 即可确认身份，<b>服务端不需要保存会话</b>，
 * 特别适合 App + Web 多端同时使用的场景。
 *
 * <p>一个 JWT 由三部分组成，用「点」连接：<b>header.payload.signature</b>
 * <ul>
 *   <li>header —— 声明签名算法（这里是 HS256）</li>
 *   <li>payload —— 载荷，存放业务数据（这里存了用户 ID 作为 subject）</li>
 *   <li>signature —— 用密钥对前两部分做签名，防止被篡改</li>
 * </ul>
 * 注意：payload 只是 Base64 编码，任何人都能解开看，所以<b>不要把密码等敏感信息放进 Token</b>。
 */
@Component   // 注册为 Spring Bean，供拦截器、登录服务注入使用
public class JwtUtil {

    // 以下 4 个值通过 @Value 从 application.yml 的 videoz.jwt.* 配置中注入
    @Value("${videoz.jwt.secret}")
    private String secret;

    @Value("${videoz.jwt.expire-hours}")
    private long expireHours;

    @Value("${videoz.jwt.header}")
    private String header;

    @Value("${videoz.jwt.prefix}")
    private String prefix;

    /** 签名密钥对象（由 secret 字符串转换而来） */
    private Key key;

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
    public String generateToken(Long userId) {
        Date now = new Date();
        Date expire = new Date(now.getTime() + expireHours * 3600 * 1000);   // 过期时间 = 当前 + 有效期
        return Jwts.builder()
                .setSubject(String.valueOf(userId))   // 把用户 ID 放进 payload
                .setIssuedAt(now)                     // 签发时间
                .setExpiration(expire)                // 过期时间
                .signWith(key, SignatureAlgorithm.HS256)  // 用密钥 + HS256 算法签名
                .compact();                           // 拼成最终字符串
    }

    /** 从 Token 中解析出用户 ID（subject） */
    public Long getUserId(String token) {
        return Long.valueOf(parseClaims(token).getSubject());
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
     * 如果签名不匹配或 Token 过期，会抛出异常，由调用方决定如何处理。
     */
    private Claims parseClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)          // 用同一个密钥验证签名
                .build()
                .parseClaimsJws(token)       // 解析并校验，失败抛异常
                .getBody();                  // 返回 payload
    }
}
