package com.shy.common.dto;

import java.io.Serializable;

/**
 * 秘书处结束专家评审/会签轮次。
 */
public class ExpertReviewCloseRoundRequest implements Serializable {
    private Integer shId;
    private Long processId;
    private Long nodeId;
    private Long closedBy;
    private String closeRemark;
    private Long resultTypeId;
    private String resultLabel;

    public ExpertReviewCloseRoundRequest() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getProcessId() {
        return this.processId;
    }

    public Long getNodeId() {
        return this.nodeId;
    }

    public Long getClosedBy() {
        return this.closedBy;
    }

    public String getCloseRemark() {
        return this.closeRemark;
    }

    public Long getResultTypeId() {
        return this.resultTypeId;
    }

    public String getResultLabel() {
        return this.resultLabel;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    public void setNodeId(final Long nodeId) {
        this.nodeId = nodeId;
    }

    public void setClosedBy(final Long closedBy) {
        this.closedBy = closedBy;
    }

    public void setCloseRemark(final String closeRemark) {
        this.closeRemark = closeRemark;
    }

    public void setResultTypeId(final Long resultTypeId) {
        this.resultTypeId = resultTypeId;
    }

    public void setResultLabel(final String resultLabel) {
        this.resultLabel = resultLabel;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExpertReviewCloseRoundRequest)) return false;
        final ExpertReviewCloseRoundRequest other = (ExpertReviewCloseRoundRequest) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$nodeId = this.getNodeId();
        final Object other$nodeId = other.getNodeId();
        if (this$nodeId == null ? other$nodeId != null : !this$nodeId.equals(other$nodeId)) return false;
        final Object this$closedBy = this.getClosedBy();
        final Object other$closedBy = other.getClosedBy();
        if (this$closedBy == null ? other$closedBy != null : !this$closedBy.equals(other$closedBy)) return false;
        final Object this$resultTypeId = this.getResultTypeId();
        final Object other$resultTypeId = other.getResultTypeId();
        if (this$resultTypeId == null ? other$resultTypeId != null : !this$resultTypeId.equals(other$resultTypeId)) return false;
        final Object this$closeRemark = this.getCloseRemark();
        final Object other$closeRemark = other.getCloseRemark();
        if (this$closeRemark == null ? other$closeRemark != null : !this$closeRemark.equals(other$closeRemark)) return false;
        final Object this$resultLabel = this.getResultLabel();
        final Object other$resultLabel = other.getResultLabel();
        if (this$resultLabel == null ? other$resultLabel != null : !this$resultLabel.equals(other$resultLabel)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExpertReviewCloseRoundRequest;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $nodeId = this.getNodeId();
        result = result * PRIME + ($nodeId == null ? 43 : $nodeId.hashCode());
        final Object $closedBy = this.getClosedBy();
        result = result * PRIME + ($closedBy == null ? 43 : $closedBy.hashCode());
        final Object $resultTypeId = this.getResultTypeId();
        result = result * PRIME + ($resultTypeId == null ? 43 : $resultTypeId.hashCode());
        final Object $closeRemark = this.getCloseRemark();
        result = result * PRIME + ($closeRemark == null ? 43 : $closeRemark.hashCode());
        final Object $resultLabel = this.getResultLabel();
        result = result * PRIME + ($resultLabel == null ? 43 : $resultLabel.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExpertReviewCloseRoundRequest(shId=" + this.getShId() + ", processId=" + this.getProcessId() + ", nodeId=" + this.getNodeId() + ", closedBy=" + this.getClosedBy() + ", closeRemark=" + this.getCloseRemark() + ", resultTypeId=" + this.getResultTypeId() + ", resultLabel=" + this.getResultLabel() + ")";
    }
}
