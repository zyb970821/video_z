package com.videoz.auth.service;

import com.videoz.auth.dto.LoginDTO;
import com.videoz.auth.dto.RegisterDTO;
import com.videoz.auth.vo.LoginVO;

/**
 * 认证服务接口。
 *
 * 为什么 Service 要拆成「接口 + 实现类（impl）」两层？
 * 这是面向接口编程（依赖倒置）的思想：
 * - Controller 只依赖接口，不关心具体实现，将来替换实现（如换数据库、换加密方式）不影响 Controller
 * - 便于使用 Spring AOP 做事务、日志增强（JDK 动态代理基于接口）
 * - 方便写单元测试时用 Mock 替换真实实现
 */
public interface AuthService {

    /** 登录：校验账号密码，成功返回 Token */
    LoginVO login(LoginDTO dto);

    /** 注册：创建新用户 */
    void register(RegisterDTO dto);

    /** 刷新：用户登录状态持久化 */
    LoginVO refresh(String refreshToken);

    /** 退出登录 */
    void logout(Long userId);
}
