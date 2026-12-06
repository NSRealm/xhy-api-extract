package com.shy.db.vo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 活动台账分页出参（GET /admin/committeeActivity/list）：
 * list + total（分页）+ stageCounts + totalAll（阶段节点条口径：未删除实例按当前阶段分组，totalAll = 各阶段数量之和，含已归档）。
 */
public class CommitteeActivityPageVo implements Serializable {
    /**
     * 当前页台账列表
     */
    private List<CommitteeActivityVo> list = new ArrayList<>();
    /**
     * 台账总条数（当前查询条件与数据范围下）
     */
    private Integer total = 0;
    /**
     * 阶段数量（通用引擎 StageInstanceService.stageCount 出参，与台账同一数据范围）
     */
    private List<StageCountVo> stageCounts = new ArrayList<>();
    /**
     * 全部活动数 = stageCounts 各阶段数量求和（含已归档）
     */
    private Integer totalAll = 0;
    private static final long serialVersionUID = 1L;

    public CommitteeActivityPageVo() {
    }

    /**
     * 当前页台账列表
     */
    public List<CommitteeActivityVo> getList() {
        return this.list;
    }

    /**
     * 台账总条数（当前查询条件与数据范围下）
     */
    public Integer getTotal() {
        return this.total;
    }

    /**
     * 阶段数量（通用引擎 StageInstanceService.stageCount 出参，与台账同一数据范围）
     */
    public List<StageCountVo> getStageCounts() {
        return this.stageCounts;
    }

    /**
     * 全部活动数 = stageCounts 各阶段数量求和（含已归档）
     */
    public Integer getTotalAll() {
        return this.totalAll;
    }

    /**
     * 当前页台账列表
     */
    public void setList(final List<CommitteeActivityVo> list) {
        this.list = list;
    }

    /**
     * 台账总条数（当前查询条件与数据范围下）
     */
    public void setTotal(final Integer total) {
        this.total = total;
    }

    /**
     * 阶段数量（通用引擎 StageInstanceService.stageCount 出参，与台账同一数据范围）
     */
    public void setStageCounts(final List<StageCountVo> stageCounts) {
        this.stageCounts = stageCounts;
    }

    /**
     * 全部活动数 = stageCounts 各阶段数量求和（含已归档）
     */
    public void setTotalAll(final Integer totalAll) {
        this.totalAll = totalAll;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CommitteeActivityPageVo)) return false;
        final CommitteeActivityPageVo other = (CommitteeActivityPageVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$total = this.getTotal();
        final Object other$total = other.getTotal();
        if (this$total == null ? other$total != null : !this$total.equals(other$total)) return false;
        final Object this$totalAll = this.getTotalAll();
        final Object other$totalAll = other.getTotalAll();
        if (this$totalAll == null ? other$totalAll != null : !this$totalAll.equals(other$totalAll)) return false;
        final Object this$list = this.getList();
        final Object other$list = other.getList();
        if (this$list == null ? other$list != null : !this$list.equals(other$list)) return false;
        final Object this$stageCounts = this.getStageCounts();
        final Object other$stageCounts = other.getStageCounts();
        if (this$stageCounts == null ? other$stageCounts != null : !this$stageCounts.equals(other$stageCounts)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CommitteeActivityPageVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $total = this.getTotal();
        result = result * PRIME + ($total == null ? 43 : $total.hashCode());
        final Object $totalAll = this.getTotalAll();
        result = result * PRIME + ($totalAll == null ? 43 : $totalAll.hashCode());
        final Object $list = this.getList();
        result = result * PRIME + ($list == null ? 43 : $list.hashCode());
        final Object $stageCounts = this.getStageCounts();
        result = result * PRIME + ($stageCounts == null ? 43 : $stageCounts.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CommitteeActivityPageVo(list=" + this.getList() + ", total=" + this.getTotal() + ", stageCounts=" + this.getStageCounts() + ", totalAll=" + this.getTotalAll() + ")";
    }
}
