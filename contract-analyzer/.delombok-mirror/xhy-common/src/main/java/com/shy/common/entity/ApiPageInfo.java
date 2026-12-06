package com.shy.common.entity;

import java.io.Serializable;
import java.util.List;

/**
 * 通用分页对象
 * @author ：ZhaoYuhao
 * @date   ：2025/5/30 16:01
 */
public class ApiPageInfo<T> implements Serializable {
    //当前页列表
    private List<T> list;
    //总页数
    private int total;

    public List<T> getList() {
        return this.list;
    }

    public int getTotal() {
        return this.total;
    }

    public void setList(final List<T> list) {
        this.list = list;
    }

    public void setTotal(final int total) {
        this.total = total;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ApiPageInfo)) return false;
        final ApiPageInfo<?> other = (ApiPageInfo<?>) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.getTotal() != other.getTotal()) return false;
        final Object this$list = this.getList();
        final Object other$list = other.getList();
        if (this$list == null ? other$list != null : !this$list.equals(other$list)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ApiPageInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + this.getTotal();
        final Object $list = this.getList();
        result = result * PRIME + ($list == null ? 43 : $list.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ApiPageInfo(list=" + this.getList() + ", total=" + this.getTotal() + ")";
    }

    public ApiPageInfo(final List<T> list, final int total) {
        this.list = list;
        this.total = total;
    }

    public ApiPageInfo() {
    }
}
