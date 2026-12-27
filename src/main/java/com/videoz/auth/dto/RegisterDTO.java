package com.videoz.auth.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.time.Period;

/**
 * 注册请求参数对象。
 *
 * 字段校验规则严格对应 user 表的 NOT NULL 约束：
 * - username 登录名：必填（NOT NULL），2-24 位
 * - password 登录密码：必填（NOT NULL），8-20 位，必须同时包含大写字母、小写字母、数字、特殊字符
 * - confirmPassword 确认密码：必填，与 password 的一致性校验在 Service 层完成
 * - nickname 昵称：非必填（NULL），最多 32 字
 * - phone 手机号：非必填（NULL），填了需符合中国手机号格式
 * - email 邮箱：非必填（NULL），填了需符合邮箱格式
 * - gender 性别：必填（NOT NULL，0未知 1男 2女）
 * - signature 个性签名：非必填（NULL），最多 255 字
 * - birthday 生日：必填（NOT NULL），年龄 5-100 岁
 */
@Data
public class RegisterDTO {

    @NotBlank(message = "Username cannot be empty")
    @Size(min = 2, max = 24, message = "Username must be 2-24 characters long")
    private String username;

    @NotBlank(message = "Password cannot be empty")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^a-zA-Z0-9]).{8,20}$",
            message = "Password must be 8-20 characters and contain uppercase, lowercase, digit and special character")
    private String password;

    @NotBlank(message = "Please confirm your password")
    private String confirmPassword;

    @Size(max = 32, message = "Nickname must not exceed 32 characters")
    private String nickname;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "Invalid phone number format")
    private String phone;

    @Email(message = "Invalid email format")
    private String email;

    @NotNull(message = "Gender cannot be empty")
    private Integer gender;

    @Size(max = 255, message = "Signature must not exceed 255 characters")
    private String signature;

    @NotNull(message = "Birthday cannot be empty")
    @Past(message = "Birthday must be in the past")
    private LocalDate birthday;

    /**
     * 校验年龄在 5-100 岁之间。
     * AssertTrue 注解：方法返回 true 才通过校验；birthday 为 null 时放行（由 @NotNull 处理）。
     */
    @AssertTrue(message = "Age must be between 5 and 100")
    public boolean isAgeValid() {
        if (birthday == null) {
            return true;
        }
        int age = Period.between(birthday, LocalDate.now()).getYears();
        return age >= 5 && age <= 100;
    }
}
