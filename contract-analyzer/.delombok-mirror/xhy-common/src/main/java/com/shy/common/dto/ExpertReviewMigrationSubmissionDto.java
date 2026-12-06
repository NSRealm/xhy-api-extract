package com.shy.common.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 专家评审迁移 — submission 写入 DTO（process → declare Feign）。
 * id 复用 xhy_process_log.id。
 */
public class ExpertReviewMigrationSubmissionDto implements Serializable {
    /**
     * 与 xhy_process_log.id 相同
     */
    private Long id;
    private Integer shId;
    private Long expertUserId;
    private Long roundId;
    private BigDecimal rawScore;
    private BigDecimal correctedScore;
    private BigDecimal finalScore;
    private String auditResultType;
    private String remark;
    private String signUrl;
    private Boolean isChecker;
    private Integer submitStatus;
    private Date submittedAt;

    public ExpertReviewMigrationSubmissionDto() {
    }

    /**
     * 与 xhy_process_log.id 相同
     */
    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getExpertUserId() {
        return this.expertUserId;
    }

    public Long getRoundId() {
        return this.roundId;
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

    public Integer getSubmitStatus() {
        return this.submitStatus;
    }

    public Date getSubmittedAt() {
        return this.submittedAt;
    }

    /**
     * 与 xhy_process_log.id 相同
     */
    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setExpertUserId(final Long expertUserId) {
        this.expertUserId = expertUserId;
    }

    public void setRoundId(final Long roundId) {
        this.roundId = roundId;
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

    public void setSubmitStatus(final Integer submitStatus) {
        this.submitStatus = submitStatus;
    }

    public void setSubmittedAt(final Date submittedAt) {
        this.submittedAt = submittedAt;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExpertReviewMigrationSubmissionDto)) return false;
        final ExpertReviewMigrationSubmissionDto other = (ExpertReviewMigrationSubmissionDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$expertUserId = this.getExpertUserId();
        final Object other$expertUserId = other.getExpertUserId();
        if (this$expertUserId == null ? other$expertUserId != null : !this$expertUserId.equals(other$expertUserId)) return false;
        final Object this$roundId = this.getRoundId();
        final Object other$roundId = other.getRoundId();
        if (this$roundId == null ? other$roundId != null : !this$roundId.equals(other$roundId)) return false;
        final Object this$isChecker = this.getIsChecker();
        final Object other$isChecker = other.getIsChecker();
        if (this$isChecker == null ? other$isChecker != null : !this$isChecker.equals(other$isChecker)) return false;
        final Object this$submitStatus = this.getSubmitStatus();
        final Object other$submitStatus = other.getSubmitStatus();
        if (this$submitStatus == null ? other$submitStatus != null : !this$submitStatus.equals(other$submitStatus)) return false;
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
        return other instanceof ExpertReviewMigrationSubmissionDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $expertUserId = this.getExpertUserId();
        result = result * PRIME + ($expertUserId == null ? 43 : $expertUserId.hashCode());
        final Object $roundId = this.getRoundId();
        result = result * PRIME + ($roundId == null ? 43 : $roundId.hashCode());
        final Object $isChecker = this.getIsChecker();
        result = result * PRIME + ($isChecker == null ? 43 : $isChecker.hashCode());
        final Object $submitStatus = this.getSubmitStatus();
        result = result * PRIME + ($submitStatus == null ? 43 : $submitStatus.hashCode());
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
        return "ExpertReviewMigrationSubmissionDto(id=" + this.getId() + ", shId=" + this.getShId() + ", expertUserId=" + this.getExpertUserId() + ", roundId=" + this.getRoundId() + ", rawScore=" + this.getRawScore() + ", correctedScore=" + this.getCorrectedScore() + ", finalScore=" + this.getFinalScore() + ", auditResultType=" + this.getAuditResultType() + ", remark=" + this.getRemark() + ", signUrl=" + this.getSignUrl() + ", isChecker=" + this.getIsChecker() + ", submitStatus=" + this.getSubmitStatus() + ", submittedAt=" + this.getSubmittedAt() + ")";
    }
}
