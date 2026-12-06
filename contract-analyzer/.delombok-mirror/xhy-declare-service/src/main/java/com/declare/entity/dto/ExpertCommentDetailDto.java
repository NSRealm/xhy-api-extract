package com.declare.entity.dto;

import com.declare.entity.bo.XhyProjectDeclarationBo;
import com.declare.entity.bo.XhyProjectDeclareRecordBo;
import com.shy.common.bo.FormPageBo;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 专家评审详情 DTO（含表单、申报记录、轮次状态）。
 * <p>当请求带 roundId 时返回完整信息，前端可据此判断按钮状态，无需再依赖 query 透传的 reviewed / canEditor。</p>
 *
 * @author 
 * @since 2026-06-24
 */
public class ExpertCommentDetailDto implements Serializable {
    // ========== 评审表单（原 ExpertCommentProcessLog 核心字段） ==========
    /**
     * 评审表单 id
     */
    private Long formId;
    /**
     * 提交记录 id（已评审时有值）
     */
    private Long processLogId;
    /**
     * 表单结构
     */
    private List<FormPageBo> formPages;
    /**
     * 上一轮评审得分（会审节点时填充）
     */
    private BigDecimal lastCommentScore;
    /**
     * 评审意见 / 驳回原因
     */
    private String remark;
    // ========== 申报记录摘要（替代 declareRecordDetail 调用） ==========
    /**
     * 申报记录（含 declarer, recordNo, projectType, status, processUserBo 等）
     */
    private XhyProjectDeclareRecordBo record;
    /**
     * 申报主题（含 title, processTemplateId）
     */
    private XhyProjectDeclarationBo declaration;
    // ========== 轮次状态（替代 query 透传的 reviewed / canEditor） ==========
    /**
     * 评审轮次 id
     */
    private Long roundId;
    /**
     * 流程节点 id
     */
    private Long nodeId;
    /**
     * 当前用户对该轮次提交过评审记录id
     */
    private Long submissionId;
    /**
     * 当前用户的提交状态：1=已提交 -1=已退回 0=未提交
     */
    private Integer submitStatus;
    /**
     * 节点类型：expertComment / expertSign / expertAudit
     */
    private String nodeType;
    /**
     * 轮次状态：1=进行中 2=已结束
     */
    private Integer roundStatus;
    private Boolean commentEditable;
    /**
     * 是否开启盲评
     */
    private Boolean blindReviewEnabled;

    public ExpertCommentDetailDto() {
    }

    /**
     * 评审表单 id
     */
    public Long getFormId() {
        return this.formId;
    }

    /**
     * 提交记录 id（已评审时有值）
     */
    public Long getProcessLogId() {
        return this.processLogId;
    }

    /**
     * 表单结构
     */
    public List<FormPageBo> getFormPages() {
        return this.formPages;
    }

    /**
     * 上一轮评审得分（会审节点时填充）
     */
    public BigDecimal getLastCommentScore() {
        return this.lastCommentScore;
    }

    /**
     * 评审意见 / 驳回原因
     */
    public String getRemark() {
        return this.remark;
    }

    /**
     * 申报记录（含 declarer, recordNo, projectType, status, processUserBo 等）
     */
    public XhyProjectDeclareRecordBo getRecord() {
        return this.record;
    }

    /**
     * 申报主题（含 title, processTemplateId）
     */
    public XhyProjectDeclarationBo getDeclaration() {
        return this.declaration;
    }

    /**
     * 评审轮次 id
     */
    public Long getRoundId() {
        return this.roundId;
    }

    /**
     * 流程节点 id
     */
    public Long getNodeId() {
        return this.nodeId;
    }

    /**
     * 当前用户对该轮次提交过评审记录id
     */
    public Long getSubmissionId() {
        return this.submissionId;
    }

    /**
     * 当前用户的提交状态：1=已提交 -1=已退回 0=未提交
     */
    public Integer getSubmitStatus() {
        return this.submitStatus;
    }

    /**
     * 节点类型：expertComment / expertSign / expertAudit
     */
    public String getNodeType() {
        return this.nodeType;
    }

    /**
     * 轮次状态：1=进行中 2=已结束
     */
    public Integer getRoundStatus() {
        return this.roundStatus;
    }

    public Boolean getCommentEditable() {
        return this.commentEditable;
    }

    /**
     * 是否开启盲评
     */
    public Boolean getBlindReviewEnabled() {
        return this.blindReviewEnabled;
    }

    /**
     * 评审表单 id
     */
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 提交记录 id（已评审时有值）
     */
    public void setProcessLogId(final Long processLogId) {
        this.processLogId = processLogId;
    }

    /**
     * 表单结构
     */
    public void setFormPages(final List<FormPageBo> formPages) {
        this.formPages = formPages;
    }

    /**
     * 上一轮评审得分（会审节点时填充）
     */
    public void setLastCommentScore(final BigDecimal lastCommentScore) {
        this.lastCommentScore = lastCommentScore;
    }

    /**
     * 评审意见 / 驳回原因
     */
    public void setRemark(final String remark) {
        this.remark = remark;
    }

    /**
     * 申报记录（含 declarer, recordNo, projectType, status, processUserBo 等）
     */
    public void setRecord(final XhyProjectDeclareRecordBo record) {
        this.record = record;
    }

    /**
     * 申报主题（含 title, processTemplateId）
     */
    public void setDeclaration(final XhyProjectDeclarationBo declaration) {
        this.declaration = declaration;
    }

    /**
     * 评审轮次 id
     */
    public void setRoundId(final Long roundId) {
        this.roundId = roundId;
    }

    /**
     * 流程节点 id
     */
    public void setNodeId(final Long nodeId) {
        this.nodeId = nodeId;
    }

    /**
     * 当前用户对该轮次提交过评审记录id
     */
    public void setSubmissionId(final Long submissionId) {
        this.submissionId = submissionId;
    }

    /**
     * 当前用户的提交状态：1=已提交 -1=已退回 0=未提交
     */
    public void setSubmitStatus(final Integer submitStatus) {
        this.submitStatus = submitStatus;
    }

    /**
     * 节点类型：expertComment / expertSign / expertAudit
     */
    public void setNodeType(final String nodeType) {
        this.nodeType = nodeType;
    }

    /**
     * 轮次状态：1=进行中 2=已结束
     */
    public void setRoundStatus(final Integer roundStatus) {
        this.roundStatus = roundStatus;
    }

    public void setCommentEditable(final Boolean commentEditable) {
        this.commentEditable = commentEditable;
    }

    /**
     * 是否开启盲评
     */
    public void setBlindReviewEnabled(final Boolean blindReviewEnabled) {
        this.blindReviewEnabled = blindReviewEnabled;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExpertCommentDetailDto)) return false;
        final ExpertCommentDetailDto other = (ExpertCommentDetailDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$processLogId = this.getProcessLogId();
        final Object other$processLogId = other.getProcessLogId();
        if (this$processLogId == null ? other$processLogId != null : !this$processLogId.equals(other$processLogId)) return false;
        final Object this$roundId = this.getRoundId();
        final Object other$roundId = other.getRoundId();
        if (this$roundId == null ? other$roundId != null : !this$roundId.equals(other$roundId)) return false;
        final Object this$nodeId = this.getNodeId();
        final Object other$nodeId = other.getNodeId();
        if (this$nodeId == null ? other$nodeId != null : !this$nodeId.equals(other$nodeId)) return false;
        final Object this$submissionId = this.getSubmissionId();
        final Object other$submissionId = other.getSubmissionId();
        if (this$submissionId == null ? other$submissionId != null : !this$submissionId.equals(other$submissionId)) return false;
        final Object this$submitStatus = this.getSubmitStatus();
        final Object other$submitStatus = other.getSubmitStatus();
        if (this$submitStatus == null ? other$submitStatus != null : !this$submitStatus.equals(other$submitStatus)) return false;
        final Object this$roundStatus = this.getRoundStatus();
        final Object other$roundStatus = other.getRoundStatus();
        if (this$roundStatus == null ? other$roundStatus != null : !this$roundStatus.equals(other$roundStatus)) return false;
        final Object this$commentEditable = this.getCommentEditable();
        final Object other$commentEditable = other.getCommentEditable();
        if (this$commentEditable == null ? other$commentEditable != null : !this$commentEditable.equals(other$commentEditable)) return false;
        final Object this$blindReviewEnabled = this.getBlindReviewEnabled();
        final Object other$blindReviewEnabled = other.getBlindReviewEnabled();
        if (this$blindReviewEnabled == null ? other$blindReviewEnabled != null : !this$blindReviewEnabled.equals(other$blindReviewEnabled)) return false;
        final Object this$formPages = this.getFormPages();
        final Object other$formPages = other.getFormPages();
        if (this$formPages == null ? other$formPages != null : !this$formPages.equals(other$formPages)) return false;
        final Object this$lastCommentScore = this.getLastCommentScore();
        final Object other$lastCommentScore = other.getLastCommentScore();
        if (this$lastCommentScore == null ? other$lastCommentScore != null : !this$lastCommentScore.equals(other$lastCommentScore)) return false;
        final Object this$remark = this.getRemark();
        final Object other$remark = other.getRemark();
        if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
        final Object this$record = this.getRecord();
        final Object other$record = other.getRecord();
        if (this$record == null ? other$record != null : !this$record.equals(other$record)) return false;
        final Object this$declaration = this.getDeclaration();
        final Object other$declaration = other.getDeclaration();
        if (this$declaration == null ? other$declaration != null : !this$declaration.equals(other$declaration)) return false;
        final Object this$nodeType = this.getNodeType();
        final Object other$nodeType = other.getNodeType();
        if (this$nodeType == null ? other$nodeType != null : !this$nodeType.equals(other$nodeType)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExpertCommentDetailDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $processLogId = this.getProcessLogId();
        result = result * PRIME + ($processLogId == null ? 43 : $processLogId.hashCode());
        final Object $roundId = this.getRoundId();
        result = result * PRIME + ($roundId == null ? 43 : $roundId.hashCode());
        final Object $nodeId = this.getNodeId();
        result = result * PRIME + ($nodeId == null ? 43 : $nodeId.hashCode());
        final Object $submissionId = this.getSubmissionId();
        result = result * PRIME + ($submissionId == null ? 43 : $submissionId.hashCode());
        final Object $submitStatus = this.getSubmitStatus();
        result = result * PRIME + ($submitStatus == null ? 43 : $submitStatus.hashCode());
        final Object $roundStatus = this.getRoundStatus();
        result = result * PRIME + ($roundStatus == null ? 43 : $roundStatus.hashCode());
        final Object $commentEditable = this.getCommentEditable();
        result = result * PRIME + ($commentEditable == null ? 43 : $commentEditable.hashCode());
        final Object $blindReviewEnabled = this.getBlindReviewEnabled();
        result = result * PRIME + ($blindReviewEnabled == null ? 43 : $blindReviewEnabled.hashCode());
        final Object $formPages = this.getFormPages();
        result = result * PRIME + ($formPages == null ? 43 : $formPages.hashCode());
        final Object $lastCommentScore = this.getLastCommentScore();
        result = result * PRIME + ($lastCommentScore == null ? 43 : $lastCommentScore.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        final Object $record = this.getRecord();
        result = result * PRIME + ($record == null ? 43 : $record.hashCode());
        final Object $declaration = this.getDeclaration();
        result = result * PRIME + ($declaration == null ? 43 : $declaration.hashCode());
        final Object $nodeType = this.getNodeType();
        result = result * PRIME + ($nodeType == null ? 43 : $nodeType.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExpertCommentDetailDto(formId=" + this.getFormId() + ", processLogId=" + this.getProcessLogId() + ", formPages=" + this.getFormPages() + ", lastCommentScore=" + this.getLastCommentScore() + ", remark=" + this.getRemark() + ", record=" + this.getRecord() + ", declaration=" + this.getDeclaration() + ", roundId=" + this.getRoundId() + ", nodeId=" + this.getNodeId() + ", submissionId=" + this.getSubmissionId() + ", submitStatus=" + this.getSubmitStatus() + ", nodeType=" + this.getNodeType() + ", roundStatus=" + this.getRoundStatus() + ", commentEditable=" + this.getCommentEditable() + ", blindReviewEnabled=" + this.getBlindReviewEnabled() + ")";
    }
}
