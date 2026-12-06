package com.shy.common.vo;

public class UserVo {
    private Long memberId;
    private Integer userType;
    private String mobile;
    private String username;
    private Long userId;
    private String CompanyName;
    private String CompanyJob;
    private String idCard;
    //==========项目申报申报信息=========
    private Long recordId;
    private Integer processTemplateId;
    private Long processId;
    //评审表单ID
    private Long formId;
    //评审记录ID
    private Long processLogId;
    private Integer auditStatus;
    private String auditRemark;
    private Boolean isCommented;
    private Boolean isChecker;
    private Double score;
    private String auditResultType;

    public Boolean getIsChecker() {
        return isChecker != null && isChecker;
    }

    public UserVo() {
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Integer getUserType() {
        return this.userType;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getUsername() {
        return this.username;
    }

    public Long getUserId() {
        return this.userId;
    }

    public String getCompanyName() {
        return this.CompanyName;
    }

    public String getCompanyJob() {
        return this.CompanyJob;
    }

    public String getIdCard() {
        return this.idCard;
    }

    public Long getRecordId() {
        return this.recordId;
    }

    public Integer getProcessTemplateId() {
        return this.processTemplateId;
    }

    public Long getProcessId() {
        return this.processId;
    }

    public Long getFormId() {
        return this.formId;
    }

    public Long getProcessLogId() {
        return this.processLogId;
    }

    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    public String getAuditRemark() {
        return this.auditRemark;
    }

    public Boolean getIsCommented() {
        return this.isCommented;
    }

    public Double getScore() {
        return this.score;
    }

    public String getAuditResultType() {
        return this.auditResultType;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setUserType(final Integer userType) {
        this.userType = userType;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setCompanyName(final String CompanyName) {
        this.CompanyName = CompanyName;
    }

    public void setCompanyJob(final String CompanyJob) {
        this.CompanyJob = CompanyJob;
    }

    public void setIdCard(final String idCard) {
        this.idCard = idCard;
    }

    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    public void setProcessTemplateId(final Integer processTemplateId) {
        this.processTemplateId = processTemplateId;
    }

    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setProcessLogId(final Long processLogId) {
        this.processLogId = processLogId;
    }

    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public void setAuditRemark(final String auditRemark) {
        this.auditRemark = auditRemark;
    }

    public void setIsCommented(final Boolean isCommented) {
        this.isCommented = isCommented;
    }

    public void setIsChecker(final Boolean isChecker) {
        this.isChecker = isChecker;
    }

    public void setScore(final Double score) {
        this.score = score;
    }

    public void setAuditResultType(final String auditResultType) {
        this.auditResultType = auditResultType;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof UserVo)) return false;
        final UserVo other = (UserVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$userType = this.getUserType();
        final Object other$userType = other.getUserType();
        if (this$userType == null ? other$userType != null : !this$userType.equals(other$userType)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$processTemplateId = this.getProcessTemplateId();
        final Object other$processTemplateId = other.getProcessTemplateId();
        if (this$processTemplateId == null ? other$processTemplateId != null : !this$processTemplateId.equals(other$processTemplateId)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$processLogId = this.getProcessLogId();
        final Object other$processLogId = other.getProcessLogId();
        if (this$processLogId == null ? other$processLogId != null : !this$processLogId.equals(other$processLogId)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$isCommented = this.getIsCommented();
        final Object other$isCommented = other.getIsCommented();
        if (this$isCommented == null ? other$isCommented != null : !this$isCommented.equals(other$isCommented)) return false;
        final Object this$isChecker = this.getIsChecker();
        final Object other$isChecker = other.getIsChecker();
        if (this$isChecker == null ? other$isChecker != null : !this$isChecker.equals(other$isChecker)) return false;
        final Object this$score = this.getScore();
        final Object other$score = other.getScore();
        if (this$score == null ? other$score != null : !this$score.equals(other$score)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$CompanyName = this.getCompanyName();
        final Object other$CompanyName = other.getCompanyName();
        if (this$CompanyName == null ? other$CompanyName != null : !this$CompanyName.equals(other$CompanyName)) return false;
        final Object this$CompanyJob = this.getCompanyJob();
        final Object other$CompanyJob = other.getCompanyJob();
        if (this$CompanyJob == null ? other$CompanyJob != null : !this$CompanyJob.equals(other$CompanyJob)) return false;
        final Object this$idCard = this.getIdCard();
        final Object other$idCard = other.getIdCard();
        if (this$idCard == null ? other$idCard != null : !this$idCard.equals(other$idCard)) return false;
        final Object this$auditRemark = this.getAuditRemark();
        final Object other$auditRemark = other.getAuditRemark();
        if (this$auditRemark == null ? other$auditRemark != null : !this$auditRemark.equals(other$auditRemark)) return false;
        final Object this$auditResultType = this.getAuditResultType();
        final Object other$auditResultType = other.getAuditResultType();
        if (this$auditResultType == null ? other$auditResultType != null : !this$auditResultType.equals(other$auditResultType)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof UserVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $userType = this.getUserType();
        result = result * PRIME + ($userType == null ? 43 : $userType.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $processTemplateId = this.getProcessTemplateId();
        result = result * PRIME + ($processTemplateId == null ? 43 : $processTemplateId.hashCode());
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $processLogId = this.getProcessLogId();
        result = result * PRIME + ($processLogId == null ? 43 : $processLogId.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $isCommented = this.getIsCommented();
        result = result * PRIME + ($isCommented == null ? 43 : $isCommented.hashCode());
        final Object $isChecker = this.getIsChecker();
        result = result * PRIME + ($isChecker == null ? 43 : $isChecker.hashCode());
        final Object $score = this.getScore();
        result = result * PRIME + ($score == null ? 43 : $score.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $CompanyName = this.getCompanyName();
        result = result * PRIME + ($CompanyName == null ? 43 : $CompanyName.hashCode());
        final Object $CompanyJob = this.getCompanyJob();
        result = result * PRIME + ($CompanyJob == null ? 43 : $CompanyJob.hashCode());
        final Object $idCard = this.getIdCard();
        result = result * PRIME + ($idCard == null ? 43 : $idCard.hashCode());
        final Object $auditRemark = this.getAuditRemark();
        result = result * PRIME + ($auditRemark == null ? 43 : $auditRemark.hashCode());
        final Object $auditResultType = this.getAuditResultType();
        result = result * PRIME + ($auditResultType == null ? 43 : $auditResultType.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "UserVo(memberId=" + this.getMemberId() + ", userType=" + this.getUserType() + ", mobile=" + this.getMobile() + ", username=" + this.getUsername() + ", userId=" + this.getUserId() + ", CompanyName=" + this.getCompanyName() + ", CompanyJob=" + this.getCompanyJob() + ", idCard=" + this.getIdCard() + ", recordId=" + this.getRecordId() + ", processTemplateId=" + this.getProcessTemplateId() + ", processId=" + this.getProcessId() + ", formId=" + this.getFormId() + ", processLogId=" + this.getProcessLogId() + ", auditStatus=" + this.getAuditStatus() + ", auditRemark=" + this.getAuditRemark() + ", isCommented=" + this.getIsCommented() + ", isChecker=" + this.getIsChecker() + ", score=" + this.getScore() + ", auditResultType=" + this.getAuditResultType() + ")";
    }
}
