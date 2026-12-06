package com.shy.db.vo;

import java.util.Date;

public class StatVoteVo {
    private Long voteId;
    /**
     * 应该表决人数
     */
    private Integer totalCount = 0;
    /**
     * 实际表决人数
     */
    private Integer realCount = 0;
    /**
     * 通过票数
     */
    private Integer passCount;
    /**
     * 反对票数
     */
    private Integer rejectCount;
    /**
     * 弃权票数
     */
    private Integer dropCount;
    /**
     * 通过票增量
     */
    private Integer passTicketIncr;
    /**
     * 反对票增量
     */
    private Integer rejectTicketIncr;
    /**
     * 弃权票增量
     */
    private Integer dropTicketIncr;
    private Date createTime;

    public StatVoteVo() {
    }

    public Long getVoteId() {
        return this.voteId;
    }

    /**
     * 应该表决人数
     */
    public Integer getTotalCount() {
        return this.totalCount;
    }

    /**
     * 实际表决人数
     */
    public Integer getRealCount() {
        return this.realCount;
    }

    /**
     * 通过票数
     */
    public Integer getPassCount() {
        return this.passCount;
    }

    /**
     * 反对票数
     */
    public Integer getRejectCount() {
        return this.rejectCount;
    }

    /**
     * 弃权票数
     */
    public Integer getDropCount() {
        return this.dropCount;
    }

    /**
     * 通过票增量
     */
    public Integer getPassTicketIncr() {
        return this.passTicketIncr;
    }

    /**
     * 反对票增量
     */
    public Integer getRejectTicketIncr() {
        return this.rejectTicketIncr;
    }

    /**
     * 弃权票增量
     */
    public Integer getDropTicketIncr() {
        return this.dropTicketIncr;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public void setVoteId(final Long voteId) {
        this.voteId = voteId;
    }

    /**
     * 应该表决人数
     */
    public void setTotalCount(final Integer totalCount) {
        this.totalCount = totalCount;
    }

    /**
     * 实际表决人数
     */
    public void setRealCount(final Integer realCount) {
        this.realCount = realCount;
    }

    /**
     * 通过票数
     */
    public void setPassCount(final Integer passCount) {
        this.passCount = passCount;
    }

    /**
     * 反对票数
     */
    public void setRejectCount(final Integer rejectCount) {
        this.rejectCount = rejectCount;
    }

    /**
     * 弃权票数
     */
    public void setDropCount(final Integer dropCount) {
        this.dropCount = dropCount;
    }

    /**
     * 通过票增量
     */
    public void setPassTicketIncr(final Integer passTicketIncr) {
        this.passTicketIncr = passTicketIncr;
    }

    /**
     * 反对票增量
     */
    public void setRejectTicketIncr(final Integer rejectTicketIncr) {
        this.rejectTicketIncr = rejectTicketIncr;
    }

    /**
     * 弃权票增量
     */
    public void setDropTicketIncr(final Integer dropTicketIncr) {
        this.dropTicketIncr = dropTicketIncr;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof StatVoteVo)) return false;
        final StatVoteVo other = (StatVoteVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$voteId = this.getVoteId();
        final Object other$voteId = other.getVoteId();
        if (this$voteId == null ? other$voteId != null : !this$voteId.equals(other$voteId)) return false;
        final Object this$totalCount = this.getTotalCount();
        final Object other$totalCount = other.getTotalCount();
        if (this$totalCount == null ? other$totalCount != null : !this$totalCount.equals(other$totalCount)) return false;
        final Object this$realCount = this.getRealCount();
        final Object other$realCount = other.getRealCount();
        if (this$realCount == null ? other$realCount != null : !this$realCount.equals(other$realCount)) return false;
        final Object this$passCount = this.getPassCount();
        final Object other$passCount = other.getPassCount();
        if (this$passCount == null ? other$passCount != null : !this$passCount.equals(other$passCount)) return false;
        final Object this$rejectCount = this.getRejectCount();
        final Object other$rejectCount = other.getRejectCount();
        if (this$rejectCount == null ? other$rejectCount != null : !this$rejectCount.equals(other$rejectCount)) return false;
        final Object this$dropCount = this.getDropCount();
        final Object other$dropCount = other.getDropCount();
        if (this$dropCount == null ? other$dropCount != null : !this$dropCount.equals(other$dropCount)) return false;
        final Object this$passTicketIncr = this.getPassTicketIncr();
        final Object other$passTicketIncr = other.getPassTicketIncr();
        if (this$passTicketIncr == null ? other$passTicketIncr != null : !this$passTicketIncr.equals(other$passTicketIncr)) return false;
        final Object this$rejectTicketIncr = this.getRejectTicketIncr();
        final Object other$rejectTicketIncr = other.getRejectTicketIncr();
        if (this$rejectTicketIncr == null ? other$rejectTicketIncr != null : !this$rejectTicketIncr.equals(other$rejectTicketIncr)) return false;
        final Object this$dropTicketIncr = this.getDropTicketIncr();
        final Object other$dropTicketIncr = other.getDropTicketIncr();
        if (this$dropTicketIncr == null ? other$dropTicketIncr != null : !this$dropTicketIncr.equals(other$dropTicketIncr)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof StatVoteVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $voteId = this.getVoteId();
        result = result * PRIME + ($voteId == null ? 43 : $voteId.hashCode());
        final Object $totalCount = this.getTotalCount();
        result = result * PRIME + ($totalCount == null ? 43 : $totalCount.hashCode());
        final Object $realCount = this.getRealCount();
        result = result * PRIME + ($realCount == null ? 43 : $realCount.hashCode());
        final Object $passCount = this.getPassCount();
        result = result * PRIME + ($passCount == null ? 43 : $passCount.hashCode());
        final Object $rejectCount = this.getRejectCount();
        result = result * PRIME + ($rejectCount == null ? 43 : $rejectCount.hashCode());
        final Object $dropCount = this.getDropCount();
        result = result * PRIME + ($dropCount == null ? 43 : $dropCount.hashCode());
        final Object $passTicketIncr = this.getPassTicketIncr();
        result = result * PRIME + ($passTicketIncr == null ? 43 : $passTicketIncr.hashCode());
        final Object $rejectTicketIncr = this.getRejectTicketIncr();
        result = result * PRIME + ($rejectTicketIncr == null ? 43 : $rejectTicketIncr.hashCode());
        final Object $dropTicketIncr = this.getDropTicketIncr();
        result = result * PRIME + ($dropTicketIncr == null ? 43 : $dropTicketIncr.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "StatVoteVo(voteId=" + this.getVoteId() + ", totalCount=" + this.getTotalCount() + ", realCount=" + this.getRealCount() + ", passCount=" + this.getPassCount() + ", rejectCount=" + this.getRejectCount() + ", dropCount=" + this.getDropCount() + ", passTicketIncr=" + this.getPassTicketIncr() + ", rejectTicketIncr=" + this.getRejectTicketIncr() + ", dropTicketIncr=" + this.getDropTicketIncr() + ", createTime=" + this.getCreateTime() + ")";
    }
}
