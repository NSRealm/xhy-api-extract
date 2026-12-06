package com.shy.db.vo;

import com.shy.common.bo.MemberFeePriceConfig;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

public class ZpMyJobMemShipList {
    private String memberName;
    private Integer memberType;
    private String jobName;
    private Integer jobId;
    private Integer jobLevel;
    private BigDecimal membershipFees;
    private BigDecimal memberFeeAnnualStandardPrice;
    private String memberFeePriceConfig;
    private Integer memberFeePricingVersion;
    private List<MemberFeePriceConfig.PriceOption> memberFeePriceOptions;
    private BigDecimal remainFee;
    private Integer remainDays;
    private Integer branchId;
    private Integer feeType;
    /**
     * 多年缴费模式的缴费年数
     */
    private Integer payYear;
    private BigDecimal customFee;
    private Date expireTime;
    private Date payedTo;
    private Integer memberModel;
    private BigDecimal realFee;

    public BigDecimal getRealFee() {
        if (realFee != null) {
            return realFee;
        }
        if (customFee != null && customFee.intValue() > -1) {
            return customFee;
        }
        return membershipFees;
    }

    public ZpMyJobMemShipList() {
    }

    public String getMemberName() {
        return this.memberName;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public String getJobName() {
        return this.jobName;
    }

    public Integer getJobId() {
        return this.jobId;
    }

    public Integer getJobLevel() {
        return this.jobLevel;
    }

    public BigDecimal getMembershipFees() {
        return this.membershipFees;
    }

    public BigDecimal getMemberFeeAnnualStandardPrice() {
        return this.memberFeeAnnualStandardPrice;
    }

    public String getMemberFeePriceConfig() {
        return this.memberFeePriceConfig;
    }

    public Integer getMemberFeePricingVersion() {
        return this.memberFeePricingVersion;
    }

    public List<MemberFeePriceConfig.PriceOption> getMemberFeePriceOptions() {
        return this.memberFeePriceOptions;
    }

    public BigDecimal getRemainFee() {
        return this.remainFee;
    }

    public Integer getRemainDays() {
        return this.remainDays;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public Integer getFeeType() {
        return this.feeType;
    }

    /**
     * 多年缴费模式的缴费年数
     */
    public Integer getPayYear() {
        return this.payYear;
    }

    public BigDecimal getCustomFee() {
        return this.customFee;
    }

    public Date getExpireTime() {
        return this.expireTime;
    }

    public Date getPayedTo() {
        return this.payedTo;
    }

    public Integer getMemberModel() {
        return this.memberModel;
    }

    public void setMemberName(final String memberName) {
        this.memberName = memberName;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setJobId(final Integer jobId) {
        this.jobId = jobId;
    }

    public void setJobLevel(final Integer jobLevel) {
        this.jobLevel = jobLevel;
    }

    public void setMembershipFees(final BigDecimal membershipFees) {
        this.membershipFees = membershipFees;
    }

    public void setMemberFeeAnnualStandardPrice(final BigDecimal memberFeeAnnualStandardPrice) {
        this.memberFeeAnnualStandardPrice = memberFeeAnnualStandardPrice;
    }

    public void setMemberFeePriceConfig(final String memberFeePriceConfig) {
        this.memberFeePriceConfig = memberFeePriceConfig;
    }

    public void setMemberFeePricingVersion(final Integer memberFeePricingVersion) {
        this.memberFeePricingVersion = memberFeePricingVersion;
    }

    public void setMemberFeePriceOptions(final List<MemberFeePriceConfig.PriceOption> memberFeePriceOptions) {
        this.memberFeePriceOptions = memberFeePriceOptions;
    }

    public void setRemainFee(final BigDecimal remainFee) {
        this.remainFee = remainFee;
    }

    public void setRemainDays(final Integer remainDays) {
        this.remainDays = remainDays;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setFeeType(final Integer feeType) {
        this.feeType = feeType;
    }

    /**
     * 多年缴费模式的缴费年数
     */
    public void setPayYear(final Integer payYear) {
        this.payYear = payYear;
    }

    public void setCustomFee(final BigDecimal customFee) {
        this.customFee = customFee;
    }

    public void setExpireTime(final Date expireTime) {
        this.expireTime = expireTime;
    }

    public void setPayedTo(final Date payedTo) {
        this.payedTo = payedTo;
    }

    public void setMemberModel(final Integer memberModel) {
        this.memberModel = memberModel;
    }

    public void setRealFee(final BigDecimal realFee) {
        this.realFee = realFee;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpMyJobMemShipList)) return false;
        final ZpMyJobMemShipList other = (ZpMyJobMemShipList) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        final Object this$jobLevel = this.getJobLevel();
        final Object other$jobLevel = other.getJobLevel();
        if (this$jobLevel == null ? other$jobLevel != null : !this$jobLevel.equals(other$jobLevel)) return false;
        final Object this$memberFeePricingVersion = this.getMemberFeePricingVersion();
        final Object other$memberFeePricingVersion = other.getMemberFeePricingVersion();
        if (this$memberFeePricingVersion == null ? other$memberFeePricingVersion != null : !this$memberFeePricingVersion.equals(other$memberFeePricingVersion)) return false;
        final Object this$remainDays = this.getRemainDays();
        final Object other$remainDays = other.getRemainDays();
        if (this$remainDays == null ? other$remainDays != null : !this$remainDays.equals(other$remainDays)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$feeType = this.getFeeType();
        final Object other$feeType = other.getFeeType();
        if (this$feeType == null ? other$feeType != null : !this$feeType.equals(other$feeType)) return false;
        final Object this$payYear = this.getPayYear();
        final Object other$payYear = other.getPayYear();
        if (this$payYear == null ? other$payYear != null : !this$payYear.equals(other$payYear)) return false;
        final Object this$memberModel = this.getMemberModel();
        final Object other$memberModel = other.getMemberModel();
        if (this$memberModel == null ? other$memberModel != null : !this$memberModel.equals(other$memberModel)) return false;
        final Object this$memberName = this.getMemberName();
        final Object other$memberName = other.getMemberName();
        if (this$memberName == null ? other$memberName != null : !this$memberName.equals(other$memberName)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$membershipFees = this.getMembershipFees();
        final Object other$membershipFees = other.getMembershipFees();
        if (this$membershipFees == null ? other$membershipFees != null : !this$membershipFees.equals(other$membershipFees)) return false;
        final Object this$memberFeeAnnualStandardPrice = this.getMemberFeeAnnualStandardPrice();
        final Object other$memberFeeAnnualStandardPrice = other.getMemberFeeAnnualStandardPrice();
        if (this$memberFeeAnnualStandardPrice == null ? other$memberFeeAnnualStandardPrice != null : !this$memberFeeAnnualStandardPrice.equals(other$memberFeeAnnualStandardPrice)) return false;
        final Object this$memberFeePriceConfig = this.getMemberFeePriceConfig();
        final Object other$memberFeePriceConfig = other.getMemberFeePriceConfig();
        if (this$memberFeePriceConfig == null ? other$memberFeePriceConfig != null : !this$memberFeePriceConfig.equals(other$memberFeePriceConfig)) return false;
        final Object this$memberFeePriceOptions = this.getMemberFeePriceOptions();
        final Object other$memberFeePriceOptions = other.getMemberFeePriceOptions();
        if (this$memberFeePriceOptions == null ? other$memberFeePriceOptions != null : !this$memberFeePriceOptions.equals(other$memberFeePriceOptions)) return false;
        final Object this$remainFee = this.getRemainFee();
        final Object other$remainFee = other.getRemainFee();
        if (this$remainFee == null ? other$remainFee != null : !this$remainFee.equals(other$remainFee)) return false;
        final Object this$customFee = this.getCustomFee();
        final Object other$customFee = other.getCustomFee();
        if (this$customFee == null ? other$customFee != null : !this$customFee.equals(other$customFee)) return false;
        final Object this$expireTime = this.getExpireTime();
        final Object other$expireTime = other.getExpireTime();
        if (this$expireTime == null ? other$expireTime != null : !this$expireTime.equals(other$expireTime)) return false;
        final Object this$payedTo = this.getPayedTo();
        final Object other$payedTo = other.getPayedTo();
        if (this$payedTo == null ? other$payedTo != null : !this$payedTo.equals(other$payedTo)) return false;
        final Object this$realFee = this.getRealFee();
        final Object other$realFee = other.getRealFee();
        if (this$realFee == null ? other$realFee != null : !this$realFee.equals(other$realFee)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpMyJobMemShipList;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        final Object $jobLevel = this.getJobLevel();
        result = result * PRIME + ($jobLevel == null ? 43 : $jobLevel.hashCode());
        final Object $memberFeePricingVersion = this.getMemberFeePricingVersion();
        result = result * PRIME + ($memberFeePricingVersion == null ? 43 : $memberFeePricingVersion.hashCode());
        final Object $remainDays = this.getRemainDays();
        result = result * PRIME + ($remainDays == null ? 43 : $remainDays.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $feeType = this.getFeeType();
        result = result * PRIME + ($feeType == null ? 43 : $feeType.hashCode());
        final Object $payYear = this.getPayYear();
        result = result * PRIME + ($payYear == null ? 43 : $payYear.hashCode());
        final Object $memberModel = this.getMemberModel();
        result = result * PRIME + ($memberModel == null ? 43 : $memberModel.hashCode());
        final Object $memberName = this.getMemberName();
        result = result * PRIME + ($memberName == null ? 43 : $memberName.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $membershipFees = this.getMembershipFees();
        result = result * PRIME + ($membershipFees == null ? 43 : $membershipFees.hashCode());
        final Object $memberFeeAnnualStandardPrice = this.getMemberFeeAnnualStandardPrice();
        result = result * PRIME + ($memberFeeAnnualStandardPrice == null ? 43 : $memberFeeAnnualStandardPrice.hashCode());
        final Object $memberFeePriceConfig = this.getMemberFeePriceConfig();
        result = result * PRIME + ($memberFeePriceConfig == null ? 43 : $memberFeePriceConfig.hashCode());
        final Object $memberFeePriceOptions = this.getMemberFeePriceOptions();
        result = result * PRIME + ($memberFeePriceOptions == null ? 43 : $memberFeePriceOptions.hashCode());
        final Object $remainFee = this.getRemainFee();
        result = result * PRIME + ($remainFee == null ? 43 : $remainFee.hashCode());
        final Object $customFee = this.getCustomFee();
        result = result * PRIME + ($customFee == null ? 43 : $customFee.hashCode());
        final Object $expireTime = this.getExpireTime();
        result = result * PRIME + ($expireTime == null ? 43 : $expireTime.hashCode());
        final Object $payedTo = this.getPayedTo();
        result = result * PRIME + ($payedTo == null ? 43 : $payedTo.hashCode());
        final Object $realFee = this.getRealFee();
        result = result * PRIME + ($realFee == null ? 43 : $realFee.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpMyJobMemShipList(memberName=" + this.getMemberName() + ", memberType=" + this.getMemberType() + ", jobName=" + this.getJobName() + ", jobId=" + this.getJobId() + ", jobLevel=" + this.getJobLevel() + ", membershipFees=" + this.getMembershipFees() + ", memberFeeAnnualStandardPrice=" + this.getMemberFeeAnnualStandardPrice() + ", memberFeePriceConfig=" + this.getMemberFeePriceConfig() + ", memberFeePricingVersion=" + this.getMemberFeePricingVersion() + ", memberFeePriceOptions=" + this.getMemberFeePriceOptions() + ", remainFee=" + this.getRemainFee() + ", remainDays=" + this.getRemainDays() + ", branchId=" + this.getBranchId() + ", feeType=" + this.getFeeType() + ", payYear=" + this.getPayYear() + ", customFee=" + this.getCustomFee() + ", expireTime=" + this.getExpireTime() + ", payedTo=" + this.getPayedTo() + ", memberModel=" + this.getMemberModel() + ", realFee=" + this.getRealFee() + ")";
    }
}
