package com.videoz.module.user.service;

import com.videoz.module.user.dto.UserUpdateDTO;
import com.videoz.module.user.vo.UserVO;

/**
 * 用户服务接口。
 */
public interface UserService {

    /** 查询当前登录用户信息（从 UserContext 拿用户 ID） */
    UserVO getCurrentUser();

    /** 根据 ID 查询用户信息 */
    UserVO getUserById(Long id);

    /** 更新当前登录用户的资料 */
    void updateCurrentUser(UserUpdateDTO dto);
}
