package com.videoz.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 登录请求参数对象（DTO = Data Transfer Object，数据传输对象）。
 *
 * <p>职责：专门用来<b>接收前端提交的数据</b>。为什么不直接用实体类 User 接收？
 * <ol>
 *   <li>User 有 id、createTime、deleted 等前端不该传的字段，混在一起容易出安全问题</li>
 *   <li>登录只需要「账号 + 密码」两个字段，用专门的 DTO 更清晰</li>
 * </ol>
 *
 * <p>@NotBlank：参数校验注解，要求字符串不能为 null、不能为空串、不能全是空格。
 * 校验在 Controller 层通过 @Valid 触发，失败会抛异常由全局异常处理器统一处理。
 */
@Data
public class LoginDTO {

    @NotBlank(message = "账号不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;
}
