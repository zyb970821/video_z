package com.videoz.module.user.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.videoz.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 用户实体（Entity / DO），与数据库 user 表一一对应。
 *
 * Entity 的定位
 * Entity 是「数据库表在 Java 里的映射」，一个类对应一张表，一个字段对应一列。
 * 它只负责和数据库打交道，不直接暴露给前端（因为里面有 password 等敏感字段）。
 *
 * 注解说明
 * - @TableName("user") —— 指定映射的表名（默认会把类名转下划线 user 也可以匹配，显式写更清晰）
 * - @Data —— 生成 getter/setter
 * - @EqualsAndHashCode(callSuper = true) —— 生成 equals/hashCode 时把父类字段也算进去
 *
 * id、createTime、updateTime、deleted 四个公共字段继承自 BaseEntity，这里只写业务字段。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user")
public class User extends BaseEntity {

    /** 用户名（登录账号） */
    private String username;

    /** 密码（加密存储） */
    private String password;

    /** 手机号 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 生日 */
    private LocalDate birthday;

    /** 头像图片地址 */
    private String avatar;

    /** 昵称（展示用） */
    private String nickname;

    /** 性别：0未知 1男 2女 */
    private Integer gender;

    /** 个性签名 */
    private String signature;

    /** 账号状态：0正常 1禁用 */
    @TableField("disabled")
    private Integer status;

    /** 角色：admin-管理员 normal-普通用户 */
    private String role;

    /** 创建人（默认用户自己） */
    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    /** 更新人（默认用户自己，敏感操作可改为管理员） */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;
}

