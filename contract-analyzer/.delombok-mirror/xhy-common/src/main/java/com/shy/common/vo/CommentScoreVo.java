package com.shy.common.vo;

import java.math.BigDecimal;

public class CommentScoreVo {
    private Long processId;
    private Long nodeId;
    private String nodeType;
    /**
     * 专家评分
     */
    private BigDecimal expertCommentScore;
    /**
     * 专家评审表单ID
     */
    private Long expertFormId;
    /**
     * 申报总人数
     */
    private Long applyUserNum;
    private String scoreList;
    private String resultTypeList;

    public BigDecimal getExpertCommentScore() {
        return expertCommentScore == null ? BigDecimal.ZERO : expertCommentScore;
    }

    public CommentScoreVo() {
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

    /**
     * 专家评审表单ID
     */
    public Long getExpertFormId() {
        return this.expertFormId;
    }

    /**
     * 申报总人数
     */
    public Long getApplyUserNum() {
        return this.applyUserNum;
    }

    public String getScoreList() {
        return this.scoreList;
    }

    public String getResultTypeList() {
        return this.resultTypeList;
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

    /**
     * 专家评分
     */
    public void setExpertCommentScore(final BigDecimal expertCommentScore) {
        this.expertCommentScore = expertCommentScore;
    }

    /**
     * 专家评审表单ID
     */
    public void setExpertFormId(final Long expertFormId) {
        this.expertFormId = expertFormId;
    }

    /**
     * 申报总人数
     */
    public void setApplyUserNum(final Long applyUserNum) {
        this.applyUserNum = applyUserNum;
    }

    public void setScoreList(final String scoreList) {
        this.scoreList = scoreList;
    }

    public void setResultTypeList(final String resultTypeList) {
        this.resultTypeList = resultTypeList;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CommentScoreVo)) return false;
        final CommentScoreVo other = (CommentScoreVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$nodeId = this.getNodeId();
        final Object other$nodeId = other.getNodeId();
        if (this$nodeId == null ? other$nodeId != null : !this$nodeId.equals(other$nodeId)) return false;
        final Object this$expertFormId = this.getExpertFormId();
        final Object other$expertFormId = other.getExpertFormId();
        if (this$expertFormId == null ? other$expertFormId != null : !this$expertFormId.equals(other$expertFormId)) return false;
        final Object this$applyUserNum = this.getApplyUserNum();
        final Object other$applyUserNum = other.getApplyUserNum();
        if (this$applyUserNum == null ? other$applyUserNum != null : !this$applyUserNum.equals(other$applyUserNum)) return false;
        final Object this$nodeType = this.getNodeType();
        final Object other$nodeType = other.getNodeType();
        if (this$nodeType == null ? other$nodeType != null : !this$nodeType.equals(other$nodeType)) return false;
        final Object this$expertCommentScore = this.getExpertCommentScore();
        final Object other$expertCommentScore = other.getExpertCommentScore();
        if (this$expertCommentScore == null ? other$expertCommentScore != null : !this$expertCommentScore.equals(other$expertCommentScore)) return false;
        final Object this$scoreList = this.getScoreList();
        final Object other$scoreList = other.getScoreList();
        if (this$scoreList == null ? other$scoreList != null : !this$scoreList.equals(other$scoreList)) return false;
        final Object this$resultTypeList = this.getResultTypeList();
        final Object other$resultTypeList = other.getResultTypeList();
        if (this$resultTypeList == null ? other$resultTypeList != null : !this$resultTypeList.equals(other$resultTypeList)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CommentScoreVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $nodeId = this.getNodeId();
        result = result * PRIME + ($nodeId == null ? 43 : $nodeId.hashCode());
        final Object $expertFormId = this.getExpertFormId();
        result = result * PRIME + ($expertFormId == null ? 43 : $expertFormId.hashCode());
        final Object $applyUserNum = this.getApplyUserNum();
        result = result * PRIME + ($applyUserNum == null ? 43 : $applyUserNum.hashCode());
        final Object $nodeType = this.getNodeType();
        result = result * PRIME + ($nodeType == null ? 43 : $nodeType.hashCode());
        final Object $expertCommentScore = this.getExpertCommentScore();
        result = result * PRIME + ($expertCommentScore == null ? 43 : $expertCommentScore.hashCode());
        final Object $scoreList = this.getScoreList();
        result = result * PRIME + ($scoreList == null ? 43 : $scoreList.hashCode());
        final Object $resultTypeList = this.getResultTypeList();
        result = result * PRIME + ($resultTypeList == null ? 43 : $resultTypeList.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CommentScoreVo(processId=" + this.getProcessId() + ", nodeId=" + this.getNodeId() + ", nodeType=" + this.getNodeType() + ", expertCommentScore=" + this.getExpertCommentScore() + ", expertFormId=" + this.getExpertFormId() + ", applyUserNum=" + this.getApplyUserNum() + ", scoreList=" + this.getScoreList() + ", resultTypeList=" + this.getResultTypeList() + ")";
    }
}
