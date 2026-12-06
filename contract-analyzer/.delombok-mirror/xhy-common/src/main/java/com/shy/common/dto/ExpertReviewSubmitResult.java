package com.shy.common.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

public class ExpertReviewSubmitResult implements Serializable {
    private Long roundId;
    private Long submissionId;
    /**
     * 提交后重算的轮次汇总分（终评等无分节点为 null）
     */
    private BigDecimal summaryScore;
    /**
     * 未填写的分值字段标签列表（空项提示用）
     */
    private List<String> emptyScoreFields;

    public ExpertReviewSubmitResult() {
    }

    public Long getRoundId() {
        return this.roundId;
    }

    public Long getSubmissionId() {
        return this.submissionId;
    }

    /**
     * 提交后重算的轮次汇总分（终评等无分节点为 null）
     */
    public BigDecimal getSummaryScore() {
        return this.summaryScore;
    }

    /**
     * 未填写的分值字段标签列表（空项提示用）
     */
    public List<String> getEmptyScoreFields() {
        return this.emptyScoreFields;
    }

    public void setRoundId(final Long roundId) {
        this.roundId = roundId;
    }

    public void setSubmissionId(final Long submissionId) {
        this.submissionId = submissionId;
    }

    /**
     * 提交后重算的轮次汇总分（终评等无分节点为 null）
     */
    public void setSummaryScore(final BigDecimal summaryScore) {
        this.summaryScore = summaryScore;
    }

    /**
     * 未填写的分值字段标签列表（空项提示用）
     */
    public void setEmptyScoreFields(final List<String> emptyScoreFields) {
        this.emptyScoreFields = emptyScoreFields;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExpertReviewSubmitResult)) return false;
        final ExpertReviewSubmitResult other = (ExpertReviewSubmitResult) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$roundId = this.getRoundId();
        final Object other$roundId = other.getRoundId();
        if (this$roundId == null ? other$roundId != null : !this$roundId.equals(other$roundId)) return false;
        final Object this$submissionId = this.getSubmissionId();
        final Object other$submissionId = other.getSubmissionId();
        if (this$submissionId == null ? other$submissionId != null : !this$submissionId.equals(other$submissionId)) return false;
        final Object this$summaryScore = this.getSummaryScore();
        final Object other$summaryScore = other.getSummaryScore();
        if (this$summaryScore == null ? other$summaryScore != null : !this$summaryScore.equals(other$summaryScore)) return false;
        final Object this$emptyScoreFields = this.getEmptyScoreFields();
        final Object other$emptyScoreFields = other.getEmptyScoreFields();
        if (this$emptyScoreFields == null ? other$emptyScoreFields != null : !this$emptyScoreFields.equals(other$emptyScoreFields)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExpertReviewSubmitResult;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $roundId = this.getRoundId();
        result = result * PRIME + ($roundId == null ? 43 : $roundId.hashCode());
        final Object $submissionId = this.getSubmissionId();
        result = result * PRIME + ($submissionId == null ? 43 : $submissionId.hashCode());
        final Object $summaryScore = this.getSummaryScore();
        result = result * PRIME + ($summaryScore == null ? 43 : $summaryScore.hashCode());
        final Object $emptyScoreFields = this.getEmptyScoreFields();
        result = result * PRIME + ($emptyScoreFields == null ? 43 : $emptyScoreFields.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExpertReviewSubmitResult(roundId=" + this.getRoundId() + ", submissionId=" + this.getSubmissionId() + ", summaryScore=" + this.getSummaryScore() + ", emptyScoreFields=" + this.getEmptyScoreFields() + ")";
    }
}
