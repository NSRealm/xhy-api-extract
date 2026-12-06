package com.shy.db.util;

import tk.mybatis.mapper.entity.Example;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/7/10
 */
public class ZPExample extends Example {

    /**
     * 物理分页条数，供 {@code CustomerSelectMapper.selectByExampleWithLimit} 使用（为空或 &lt;=0 时不加 LIMIT）。
     * <p>
     * 为什么挂在 Example 上而不是作为方法参数：tk 的 example 语句片段（where/order by）用裸属性名
     * （{@code oredCriteria}/{@code orderByClause}/{@code distinct}）引用参数根对象，一旦方法有多个参数，
     * MyBatis 会把它们包成 ParamMap，这些引用就取不到值；分页参数只能跟着 Example 一起传。
     */
    private Integer limit;

    public ZPExample(Class<?> entityClass) {
        super(entityClass, true, true);
    }

    public Integer getLimit() {
        return limit;
    }

    public ZPExample setLimit(Integer limit) {
        this.limit = limit;
        return this;
    }
}
