package com.shy.db.vo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 阶段分布统计出参 VO（GET /admin/stage/instance/stageCount 的 data 形状）：{@code {list, totalAll}}。
 * <p>
 * totalAll 由 Service 在统计结果上求和后给出（口径：全部活动 = 未删除实例按当前阶段分组后求和，含已归档），
 * 调用方（Controller、业务侧台账）直接取用，不再各自求和。
 */
public class StageCountPageVo implements Serializable {
    /**
     * 各阶段数量（按阶段 sort 升序）
     */
    private List<StageCountVo> list = new ArrayList<>();
    /**
     * 全部合计 = list 各阶段数量之和（含已归档）
     */
    private Integer totalAll = 0;
    private static final long serialVersionUID = 1L;

    public StageCountPageVo() {
    }

    /**
     * 各阶段数量（按阶段 sort 升序）
     */
    public List<StageCountVo> getList() {
        return this.list;
    }

    /**
     * 全部合计 = list 各阶段数量之和（含已归档）
     */
    public Integer getTotalAll() {
        return this.totalAll;
    }

    /**
     * 各阶段数量（按阶段 sort 升序）
     */
    public void setList(final List<StageCountVo> list) {
        this.list = list;
    }

    /**
     * 全部合计 = list 各阶段数量之和（含已归档）
     */
    public void setTotalAll(final Integer totalAll) {
        this.totalAll = totalAll;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof StageCountPageVo)) return false;
        final StageCountPageVo other = (StageCountPageVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$totalAll = this.getTotalAll();
        final Object other$totalAll = other.getTotalAll();
        if (this$totalAll == null ? other$totalAll != null : !this$totalAll.equals(other$totalAll)) return false;
        final Object this$list = this.getList();
        final Object other$list = other.getList();
        if (this$list == null ? other$list != null : !this$list.equals(other$list)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof StageCountPageVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $totalAll = this.getTotalAll();
        result = result * PRIME + ($totalAll == null ? 43 : $totalAll.hashCode());
        final Object $list = this.getList();
        result = result * PRIME + ($list == null ? 43 : $list.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "StageCountPageVo(list=" + this.getList() + ", totalAll=" + this.getTotalAll() + ")";
    }
}
