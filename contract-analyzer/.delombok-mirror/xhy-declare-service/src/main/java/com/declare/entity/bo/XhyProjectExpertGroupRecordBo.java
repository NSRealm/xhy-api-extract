package com.declare.entity.bo;

import cn.hutool.core.collection.CollUtil;
import com.declare.entity.po.XhyProjectExpertGroupRecord;
import com.shy.common.bo.FormScoreBo;
import com.shy.common.process.ProcessUserBo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author
 * @since 2025-09-23
 */
public class XhyProjectExpertGroupRecordBo extends XhyProjectExpertGroupRecord {
    private XhyProjectDeclareRecordBo recordBo;
    private Integer roundStatus;
    /**
     * 当前节点信息
     */
    private ProcessUserBo processUserBo;
    /**
     * 已分配的专家信息
     */
    private XhyExpertReviewRoundBo roundInfo;
    /**
     * 当前节点 已评审的专家信息
     */
    private List<XhyExpertReviewSubmissionBo> submissions;
    /**
     * 工作组名称
     */
    private String groupName;
    /**
     * 仅会审节点使用，上一轮专家评审得分
     */
    private BigDecimal expertScore;
    /**
     * 带分类的分数信息
     */
    private List<FormScoreBo> categoryScores;
    /**
     * 专家评审打分是否去掉最低/最高分
     */
    private Boolean isTrimMean;

    /**
     * 区分评审小组的groupId
     */
    public Long getExpertGroupId() {
        return getGroupId();
    }

    public BigDecimal getScore() {
        return getFinalScore();
    }

    public Boolean getFinished() {
        if (roundStatus == null) {
            return false;
        }
        return roundStatus >= 2;
    }

    public Boolean safeTrimMean() {
        if (isTrimMean == null) {
            return false;
        }
        return isTrimMean;
    }

    /**
     * 最终得分：修正之后的分数
     */
    @Schema(description = "最终得分")
    public BigDecimal getFinalScore() {
        if (roundInfo == null) {
            return null;
        }
        return roundInfo.getSummaryScore();
    }

    public XhyProjectExpertGroupRecordBo() {
    }

    public XhyProjectDeclareRecordBo getRecordBo() {
        return this.recordBo;
    }

    public Integer getRoundStatus() {
        return this.roundStatus;
    }

    /**
     * 当前节点信息
     */
    public ProcessUserBo getProcessUserBo() {
        return this.processUserBo;
    }

    /**
     * 已分配的专家信息
     */
    public XhyExpertReviewRoundBo getRoundInfo() {
        return this.roundInfo;
    }

    /**
     * 当前节点 已评审的专家信息
     */
    public List<XhyExpertReviewSubmissionBo> getSubmissions() {
        return this.submissions;
    }

    /**
     * 工作组名称
     */
    public String getGroupName() {
        return this.groupName;
    }

    /**
     * 仅会审节点使用，上一轮专家评审得分
     */
    public BigDecimal getExpertScore() {
        return this.expertScore;
    }

    /**
     * 带分类的分数信息
     */
    public List<FormScoreBo> getCategoryScores() {
        return this.categoryScores;
    }

    /**
     * 专家评审打分是否去掉最低/最高分
     */
    public Boolean getIsTrimMean() {
        return this.isTrimMean;
    }

    public void setRecordBo(final XhyProjectDeclareRecordBo recordBo) {
        this.recordBo = recordBo;
    }

    public void setRoundStatus(final Integer roundStatus) {
        this.roundStatus = roundStatus;
    }

    /**
     * 当前节点信息
     */
    public void setProcessUserBo(final ProcessUserBo processUserBo) {
        this.processUserBo = processUserBo;
    }

    /**
     * 已分配的专家信息
     */
    public void setRoundInfo(final XhyExpertReviewRoundBo roundInfo) {
        this.roundInfo = roundInfo;
    }

    /**
     * 当前节点 已评审的专家信息
     */
    public void setSubmissions(final List<XhyExpertReviewSubmissionBo> submissions) {
        this.submissions = submissions;
    }

    /**
     * 工作组名称
     */
    public void setGroupName(final String groupName) {
        this.groupName = groupName;
    }

    /**
     * 仅会审节点使用，上一轮专家评审得分
     */
    public void setExpertScore(final BigDecimal expertScore) {
        this.expertScore = expertScore;
    }

    /**
     * 带分类的分数信息
     */
    public void setCategoryScores(final List<FormScoreBo> categoryScores) {
        this.categoryScores = categoryScores;
    }

    /**
     * 专家评审打分是否去掉最低/最高分
     */
    public void setIsTrimMean(final Boolean isTrimMean) {
        this.isTrimMean = isTrimMean;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyProjectExpertGroupRecordBo)) return false;
        final XhyProjectExpertGroupRecordBo other = (XhyProjectExpertGroupRecordBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$roundStatus = this.getRoundStatus();
        final Object other$roundStatus = other.getRoundStatus();
        if (this$roundStatus == null ? other$roundStatus != null : !this$roundStatus.equals(other$roundStatus)) return false;
        final Object this$isTrimMean = this.getIsTrimMean();
        final Object other$isTrimMean = other.getIsTrimMean();
        if (this$isTrimMean == null ? other$isTrimMean != null : !this$isTrimMean.equals(other$isTrimMean)) return false;
        final Object this$recordBo = this.getRecordBo();
        final Object other$recordBo = other.getRecordBo();
        if (this$recordBo == null ? other$recordBo != null : !this$recordBo.equals(other$recordBo)) return false;
        final Object this$processUserBo = this.getProcessUserBo();
        final Object other$processUserBo = other.getProcessUserBo();
        if (this$processUserBo == null ? other$processUserBo != null : !this$processUserBo.equals(other$processUserBo)) return false;
        final Object this$roundInfo = this.getRoundInfo();
        final Object other$roundInfo = other.getRoundInfo();
        if (this$roundInfo == null ? other$roundInfo != null : !this$roundInfo.equals(other$roundInfo)) return false;
        final Object this$submissions = this.getSubmissions();
        final Object other$submissions = other.getSubmissions();
        if (this$submissions == null ? other$submissions != null : !this$submissions.equals(other$submissions)) return false;
        final Object this$groupName = this.getGroupName();
        final Object other$groupName = other.getGroupName();
        if (this$groupName == null ? other$groupName != null : !this$groupName.equals(other$groupName)) return false;
        final Object this$expertScore = this.getExpertScore();
        final Object other$expertScore = other.getExpertScore();
        if (this$expertScore == null ? other$expertScore != null : !this$expertScore.equals(other$expertScore)) return false;
        final Object this$categoryScores = this.getCategoryScores();
        final Object other$categoryScores = other.getCategoryScores();
        if (this$categoryScores == null ? other$categoryScores != null : !this$categoryScores.equals(other$categoryScores)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyProjectExpertGroupRecordBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $roundStatus = this.getRoundStatus();
        result = result * PRIME + ($roundStatus == null ? 43 : $roundStatus.hashCode());
        final Object $isTrimMean = this.getIsTrimMean();
        result = result * PRIME + ($isTrimMean == null ? 43 : $isTrimMean.hashCode());
        final Object $recordBo = this.getRecordBo();
        result = result * PRIME + ($recordBo == null ? 43 : $recordBo.hashCode());
        final Object $processUserBo = this.getProcessUserBo();
        result = result * PRIME + ($processUserBo == null ? 43 : $processUserBo.hashCode());
        final Object $roundInfo = this.getRoundInfo();
        result = result * PRIME + ($roundInfo == null ? 43 : $roundInfo.hashCode());
        final Object $submissions = this.getSubmissions();
        result = result * PRIME + ($submissions == null ? 43 : $submissions.hashCode());
        final Object $groupName = this.getGroupName();
        result = result * PRIME + ($groupName == null ? 43 : $groupName.hashCode());
        final Object $expertScore = this.getExpertScore();
        result = result * PRIME + ($expertScore == null ? 43 : $expertScore.hashCode());
        final Object $categoryScores = this.getCategoryScores();
        result = result * PRIME + ($categoryScores == null ? 43 : $categoryScores.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyProjectExpertGroupRecordBo(recordBo=" + this.getRecordBo() + ", roundStatus=" + this.getRoundStatus() + ", processUserBo=" + this.getProcessUserBo() + ", roundInfo=" + this.getRoundInfo() + ", submissions=" + this.getSubmissions() + ", groupName=" + this.getGroupName() + ", expertScore=" + this.getExpertScore() + ", categoryScores=" + this.getCategoryScores() + ", isTrimMean=" + this.getIsTrimMean() + ")";
    }
}
