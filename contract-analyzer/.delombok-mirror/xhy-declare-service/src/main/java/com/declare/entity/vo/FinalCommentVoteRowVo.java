package com.declare.entity.vo;

import com.declare.entity.bo.XhyProjectDeclareRecordBo;
import com.declare.entity.bo.XhyProjectExpertGroupRecordBo;
import com.declare.entity.po.XhyExpertReviewRound;
import com.declare.util.VoteStatusEnum;
import com.shy.common.dto.FinalCommentVoteItemDto;
import com.shy.common.dto.FinalCommentVoteUserDto;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * 终评议事表决：申报记录一行 + 关联表决票数
 */
public class FinalCommentVoteRowVo {
    private Long recordId;
    private String projectName;
    /**
     * 待评对象展示名：人才/集体取申报主体，项目取项目名称
     */
    private String declarer;
    /**
     * 发起投票时的评审结果快照展示文本
     */
    private String declareResult;
    /**
     * 修改过评审结果时的当前展示文本，未修改时为空
     */
    private String declareResultAfterEdit;
    /**
     * 议事表决事项 id（无表决事项时为 null）
     */
    private Long voteId;
    /**
     * 需求 #6061：该事项各投票人的表决明细（用户名 + 表决状态），
     * 供列表直接展示投票人结果，避免点开详情/导出才能查看
     */
    private List<FinalCommentVoteUserDto> voteUsers;
    private Integer passCount;
    private Integer rejectCount;
    private Integer dropCount;
    /**
     * ZpVote.status
     */
    private Integer voteStatus;
    /**
     * 表决事项标题
     */
    private String voteTitle;
    /**
     * 评审轮次ID
     */
    private Long roundId;
    /**
     * 专家评审得分
     */
    private BigDecimal expertScore;
    /**
     * 最终得分（修正后）
     */
    private BigDecimal finalScore;

    public void fromRecord(XhyProjectExpertGroupRecordBo groupRecordBo) {
        Long recordId = groupRecordBo.getRecordId();
        this.setRecordId(recordId);
        XhyProjectDeclareRecordBo recordBo = groupRecordBo.getRecordBo();
        String voteTargetName = recordBo.resolveVoteTargetName();
        this.setProjectName(voteTargetName);
        this.setDeclarer(voteTargetName);
        this.setRoundId(groupRecordBo.getRoundInfo().getId());
        this.setExpertScore(groupRecordBo.getExpertScore());
        this.setFinalScore(groupRecordBo.getFinalScore());
        // 会审结果
        XhyExpertReviewRound roundInfo = groupRecordBo.getRoundInfo();
        this.setDeclareResult(roundInfo != null ? roundInfo.getResultLabel() : "");
    }

    public void fillVoteData(FinalCommentVoteItemDto voteItem) {
        if (voteItem == null) {
            return;
        }
        setVoteId(voteItem.getId());
        setPassCount(voteItem.getPassCount());
        setRejectCount(voteItem.getRejectCount());
        setDropCount(voteItem.getDropCount());
        setVoteStatus(voteItem.getStatus());
        setVoteTitle(voteItem.getTitle());
    }

    /**
     * 使用投票发起快照作为原评审结果；未发生修改时不返回修改后结果。
     */
    public void applyResultSnapshot(String snapshotName, Boolean resultModified) {
        String currentResult = this.declareResult;
        if (snapshotName != null && !snapshotName.isEmpty()) {
            this.declareResult = snapshotName;
        }
        this.declareResultAfterEdit = Boolean.TRUE.equals(resultModified) ? currentResult : null;
    }

    public String voteStatusShow() {
        if (voteStatus == null) {
            return "-";
        }
        return VoteStatusEnum.getByKey(voteStatus);
    }

    public FinalCommentVoteRowVo() {
    }

    public Long getRecordId() {
        return this.recordId;
    }

    public String getProjectName() {
        return this.projectName;
    }

    /**
     * 待评对象展示名：人才/集体取申报主体，项目取项目名称
     */
    public String getDeclarer() {
        return this.declarer;
    }

    /**
     * 发起投票时的评审结果快照展示文本
     */
    public String getDeclareResult() {
        return this.declareResult;
    }

    /**
     * 修改过评审结果时的当前展示文本，未修改时为空
     */
    public String getDeclareResultAfterEdit() {
        return this.declareResultAfterEdit;
    }

    /**
     * 议事表决事项 id（无表决事项时为 null）
     */
    public Long getVoteId() {
        return this.voteId;
    }

    /**
     * 需求 #6061：该事项各投票人的表决明细（用户名 + 表决状态），
     * 供列表直接展示投票人结果，避免点开详情/导出才能查看
     */
    public List<FinalCommentVoteUserDto> getVoteUsers() {
        return this.voteUsers;
    }

    public Integer getPassCount() {
        return this.passCount;
    }

    public Integer getRejectCount() {
        return this.rejectCount;
    }

    public Integer getDropCount() {
        return this.dropCount;
    }

    /**
     * ZpVote.status
     */
    public Integer getVoteStatus() {
        return this.voteStatus;
    }

    /**
     * 表决事项标题
     */
    public String getVoteTitle() {
        return this.voteTitle;
    }

    /**
     * 评审轮次ID
     */
    public Long getRoundId() {
        return this.roundId;
    }

    /**
     * 专家评审得分
     */
    public BigDecimal getExpertScore() {
        return this.expertScore;
    }

    /**
     * 最终得分（修正后）
     */
    public BigDecimal getFinalScore() {
        return this.finalScore;
    }

    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    public void setProjectName(final String projectName) {
        this.projectName = projectName;
    }

    /**
     * 待评对象展示名：人才/集体取申报主体，项目取项目名称
     */
    public void setDeclarer(final String declarer) {
        this.declarer = declarer;
    }

    /**
     * 发起投票时的评审结果快照展示文本
     */
    public void setDeclareResult(final String declareResult) {
        this.declareResult = declareResult;
    }

    /**
     * 修改过评审结果时的当前展示文本，未修改时为空
     */
    public void setDeclareResultAfterEdit(final String declareResultAfterEdit) {
        this.declareResultAfterEdit = declareResultAfterEdit;
    }

    /**
     * 议事表决事项 id（无表决事项时为 null）
     */
    public void setVoteId(final Long voteId) {
        this.voteId = voteId;
    }

    /**
     * 需求 #6061：该事项各投票人的表决明细（用户名 + 表决状态），
     * 供列表直接展示投票人结果，避免点开详情/导出才能查看
     */
    public void setVoteUsers(final List<FinalCommentVoteUserDto> voteUsers) {
        this.voteUsers = voteUsers;
    }

    public void setPassCount(final Integer passCount) {
        this.passCount = passCount;
    }

    public void setRejectCount(final Integer rejectCount) {
        this.rejectCount = rejectCount;
    }

    public void setDropCount(final Integer dropCount) {
        this.dropCount = dropCount;
    }

    /**
     * ZpVote.status
     */
    public void setVoteStatus(final Integer voteStatus) {
        this.voteStatus = voteStatus;
    }

    /**
     * 表决事项标题
     */
    public void setVoteTitle(final String voteTitle) {
        this.voteTitle = voteTitle;
    }

    /**
     * 评审轮次ID
     */
    public void setRoundId(final Long roundId) {
        this.roundId = roundId;
    }

    /**
     * 专家评审得分
     */
    public void setExpertScore(final BigDecimal expertScore) {
        this.expertScore = expertScore;
    }

    /**
     * 最终得分（修正后）
     */
    public void setFinalScore(final BigDecimal finalScore) {
        this.finalScore = finalScore;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FinalCommentVoteRowVo)) return false;
        final FinalCommentVoteRowVo other = (FinalCommentVoteRowVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$voteId = this.getVoteId();
        final Object other$voteId = other.getVoteId();
        if (this$voteId == null ? other$voteId != null : !this$voteId.equals(other$voteId)) return false;
        final Object this$passCount = this.getPassCount();
        final Object other$passCount = other.getPassCount();
        if (this$passCount == null ? other$passCount != null : !this$passCount.equals(other$passCount)) return false;
        final Object this$rejectCount = this.getRejectCount();
        final Object other$rejectCount = other.getRejectCount();
        if (this$rejectCount == null ? other$rejectCount != null : !this$rejectCount.equals(other$rejectCount)) return false;
        final Object this$dropCount = this.getDropCount();
        final Object other$dropCount = other.getDropCount();
        if (this$dropCount == null ? other$dropCount != null : !this$dropCount.equals(other$dropCount)) return false;
        final Object this$voteStatus = this.getVoteStatus();
        final Object other$voteStatus = other.getVoteStatus();
        if (this$voteStatus == null ? other$voteStatus != null : !this$voteStatus.equals(other$voteStatus)) return false;
        final Object this$roundId = this.getRoundId();
        final Object other$roundId = other.getRoundId();
        if (this$roundId == null ? other$roundId != null : !this$roundId.equals(other$roundId)) return false;
        final Object this$projectName = this.getProjectName();
        final Object other$projectName = other.getProjectName();
        if (this$projectName == null ? other$projectName != null : !this$projectName.equals(other$projectName)) return false;
        final Object this$declarer = this.getDeclarer();
        final Object other$declarer = other.getDeclarer();
        if (this$declarer == null ? other$declarer != null : !this$declarer.equals(other$declarer)) return false;
        final Object this$declareResult = this.getDeclareResult();
        final Object other$declareResult = other.getDeclareResult();
        if (this$declareResult == null ? other$declareResult != null : !this$declareResult.equals(other$declareResult)) return false;
        final Object this$declareResultAfterEdit = this.getDeclareResultAfterEdit();
        final Object other$declareResultAfterEdit = other.getDeclareResultAfterEdit();
        if (this$declareResultAfterEdit == null ? other$declareResultAfterEdit != null : !this$declareResultAfterEdit.equals(other$declareResultAfterEdit)) return false;
        final Object this$voteUsers = this.getVoteUsers();
        final Object other$voteUsers = other.getVoteUsers();
        if (this$voteUsers == null ? other$voteUsers != null : !this$voteUsers.equals(other$voteUsers)) return false;
        final Object this$voteTitle = this.getVoteTitle();
        final Object other$voteTitle = other.getVoteTitle();
        if (this$voteTitle == null ? other$voteTitle != null : !this$voteTitle.equals(other$voteTitle)) return false;
        final Object this$expertScore = this.getExpertScore();
        final Object other$expertScore = other.getExpertScore();
        if (this$expertScore == null ? other$expertScore != null : !this$expertScore.equals(other$expertScore)) return false;
        final Object this$finalScore = this.getFinalScore();
        final Object other$finalScore = other.getFinalScore();
        if (this$finalScore == null ? other$finalScore != null : !this$finalScore.equals(other$finalScore)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FinalCommentVoteRowVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $voteId = this.getVoteId();
        result = result * PRIME + ($voteId == null ? 43 : $voteId.hashCode());
        final Object $passCount = this.getPassCount();
        result = result * PRIME + ($passCount == null ? 43 : $passCount.hashCode());
        final Object $rejectCount = this.getRejectCount();
        result = result * PRIME + ($rejectCount == null ? 43 : $rejectCount.hashCode());
        final Object $dropCount = this.getDropCount();
        result = result * PRIME + ($dropCount == null ? 43 : $dropCount.hashCode());
        final Object $voteStatus = this.getVoteStatus();
        result = result * PRIME + ($voteStatus == null ? 43 : $voteStatus.hashCode());
        final Object $roundId = this.getRoundId();
        result = result * PRIME + ($roundId == null ? 43 : $roundId.hashCode());
        final Object $projectName = this.getProjectName();
        result = result * PRIME + ($projectName == null ? 43 : $projectName.hashCode());
        final Object $declarer = this.getDeclarer();
        result = result * PRIME + ($declarer == null ? 43 : $declarer.hashCode());
        final Object $declareResult = this.getDeclareResult();
        result = result * PRIME + ($declareResult == null ? 43 : $declareResult.hashCode());
        final Object $declareResultAfterEdit = this.getDeclareResultAfterEdit();
        result = result * PRIME + ($declareResultAfterEdit == null ? 43 : $declareResultAfterEdit.hashCode());
        final Object $voteUsers = this.getVoteUsers();
        result = result * PRIME + ($voteUsers == null ? 43 : $voteUsers.hashCode());
        final Object $voteTitle = this.getVoteTitle();
        result = result * PRIME + ($voteTitle == null ? 43 : $voteTitle.hashCode());
        final Object $expertScore = this.getExpertScore();
        result = result * PRIME + ($expertScore == null ? 43 : $expertScore.hashCode());
        final Object $finalScore = this.getFinalScore();
        result = result * PRIME + ($finalScore == null ? 43 : $finalScore.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FinalCommentVoteRowVo(recordId=" + this.getRecordId() + ", projectName=" + this.getProjectName() + ", declarer=" + this.getDeclarer() + ", declareResult=" + this.getDeclareResult() + ", declareResultAfterEdit=" + this.getDeclareResultAfterEdit() + ", voteId=" + this.getVoteId() + ", voteUsers=" + this.getVoteUsers() + ", passCount=" + this.getPassCount() + ", rejectCount=" + this.getRejectCount() + ", dropCount=" + this.getDropCount() + ", voteStatus=" + this.getVoteStatus() + ", voteTitle=" + this.getVoteTitle() + ", roundId=" + this.getRoundId() + ", expertScore=" + this.getExpertScore() + ", finalScore=" + this.getFinalScore() + ")";
    }
}
