package com.videoz.module.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.videoz.module.user.entity.User;

/**
 * 用户数据访问层（Mapper）。
 *
 * <p>继承 MyBatis-Plus 的 BaseMapper<User> 后，<b>不需要写任何 SQL 和实现类</b>，
 * 框架自动提供了常用方法，例如：
 * <ul>
 *   <li>insert(user) —— 插入</li>
 *   <li>deleteById(id) —— 按主键删除（配合 @TableLogic 会变成逻辑删除）</li>
 *   <li>updateById(user) —— 按主键更新</li>
 *   <li>selectById(id) —— 按主键查询</li>
 *   <li>selectOne(wrapper) / selectList(wrapper) / selectCount(wrapper) —— 条件查询</li>
 *   <li>selectPage(page, wrapper) —— 分页查询</li>
 * </ul>
 * 遇到复杂 SQL（多表关联等）时，才需要在这里手写方法 + 对应的 XML 或 @Select 注解。
 */
public interface UserMapper extends BaseMapper<User> {
}
