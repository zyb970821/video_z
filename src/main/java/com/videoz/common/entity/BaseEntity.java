package com.videoz.common.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 实体基类：所有数据库实体（User、Video 等）都继承它，把公共字段抽出来避免重复。
 *
 * <h3>MyBatis-Plus 注解逐个解释</h3>
 * <ul>
 *   <li>@TableId —— 标记主键字段；type = IdType.AUTO 表示主键由数据库「自增」生成
 *       （对应建表语句里的 AUTO_INCREMENT），插入时无需手动赋值。</li>
 *   <li>@TableField(fill = FieldFill.INSERT) —— 该字段在「插入」时由
 *       MyMetaObjectHandler 自动填充值</li>
 *   <li>@TableField(fill = FieldFill.INSERT_UPDATE) —— 插入和更新时都会自动填充</li>
 *   <li>@TableLogic —— 逻辑删除标记：调用 deleteById 时 MyBatis-Plus 不会真的执行
 *       DELETE 语句，而是执行 UPDATE 把这个字段置 1；查询时自动过滤已删除数据</li>
 * </ul>
 *
 * <p>字段说明：
 * <ul>
 *   <li>id —— 主键（数据库自增）</li>
 *   <li>createTime —— 创建时间（插入时自动填充）</li>
 *   <li>updateTime —— 更新时间（插入和更新时自动填充）</li>
 *   <li>deleted —— 逻辑删除标记，0=未删除，1=已删除</li>
 * </ul>
 */
@Data
public class BaseEntity implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    @TableField(fill = FieldFill.INSERT)
    private Integer deleted;
}
