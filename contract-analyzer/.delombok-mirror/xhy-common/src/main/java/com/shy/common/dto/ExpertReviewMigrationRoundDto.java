package com.shy.common.dto;

import java.io.Serializable;
import java.util.Date;

/**
 * 专家评审迁移 — round 写入 DTO（process → declare Feign）。
 */
public class ExpertReviewMigrationRoundDto implements Serializable {
    private Long id;
    private Integer shId;
    private Long declareId;
    private Long recordId;
    private Long processId;
    private Long nodeId;
    private String nodeType;
    private Long groupId;
    private Long formId;
    private Integer status;
    private String resultLabel;
    private Date assignedAt;
    private Date openedAt;
    private Date closedAt;
    private Long closedBy;
    private String closeRemark;
    private Long legacyNodeUserId;

    public ExpertReviewMigrationRoundDto() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getDeclareId() {
        return this.declareId;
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

    public String getNodeType() {
        return this.nodeType;
    }

    public Long getGroupId() {
        return this.groupId;
    }

    public Long getFormId() {
        return this.formId;
    }

    public Integer getStatus() {
        return this.status;
    }

    public String getResultLabel() {
        return this.resultLabel;
    }

    public Date getAssignedAt() {
        return this.assignedAt;
    }

    public Date getOpenedAt() {
        return this.openedAt;
    }

    public Date getClosedAt() {
        return this.closedAt;
    }

    public Long getClosedBy() {
        return this.closedBy;
    }

    public String getCloseRemark() {
        return this.closeRemark;
    }

    public Long getLegacyNodeUserId() {
        return this.legacyNodeUserId;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setDeclareId(final Long declareId) {
        this.declareId = declareId;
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

    public void setNodeType(final String nodeType) {
        this.nodeType = nodeType;
    }

    public void setGroupId(final Long groupId) {
        this.groupId = groupId;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setStatus(final Integer status) {
        this.status = status;
    }

    public void setResultLabel(final String resultLabel) {
        this.resultLabel = resultLabel;
    }

    public void setAssignedAt(final Date assignedAt) {
        this.assignedAt = assignedAt;
    }

    public void setOpenedAt(final Date openedAt) {
        this.openedAt = openedAt;
    }

    public void setClosedAt(final Date closedAt) {
        this.closedAt = closedAt;
    }

    public void setClosedBy(final Long closedBy) {
        this.closedBy = closedBy;
    }

    public void setCloseRemark(final String closeRemark) {
        this.closeRemark = closeRemark;
    }

    public void setLegacyNodeUserId(final Long legacyNodeUserId) {
        this.legacyNodeUserId = legacyNodeUserId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExpertReviewMigrationRoundDto)) return false;
        final ExpertReviewMigrationRoundDto other = (ExpertReviewMigrationRoundDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$declareId = this.getDeclareId();
        final Object other$declareId = other.getDeclareId();
        if (this$declareId == null ? other$declareId != null : !this$declareId.equals(other$declareId)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$nodeId = this.getNodeId();
        final Object other$nodeId = other.getNodeId();
        if (this$nodeId == null ? other$nodeId != null : !this$nodeId.equals(other$nodeId)) return false;
        final Object this$groupId = this.getGroupId();
        final Object other$groupId = other.getGroupId();
        if (this$groupId == null ? other$groupId != null : !this$groupId.equals(other$groupId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$closedBy = this.getClosedBy();
        final Object other$closedBy = other.getClosedBy();
        if (this$closedBy == null ? other$closedBy != null : !this$closedBy.equals(other$closedBy)) return false;
        final Object this$legacyNodeUserId = this.getLegacyNodeUserId();
        final Object other$legacyNodeUserId = other.getLegacyNodeUserId();
        if (this$legacyNodeUserId == null ? other$legacyNodeUserId != null : !this$legacyNodeUserId.equals(other$legacyNodeUserId)) return false;
        final Object this$nodeType = this.getNodeType();
        final Object other$nodeType = other.getNodeType();
        if (this$nodeType == null ? other$nodeType != null : !this$nodeType.equals(other$nodeType)) return false;
        final Object this$resultLabel = this.getResultLabel();
        final Object other$resultLabel = other.getResultLabel();
        if (this$resultLabel == null ? other$resultLabel != null : !this$resultLabel.equals(other$resultLabel)) return false;
        final Object this$assignedAt = this.getAssignedAt();
        final Object other$assignedAt = other.getAssignedAt();
        if (this$assignedAt == null ? other$assignedAt != null : !this$assignedAt.equals(other$assignedAt)) return false;
        final Object this$openedAt = this.getOpenedAt();
        final Object other$openedAt = other.getOpenedAt();
        if (this$openedAt == null ? other$openedAt != null : !this$openedAt.equals(other$openedAt)) return false;
        final Object this$closedAt = this.getClosedAt();
        final Object other$closedAt = other.getClosedAt();
        if (this$closedAt == null ? other$closedAt != null : !this$closedAt.equals(other$closedAt)) return false;
        final Object this$closeRemark = this.getCloseRemark();
        final Object other$closeRemark = other.getCloseRemark();
        if (this$closeRemark == null ? other$closeRemark != null : !this$closeRemark.equals(other$closeRemark)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExpertReviewMigrationRoundDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $declareId = this.getDeclareId();
        result = result * PRIME + ($declareId == null ? 43 : $declareId.hashCode());
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $nodeId = this.getNodeId();
        result = result * PRIME + ($nodeId == null ? 43 : $nodeId.hashCode());
        final Object $groupId = this.getGroupId();
        result = result * PRIME + ($groupId == null ? 43 : $groupId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $closedBy = this.getClosedBy();
        result = result * PRIME + ($closedBy == null ? 43 : $closedBy.hashCode());
        final Object $legacyNodeUserId = this.getLegacyNodeUserId();
        result = result * PRIME + ($legacyNodeUserId == null ? 43 : $legacyNodeUserId.hashCode());
        final Object $nodeType = this.getNodeType();
        result = result * PRIME + ($nodeType == null ? 43 : $nodeType.hashCode());
        final Object $resultLabel = this.getResultLabel();
        result = result * PRIME + ($resultLabel == null ? 43 : $resultLabel.hashCode());
        final Object $assignedAt = this.getAssignedAt();
        result = result * PRIME + ($assignedAt == null ? 43 : $assignedAt.hashCode());
        final Object $openedAt = this.getOpenedAt();
        result = result * PRIME + ($openedAt == null ? 43 : $openedAt.hashCode());
        final Object $closedAt = this.getClosedAt();
        result = result * PRIME + ($closedAt == null ? 43 : $closedAt.hashCode());
        final Object $closeRemark = this.getCloseRemark();
        result = result * PRIME + ($closeRemark == null ? 43 : $closeRemark.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExpertReviewMigrationRoundDto(id=" + this.getId() + ", shId=" + this.getShId() + ", declareId=" + this.getDeclareId() + ", recordId=" + this.getRecordId() + ", processId=" + this.getProcessId() + ", nodeId=" + this.getNodeId() + ", nodeType=" + this.getNodeType() + ", groupId=" + this.getGroupId() + ", formId=" + this.getFormId() + ", status=" + this.getStatus() + ", resultLabel=" + this.getResultLabel() + ", assignedAt=" + this.getAssignedAt() + ", openedAt=" + this.getOpenedAt() + ", closedAt=" + this.getClosedAt() + ", closedBy=" + this.getClosedBy() + ", closeRemark=" + this.getCloseRemark() + ", legacyNodeUserId=" + this.getLegacyNodeUserId() + ")";
    }
}
