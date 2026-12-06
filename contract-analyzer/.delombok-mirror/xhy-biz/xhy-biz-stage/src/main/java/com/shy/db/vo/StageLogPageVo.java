package com.shy.db.vo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 操作流水分页结果 VO（GET /admin/stage/instance/log 出参）：list + total 的固定形状。
 * <p>
 * 字段名对齐前端读取口径（{@code console/src/api/stage.js} 的 stageLogList 读 {@code data.total}），
 * 故通用侧直接用 total，调用方不再做字段改名。
 */
public class StageLogPageVo implements Serializable {
    /**
     * 当前页流水
     */
    private List<StageLogVo> list = new ArrayList<>();
    /**
     * 总条数
     */
    private Integer total = 0;
    private static final long serialVersionUID = 1L;

    public StageLogPageVo() {
    }

    /**
     * 当前页流水
     */
    public List<StageLogVo> getList() {
        return this.list;
    }

    /**
     * 总条数
     */
    public Integer getTotal() {
        return this.total;
    }

    /**
     * 当前页流水
     */
    public void setList(final List<StageLogVo> list) {
        this.list = list;
    }

    /**
     * 总条数
     */
    public void setTotal(final Integer total) {
        this.total = total;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof StageLogPageVo)) return false;
        final StageLogPageVo other = (StageLogPageVo) o;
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
        return other instanceof StageLogPageVo;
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
        return "StageLogPageVo(list=" + this.getList() + ", total=" + this.getTotal() + ")";
    }
}
