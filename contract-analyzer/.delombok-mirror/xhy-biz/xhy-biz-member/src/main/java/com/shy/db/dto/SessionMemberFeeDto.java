package com.shy.db.dto;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author lxl
 * @Description 按届统计会费缴纳数据传输类
 * @createTime 2023年04月04日 14:50:00
 */
public class SessionMemberFeeDto {
    private String jobName;
    private String name;
    private Integer memberType;
    private BigDecimal needPay;
    private BigDecimal payed;
    private BigDecimal arrears;
    private BigDecimal shipFee;
    private Long memberId;
    private String companyName;
    private String username;
    /**
     * 联系电话
     */
    private String mobile;
    /**
     * 已缴费至
     */
    private Date payedTo;

    public SessionMemberFeeDto() {
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getName() {
        return this.name;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public BigDecimal getNeedPay() {
        return this.needPay;
    }

    public BigDecimal getPayed() {
        return this.payed;
    }

    public BigDecimal getArrears() {
        return this.arrears;
    }

    public BigDecimal getShipFee() {
        return this.shipFee;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getUsername() {
        return this.username;
    }

    /**
     * 联系电话
     */
    public String getMobile() {
        return this.mobile;
    }

    /**
     * 已缴费至
     */
    public Date getPayedTo() {
        return this.payedTo;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setNeedPay(final BigDecimal needPay) {
        this.needPay = needPay;
    }

    public void setPayed(final BigDecimal payed) {
        this.payed = payed;
    }

    public void setArrears(final BigDecimal arrears) {
        this.arrears = arrears;
    }

    public void setShipFee(final BigDecimal shipFee) {
        this.shipFee = shipFee;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    /**
     * 联系电话
     */
    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    /**
     * 已缴费至
     */
    public void setPayedTo(final Date payedTo) {
        this.payedTo = payedTo;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SessionMemberFeeDto)) return false;
        final SessionMemberFeeDto other = (SessionMemberFeeDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        final Object this$needPay = this.getNeedPay();
        final Object other$needPay = other.getNeedPay();
        if (this$needPay == null ? other$needPay != null : !this$needPay.equals(other$needPay)) return false;
        final Object this$payed = this.getPayed();
        final Object other$payed = other.getPayed();
        if (this$payed == null ? other$payed != null : !this$payed.equals(other$payed)) return false;
        final Object this$arrears = this.getArrears();
        final Object other$arrears = other.getArrears();
        if (this$arrears == null ? other$arrears != null : !this$arrears.equals(other$arrears)) return false;
        final Object this$shipFee = this.getShipFee();
        final Object other$shipFee = other.getShipFee();
        if (this$shipFee == null ? other$shipFee != null : !this$shipFee.equals(other$shipFee)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$payedTo = this.getPayedTo();
        final Object other$payedTo = other.getPayedTo();
        if (this$payedTo == null ? other$payedTo != null : !this$payedTo.equals(other$payedTo)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SessionMemberFeeDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        final Object $needPay = this.getNeedPay();
        result = result * PRIME + ($needPay == null ? 43 : $needPay.hashCode());
        final Object $payed = this.getPayed();
        result = result * PRIME + ($payed == null ? 43 : $payed.hashCode());
        final Object $arrears = this.getArrears();
        result = result * PRIME + ($arrears == null ? 43 : $arrears.hashCode());
        final Object $shipFee = this.getShipFee();
        result = result * PRIME + ($shipFee == null ? 43 : $shipFee.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $payedTo = this.getPayedTo();
        result = result * PRIME + ($payedTo == null ? 43 : $payedTo.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SessionMemberFeeDto(jobName=" + this.getJobName() + ", name=" + this.getName() + ", memberType=" + this.getMemberType() + ", needPay=" + this.getNeedPay() + ", payed=" + this.getPayed() + ", arrears=" + this.getArrears() + ", shipFee=" + this.getShipFee() + ", memberId=" + this.getMemberId() + ", companyName=" + this.getCompanyName() + ", username=" + this.getUsername() + ", mobile=" + this.getMobile() + ", payedTo=" + this.getPayedTo() + ")";
    }
}
