package com.shy.common.bo;

import com.shy.common.process.enums.ProcessNodeTypeEnum;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 流程审批记录导出excel bo
 */
public class ExpertCommentProcessLog implements Serializable {
    private Integer nodeSort;
    private Long processId;
    private Long formId;
    private Long groupId;
    private Long nodeId;
    private Integer nodeStatus;
    private Long operateUser;
    private Integer operateStatus;
    private Long processLogId;
    private String operateUserName;
    private String operateFullInfo;
    private String nodeName;
    private String nodeType;
    private String remark;
    private String auditResultType;
    private BigDecimal score;
    private BigDecimal lastCommentScore;
    private BigDecimal finalScore;
    private Date createTime;
    private Boolean isChecker;
    private Integer canEditor;
    private List<FormPageBo> formPages;
    /**
     * 带分类的分数信息
     */
    private List<FormScoreBo> categoryScores;
    private Long subjectId;

    public BigDecimal finalScore() {
        if (Objects.equals(nodeType, ProcessNodeTypeEnum.EXPERT_SIGN.getCode())) {
            return finalScore == null ? BigDecimal.ZERO : finalScore;
        }
        return score == null ? BigDecimal.ZERO : score;
    }

    public BigDecimal additionalScore() {
        if (Objects.equals(nodeType, ProcessNodeTypeEnum.EXPERT_SIGN.getCode())) {
            return score == null ? BigDecimal.ZERO : score;
        }
        return BigDecimal.ZERO;
    }

    public Integer getNodeSort() {
        return this.nodeSort;
    }

    public Long getProcessId() {
        return this.processId;
    }

    public Long getFormId() {
        return this.formId;
    }

    public Long getGroupId() {
        return this.groupId;
    }

    public Long getNodeId() {
        return this.nodeId;
    }

    public Integer getNodeStatus() {
        return this.nodeStatus;
    }

    public Long getOperateUser() {
        return this.operateUser;
    }

    public Integer getOperateStatus() {
        return this.operateStatus;
    }

    public Long getProcessLogId() {
        return this.processLogId;
    }

    public String getOperateUserName() {
        return this.operateUserName;
    }

    public String getOperateFullInfo() {
        return this.operateFullInfo;
    }

    public String getNodeName() {
        return this.nodeName;
    }

    public String getNodeType() {
        return this.nodeType;
    }

    public String getRemark() {
        return this.remark;
    }

    public String getAuditResultType() {
        return this.auditResultType;
    }

    public BigDecimal getScore() {
        return this.score;
    }

    public BigDecimal getLastCommentScore() {
        return this.lastCommentScore;
    }

    public BigDecimal getFinalScore() {
        return this.finalScore;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Boolean getIsChecker() {
        return this.isChecker;
    }

    public Integer getCanEditor() {
        return this.canEditor;
    }

    public List<FormPageBo> getFormPages() {
        return this.formPages;
    }

    /**
     * 带分类的分数信息
     */
    public List<FormScoreBo> getCategoryScores() {
        return this.categoryScores;
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    public void setNodeSort(final Integer nodeSort) {
        this.nodeSort = nodeSort;
    }

    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setGroupId(final Long groupId) {
        this.groupId = groupId;
    }

    public void setNodeId(final Long nodeId) {
        this.nodeId = nodeId;
    }

    public void setNodeStatus(final Integer nodeStatus) {
        this.nodeStatus = nodeStatus;
    }

    public void setOperateUser(final Long operateUser) {
        this.operateUser = operateUser;
    }

    public void setOperateStatus(final Integer operateStatus) {
        this.operateStatus = operateStatus;
    }

    public void setProcessLogId(final Long processLogId) {
        this.processLogId = processLogId;
    }

    public void setOperateUserName(final String operateUserName) {
        this.operateUserName = operateUserName;
    }

    public void setOperateFullInfo(final String operateFullInfo) {
        this.operateFullInfo = operateFullInfo;
    }

    public void setNodeName(final String nodeName) {
        this.nodeName = nodeName;
    }

    public void setNodeType(final String nodeType) {
        this.nodeType = nodeType;
    }

    public void setRemark(final String remark) {
        this.remark = remark;
    }

    public void setAuditResultType(final String auditResultType) {
        this.auditResultType = auditResultType;
    }

    public void setScore(final BigDecimal score) {
        this.score = score;
    }

    public void setLastCommentScore(final BigDecimal lastCommentScore) {
        this.lastCommentScore = lastCommentScore;
    }

    public void setFinalScore(final BigDecimal finalScore) {
        this.finalScore = finalScore;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setIsChecker(final Boolean isChecker) {
        this.isChecker = isChecker;
    }

    public void setCanEditor(final Integer canEditor) {
        this.canEditor = canEditor;
    }

    public void setFormPages(final List<FormPageBo> formPages) {
        this.formPages = formPages;
    }

    /**
     * 带分类的分数信息
     */
    public void setCategoryScores(final List<FormScoreBo> categoryScores) {
        this.categoryScores = categoryScores;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExpertCommentProcessLog)) return false;
        final ExpertCommentProcessLog other = (ExpertCommentProcessLog) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$nodeSort = this.getNodeSort();
        final Object other$nodeSort = other.getNodeSort();
        if (this$nodeSort == null ? other$nodeSort != null : !this$nodeSort.equals(other$nodeSort)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$groupId = this.getGroupId();
        final Object other$groupId = other.getGroupId();
        if (this$groupId == null ? other$groupId != null : !this$groupId.equals(other$groupId)) return false;
        final Object this$nodeId = this.getNodeId();
        final Object other$nodeId = other.getNodeId();
        if (this$nodeId == null ? other$nodeId != null : !this$nodeId.equals(other$nodeId)) return false;
        final Object this$nodeStatus = this.getNodeStatus();
        final Object other$nodeStatus = other.getNodeStatus();
        if (this$nodeStatus == null ? other$nodeStatus != null : !this$nodeStatus.equals(other$nodeStatus)) return false;
        final Object this$operateUser = this.getOperateUser();
        final Object other$operateUser = other.getOperateUser();
        if (this$operateUser == null ? other$operateUser != null : !this$operateUser.equals(other$operateUser)) return false;
        final Object this$operateStatus = this.getOperateStatus();
        final Object other$operateStatus = other.getOperateStatus();
        if (this$operateStatus == null ? other$operateStatus != null : !this$operateStatus.equals(other$operateStatus)) return false;
        final Object this$processLogId = this.getProcessLogId();
        final Object other$processLogId = other.getProcessLogId();
        if (this$processLogId == null ? other$processLogId != null : !this$processLogId.equals(other$processLogId)) return false;
        final Object this$isChecker = this.getIsChecker();
        final Object other$isChecker = other.getIsChecker();
        if (this$isChecker == null ? other$isChecker != null : !this$isChecker.equals(other$isChecker)) return false;
        final Object this$canEditor = this.getCanEditor();
        final Object other$canEditor = other.getCanEditor();
        if (this$canEditor == null ? other$canEditor != null : !this$canEditor.equals(other$canEditor)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$operateUserName = this.getOperateUserName();
        final Object other$operateUserName = other.getOperateUserName();
        if (this$operateUserName == null ? other$operateUserName != null : !this$operateUserName.equals(other$operateUserName)) return false;
        final Object this$operateFullInfo = this.getOperateFullInfo();
        final Object other$operateFullInfo = other.getOperateFullInfo();
        if (this$operateFullInfo == null ? other$operateFullInfo != null : !this$operateFullInfo.equals(other$operateFullInfo)) return false;
        final Object this$nodeName = this.getNodeName();
        final Object other$nodeName = other.getNodeName();
        if (this$nodeName == null ? other$nodeName != null : !this$nodeName.equals(other$nodeName)) return false;
        final Object this$nodeType = this.getNodeType();
        final Object other$nodeType = other.getNodeType();
        if (this$nodeType == null ? other$nodeType != null : !this$nodeType.equals(other$nodeType)) return false;
        final Object this$remark = this.getRemark();
        final Object other$remark = other.getRemark();
        if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
        final Object this$auditResultType = this.getAuditResultType();
        final Object other$auditResultType = other.getAuditResultType();
        if (this$auditResultType == null ? other$auditResultType != null : !this$auditResultType.equals(other$auditResultType)) return false;
        final Object this$score = this.getScore();
        final Object other$score = other.getScore();
        if (this$score == null ? other$score != null : !this$score.equals(other$score)) return false;
        final Object this$lastCommentScore = this.getLastCommentScore();
        final Object other$lastCommentScore = other.getLastCommentScore();
        if (this$lastCommentScore == null ? other$lastCommentScore != null : !this$lastCommentScore.equals(other$lastCommentScore)) return false;
        final Object this$finalScore = this.getFinalScore();
        final Object other$finalScore = other.getFinalScore();
        if (this$finalScore == null ? other$finalScore != null : !this$finalScore.equals(other$finalScore)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$formPages = this.getFormPages();
        final Object other$formPages = other.getFormPages();
        if (this$formPages == null ? other$formPages != null : !this$formPages.equals(other$formPages)) return false;
        final Object this$categoryScores = this.getCategoryScores();
        final Object other$categoryScores = other.getCategoryScores();
        if (this$categoryScores == null ? other$categoryScores != null : !this$categoryScores.equals(other$categoryScores)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExpertCommentProcessLog;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $nodeSort = this.getNodeSort();
        result = result * PRIME + ($nodeSort == null ? 43 : $nodeSort.hashCode());
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $groupId = this.getGroupId();
        result = result * PRIME + ($groupId == null ? 43 : $groupId.hashCode());
        final Object $nodeId = this.getNodeId();
        result = result * PRIME + ($nodeId == null ? 43 : $nodeId.hashCode());
        final Object $nodeStatus = this.getNodeStatus();
        result = result * PRIME + ($nodeStatus == null ? 43 : $nodeStatus.hashCode());
        final Object $operateUser = this.getOperateUser();
        result = result * PRIME + ($operateUser == null ? 43 : $operateUser.hashCode());
        final Object $operateStatus = this.getOperateStatus();
        result = result * PRIME + ($operateStatus == null ? 43 : $operateStatus.hashCode());
        final Object $processLogId = this.getProcessLogId();
        result = result * PRIME + ($processLogId == null ? 43 : $processLogId.hashCode());
        final Object $isChecker = this.getIsChecker();
        result = result * PRIME + ($isChecker == null ? 43 : $isChecker.hashCode());
        final Object $canEditor = this.getCanEditor();
        result = result * PRIME + ($canEditor == null ? 43 : $canEditor.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $operateUserName = this.getOperateUserName();
        result = result * PRIME + ($operateUserName == null ? 43 : $operateUserName.hashCode());
        final Object $operateFullInfo = this.getOperateFullInfo();
        result = result * PRIME + ($operateFullInfo == null ? 43 : $operateFullInfo.hashCode());
        final Object $nodeName = this.getNodeName();
        result = result * PRIME + ($nodeName == null ? 43 : $nodeName.hashCode());
        final Object $nodeType = this.getNodeType();
        result = result * PRIME + ($nodeType == null ? 43 : $nodeType.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        final Object $auditResultType = this.getAuditResultType();
        result = result * PRIME + ($auditResultType == null ? 43 : $auditResultType.hashCode());
        final Object $score = this.getScore();
        result = result * PRIME + ($score == null ? 43 : $score.hashCode());
        final Object $lastCommentScore = this.getLastCommentScore();
        result = result * PRIME + ($lastCommentScore == null ? 43 : $lastCommentScore.hashCode());
        final Object $finalScore = this.getFinalScore();
        result = result * PRIME + ($finalScore == null ? 43 : $finalScore.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $formPages = this.getFormPages();
        result = result * PRIME + ($formPages == null ? 43 : $formPages.hashCode());
        final Object $categoryScores = this.getCategoryScores();
        result = result * PRIME + ($categoryScores == null ? 43 : $categoryScores.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExpertCommentProcessLog(nodeSort=" + this.getNodeSort() + ", processId=" + this.getProcessId() + ", formId=" + this.getFormId() + ", groupId=" + this.getGroupId() + ", nodeId=" + this.getNodeId() + ", nodeStatus=" + this.getNodeStatus() + ", operateUser=" + this.getOperateUser() + ", operateStatus=" + this.getOperateStatus() + ", processLogId=" + this.getProcessLogId() + ", operateUserName=" + this.getOperateUserName() + ", operateFullInfo=" + this.getOperateFullInfo() + ", nodeName=" + this.getNodeName() + ", nodeType=" + this.getNodeType() + ", remark=" + this.getRemark() + ", auditResultType=" + this.getAuditResultType() + ", score=" + this.getScore() + ", lastCommentScore=" + this.getLastCommentScore() + ", finalScore=" + this.getFinalScore() + ", createTime=" + this.getCreateTime() + ", isChecker=" + this.getIsChecker() + ", canEditor=" + this.getCanEditor() + ", formPages=" + this.getFormPages() + ", categoryScores=" + this.getCategoryScores() + ", subjectId=" + this.getSubjectId() + ")";
    }

    public ExpertCommentProcessLog() {
    }
}
