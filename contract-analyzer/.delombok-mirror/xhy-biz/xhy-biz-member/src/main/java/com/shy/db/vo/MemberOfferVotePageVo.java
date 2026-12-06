package com.shy.db.vo;

import java.util.Date;

/**
 * 任职投票评选列表行。
 */
public class MemberOfferVotePageVo {
    /**
     * 关联记录id（xhy_member_offer_vote.id）
     */
    private Long voteId;
    /**
     * 通用表决分组id
     */
    private Long groupId;
    private String groupName;
    /**
     * 发起时机构当前届数，未配置当前届时为空
     */
    private Integer sessionNum;
    private Date createTime;
    private Date endTime;
    /**
     * 表决事项数（即候选人数量）
     */
    private Integer itemCount;

    public MemberOfferVotePageVo() {
    }

    /**
     * 关联记录id（xhy_member_offer_vote.id）
     */
    public Long getVoteId() {
        return this.voteId;
    }

    /**
     * 通用表决分组id
     */
    public Long getGroupId() {
        return this.groupId;
    }

    public String getGroupName() {
        return this.groupName;
    }

    /**
     * 发起时机构当前届数，未配置当前届时为空
     */
    public Integer getSessionNum() {
        return this.sessionNum;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    /**
     * 表决事项数（即候选人数量）
     */
    public Integer getItemCount() {
        return this.itemCount;
    }

    /**
     * 关联记录id（xhy_member_offer_vote.id）
     */
    public void setVoteId(final Long voteId) {
        this.voteId = voteId;
    }

    /**
     * 通用表决分组id
     */
    public void setGroupId(final Long groupId) {
        this.groupId = groupId;
    }

    public void setGroupName(final String groupName) {
        this.groupName = groupName;
    }

    /**
     * 发起时机构当前届数，未配置当前届时为空
     */
    public void setSessionNum(final Integer sessionNum) {
        this.sessionNum = sessionNum;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    /**
     * 表决事项数（即候选人数量）
     */
    public void setItemCount(final Integer itemCount) {
        this.itemCount = itemCount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberOfferVotePageVo)) return false;
        final MemberOfferVotePageVo other = (MemberOfferVotePageVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$voteId = this.getVoteId();
        final Object other$voteId = other.getVoteId();
        if (this$voteId == null ? other$voteId != null : !this$voteId.equals(other$voteId)) return false;
        final Object this$groupId = this.getGroupId();
        final Object other$groupId = other.getGroupId();
        if (this$groupId == null ? other$groupId != null : !this$groupId.equals(other$groupId)) return false;
        final Object this$sessionNum = this.getSessionNum();
        final Object other$sessionNum = other.getSessionNum();
        if (this$sessionNum == null ? other$sessionNum != null : !this$sessionNum.equals(other$sessionNum)) return false;
        final Object this$itemCount = this.getItemCount();
        final Object other$itemCount = other.getItemCount();
        if (this$itemCount == null ? other$itemCount != null : !this$itemCount.equals(other$itemCount)) return false;
        final Object this$groupName = this.getGroupName();
        final Object other$groupName = other.getGroupName();
        if (this$groupName == null ? other$groupName != null : !this$groupName.equals(other$groupName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberOfferVotePageVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $voteId = this.getVoteId();
        result = result * PRIME + ($voteId == null ? 43 : $voteId.hashCode());
        final Object $groupId = this.getGroupId();
        result = result * PRIME + ($groupId == null ? 43 : $groupId.hashCode());
        final Object $sessionNum = this.getSessionNum();
        result = result * PRIME + ($sessionNum == null ? 43 : $sessionNum.hashCode());
        final Object $itemCount = this.getItemCount();
        result = result * PRIME + ($itemCount == null ? 43 : $itemCount.hashCode());
        final Object $groupName = this.getGroupName();
        result = result * PRIME + ($groupName == null ? 43 : $groupName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberOfferVotePageVo(voteId=" + this.getVoteId() + ", groupId=" + this.getGroupId() + ", groupName=" + this.getGroupName() + ", sessionNum=" + this.getSessionNum() + ", createTime=" + this.getCreateTime() + ", endTime=" + this.getEndTime() + ", itemCount=" + this.getItemCount() + ")";
    }
}
