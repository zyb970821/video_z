package com.videoz.common.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 统一状态码枚举。
 *
 * <p>为什么需要它？前后端约定一套固定的 code，前端根据 code 判断请求是否成功，
 * 而不是靠解析 message 字符串。这样 App 和 Web 两端的处理逻辑一致。
 */
@Getter
@AllArgsConstructor   // Lombok：生成带全部字段的构造方法
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    FAIL(500, "操作失败"),
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "没有权限"),
    NOT_FOUND(404, "资源不存在");

    /** 状态码（与 HTTP 状态码习惯保持一致） */
    private final int code;
    /** 状态描述 */
    private final String message;
}
