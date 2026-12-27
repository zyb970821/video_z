package com.videoz.common.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.videoz.common.context.UserContext;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 公共字段自动填充处理器。
 *
 * 原理：实现了 MyBatis-Plus 提供的 MetaObjectHandler 接口，
 * 在执行 insert / update 之前，MyBatis-Plus 会回调这里的 insertFill / updateFill 方法，
 * 我们把 createTime、updateTime、deleted 这些「每个实体都有的字段」自动填好，
 * 业务代码里就不用每次都手动 set 了。
 *
 * 哪些字段需要填充，由实体里 @TableField(fill = ...) 声明，两者配合使用。
 */
@Component   // 注册为 Spring Bean，MyBatis-Plus 会自动发现并启用它
public class MyMetaObjectHandler implements MetaObjectHandler {

    /**
     * 插入数据前触发：自动填充创建时间、更新时间、逻辑删除标记。
     * strictInsertFill 只有在字段值为 null 时才会填充，不会覆盖调用方显式传入的值。
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, LocalDateTime.now());
        this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
        this.strictInsertFill(metaObject, "deleted", Integer.class, 0);
        // 创建人 / 更新人：取当前登录用户 ID，未登录（如注册）时兜底为 system
        String operator = currentOperator();
        this.strictInsertFill(metaObject, "createBy", String.class, operator);
        this.strictInsertFill(metaObject, "updateBy", String.class, operator);
    }

    /**
     * 更新数据前触发：自动填充更新时间、更新人。
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
        this.strictUpdateFill(metaObject, "updateBy", String.class, currentOperator());
    }

    /**
     * 当前操作人：从登录上下文取用户 ID（转字符串）。
     * 未登录场景（如注册、系统任务）返回 "system"。
     */
    private String currentOperator() {
        Long userId = UserContext.getUserId();
        return userId != null ? String.valueOf(userId) : "system";
    }
}
