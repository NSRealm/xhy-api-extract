package com.shy.common.dto;

import java.util.List;

/**
 * @author lxl
 * @Description 分页查询结果
 * @createTime 2025年09月15日 14:11:00
 */
public class PageResult<T> {
    private List<T> list;
    private Integer total;

    public PageResult() {
    }

    public List<T> getList() {
        return this.list;
    }

    public Integer getTotal() {
        return this.total;
    }

    public void setList(final List<T> list) {
        this.list = list;
    }

    public void setTotal(final Integer total) {
        this.total = total;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PageResult)) return false;
        final PageResult<?> other = (PageResult<?>) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$total = this.getTotal();
        final Object other$total = other.getTotal();
        if (this$total == null ? other$total != null : !this$total.equals(other$total)) return false;
        final Object this$list = this.getList();
        final Object other$list = other.getList();
        if (this$list == null ? other$list != null : !this$list.equals(other$list)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PageResult;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $total = this.getTotal();
        result = result * PRIME + ($total == null ? 43 : $total.hashCode());
        final Object $list = this.getList();
        result = result * PRIME + ($list == null ? 43 : $list.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PageResult(list=" + this.getList() + ", total=" + this.getTotal() + ")";
    }
}
