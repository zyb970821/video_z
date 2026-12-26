package com.videoz.common.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 公共字段自动填充处理器。
 *
 * <p>原理：实现了 MyBatis-Plus 提供的 MetaObjectHandler 接口，
 * 在执行 insert / update 之前，MyBatis-Plus 会回调这里的 insertFill / updateFill 方法，
 * 我们把 createTime、updateTime、deleted 这些「每个实体都有的字段」自动填好，
 * 业务代码里就不用每次都手动 set 了。
 *
 * <p>哪些字段需要填充，由实体里 @TableField(fill = ...) 声明，两者配合使用。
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
    }

    /**
     * 更新数据前触发：自动填充更新时间。
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
    }
}
