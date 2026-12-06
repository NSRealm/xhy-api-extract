package com.shy.superAdmin.dto;

import java.util.List;

/**
 * 会话记录列表分页返回：{@code total} 是**会话数**（与 list 粒度一致，不是表行数、也不是轮数）。
 */
public class AiChatSessionPageVo {
    /**
     * 命中会话数
     */
    private Long total;
    /**
     * 当前页会话（按最后活跃时间倒序）
     */
    private List<AiChatSessionVo> list;

    public AiChatSessionPageVo() {
    }

    /**
     * 命中会话数
     */
    public Long getTotal() {
        return this.total;
    }

    /**
     * 当前页会话（按最后活跃时间倒序）
     */
    public List<AiChatSessionVo> getList() {
        return this.list;
    }

    /**
     * 命中会话数
     */
    public void setTotal(final Long total) {
        this.total = total;
    }

    /**
     * 当前页会话（按最后活跃时间倒序）
     */
    public void setList(final List<AiChatSessionVo> list) {
        this.list = list;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AiChatSessionPageVo)) return false;
        final AiChatSessionPageVo other = (AiChatSessionPageVo) o;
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
        return other instanceof AiChatSessionPageVo;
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
        return "AiChatSessionPageVo(total=" + this.getTotal() + ", list=" + this.getList() + ")";
    }
}
