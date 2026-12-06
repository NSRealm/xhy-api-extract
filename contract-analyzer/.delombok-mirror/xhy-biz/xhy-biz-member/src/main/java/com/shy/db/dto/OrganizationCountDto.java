package com.shy.db.dto;

import java.io.Serializable;

/**
 * 组织架构统计dto
 * @author ：ZhaoYuhao
 * @date   ：2025/8/28 18:18
 */
public class OrganizationCountDto implements Serializable {
    /**
     * 组织架构id
     */
    private Integer organizationId;
    /**
     * 组织架构人数
     */
    private Integer count;

    public OrganizationCountDto() {
    }

    /**
     * 组织架构id
     */
    public Integer getOrganizationId() {
        return this.organizationId;
    }

    /**
     * 组织架构人数
     */
    public Integer getCount() {
        return this.count;
    }

    /**
     * 组织架构id
     */
    public void setOrganizationId(final Integer organizationId) {
        this.organizationId = organizationId;
    }

    /**
     * 组织架构人数
     */
    public void setCount(final Integer count) {
        this.count = count;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof OrganizationCountDto)) return false;
        final OrganizationCountDto other = (OrganizationCountDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$organizationId = this.getOrganizationId();
        final Object other$organizationId = other.getOrganizationId();
        if (this$organizationId == null ? other$organizationId != null : !this$organizationId.equals(other$organizationId)) return false;
        final Object this$count = this.getCount();
        final Object other$count = other.getCount();
        if (this$count == null ? other$count != null : !this$count.equals(other$count)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof OrganizationCountDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $organizationId = this.getOrganizationId();
        result = result * PRIME + ($organizationId == null ? 43 : $organizationId.hashCode());
        final Object $count = this.getCount();
        result = result * PRIME + ($count == null ? 43 : $count.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "OrganizationCountDto(organizationId=" + this.getOrganizationId() + ", count=" + this.getCount() + ")";
    }
}
