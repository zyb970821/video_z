package com.videoz.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.videoz.auth.dto.LoginDTO;
import com.videoz.auth.dto.RegisterDTO;
import com.videoz.auth.service.AuthService;
import com.videoz.auth.vo.LoginVO;
import com.videoz.common.exception.BusinessException;
import com.videoz.common.security.JwtUtil;
import com.videoz.module.user.entity.User;
import com.videoz.module.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;

/**
 * 认证服务实现类，承载具体的登录/注册业务逻辑。
 *
 * <h3>依赖注入说明</h3>
 * 类上标注 @Service 表示这是一个业务层 Bean，交给 Spring 管理。
 * 字段上用 @RequiredArgsConstructor + final 修饰，Lombok 会生成「含所有 final 字段的构造器」，
 * Spring 发现只有一个构造器时，会自动用它完成依赖注入（无需再写 @Autowired）。
 * 这是官方推荐的「构造器注入」，比字段注入更安全、更易测试。
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;   // 操作数据库的用户 Mapper
    private final JwtUtil jwtUtil;         // 生成 Token 的工具

    /**
     * 登录逻辑，分三步：
     * 1. 按账号（支持用户名或手机号）查用户
     * 2. 校验密码是否正确
     * 3. 生成并返回 Token
     */
    @Override
    public LoginVO login(LoginDTO dto) {
        // LambdaQueryWrapper：MyBatis-Plus 提供的条件构造器，用 Lambda 表达式写查询条件，
        // 好处是字段名用 User::getUsername 这种「方法引用」表示，字段改名时编译器能检查出来，避免手写字符串出错。
        // eq=等于，or() 后面的条件与前一个条件是「或」关系。
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername())
                .or()
                .eq(User::getPhone, dto.get()));
        if (user == null) {
            throw new BusinessException("账号不存在");   // 业务异常，交给全局异常处理器
        }
        if (!user.getPassword().equals(encrypt(dto.getPassword()))) {
            throw new BusinessException("密码错误");
        }
        String token = jwtUtil.generateToken(user.getId());
        return LoginVO.builder()
                .token(token)
                .userId(user.getId())
                .username(user.getUsername())
                .build();
    }

    /**
     * 注册逻辑：
     * 1. 检查用户名是否已被占用
     * 2. 密码加密后保存用户
     */
    @Override
    public void register(RegisterDTO dto) {
        // selectCount：统计符合条件的记录数，用于判断用户名是否已存在
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(encrypt(dto.getPassword()));   // 密码绝不存明文，必须加密
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        // insert：MyBatis-Plus 自动生成 INSERT 语句；id、createTime 等公共字段由框架自动填充
        userMapper.insert(user);
    }

    /**
     * 密码加密（MD5）。
     * ⚠️ MD5 已不够安全，这里仅作学习示例；生产环境请改用 BCrypt（Spring Security 提供）。
     */
    private String encrypt(String raw) {
        return DigestUtils.md5DigestAsHex(raw.getBytes(StandardCharsets.UTF_8));
    }
}
