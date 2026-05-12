package com.aiot.common.core.page;

import lombok.Data;

import java.io.Serializable;

/**
 * 分页请求参数封装类
 * 用于接收前端分页查询参数
 */
@Data
public class PageRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 默认页码
     */
    private static final Long DEFAULT_CURRENT = 1L;

    /**
     * 默认每页记录数
     */
    private static final Long DEFAULT_SIZE = 10L;

    /**
     * 最大每页记录数 - 防止查询过多数据
     */
    private static final Long MAX_SIZE = 100L;

    /**
     * 当前页码 - 默认第1页
     */
    private Long current = DEFAULT_CURRENT;

    /**
     * 每页记录数 - 默认10条
     */
    private Long size = DEFAULT_SIZE;

    /**
     * 排序字段 - 默认为空
     */
    private String orderBy;

    /**
     * 排序方式 - asc 或 desc
     */
    private String orderDirection = "desc";

    /**
     * 获取当前页码（如果小于1则返回默认页码）
     *
     * @return 当前页码
     */
    public Long getCurrent() {
        if (current == null || current < 1) {
            return DEFAULT_CURRENT;
        }
        return current;
    }

    /**
     * 获取每页记录数（限制最大值）
     *
     * @return 每页记录数
     */
    public Long getSize() {
        if (size == null || size < 1) {
            return DEFAULT_SIZE;
        }
        if (size > MAX_SIZE) {
            return MAX_SIZE;
        }
        return size;
    }

    /**
     * 计算偏移量
     *
     * @return 偏移量
     */
    public Long getOffset() {
        return (getCurrent() - 1) * getSize();
    }
}
