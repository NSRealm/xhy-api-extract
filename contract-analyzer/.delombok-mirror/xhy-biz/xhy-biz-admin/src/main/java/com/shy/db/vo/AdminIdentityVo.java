package com.shy.db.vo;

import java.util.List;

public class AdminIdentityVo {
    /**
     * 0 表示总会身份，其他值表示分支机构身份
     */
    private Integer branchId;
    private String branchName;
    private Integer branchType;
    private List<Integer> adminRoleIds;
    private Integer isAdmin;

    public AdminIdentityVo() {
    }

    /**
     * 0 表示总会身份，其他值表示分支机构身份
     */
    public Integer getBranchId() {
        return this.branchId;
    }

    public String getBranchName() {
        return this.branchName;
    }

    public Integer getBranchType() {
        return this.branchType;
    }

    public List<Integer> getAdminRoleIds() {
        return this.adminRoleIds;
    }

    public Integer getIsAdmin() {
        return this.isAdmin;
    }

    /**
     * 0 表示总会身份，其他值表示分支机构身份
     */
    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setBranchName(final String branchName) {
        this.branchName = branchName;
    }

    public void setBranchType(final Integer branchType) {
        this.branchType = branchType;
    }

    public void setAdminRoleIds(final List<Integer> adminRoleIds) {
        this.adminRoleIds = adminRoleIds;
    }

    public void setIsAdmin(final Integer isAdmin) {
        this.isAdmin = isAdmin;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AdminIdentityVo)) return false;
        final AdminIdentityVo other = (AdminIdentityVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$branchType = this.getBranchType();
        final Object other$branchType = other.getBranchType();
        if (this$branchType == null ? other$branchType != null : !this$branchType.equals(other$branchType)) return false;
        final Object this$isAdmin = this.getIsAdmin();
        final Object other$isAdmin = other.getIsAdmin();
        if (this$isAdmin == null ? other$isAdmin != null : !this$isAdmin.equals(other$isAdmin)) return false;
        final Object this$branchName = this.getBranchName();
        final Object other$branchName = other.getBranchName();
        if (this$branchName == null ? other$branchName != null : !this$branchName.equals(other$branchName)) return false;
        final Object this$adminRoleIds = this.getAdminRoleIds();
        final Object other$adminRoleIds = other.getAdminRoleIds();
        if (this$adminRoleIds == null ? other$adminRoleIds != null : !this$adminRoleIds.equals(other$adminRoleIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AdminIdentityVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $branchType = this.getBranchType();
        result = result * PRIME + ($branchType == null ? 43 : $branchType.hashCode());
        final Object $isAdmin = this.getIsAdmin();
        result = result * PRIME + ($isAdmin == null ? 43 : $isAdmin.hashCode());
        final Object $branchName = this.getBranchName();
        result = result * PRIME + ($branchName == null ? 43 : $branchName.hashCode());
        final Object $adminRoleIds = this.getAdminRoleIds();
        result = result * PRIME + ($adminRoleIds == null ? 43 : $adminRoleIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AdminIdentityVo(branchId=" + this.getBranchId() + ", branchName=" + this.getBranchName() + ", branchType=" + this.getBranchType() + ", adminRoleIds=" + this.getAdminRoleIds() + ", isAdmin=" + this.getIsAdmin() + ")";
    }
}
