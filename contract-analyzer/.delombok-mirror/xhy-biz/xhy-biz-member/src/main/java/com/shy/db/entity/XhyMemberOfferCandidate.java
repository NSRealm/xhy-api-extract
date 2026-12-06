package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;
import java.io.Serializable;
import java.util.Date;

/**
 * 任职候选名册
 */
@Table(name = "`xhy_member_offer_candidate`")
public class XhyMemberOfferCandidate implements Serializable {
    private static final long serialVersionUID = 1L;
    @Id
    @Column(name = "`id`")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 分支机构id，总会为0
     */
    @Column(name = "`branch_id`")
    private Integer branchId;
    @Column(name = "`user_id`")
    private Long userId;
    @Column(name = "`job_id`")
    private Integer jobId;
    /**
     * 关联会籍id
     */
    @Column(name = "`member_id`")
    private Long memberId;
    /**
     * 来源 1任职申请 2导入 3手工新增
     */
    @Column(name = "`source_type`")
    private Integer sourceType;
    /**
     * 来源任职申请id
     */
    @Column(name = "`apply_id`")
    private Long applyId;
    /**
     * 0待候选 1已通过 2淘汰
     */
    @Column(name = "`candidate_status`")
    private Integer candidateStatus;
    /**
     * 转正后的任职id
     */
    @Column(name = "`offer_id`")
    private Long offerId;
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private String username;
    @Transient
    private String mobile;
    @Transient
    private String companyName;
    @Transient
    private String companyJob;
    @Transient
    private String jobName;

    public XhyMemberOfferCandidate() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 分支机构id，总会为0
     */
    public Integer getBranchId() {
        return this.branchId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Integer getJobId() {
        return this.jobId;
    }

    /**
     * 关联会籍id
     */
    public Long getMemberId() {
        return this.memberId;
    }

    /**
     * 来源 1任职申请 2导入 3手工新增
     */
    public Integer getSourceType() {
        return this.sourceType;
    }

    /**
     * 来源任职申请id
     */
    public Long getApplyId() {
        return this.applyId;
    }

    /**
     * 0待候选 1已通过 2淘汰
     */
    public Integer getCandidateStatus() {
        return this.candidateStatus;
    }

    /**
     * 转正后的任职id
     */
    public Long getOfferId() {
        return this.offerId;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public String getUsername() {
        return this.username;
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

    public String getJobName() {
        return this.jobName;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 分支机构id，总会为0
     */
    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setJobId(final Integer jobId) {
        this.jobId = jobId;
    }

    /**
     * 关联会籍id
     */
    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    /**
     * 来源 1任职申请 2导入 3手工新增
     */
    public void setSourceType(final Integer sourceType) {
        this.sourceType = sourceType;
    }

    /**
     * 来源任职申请id
     */
    public void setApplyId(final Long applyId) {
        this.applyId = applyId;
    }

    /**
     * 0待候选 1已通过 2淘汰
     */
    public void setCandidateStatus(final Integer candidateStatus) {
        this.candidateStatus = candidateStatus;
    }

    /**
     * 转正后的任职id
     */
    public void setOfferId(final Long offerId) {
        this.offerId = offerId;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setUsername(final String username) {
        this.username = username;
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

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyMemberOfferCandidate)) return false;
        final XhyMemberOfferCandidate other = (XhyMemberOfferCandidate) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$sourceType = this.getSourceType();
        final Object other$sourceType = other.getSourceType();
        if (this$sourceType == null ? other$sourceType != null : !this$sourceType.equals(other$sourceType)) return false;
        final Object this$applyId = this.getApplyId();
        final Object other$applyId = other.getApplyId();
        if (this$applyId == null ? other$applyId != null : !this$applyId.equals(other$applyId)) return false;
        final Object this$candidateStatus = this.getCandidateStatus();
        final Object other$candidateStatus = other.getCandidateStatus();
        if (this$candidateStatus == null ? other$candidateStatus != null : !this$candidateStatus.equals(other$candidateStatus)) return false;
        final Object this$offerId = this.getOfferId();
        final Object other$offerId = other.getOfferId();
        if (this$offerId == null ? other$offerId != null : !this$offerId.equals(other$offerId)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyMemberOfferCandidate;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $sourceType = this.getSourceType();
        result = result * PRIME + ($sourceType == null ? 43 : $sourceType.hashCode());
        final Object $applyId = this.getApplyId();
        result = result * PRIME + ($applyId == null ? 43 : $applyId.hashCode());
        final Object $candidateStatus = this.getCandidateStatus();
        result = result * PRIME + ($candidateStatus == null ? 43 : $candidateStatus.hashCode());
        final Object $offerId = this.getOfferId();
        result = result * PRIME + ($offerId == null ? 43 : $offerId.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyMemberOfferCandidate(id=" + this.getId() + ", shId=" + this.getShId() + ", branchId=" + this.getBranchId() + ", userId=" + this.getUserId() + ", jobId=" + this.getJobId() + ", memberId=" + this.getMemberId() + ", sourceType=" + this.getSourceType() + ", applyId=" + this.getApplyId() + ", candidateStatus=" + this.getCandidateStatus() + ", offerId=" + this.getOfferId() + ", sortOrder=" + this.getSortOrder() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", username=" + this.getUsername() + ", mobile=" + this.getMobile() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", jobName=" + this.getJobName() + ")";
    }
}
