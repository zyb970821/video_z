package com.videoz.common.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * SHA-256 哈希工具类。
 *
 * 用途：
 * refresh token 等敏感凭证在存 Redis 前，先转成哈希再存，
 * 这样即使 Redis 被攻破，拿到的也是不可逆的哈希，而不是明文。
 *
 * 为什么是静态方法？
 * SHA-256 是纯函数（同样的输入永远得到同样的输出）、无状态、不依赖任何 Spring 组件，
 * 用静态方法最简洁，也符合 UserContext 这类工具类的风格。
 */
public final class Sha256Util {

    // 私有构造器：工具类禁止实例化
    private Sha256Util() {
    }

    /**
     * 计算字符串的 SHA-256 哈希，返回小写十六进制字符串。
     *
     * @param input 原始字符串（如 refresh token 明文）
     * @return 64 位十六进制哈希字符串
     */
    public static String hash(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);   // 转成小写十六进制字符串
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 是所有 JDK 都内置的算法，理论上不会走到这里
            throw new IllegalStateException("SHA-256 算法不可用", e);
        }
    }
}
