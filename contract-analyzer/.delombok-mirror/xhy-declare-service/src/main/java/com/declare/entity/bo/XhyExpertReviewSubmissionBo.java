package com.declare.entity.bo;

import com.declare.entity.po.XhyExpertReviewSubmission;
import com.shy.common.bo.FormScoreBo;
import com.shy.common.dto.ExpertReviewSubmitRequest;
import com.shy.common.enums.ExpertReviewSubmitStatus;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author 
 * @since 2026-06-22
 */
public class XhyExpertReviewSubmissionBo extends XhyExpertReviewSubmission {
    private List<FormScoreBo> categoryScores;
    private String operateUserName;
    private String operateFullInfo;
    private Long formId;

    public static XhyExpertReviewSubmission formRequest(Long submissionId, ExpertReviewSubmitRequest request, Date now) {
        XhyExpertReviewSubmission submission = new XhyExpertReviewSubmission();
        submission.setId(submissionId);
        submission.setShId(request.getShId());
        submission.setExpertUserId(request.getExpertUserId());
        submission.setRawScore(request.getRawScore());
        submission.setCorrectedScore(request.getCorrectedScore());
        submission.setFinalScore(request.getFinalScore());
        submission.setAuditResultType(request.getAuditResultType());
        submission.setRemark(request.getRemark());
        submission.setSignUrl(request.getSignUrl());
        submission.setIsChecker(Boolean.TRUE.equals(request.getIsChecker()));
        submission.setSubmitStatus(ExpertReviewSubmitStatus.SUBMITTED);
        submission.setSubmittedAt(request.getSubmittedAt() != null ? request.getSubmittedAt() : now);
        submission.setUpdateTime(now);
        return submission;
    }

    public Long getProcessLogId() {
        return getId();
    }

    public BigDecimal finalScore() {
        return getFinalScore() == null ? getCorrectedScore() : getFinalScore();
    }

    public XhyExpertReviewSubmissionBo() {
    }

    public List<FormScoreBo> getCategoryScores() {
        return this.categoryScores;
    }

    public String getOperateUserName() {
        return this.operateUserName;
    }

    public String getOperateFullInfo() {
        return this.operateFullInfo;
    }

    public Long getFormId() {
        return this.formId;
    }

    public void setCategoryScores(final List<FormScoreBo> categoryScores) {
        this.categoryScores = categoryScores;
    }

    public void setOperateUserName(final String operateUserName) {
        this.operateUserName = operateUserName;
    }

    public void setOperateFullInfo(final String operateFullInfo) {
        this.operateFullInfo = operateFullInfo;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyExpertReviewSubmissionBo)) return false;
        final XhyExpertReviewSubmissionBo other = (XhyExpertReviewSubmissionBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$categoryScores = this.getCategoryScores();
        final Object other$categoryScores = other.getCategoryScores();
        if (this$categoryScores == null ? other$categoryScores != null : !this$categoryScores.equals(other$categoryScores)) return false;
        final Object this$operateUserName = this.getOperateUserName();
        final Object other$operateUserName = other.getOperateUserName();
        if (this$operateUserName == null ? other$operateUserName != null : !this$operateUserName.equals(other$operateUserName)) return false;
        final Object this$operateFullInfo = this.getOperateFullInfo();
        final Object other$operateFullInfo = other.getOperateFullInfo();
        if (this$operateFullInfo == null ? other$operateFullInfo != null : !this$operateFullInfo.equals(other$operateFullInfo)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyExpertReviewSubmissionBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $categoryScores = this.getCategoryScores();
        result = result * PRIME + ($categoryScores == null ? 43 : $categoryScores.hashCode());
        final Object $operateUserName = this.getOperateUserName();
        result = result * PRIME + ($operateUserName == null ? 43 : $operateUserName.hashCode());
        final Object $operateFullInfo = this.getOperateFullInfo();
        result = result * PRIME + ($operateFullInfo == null ? 43 : $operateFullInfo.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyExpertReviewSubmissionBo(categoryScores=" + this.getCategoryScores() + ", operateUserName=" + this.getOperateUserName() + ", operateFullInfo=" + this.getOperateFullInfo() + ", formId=" + this.getFormId() + ")";
    }
}
