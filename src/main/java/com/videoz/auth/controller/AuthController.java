package com.videoz.auth.controller;

import com.videoz.auth.dto.LoginDTO;
import com.videoz.auth.dto.RegisterDTO;
import com.videoz.auth.service.AuthService;
import com.videoz.auth.vo.LoginVO;
import com.videoz.common.exception.BusinessException;
import com.videoz.common.result.Result;
import com.videoz.common.result.ResultCode;
import com.videoz.common.util.CookieUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import com.videoz.common.context.UserContext;
import org.springframework.web.bind.annotation.*;

/**
 * 认证接口层（Controller）。
 *
 * Controller 的职责（重要！）
 * Controller 只负责三件事：接收参数 → 调用 Service → 返回结果，
 * 不写任何业务逻辑（业务在 Service 层），这样才能做到分层清晰、各司其职。
 *
 * 用到的注解
 * - @RestController —— @Controller + @ResponseBody：方法返回值直接序列化成 JSON 返回，
 *   而不是跳转到某个页面（前后端分离项目都用它）
 * - @RequestMapping("/auth") —— 类级别的路径前缀，下面所有接口都在 /auth 下
 * - @PostMapping("/login") —— 只处理 POST 请求，完整路径 = /auth/login
 * - @RequestBody —— 把请求体里的 JSON 自动反序列化成 LoginDTO 对象
 * - @Valid —— 触发 LoginDTO 里声明的参数校验（@NotBlank 等）
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;   // 依赖业务层，不依赖具体实现

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto, HttpServletResponse response) {
        LoginVO vo = authService.login(dto);                       // 只调一次，复用 vo
        CookieUtil.addRefreshCookie(response, vo.getRefreshToken());  // refresh token 写进 HttpOnly Cookie
        return Result.success(vo);   // 统一包装成 Result 返回
    }

    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterDTO dto) {
        authService.register(dto);
        return Result.success();   // 注册成功，无返回数据，用 Result<Void>
    }

    @PostMapping("/refresh")
    public Result<LoginVO> refresh(HttpServletRequest request, HttpServletResponse response) {
        String refreshToken = CookieUtil.getRefreshCookie(request);
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new BusinessException(ResultCode.REFRESH_TOKEN_INVALID);
        }
        LoginVO vo = authService.refresh(refreshToken);
        CookieUtil.addRefreshCookie(response, vo.getRefreshToken());
        return Result.success(ResultCode.REFRESH_SUCCESS, vo);
    }

    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request, HttpServletResponse response) {
       Long userId = UserContext.getUserId();
        if (userId != null) {
            authService.logout(userId);   // 吊销 refresh 会话
        }
       CookieUtil.clearRefreshCookie(response);
       return Result.success();
    }

}
