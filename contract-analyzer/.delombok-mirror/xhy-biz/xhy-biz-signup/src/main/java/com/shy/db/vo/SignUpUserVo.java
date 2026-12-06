package com.shy.db.vo;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author lxl
 * @Description 报名用户
 * @createTime 2023年02月07日 10:29:00
 */
public class SignUpUserVo {
    private Long id;
    private Integer shId;
    private Long suId;
    private Long subjectId;
    private Long userId;
    private String title;
    private Integer type;
    private String tagName;
    private String jobName;
    private String companyName;
    private String username;
    private String companyJob;
    private String mobile;
    private String gender;
    private String ownAvatar;
    private Date registrationTime;
    private Date checkTime;
    private Integer registrationStatus;
    private Integer checkStatus;
    private Integer auditStatus;
    private BigDecimal cost;
    private Long registrationId;
    private Integer memberType;
    private Integer userType;
    private Integer feeId;
    private Integer isMember;
    private Integer payStatus;
    private Integer payType;
    private String feeNames;

    public SignUpUserVo() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getSuId() {
        return this.suId;
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public String getTitle() {
        return this.title;
    }

    public Integer getType() {
        return this.type;
    }

    public String getTagName() {
        return this.tagName;
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getUsername() {
        return this.username;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getGender() {
        return this.gender;
    }

    public String getOwnAvatar() {
        return this.ownAvatar;
    }

    public Date getRegistrationTime() {
        return this.registrationTime;
    }

    public Date getCheckTime() {
        return this.checkTime;
    }

    public Integer getRegistrationStatus() {
        return this.registrationStatus;
    }

    public Integer getCheckStatus() {
        return this.checkStatus;
    }

    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    public BigDecimal getCost() {
        return this.cost;
    }

    public Long getRegistrationId() {
        return this.registrationId;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public Integer getUserType() {
        return this.userType;
    }

    public Integer getFeeId() {
        return this.feeId;
    }

    public Integer getIsMember() {
        return this.isMember;
    }

    public Integer getPayStatus() {
        return this.payStatus;
    }

    public Integer getPayType() {
        return this.payType;
    }

    public String getFeeNames() {
        return this.feeNames;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setSuId(final Long suId) {
        this.suId = suId;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setType(final Integer type) {
        this.type = type;
    }

    public void setTagName(final String tagName) {
        this.tagName = tagName;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setGender(final String gender) {
        this.gender = gender;
    }

    public void setOwnAvatar(final String ownAvatar) {
        this.ownAvatar = ownAvatar;
    }

    public void setRegistrationTime(final Date registrationTime) {
        this.registrationTime = registrationTime;
    }

    public void setCheckTime(final Date checkTime) {
        this.checkTime = checkTime;
    }

    public void setRegistrationStatus(final Integer registrationStatus) {
        this.registrationStatus = registrationStatus;
    }

    public void setCheckStatus(final Integer checkStatus) {
        this.checkStatus = checkStatus;
    }

    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public void setCost(final BigDecimal cost) {
        this.cost = cost;
    }

    public void setRegistrationId(final Long registrationId) {
        this.registrationId = registrationId;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setUserType(final Integer userType) {
        this.userType = userType;
    }

    public void setFeeId(final Integer feeId) {
        this.feeId = feeId;
    }

    public void setIsMember(final Integer isMember) {
        this.isMember = isMember;
    }

    public void setPayStatus(final Integer payStatus) {
        this.payStatus = payStatus;
    }

    public void setPayType(final Integer payType) {
        this.payType = payType;
    }

    public void setFeeNames(final String feeNames) {
        this.feeNames = feeNames;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SignUpUserVo)) return false;
        final SignUpUserVo other = (SignUpUserVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$suId = this.getSuId();
        final Object other$suId = other.getSuId();
        if (this$suId == null ? other$suId != null : !this$suId.equals(other$suId)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$registrationStatus = this.getRegistrationStatus();
        final Object other$registrationStatus = other.getRegistrationStatus();
        if (this$registrationStatus == null ? other$registrationStatus != null : !this$registrationStatus.equals(other$registrationStatus)) return false;
        final Object this$checkStatus = this.getCheckStatus();
        final Object other$checkStatus = other.getCheckStatus();
        if (this$checkStatus == null ? other$checkStatus != null : !this$checkStatus.equals(other$checkStatus)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$registrationId = this.getRegistrationId();
        final Object other$registrationId = other.getRegistrationId();
        if (this$registrationId == null ? other$registrationId != null : !this$registrationId.equals(other$registrationId)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$userType = this.getUserType();
        final Object other$userType = other.getUserType();
        if (this$userType == null ? other$userType != null : !this$userType.equals(other$userType)) return false;
        final Object this$feeId = this.getFeeId();
        final Object other$feeId = other.getFeeId();
        if (this$feeId == null ? other$feeId != null : !this$feeId.equals(other$feeId)) return false;
        final Object this$isMember = this.getIsMember();
        final Object other$isMember = other.getIsMember();
        if (this$isMember == null ? other$isMember != null : !this$isMember.equals(other$isMember)) return false;
        final Object this$payStatus = this.getPayStatus();
        final Object other$payStatus = other.getPayStatus();
        if (this$payStatus == null ? other$payStatus != null : !this$payStatus.equals(other$payStatus)) return false;
        final Object this$payType = this.getPayType();
        final Object other$payType = other.getPayType();
        if (this$payType == null ? other$payType != null : !this$payType.equals(other$payType)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$tagName = this.getTagName();
        final Object other$tagName = other.getTagName();
        if (this$tagName == null ? other$tagName != null : !this$tagName.equals(other$tagName)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$gender = this.getGender();
        final Object other$gender = other.getGender();
        if (this$gender == null ? other$gender != null : !this$gender.equals(other$gender)) return false;
        final Object this$ownAvatar = this.getOwnAvatar();
        final Object other$ownAvatar = other.getOwnAvatar();
        if (this$ownAvatar == null ? other$ownAvatar != null : !this$ownAvatar.equals(other$ownAvatar)) return false;
        final Object this$registrationTime = this.getRegistrationTime();
        final Object other$registrationTime = other.getRegistrationTime();
        if (this$registrationTime == null ? other$registrationTime != null : !this$registrationTime.equals(other$registrationTime)) return false;
        final Object this$checkTime = this.getCheckTime();
        final Object other$checkTime = other.getCheckTime();
        if (this$checkTime == null ? other$checkTime != null : !this$checkTime.equals(other$checkTime)) return false;
        final Object this$cost = this.getCost();
        final Object other$cost = other.getCost();
        if (this$cost == null ? other$cost != null : !this$cost.equals(other$cost)) return false;
        final Object this$feeNames = this.getFeeNames();
        final Object other$feeNames = other.getFeeNames();
        if (this$feeNames == null ? other$feeNames != null : !this$feeNames.equals(other$feeNames)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SignUpUserVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $suId = this.getSuId();
        result = result * PRIME + ($suId == null ? 43 : $suId.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $registrationStatus = this.getRegistrationStatus();
        result = result * PRIME + ($registrationStatus == null ? 43 : $registrationStatus.hashCode());
        final Object $checkStatus = this.getCheckStatus();
        result = result * PRIME + ($checkStatus == null ? 43 : $checkStatus.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $registrationId = this.getRegistrationId();
        result = result * PRIME + ($registrationId == null ? 43 : $registrationId.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $userType = this.getUserType();
        result = result * PRIME + ($userType == null ? 43 : $userType.hashCode());
        final Object $feeId = this.getFeeId();
        result = result * PRIME + ($feeId == null ? 43 : $feeId.hashCode());
        final Object $isMember = this.getIsMember();
        result = result * PRIME + ($isMember == null ? 43 : $isMember.hashCode());
        final Object $payStatus = this.getPayStatus();
        result = result * PRIME + ($payStatus == null ? 43 : $payStatus.hashCode());
        final Object $payType = this.getPayType();
        result = result * PRIME + ($payType == null ? 43 : $payType.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $tagName = this.getTagName();
        result = result * PRIME + ($tagName == null ? 43 : $tagName.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $gender = this.getGender();
        result = result * PRIME + ($gender == null ? 43 : $gender.hashCode());
        final Object $ownAvatar = this.getOwnAvatar();
        result = result * PRIME + ($ownAvatar == null ? 43 : $ownAvatar.hashCode());
        final Object $registrationTime = this.getRegistrationTime();
        result = result * PRIME + ($registrationTime == null ? 43 : $registrationTime.hashCode());
        final Object $checkTime = this.getCheckTime();
        result = result * PRIME + ($checkTime == null ? 43 : $checkTime.hashCode());
        final Object $cost = this.getCost();
        result = result * PRIME + ($cost == null ? 43 : $cost.hashCode());
        final Object $feeNames = this.getFeeNames();
        result = result * PRIME + ($feeNames == null ? 43 : $feeNames.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SignUpUserVo(id=" + this.getId() + ", shId=" + this.getShId() + ", suId=" + this.getSuId() + ", subjectId=" + this.getSubjectId() + ", userId=" + this.getUserId() + ", title=" + this.getTitle() + ", type=" + this.getType() + ", tagName=" + this.getTagName() + ", jobName=" + this.getJobName() + ", companyName=" + this.getCompanyName() + ", username=" + this.getUsername() + ", companyJob=" + this.getCompanyJob() + ", mobile=" + this.getMobile() + ", gender=" + this.getGender() + ", ownAvatar=" + this.getOwnAvatar() + ", registrationTime=" + this.getRegistrationTime() + ", checkTime=" + this.getCheckTime() + ", registrationStatus=" + this.getRegistrationStatus() + ", checkStatus=" + this.getCheckStatus() + ", auditStatus=" + this.getAuditStatus() + ", cost=" + this.getCost() + ", registrationId=" + this.getRegistrationId() + ", memberType=" + this.getMemberType() + ", userType=" + this.getUserType() + ", feeId=" + this.getFeeId() + ", isMember=" + this.getIsMember() + ", payStatus=" + this.getPayStatus() + ", payType=" + this.getPayType() + ", feeNames=" + this.getFeeNames() + ")";
    }
}
