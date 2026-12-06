package com.declare.entity.dto;

import javax.validation.constraints.NotNull;
import java.util.Date;

public class FinalVoteLaunchDto {
    @NotNull
    private Integer shId;
    @NotNull
    private Long declareId;
    @NotNull
    private Long processNodeId;
    @NotNull
    private Long orgId;
    private Date startTime;
    /**
     * 投票截止日期
     */
    @NotNull
    private Date endTime;
    private Boolean handSigned;
    /**
     * 是否禁止弃权（仅允许赞成/反对）
     */
    private Boolean noAbstain;
    /**
     * 是否填写表决意见（开启后选择反对须填写意见）
     */
    private Boolean needVoteNote;
    /**
     * 最少赞成数：仅等额表决透传给表决分组；null=不限制
     */
    private Integer passLimitMin;
    /**
     * 最多赞成数：仅等额表决透传给表决分组；null=不限制
     */
    private Integer passLimitMax;
    /**
     * 若为 true：先作废当前议事表决分组及票数再重新发起
     */
    private boolean relaunch;
    /**
     * 投票名称（自定义 groupName，不传则自动生成）
     */
    private String groupName;
    /**
     * 与终评列表同源的筛选，用于决定要生成哪些表决事项。
     */
    private RecordSearchDto recordQuery;

    public FinalVoteLaunchDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getDeclareId() {
        return this.declareId;
    }

    public Long getProcessNodeId() {
        return this.processNodeId;
    }

    public Long getOrgId() {
        return this.orgId;
    }

    public Date getStartTime() {
        return this.startTime;
    }

    /**
     * 投票截止日期
     */
    public Date getEndTime() {
        return this.endTime;
    }

    public Boolean getHandSigned() {
        return this.handSigned;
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
     * 最少赞成数：仅等额表决透传给表决分组；null=不限制
     */
    public Integer getPassLimitMin() {
        return this.passLimitMin;
    }

    /**
     * 最多赞成数：仅等额表决透传给表决分组；null=不限制
     */
    public Integer getPassLimitMax() {
        return this.passLimitMax;
    }

    /**
     * 若为 true：先作废当前议事表决分组及票数再重新发起
     */
    public boolean isRelaunch() {
        return this.relaunch;
    }

    /**
     * 投票名称（自定义 groupName，不传则自动生成）
     */
    public String getGroupName() {
        return this.groupName;
    }

    /**
     * 与终评列表同源的筛选，用于决定要生成哪些表决事项。
     */
    public RecordSearchDto getRecordQuery() {
        return this.recordQuery;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setDeclareId(final Long declareId) {
        this.declareId = declareId;
    }

    public void setProcessNodeId(final Long processNodeId) {
        this.processNodeId = processNodeId;
    }

    public void setOrgId(final Long orgId) {
        this.orgId = orgId;
    }

    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    /**
     * 投票截止日期
     */
    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    public void setHandSigned(final Boolean handSigned) {
        this.handSigned = handSigned;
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
     * 最少赞成数：仅等额表决透传给表决分组；null=不限制
     */
    public void setPassLimitMin(final Integer passLimitMin) {
        this.passLimitMin = passLimitMin;
    }

    /**
     * 最多赞成数：仅等额表决透传给表决分组；null=不限制
     */
    public void setPassLimitMax(final Integer passLimitMax) {
        this.passLimitMax = passLimitMax;
    }

    /**
     * 若为 true：先作废当前议事表决分组及票数再重新发起
     */
    public void setRelaunch(final boolean relaunch) {
        this.relaunch = relaunch;
    }

    /**
     * 投票名称（自定义 groupName，不传则自动生成）
     */
    public void setGroupName(final String groupName) {
        this.groupName = groupName;
    }

    /**
     * 与终评列表同源的筛选，用于决定要生成哪些表决事项。
     */
    public void setRecordQuery(final RecordSearchDto recordQuery) {
        this.recordQuery = recordQuery;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FinalVoteLaunchDto)) return false;
        final FinalVoteLaunchDto other = (FinalVoteLaunchDto) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.isRelaunch() != other.isRelaunch()) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$declareId = this.getDeclareId();
        final Object other$declareId = other.getDeclareId();
        if (this$declareId == null ? other$declareId != null : !this$declareId.equals(other$declareId)) return false;
        final Object this$processNodeId = this.getProcessNodeId();
        final Object other$processNodeId = other.getProcessNodeId();
        if (this$processNodeId == null ? other$processNodeId != null : !this$processNodeId.equals(other$processNodeId)) return false;
        final Object this$orgId = this.getOrgId();
        final Object other$orgId = other.getOrgId();
        if (this$orgId == null ? other$orgId != null : !this$orgId.equals(other$orgId)) return false;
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
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$groupName = this.getGroupName();
        final Object other$groupName = other.getGroupName();
        if (this$groupName == null ? other$groupName != null : !this$groupName.equals(other$groupName)) return false;
        final Object this$recordQuery = this.getRecordQuery();
        final Object other$recordQuery = other.getRecordQuery();
        if (this$recordQuery == null ? other$recordQuery != null : !this$recordQuery.equals(other$recordQuery)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FinalVoteLaunchDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + (this.isRelaunch() ? 79 : 97);
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $declareId = this.getDeclareId();
        result = result * PRIME + ($declareId == null ? 43 : $declareId.hashCode());
        final Object $processNodeId = this.getProcessNodeId();
        result = result * PRIME + ($processNodeId == null ? 43 : $processNodeId.hashCode());
        final Object $orgId = this.getOrgId();
        result = result * PRIME + ($orgId == null ? 43 : $orgId.hashCode());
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
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $groupName = this.getGroupName();
        result = result * PRIME + ($groupName == null ? 43 : $groupName.hashCode());
        final Object $recordQuery = this.getRecordQuery();
        result = result * PRIME + ($recordQuery == null ? 43 : $recordQuery.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FinalVoteLaunchDto(shId=" + this.getShId() + ", declareId=" + this.getDeclareId() + ", processNodeId=" + this.getProcessNodeId() + ", orgId=" + this.getOrgId() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", handSigned=" + this.getHandSigned() + ", noAbstain=" + this.getNoAbstain() + ", needVoteNote=" + this.getNeedVoteNote() + ", passLimitMin=" + this.getPassLimitMin() + ", passLimitMax=" + this.getPassLimitMax() + ", relaunch=" + this.isRelaunch() + ", groupName=" + this.getGroupName() + ", recordQuery=" + this.getRecordQuery() + ")";
    }
}
