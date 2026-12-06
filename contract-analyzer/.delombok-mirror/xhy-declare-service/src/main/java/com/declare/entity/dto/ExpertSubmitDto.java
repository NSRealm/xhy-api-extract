package com.declare.entity.dto;

import com.shy.common.bo.FormPageBo;
import java.io.Serializable;
import java.util.List;

public class ExpertSubmitDto implements Serializable {
    private Integer shId;
    private Long recordId;
    private Long roundId;
    private Long userId;
    private Boolean isChecker;
    private String remark;
    private List<FormPageBo> pageAnswers;
    /**
     * 审核状态 仅专家审核节点使用
     */
    private Integer auditStatus;

    public ExpertSubmitDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getRecordId() {
        return this.recordId;
    }

    public Long getRoundId() {
        return this.roundId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Boolean getIsChecker() {
        return this.isChecker;
    }

    public String getRemark() {
        return this.remark;
    }

    public List<FormPageBo> getPageAnswers() {
        return this.pageAnswers;
    }

    /**
     * 审核状态 仅专家审核节点使用
     */
    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    public void setRoundId(final Long roundId) {
        this.roundId = roundId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setIsChecker(final Boolean isChecker) {
        this.isChecker = isChecker;
    }

    public void setRemark(final String remark) {
        this.remark = remark;
    }

    public void setPageAnswers(final List<FormPageBo> pageAnswers) {
        this.pageAnswers = pageAnswers;
    }

    /**
     * 审核状态 仅专家审核节点使用
     */
    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExpertSubmitDto)) return false;
        final ExpertSubmitDto other = (ExpertSubmitDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$roundId = this.getRoundId();
        final Object other$roundId = other.getRoundId();
        if (this$roundId == null ? other$roundId != null : !this$roundId.equals(other$roundId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$isChecker = this.getIsChecker();
        final Object other$isChecker = other.getIsChecker();
        if (this$isChecker == null ? other$isChecker != null : !this$isChecker.equals(other$isChecker)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$remark = this.getRemark();
        final Object other$remark = other.getRemark();
        if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
        final Object this$pageAnswers = this.getPageAnswers();
        final Object other$pageAnswers = other.getPageAnswers();
        if (this$pageAnswers == null ? other$pageAnswers != null : !this$pageAnswers.equals(other$pageAnswers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExpertSubmitDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $roundId = this.getRoundId();
        result = result * PRIME + ($roundId == null ? 43 : $roundId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $isChecker = this.getIsChecker();
        result = result * PRIME + ($isChecker == null ? 43 : $isChecker.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        final Object $pageAnswers = this.getPageAnswers();
        result = result * PRIME + ($pageAnswers == null ? 43 : $pageAnswers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExpertSubmitDto(shId=" + this.getShId() + ", recordId=" + this.getRecordId() + ", roundId=" + this.getRoundId() + ", userId=" + this.getUserId() + ", isChecker=" + this.getIsChecker() + ", remark=" + this.getRemark() + ", pageAnswers=" + this.getPageAnswers() + ", auditStatus=" + this.getAuditStatus() + ")";
    }
}
