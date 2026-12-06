package com.shy.common.dto;

import java.io.Serializable;

/**
 * 协会字段池表单 id
 */
public class GlobalFormPoolDto implements Serializable {
    private Long companyPool;
    private Long userPool;
    private Long memberPool;

    public GlobalFormPoolDto() {
    }

    public Long getCompanyPool() {
        return this.companyPool;
    }

    public Long getUserPool() {
        return this.userPool;
    }

    public Long getMemberPool() {
        return this.memberPool;
    }

    public void setCompanyPool(final Long companyPool) {
        this.companyPool = companyPool;
    }

    public void setUserPool(final Long userPool) {
        this.userPool = userPool;
    }

    public void setMemberPool(final Long memberPool) {
        this.memberPool = memberPool;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof GlobalFormPoolDto)) return false;
        final GlobalFormPoolDto other = (GlobalFormPoolDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$companyPool = this.getCompanyPool();
        final Object other$companyPool = other.getCompanyPool();
        if (this$companyPool == null ? other$companyPool != null : !this$companyPool.equals(other$companyPool)) return false;
        final Object this$userPool = this.getUserPool();
        final Object other$userPool = other.getUserPool();
        if (this$userPool == null ? other$userPool != null : !this$userPool.equals(other$userPool)) return false;
        final Object this$memberPool = this.getMemberPool();
        final Object other$memberPool = other.getMemberPool();
        if (this$memberPool == null ? other$memberPool != null : !this$memberPool.equals(other$memberPool)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof GlobalFormPoolDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $companyPool = this.getCompanyPool();
        result = result * PRIME + ($companyPool == null ? 43 : $companyPool.hashCode());
        final Object $userPool = this.getUserPool();
        result = result * PRIME + ($userPool == null ? 43 : $userPool.hashCode());
        final Object $memberPool = this.getMemberPool();
        result = result * PRIME + ($memberPool == null ? 43 : $memberPool.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "GlobalFormPoolDto(companyPool=" + this.getCompanyPool() + ", userPool=" + this.getUserPool() + ", memberPool=" + this.getMemberPool() + ")";
    }
}
