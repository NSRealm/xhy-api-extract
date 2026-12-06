package com.shy.db.vo;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 自然年往年会费页：本届历史年份已缴/处理中/未缴及 1 年金额。
 */
public class MemberFeeBackPayInfoVo {
    private Integer jobId;
    private String jobName;
    private BigDecimal annualFee;
    /**
     * v2 时为 YEAR_1，否则为空
     */
    private String memberFeeOptionKey;
    private Date sessionStartTime;
    private Date sessionEndTime;
    private Integer sessionNum;
    private List<MemberFeeBackPayYearVo> years;

    public MemberFeeBackPayInfoVo() {
    }

    public Integer getJobId() {
        return this.jobId;
    }

    public String getJobName() {
        return this.jobName;
    }

    public BigDecimal getAnnualFee() {
        return this.annualFee;
    }

    /**
     * v2 时为 YEAR_1，否则为空
     */
    public String getMemberFeeOptionKey() {
        return this.memberFeeOptionKey;
    }

    public Date getSessionStartTime() {
        return this.sessionStartTime;
    }

    public Date getSessionEndTime() {
        return this.sessionEndTime;
    }

    public Integer getSessionNum() {
        return this.sessionNum;
    }

    public List<MemberFeeBackPayYearVo> getYears() {
        return this.years;
    }

    public void setJobId(final Integer jobId) {
        this.jobId = jobId;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setAnnualFee(final BigDecimal annualFee) {
        this.annualFee = annualFee;
    }

    /**
     * v2 时为 YEAR_1，否则为空
     */
    public void setMemberFeeOptionKey(final String memberFeeOptionKey) {
        this.memberFeeOptionKey = memberFeeOptionKey;
    }

    public void setSessionStartTime(final Date sessionStartTime) {
        this.sessionStartTime = sessionStartTime;
    }

    public void setSessionEndTime(final Date sessionEndTime) {
        this.sessionEndTime = sessionEndTime;
    }

    public void setSessionNum(final Integer sessionNum) {
        this.sessionNum = sessionNum;
    }

    public void setYears(final List<MemberFeeBackPayYearVo> years) {
        this.years = years;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberFeeBackPayInfoVo)) return false;
        final MemberFeeBackPayInfoVo other = (MemberFeeBackPayInfoVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        final Object this$sessionNum = this.getSessionNum();
        final Object other$sessionNum = other.getSessionNum();
        if (this$sessionNum == null ? other$sessionNum != null : !this$sessionNum.equals(other$sessionNum)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$annualFee = this.getAnnualFee();
        final Object other$annualFee = other.getAnnualFee();
        if (this$annualFee == null ? other$annualFee != null : !this$annualFee.equals(other$annualFee)) return false;
        final Object this$memberFeeOptionKey = this.getMemberFeeOptionKey();
        final Object other$memberFeeOptionKey = other.getMemberFeeOptionKey();
        if (this$memberFeeOptionKey == null ? other$memberFeeOptionKey != null : !this$memberFeeOptionKey.equals(other$memberFeeOptionKey)) return false;
        final Object this$sessionStartTime = this.getSessionStartTime();
        final Object other$sessionStartTime = other.getSessionStartTime();
        if (this$sessionStartTime == null ? other$sessionStartTime != null : !this$sessionStartTime.equals(other$sessionStartTime)) return false;
        final Object this$sessionEndTime = this.getSessionEndTime();
        final Object other$sessionEndTime = other.getSessionEndTime();
        if (this$sessionEndTime == null ? other$sessionEndTime != null : !this$sessionEndTime.equals(other$sessionEndTime)) return false;
        final Object this$years = this.getYears();
        final Object other$years = other.getYears();
        if (this$years == null ? other$years != null : !this$years.equals(other$years)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberFeeBackPayInfoVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        final Object $sessionNum = this.getSessionNum();
        result = result * PRIME + ($sessionNum == null ? 43 : $sessionNum.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $annualFee = this.getAnnualFee();
        result = result * PRIME + ($annualFee == null ? 43 : $annualFee.hashCode());
        final Object $memberFeeOptionKey = this.getMemberFeeOptionKey();
        result = result * PRIME + ($memberFeeOptionKey == null ? 43 : $memberFeeOptionKey.hashCode());
        final Object $sessionStartTime = this.getSessionStartTime();
        result = result * PRIME + ($sessionStartTime == null ? 43 : $sessionStartTime.hashCode());
        final Object $sessionEndTime = this.getSessionEndTime();
        result = result * PRIME + ($sessionEndTime == null ? 43 : $sessionEndTime.hashCode());
        final Object $years = this.getYears();
        result = result * PRIME + ($years == null ? 43 : $years.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberFeeBackPayInfoVo(jobId=" + this.getJobId() + ", jobName=" + this.getJobName() + ", annualFee=" + this.getAnnualFee() + ", memberFeeOptionKey=" + this.getMemberFeeOptionKey() + ", sessionStartTime=" + this.getSessionStartTime() + ", sessionEndTime=" + this.getSessionEndTime() + ", sessionNum=" + this.getSessionNum() + ", years=" + this.getYears() + ")";
    }
}
