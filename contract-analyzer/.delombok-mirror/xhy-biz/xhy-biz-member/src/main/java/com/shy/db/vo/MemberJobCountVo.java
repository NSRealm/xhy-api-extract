package com.shy.db.vo;

/**
 * 会员等级人数统计项：会员列表左侧等级栏的人数徽标。
 */
public class MemberJobCountVo {
    /**
     * 会员等级 id（xhy_member.job_id）
     */
    private Integer jobId;
    /**
     * 该等级在当前筛选条件下的会员数
     */
    private Integer memberCount;

    public MemberJobCountVo() {
    }

    /**
     * 会员等级 id（xhy_member.job_id）
     */
    public Integer getJobId() {
        return this.jobId;
    }

    /**
     * 该等级在当前筛选条件下的会员数
     */
    public Integer getMemberCount() {
        return this.memberCount;
    }

    /**
     * 会员等级 id（xhy_member.job_id）
     */
    public void setJobId(final Integer jobId) {
        this.jobId = jobId;
    }

    /**
     * 该等级在当前筛选条件下的会员数
     */
    public void setMemberCount(final Integer memberCount) {
        this.memberCount = memberCount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberJobCountVo)) return false;
        final MemberJobCountVo other = (MemberJobCountVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        final Object this$memberCount = this.getMemberCount();
        final Object other$memberCount = other.getMemberCount();
        if (this$memberCount == null ? other$memberCount != null : !this$memberCount.equals(other$memberCount)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberJobCountVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        final Object $memberCount = this.getMemberCount();
        result = result * PRIME + ($memberCount == null ? 43 : $memberCount.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberJobCountVo(jobId=" + this.getJobId() + ", memberCount=" + this.getMemberCount() + ")";
    }
}
