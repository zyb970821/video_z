package com.videoz.common.result;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 分页返回对象（泛型 T 为列表元素的类型）。
 *
 * <p>列表类接口（视频列表、评论列表等）统一返回这个结构，
 * 前端拿到 total + pageNum + pageSize 就能渲染分页控件。
 */
@Data
public class PageResult<T> implements Serializable {

    /** 总记录数 */
    private long total;
    /** 当前页码（从 1 开始） */
    private long pageNum;
    /** 每页条数 */
    private long pageSize;
    /** 当前页的数据列表 */
    private List<T> records;

    /** 静态工厂方法，方便快捷构造 */
    public static <T> PageResult<T> of(long total, long pageNum, long pageSize, List<T> records) {
        PageResult<T> p = new PageResult<>();
        p.total = total;
        p.pageNum = pageNum;
        p.pageSize = pageSize;
        p.records = records;
        return p;
    }
}
