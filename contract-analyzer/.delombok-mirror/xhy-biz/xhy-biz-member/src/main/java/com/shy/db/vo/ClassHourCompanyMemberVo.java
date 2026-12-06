package com.shy.db.vo;

public class ClassHourCompanyMemberVo {
    private String companyName;
    private Long memberId;

    public ClassHourCompanyMemberVo() {
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ClassHourCompanyMemberVo)) return false;
        final ClassHourCompanyMemberVo other = (ClassHourCompanyMemberVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ClassHourCompanyMemberVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ClassHourCompanyMemberVo(companyName=" + this.getCompanyName() + ", memberId=" + this.getMemberId() + ")";
    }
}
