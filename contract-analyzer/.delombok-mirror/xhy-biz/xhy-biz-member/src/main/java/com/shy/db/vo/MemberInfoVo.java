package com.shy.db.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.itfc.JobNameExternalDisplay;
import com.shy.db.bo.MemberCertBo;
import com.shy.db.entity.ZpMemberCert;
import java.util.Collections;
import java.util.Date;
import java.util.List;

public class MemberInfoVo implements JobNameExternalDisplay {
    /**
     * 会员ID
     */
    private Long memberId;
    private Long userId;
    private Long companyId;
    /**
     * 会员类型
     */
    private Integer memberType;
    /**
     * 展示类型
     */
    private Integer showType;
    /**
     * 会员编号
     */
    private String memberNo;
    /**
     * 会费到期时间
     */
    private Date expireTime;
    /**
     * 会员职务
     */
    private String jobName;
    /**
     * 单位名称
     */
    private String companyName;
    /**
     * 用户名
     */
    private String username;
    /**
     * 社会职务
     */
    private String socialDuty;
    /**
     * 单位地址
     */
    private String workPlace;
    /**
     * 单位网址
     */
    private String companyWebsite;
    /**
     * 单位简介
     */
    private String companyBrief;
    /**
     * 主营业务
     */
    private String companyProduct;
    /**
     * 会员介绍
     */
    private String memberIntroduction;
    /**
     * 名片关联证书
     */
    private List<MemberCertBo> memberCerts;
    /**
     * 动态字段
     */
    private List<FormFieldBo> dynamicFields;

    @JsonIgnore
    @Override
    public List<FormFieldBo> getFormAnswers() {
        return dynamicFields;
    }

    public MemberInfoVo() {
    }

    /**
     * 会员ID
     */
    public Long getMemberId() {
        return this.memberId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    /**
     * 会员类型
     */
    public Integer getMemberType() {
        return this.memberType;
    }

    /**
     * 展示类型
     */
    public Integer getShowType() {
        return this.showType;
    }

    /**
     * 会员编号
     */
    public String getMemberNo() {
        return this.memberNo;
    }

    /**
     * 会费到期时间
     */
    public Date getExpireTime() {
        return this.expireTime;
    }

    /**
     * 会员职务
     */
    public String getJobName() {
        return this.jobName;
    }

    /**
     * 单位名称
     */
    public String getCompanyName() {
        return this.companyName;
    }

    /**
     * 用户名
     */
    public String getUsername() {
        return this.username;
    }

    /**
     * 社会职务
     */
    public String getSocialDuty() {
        return this.socialDuty;
    }

    /**
     * 单位地址
     */
    public String getWorkPlace() {
        return this.workPlace;
    }

    /**
     * 单位网址
     */
    public String getCompanyWebsite() {
        return this.companyWebsite;
    }

    /**
     * 单位简介
     */
    public String getCompanyBrief() {
        return this.companyBrief;
    }

    /**
     * 主营业务
     */
    public String getCompanyProduct() {
        return this.companyProduct;
    }

    /**
     * 会员介绍
     */
    public String getMemberIntroduction() {
        return this.memberIntroduction;
    }

    /**
     * 名片关联证书
     */
    public List<MemberCertBo> getMemberCerts() {
        return this.memberCerts;
    }

    /**
     * 动态字段
     */
    public List<FormFieldBo> getDynamicFields() {
        return this.dynamicFields;
    }

    /**
     * 会员ID
     */
    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    /**
     * 会员类型
     */
    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    /**
     * 展示类型
     */
    public void setShowType(final Integer showType) {
        this.showType = showType;
    }

    /**
     * 会员编号
     */
    public void setMemberNo(final String memberNo) {
        this.memberNo = memberNo;
    }

    /**
     * 会费到期时间
     */
    public void setExpireTime(final Date expireTime) {
        this.expireTime = expireTime;
    }

    /**
     * 会员职务
     */
    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    /**
     * 单位名称
     */
    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    /**
     * 用户名
     */
    public void setUsername(final String username) {
        this.username = username;
    }

    /**
     * 社会职务
     */
    public void setSocialDuty(final String socialDuty) {
        this.socialDuty = socialDuty;
    }

    /**
     * 单位地址
     */
    public void setWorkPlace(final String workPlace) {
        this.workPlace = workPlace;
    }

    /**
     * 单位网址
     */
    public void setCompanyWebsite(final String companyWebsite) {
        this.companyWebsite = companyWebsite;
    }

    /**
     * 单位简介
     */
    public void setCompanyBrief(final String companyBrief) {
        this.companyBrief = companyBrief;
    }

    /**
     * 主营业务
     */
    public void setCompanyProduct(final String companyProduct) {
        this.companyProduct = companyProduct;
    }

    /**
     * 会员介绍
     */
    public void setMemberIntroduction(final String memberIntroduction) {
        this.memberIntroduction = memberIntroduction;
    }

    /**
     * 名片关联证书
     */
    public void setMemberCerts(final List<MemberCertBo> memberCerts) {
        this.memberCerts = memberCerts;
    }

    /**
     * 动态字段
     */
    public void setDynamicFields(final List<FormFieldBo> dynamicFields) {
        this.dynamicFields = dynamicFields;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberInfoVo)) return false;
        final MemberInfoVo other = (MemberInfoVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$showType = this.getShowType();
        final Object other$showType = other.getShowType();
        if (this$showType == null ? other$showType != null : !this$showType.equals(other$showType)) return false;
        final Object this$memberNo = this.getMemberNo();
        final Object other$memberNo = other.getMemberNo();
        if (this$memberNo == null ? other$memberNo != null : !this$memberNo.equals(other$memberNo)) return false;
        final Object this$expireTime = this.getExpireTime();
        final Object other$expireTime = other.getExpireTime();
        if (this$expireTime == null ? other$expireTime != null : !this$expireTime.equals(other$expireTime)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$socialDuty = this.getSocialDuty();
        final Object other$socialDuty = other.getSocialDuty();
        if (this$socialDuty == null ? other$socialDuty != null : !this$socialDuty.equals(other$socialDuty)) return false;
        final Object this$workPlace = this.getWorkPlace();
        final Object other$workPlace = other.getWorkPlace();
        if (this$workPlace == null ? other$workPlace != null : !this$workPlace.equals(other$workPlace)) return false;
        final Object this$companyWebsite = this.getCompanyWebsite();
        final Object other$companyWebsite = other.getCompanyWebsite();
        if (this$companyWebsite == null ? other$companyWebsite != null : !this$companyWebsite.equals(other$companyWebsite)) return false;
        final Object this$companyBrief = this.getCompanyBrief();
        final Object other$companyBrief = other.getCompanyBrief();
        if (this$companyBrief == null ? other$companyBrief != null : !this$companyBrief.equals(other$companyBrief)) return false;
        final Object this$companyProduct = this.getCompanyProduct();
        final Object other$companyProduct = other.getCompanyProduct();
        if (this$companyProduct == null ? other$companyProduct != null : !this$companyProduct.equals(other$companyProduct)) return false;
        final Object this$memberIntroduction = this.getMemberIntroduction();
        final Object other$memberIntroduction = other.getMemberIntroduction();
        if (this$memberIntroduction == null ? other$memberIntroduction != null : !this$memberIntroduction.equals(other$memberIntroduction)) return false;
        final Object this$memberCerts = this.getMemberCerts();
        final Object other$memberCerts = other.getMemberCerts();
        if (this$memberCerts == null ? other$memberCerts != null : !this$memberCerts.equals(other$memberCerts)) return false;
        final Object this$dynamicFields = this.getDynamicFields();
        final Object other$dynamicFields = other.getDynamicFields();
        if (this$dynamicFields == null ? other$dynamicFields != null : !this$dynamicFields.equals(other$dynamicFields)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberInfoVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $showType = this.getShowType();
        result = result * PRIME + ($showType == null ? 43 : $showType.hashCode());
        final Object $memberNo = this.getMemberNo();
        result = result * PRIME + ($memberNo == null ? 43 : $memberNo.hashCode());
        final Object $expireTime = this.getExpireTime();
        result = result * PRIME + ($expireTime == null ? 43 : $expireTime.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $socialDuty = this.getSocialDuty();
        result = result * PRIME + ($socialDuty == null ? 43 : $socialDuty.hashCode());
        final Object $workPlace = this.getWorkPlace();
        result = result * PRIME + ($workPlace == null ? 43 : $workPlace.hashCode());
        final Object $companyWebsite = this.getCompanyWebsite();
        result = result * PRIME + ($companyWebsite == null ? 43 : $companyWebsite.hashCode());
        final Object $companyBrief = this.getCompanyBrief();
        result = result * PRIME + ($companyBrief == null ? 43 : $companyBrief.hashCode());
        final Object $companyProduct = this.getCompanyProduct();
        result = result * PRIME + ($companyProduct == null ? 43 : $companyProduct.hashCode());
        final Object $memberIntroduction = this.getMemberIntroduction();
        result = result * PRIME + ($memberIntroduction == null ? 43 : $memberIntroduction.hashCode());
        final Object $memberCerts = this.getMemberCerts();
        result = result * PRIME + ($memberCerts == null ? 43 : $memberCerts.hashCode());
        final Object $dynamicFields = this.getDynamicFields();
        result = result * PRIME + ($dynamicFields == null ? 43 : $dynamicFields.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberInfoVo(memberId=" + this.getMemberId() + ", userId=" + this.getUserId() + ", companyId=" + this.getCompanyId() + ", memberType=" + this.getMemberType() + ", showType=" + this.getShowType() + ", memberNo=" + this.getMemberNo() + ", expireTime=" + this.getExpireTime() + ", jobName=" + this.getJobName() + ", companyName=" + this.getCompanyName() + ", username=" + this.getUsername() + ", socialDuty=" + this.getSocialDuty() + ", workPlace=" + this.getWorkPlace() + ", companyWebsite=" + this.getCompanyWebsite() + ", companyBrief=" + this.getCompanyBrief() + ", companyProduct=" + this.getCompanyProduct() + ", memberIntroduction=" + this.getMemberIntroduction() + ", memberCerts=" + this.getMemberCerts() + ", dynamicFields=" + this.getDynamicFields() + ")";
    }
}
