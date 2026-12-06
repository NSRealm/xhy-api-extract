package com.shy.common.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.common.annotation.Desensitization;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.DesensitizationTypeEnum;
import com.shy.common.itfc.JobNameExternalDisplay;
import com.shy.common.itfc.ListColumnItem;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/12/6
 */
public class MemberListItem implements ListColumnItem, JobNameExternalDisplay {
    private Long memberId;
    private Long companyId;
    private Long userId;
    private Integer branchId;
    private Integer memberType;
    private String memberTags;
    private String adminName;
    private String memberName;
    private String offerInfo;
    private String offerSource;
    private Long offerId;
    private Long linkId;
    private Integer sortOrder;
    private Integer isAdmin;
    private Boolean modifyRead;
    private Boolean deleted;
    /**
     * 管理小程序使用
     */
    private String username;
    private String companyName;
    private String companyJobName;
    private String jobName;
    private String memberLevelName;
    @Desensitization(DesensitizationTypeEnum.MOBILE_PHONE)
    private String mobile;
    private String workPlace;
    private String lat;
    private String lng;
    private String regionCode;
    private Date expireTime;
    private Map<Long, List<FormAnswerItem>> fieldAnswers;
    @JsonIgnore
    private List<Long> contactIds;
    @JsonIgnore
    private List<FormFieldBo> formAnswers;

    @Override
    public Long getId() {
        return memberId;
    }

    @JsonIgnore
    @Override
    public List<FormFieldBo> getFormAnswers() {
        return formAnswers;
    }

    public MemberListItem() {
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public String getMemberTags() {
        return this.memberTags;
    }

    public String getAdminName() {
        return this.adminName;
    }

    public String getMemberName() {
        return this.memberName;
    }

    public String getOfferInfo() {
        return this.offerInfo;
    }

    public String getOfferSource() {
        return this.offerSource;
    }

    public Long getOfferId() {
        return this.offerId;
    }

    public Long getLinkId() {
        return this.linkId;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Integer getIsAdmin() {
        return this.isAdmin;
    }

    public Boolean getModifyRead() {
        return this.modifyRead;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * 管理小程序使用
     */
    public String getUsername() {
        return this.username;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJobName() {
        return this.companyJobName;
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getMemberLevelName() {
        return this.memberLevelName;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getWorkPlace() {
        return this.workPlace;
    }

    public String getLat() {
        return this.lat;
    }

    public String getLng() {
        return this.lng;
    }

    public String getRegionCode() {
        return this.regionCode;
    }

    public Date getExpireTime() {
        return this.expireTime;
    }

    public Map<Long, List<FormAnswerItem>> getFieldAnswers() {
        return this.fieldAnswers;
    }

    public List<Long> getContactIds() {
        return this.contactIds;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setMemberTags(final String memberTags) {
        this.memberTags = memberTags;
    }

    public void setAdminName(final String adminName) {
        this.adminName = adminName;
    }

    public void setMemberName(final String memberName) {
        this.memberName = memberName;
    }

    public void setOfferInfo(final String offerInfo) {
        this.offerInfo = offerInfo;
    }

    public void setOfferSource(final String offerSource) {
        this.offerSource = offerSource;
    }

    public void setOfferId(final Long offerId) {
        this.offerId = offerId;
    }

    public void setLinkId(final Long linkId) {
        this.linkId = linkId;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setIsAdmin(final Integer isAdmin) {
        this.isAdmin = isAdmin;
    }

    public void setModifyRead(final Boolean modifyRead) {
        this.modifyRead = modifyRead;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    /**
     * 管理小程序使用
     */
    public void setUsername(final String username) {
        this.username = username;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJobName(final String companyJobName) {
        this.companyJobName = companyJobName;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setMemberLevelName(final String memberLevelName) {
        this.memberLevelName = memberLevelName;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setWorkPlace(final String workPlace) {
        this.workPlace = workPlace;
    }

    public void setLat(final String lat) {
        this.lat = lat;
    }

    public void setLng(final String lng) {
        this.lng = lng;
    }

    public void setRegionCode(final String regionCode) {
        this.regionCode = regionCode;
    }

    public void setExpireTime(final Date expireTime) {
        this.expireTime = expireTime;
    }

    public void setFieldAnswers(final Map<Long, List<FormAnswerItem>> fieldAnswers) {
        this.fieldAnswers = fieldAnswers;
    }

    @JsonIgnore
    public void setContactIds(final List<Long> contactIds) {
        this.contactIds = contactIds;
    }

    @JsonIgnore
    public void setFormAnswers(final List<FormFieldBo> formAnswers) {
        this.formAnswers = formAnswers;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberListItem)) return false;
        final MemberListItem other = (MemberListItem) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$offerId = this.getOfferId();
        final Object other$offerId = other.getOfferId();
        if (this$offerId == null ? other$offerId != null : !this$offerId.equals(other$offerId)) return false;
        final Object this$linkId = this.getLinkId();
        final Object other$linkId = other.getLinkId();
        if (this$linkId == null ? other$linkId != null : !this$linkId.equals(other$linkId)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$isAdmin = this.getIsAdmin();
        final Object other$isAdmin = other.getIsAdmin();
        if (this$isAdmin == null ? other$isAdmin != null : !this$isAdmin.equals(other$isAdmin)) return false;
        final Object this$modifyRead = this.getModifyRead();
        final Object other$modifyRead = other.getModifyRead();
        if (this$modifyRead == null ? other$modifyRead != null : !this$modifyRead.equals(other$modifyRead)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$memberTags = this.getMemberTags();
        final Object other$memberTags = other.getMemberTags();
        if (this$memberTags == null ? other$memberTags != null : !this$memberTags.equals(other$memberTags)) return false;
        final Object this$adminName = this.getAdminName();
        final Object other$adminName = other.getAdminName();
        if (this$adminName == null ? other$adminName != null : !this$adminName.equals(other$adminName)) return false;
        final Object this$memberName = this.getMemberName();
        final Object other$memberName = other.getMemberName();
        if (this$memberName == null ? other$memberName != null : !this$memberName.equals(other$memberName)) return false;
        final Object this$offerInfo = this.getOfferInfo();
        final Object other$offerInfo = other.getOfferInfo();
        if (this$offerInfo == null ? other$offerInfo != null : !this$offerInfo.equals(other$offerInfo)) return false;
        final Object this$offerSource = this.getOfferSource();
        final Object other$offerSource = other.getOfferSource();
        if (this$offerSource == null ? other$offerSource != null : !this$offerSource.equals(other$offerSource)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJobName = this.getCompanyJobName();
        final Object other$companyJobName = other.getCompanyJobName();
        if (this$companyJobName == null ? other$companyJobName != null : !this$companyJobName.equals(other$companyJobName)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$memberLevelName = this.getMemberLevelName();
        final Object other$memberLevelName = other.getMemberLevelName();
        if (this$memberLevelName == null ? other$memberLevelName != null : !this$memberLevelName.equals(other$memberLevelName)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$workPlace = this.getWorkPlace();
        final Object other$workPlace = other.getWorkPlace();
        if (this$workPlace == null ? other$workPlace != null : !this$workPlace.equals(other$workPlace)) return false;
        final Object this$lat = this.getLat();
        final Object other$lat = other.getLat();
        if (this$lat == null ? other$lat != null : !this$lat.equals(other$lat)) return false;
        final Object this$lng = this.getLng();
        final Object other$lng = other.getLng();
        if (this$lng == null ? other$lng != null : !this$lng.equals(other$lng)) return false;
        final Object this$regionCode = this.getRegionCode();
        final Object other$regionCode = other.getRegionCode();
        if (this$regionCode == null ? other$regionCode != null : !this$regionCode.equals(other$regionCode)) return false;
        final Object this$expireTime = this.getExpireTime();
        final Object other$expireTime = other.getExpireTime();
        if (this$expireTime == null ? other$expireTime != null : !this$expireTime.equals(other$expireTime)) return false;
        final Object this$fieldAnswers = this.getFieldAnswers();
        final Object other$fieldAnswers = other.getFieldAnswers();
        if (this$fieldAnswers == null ? other$fieldAnswers != null : !this$fieldAnswers.equals(other$fieldAnswers)) return false;
        final Object this$contactIds = this.getContactIds();
        final Object other$contactIds = other.getContactIds();
        if (this$contactIds == null ? other$contactIds != null : !this$contactIds.equals(other$contactIds)) return false;
        final Object this$formAnswers = this.getFormAnswers();
        final Object other$formAnswers = other.getFormAnswers();
        if (this$formAnswers == null ? other$formAnswers != null : !this$formAnswers.equals(other$formAnswers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberListItem;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $offerId = this.getOfferId();
        result = result * PRIME + ($offerId == null ? 43 : $offerId.hashCode());
        final Object $linkId = this.getLinkId();
        result = result * PRIME + ($linkId == null ? 43 : $linkId.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $isAdmin = this.getIsAdmin();
        result = result * PRIME + ($isAdmin == null ? 43 : $isAdmin.hashCode());
        final Object $modifyRead = this.getModifyRead();
        result = result * PRIME + ($modifyRead == null ? 43 : $modifyRead.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $memberTags = this.getMemberTags();
        result = result * PRIME + ($memberTags == null ? 43 : $memberTags.hashCode());
        final Object $adminName = this.getAdminName();
        result = result * PRIME + ($adminName == null ? 43 : $adminName.hashCode());
        final Object $memberName = this.getMemberName();
        result = result * PRIME + ($memberName == null ? 43 : $memberName.hashCode());
        final Object $offerInfo = this.getOfferInfo();
        result = result * PRIME + ($offerInfo == null ? 43 : $offerInfo.hashCode());
        final Object $offerSource = this.getOfferSource();
        result = result * PRIME + ($offerSource == null ? 43 : $offerSource.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJobName = this.getCompanyJobName();
        result = result * PRIME + ($companyJobName == null ? 43 : $companyJobName.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $memberLevelName = this.getMemberLevelName();
        result = result * PRIME + ($memberLevelName == null ? 43 : $memberLevelName.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $workPlace = this.getWorkPlace();
        result = result * PRIME + ($workPlace == null ? 43 : $workPlace.hashCode());
        final Object $lat = this.getLat();
        result = result * PRIME + ($lat == null ? 43 : $lat.hashCode());
        final Object $lng = this.getLng();
        result = result * PRIME + ($lng == null ? 43 : $lng.hashCode());
        final Object $regionCode = this.getRegionCode();
        result = result * PRIME + ($regionCode == null ? 43 : $regionCode.hashCode());
        final Object $expireTime = this.getExpireTime();
        result = result * PRIME + ($expireTime == null ? 43 : $expireTime.hashCode());
        final Object $fieldAnswers = this.getFieldAnswers();
        result = result * PRIME + ($fieldAnswers == null ? 43 : $fieldAnswers.hashCode());
        final Object $contactIds = this.getContactIds();
        result = result * PRIME + ($contactIds == null ? 43 : $contactIds.hashCode());
        final Object $formAnswers = this.getFormAnswers();
        result = result * PRIME + ($formAnswers == null ? 43 : $formAnswers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberListItem(memberId=" + this.getMemberId() + ", companyId=" + this.getCompanyId() + ", userId=" + this.getUserId() + ", branchId=" + this.getBranchId() + ", memberType=" + this.getMemberType() + ", memberTags=" + this.getMemberTags() + ", adminName=" + this.getAdminName() + ", memberName=" + this.getMemberName() + ", offerInfo=" + this.getOfferInfo() + ", offerSource=" + this.getOfferSource() + ", offerId=" + this.getOfferId() + ", linkId=" + this.getLinkId() + ", sortOrder=" + this.getSortOrder() + ", isAdmin=" + this.getIsAdmin() + ", modifyRead=" + this.getModifyRead() + ", deleted=" + this.getDeleted() + ", username=" + this.getUsername() + ", companyName=" + this.getCompanyName() + ", companyJobName=" + this.getCompanyJobName() + ", jobName=" + this.getJobName() + ", memberLevelName=" + this.getMemberLevelName() + ", mobile=" + this.getMobile() + ", workPlace=" + this.getWorkPlace() + ", lat=" + this.getLat() + ", lng=" + this.getLng() + ", regionCode=" + this.getRegionCode() + ", expireTime=" + this.getExpireTime() + ", fieldAnswers=" + this.getFieldAnswers() + ", contactIds=" + this.getContactIds() + ", formAnswers=" + this.getFormAnswers() + ")";
    }
}
