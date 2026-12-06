package com.shy.db.spi.vote;

import java.util.Date;
import java.util.List;

/**
 * 业务侧发起通用表决分组的入参（目前供任职候选人投票使用）。
 */
public class VoteGroupCreateBo {
    private Integer shId;
    private String groupName;
    /**
     * 表决样式 1 单个表决 2 批量表决
     */
    private Integer voteStyle;
    private Boolean handSigned;
    /**
     * 是否禁止弃权
     */
    private Boolean noAbstain;
    /**
     * 是否填写表决意见（反对时必填）
     */
    private Boolean needVoteNote;
    /**
     * 最少赞成数：投票人在本分组累计赞成条数的下限；null=不限制
     */
    private Integer passLimitMin;
    /**
     * 最多赞成数：投票人在本分组累计赞成条数的上限；null=不限制
     */
    private Integer passLimitMax;
    /**
     * 是否外部功能发起（true 时不出现在「议事表决」分组列表）
     */
    private Boolean outside;
    private Date startTime;
    private Date endTime;
    private List<VoteItemCreateBo> items;

    public VoteGroupCreateBo() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getGroupName() {
        return this.groupName;
    }

    /**
     * 表决样式 1 单个表决 2 批量表决
     */
    public Integer getVoteStyle() {
        return this.voteStyle;
    }

    public Boolean getHandSigned() {
        return this.handSigned;
    }

    /**
     * 是否禁止弃权
     */
    public Boolean getNoAbstain() {
        return this.noAbstain;
    }

    /**
     * 是否填写表决意见（反对时必填）
     */
    public Boolean getNeedVoteNote() {
        return this.needVoteNote;
    }

    /**
     * 最少赞成数：投票人在本分组累计赞成条数的下限；null=不限制
     */
    public Integer getPassLimitMin() {
        return this.passLimitMin;
    }

    /**
     * 最多赞成数：投票人在本分组累计赞成条数的上限；null=不限制
     */
    public Integer getPassLimitMax() {
        return this.passLimitMax;
    }

    /**
     * 是否外部功能发起（true 时不出现在「议事表决」分组列表）
     */
    public Boolean getOutside() {
        return this.outside;
    }

    public Date getStartTime() {
        return this.startTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    public List<VoteItemCreateBo> getItems() {
        return this.items;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setGroupName(final String groupName) {
        this.groupName = groupName;
    }

    /**
     * 表决样式 1 单个表决 2 批量表决
     */
    public void setVoteStyle(final Integer voteStyle) {
        this.voteStyle = voteStyle;
    }

    public void setHandSigned(final Boolean handSigned) {
        this.handSigned = handSigned;
    }

    /**
     * 是否禁止弃权
     */
    public void setNoAbstain(final Boolean noAbstain) {
        this.noAbstain = noAbstain;
    }

    /**
     * 是否填写表决意见（反对时必填）
     */
    public void setNeedVoteNote(final Boolean needVoteNote) {
        this.needVoteNote = needVoteNote;
    }

    /**
     * 最少赞成数：投票人在本分组累计赞成条数的下限；null=不限制
     */
    public void setPassLimitMin(final Integer passLimitMin) {
        this.passLimitMin = passLimitMin;
    }

    /**
     * 最多赞成数：投票人在本分组累计赞成条数的上限；null=不限制
     */
    public void setPassLimitMax(final Integer passLimitMax) {
        this.passLimitMax = passLimitMax;
    }

    /**
     * 是否外部功能发起（true 时不出现在「议事表决」分组列表）
     */
    public void setOutside(final Boolean outside) {
        this.outside = outside;
    }

    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    public void setItems(final List<VoteItemCreateBo> items) {
        this.items = items;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof VoteGroupCreateBo)) return false;
        final VoteGroupCreateBo other = (VoteGroupCreateBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$voteStyle = this.getVoteStyle();
        final Object other$voteStyle = other.getVoteStyle();
        if (this$voteStyle == null ? other$voteStyle != null : !this$voteStyle.equals(other$voteStyle)) return false;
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
        final Object this$outside = this.getOutside();
        final Object other$outside = other.getOutside();
        if (this$outside == null ? other$outside != null : !this$outside.equals(other$outside)) return false;
        final Object this$groupName = this.getGroupName();
        final Object other$groupName = other.getGroupName();
        if (this$groupName == null ? other$groupName != null : !this$groupName.equals(other$groupName)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$items = this.getItems();
        final Object other$items = other.getItems();
        if (this$items == null ? other$items != null : !this$items.equals(other$items)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof VoteGroupCreateBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $voteStyle = this.getVoteStyle();
        result = result * PRIME + ($voteStyle == null ? 43 : $voteStyle.hashCode());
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
        final Object $outside = this.getOutside();
        result = result * PRIME + ($outside == null ? 43 : $outside.hashCode());
        final Object $groupName = this.getGroupName();
        result = result * PRIME + ($groupName == null ? 43 : $groupName.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $items = this.getItems();
        result = result * PRIME + ($items == null ? 43 : $items.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "VoteGroupCreateBo(shId=" + this.getShId() + ", groupName=" + this.getGroupName() + ", voteStyle=" + this.getVoteStyle() + ", handSigned=" + this.getHandSigned() + ", noAbstain=" + this.getNoAbstain() + ", needVoteNote=" + this.getNeedVoteNote() + ", passLimitMin=" + this.getPassLimitMin() + ", passLimitMax=" + this.getPassLimitMax() + ", outside=" + this.getOutside() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", items=" + this.getItems() + ")";
    }
}
