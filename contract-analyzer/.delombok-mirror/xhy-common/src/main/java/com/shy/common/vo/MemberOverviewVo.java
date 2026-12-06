package com.shy.common.vo;

import java.math.BigDecimal;

/**
 * @author lxl
 * @Description 会员数据总览
 * @createTime 2024年10月22日 16:18:00
 */
public class MemberOverviewVo {
    private String chamberName;
    private Integer personalMemberCount;
    private Integer companyMemberCount;
    private Integer memberCount;
    private BigDecimal totalFee;
    private BigDecimal hasPayedFee;
    private BigDecimal noPayedFee;

    public MemberOverviewVo() {
    }

    public String getChamberName() {
        return this.chamberName;
    }

    public Integer getPersonalMemberCount() {
        return this.personalMemberCount;
    }

    public Integer getCompanyMemberCount() {
        return this.companyMemberCount;
    }

    public Integer getMemberCount() {
        return this.memberCount;
    }

    public BigDecimal getTotalFee() {
        return this.totalFee;
    }

    public BigDecimal getHasPayedFee() {
        return this.hasPayedFee;
    }

    public BigDecimal getNoPayedFee() {
        return this.noPayedFee;
    }

    public void setChamberName(final String chamberName) {
        this.chamberName = chamberName;
    }

    public void setPersonalMemberCount(final Integer personalMemberCount) {
        this.personalMemberCount = personalMemberCount;
    }

    public void setCompanyMemberCount(final Integer companyMemberCount) {
        this.companyMemberCount = companyMemberCount;
    }

    public void setMemberCount(final Integer memberCount) {
        this.memberCount = memberCount;
    }

    public void setTotalFee(final BigDecimal totalFee) {
        this.totalFee = totalFee;
    }

    public void setHasPayedFee(final BigDecimal hasPayedFee) {
        this.hasPayedFee = hasPayedFee;
    }

    public void setNoPayedFee(final BigDecimal noPayedFee) {
        this.noPayedFee = noPayedFee;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberOverviewVo)) return false;
        final MemberOverviewVo other = (MemberOverviewVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$personalMemberCount = this.getPersonalMemberCount();
        final Object other$personalMemberCount = other.getPersonalMemberCount();
        if (this$personalMemberCount == null ? other$personalMemberCount != null : !this$personalMemberCount.equals(other$personalMemberCount)) return false;
        final Object this$companyMemberCount = this.getCompanyMemberCount();
        final Object other$companyMemberCount = other.getCompanyMemberCount();
        if (this$companyMemberCount == null ? other$companyMemberCount != null : !this$companyMemberCount.equals(other$companyMemberCount)) return false;
        final Object this$memberCount = this.getMemberCount();
        final Object other$memberCount = other.getMemberCount();
        if (this$memberCount == null ? other$memberCount != null : !this$memberCount.equals(other$memberCount)) return false;
        final Object this$chamberName = this.getChamberName();
        final Object other$chamberName = other.getChamberName();
        if (this$chamberName == null ? other$chamberName != null : !this$chamberName.equals(other$chamberName)) return false;
        final Object this$totalFee = this.getTotalFee();
        final Object other$totalFee = other.getTotalFee();
        if (this$totalFee == null ? other$totalFee != null : !this$totalFee.equals(other$totalFee)) return false;
        final Object this$hasPayedFee = this.getHasPayedFee();
        final Object other$hasPayedFee = other.getHasPayedFee();
        if (this$hasPayedFee == null ? other$hasPayedFee != null : !this$hasPayedFee.equals(other$hasPayedFee)) return false;
        final Object this$noPayedFee = this.getNoPayedFee();
        final Object other$noPayedFee = other.getNoPayedFee();
        if (this$noPayedFee == null ? other$noPayedFee != null : !this$noPayedFee.equals(other$noPayedFee)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberOverviewVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $personalMemberCount = this.getPersonalMemberCount();
        result = result * PRIME + ($personalMemberCount == null ? 43 : $personalMemberCount.hashCode());
        final Object $companyMemberCount = this.getCompanyMemberCount();
        result = result * PRIME + ($companyMemberCount == null ? 43 : $companyMemberCount.hashCode());
        final Object $memberCount = this.getMemberCount();
        result = result * PRIME + ($memberCount == null ? 43 : $memberCount.hashCode());
        final Object $chamberName = this.getChamberName();
        result = result * PRIME + ($chamberName == null ? 43 : $chamberName.hashCode());
        final Object $totalFee = this.getTotalFee();
        result = result * PRIME + ($totalFee == null ? 43 : $totalFee.hashCode());
        final Object $hasPayedFee = this.getHasPayedFee();
        result = result * PRIME + ($hasPayedFee == null ? 43 : $hasPayedFee.hashCode());
        final Object $noPayedFee = this.getNoPayedFee();
        result = result * PRIME + ($noPayedFee == null ? 43 : $noPayedFee.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberOverviewVo(chamberName=" + this.getChamberName() + ", personalMemberCount=" + this.getPersonalMemberCount() + ", companyMemberCount=" + this.getCompanyMemberCount() + ", memberCount=" + this.getMemberCount() + ", totalFee=" + this.getTotalFee() + ", hasPayedFee=" + this.getHasPayedFee() + ", noPayedFee=" + this.getNoPayedFee() + ")";
    }
}
