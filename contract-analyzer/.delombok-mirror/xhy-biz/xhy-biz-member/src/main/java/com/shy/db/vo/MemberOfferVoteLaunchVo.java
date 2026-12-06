package com.shy.db.vo;

import java.util.Date;

/**
 * 发起任职投票评选的返回。
 */
public class MemberOfferVoteLaunchVo {
    /**
     * 关联记录id（xhy_member_offer_vote.id）
     */
    private Long voteId;
    /**
     * 通用表决分组id
     */
    private Long groupId;
    /**
     * 投票组小程序码；生成失败时为空
     */
    private String qrCode;
    /**
     * 表决事项数（即候选人数量）
     */
    private Integer itemCount;
    /**
     * 发起时机构当前届数，未配置当前届时为空
     */
    private Integer sessionNum;
    private Date createTime;

    public MemberOfferVoteLaunchVo() {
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

    /**
     * 投票组小程序码；生成失败时为空
     */
    public String getQrCode() {
        return this.qrCode;
    }

    /**
     * 表决事项数（即候选人数量）
     */
    public Integer getItemCount() {
        return this.itemCount;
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

    /**
     * 投票组小程序码；生成失败时为空
     */
    public void setQrCode(final String qrCode) {
        this.qrCode = qrCode;
    }

    /**
     * 表决事项数（即候选人数量）
     */
    public void setItemCount(final Integer itemCount) {
        this.itemCount = itemCount;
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

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberOfferVoteLaunchVo)) return false;
        final MemberOfferVoteLaunchVo other = (MemberOfferVoteLaunchVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$voteId = this.getVoteId();
        final Object other$voteId = other.getVoteId();
        if (this$voteId == null ? other$voteId != null : !this$voteId.equals(other$voteId)) return false;
        final Object this$groupId = this.getGroupId();
        final Object other$groupId = other.getGroupId();
        if (this$groupId == null ? other$groupId != null : !this$groupId.equals(other$groupId)) return false;
        final Object this$itemCount = this.getItemCount();
        final Object other$itemCount = other.getItemCount();
        if (this$itemCount == null ? other$itemCount != null : !this$itemCount.equals(other$itemCount)) return false;
        final Object this$sessionNum = this.getSessionNum();
        final Object other$sessionNum = other.getSessionNum();
        if (this$sessionNum == null ? other$sessionNum != null : !this$sessionNum.equals(other$sessionNum)) return false;
        final Object this$qrCode = this.getQrCode();
        final Object other$qrCode = other.getQrCode();
        if (this$qrCode == null ? other$qrCode != null : !this$qrCode.equals(other$qrCode)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberOfferVoteLaunchVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $voteId = this.getVoteId();
        result = result * PRIME + ($voteId == null ? 43 : $voteId.hashCode());
        final Object $groupId = this.getGroupId();
        result = result * PRIME + ($groupId == null ? 43 : $groupId.hashCode());
        final Object $itemCount = this.getItemCount();
        result = result * PRIME + ($itemCount == null ? 43 : $itemCount.hashCode());
        final Object $sessionNum = this.getSessionNum();
        result = result * PRIME + ($sessionNum == null ? 43 : $sessionNum.hashCode());
        final Object $qrCode = this.getQrCode();
        result = result * PRIME + ($qrCode == null ? 43 : $qrCode.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberOfferVoteLaunchVo(voteId=" + this.getVoteId() + ", groupId=" + this.getGroupId() + ", qrCode=" + this.getQrCode() + ", itemCount=" + this.getItemCount() + ", sessionNum=" + this.getSessionNum() + ", createTime=" + this.getCreateTime() + ")";
    }
}
