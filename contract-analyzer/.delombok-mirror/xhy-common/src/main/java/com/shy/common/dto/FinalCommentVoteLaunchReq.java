package com.shy.common.dto;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

public class FinalCommentVoteLaunchReq implements Serializable {
    private Long voteGroupId;
    private Integer shId;
    /**
     * 历史兼容字段：项目申报终评投票中实际存放用户组/专家组 id。
     * 新逻辑应优先读取 userGroupId。
     */
    private Integer orgId;
    private Long userGroupId;
    private Date startTime;
    private Date endTime;
    private Boolean handSigned;
    private Boolean relaunch;
    private String groupName;
    /**
     * 是否禁止弃权（仅允许赞成/反对）
     */
    private Boolean noAbstain;
    /**
     * 是否填写表决意见（开启后选择反对须填写意见）
     */
    private Boolean needVoteNote;
    /**
     * 最少赞成数：投票人在本分组累计赞成条数的下限；null=不限制（仅等额表决透传）
     */
    private Integer passLimitMin;
    /**
     * 最多赞成数：投票人在本分组累计赞成条数的上限；null=不限制（仅等额表决透传）
     */
    private Integer passLimitMax;
    private List<FinalCommentVoteRecordDto> records;
    /**
     * 直接指定投票人用户ID列表（会审节点使用，无需通过用户组查找）。
     * 当此字段非空时，优先使用，不再依赖 userGroupId 查找投票人。
     */
    private List<Long> voterUserIds;
    private static final long serialVersionUID = 1L;

    public FinalCommentVoteLaunchReq() {
    }

    public Long getVoteGroupId() {
        return this.voteGroupId;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 历史兼容字段：项目申报终评投票中实际存放用户组/专家组 id。
     * 新逻辑应优先读取 userGroupId。
     */
    public Integer getOrgId() {
        return this.orgId;
    }

    public Long getUserGroupId() {
        return this.userGroupId;
    }

    public Date getStartTime() {
        return this.startTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    public Boolean getHandSigned() {
        return this.handSigned;
    }

    public Boolean getRelaunch() {
        return this.relaunch;
    }

    public String getGroupName() {
        return this.groupName;
    }

    /**
     * 是否禁止弃权（仅允许赞成/反对）
     */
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
     * 最少赞成数：投票人在本分组累计赞成条数的下限；null=不限制（仅等额表决透传）
     */
    public Integer getPassLimitMin() {
        return this.passLimitMin;
    }

    /**
     * 最多赞成数：投票人在本分组累计赞成条数的上限；null=不限制（仅等额表决透传）
     */
    public Integer getPassLimitMax() {
        return this.passLimitMax;
    }

    public List<FinalCommentVoteRecordDto> getRecords() {
        return this.records;
    }

    /**
     * 直接指定投票人用户ID列表（会审节点使用，无需通过用户组查找）。
     * 当此字段非空时，优先使用，不再依赖 userGroupId 查找投票人。
     */
    public List<Long> getVoterUserIds() {
        return this.voterUserIds;
    }

    public void setVoteGroupId(final Long voteGroupId) {
        this.voteGroupId = voteGroupId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 历史兼容字段：项目申报终评投票中实际存放用户组/专家组 id。
     * 新逻辑应优先读取 userGroupId。
     */
    public void setOrgId(final Integer orgId) {
        this.orgId = orgId;
    }

    public void setUserGroupId(final Long userGroupId) {
        this.userGroupId = userGroupId;
    }

    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    public void setHandSigned(final Boolean handSigned) {
        this.handSigned = handSigned;
    }

    public void setRelaunch(final Boolean relaunch) {
        this.relaunch = relaunch;
    }

    public void setGroupName(final String groupName) {
        this.groupName = groupName;
    }

    /**
     * 是否禁止弃权（仅允许赞成/反对）
     */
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
     * 最少赞成数：投票人在本分组累计赞成条数的下限；null=不限制（仅等额表决透传）
     */
    public void setPassLimitMin(final Integer passLimitMin) {
        this.passLimitMin = passLimitMin;
    }

    /**
     * 最多赞成数：投票人在本分组累计赞成条数的上限；null=不限制（仅等额表决透传）
     */
    public void setPassLimitMax(final Integer passLimitMax) {
        this.passLimitMax = passLimitMax;
    }

    public void setRecords(final List<FinalCommentVoteRecordDto> records) {
        this.records = records;
    }

    /**
     * 直接指定投票人用户ID列表（会审节点使用，无需通过用户组查找）。
     * 当此字段非空时，优先使用，不再依赖 userGroupId 查找投票人。
     */
    public void setVoterUserIds(final List<Long> voterUserIds) {
        this.voterUserIds = voterUserIds;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FinalCommentVoteLaunchReq)) return false;
        final FinalCommentVoteLaunchReq other = (FinalCommentVoteLaunchReq) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$voteGroupId = this.getVoteGroupId();
        final Object other$voteGroupId = other.getVoteGroupId();
        if (this$voteGroupId == null ? other$voteGroupId != null : !this$voteGroupId.equals(other$voteGroupId)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$orgId = this.getOrgId();
        final Object other$orgId = other.getOrgId();
        if (this$orgId == null ? other$orgId != null : !this$orgId.equals(other$orgId)) return false;
        final Object this$userGroupId = this.getUserGroupId();
        final Object other$userGroupId = other.getUserGroupId();
        if (this$userGroupId == null ? other$userGroupId != null : !this$userGroupId.equals(other$userGroupId)) return false;
        final Object this$handSigned = this.getHandSigned();
        final Object other$handSigned = other.getHandSigned();
        if (this$handSigned == null ? other$handSigned != null : !this$handSigned.equals(other$handSigned)) return false;
        final Object this$relaunch = this.getRelaunch();
        final Object other$relaunch = other.getRelaunch();
        if (this$relaunch == null ? other$relaunch != null : !this$relaunch.equals(other$relaunch)) return false;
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
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$groupName = this.getGroupName();
        final Object other$groupName = other.getGroupName();
        if (this$groupName == null ? other$groupName != null : !this$groupName.equals(other$groupName)) return false;
        final Object this$records = this.getRecords();
        final Object other$records = other.getRecords();
        if (this$records == null ? other$records != null : !this$records.equals(other$records)) return false;
        final Object this$voterUserIds = this.getVoterUserIds();
        final Object other$voterUserIds = other.getVoterUserIds();
        if (this$voterUserIds == null ? other$voterUserIds != null : !this$voterUserIds.equals(other$voterUserIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FinalCommentVoteLaunchReq;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $voteGroupId = this.getVoteGroupId();
        result = result * PRIME + ($voteGroupId == null ? 43 : $voteGroupId.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $orgId = this.getOrgId();
        result = result * PRIME + ($orgId == null ? 43 : $orgId.hashCode());
        final Object $userGroupId = this.getUserGroupId();
        result = result * PRIME + ($userGroupId == null ? 43 : $userGroupId.hashCode());
        final Object $handSigned = this.getHandSigned();
        result = result * PRIME + ($handSigned == null ? 43 : $handSigned.hashCode());
        final Object $relaunch = this.getRelaunch();
        result = result * PRIME + ($relaunch == null ? 43 : $relaunch.hashCode());
        final Object $noAbstain = this.getNoAbstain();
        result = result * PRIME + ($noAbstain == null ? 43 : $noAbstain.hashCode());
        final Object $needVoteNote = this.getNeedVoteNote();
        result = result * PRIME + ($needVoteNote == null ? 43 : $needVoteNote.hashCode());
        final Object $passLimitMin = this.getPassLimitMin();
        result = result * PRIME + ($passLimitMin == null ? 43 : $passLimitMin.hashCode());
        final Object $passLimitMax = this.getPassLimitMax();
        result = result * PRIME + ($passLimitMax == null ? 43 : $passLimitMax.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $groupName = this.getGroupName();
        result = result * PRIME + ($groupName == null ? 43 : $groupName.hashCode());
        final Object $records = this.getRecords();
        result = result * PRIME + ($records == null ? 43 : $records.hashCode());
        final Object $voterUserIds = this.getVoterUserIds();
        result = result * PRIME + ($voterUserIds == null ? 43 : $voterUserIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FinalCommentVoteLaunchReq(voteGroupId=" + this.getVoteGroupId() + ", shId=" + this.getShId() + ", orgId=" + this.getOrgId() + ", userGroupId=" + this.getUserGroupId() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", handSigned=" + this.getHandSigned() + ", relaunch=" + this.getRelaunch() + ", groupName=" + this.getGroupName() + ", noAbstain=" + this.getNoAbstain() + ", needVoteNote=" + this.getNeedVoteNote() + ", passLimitMin=" + this.getPassLimitMin() + ", passLimitMax=" + this.getPassLimitMax() + ", records=" + this.getRecords() + ", voterUserIds=" + this.getVoterUserIds() + ")";
    }
}
