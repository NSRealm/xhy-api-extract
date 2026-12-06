package com.shy.common.dto;

import com.shy.common.dto.bizForm.CompanyFormDto;
import com.shy.common.dto.bizForm.MemberFormDto;
import com.shy.common.dto.bizForm.UserFormDto;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author lxl
 * @Description 会员信息
 * @createTime 2024年06月21日 14:40:00
 */
public class MemberImportDto {
    private Integer shId;
    private MemberFormDto member;
    private UserFormDto user;
    private CompanyFormDto company = new CompanyFormDto();
    private List<UserFormDto> contactUserList;
    private BigDecimal fee;
    private Boolean isSettle = false;
    private Integer isAdmin;
    private Integer adminBranch;
    private Integer rowIndex;
    private Long adminId;

    public MemberImportDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public MemberFormDto getMember() {
        return this.member;
    }

    public UserFormDto getUser() {
        return this.user;
    }

    public CompanyFormDto getCompany() {
        return this.company;
    }

    public List<UserFormDto> getContactUserList() {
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

    public Integer getRowIndex() {
        return this.rowIndex;
    }

    public Long getAdminId() {
        return this.adminId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setMember(final MemberFormDto member) {
        this.member = member;
    }

    public void setUser(final UserFormDto user) {
        this.user = user;
    }

    public void setCompany(final CompanyFormDto company) {
        this.company = company;
    }

    public void setContactUserList(final List<UserFormDto> contactUserList) {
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

    public void setRowIndex(final Integer rowIndex) {
        this.rowIndex = rowIndex;
    }

    public void setAdminId(final Long adminId) {
        this.adminId = adminId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberImportDto)) return false;
        final MemberImportDto other = (MemberImportDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$isSettle = this.getIsSettle();
        final Object other$isSettle = other.getIsSettle();
        if (this$isSettle == null ? other$isSettle != null : !this$isSettle.equals(other$isSettle)) return false;
        final Object this$isAdmin = this.getIsAdmin();
        final Object other$isAdmin = other.getIsAdmin();
        if (this$isAdmin == null ? other$isAdmin != null : !this$isAdmin.equals(other$isAdmin)) return false;
        final Object this$adminBranch = this.getAdminBranch();
        final Object other$adminBranch = other.getAdminBranch();
        if (this$adminBranch == null ? other$adminBranch != null : !this$adminBranch.equals(other$adminBranch)) return false;
        final Object this$rowIndex = this.getRowIndex();
        final Object other$rowIndex = other.getRowIndex();
        if (this$rowIndex == null ? other$rowIndex != null : !this$rowIndex.equals(other$rowIndex)) return false;
        final Object this$adminId = this.getAdminId();
        final Object other$adminId = other.getAdminId();
        if (this$adminId == null ? other$adminId != null : !this$adminId.equals(other$adminId)) return false;
        final Object this$member = this.getMember();
        final Object other$member = other.getMember();
        if (this$member == null ? other$member != null : !this$member.equals(other$member)) return false;
        final Object this$user = this.getUser();
        final Object other$user = other.getUser();
        if (this$user == null ? other$user != null : !this$user.equals(other$user)) return false;
        final Object this$company = this.getCompany();
        final Object other$company = other.getCompany();
        if (this$company == null ? other$company != null : !this$company.equals(other$company)) return false;
        final Object this$contactUserList = this.getContactUserList();
        final Object other$contactUserList = other.getContactUserList();
        if (this$contactUserList == null ? other$contactUserList != null : !this$contactUserList.equals(other$contactUserList)) return false;
        final Object this$fee = this.getFee();
        final Object other$fee = other.getFee();
        if (this$fee == null ? other$fee != null : !this$fee.equals(other$fee)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberImportDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $isSettle = this.getIsSettle();
        result = result * PRIME + ($isSettle == null ? 43 : $isSettle.hashCode());
        final Object $isAdmin = this.getIsAdmin();
        result = result * PRIME + ($isAdmin == null ? 43 : $isAdmin.hashCode());
        final Object $adminBranch = this.getAdminBranch();
        result = result * PRIME + ($adminBranch == null ? 43 : $adminBranch.hashCode());
        final Object $rowIndex = this.getRowIndex();
        result = result * PRIME + ($rowIndex == null ? 43 : $rowIndex.hashCode());
        final Object $adminId = this.getAdminId();
        result = result * PRIME + ($adminId == null ? 43 : $adminId.hashCode());
        final Object $member = this.getMember();
        result = result * PRIME + ($member == null ? 43 : $member.hashCode());
        final Object $user = this.getUser();
        result = result * PRIME + ($user == null ? 43 : $user.hashCode());
        final Object $company = this.getCompany();
        result = result * PRIME + ($company == null ? 43 : $company.hashCode());
        final Object $contactUserList = this.getContactUserList();
        result = result * PRIME + ($contactUserList == null ? 43 : $contactUserList.hashCode());
        final Object $fee = this.getFee();
        result = result * PRIME + ($fee == null ? 43 : $fee.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberImportDto(shId=" + this.getShId() + ", member=" + this.getMember() + ", user=" + this.getUser() + ", company=" + this.getCompany() + ", contactUserList=" + this.getContactUserList() + ", fee=" + this.getFee() + ", isSettle=" + this.getIsSettle() + ", isAdmin=" + this.getIsAdmin() + ", adminBranch=" + this.getAdminBranch() + ", rowIndex=" + this.getRowIndex() + ", adminId=" + this.getAdminId() + ")";
    }
}
