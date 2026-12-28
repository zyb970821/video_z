package com.videoz.common.result;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一返回结果包装类（泛型 T 表示返回的数据类型）。
 *
 * 所有 Controller 的接口都返回 Result 对象，格式固定为：{ code, message, data }。
 * 好处：
 * 1. 前端只需要写一套解析逻辑，App 和 Web 通用
 * 2. 配合全局异常处理器，异常也统一转成这个结构，避免各种乱七八糟的返回
 *
 * 实现 Serializable 是为了方便后续可能出现的 RPC 调用 / 缓存序列化。
 */
@Data   // Lombok：自动生成 getter/setter/toString/equals/hashCode
public class Result<T> implements Serializable {

    /** 状态码：200 成功，其余为失败 */
    private int code;
    /** 提示信息 */
    private String message;
    /** 实际数据（可能为 null） */
    private T data;

    /** 成功（无数据） */
    public static <T> Result<T> success() {
        return success(null);
    }

    /** 成功（携带数据） */
    public static <T> Result<T> success(T data) {
        Result<T> r = new Result<>();
        r.code = ResultCode.SUCCESS.getCode();
        r.message = ResultCode.SUCCESS.getMessage();
        r.data = data;
        return r;
    }

    /** 成功（携带数据，使用预定义状态码，如刷新成功） */
    public static <T> Result<T> success(ResultCode resultCode, T data) {
        Result<T> r = new Result<>();
        r.code = resultCode.getCode();
        r.message = resultCode.getMessage();
        r.data = data;
        return r;
    }

    /** 失败（自定义提示信息） */
    public static <T> Result<T> fail(String message) {
        return fail(ResultCode.FAIL.getCode(), message);
    }

    /** 失败（使用预定义状态码） */
    public static <T> Result<T> fail(ResultCode resultCode) {
        return fail(resultCode.getCode(), resultCode.getMessage());
    }

    /** 失败（自定义状态码 + 提示信息） */
    public static <T> Result<T> fail(int code, String message) {
        Result<T> r = new Result<>();
        r.code = code;
        r.message = message;
        return r;
    }
}
