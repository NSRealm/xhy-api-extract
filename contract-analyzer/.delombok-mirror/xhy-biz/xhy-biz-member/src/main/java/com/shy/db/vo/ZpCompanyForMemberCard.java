package com.shy.db.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.common.annotation.Desensitization;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.DesensitizationTypeEnum;
import com.shy.db.bo.MemberCertBo;
import com.shy.common.itfc.JobNameExternalDisplay;
import org.apache.commons.lang3.StringUtils;
import java.util.List;

public class ZpCompanyForMemberCard implements JobNameExternalDisplay {
    private Long memberId;
    private Long mcId;
    private Long userId;
    private Long companyId;
    private String username;
    private String englishName;
    private String ownAvatar;
    private String idPhoto;
    @Desensitization(DesensitizationTypeEnum.MOBILE_PHONE)
    private String mobile;
    private Integer mobilePrivate;
    private String email;
    private String companyName;
    private String companyJob;
    private String workPlace;
    private String userWxacode;
    /**
     * 4.3可去
     */
    private List<ZpMyJobList> joblist;
    private String jobName;
    private String memberJobName;
    private String offerJobName;
    private String socialDuty;
    private String address;
    private Integer memberType;
    private Integer userType;
    private Integer showType;
    /**
     * 动态字段
     */
    private List<FormFieldBo> dynamicFields;
    /**
     * 名片关联的会员证书
     */
    private List<MemberCertBo> memberCerts;

    public String getOwnAvatar() {
        return StringUtils.isNotBlank(idPhoto) ? idPhoto : ownAvatar;
    }

    @JsonIgnore
    @Override
    public List<FormFieldBo> getFormAnswers() {
        return dynamicFields;
    }

    public ZpCompanyForMemberCard() {
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getMcId() {
        return this.mcId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public String getUsername() {
        return this.username;
    }

    public String getEnglishName() {
        return this.englishName;
    }

    public String getIdPhoto() {
        return this.idPhoto;
    }

    public String getMobile() {
        return this.mobile;
    }

    public Integer getMobilePrivate() {
        return this.mobilePrivate;
    }

    public String getEmail() {
        return this.email;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getWorkPlace() {
        return this.workPlace;
    }

    public String getUserWxacode() {
        return this.userWxacode;
    }

    /**
     * 4.3可去
     */
    public List<ZpMyJobList> getJoblist() {
        return this.joblist;
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getMemberJobName() {
        return this.memberJobName;
    }

    public String getOfferJobName() {
        return this.offerJobName;
    }

    public String getSocialDuty() {
        return this.socialDuty;
    }

    public String getAddress() {
        return this.address;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public Integer getUserType() {
        return this.userType;
    }

    public Integer getShowType() {
        return this.showType;
    }

    /**
     * 动态字段
     */
    public List<FormFieldBo> getDynamicFields() {
        return this.dynamicFields;
    }

    /**
     * 名片关联的会员证书
     */
    public List<MemberCertBo> getMemberCerts() {
        return this.memberCerts;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setMcId(final Long mcId) {
        this.mcId = mcId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setEnglishName(final String englishName) {
        this.englishName = englishName;
    }

    public void setOwnAvatar(final String ownAvatar) {
        this.ownAvatar = ownAvatar;
    }

    public void setIdPhoto(final String idPhoto) {
        this.idPhoto = idPhoto;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setMobilePrivate(final Integer mobilePrivate) {
        this.mobilePrivate = mobilePrivate;
    }

    public void setEmail(final String email) {
        this.email = email;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setWorkPlace(final String workPlace) {
        this.workPlace = workPlace;
    }

    public void setUserWxacode(final String userWxacode) {
        this.userWxacode = userWxacode;
    }

    /**
     * 4.3可去
     */
    public void setJoblist(final List<ZpMyJobList> joblist) {
        this.joblist = joblist;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setMemberJobName(final String memberJobName) {
        this.memberJobName = memberJobName;
    }

    public void setOfferJobName(final String offerJobName) {
        this.offerJobName = offerJobName;
    }

    public void setSocialDuty(final String socialDuty) {
        this.socialDuty = socialDuty;
    }

    public void setAddress(final String address) {
        this.address = address;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setUserType(final Integer userType) {
        this.userType = userType;
    }

    public void setShowType(final Integer showType) {
        this.showType = showType;
    }

    /**
     * 动态字段
     */
    public void setDynamicFields(final List<FormFieldBo> dynamicFields) {
        this.dynamicFields = dynamicFields;
    }

    /**
     * 名片关联的会员证书
     */
    public void setMemberCerts(final List<MemberCertBo> memberCerts) {
        this.memberCerts = memberCerts;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpCompanyForMemberCard)) return false;
        final ZpCompanyForMemberCard other = (ZpCompanyForMemberCard) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$mcId = this.getMcId();
        final Object other$mcId = other.getMcId();
        if (this$mcId == null ? other$mcId != null : !this$mcId.equals(other$mcId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$mobilePrivate = this.getMobilePrivate();
        final Object other$mobilePrivate = other.getMobilePrivate();
        if (this$mobilePrivate == null ? other$mobilePrivate != null : !this$mobilePrivate.equals(other$mobilePrivate)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$userType = this.getUserType();
        final Object other$userType = other.getUserType();
        if (this$userType == null ? other$userType != null : !this$userType.equals(other$userType)) return false;
        final Object this$showType = this.getShowType();
        final Object other$showType = other.getShowType();
        if (this$showType == null ? other$showType != null : !this$showType.equals(other$showType)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$englishName = this.getEnglishName();
        final Object other$englishName = other.getEnglishName();
        if (this$englishName == null ? other$englishName != null : !this$englishName.equals(other$englishName)) return false;
        final Object this$ownAvatar = this.getOwnAvatar();
        final Object other$ownAvatar = other.getOwnAvatar();
        if (this$ownAvatar == null ? other$ownAvatar != null : !this$ownAvatar.equals(other$ownAvatar)) return false;
        final Object this$idPhoto = this.getIdPhoto();
        final Object other$idPhoto = other.getIdPhoto();
        if (this$idPhoto == null ? other$idPhoto != null : !this$idPhoto.equals(other$idPhoto)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$email = this.getEmail();
        final Object other$email = other.getEmail();
        if (this$email == null ? other$email != null : !this$email.equals(other$email)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$workPlace = this.getWorkPlace();
        final Object other$workPlace = other.getWorkPlace();
        if (this$workPlace == null ? other$workPlace != null : !this$workPlace.equals(other$workPlace)) return false;
        final Object this$userWxacode = this.getUserWxacode();
        final Object other$userWxacode = other.getUserWxacode();
        if (this$userWxacode == null ? other$userWxacode != null : !this$userWxacode.equals(other$userWxacode)) return false;
        final Object this$joblist = this.getJoblist();
        final Object other$joblist = other.getJoblist();
        if (this$joblist == null ? other$joblist != null : !this$joblist.equals(other$joblist)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$memberJobName = this.getMemberJobName();
        final Object other$memberJobName = other.getMemberJobName();
        if (this$memberJobName == null ? other$memberJobName != null : !this$memberJobName.equals(other$memberJobName)) return false;
        final Object this$offerJobName = this.getOfferJobName();
        final Object other$offerJobName = other.getOfferJobName();
        if (this$offerJobName == null ? other$offerJobName != null : !this$offerJobName.equals(other$offerJobName)) return false;
        final Object this$socialDuty = this.getSocialDuty();
        final Object other$socialDuty = other.getSocialDuty();
        if (this$socialDuty == null ? other$socialDuty != null : !this$socialDuty.equals(other$socialDuty)) return false;
        final Object this$address = this.getAddress();
        final Object other$address = other.getAddress();
        if (this$address == null ? other$address != null : !this$address.equals(other$address)) return false;
        final Object this$dynamicFields = this.getDynamicFields();
        final Object other$dynamicFields = other.getDynamicFields();
        if (this$dynamicFields == null ? other$dynamicFields != null : !this$dynamicFields.equals(other$dynamicFields)) return false;
        final Object this$memberCerts = this.getMemberCerts();
        final Object other$memberCerts = other.getMemberCerts();
        if (this$memberCerts == null ? other$memberCerts != null : !this$memberCerts.equals(other$memberCerts)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpCompanyForMemberCard;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $mcId = this.getMcId();
        result = result * PRIME + ($mcId == null ? 43 : $mcId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $mobilePrivate = this.getMobilePrivate();
        result = result * PRIME + ($mobilePrivate == null ? 43 : $mobilePrivate.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $userType = this.getUserType();
        result = result * PRIME + ($userType == null ? 43 : $userType.hashCode());
        final Object $showType = this.getShowType();
        result = result * PRIME + ($showType == null ? 43 : $showType.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $englishName = this.getEnglishName();
        result = result * PRIME + ($englishName == null ? 43 : $englishName.hashCode());
        final Object $ownAvatar = this.getOwnAvatar();
        result = result * PRIME + ($ownAvatar == null ? 43 : $ownAvatar.hashCode());
        final Object $idPhoto = this.getIdPhoto();
        result = result * PRIME + ($idPhoto == null ? 43 : $idPhoto.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $email = this.getEmail();
        result = result * PRIME + ($email == null ? 43 : $email.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $workPlace = this.getWorkPlace();
        result = result * PRIME + ($workPlace == null ? 43 : $workPlace.hashCode());
        final Object $userWxacode = this.getUserWxacode();
        result = result * PRIME + ($userWxacode == null ? 43 : $userWxacode.hashCode());
        final Object $joblist = this.getJoblist();
        result = result * PRIME + ($joblist == null ? 43 : $joblist.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $memberJobName = this.getMemberJobName();
        result = result * PRIME + ($memberJobName == null ? 43 : $memberJobName.hashCode());
        final Object $offerJobName = this.getOfferJobName();
        result = result * PRIME + ($offerJobName == null ? 43 : $offerJobName.hashCode());
        final Object $socialDuty = this.getSocialDuty();
        result = result * PRIME + ($socialDuty == null ? 43 : $socialDuty.hashCode());
        final Object $address = this.getAddress();
        result = result * PRIME + ($address == null ? 43 : $address.hashCode());
        final Object $dynamicFields = this.getDynamicFields();
        result = result * PRIME + ($dynamicFields == null ? 43 : $dynamicFields.hashCode());
        final Object $memberCerts = this.getMemberCerts();
        result = result * PRIME + ($memberCerts == null ? 43 : $memberCerts.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpCompanyForMemberCard(memberId=" + this.getMemberId() + ", mcId=" + this.getMcId() + ", userId=" + this.getUserId() + ", companyId=" + this.getCompanyId() + ", username=" + this.getUsername() + ", englishName=" + this.getEnglishName() + ", ownAvatar=" + this.getOwnAvatar() + ", idPhoto=" + this.getIdPhoto() + ", mobile=" + this.getMobile() + ", mobilePrivate=" + this.getMobilePrivate() + ", email=" + this.getEmail() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", workPlace=" + this.getWorkPlace() + ", userWxacode=" + this.getUserWxacode() + ", joblist=" + this.getJoblist() + ", jobName=" + this.getJobName() + ", memberJobName=" + this.getMemberJobName() + ", offerJobName=" + this.getOfferJobName() + ", socialDuty=" + this.getSocialDuty() + ", address=" + this.getAddress() + ", memberType=" + this.getMemberType() + ", userType=" + this.getUserType() + ", showType=" + this.getShowType() + ", dynamicFields=" + this.getDynamicFields() + ", memberCerts=" + this.getMemberCerts() + ")";
    }
}
