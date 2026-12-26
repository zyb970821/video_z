package com.videoz.module.user.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户信息视图对象（VO），用于<b>返回给前端展示</b>。
 *
 * <p>对比 User 实体，这里<b>刻意去掉了 password 字段</b>——这是最关键的一点：
 * 如果直接把 User 实体返回给前端，密码（即使是加密的）也会泄露出去。
 * 所以实践中约定：Entity 不出 Controller，出参一律用 VO 做字段裁剪和脱敏。
 */
@Data
public class UserVO {

    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private String phone;
    private String email;
    private Integer gender;
    private String signature;
    private LocalDateTime createTime;
}
