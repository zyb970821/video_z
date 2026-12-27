package com.videoz.module.user.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 更新用户资料的请求参数对象（DTO）。
 *
 * 注意：这里只放了「允许用户自己修改」的字段（昵称、头像、性别、签名），
 * 没有 username（账号）、password（密码）、status（状态）等字段——
 * 这样即使前端恶意多传参数，也映射不到 DTO 上，从源头防止越权修改敏感字段。
 */
@Data
public class UserUpdateDTO {

    private String nickname;

    private String avatar;

    private Integer gender;

    @Size(max = 100, message = "Signature must not exceed 100 characters")
    private String signature;
}
