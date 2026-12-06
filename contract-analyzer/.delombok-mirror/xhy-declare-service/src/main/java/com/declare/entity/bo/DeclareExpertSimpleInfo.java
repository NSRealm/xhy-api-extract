package com.declare.entity.bo;

import com.shy.common.vo.ExpertSimpleInfo;

/**
 * @author ：ZhaoYuhao
 * @date   ：2026/2/26 14:53
 */
public class DeclareExpertSimpleInfo extends ExpertSimpleInfo {
    /**
     * 是否已分配
     */
    private Boolean isAssigned;

    public DeclareExpertSimpleInfo() {
    }

    /**
     * 是否已分配
     */
    public Boolean getIsAssigned() {
        return this.isAssigned;
    }

    /**
     * 是否已分配
     */
    public void setIsAssigned(final Boolean isAssigned) {
        this.isAssigned = isAssigned;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DeclareExpertSimpleInfo)) return false;
        final DeclareExpertSimpleInfo other = (DeclareExpertSimpleInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$isAssigned = this.getIsAssigned();
        final Object other$isAssigned = other.getIsAssigned();
        if (this$isAssigned == null ? other$isAssigned != null : !this$isAssigned.equals(other$isAssigned)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DeclareExpertSimpleInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $isAssigned = this.getIsAssigned();
        result = result * PRIME + ($isAssigned == null ? 43 : $isAssigned.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DeclareExpertSimpleInfo(isAssigned=" + this.getIsAssigned() + ")";
    }
}
