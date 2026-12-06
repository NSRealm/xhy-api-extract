package com.shy.db.vo;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author lxl
 * @date 2022/8/1
 * @desc
 */
public class TrainingUserVo {
    private Long id;
    private Long courseId;
    private Long suId;
    private Long userId;
    private Long memberId;
    private String username;
    private String companyName;
    private String companyJob;
    private String mobile;
    private String jobName;
    private Integer userType;
    private Date createTime;
    private Date auditTime;
    private Date expireTime;
    private Float classHours = 0.0F;
    private Double score;
    private Long mcId;
    private Boolean examinationPassed;
    private Integer registrationStatus;
    private BigDecimal cost;
    private String feeNames;
    private Long requestId;

    public Float getClassHours() {
        return classHours == null ? 0.0F : classHours;
    }

    public TrainingUserVo() {
    }

    public Long getId() {
        return this.id;
    }

    public Long getCourseId() {
        return this.courseId;
    }

    public Long getSuId() {
        return this.suId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public String getUsername() {
        return this.username;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getJobName() {
        return this.jobName;
    }

    public Integer getUserType() {
        return this.userType;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getAuditTime() {
        return this.auditTime;
    }

    public Date getExpireTime() {
        return this.expireTime;
    }

    public Double getScore() {
        return this.score;
    }

    public Long getMcId() {
        return this.mcId;
    }

    public Boolean getExaminationPassed() {
        return this.examinationPassed;
    }

    public Integer getRegistrationStatus() {
        return this.registrationStatus;
    }

    public BigDecimal getCost() {
        return this.cost;
    }

    public String getFeeNames() {
        return this.feeNames;
    }

    public Long getRequestId() {
        return this.requestId;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setCourseId(final Long courseId) {
        this.courseId = courseId;
    }

    public void setSuId(final Long suId) {
        this.suId = suId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setUserType(final Integer userType) {
        this.userType = userType;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setAuditTime(final Date auditTime) {
        this.auditTime = auditTime;
    }

    public void setExpireTime(final Date expireTime) {
        this.expireTime = expireTime;
    }

    public void setClassHours(final Float classHours) {
        this.classHours = classHours;
    }

    public void setScore(final Double score) {
        this.score = score;
    }

    public void setMcId(final Long mcId) {
        this.mcId = mcId;
    }

    public void setExaminationPassed(final Boolean examinationPassed) {
        this.examinationPassed = examinationPassed;
    }

    public void setRegistrationStatus(final Integer registrationStatus) {
        this.registrationStatus = registrationStatus;
    }

    public void setCost(final BigDecimal cost) {
        this.cost = cost;
    }

    public void setFeeNames(final String feeNames) {
        this.feeNames = feeNames;
    }

    public void setRequestId(final Long requestId) {
        this.requestId = requestId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TrainingUserVo)) return false;
        final TrainingUserVo other = (TrainingUserVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$courseId = this.getCourseId();
        final Object other$courseId = other.getCourseId();
        if (this$courseId == null ? other$courseId != null : !this$courseId.equals(other$courseId)) return false;
        final Object this$suId = this.getSuId();
        final Object other$suId = other.getSuId();
        if (this$suId == null ? other$suId != null : !this$suId.equals(other$suId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$userType = this.getUserType();
        final Object other$userType = other.getUserType();
        if (this$userType == null ? other$userType != null : !this$userType.equals(other$userType)) return false;
        final Object this$classHours = this.getClassHours();
        final Object other$classHours = other.getClassHours();
        if (this$classHours == null ? other$classHours != null : !this$classHours.equals(other$classHours)) return false;
        final Object this$score = this.getScore();
        final Object other$score = other.getScore();
        if (this$score == null ? other$score != null : !this$score.equals(other$score)) return false;
        final Object this$mcId = this.getMcId();
        final Object other$mcId = other.getMcId();
        if (this$mcId == null ? other$mcId != null : !this$mcId.equals(other$mcId)) return false;
        final Object this$examinationPassed = this.getExaminationPassed();
        final Object other$examinationPassed = other.getExaminationPassed();
        if (this$examinationPassed == null ? other$examinationPassed != null : !this$examinationPassed.equals(other$examinationPassed)) return false;
        final Object this$registrationStatus = this.getRegistrationStatus();
        final Object other$registrationStatus = other.getRegistrationStatus();
        if (this$registrationStatus == null ? other$registrationStatus != null : !this$registrationStatus.equals(other$registrationStatus)) return false;
        final Object this$requestId = this.getRequestId();
        final Object other$requestId = other.getRequestId();
        if (this$requestId == null ? other$requestId != null : !this$requestId.equals(other$requestId)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$auditTime = this.getAuditTime();
        final Object other$auditTime = other.getAuditTime();
        if (this$auditTime == null ? other$auditTime != null : !this$auditTime.equals(other$auditTime)) return false;
        final Object this$expireTime = this.getExpireTime();
        final Object other$expireTime = other.getExpireTime();
        if (this$expireTime == null ? other$expireTime != null : !this$expireTime.equals(other$expireTime)) return false;
        final Object this$cost = this.getCost();
        final Object other$cost = other.getCost();
        if (this$cost == null ? other$cost != null : !this$cost.equals(other$cost)) return false;
        final Object this$feeNames = this.getFeeNames();
        final Object other$feeNames = other.getFeeNames();
        if (this$feeNames == null ? other$feeNames != null : !this$feeNames.equals(other$feeNames)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof TrainingUserVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $courseId = this.getCourseId();
        result = result * PRIME + ($courseId == null ? 43 : $courseId.hashCode());
        final Object $suId = this.getSuId();
        result = result * PRIME + ($suId == null ? 43 : $suId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $userType = this.getUserType();
        result = result * PRIME + ($userType == null ? 43 : $userType.hashCode());
        final Object $classHours = this.getClassHours();
        result = result * PRIME + ($classHours == null ? 43 : $classHours.hashCode());
        final Object $score = this.getScore();
        result = result * PRIME + ($score == null ? 43 : $score.hashCode());
        final Object $mcId = this.getMcId();
        result = result * PRIME + ($mcId == null ? 43 : $mcId.hashCode());
        final Object $examinationPassed = this.getExaminationPassed();
        result = result * PRIME + ($examinationPassed == null ? 43 : $examinationPassed.hashCode());
        final Object $registrationStatus = this.getRegistrationStatus();
        result = result * PRIME + ($registrationStatus == null ? 43 : $registrationStatus.hashCode());
        final Object $requestId = this.getRequestId();
        result = result * PRIME + ($requestId == null ? 43 : $requestId.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $auditTime = this.getAuditTime();
        result = result * PRIME + ($auditTime == null ? 43 : $auditTime.hashCode());
        final Object $expireTime = this.getExpireTime();
        result = result * PRIME + ($expireTime == null ? 43 : $expireTime.hashCode());
        final Object $cost = this.getCost();
        result = result * PRIME + ($cost == null ? 43 : $cost.hashCode());
        final Object $feeNames = this.getFeeNames();
        result = result * PRIME + ($feeNames == null ? 43 : $feeNames.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TrainingUserVo(id=" + this.getId() + ", courseId=" + this.getCourseId() + ", suId=" + this.getSuId() + ", userId=" + this.getUserId() + ", memberId=" + this.getMemberId() + ", username=" + this.getUsername() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", mobile=" + this.getMobile() + ", jobName=" + this.getJobName() + ", userType=" + this.getUserType() + ", createTime=" + this.getCreateTime() + ", auditTime=" + this.getAuditTime() + ", expireTime=" + this.getExpireTime() + ", classHours=" + this.getClassHours() + ", score=" + this.getScore() + ", mcId=" + this.getMcId() + ", examinationPassed=" + this.getExaminationPassed() + ", registrationStatus=" + this.getRegistrationStatus() + ", cost=" + this.getCost() + ", feeNames=" + this.getFeeNames() + ", requestId=" + this.getRequestId() + ")";
    }
}
