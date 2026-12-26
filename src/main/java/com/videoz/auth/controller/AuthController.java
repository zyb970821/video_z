package com.videoz.auth.controller;

import com.videoz.auth.dto.LoginDTO;
import com.videoz.auth.dto.RegisterDTO;
import com.videoz.auth.service.AuthService;
import com.videoz.auth.vo.LoginVO;
import com.videoz.common.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口层（Controller）。
 *
 * <h3>Controller 的职责（重要！）</h3>
 * Controller 只负责三件事：<b>接收参数 → 调用 Service → 返回结果</b>，
 * 不写任何业务逻辑（业务在 Service 层），这样才能做到分层清晰、各司其职。
 *
 * <h3>用到的注解</h3>
 * <ul>
 *   <li>@RestController —— @Controller + @ResponseBody：方法返回值直接序列化成 JSON 返回，
 *       而不是跳转到某个页面（前后端分离项目都用它）</li>
 *   <li>@RequestMapping("/auth") —— 类级别的路径前缀，下面所有接口都在 /auth 下</li>
 *   <li>@PostMapping("/login") —— 只处理 POST 请求，完整路径 = /auth/login</li>
 *   <li>@RequestBody —— 把请求体里的 JSON 自动反序列化成 LoginDTO 对象</li>
 *   <li>@Valid —— 触发 LoginDTO 里声明的参数校验（@NotBlank 等）</li>
 * </ul>
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;   // 依赖业务层，不依赖具体实现

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.success(authService.login(dto));   // 统一包装成 Result 返回
    }

    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterDTO dto) {
        authService.register(dto);
        return Result.success();   // 注册成功，无返回数据，用 Result<Void>
    }
}
