package com.shy.db.vo;

import com.shy.common.annotation.Desensitization;
import com.shy.common.enums.DesensitizationTypeEnum;
import java.util.Date;

/**
 * @author PC
 */
public class ZpUserListForMap {
    /**
     * 兼容老版本 实际为memberId，version--2.6.1之前
     */
    private Long id;
    private String username;
    private String jobName;
    private String companyName;
    private String companyJobName;
    @Desensitization(DesensitizationTypeEnum.MOBILE_PHONE)
    private String mobile;
    /**
     * 兼容老版本 实际为memberId，version--2.6.1之前
     */
    private Long userId;
    private Long memberId;
    private Date joinTime;
    private Integer industryId;
    private String industryName;
    private String wxAvatar;
    private String ownAvatar;
    private String idPhoto;
    private String address;
    private String lng;
    private String lat;
    private String mainProduct;
    private Long companyId;
    private Integer isNew;
    private Integer roleCode;
    private Integer mobilePrivate;
    /**
     * 党支部名称
     */
    private String partyName;
    /**
     * 党支部书记
     */
    private Long partyUserId;
    /**
     * 党支部书记
     */
    private String partyUsername;
    /**
     * 党支部书记手机号
     */
    private String partyMobile;
    /**
     * 党员数量
     */
    private Integer partyUserNum;

    public ZpUserListForMap() {
    }

    /**
     * 兼容老版本 实际为memberId，version--2.6.1之前
     */
    public Long getId() {
        return this.id;
    }

    public String getUsername() {
        return this.username;
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJobName() {
        return this.companyJobName;
    }

    public String getMobile() {
        return this.mobile;
    }

    /**
     * 兼容老版本 实际为memberId，version--2.6.1之前
     */
    public Long getUserId() {
        return this.userId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Date getJoinTime() {
        return this.joinTime;
    }

    public Integer getIndustryId() {
        return this.industryId;
    }

    public String getIndustryName() {
        return this.industryName;
    }

    public String getWxAvatar() {
        return this.wxAvatar;
    }

    public String getOwnAvatar() {
        return this.ownAvatar;
    }

    public String getIdPhoto() {
        return this.idPhoto;
    }

    public String getAddress() {
        return this.address;
    }

    public String getLng() {
        return this.lng;
    }

    public String getLat() {
        return this.lat;
    }

    public String getMainProduct() {
        return this.mainProduct;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public Integer getIsNew() {
        return this.isNew;
    }

    public Integer getRoleCode() {
        return this.roleCode;
    }

    public Integer getMobilePrivate() {
        return this.mobilePrivate;
    }

    /**
     * 党支部名称
     */
    public String getPartyName() {
        return this.partyName;
    }

    /**
     * 党支部书记
     */
    public Long getPartyUserId() {
        return this.partyUserId;
    }

    /**
     * 党支部书记
     */
    public String getPartyUsername() {
        return this.partyUsername;
    }

    /**
     * 党支部书记手机号
     */
    public String getPartyMobile() {
        return this.partyMobile;
    }

    /**
     * 党员数量
     */
    public Integer getPartyUserNum() {
        return this.partyUserNum;
    }

    /**
     * 兼容老版本 实际为memberId，version--2.6.1之前
     */
    public void setId(final Long id) {
        this.id = id;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJobName(final String companyJobName) {
        this.companyJobName = companyJobName;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    /**
     * 兼容老版本 实际为memberId，version--2.6.1之前
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setJoinTime(final Date joinTime) {
        this.joinTime = joinTime;
    }

    public void setIndustryId(final Integer industryId) {
        this.industryId = industryId;
    }

    public void setIndustryName(final String industryName) {
        this.industryName = industryName;
    }

    public void setWxAvatar(final String wxAvatar) {
        this.wxAvatar = wxAvatar;
    }

    public void setOwnAvatar(final String ownAvatar) {
        this.ownAvatar = ownAvatar;
    }

    public void setIdPhoto(final String idPhoto) {
        this.idPhoto = idPhoto;
    }

    public void setAddress(final String address) {
        this.address = address;
    }

    public void setLng(final String lng) {
        this.lng = lng;
    }

    public void setLat(final String lat) {
        this.lat = lat;
    }

    public void setMainProduct(final String mainProduct) {
        this.mainProduct = mainProduct;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setIsNew(final Integer isNew) {
        this.isNew = isNew;
    }

    public void setRoleCode(final Integer roleCode) {
        this.roleCode = roleCode;
    }

    public void setMobilePrivate(final Integer mobilePrivate) {
        this.mobilePrivate = mobilePrivate;
    }

    /**
     * 党支部名称
     */
    public void setPartyName(final String partyName) {
        this.partyName = partyName;
    }

    /**
     * 党支部书记
     */
    public void setPartyUserId(final Long partyUserId) {
        this.partyUserId = partyUserId;
    }

    /**
     * 党支部书记
     */
    public void setPartyUsername(final String partyUsername) {
        this.partyUsername = partyUsername;
    }

    /**
     * 党支部书记手机号
     */
    public void setPartyMobile(final String partyMobile) {
        this.partyMobile = partyMobile;
    }

    /**
     * 党员数量
     */
    public void setPartyUserNum(final Integer partyUserNum) {
        this.partyUserNum = partyUserNum;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpUserListForMap)) return false;
        final ZpUserListForMap other = (ZpUserListForMap) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$industryId = this.getIndustryId();
        final Object other$industryId = other.getIndustryId();
        if (this$industryId == null ? other$industryId != null : !this$industryId.equals(other$industryId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$isNew = this.getIsNew();
        final Object other$isNew = other.getIsNew();
        if (this$isNew == null ? other$isNew != null : !this$isNew.equals(other$isNew)) return false;
        final Object this$roleCode = this.getRoleCode();
        final Object other$roleCode = other.getRoleCode();
        if (this$roleCode == null ? other$roleCode != null : !this$roleCode.equals(other$roleCode)) return false;
        final Object this$mobilePrivate = this.getMobilePrivate();
        final Object other$mobilePrivate = other.getMobilePrivate();
        if (this$mobilePrivate == null ? other$mobilePrivate != null : !this$mobilePrivate.equals(other$mobilePrivate)) return false;
        final Object this$partyUserId = this.getPartyUserId();
        final Object other$partyUserId = other.getPartyUserId();
        if (this$partyUserId == null ? other$partyUserId != null : !this$partyUserId.equals(other$partyUserId)) return false;
        final Object this$partyUserNum = this.getPartyUserNum();
        final Object other$partyUserNum = other.getPartyUserNum();
        if (this$partyUserNum == null ? other$partyUserNum != null : !this$partyUserNum.equals(other$partyUserNum)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJobName = this.getCompanyJobName();
        final Object other$companyJobName = other.getCompanyJobName();
        if (this$companyJobName == null ? other$companyJobName != null : !this$companyJobName.equals(other$companyJobName)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$joinTime = this.getJoinTime();
        final Object other$joinTime = other.getJoinTime();
        if (this$joinTime == null ? other$joinTime != null : !this$joinTime.equals(other$joinTime)) return false;
        final Object this$industryName = this.getIndustryName();
        final Object other$industryName = other.getIndustryName();
        if (this$industryName == null ? other$industryName != null : !this$industryName.equals(other$industryName)) return false;
        final Object this$wxAvatar = this.getWxAvatar();
        final Object other$wxAvatar = other.getWxAvatar();
        if (this$wxAvatar == null ? other$wxAvatar != null : !this$wxAvatar.equals(other$wxAvatar)) return false;
        final Object this$ownAvatar = this.getOwnAvatar();
        final Object other$ownAvatar = other.getOwnAvatar();
        if (this$ownAvatar == null ? other$ownAvatar != null : !this$ownAvatar.equals(other$ownAvatar)) return false;
        final Object this$idPhoto = this.getIdPhoto();
        final Object other$idPhoto = other.getIdPhoto();
        if (this$idPhoto == null ? other$idPhoto != null : !this$idPhoto.equals(other$idPhoto)) return false;
        final Object this$address = this.getAddress();
        final Object other$address = other.getAddress();
        if (this$address == null ? other$address != null : !this$address.equals(other$address)) return false;
        final Object this$lng = this.getLng();
        final Object other$lng = other.getLng();
        if (this$lng == null ? other$lng != null : !this$lng.equals(other$lng)) return false;
        final Object this$lat = this.getLat();
        final Object other$lat = other.getLat();
        if (this$lat == null ? other$lat != null : !this$lat.equals(other$lat)) return false;
        final Object this$mainProduct = this.getMainProduct();
        final Object other$mainProduct = other.getMainProduct();
        if (this$mainProduct == null ? other$mainProduct != null : !this$mainProduct.equals(other$mainProduct)) return false;
        final Object this$partyName = this.getPartyName();
        final Object other$partyName = other.getPartyName();
        if (this$partyName == null ? other$partyName != null : !this$partyName.equals(other$partyName)) return false;
        final Object this$partyUsername = this.getPartyUsername();
        final Object other$partyUsername = other.getPartyUsername();
        if (this$partyUsername == null ? other$partyUsername != null : !this$partyUsername.equals(other$partyUsername)) return false;
        final Object this$partyMobile = this.getPartyMobile();
        final Object other$partyMobile = other.getPartyMobile();
        if (this$partyMobile == null ? other$partyMobile != null : !this$partyMobile.equals(other$partyMobile)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpUserListForMap;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $industryId = this.getIndustryId();
        result = result * PRIME + ($industryId == null ? 43 : $industryId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $isNew = this.getIsNew();
        result = result * PRIME + ($isNew == null ? 43 : $isNew.hashCode());
        final Object $roleCode = this.getRoleCode();
        result = result * PRIME + ($roleCode == null ? 43 : $roleCode.hashCode());
        final Object $mobilePrivate = this.getMobilePrivate();
        result = result * PRIME + ($mobilePrivate == null ? 43 : $mobilePrivate.hashCode());
        final Object $partyUserId = this.getPartyUserId();
        result = result * PRIME + ($partyUserId == null ? 43 : $partyUserId.hashCode());
        final Object $partyUserNum = this.getPartyUserNum();
        result = result * PRIME + ($partyUserNum == null ? 43 : $partyUserNum.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJobName = this.getCompanyJobName();
        result = result * PRIME + ($companyJobName == null ? 43 : $companyJobName.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $joinTime = this.getJoinTime();
        result = result * PRIME + ($joinTime == null ? 43 : $joinTime.hashCode());
        final Object $industryName = this.getIndustryName();
        result = result * PRIME + ($industryName == null ? 43 : $industryName.hashCode());
        final Object $wxAvatar = this.getWxAvatar();
        result = result * PRIME + ($wxAvatar == null ? 43 : $wxAvatar.hashCode());
        final Object $ownAvatar = this.getOwnAvatar();
        result = result * PRIME + ($ownAvatar == null ? 43 : $ownAvatar.hashCode());
        final Object $idPhoto = this.getIdPhoto();
        result = result * PRIME + ($idPhoto == null ? 43 : $idPhoto.hashCode());
        final Object $address = this.getAddress();
        result = result * PRIME + ($address == null ? 43 : $address.hashCode());
        final Object $lng = this.getLng();
        result = result * PRIME + ($lng == null ? 43 : $lng.hashCode());
        final Object $lat = this.getLat();
        result = result * PRIME + ($lat == null ? 43 : $lat.hashCode());
        final Object $mainProduct = this.getMainProduct();
        result = result * PRIME + ($mainProduct == null ? 43 : $mainProduct.hashCode());
        final Object $partyName = this.getPartyName();
        result = result * PRIME + ($partyName == null ? 43 : $partyName.hashCode());
        final Object $partyUsername = this.getPartyUsername();
        result = result * PRIME + ($partyUsername == null ? 43 : $partyUsername.hashCode());
        final Object $partyMobile = this.getPartyMobile();
        result = result * PRIME + ($partyMobile == null ? 43 : $partyMobile.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpUserListForMap(id=" + this.getId() + ", username=" + this.getUsername() + ", jobName=" + this.getJobName() + ", companyName=" + this.getCompanyName() + ", companyJobName=" + this.getCompanyJobName() + ", mobile=" + this.getMobile() + ", userId=" + this.getUserId() + ", memberId=" + this.getMemberId() + ", joinTime=" + this.getJoinTime() + ", industryId=" + this.getIndustryId() + ", industryName=" + this.getIndustryName() + ", wxAvatar=" + this.getWxAvatar() + ", ownAvatar=" + this.getOwnAvatar() + ", idPhoto=" + this.getIdPhoto() + ", address=" + this.getAddress() + ", lng=" + this.getLng() + ", lat=" + this.getLat() + ", mainProduct=" + this.getMainProduct() + ", companyId=" + this.getCompanyId() + ", isNew=" + this.getIsNew() + ", roleCode=" + this.getRoleCode() + ", mobilePrivate=" + this.getMobilePrivate() + ", partyName=" + this.getPartyName() + ", partyUserId=" + this.getPartyUserId() + ", partyUsername=" + this.getPartyUsername() + ", partyMobile=" + this.getPartyMobile() + ", partyUserNum=" + this.getPartyUserNum() + ")";
    }
}
