package com.shy.db.vo;

import java.io.Serializable;
import java.util.List;

/**
 * 申报主题分页出参（GET /admin/committeeActivityTopic/list）：{@code {list, total}}。
 */
public class CommitteeActivityTopicPageVo implements Serializable {
    /**
     * 当前页主题列表
     */
    private List<CommitteeActivityTopicVo> list;
    /**
     * 总条数（PageHelper 统计）
     */
    private Integer total;
    private static final long serialVersionUID = 1L;

    public CommitteeActivityTopicPageVo() {
    }

    /**
     * 当前页主题列表
     */
    public List<CommitteeActivityTopicVo> getList() {
        return this.list;
    }

    /**
     * 总条数（PageHelper 统计）
     */
    public Integer getTotal() {
        return this.total;
    }

    /**
     * 当前页主题列表
     */
    public void setList(final List<CommitteeActivityTopicVo> list) {
        this.list = list;
    }

    /**
     * 总条数（PageHelper 统计）
     */
    public void setTotal(final Integer total) {
        this.total = total;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CommitteeActivityTopicPageVo)) return false;
        final CommitteeActivityTopicPageVo other = (CommitteeActivityTopicPageVo) o;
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
        return other instanceof CommitteeActivityTopicPageVo;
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
        return "CommitteeActivityTopicPageVo(list=" + this.getList() + ", total=" + this.getTotal() + ")";
    }
}
