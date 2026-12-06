package com.shy.db.bo;

import com.shy.db.entity.XhyActivity;
import java.io.Serializable;
import java.util.List;

/**
 * AI 开放接口（open/agent/activity）活动列表返回：候选列表 + 命中总数。
 * <p>
 * 为什么要带 total：候选在服务端按 limit 截取（DB 层控量），**只有服务端知道真实命中数**；
 * 智能体拿到 total 才能如实说"共 N 个、这里列出前 M 个"，否则只能把候选数当成命中数断言给用户（假总数）。
 */
public class ActivityAgentListBo implements Serializable {
    /**
     * 候选活动列表：已按 limit 截取，顺序即展示顺序
     */
    private List<XhyActivity> list;
    /**
     * 命中总数：与 list 同筛选条件、不含 limit 的 count（所以恒 &gt;= list.size()）
     */
    private Integer total;

    /**
     * 候选活动列表：已按 limit 截取，顺序即展示顺序
     */
    public List<XhyActivity> getList() {
        return this.list;
    }

    /**
     * 命中总数：与 list 同筛选条件、不含 limit 的 count（所以恒 &gt;= list.size()）
     */
    public Integer getTotal() {
        return this.total;
    }

    /**
     * 候选活动列表：已按 limit 截取，顺序即展示顺序
     */
    public void setList(final List<XhyActivity> list) {
        this.list = list;
    }

    /**
     * 命中总数：与 list 同筛选条件、不含 limit 的 count（所以恒 &gt;= list.size()）
     */
    public void setTotal(final Integer total) {
        this.total = total;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityAgentListBo)) return false;
        final ActivityAgentListBo other = (ActivityAgentListBo) o;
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
        return other instanceof ActivityAgentListBo;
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
        return "ActivityAgentListBo(list=" + this.getList() + ", total=" + this.getTotal() + ")";
    }

    public ActivityAgentListBo() {
    }

    public ActivityAgentListBo(final List<XhyActivity> list, final Integer total) {
        this.list = list;
        this.total = total;
    }
}
