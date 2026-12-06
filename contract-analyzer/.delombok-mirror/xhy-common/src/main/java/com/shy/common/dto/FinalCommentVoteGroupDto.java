package com.shy.common.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

public class FinalCommentVoteGroupDto implements Serializable {
    private Long id;
    private Integer shId;
    private String groupName;
    private Integer voteStyle;
    /**
     * 分组入库时间（用于结束评审时判断是否为「上次结束评审之后」新发起的表决会话）
     */
    @JsonAlias("create_time")
    private Date createTime;
    private Date startTime;
    private Date endTime;
    private Integer orgId;
    private Long taskId;
    private Boolean handSigned;
    private Boolean noAbstain;
    /**
     * 是否填写表决意见（开启后选择反对须填写意见）
     */
    private Boolean needVoteNote;
    /**
     * 最少赞成数：投票人在本分组累计赞成条数的下限；null=不限制（发起方回填用）
     */
    private Integer passLimitMin;
    /**
     * 最多赞成数：投票人在本分组累计赞成条数的上限；null=不限制（发起方回填用）
     */
    private Integer passLimitMax;
    /**
     * 本次创建的表决事项列表（仅 launch 接口返回值填充，含 recordId → voteId 映射）
     */
    private List<FinalCommentVoteRecordDto> createdVotes;
    private static final long serialVersionUID = 1L;

    public FinalCommentVoteGroupDto() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getGroupName() {
        return this.groupName;
    }

    public Integer getVoteStyle() {
        return this.voteStyle;
    }

    /**
     * 分组入库时间（用于结束评审时判断是否为「上次结束评审之后」新发起的表决会话）
     */
    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getStartTime() {
        return this.startTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    public Integer getOrgId() {
        return this.orgId;
    }

    public Long getTaskId() {
        return this.taskId;
    }

    public Boolean getHandSigned() {
        return this.handSigned;
    }

    public Boolean getNoAbstain() {
        return this.noAbstain;
    }

    /**
     * 是否填写表决意见（开启后选择反对须填写意见）
     */
    public Boolean getNeedVoteNote() {
        return this.needVoteNote;
    }

    /**
     * 最少赞成数：投票人在本分组累计赞成条数的下限；null=不限制（发起方回填用）
     */
    public Integer getPassLimitMin() {
        return this.passLimitMin;
    }

    /**
     * 最多赞成数：投票人在本分组累计赞成条数的上限；null=不限制（发起方回填用）
     */
    public Integer getPassLimitMax() {
        return this.passLimitMax;
    }

    /**
     * 本次创建的表决事项列表（仅 launch 接口返回值填充，含 recordId → voteId 映射）
     */
    public List<FinalCommentVoteRecordDto> getCreatedVotes() {
        return this.createdVotes;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setGroupName(final String groupName) {
        this.groupName = groupName;
    }

    public void setVoteStyle(final Integer voteStyle) {
        this.voteStyle = voteStyle;
    }

    /**
     * 分组入库时间（用于结束评审时判断是否为「上次结束评审之后」新发起的表决会话）
     */
    @JsonAlias("create_time")
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    public void setOrgId(final Integer orgId) {
        this.orgId = orgId;
    }

    public void setTaskId(final Long taskId) {
        this.taskId = taskId;
    }

    public void setHandSigned(final Boolean handSigned) {
        this.handSigned = handSigned;
    }

    public void setNoAbstain(final Boolean noAbstain) {
        this.noAbstain = noAbstain;
    }

    /**
     * 是否填写表决意见（开启后选择反对须填写意见）
     */
    public void setNeedVoteNote(final Boolean needVoteNote) {
        this.needVoteNote = needVoteNote;
    }

    /**
     * 最少赞成数：投票人在本分组累计赞成条数的下限；null=不限制（发起方回填用）
     */
    public void setPassLimitMin(final Integer passLimitMin) {
        this.passLimitMin = passLimitMin;
    }

    /**
     * 最多赞成数：投票人在本分组累计赞成条数的上限；null=不限制（发起方回填用）
     */
    public void setPassLimitMax(final Integer passLimitMax) {
        this.passLimitMax = passLimitMax;
    }

    /**
     * 本次创建的表决事项列表（仅 launch 接口返回值填充，含 recordId → voteId 映射）
     */
    public void setCreatedVotes(final List<FinalCommentVoteRecordDto> createdVotes) {
        this.createdVotes = createdVotes;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FinalCommentVoteGroupDto)) return false;
        final FinalCommentVoteGroupDto other = (FinalCommentVoteGroupDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$voteStyle = this.getVoteStyle();
        final Object other$voteStyle = other.getVoteStyle();
        if (this$voteStyle == null ? other$voteStyle != null : !this$voteStyle.equals(other$voteStyle)) return false;
        final Object this$orgId = this.getOrgId();
        final Object other$orgId = other.getOrgId();
        if (this$orgId == null ? other$orgId != null : !this$orgId.equals(other$orgId)) return false;
        final Object this$taskId = this.getTaskId();
        final Object other$taskId = other.getTaskId();
        if (this$taskId == null ? other$taskId != null : !this$taskId.equals(other$taskId)) return false;
        final Object this$handSigned = this.getHandSigned();
        final Object other$handSigned = other.getHandSigned();
        if (this$handSigned == null ? other$handSigned != null : !this$handSigned.equals(other$handSigned)) return false;
        final Object this$noAbstain = this.getNoAbstain();
        final Object other$noAbstain = other.getNoAbstain();
        if (this$noAbstain == null ? other$noAbstain != null : !this$noAbstain.equals(other$noAbstain)) return false;
        final Object this$needVoteNote = this.getNeedVoteNote();
        final Object other$needVoteNote = other.getNeedVoteNote();
        if (this$needVoteNote == null ? other$needVoteNote != null : !this$needVoteNote.equals(other$needVoteNote)) return false;
        final Object this$passLimitMin = this.getPassLimitMin();
        final Object other$passLimitMin = other.getPassLimitMin();
        if (this$passLimitMin == null ? other$passLimitMin != null : !this$passLimitMin.equals(other$passLimitMin)) return false;
        final Object this$passLimitMax = this.getPassLimitMax();
        final Object other$passLimitMax = other.getPassLimitMax();
        if (this$passLimitMax == null ? other$passLimitMax != null : !this$passLimitMax.equals(other$passLimitMax)) return false;
        final Object this$groupName = this.getGroupName();
        final Object other$groupName = other.getGroupName();
        if (this$groupName == null ? other$groupName != null : !this$groupName.equals(other$groupName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$createdVotes = this.getCreatedVotes();
        final Object other$createdVotes = other.getCreatedVotes();
        if (this$createdVotes == null ? other$createdVotes != null : !this$createdVotes.equals(other$createdVotes)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FinalCommentVoteGroupDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $voteStyle = this.getVoteStyle();
        result = result * PRIME + ($voteStyle == null ? 43 : $voteStyle.hashCode());
        final Object $orgId = this.getOrgId();
        result = result * PRIME + ($orgId == null ? 43 : $orgId.hashCode());
        final Object $taskId = this.getTaskId();
        result = result * PRIME + ($taskId == null ? 43 : $taskId.hashCode());
        final Object $handSigned = this.getHandSigned();
        result = result * PRIME + ($handSigned == null ? 43 : $handSigned.hashCode());
        final Object $noAbstain = this.getNoAbstain();
        result = result * PRIME + ($noAbstain == null ? 43 : $noAbstain.hashCode());
        final Object $needVoteNote = this.getNeedVoteNote();
        result = result * PRIME + ($needVoteNote == null ? 43 : $needVoteNote.hashCode());
        final Object $passLimitMin = this.getPassLimitMin();
        result = result * PRIME + ($passLimitMin == null ? 43 : $passLimitMin.hashCode());
        final Object $passLimitMax = this.getPassLimitMax();
        result = result * PRIME + ($passLimitMax == null ? 43 : $passLimitMax.hashCode());
        final Object $groupName = this.getGroupName();
        result = result * PRIME + ($groupName == null ? 43 : $groupName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $createdVotes = this.getCreatedVotes();
        result = result * PRIME + ($createdVotes == null ? 43 : $createdVotes.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FinalCommentVoteGroupDto(id=" + this.getId() + ", shId=" + this.getShId() + ", groupName=" + this.getGroupName() + ", voteStyle=" + this.getVoteStyle() + ", createTime=" + this.getCreateTime() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", orgId=" + this.getOrgId() + ", taskId=" + this.getTaskId() + ", handSigned=" + this.getHandSigned() + ", noAbstain=" + this.getNoAbstain() + ", needVoteNote=" + this.getNeedVoteNote() + ", passLimitMin=" + this.getPassLimitMin() + ", passLimitMax=" + this.getPassLimitMax() + ", createdVotes=" + this.getCreatedVotes() + ")";
    }
}
