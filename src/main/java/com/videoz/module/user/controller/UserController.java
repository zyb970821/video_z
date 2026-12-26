package com.videoz.module.user.controller;

import com.videoz.common.result.Result;
import com.videoz.module.user.dto.UserUpdateDTO;
import com.videoz.module.user.service.UserService;
import com.videoz.module.user.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户接口层。
 *
 * <p>RESTful 风格说明（用不同的 HTTP 方法表达不同操作）：
 * <ul>
 *   <li>GET —— 查询（查用户信息）</li>
 *   <li>POST —— 新增（注册）</li>
 *   <li>PUT —— 整体更新（修改资料）</li>
 *   <li>DELETE —— 删除</li>
 * </ul>
 */
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /** 查询当前登录用户信息（路径 /user/info） */
    @GetMapping("/info")
    public Result<UserVO> info() {
        return Result.success(userService.getCurrentUser());
    }

    /** 根据 ID 查询任意用户（路径 /user/{id}） */
    @GetMapping("/{id}")
    public Result<UserVO> getUser(@PathVariable Long id) {   // @PathVariable 取 URL 路径里的 {id}
        return Result.success(userService.getUserById(id));
    }

    /** 更新当前登录用户资料（路径 /user/info，方法 PUT） */
    @PutMapping("/info")
    public Result<Void> update(@Valid @RequestBody UserUpdateDTO dto) {
        userService.updateCurrentUser(dto);
        return Result.success();
    }
}
