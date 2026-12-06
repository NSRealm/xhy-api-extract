package com.declare.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 单位审核汇总表看板分页结果
 *
 * @since 2026-11-25
 */
public class CompanySummaryPageVo {
    @Schema(description = "统计信息（全量口径）")
    private CompanySummaryStatVo stat;
    @Schema(description = "总条数")
    private Long total;
    @Schema(description = "当前页数据")
    private List<CompanySummaryRowVo> list;

    public CompanySummaryPageVo() {
    }

    public CompanySummaryStatVo getStat() {
        return this.stat;
    }

    public Long getTotal() {
        return this.total;
    }

    public List<CompanySummaryRowVo> getList() {
        return this.list;
    }

    public void setStat(final CompanySummaryStatVo stat) {
        this.stat = stat;
    }

    public void setTotal(final Long total) {
        this.total = total;
    }

    public void setList(final List<CompanySummaryRowVo> list) {
        this.list = list;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CompanySummaryPageVo)) return false;
        final CompanySummaryPageVo other = (CompanySummaryPageVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$total = this.getTotal();
        final Object other$total = other.getTotal();
        if (this$total == null ? other$total != null : !this$total.equals(other$total)) return false;
        final Object this$stat = this.getStat();
        final Object other$stat = other.getStat();
        if (this$stat == null ? other$stat != null : !this$stat.equals(other$stat)) return false;
        final Object this$list = this.getList();
        final Object other$list = other.getList();
        if (this$list == null ? other$list != null : !this$list.equals(other$list)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CompanySummaryPageVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $total = this.getTotal();
        result = result * PRIME + ($total == null ? 43 : $total.hashCode());
        final Object $stat = this.getStat();
        result = result * PRIME + ($stat == null ? 43 : $stat.hashCode());
        final Object $list = this.getList();
        result = result * PRIME + ($list == null ? 43 : $list.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CompanySummaryPageVo(stat=" + this.getStat() + ", total=" + this.getTotal() + ", list=" + this.getList() + ")";
    }
}
