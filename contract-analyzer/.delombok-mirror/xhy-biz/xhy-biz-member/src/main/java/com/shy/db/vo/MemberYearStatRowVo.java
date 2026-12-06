package com.shy.db.vo;

import java.io.Serializable;

/**
 * 年度会员快照行（open/ai/stat/memberYearStat 的 rows 元素）。
 * <p>
 * 数据源 `zp_stat_member_fee`（年末快照，后台每年 12/31 固化；当年度/缺数据年份复用既有 `statYear` 实时算、**不落库**）。
 * 它是 agent 无法自行推算的数据，故单独保留接口。
 */
public class MemberYearStatRowVo implements Serializable {
    /**
     * 统计年度
     */
    private Integer statYear;
    /**
     * 会员等级（职务）id
     */
    private Integer jobId;
    /**
     * 会员等级名称
     */
    private String jobName;
    /**
     * 该年度该等级的会员数（截至该年末累计入会口径，沿用既有实现）
     */
    private Integer memberNum;
    private static final long serialVersionUID = 1L;

    public MemberYearStatRowVo() {
    }

    /**
     * 统计年度
     */
    public Integer getStatYear() {
        return this.statYear;
    }

    /**
     * 会员等级（职务）id
     */
    public Integer getJobId() {
        return this.jobId;
    }

    /**
     * 会员等级名称
     */
    public String getJobName() {
        return this.jobName;
    }

    /**
     * 该年度该等级的会员数（截至该年末累计入会口径，沿用既有实现）
     */
    public Integer getMemberNum() {
        return this.memberNum;
    }

    /**
     * 统计年度
     */
    public void setStatYear(final Integer statYear) {
        this.statYear = statYear;
    }

    /**
     * 会员等级（职务）id
     */
    public void setJobId(final Integer jobId) {
        this.jobId = jobId;
    }

    /**
     * 会员等级名称
     */
    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    /**
     * 该年度该等级的会员数（截至该年末累计入会口径，沿用既有实现）
     */
    public void setMemberNum(final Integer memberNum) {
        this.memberNum = memberNum;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberYearStatRowVo)) return false;
        final MemberYearStatRowVo other = (MemberYearStatRowVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$statYear = this.getStatYear();
        final Object other$statYear = other.getStatYear();
        if (this$statYear == null ? other$statYear != null : !this$statYear.equals(other$statYear)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        final Object this$memberNum = this.getMemberNum();
        final Object other$memberNum = other.getMemberNum();
        if (this$memberNum == null ? other$memberNum != null : !this$memberNum.equals(other$memberNum)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberYearStatRowVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $statYear = this.getStatYear();
        result = result * PRIME + ($statYear == null ? 43 : $statYear.hashCode());
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        final Object $memberNum = this.getMemberNum();
        result = result * PRIME + ($memberNum == null ? 43 : $memberNum.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberYearStatRowVo(statYear=" + this.getStatYear() + ", jobId=" + this.getJobId() + ", jobName=" + this.getJobName() + ", memberNum=" + this.getMemberNum() + ")";
    }
}
