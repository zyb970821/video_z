package com.videoz.auth.vo;

import lombok.Builder;
import lombok.Data;

/**
 * 登录结果返回对象（VO = View Object，视图对象）。
 *
 * 职责：专门用来返回给前端展示的数据。登录成功后把 Token 和用户基本信息返回，
 * 前端保存 Token 用于后续请求鉴权。
 *
 * @Builder：Lombok 注解，生成 Builder 构建模式，可以用
 * LoginVO.builder().token(x).userId(y).build() 的方式优雅地创建对象。
 */
@Data
@Builder
public class LoginVO {

    /** 登录凭证，后续请求放在 Authorization 请求头里 */
    private String token;
    /** refresh token（走 Cookie，前端不存） */
    private String refreshToken;
    /** 用户 ID */
    private Long userId;
    /** 用户名 */
    private String username;
}
