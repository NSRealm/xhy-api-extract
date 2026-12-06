package com.shy.common.vo;

import java.util.List;

/**
 * @author lxl
 * @Description
 * @createTime 2025年09月15日 10:27:00
 */
public class DeclareDataVo {
    private Integer total;
    /**
     * 状态为草稿的申报记录数
     */
    private Integer draftCount;
    private Integer materialAudit;
    private Integer expertAudit;
    private Integer passed;
    private List<Long> processIds;
    private List<NodeStatVo> nodes;

    public DeclareDataVo() {
    }

    public Integer getTotal() {
        return this.total;
    }

    /**
     * 状态为草稿的申报记录数
     */
    public Integer getDraftCount() {
        return this.draftCount;
    }

    public Integer getMaterialAudit() {
        return this.materialAudit;
    }

    public Integer getExpertAudit() {
        return this.expertAudit;
    }

    public Integer getPassed() {
        return this.passed;
    }

    public List<Long> getProcessIds() {
        return this.processIds;
    }

    public List<NodeStatVo> getNodes() {
        return this.nodes;
    }

    public void setTotal(final Integer total) {
        this.total = total;
    }

    /**
     * 状态为草稿的申报记录数
     */
    public void setDraftCount(final Integer draftCount) {
        this.draftCount = draftCount;
    }

    public void setMaterialAudit(final Integer materialAudit) {
        this.materialAudit = materialAudit;
    }

    public void setExpertAudit(final Integer expertAudit) {
        this.expertAudit = expertAudit;
    }

    public void setPassed(final Integer passed) {
        this.passed = passed;
    }

    public void setProcessIds(final List<Long> processIds) {
        this.processIds = processIds;
    }

    public void setNodes(final List<NodeStatVo> nodes) {
        this.nodes = nodes;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DeclareDataVo)) return false;
        final DeclareDataVo other = (DeclareDataVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$total = this.getTotal();
        final Object other$total = other.getTotal();
        if (this$total == null ? other$total != null : !this$total.equals(other$total)) return false;
        final Object this$draftCount = this.getDraftCount();
        final Object other$draftCount = other.getDraftCount();
        if (this$draftCount == null ? other$draftCount != null : !this$draftCount.equals(other$draftCount)) return false;
        final Object this$materialAudit = this.getMaterialAudit();
        final Object other$materialAudit = other.getMaterialAudit();
        if (this$materialAudit == null ? other$materialAudit != null : !this$materialAudit.equals(other$materialAudit)) return false;
        final Object this$expertAudit = this.getExpertAudit();
        final Object other$expertAudit = other.getExpertAudit();
        if (this$expertAudit == null ? other$expertAudit != null : !this$expertAudit.equals(other$expertAudit)) return false;
        final Object this$passed = this.getPassed();
        final Object other$passed = other.getPassed();
        if (this$passed == null ? other$passed != null : !this$passed.equals(other$passed)) return false;
        final Object this$processIds = this.getProcessIds();
        final Object other$processIds = other.getProcessIds();
        if (this$processIds == null ? other$processIds != null : !this$processIds.equals(other$processIds)) return false;
        final Object this$nodes = this.getNodes();
        final Object other$nodes = other.getNodes();
        if (this$nodes == null ? other$nodes != null : !this$nodes.equals(other$nodes)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DeclareDataVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $total = this.getTotal();
        result = result * PRIME + ($total == null ? 43 : $total.hashCode());
        final Object $draftCount = this.getDraftCount();
        result = result * PRIME + ($draftCount == null ? 43 : $draftCount.hashCode());
        final Object $materialAudit = this.getMaterialAudit();
        result = result * PRIME + ($materialAudit == null ? 43 : $materialAudit.hashCode());
        final Object $expertAudit = this.getExpertAudit();
        result = result * PRIME + ($expertAudit == null ? 43 : $expertAudit.hashCode());
        final Object $passed = this.getPassed();
        result = result * PRIME + ($passed == null ? 43 : $passed.hashCode());
        final Object $processIds = this.getProcessIds();
        result = result * PRIME + ($processIds == null ? 43 : $processIds.hashCode());
        final Object $nodes = this.getNodes();
        result = result * PRIME + ($nodes == null ? 43 : $nodes.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DeclareDataVo(total=" + this.getTotal() + ", draftCount=" + this.getDraftCount() + ", materialAudit=" + this.getMaterialAudit() + ", expertAudit=" + this.getExpertAudit() + ", passed=" + this.getPassed() + ", processIds=" + this.getProcessIds() + ", nodes=" + this.getNodes() + ")";
    }
}
