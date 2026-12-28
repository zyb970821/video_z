package com.videoz.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.videoz.auth.dto.LoginDTO;
import com.videoz.auth.dto.RegisterDTO;
import com.videoz.auth.service.AuthService;
import com.videoz.auth.vo.LoginVO;
import com.videoz.common.exception.BusinessException;
import com.videoz.common.result.ResultCode;
import com.videoz.common.security.JwtUtil;
import com.videoz.common.util.RedisUtil;
import com.videoz.common.util.Sha256Util;
import com.videoz.module.user.entity.User;
import com.videoz.module.user.mapper.UserMapper;
import com.videoz.module.user.service.UserService;
import com.videoz.module.user.vo.UserVO;
import io.jsonwebtoken.ExpiredJwtException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.concurrent.TimeUnit;

/**
 * 认证服务实现类，承载具体的登录/注册业务逻辑。
 *
 * 依赖注入说明
 * 类上标注 @Service 表示这是一个业务层 Bean，交给 Spring 管理。
 * 字段上用 @RequiredArgsConstructor + final 修饰，Lombok 会生成「含所有 final 字段的构造器」，
 * Spring 发现只有一个构造器时，会自动用它完成依赖注入（无需再写 @Autowired）。
 * 这是官方推荐的「构造器注入」，比字段注入更安全、更易测试。
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;   // 操作数据库的用户 Mapper
    private final JwtUtil jwtUtil;         // 生成 Token 的工具
    private final BCryptPasswordEncoder passwordEncoder;   // 密码加密/校验
    private final RedisUtil redisUtil;
    private final UserService userService;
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
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername()));
        if (user == null) {
            throw new BusinessException("账号不存在");   // 业务异常，交给全局异常处理器
        }
        // BCrypt 每次加密结果都不同，必须用 matches 比对，不能 equals
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException("密码错误");
        }
        String accessToken = jwtUtil.generateAccessToken(user.getId());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId());
        try {
            redisUtil.set("refresh:" + user.getId(), Sha256Util.hash(refreshToken), 7, TimeUnit.DAYS);
        } catch (Exception e) {
            log.warn("redis set refresh token error,userId:{}", user.getId(), e);
        }
        return buildLoginVO(user.getId(), accessToken, refreshToken);
    }

    /**
     * 注册逻辑：
     * 1. 校验两次密码一致
     * 2. 检查用户名是否已被占用
     * 3. 检查邮箱是否已被使用（邮箱非必填，只有填了才校验）
     * 4. 组装字段、密码加密后保存用户
     */
    @Override
    public void register(RegisterDTO dto) {
        // 1. 两次密码一致性校验：DTO 的 @Pattern 只能校验格式，无法比较两个字段是否相等
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new BusinessException("两次输入的密码不一致");
        }
        // 2. 校验用户名是否已存在
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (count > 0) {
            throw new BusinessException("用户已存在");
        }
        // 3. 校验邮箱是否已被使用（邮箱非必填，只有填了才查重）
        if (StringUtils.hasText(dto.getEmail())) {
            Long emailCount = userMapper.selectCount(new LambdaQueryWrapper<User>()
                    .eq(User::getEmail, dto.getEmail()));
            if (emailCount > 0) {
                throw new BusinessException("邮箱已使用");
            }
        }
        // 4. 组装 User 实体并保存；可空字段空串统一转 null
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));   // BCrypt 加密后存储
        user.setNickname(StringUtils.hasText(dto.getNickname()) ? dto.getNickname() : null);
        user.setPhone(StringUtils.hasText(dto.getPhone()) ? dto.getPhone() : null);
        user.setEmail(StringUtils.hasText(dto.getEmail()) ? dto.getEmail() : null);
        user.setGender(dto.getGender());
        user.setSignature(StringUtils.hasText(dto.getSignature()) ? dto.getSignature() : null);
        user.setBirthday(dto.getBirthday());
        // insert：MyBatis-Plus 自动生成 INSERT 语句；id、createTime 等公共字段由框架自动填充
        userMapper.insert(user);
    }

    @Override
    public LoginVO refresh(String refreshToken) {
        // 1. 解析 refresh token：验签 + 校验 type=refresh + 校验是否过期
        Long userId;
        try {
            userId = jwtUtil.getUserIdFromRefreshToken(refreshToken);
        } catch (ExpiredJwtException e) {
            // JWT 已过期
            throw new BusinessException(ResultCode.REFRESH_TOKEN_EXPIRED);
        } catch (Exception e) {
            // 签名错误 / 类型不匹配 / 格式错误等
            throw new BusinessException(ResultCode.REFRESH_TOKEN_INVALID);
        }

        // 2. 查 Redis 白名单，比对哈希
        String savedHash;
        try {
            savedHash = (String) redisUtil.get("refresh:" + userId);
        } catch (Exception e) {
            log.error("刷新失败, 读取 Redis 异常, userId={}", userId, e);
            throw new BusinessException(ResultCode.REFRESH_FAIL);
        }
        if (savedHash == null) {
            // 服务端已无记录：已过期或已登出
            log.info("refresh token 已过期, userId={}", userId);
            throw new BusinessException(ResultCode.REFRESH_TOKEN_EXPIRED);
        }
        if (!Sha256Util.hash(refreshToken).equals(savedHash)) {
            // 哈希对不上 → 被轮换掉的旧 token 重放，疑似盗用，吊销整个会话
            log.warn("检测到 refresh token 重放，疑似盗用, userId={}", userId);
            redisUtil.delete("refresh:" + userId);
            throw new BusinessException(ResultCode.REFRESH_TOKEN_INVALID);
        }

        // 3. 轮换：签发新 access + refresh，并覆盖白名单
        String newAccessToken = jwtUtil.generateAccessToken(userId);
        String newRefreshToken = jwtUtil.generateRefreshToken(userId);
        try {
            redisUtil.set("refresh:" + userId, Sha256Util.hash(newRefreshToken), 7, TimeUnit.DAYS);
        } catch (Exception e) {
            log.error("刷新失败, redis set 异常, userId={}", userId, e);
            throw new BusinessException(ResultCode.REFRESH_FAIL);
        }
        return buildLoginVO(userId, newAccessToken, newRefreshToken);
    }

    @Override
    public void logout(Long userId) {
        try {
            redisUtil.delete("refresh:" + userId);
        } catch (Exception e) {
            log.warn("登出销毁 refresh token 失败, userId={}", userId, e);
        }
    }

    /*构建LoginVO*/
    private LoginVO buildLoginVO(Long userId, String accessToken, String refreshToken) {
        UserVO userVO = userService.getUserById(userId);   // 复用 UserService 查用户信息
        return LoginVO.builder()
                .token(accessToken)
                .refreshToken(refreshToken)
                .userInfo(userVO)
                .build();
    }
}
