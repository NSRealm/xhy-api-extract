package com.shy.common.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 专家提交评审/会签/审核结果。
 */
public class ExpertReviewSubmitRequest implements Serializable {
    private Integer shId;
    /**
     * 与 processId+nodeId 二选一
     */
    private Long roundId;
    private Long processId;
    private Long nodeId;
    /**
     * 新提交缺省自动生成；与 process_log.id 对齐时可传入
     */
    private Long submissionId;
    private Long expertUserId;
    private BigDecimal rawScore;
    private BigDecimal correctedScore;
    private BigDecimal finalScore;
    private String auditResultType;
    private String remark;
    private String signUrl;
    private Boolean isChecker;
    private Date submittedAt;

    public ExpertReviewSubmitRequest() {
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 与 processId+nodeId 二选一
     */
    public Long getRoundId() {
        return this.roundId;
    }

    public Long getProcessId() {
        return this.processId;
    }

    public Long getNodeId() {
        return this.nodeId;
    }

    /**
     * 新提交缺省自动生成；与 process_log.id 对齐时可传入
     */
    public Long getSubmissionId() {
        return this.submissionId;
    }

    public Long getExpertUserId() {
        return this.expertUserId;
    }

    public BigDecimal getRawScore() {
        return this.rawScore;
    }

    public BigDecimal getCorrectedScore() {
        return this.correctedScore;
    }

    public BigDecimal getFinalScore() {
        return this.finalScore;
    }

    public String getAuditResultType() {
        return this.auditResultType;
    }

    public String getRemark() {
        return this.remark;
    }

    public String getSignUrl() {
        return this.signUrl;
    }

    public Boolean getIsChecker() {
        return this.isChecker;
    }

    public Date getSubmittedAt() {
        return this.submittedAt;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 与 processId+nodeId 二选一
     */
    public void setRoundId(final Long roundId) {
        this.roundId = roundId;
    }

    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    public void setNodeId(final Long nodeId) {
        this.nodeId = nodeId;
    }

    /**
     * 新提交缺省自动生成；与 process_log.id 对齐时可传入
     */
    public void setSubmissionId(final Long submissionId) {
        this.submissionId = submissionId;
    }

    public void setExpertUserId(final Long expertUserId) {
        this.expertUserId = expertUserId;
    }

    public void setRawScore(final BigDecimal rawScore) {
        this.rawScore = rawScore;
    }

    public void setCorrectedScore(final BigDecimal correctedScore) {
        this.correctedScore = correctedScore;
    }

    public void setFinalScore(final BigDecimal finalScore) {
        this.finalScore = finalScore;
    }

    public void setAuditResultType(final String auditResultType) {
        this.auditResultType = auditResultType;
    }

    public void setRemark(final String remark) {
        this.remark = remark;
    }

    public void setSignUrl(final String signUrl) {
        this.signUrl = signUrl;
    }

    public void setIsChecker(final Boolean isChecker) {
        this.isChecker = isChecker;
    }

    public void setSubmittedAt(final Date submittedAt) {
        this.submittedAt = submittedAt;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExpertReviewSubmitRequest)) return false;
        final ExpertReviewSubmitRequest other = (ExpertReviewSubmitRequest) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$roundId = this.getRoundId();
        final Object other$roundId = other.getRoundId();
        if (this$roundId == null ? other$roundId != null : !this$roundId.equals(other$roundId)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$nodeId = this.getNodeId();
        final Object other$nodeId = other.getNodeId();
        if (this$nodeId == null ? other$nodeId != null : !this$nodeId.equals(other$nodeId)) return false;
        final Object this$submissionId = this.getSubmissionId();
        final Object other$submissionId = other.getSubmissionId();
        if (this$submissionId == null ? other$submissionId != null : !this$submissionId.equals(other$submissionId)) return false;
        final Object this$expertUserId = this.getExpertUserId();
        final Object other$expertUserId = other.getExpertUserId();
        if (this$expertUserId == null ? other$expertUserId != null : !this$expertUserId.equals(other$expertUserId)) return false;
        final Object this$isChecker = this.getIsChecker();
        final Object other$isChecker = other.getIsChecker();
        if (this$isChecker == null ? other$isChecker != null : !this$isChecker.equals(other$isChecker)) return false;
        final Object this$rawScore = this.getRawScore();
        final Object other$rawScore = other.getRawScore();
        if (this$rawScore == null ? other$rawScore != null : !this$rawScore.equals(other$rawScore)) return false;
        final Object this$correctedScore = this.getCorrectedScore();
        final Object other$correctedScore = other.getCorrectedScore();
        if (this$correctedScore == null ? other$correctedScore != null : !this$correctedScore.equals(other$correctedScore)) return false;
        final Object this$finalScore = this.getFinalScore();
        final Object other$finalScore = other.getFinalScore();
        if (this$finalScore == null ? other$finalScore != null : !this$finalScore.equals(other$finalScore)) return false;
        final Object this$auditResultType = this.getAuditResultType();
        final Object other$auditResultType = other.getAuditResultType();
        if (this$auditResultType == null ? other$auditResultType != null : !this$auditResultType.equals(other$auditResultType)) return false;
        final Object this$remark = this.getRemark();
        final Object other$remark = other.getRemark();
        if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
        final Object this$signUrl = this.getSignUrl();
        final Object other$signUrl = other.getSignUrl();
        if (this$signUrl == null ? other$signUrl != null : !this$signUrl.equals(other$signUrl)) return false;
        final Object this$submittedAt = this.getSubmittedAt();
        final Object other$submittedAt = other.getSubmittedAt();
        if (this$submittedAt == null ? other$submittedAt != null : !this$submittedAt.equals(other$submittedAt)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExpertReviewSubmitRequest;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $roundId = this.getRoundId();
        result = result * PRIME + ($roundId == null ? 43 : $roundId.hashCode());
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $nodeId = this.getNodeId();
        result = result * PRIME + ($nodeId == null ? 43 : $nodeId.hashCode());
        final Object $submissionId = this.getSubmissionId();
        result = result * PRIME + ($submissionId == null ? 43 : $submissionId.hashCode());
        final Object $expertUserId = this.getExpertUserId();
        result = result * PRIME + ($expertUserId == null ? 43 : $expertUserId.hashCode());
        final Object $isChecker = this.getIsChecker();
        result = result * PRIME + ($isChecker == null ? 43 : $isChecker.hashCode());
        final Object $rawScore = this.getRawScore();
        result = result * PRIME + ($rawScore == null ? 43 : $rawScore.hashCode());
        final Object $correctedScore = this.getCorrectedScore();
        result = result * PRIME + ($correctedScore == null ? 43 : $correctedScore.hashCode());
        final Object $finalScore = this.getFinalScore();
        result = result * PRIME + ($finalScore == null ? 43 : $finalScore.hashCode());
        final Object $auditResultType = this.getAuditResultType();
        result = result * PRIME + ($auditResultType == null ? 43 : $auditResultType.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        final Object $signUrl = this.getSignUrl();
        result = result * PRIME + ($signUrl == null ? 43 : $signUrl.hashCode());
        final Object $submittedAt = this.getSubmittedAt();
        result = result * PRIME + ($submittedAt == null ? 43 : $submittedAt.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExpertReviewSubmitRequest(shId=" + this.getShId() + ", roundId=" + this.getRoundId() + ", processId=" + this.getProcessId() + ", nodeId=" + this.getNodeId() + ", submissionId=" + this.getSubmissionId() + ", expertUserId=" + this.getExpertUserId() + ", rawScore=" + this.getRawScore() + ", correctedScore=" + this.getCorrectedScore() + ", finalScore=" + this.getFinalScore() + ", auditResultType=" + this.getAuditResultType() + ", remark=" + this.getRemark() + ", signUrl=" + this.getSignUrl() + ", isChecker=" + this.getIsChecker() + ", submittedAt=" + this.getSubmittedAt() + ")";
    }
}
