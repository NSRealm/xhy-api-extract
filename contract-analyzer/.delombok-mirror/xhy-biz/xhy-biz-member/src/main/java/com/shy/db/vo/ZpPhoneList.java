package com.shy.db.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.common.annotation.Desensitization;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.DesensitizationTypeEnum;
import com.shy.common.itfc.JobNameExternalDisplay;
import com.shy.db.entity.XhyUser;
import java.util.Date;
import java.util.List;

public class ZpPhoneList implements JobNameExternalDisplay {
    //userId
    private Long id;
    private Long memberId;
    private Long offerId;
    private Long userId;
    private String username;
    private Long companyId;
    private String wxAvatar;
    private String ownAvatar;
    @Desensitization(DesensitizationTypeEnum.MOBILE_PHONE)
    private String mobile;
    private String companyName;
    private String companyJob;
    private String idPhoto;
    private String jobName;
    private Integer branchId;
    private String branchName;
    private Date joinTime;
    private Integer industryId;
    private Integer mobilePrivate;
    private String roleCode;
    private String socialDuty;
    private String nativeCode;
    private String nativePlace;
    private String regionCode;
    private String regionPlace;
    private String gender;
    private String industryTag;
    private Integer memberType;
    private Integer showType;
    private String companyLogo;
    private List<XhyUser> memberUsers;
    /**
     * 自定义会员标签
     */
    private List<String> customMemberTags;
    /**
     * 对外展示接口契约字段，本场景不使用，避免序列化前端
     */
    @JsonIgnore
    private List<FormFieldBo> formAnswers;

    public ZpPhoneList() {
    }

    public Long getId() {
        return this.id;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getOfferId() {
        return this.offerId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public String getUsername() {
        return this.username;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public String getWxAvatar() {
        return this.wxAvatar;
    }

    public String getOwnAvatar() {
        return this.ownAvatar;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getIdPhoto() {
        return this.idPhoto;
    }

    public String getJobName() {
        return this.jobName;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public String getBranchName() {
        return this.branchName;
    }

    public Date getJoinTime() {
        return this.joinTime;
    }

    public Integer getIndustryId() {
        return this.industryId;
    }

    public Integer getMobilePrivate() {
        return this.mobilePrivate;
    }

    public String getRoleCode() {
        return this.roleCode;
    }

    public String getSocialDuty() {
        return this.socialDuty;
    }

    public String getNativeCode() {
        return this.nativeCode;
    }

    public String getNativePlace() {
        return this.nativePlace;
    }

    public String getRegionCode() {
        return this.regionCode;
    }

    public String getRegionPlace() {
        return this.regionPlace;
    }

    public String getGender() {
        return this.gender;
    }

    public String getIndustryTag() {
        return this.industryTag;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public Integer getShowType() {
        return this.showType;
    }

    public String getCompanyLogo() {
        return this.companyLogo;
    }

    public List<XhyUser> getMemberUsers() {
        return this.memberUsers;
    }

    /**
     * 自定义会员标签
     */
    public List<String> getCustomMemberTags() {
        return this.customMemberTags;
    }

    /**
     * 对外展示接口契约字段，本场景不使用，避免序列化前端
     */
    public List<FormFieldBo> getFormAnswers() {
        return this.formAnswers;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setOfferId(final Long offerId) {
        this.offerId = offerId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setWxAvatar(final String wxAvatar) {
        this.wxAvatar = wxAvatar;
    }

    public void setOwnAvatar(final String ownAvatar) {
        this.ownAvatar = ownAvatar;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setIdPhoto(final String idPhoto) {
        this.idPhoto = idPhoto;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setBranchName(final String branchName) {
        this.branchName = branchName;
    }

    public void setJoinTime(final Date joinTime) {
        this.joinTime = joinTime;
    }

    public void setIndustryId(final Integer industryId) {
        this.industryId = industryId;
    }

    public void setMobilePrivate(final Integer mobilePrivate) {
        this.mobilePrivate = mobilePrivate;
    }

    public void setRoleCode(final String roleCode) {
        this.roleCode = roleCode;
    }

    public void setSocialDuty(final String socialDuty) {
        this.socialDuty = socialDuty;
    }

    public void setNativeCode(final String nativeCode) {
        this.nativeCode = nativeCode;
    }

    public void setNativePlace(final String nativePlace) {
        this.nativePlace = nativePlace;
    }

    public void setRegionCode(final String regionCode) {
        this.regionCode = regionCode;
    }

    public void setRegionPlace(final String regionPlace) {
        this.regionPlace = regionPlace;
    }

    public void setGender(final String gender) {
        this.gender = gender;
    }

    public void setIndustryTag(final String industryTag) {
        this.industryTag = industryTag;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setShowType(final Integer showType) {
        this.showType = showType;
    }

    public void setCompanyLogo(final String companyLogo) {
        this.companyLogo = companyLogo;
    }

    public void setMemberUsers(final List<XhyUser> memberUsers) {
        this.memberUsers = memberUsers;
    }

    /**
     * 自定义会员标签
     */
    public void setCustomMemberTags(final List<String> customMemberTags) {
        this.customMemberTags = customMemberTags;
    }

    /**
     * 对外展示接口契约字段，本场景不使用，避免序列化前端
     */
    @JsonIgnore
    public void setFormAnswers(final List<FormFieldBo> formAnswers) {
        this.formAnswers = formAnswers;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpPhoneList)) return false;
        final ZpPhoneList other = (ZpPhoneList) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$offerId = this.getOfferId();
        final Object other$offerId = other.getOfferId();
        if (this$offerId == null ? other$offerId != null : !this$offerId.equals(other$offerId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$industryId = this.getIndustryId();
        final Object other$industryId = other.getIndustryId();
        if (this$industryId == null ? other$industryId != null : !this$industryId.equals(other$industryId)) return false;
        final Object this$mobilePrivate = this.getMobilePrivate();
        final Object other$mobilePrivate = other.getMobilePrivate();
        if (this$mobilePrivate == null ? other$mobilePrivate != null : !this$mobilePrivate.equals(other$mobilePrivate)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$showType = this.getShowType();
        final Object other$showType = other.getShowType();
        if (this$showType == null ? other$showType != null : !this$showType.equals(other$showType)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$wxAvatar = this.getWxAvatar();
        final Object other$wxAvatar = other.getWxAvatar();
        if (this$wxAvatar == null ? other$wxAvatar != null : !this$wxAvatar.equals(other$wxAvatar)) return false;
        final Object this$ownAvatar = this.getOwnAvatar();
        final Object other$ownAvatar = other.getOwnAvatar();
        if (this$ownAvatar == null ? other$ownAvatar != null : !this$ownAvatar.equals(other$ownAvatar)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$idPhoto = this.getIdPhoto();
        final Object other$idPhoto = other.getIdPhoto();
        if (this$idPhoto == null ? other$idPhoto != null : !this$idPhoto.equals(other$idPhoto)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$branchName = this.getBranchName();
        final Object other$branchName = other.getBranchName();
        if (this$branchName == null ? other$branchName != null : !this$branchName.equals(other$branchName)) return false;
        final Object this$joinTime = this.getJoinTime();
        final Object other$joinTime = other.getJoinTime();
        if (this$joinTime == null ? other$joinTime != null : !this$joinTime.equals(other$joinTime)) return false;
        final Object this$roleCode = this.getRoleCode();
        final Object other$roleCode = other.getRoleCode();
        if (this$roleCode == null ? other$roleCode != null : !this$roleCode.equals(other$roleCode)) return false;
        final Object this$socialDuty = this.getSocialDuty();
        final Object other$socialDuty = other.getSocialDuty();
        if (this$socialDuty == null ? other$socialDuty != null : !this$socialDuty.equals(other$socialDuty)) return false;
        final Object this$nativeCode = this.getNativeCode();
        final Object other$nativeCode = other.getNativeCode();
        if (this$nativeCode == null ? other$nativeCode != null : !this$nativeCode.equals(other$nativeCode)) return false;
        final Object this$nativePlace = this.getNativePlace();
        final Object other$nativePlace = other.getNativePlace();
        if (this$nativePlace == null ? other$nativePlace != null : !this$nativePlace.equals(other$nativePlace)) return false;
        final Object this$regionCode = this.getRegionCode();
        final Object other$regionCode = other.getRegionCode();
        if (this$regionCode == null ? other$regionCode != null : !this$regionCode.equals(other$regionCode)) return false;
        final Object this$regionPlace = this.getRegionPlace();
        final Object other$regionPlace = other.getRegionPlace();
        if (this$regionPlace == null ? other$regionPlace != null : !this$regionPlace.equals(other$regionPlace)) return false;
        final Object this$gender = this.getGender();
        final Object other$gender = other.getGender();
        if (this$gender == null ? other$gender != null : !this$gender.equals(other$gender)) return false;
        final Object this$industryTag = this.getIndustryTag();
        final Object other$industryTag = other.getIndustryTag();
        if (this$industryTag == null ? other$industryTag != null : !this$industryTag.equals(other$industryTag)) return false;
        final Object this$companyLogo = this.getCompanyLogo();
        final Object other$companyLogo = other.getCompanyLogo();
        if (this$companyLogo == null ? other$companyLogo != null : !this$companyLogo.equals(other$companyLogo)) return false;
        final Object this$memberUsers = this.getMemberUsers();
        final Object other$memberUsers = other.getMemberUsers();
        if (this$memberUsers == null ? other$memberUsers != null : !this$memberUsers.equals(other$memberUsers)) return false;
        final Object this$customMemberTags = this.getCustomMemberTags();
        final Object other$customMemberTags = other.getCustomMemberTags();
        if (this$customMemberTags == null ? other$customMemberTags != null : !this$customMemberTags.equals(other$customMemberTags)) return false;
        final Object this$formAnswers = this.getFormAnswers();
        final Object other$formAnswers = other.getFormAnswers();
        if (this$formAnswers == null ? other$formAnswers != null : !this$formAnswers.equals(other$formAnswers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpPhoneList;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $offerId = this.getOfferId();
        result = result * PRIME + ($offerId == null ? 43 : $offerId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $industryId = this.getIndustryId();
        result = result * PRIME + ($industryId == null ? 43 : $industryId.hashCode());
        final Object $mobilePrivate = this.getMobilePrivate();
        result = result * PRIME + ($mobilePrivate == null ? 43 : $mobilePrivate.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $showType = this.getShowType();
        result = result * PRIME + ($showType == null ? 43 : $showType.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $wxAvatar = this.getWxAvatar();
        result = result * PRIME + ($wxAvatar == null ? 43 : $wxAvatar.hashCode());
        final Object $ownAvatar = this.getOwnAvatar();
        result = result * PRIME + ($ownAvatar == null ? 43 : $ownAvatar.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $idPhoto = this.getIdPhoto();
        result = result * PRIME + ($idPhoto == null ? 43 : $idPhoto.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $branchName = this.getBranchName();
        result = result * PRIME + ($branchName == null ? 43 : $branchName.hashCode());
        final Object $joinTime = this.getJoinTime();
        result = result * PRIME + ($joinTime == null ? 43 : $joinTime.hashCode());
        final Object $roleCode = this.getRoleCode();
        result = result * PRIME + ($roleCode == null ? 43 : $roleCode.hashCode());
        final Object $socialDuty = this.getSocialDuty();
        result = result * PRIME + ($socialDuty == null ? 43 : $socialDuty.hashCode());
        final Object $nativeCode = this.getNativeCode();
        result = result * PRIME + ($nativeCode == null ? 43 : $nativeCode.hashCode());
        final Object $nativePlace = this.getNativePlace();
        result = result * PRIME + ($nativePlace == null ? 43 : $nativePlace.hashCode());
        final Object $regionCode = this.getRegionCode();
        result = result * PRIME + ($regionCode == null ? 43 : $regionCode.hashCode());
        final Object $regionPlace = this.getRegionPlace();
        result = result * PRIME + ($regionPlace == null ? 43 : $regionPlace.hashCode());
        final Object $gender = this.getGender();
        result = result * PRIME + ($gender == null ? 43 : $gender.hashCode());
        final Object $industryTag = this.getIndustryTag();
        result = result * PRIME + ($industryTag == null ? 43 : $industryTag.hashCode());
        final Object $companyLogo = this.getCompanyLogo();
        result = result * PRIME + ($companyLogo == null ? 43 : $companyLogo.hashCode());
        final Object $memberUsers = this.getMemberUsers();
        result = result * PRIME + ($memberUsers == null ? 43 : $memberUsers.hashCode());
        final Object $customMemberTags = this.getCustomMemberTags();
        result = result * PRIME + ($customMemberTags == null ? 43 : $customMemberTags.hashCode());
        final Object $formAnswers = this.getFormAnswers();
        result = result * PRIME + ($formAnswers == null ? 43 : $formAnswers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpPhoneList(id=" + this.getId() + ", memberId=" + this.getMemberId() + ", offerId=" + this.getOfferId() + ", userId=" + this.getUserId() + ", username=" + this.getUsername() + ", companyId=" + this.getCompanyId() + ", wxAvatar=" + this.getWxAvatar() + ", ownAvatar=" + this.getOwnAvatar() + ", mobile=" + this.getMobile() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", idPhoto=" + this.getIdPhoto() + ", jobName=" + this.getJobName() + ", branchId=" + this.getBranchId() + ", branchName=" + this.getBranchName() + ", joinTime=" + this.getJoinTime() + ", industryId=" + this.getIndustryId() + ", mobilePrivate=" + this.getMobilePrivate() + ", roleCode=" + this.getRoleCode() + ", socialDuty=" + this.getSocialDuty() + ", nativeCode=" + this.getNativeCode() + ", nativePlace=" + this.getNativePlace() + ", regionCode=" + this.getRegionCode() + ", regionPlace=" + this.getRegionPlace() + ", gender=" + this.getGender() + ", industryTag=" + this.getIndustryTag() + ", memberType=" + this.getMemberType() + ", showType=" + this.getShowType() + ", companyLogo=" + this.getCompanyLogo() + ", memberUsers=" + this.getMemberUsers() + ", customMemberTags=" + this.getCustomMemberTags() + ", formAnswers=" + this.getFormAnswers() + ")";
    }
}
