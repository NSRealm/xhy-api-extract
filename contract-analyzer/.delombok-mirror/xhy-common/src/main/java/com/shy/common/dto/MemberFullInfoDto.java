package com.shy.common.dto;

import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.bizForm.CompanyFormDto;
import com.shy.common.dto.bizForm.MemberFormDto;
import com.shy.common.dto.bizForm.UserFormDto;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author lxl
 * @Description 会员信息
 * @createTime 2024年06月21日 14:40:00
 */
public class MemberFullInfoDto implements TenantShIdBody {
    @NotNull(message = "shId不能为空")
    private Integer shId;
    @NotNull(message = "会员信息不能为空")
    private MemberFormDto member;
    @NotNull(message = "代表人信息不能为空")
    private UserFormDto user;
    private CompanyFormDto company = new CompanyFormDto();
    private List<UserFormDto> contactUserList;
    private List<PractitionerInfo> practitionerList;
    private Integer offerBranch;
    private Integer offerJob;
    private BigDecimal fee;
    private Boolean isSettle = false;
    private Integer isAdmin;
    private Integer certId;
    private Integer rowIndex;
    private Integer adminBranch;
    private Long adminId;
    /**
     * 会员等级id，即任职关联的会员id
     */
    private Long linkId;
    private List<Integer> tagIds;
    /**
     * 该会员所有的身份信息（包括总会和所有分会）
     */
    private List<UserIdentityDto> indentityList;

    public List<UserFormDto> getContactUserList() {
        return contactUserList == null ? new ArrayList<>() : contactUserList;
    }

    public List<UserFormDto> allUsers() {
        ArrayList<UserFormDto> copyContact = new ArrayList<>(getContactUserList());
        copyContact.add(user);
        return copyContact;
    }

    public Long getLinkId() {
        return linkId == null ? 0 : linkId;
    }

    public MemberFullInfoDto() {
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

    public List<PractitionerInfo> getPractitionerList() {
        return this.practitionerList;
    }

    public Integer getOfferBranch() {
        return this.offerBranch;
    }

    public Integer getOfferJob() {
        return this.offerJob;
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

    public Integer getCertId() {
        return this.certId;
    }

    public Integer getRowIndex() {
        return this.rowIndex;
    }

    public Integer getAdminBranch() {
        return this.adminBranch;
    }

    public Long getAdminId() {
        return this.adminId;
    }

    public List<Integer> getTagIds() {
        return this.tagIds;
    }

    /**
     * 该会员所有的身份信息（包括总会和所有分会）
     */
    public List<UserIdentityDto> getIndentityList() {
        return this.indentityList;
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

    public void setPractitionerList(final List<PractitionerInfo> practitionerList) {
        this.practitionerList = practitionerList;
    }

    public void setOfferBranch(final Integer offerBranch) {
        this.offerBranch = offerBranch;
    }

    public void setOfferJob(final Integer offerJob) {
        this.offerJob = offerJob;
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

    public void setCertId(final Integer certId) {
        this.certId = certId;
    }

    public void setRowIndex(final Integer rowIndex) {
        this.rowIndex = rowIndex;
    }

    public void setAdminBranch(final Integer adminBranch) {
        this.adminBranch = adminBranch;
    }

    public void setAdminId(final Long adminId) {
        this.adminId = adminId;
    }

    /**
     * 会员等级id，即任职关联的会员id
     */
    public void setLinkId(final Long linkId) {
        this.linkId = linkId;
    }

    public void setTagIds(final List<Integer> tagIds) {
        this.tagIds = tagIds;
    }

    /**
     * 该会员所有的身份信息（包括总会和所有分会）
     */
    public void setIndentityList(final List<UserIdentityDto> indentityList) {
        this.indentityList = indentityList;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberFullInfoDto)) return false;
        final MemberFullInfoDto other = (MemberFullInfoDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$offerBranch = this.getOfferBranch();
        final Object other$offerBranch = other.getOfferBranch();
        if (this$offerBranch == null ? other$offerBranch != null : !this$offerBranch.equals(other$offerBranch)) return false;
        final Object this$offerJob = this.getOfferJob();
        final Object other$offerJob = other.getOfferJob();
        if (this$offerJob == null ? other$offerJob != null : !this$offerJob.equals(other$offerJob)) return false;
        final Object this$isSettle = this.getIsSettle();
        final Object other$isSettle = other.getIsSettle();
        if (this$isSettle == null ? other$isSettle != null : !this$isSettle.equals(other$isSettle)) return false;
        final Object this$isAdmin = this.getIsAdmin();
        final Object other$isAdmin = other.getIsAdmin();
        if (this$isAdmin == null ? other$isAdmin != null : !this$isAdmin.equals(other$isAdmin)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$rowIndex = this.getRowIndex();
        final Object other$rowIndex = other.getRowIndex();
        if (this$rowIndex == null ? other$rowIndex != null : !this$rowIndex.equals(other$rowIndex)) return false;
        final Object this$adminBranch = this.getAdminBranch();
        final Object other$adminBranch = other.getAdminBranch();
        if (this$adminBranch == null ? other$adminBranch != null : !this$adminBranch.equals(other$adminBranch)) return false;
        final Object this$adminId = this.getAdminId();
        final Object other$adminId = other.getAdminId();
        if (this$adminId == null ? other$adminId != null : !this$adminId.equals(other$adminId)) return false;
        final Object this$linkId = this.getLinkId();
        final Object other$linkId = other.getLinkId();
        if (this$linkId == null ? other$linkId != null : !this$linkId.equals(other$linkId)) return false;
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
        final Object this$practitionerList = this.getPractitionerList();
        final Object other$practitionerList = other.getPractitionerList();
        if (this$practitionerList == null ? other$practitionerList != null : !this$practitionerList.equals(other$practitionerList)) return false;
        final Object this$fee = this.getFee();
        final Object other$fee = other.getFee();
        if (this$fee == null ? other$fee != null : !this$fee.equals(other$fee)) return false;
        final Object this$tagIds = this.getTagIds();
        final Object other$tagIds = other.getTagIds();
        if (this$tagIds == null ? other$tagIds != null : !this$tagIds.equals(other$tagIds)) return false;
        final Object this$indentityList = this.getIndentityList();
        final Object other$indentityList = other.getIndentityList();
        if (this$indentityList == null ? other$indentityList != null : !this$indentityList.equals(other$indentityList)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberFullInfoDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $offerBranch = this.getOfferBranch();
        result = result * PRIME + ($offerBranch == null ? 43 : $offerBranch.hashCode());
        final Object $offerJob = this.getOfferJob();
        result = result * PRIME + ($offerJob == null ? 43 : $offerJob.hashCode());
        final Object $isSettle = this.getIsSettle();
        result = result * PRIME + ($isSettle == null ? 43 : $isSettle.hashCode());
        final Object $isAdmin = this.getIsAdmin();
        result = result * PRIME + ($isAdmin == null ? 43 : $isAdmin.hashCode());
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $rowIndex = this.getRowIndex();
        result = result * PRIME + ($rowIndex == null ? 43 : $rowIndex.hashCode());
        final Object $adminBranch = this.getAdminBranch();
        result = result * PRIME + ($adminBranch == null ? 43 : $adminBranch.hashCode());
        final Object $adminId = this.getAdminId();
        result = result * PRIME + ($adminId == null ? 43 : $adminId.hashCode());
        final Object $linkId = this.getLinkId();
        result = result * PRIME + ($linkId == null ? 43 : $linkId.hashCode());
        final Object $member = this.getMember();
        result = result * PRIME + ($member == null ? 43 : $member.hashCode());
        final Object $user = this.getUser();
        result = result * PRIME + ($user == null ? 43 : $user.hashCode());
        final Object $company = this.getCompany();
        result = result * PRIME + ($company == null ? 43 : $company.hashCode());
        final Object $contactUserList = this.getContactUserList();
        result = result * PRIME + ($contactUserList == null ? 43 : $contactUserList.hashCode());
        final Object $practitionerList = this.getPractitionerList();
        result = result * PRIME + ($practitionerList == null ? 43 : $practitionerList.hashCode());
        final Object $fee = this.getFee();
        result = result * PRIME + ($fee == null ? 43 : $fee.hashCode());
        final Object $tagIds = this.getTagIds();
        result = result * PRIME + ($tagIds == null ? 43 : $tagIds.hashCode());
        final Object $indentityList = this.getIndentityList();
        result = result * PRIME + ($indentityList == null ? 43 : $indentityList.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberFullInfoDto(shId=" + this.getShId() + ", member=" + this.getMember() + ", user=" + this.getUser() + ", company=" + this.getCompany() + ", contactUserList=" + this.getContactUserList() + ", practitionerList=" + this.getPractitionerList() + ", offerBranch=" + this.getOfferBranch() + ", offerJob=" + this.getOfferJob() + ", fee=" + this.getFee() + ", isSettle=" + this.getIsSettle() + ", isAdmin=" + this.getIsAdmin() + ", certId=" + this.getCertId() + ", rowIndex=" + this.getRowIndex() + ", adminBranch=" + this.getAdminBranch() + ", adminId=" + this.getAdminId() + ", linkId=" + this.getLinkId() + ", tagIds=" + this.getTagIds() + ", indentityList=" + this.getIndentityList() + ")";
    }
}
