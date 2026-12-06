package com.shy.db.vo;

import com.shy.common.util.CommonUtil;
import com.shy.common.enums.GenderEnum;

public class ExpertExtractResultVo {
    private Long id;
    private String tagName;
    /**
     * 专家分类ID，逗号分隔，与tagName顺序对应
     */
    private String tagIds;
    private String username;
    private Long userId;
    private Long expertId;
    private String gender;
    private String genderShow;
    private String mobile;
    private String education;
    private String positionalTitles;
    private String companyName;
    private Integer status;
    private Integer drawCode;
    private String avoidReason;
    private Integer formalType;
    private String drawParty;

    public String getGenderShow() {
        return CommonUtil.isNotBlank(gender) ? GenderEnum.getByGender(gender) : "";
    }

    public ExpertExtractResultVo() {
    }

    public Long getId() {
        return this.id;
    }

    public String getTagName() {
        return this.tagName;
    }

    /**
     * 专家分类ID，逗号分隔，与tagName顺序对应
     */
    public String getTagIds() {
        return this.tagIds;
    }

    public String getUsername() {
        return this.username;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getExpertId() {
        return this.expertId;
    }

    public String getGender() {
        return this.gender;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getEducation() {
        return this.education;
    }

    public String getPositionalTitles() {
        return this.positionalTitles;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public Integer getStatus() {
        return this.status;
    }

    public Integer getDrawCode() {
        return this.drawCode;
    }

    public String getAvoidReason() {
        return this.avoidReason;
    }

    public Integer getFormalType() {
        return this.formalType;
    }

    public String getDrawParty() {
        return this.drawParty;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setTagName(final String tagName) {
        this.tagName = tagName;
    }

    /**
     * 专家分类ID，逗号分隔，与tagName顺序对应
     */
    public void setTagIds(final String tagIds) {
        this.tagIds = tagIds;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setExpertId(final Long expertId) {
        this.expertId = expertId;
    }

    public void setGender(final String gender) {
        this.gender = gender;
    }

    public void setGenderShow(final String genderShow) {
        this.genderShow = genderShow;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setEducation(final String education) {
        this.education = education;
    }

    public void setPositionalTitles(final String positionalTitles) {
        this.positionalTitles = positionalTitles;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setStatus(final Integer status) {
        this.status = status;
    }

    public void setDrawCode(final Integer drawCode) {
        this.drawCode = drawCode;
    }

    public void setAvoidReason(final String avoidReason) {
        this.avoidReason = avoidReason;
    }

    public void setFormalType(final Integer formalType) {
        this.formalType = formalType;
    }

    public void setDrawParty(final String drawParty) {
        this.drawParty = drawParty;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExpertExtractResultVo)) return false;
        final ExpertExtractResultVo other = (ExpertExtractResultVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$expertId = this.getExpertId();
        final Object other$expertId = other.getExpertId();
        if (this$expertId == null ? other$expertId != null : !this$expertId.equals(other$expertId)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$drawCode = this.getDrawCode();
        final Object other$drawCode = other.getDrawCode();
        if (this$drawCode == null ? other$drawCode != null : !this$drawCode.equals(other$drawCode)) return false;
        final Object this$formalType = this.getFormalType();
        final Object other$formalType = other.getFormalType();
        if (this$formalType == null ? other$formalType != null : !this$formalType.equals(other$formalType)) return false;
        final Object this$tagName = this.getTagName();
        final Object other$tagName = other.getTagName();
        if (this$tagName == null ? other$tagName != null : !this$tagName.equals(other$tagName)) return false;
        final Object this$tagIds = this.getTagIds();
        final Object other$tagIds = other.getTagIds();
        if (this$tagIds == null ? other$tagIds != null : !this$tagIds.equals(other$tagIds)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$gender = this.getGender();
        final Object other$gender = other.getGender();
        if (this$gender == null ? other$gender != null : !this$gender.equals(other$gender)) return false;
        final Object this$genderShow = this.getGenderShow();
        final Object other$genderShow = other.getGenderShow();
        if (this$genderShow == null ? other$genderShow != null : !this$genderShow.equals(other$genderShow)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$education = this.getEducation();
        final Object other$education = other.getEducation();
        if (this$education == null ? other$education != null : !this$education.equals(other$education)) return false;
        final Object this$positionalTitles = this.getPositionalTitles();
        final Object other$positionalTitles = other.getPositionalTitles();
        if (this$positionalTitles == null ? other$positionalTitles != null : !this$positionalTitles.equals(other$positionalTitles)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$avoidReason = this.getAvoidReason();
        final Object other$avoidReason = other.getAvoidReason();
        if (this$avoidReason == null ? other$avoidReason != null : !this$avoidReason.equals(other$avoidReason)) return false;
        final Object this$drawParty = this.getDrawParty();
        final Object other$drawParty = other.getDrawParty();
        if (this$drawParty == null ? other$drawParty != null : !this$drawParty.equals(other$drawParty)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExpertExtractResultVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $expertId = this.getExpertId();
        result = result * PRIME + ($expertId == null ? 43 : $expertId.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $drawCode = this.getDrawCode();
        result = result * PRIME + ($drawCode == null ? 43 : $drawCode.hashCode());
        final Object $formalType = this.getFormalType();
        result = result * PRIME + ($formalType == null ? 43 : $formalType.hashCode());
        final Object $tagName = this.getTagName();
        result = result * PRIME + ($tagName == null ? 43 : $tagName.hashCode());
        final Object $tagIds = this.getTagIds();
        result = result * PRIME + ($tagIds == null ? 43 : $tagIds.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $gender = this.getGender();
        result = result * PRIME + ($gender == null ? 43 : $gender.hashCode());
        final Object $genderShow = this.getGenderShow();
        result = result * PRIME + ($genderShow == null ? 43 : $genderShow.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $education = this.getEducation();
        result = result * PRIME + ($education == null ? 43 : $education.hashCode());
        final Object $positionalTitles = this.getPositionalTitles();
        result = result * PRIME + ($positionalTitles == null ? 43 : $positionalTitles.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $avoidReason = this.getAvoidReason();
        result = result * PRIME + ($avoidReason == null ? 43 : $avoidReason.hashCode());
        final Object $drawParty = this.getDrawParty();
        result = result * PRIME + ($drawParty == null ? 43 : $drawParty.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExpertExtractResultVo(id=" + this.getId() + ", tagName=" + this.getTagName() + ", tagIds=" + this.getTagIds() + ", username=" + this.getUsername() + ", userId=" + this.getUserId() + ", expertId=" + this.getExpertId() + ", gender=" + this.getGender() + ", genderShow=" + this.getGenderShow() + ", mobile=" + this.getMobile() + ", education=" + this.getEducation() + ", positionalTitles=" + this.getPositionalTitles() + ", companyName=" + this.getCompanyName() + ", status=" + this.getStatus() + ", drawCode=" + this.getDrawCode() + ", avoidReason=" + this.getAvoidReason() + ", formalType=" + this.getFormalType() + ", drawParty=" + this.getDrawParty() + ")";
    }
}
