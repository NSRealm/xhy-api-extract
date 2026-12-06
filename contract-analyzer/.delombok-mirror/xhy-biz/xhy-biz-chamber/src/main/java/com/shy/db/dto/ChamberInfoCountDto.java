package com.shy.db.dto;

import java.io.Serializable;

/**
 * 会员计数dto
 * @author ：ZhaoYuhao
 * @date   ：2025/5/22 15:12
 */
public class ChamberInfoCountDto implements Serializable {
    /**
     * 协会id
     */
    private Integer shId;
    /**
     * 会员数量
     */
    private Integer memberCount = 0;
    /**
     * 会员类型
     */
    private Integer memberType;
    /**
     * 分支机构数量
     */
    private Integer branchCount = 0;
    /**
     * 已用存储空间大小
     */
    private Float cosFileSize = 0.0F;

    public ChamberInfoCountDto() {
    }

    /**
     * 协会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 会员数量
     */
    public Integer getMemberCount() {
        return this.memberCount;
    }

    /**
     * 会员类型
     */
    public Integer getMemberType() {
        return this.memberType;
    }

    /**
     * 分支机构数量
     */
    public Integer getBranchCount() {
        return this.branchCount;
    }

    /**
     * 已用存储空间大小
     */
    public Float getCosFileSize() {
        return this.cosFileSize;
    }

    /**
     * 协会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 会员数量
     */
    public void setMemberCount(final Integer memberCount) {
        this.memberCount = memberCount;
    }

    /**
     * 会员类型
     */
    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    /**
     * 分支机构数量
     */
    public void setBranchCount(final Integer branchCount) {
        this.branchCount = branchCount;
    }

    /**
     * 已用存储空间大小
     */
    public void setCosFileSize(final Float cosFileSize) {
        this.cosFileSize = cosFileSize;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ChamberInfoCountDto)) return false;
        final ChamberInfoCountDto other = (ChamberInfoCountDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$memberCount = this.getMemberCount();
        final Object other$memberCount = other.getMemberCount();
        if (this$memberCount == null ? other$memberCount != null : !this$memberCount.equals(other$memberCount)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$branchCount = this.getBranchCount();
        final Object other$branchCount = other.getBranchCount();
        if (this$branchCount == null ? other$branchCount != null : !this$branchCount.equals(other$branchCount)) return false;
        final Object this$cosFileSize = this.getCosFileSize();
        final Object other$cosFileSize = other.getCosFileSize();
        if (this$cosFileSize == null ? other$cosFileSize != null : !this$cosFileSize.equals(other$cosFileSize)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ChamberInfoCountDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $memberCount = this.getMemberCount();
        result = result * PRIME + ($memberCount == null ? 43 : $memberCount.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $branchCount = this.getBranchCount();
        result = result * PRIME + ($branchCount == null ? 43 : $branchCount.hashCode());
        final Object $cosFileSize = this.getCosFileSize();
        result = result * PRIME + ($cosFileSize == null ? 43 : $cosFileSize.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ChamberInfoCountDto(shId=" + this.getShId() + ", memberCount=" + this.getMemberCount() + ", memberType=" + this.getMemberType() + ", branchCount=" + this.getBranchCount() + ", cosFileSize=" + this.getCosFileSize() + ")";
    }
}
