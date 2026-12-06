package com.shy.db.spi.activity;

/**
 * 活动赛事桌次用户投影 BO —— 供 signup 域经 {@link ActivityRaceRoundReadSpi} 读取赛事桌次（替代 XhyActivityRoundTableUser 实体）。
 */
public class ActivityRoundTableUserBo {
    /**
     * 用户 ID
     */
    private Long userId;
    /**
     * 桌次内序号
     */
    private Integer userNo;

    public ActivityRoundTableUserBo() {
    }

    /**
     * 用户 ID
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 桌次内序号
     */
    public Integer getUserNo() {
        return this.userNo;
    }

    /**
     * 用户 ID
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 桌次内序号
     */
    public void setUserNo(final Integer userNo) {
        this.userNo = userNo;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityRoundTableUserBo)) return false;
        final ActivityRoundTableUserBo other = (ActivityRoundTableUserBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$userNo = this.getUserNo();
        final Object other$userNo = other.getUserNo();
        if (this$userNo == null ? other$userNo != null : !this$userNo.equals(other$userNo)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityRoundTableUserBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $userNo = this.getUserNo();
        result = result * PRIME + ($userNo == null ? 43 : $userNo.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityRoundTableUserBo(userId=" + this.getUserId() + ", userNo=" + this.getUserNo() + ")";
    }
}
