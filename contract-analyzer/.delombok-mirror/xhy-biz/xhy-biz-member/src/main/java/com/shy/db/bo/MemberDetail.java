package com.shy.db.bo;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.shy.db.dto.UserDto;
import com.shy.db.entity.XhyCompany;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyUser;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@JsonInclude
public class MemberDetail {
    private XhyCompany company;
    @NotNull
    private UserDto user;
    @NotNull
    private XhyMember memberInfo;
    private List<XhyUser> contactUserList;
    private BigDecimal fee;
    private Boolean isSettle = false;
    private Integer isAdmin;
    private Integer adminBranch;
    private Integer shId;

    public MemberDetail() {
    }

    public XhyCompany getCompany() {
        return this.company;
    }

    public UserDto getUser() {
        return this.user;
    }

    public XhyMember getMemberInfo() {
        return this.memberInfo;
    }

    public List<XhyUser> getContactUserList() {
        return this.contactUserList;
    }

    public BigDecimal getFee() {
        return this.fee;
    }

    public Boolean getIsSettle() {
        return this.isSettle;
    }

    public Integer getIsAdmin() {
        return this.isAdmin;
    }

    public Integer getAdminBranch() {
        return this.adminBranch;
    }

    public Integer getShId() {
        return this.shId;
    }

    public void setCompany(final XhyCompany company) {
        this.company = company;
    }

    public void setUser(final UserDto user) {
        this.user = user;
    }

    public void setMemberInfo(final XhyMember memberInfo) {
        this.memberInfo = memberInfo;
    }

    public void setContactUserList(final List<XhyUser> contactUserList) {
        this.contactUserList = contactUserList;
    }

    public void setFee(final BigDecimal fee) {
        this.fee = fee;
    }

    public void setIsSettle(final Boolean isSettle) {
        this.isSettle = isSettle;
    }

    public void setIsAdmin(final Integer isAdmin) {
        this.isAdmin = isAdmin;
    }

    public void setAdminBranch(final Integer adminBranch) {
        this.adminBranch = adminBranch;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberDetail)) return false;
        final MemberDetail other = (MemberDetail) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$isSettle = this.getIsSettle();
        final Object other$isSettle = other.getIsSettle();
        if (this$isSettle == null ? other$isSettle != null : !this$isSettle.equals(other$isSettle)) return false;
        final Object this$isAdmin = this.getIsAdmin();
        final Object other$isAdmin = other.getIsAdmin();
        if (this$isAdmin == null ? other$isAdmin != null : !this$isAdmin.equals(other$isAdmin)) return false;
        final Object this$adminBranch = this.getAdminBranch();
        final Object other$adminBranch = other.getAdminBranch();
        if (this$adminBranch == null ? other$adminBranch != null : !this$adminBranch.equals(other$adminBranch)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$company = this.getCompany();
        final Object other$company = other.getCompany();
        if (this$company == null ? other$company != null : !this$company.equals(other$company)) return false;
        final Object this$user = this.getUser();
        final Object other$user = other.getUser();
        if (this$user == null ? other$user != null : !this$user.equals(other$user)) return false;
        final Object this$memberInfo = this.getMemberInfo();
        final Object other$memberInfo = other.getMemberInfo();
        if (this$memberInfo == null ? other$memberInfo != null : !this$memberInfo.equals(other$memberInfo)) return false;
        final Object this$contactUserList = this.getContactUserList();
        final Object other$contactUserList = other.getContactUserList();
        if (this$contactUserList == null ? other$contactUserList != null : !this$contactUserList.equals(other$contactUserList)) return false;
        final Object this$fee = this.getFee();
        final Object other$fee = other.getFee();
        if (this$fee == null ? other$fee != null : !this$fee.equals(other$fee)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberDetail;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $isSettle = this.getIsSettle();
        result = result * PRIME + ($isSettle == null ? 43 : $isSettle.hashCode());
        final Object $isAdmin = this.getIsAdmin();
        result = result * PRIME + ($isAdmin == null ? 43 : $isAdmin.hashCode());
        final Object $adminBranch = this.getAdminBranch();
        result = result * PRIME + ($adminBranch == null ? 43 : $adminBranch.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $company = this.getCompany();
        result = result * PRIME + ($company == null ? 43 : $company.hashCode());
        final Object $user = this.getUser();
        result = result * PRIME + ($user == null ? 43 : $user.hashCode());
        final Object $memberInfo = this.getMemberInfo();
        result = result * PRIME + ($memberInfo == null ? 43 : $memberInfo.hashCode());
        final Object $contactUserList = this.getContactUserList();
        result = result * PRIME + ($contactUserList == null ? 43 : $contactUserList.hashCode());
        final Object $fee = this.getFee();
        result = result * PRIME + ($fee == null ? 43 : $fee.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberDetail(company=" + this.getCompany() + ", user=" + this.getUser() + ", memberInfo=" + this.getMemberInfo() + ", contactUserList=" + this.getContactUserList() + ", fee=" + this.getFee() + ", isSettle=" + this.getIsSettle() + ", isAdmin=" + this.getIsAdmin() + ", adminBranch=" + this.getAdminBranch() + ", shId=" + this.getShId() + ")";
    }
}
