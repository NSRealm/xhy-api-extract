package com.shy.common.dto;

import java.io.Serializable;
import java.util.Date;

/**
 * 流程进入专家节点时打开评审轮次。
 */
public class ExpertReviewOpenRoundRequest implements Serializable {
    private Integer shId;
    private Long recordId;
    private Long processId;
    private Long nodeId;
    private Long decId;
    private String nodeType;
    private Long groupId;
    private Long formId;
    /**
     * 分配时间，缺省为当前时间
     */
    private Date assignedAt;

    public ExpertReviewOpenRoundRequest() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getRecordId() {
        return this.recordId;
    }

    public Long getProcessId() {
        return this.processId;
    }

    public Long getNodeId() {
        return this.nodeId;
    }

    public Long getDecId() {
        return this.decId;
    }

    public String getNodeType() {
        return this.nodeType;
    }

    public Long getGroupId() {
        return this.groupId;
    }

    public Long getFormId() {
        return this.formId;
    }

    /**
     * 分配时间，缺省为当前时间
     */
    public Date getAssignedAt() {
        return this.assignedAt;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    public void setNodeId(final Long nodeId) {
        this.nodeId = nodeId;
    }

    public void setDecId(final Long decId) {
        this.decId = decId;
    }

    public void setNodeType(final String nodeType) {
        this.nodeType = nodeType;
    }

    public void setGroupId(final Long groupId) {
        this.groupId = groupId;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 分配时间，缺省为当前时间
     */
    public void setAssignedAt(final Date assignedAt) {
        this.assignedAt = assignedAt;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExpertReviewOpenRoundRequest)) return false;
        final ExpertReviewOpenRoundRequest other = (ExpertReviewOpenRoundRequest) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$nodeId = this.getNodeId();
        final Object other$nodeId = other.getNodeId();
        if (this$nodeId == null ? other$nodeId != null : !this$nodeId.equals(other$nodeId)) return false;
        final Object this$decId = this.getDecId();
        final Object other$decId = other.getDecId();
        if (this$decId == null ? other$decId != null : !this$decId.equals(other$decId)) return false;
        final Object this$groupId = this.getGroupId();
        final Object other$groupId = other.getGroupId();
        if (this$groupId == null ? other$groupId != null : !this$groupId.equals(other$groupId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$nodeType = this.getNodeType();
        final Object other$nodeType = other.getNodeType();
        if (this$nodeType == null ? other$nodeType != null : !this$nodeType.equals(other$nodeType)) return false;
        final Object this$assignedAt = this.getAssignedAt();
        final Object other$assignedAt = other.getAssignedAt();
        if (this$assignedAt == null ? other$assignedAt != null : !this$assignedAt.equals(other$assignedAt)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExpertReviewOpenRoundRequest;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $nodeId = this.getNodeId();
        result = result * PRIME + ($nodeId == null ? 43 : $nodeId.hashCode());
        final Object $decId = this.getDecId();
        result = result * PRIME + ($decId == null ? 43 : $decId.hashCode());
        final Object $groupId = this.getGroupId();
        result = result * PRIME + ($groupId == null ? 43 : $groupId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $nodeType = this.getNodeType();
        result = result * PRIME + ($nodeType == null ? 43 : $nodeType.hashCode());
        final Object $assignedAt = this.getAssignedAt();
        result = result * PRIME + ($assignedAt == null ? 43 : $assignedAt.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExpertReviewOpenRoundRequest(shId=" + this.getShId() + ", recordId=" + this.getRecordId() + ", processId=" + this.getProcessId() + ", nodeId=" + this.getNodeId() + ", decId=" + this.getDecId() + ", nodeType=" + this.getNodeType() + ", groupId=" + this.getGroupId() + ", formId=" + this.getFormId() + ", assignedAt=" + this.getAssignedAt() + ")";
    }
}
