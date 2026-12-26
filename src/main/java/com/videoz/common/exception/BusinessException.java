package com.videoz.common.exception;

import com.videoz.common.result.ResultCode;
import lombok.Getter;

/**
 * 业务异常（自定义运行时异常）。
 *
 * <p>业务逻辑中遇到「不符合预期但属于正常业务」的情况（如用户名重复、密码错误、余额不足），
 * 不要返回 null 或 -1 之类的魔法值，而是直接 <b>throw new BusinessException("提示信息")</b>，
 * 让调用方不需要到处写 if 判断，由全局异常处理器统一兜底转成 Result 返回给前端。
 *
 * <p>继承 RuntimeException 的原因：非受检异常，不需要强制在方法签名上声明 throws，
 * 可以跨越多层调用直接向上抛出，直到被 GlobalExceptionHandler 捕获。
 */
@Getter   // Lombok：生成 getCode()，方便异常处理器读取
public class BusinessException extends RuntimeException {

    /** 状态码 */
    private final int code;

    public BusinessException(String message) {
        super(message);                 // 调用父类构造，把 message 存起来
        this.code = ResultCode.FAIL.getCode();
    }

    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
