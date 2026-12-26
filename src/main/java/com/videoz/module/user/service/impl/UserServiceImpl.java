package com.videoz.module.user.service.impl;

import com.videoz.common.context.UserContext;
import com.videoz.common.exception.BusinessException;
import com.videoz.module.user.dto.UserUpdateDTO;
import com.videoz.module.user.entity.User;
import com.videoz.module.user.mapper.UserMapper;
import com.videoz.module.user.service.UserService;
import com.videoz.module.user.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

/**
 * 用户服务实现类。
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;

    /**
     * 获取当前登录用户：用户 ID 不从前端传（前端不可信），
     * 而是从 UserContext（拦截器解析 Token 后写入）中获取，保证拿到的就是「登录的那个人」。
     */
    @Override
    public UserVO getCurrentUser() {
        return getUserById(UserContext.getUserId());
    }

    @Override
    public UserVO getUserById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        // 关键步骤：Entity -> VO 的转换，剥离 password 等敏感字段
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);   // Spring 工具类：把同名字段的值自动拷贝过去
        return vo;
    }

    @Override
    public void updateCurrentUser(UserUpdateDTO dto) {
        Long userId = UserContext.getUserId();
        User user = new User();
        user.setId(userId);                 // 只设置主键，MyBatis-Plus 的 updateById 只更新非 null 字段
        BeanUtils.copyProperties(dto, user); // 把 DTO 里非 null 的字段拷贝到 user 上
        userMapper.updateById(user);         // 按主键更新
    }
}
