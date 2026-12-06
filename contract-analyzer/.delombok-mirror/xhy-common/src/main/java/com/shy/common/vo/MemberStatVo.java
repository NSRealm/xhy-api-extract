package com.shy.common.vo;

/**
 * @author lxl
 * @Description 会员统计vo
 * @createTime 2024年10月22日 14:28:00
 */
public class MemberStatVo {
    private String name;
    private Integer personalMemberCount;
    private Integer companyMemberCount;

    public MemberStatVo() {
    }

    public String getName() {
        return this.name;
    }

    public Integer getPersonalMemberCount() {
        return this.personalMemberCount;
    }

    public Integer getCompanyMemberCount() {
        return this.companyMemberCount;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public void setPersonalMemberCount(final Integer personalMemberCount) {
        this.personalMemberCount = personalMemberCount;
    }

    public void setCompanyMemberCount(final Integer companyMemberCount) {
        this.companyMemberCount = companyMemberCount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberStatVo)) return false;
        final MemberStatVo other = (MemberStatVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$personalMemberCount = this.getPersonalMemberCount();
        final Object other$personalMemberCount = other.getPersonalMemberCount();
        if (this$personalMemberCount == null ? other$personalMemberCount != null : !this$personalMemberCount.equals(other$personalMemberCount)) return false;
        final Object this$companyMemberCount = this.getCompanyMemberCount();
        final Object other$companyMemberCount = other.getCompanyMemberCount();
        if (this$companyMemberCount == null ? other$companyMemberCount != null : !this$companyMemberCount.equals(other$companyMemberCount)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberStatVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $personalMemberCount = this.getPersonalMemberCount();
        result = result * PRIME + ($personalMemberCount == null ? 43 : $personalMemberCount.hashCode());
        final Object $companyMemberCount = this.getCompanyMemberCount();
        result = result * PRIME + ($companyMemberCount == null ? 43 : $companyMemberCount.hashCode());
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberStatVo(name=" + this.getName() + ", personalMemberCount=" + this.getPersonalMemberCount() + ", companyMemberCount=" + this.getCompanyMemberCount() + ")";
    }
}
