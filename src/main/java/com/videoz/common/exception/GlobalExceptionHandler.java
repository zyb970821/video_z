package com.videoz.common.exception;

import com.videoz.common.result.Result;
import com.videoz.common.result.ResultCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器。
 *
 * <h3>@RestControllerAdvice 的作用</h3>
 * 它是 @ControllerAdvice + @ResponseBody 的组合：
 * <ul>
 *   <li>@ControllerAdvice —— 拦截所有 Controller 抛出的异常</li>
 *   <li>@ResponseBody —— 返回值自动序列化为 JSON 写入响应体</li>
 * </ul>
 * 这样 Controller 里就不用写任何 try/catch，异常统一在这里处理并转成 Result 返回。
 *
 * <h3>异常处理流程</h3>
 * Controller 抛异常 -> 由本类中匹配的 @ExceptionHandler 方法处理 -> 返回统一格式 Result。
 */
@Slf4j   // Lombok：自动生成 log 日志对象
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理业务异常（我们自己 throw 的 BusinessException）。
     * 打印 warn 级别日志即可，因为这是可预期的业务问题，不是程序 bug。
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusiness(BusinessException e) {
        log.warn("业务异常: {}", e.getMessage());
        return Result.fail(e.getCode(), e.getMessage());
    }

    /**
     * 处理参数校验异常（@RequestBody + @Valid 校验失败时抛出）。
     * 例如注册时用户名长度不符合 @Size 限制，就会进入这里。
     * 取出第一条错误信息返回给前端，避免抛出一大堆难以阅读的英文错误。
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValid(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .findFirst()                                   // 只取第一个错误字段
                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                .orElse(ResultCode.PARAM_ERROR.getMessage());
        return Result.fail(ResultCode.PARAM_ERROR.getCode(), msg);
    }

    /**
     * 处理表单绑定异常（@ModelAttribute 或普通表单参数校验失败时抛出）。
     */
    @ExceptionHandler(BindException.class)
    public Result<Void> handleBind(BindException e) {
        return Result.fail(ResultCode.PARAM_ERROR.getCode(), e.getMessage());
    }

    /**
     * 兜底异常：捕获上面没覆盖到的所有异常（如空指针、SQL 异常等）。
     * 打印 error 级别日志（含堆栈），方便排查；但只返回给用户一句模糊提示，避免泄露内部细节。
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        log.error("系统异常", e);
        return Result.fail(ResultCode.FAIL.getCode(), "系统繁忙，请稍后重试");
    }
}
