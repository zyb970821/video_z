package com.videoz.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

/**
 * 注册请求参数对象。
 *
 * 前端注册时回传的字段及校验规则：
 * - username 登录名：必填，2-24 位
 * - password 登录密码：必填，8-20 位，必须同时包含大写字母、小写字母、数字、特殊字符
 * - confirmPassword 确认密码：必填，与 password 的一致性校验在 Service 层完成
 * - nickname 昵称：必填，最多 32 字
 * - phone 手机号：必填，中国手机号格式
 * - email 邮箱：非必填，填了需符合邮箱格式
 * - gender 性别：必填（0未知 1男 2女）
 * - signature 个性签名：非必填，最多 255 字
 * - birthday 生日：必填
 */
@Data
public class RegisterDTO {

    @NotBlank(message = "用户名不能为空")
    @Size(min = 2, max = 24, message = "用户名长度需在2-24之间")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^a-zA-Z0-9]).{8,20}$",
            message = "密码需8-20位，且包含大写字母、小写字母、数字和特殊字符")
    private String password;

    @NotBlank(message = "请再次输入密码")
    private String confirmPassword;

    @NotBlank(message = "昵称不能为空")
    @Size(max = 32, message = "昵称不能超过32个字符")
    private String nickname;

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @Email(message = "邮箱格式不正确")
    private String email;

    @NotNull(message = "性别不能为空")
    private Integer gender;

    @Size(max = 255, message = "个性签名不能超过255个字符")
    private String signature;

    @NotNull(message = "生日不能为空")
    private LocalDate birthday;
}
