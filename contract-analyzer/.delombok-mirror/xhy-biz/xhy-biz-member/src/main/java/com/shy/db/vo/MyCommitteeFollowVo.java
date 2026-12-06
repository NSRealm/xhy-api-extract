package com.shy.db.vo;

/**
 * 当前会籍已关注的一个专委会。停用、已删除的机构也返回，方便会员自己取关。
 */
public class MyCommitteeFollowVo {
    private Integer branchId;
    private String branchName;
    private String branchLogo;
    /**
     * yyyy-MM-dd
     */
    private String followTime;
    /**
     * upline = 0
     */
    private boolean stopped;
    /**
     * 机构已删除，或机构行不存在
     */
    private boolean removed;

    public MyCommitteeFollowVo() {
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public String getBranchName() {
        return this.branchName;
    }

    public String getBranchLogo() {
        return this.branchLogo;
    }

    /**
     * yyyy-MM-dd
     */
    public String getFollowTime() {
        return this.followTime;
    }

    /**
     * upline = 0
     */
    public boolean isStopped() {
        return this.stopped;
    }

    /**
     * 机构已删除，或机构行不存在
     */
    public boolean isRemoved() {
        return this.removed;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setBranchName(final String branchName) {
        this.branchName = branchName;
    }

    public void setBranchLogo(final String branchLogo) {
        this.branchLogo = branchLogo;
    }

    /**
     * yyyy-MM-dd
     */
    public void setFollowTime(final String followTime) {
        this.followTime = followTime;
    }

    /**
     * upline = 0
     */
    public void setStopped(final boolean stopped) {
        this.stopped = stopped;
    }

    /**
     * 机构已删除，或机构行不存在
     */
    public void setRemoved(final boolean removed) {
        this.removed = removed;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MyCommitteeFollowVo)) return false;
        final MyCommitteeFollowVo other = (MyCommitteeFollowVo) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.isStopped() != other.isStopped()) return false;
        if (this.isRemoved() != other.isRemoved()) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$branchName = this.getBranchName();
        final Object other$branchName = other.getBranchName();
        if (this$branchName == null ? other$branchName != null : !this$branchName.equals(other$branchName)) return false;
        final Object this$branchLogo = this.getBranchLogo();
        final Object other$branchLogo = other.getBranchLogo();
        if (this$branchLogo == null ? other$branchLogo != null : !this$branchLogo.equals(other$branchLogo)) return false;
        final Object this$followTime = this.getFollowTime();
        final Object other$followTime = other.getFollowTime();
        if (this$followTime == null ? other$followTime != null : !this$followTime.equals(other$followTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MyCommitteeFollowVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + (this.isStopped() ? 79 : 97);
        result = result * PRIME + (this.isRemoved() ? 79 : 97);
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $branchName = this.getBranchName();
        result = result * PRIME + ($branchName == null ? 43 : $branchName.hashCode());
        final Object $branchLogo = this.getBranchLogo();
        result = result * PRIME + ($branchLogo == null ? 43 : $branchLogo.hashCode());
        final Object $followTime = this.getFollowTime();
        result = result * PRIME + ($followTime == null ? 43 : $followTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MyCommitteeFollowVo(branchId=" + this.getBranchId() + ", branchName=" + this.getBranchName() + ", branchLogo=" + this.getBranchLogo() + ", followTime=" + this.getFollowTime() + ", stopped=" + this.isStopped() + ", removed=" + this.isRemoved() + ")";
    }
}
