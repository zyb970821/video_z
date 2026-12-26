package com.videoz.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 视频状态枚举（示例，业务模块中按需扩展）。
 *
 * <p>用枚举而不是魔法数字（0/1/2...）的原因：
 * 代码里写 VideoStatusEnum.PUBLISHED 比写数字 2 可读性高得多，且能避免笔误。
 *
 * <p>视频从上传到展示通常要经过审核流程，状态流转例如：
 * 草稿 -> 审核中 -> 已发布 / 审核不通过 -> 已下架。
 */
@Getter
@AllArgsConstructor
public enum VideoStatusEnum {

    DRAFT(0, "草稿"),
    PENDING(1, "审核中"),
    PUBLISHED(2, "已发布"),
    REJECTED(3, "审核不通过"),
    OFFLINE(4, "已下架");

    /** 状态码（存入数据库的整数值） */
    private final int code;
    /** 状态中文描述 */
    private final String desc;
}
