package com.videoz.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 注册请求参数对象。
 *
 * <p>用到的校验注解（都属于 Jakarta Validation 规范）：
 * <ul>
 *   <li>@NotBlank —— 非空、非空串</li>
 *   <li>@Size —— 字符串长度限制</li>
 *   <li>@Pattern —— 正则表达式校验（这里校验手机号格式）</li>
 * </ul>
 * 校验规则写在 DTO 上，Controller 用 @Valid 触发，保证「脏数据」进不了 Service 层。
 */
@Data
public class RegisterDTO {

    @NotBlank(message = "用户名不能为空")
    @Size(min = 2, max = 20, message = "用户名长度需在2-20之间")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 32, message = "密码长度需在6-32之间")
    private String password;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    private String email;
}
