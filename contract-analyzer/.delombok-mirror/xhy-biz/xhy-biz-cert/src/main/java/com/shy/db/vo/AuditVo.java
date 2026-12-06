package com.shy.db.vo;

import com.shy.common.process.ProcessUserBo;
import java.util.Date;

/**
 * @author lxl
 * @Description 审核记录vo
 * @createTime 2023年03月22日 16:58:00
 */
public class AuditVo {
    private Long auditId;
    private Integer articleId;
    private String categoryName;
    private String certOwner;
    private String branchName;
    private String title;
    /**
     * 提交人 username
     */
    private String submitUserName;
    /**
     * 最后一次提交时间
     */
    private Date submitTime;
    /**
     * 发布状态 0:未发布 1:已发布
     */
    private Integer publishStatus;
    /**
     * 审核状态 -1:已拒绝 0:待审核 1:已通过
     */
    private Integer auditStatus;
    /**
     * 审核人 username
     */
    private String auditUserName;
    /**
     * 审核时间
     */
    private Date auditTime;
    private Date updateTime;
    private Date createTime;
    private Integer categorySn;
    private Integer branchId;
    private Long mcId;
    private Long subjectId;
    private Integer operateType;
    private Long commitUser;
    private Long auditUser;
    private Integer certType;
    /**
     * 拒绝理由
     */
    private String rejectReason;
    private Long processId;
    private ProcessUserBo processUserBo;

    public AuditVo() {
    }

    public Long getAuditId() {
        return this.auditId;
    }

    public Integer getArticleId() {
        return this.articleId;
    }

    public String getCategoryName() {
        return this.categoryName;
    }

    public String getCertOwner() {
        return this.certOwner;
    }

    public String getBranchName() {
        return this.branchName;
    }

    public String getTitle() {
        return this.title;
    }

    /**
     * 提交人 username
     */
    public String getSubmitUserName() {
        return this.submitUserName;
    }

    /**
     * 最后一次提交时间
     */
    public Date getSubmitTime() {
        return this.submitTime;
    }

    /**
     * 发布状态 0:未发布 1:已发布
     */
    public Integer getPublishStatus() {
        return this.publishStatus;
    }

    /**
     * 审核状态 -1:已拒绝 0:待审核 1:已通过
     */
    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    /**
     * 审核人 username
     */
    public String getAuditUserName() {
        return this.auditUserName;
    }

    /**
     * 审核时间
     */
    public Date getAuditTime() {
        return this.auditTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Integer getCategorySn() {
        return this.categorySn;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public Long getMcId() {
        return this.mcId;
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    public Integer getOperateType() {
        return this.operateType;
    }

    public Long getCommitUser() {
        return this.commitUser;
    }

    public Long getAuditUser() {
        return this.auditUser;
    }

    public Integer getCertType() {
        return this.certType;
    }

    /**
     * 拒绝理由
     */
    public String getRejectReason() {
        return this.rejectReason;
    }

    public Long getProcessId() {
        return this.processId;
    }

    public ProcessUserBo getProcessUserBo() {
        return this.processUserBo;
    }

    public void setAuditId(final Long auditId) {
        this.auditId = auditId;
    }

    public void setArticleId(final Integer articleId) {
        this.articleId = articleId;
    }

    public void setCategoryName(final String categoryName) {
        this.categoryName = categoryName;
    }

    public void setCertOwner(final String certOwner) {
        this.certOwner = certOwner;
    }

    public void setBranchName(final String branchName) {
        this.branchName = branchName;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 提交人 username
     */
    public void setSubmitUserName(final String submitUserName) {
        this.submitUserName = submitUserName;
    }

    /**
     * 最后一次提交时间
     */
    public void setSubmitTime(final Date submitTime) {
        this.submitTime = submitTime;
    }

    /**
     * 发布状态 0:未发布 1:已发布
     */
    public void setPublishStatus(final Integer publishStatus) {
        this.publishStatus = publishStatus;
    }

    /**
     * 审核状态 -1:已拒绝 0:待审核 1:已通过
     */
    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    /**
     * 审核人 username
     */
    public void setAuditUserName(final String auditUserName) {
        this.auditUserName = auditUserName;
    }

    /**
     * 审核时间
     */
    public void setAuditTime(final Date auditTime) {
        this.auditTime = auditTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setCategorySn(final Integer categorySn) {
        this.categorySn = categorySn;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setMcId(final Long mcId) {
        this.mcId = mcId;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    public void setOperateType(final Integer operateType) {
        this.operateType = operateType;
    }

    public void setCommitUser(final Long commitUser) {
        this.commitUser = commitUser;
    }

    public void setAuditUser(final Long auditUser) {
        this.auditUser = auditUser;
    }

    public void setCertType(final Integer certType) {
        this.certType = certType;
    }

    /**
     * 拒绝理由
     */
    public void setRejectReason(final String rejectReason) {
        this.rejectReason = rejectReason;
    }

    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    public void setProcessUserBo(final ProcessUserBo processUserBo) {
        this.processUserBo = processUserBo;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AuditVo)) return false;
        final AuditVo other = (AuditVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$auditId = this.getAuditId();
        final Object other$auditId = other.getAuditId();
        if (this$auditId == null ? other$auditId != null : !this$auditId.equals(other$auditId)) return false;
        final Object this$articleId = this.getArticleId();
        final Object other$articleId = other.getArticleId();
        if (this$articleId == null ? other$articleId != null : !this$articleId.equals(other$articleId)) return false;
        final Object this$publishStatus = this.getPublishStatus();
        final Object other$publishStatus = other.getPublishStatus();
        if (this$publishStatus == null ? other$publishStatus != null : !this$publishStatus.equals(other$publishStatus)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$categorySn = this.getCategorySn();
        final Object other$categorySn = other.getCategorySn();
        if (this$categorySn == null ? other$categorySn != null : !this$categorySn.equals(other$categorySn)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$mcId = this.getMcId();
        final Object other$mcId = other.getMcId();
        if (this$mcId == null ? other$mcId != null : !this$mcId.equals(other$mcId)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$operateType = this.getOperateType();
        final Object other$operateType = other.getOperateType();
        if (this$operateType == null ? other$operateType != null : !this$operateType.equals(other$operateType)) return false;
        final Object this$commitUser = this.getCommitUser();
        final Object other$commitUser = other.getCommitUser();
        if (this$commitUser == null ? other$commitUser != null : !this$commitUser.equals(other$commitUser)) return false;
        final Object this$auditUser = this.getAuditUser();
        final Object other$auditUser = other.getAuditUser();
        if (this$auditUser == null ? other$auditUser != null : !this$auditUser.equals(other$auditUser)) return false;
        final Object this$certType = this.getCertType();
        final Object other$certType = other.getCertType();
        if (this$certType == null ? other$certType != null : !this$certType.equals(other$certType)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$categoryName = this.getCategoryName();
        final Object other$categoryName = other.getCategoryName();
        if (this$categoryName == null ? other$categoryName != null : !this$categoryName.equals(other$categoryName)) return false;
        final Object this$certOwner = this.getCertOwner();
        final Object other$certOwner = other.getCertOwner();
        if (this$certOwner == null ? other$certOwner != null : !this$certOwner.equals(other$certOwner)) return false;
        final Object this$branchName = this.getBranchName();
        final Object other$branchName = other.getBranchName();
        if (this$branchName == null ? other$branchName != null : !this$branchName.equals(other$branchName)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$submitUserName = this.getSubmitUserName();
        final Object other$submitUserName = other.getSubmitUserName();
        if (this$submitUserName == null ? other$submitUserName != null : !this$submitUserName.equals(other$submitUserName)) return false;
        final Object this$submitTime = this.getSubmitTime();
        final Object other$submitTime = other.getSubmitTime();
        if (this$submitTime == null ? other$submitTime != null : !this$submitTime.equals(other$submitTime)) return false;
        final Object this$auditUserName = this.getAuditUserName();
        final Object other$auditUserName = other.getAuditUserName();
        if (this$auditUserName == null ? other$auditUserName != null : !this$auditUserName.equals(other$auditUserName)) return false;
        final Object this$auditTime = this.getAuditTime();
        final Object other$auditTime = other.getAuditTime();
        if (this$auditTime == null ? other$auditTime != null : !this$auditTime.equals(other$auditTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$rejectReason = this.getRejectReason();
        final Object other$rejectReason = other.getRejectReason();
        if (this$rejectReason == null ? other$rejectReason != null : !this$rejectReason.equals(other$rejectReason)) return false;
        final Object this$processUserBo = this.getProcessUserBo();
        final Object other$processUserBo = other.getProcessUserBo();
        if (this$processUserBo == null ? other$processUserBo != null : !this$processUserBo.equals(other$processUserBo)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AuditVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $auditId = this.getAuditId();
        result = result * PRIME + ($auditId == null ? 43 : $auditId.hashCode());
        final Object $articleId = this.getArticleId();
        result = result * PRIME + ($articleId == null ? 43 : $articleId.hashCode());
        final Object $publishStatus = this.getPublishStatus();
        result = result * PRIME + ($publishStatus == null ? 43 : $publishStatus.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $categorySn = this.getCategorySn();
        result = result * PRIME + ($categorySn == null ? 43 : $categorySn.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $mcId = this.getMcId();
        result = result * PRIME + ($mcId == null ? 43 : $mcId.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $operateType = this.getOperateType();
        result = result * PRIME + ($operateType == null ? 43 : $operateType.hashCode());
        final Object $commitUser = this.getCommitUser();
        result = result * PRIME + ($commitUser == null ? 43 : $commitUser.hashCode());
        final Object $auditUser = this.getAuditUser();
        result = result * PRIME + ($auditUser == null ? 43 : $auditUser.hashCode());
        final Object $certType = this.getCertType();
        result = result * PRIME + ($certType == null ? 43 : $certType.hashCode());
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $categoryName = this.getCategoryName();
        result = result * PRIME + ($categoryName == null ? 43 : $categoryName.hashCode());
        final Object $certOwner = this.getCertOwner();
        result = result * PRIME + ($certOwner == null ? 43 : $certOwner.hashCode());
        final Object $branchName = this.getBranchName();
        result = result * PRIME + ($branchName == null ? 43 : $branchName.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $submitUserName = this.getSubmitUserName();
        result = result * PRIME + ($submitUserName == null ? 43 : $submitUserName.hashCode());
        final Object $submitTime = this.getSubmitTime();
        result = result * PRIME + ($submitTime == null ? 43 : $submitTime.hashCode());
        final Object $auditUserName = this.getAuditUserName();
        result = result * PRIME + ($auditUserName == null ? 43 : $auditUserName.hashCode());
        final Object $auditTime = this.getAuditTime();
        result = result * PRIME + ($auditTime == null ? 43 : $auditTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $rejectReason = this.getRejectReason();
        result = result * PRIME + ($rejectReason == null ? 43 : $rejectReason.hashCode());
        final Object $processUserBo = this.getProcessUserBo();
        result = result * PRIME + ($processUserBo == null ? 43 : $processUserBo.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AuditVo(auditId=" + this.getAuditId() + ", articleId=" + this.getArticleId() + ", categoryName=" + this.getCategoryName() + ", certOwner=" + this.getCertOwner() + ", branchName=" + this.getBranchName() + ", title=" + this.getTitle() + ", submitUserName=" + this.getSubmitUserName() + ", submitTime=" + this.getSubmitTime() + ", publishStatus=" + this.getPublishStatus() + ", auditStatus=" + this.getAuditStatus() + ", auditUserName=" + this.getAuditUserName() + ", auditTime=" + this.getAuditTime() + ", updateTime=" + this.getUpdateTime() + ", createTime=" + this.getCreateTime() + ", categorySn=" + this.getCategorySn() + ", branchId=" + this.getBranchId() + ", mcId=" + this.getMcId() + ", subjectId=" + this.getSubjectId() + ", operateType=" + this.getOperateType() + ", commitUser=" + this.getCommitUser() + ", auditUser=" + this.getAuditUser() + ", certType=" + this.getCertType() + ", rejectReason=" + this.getRejectReason() + ", processId=" + this.getProcessId() + ", processUserBo=" + this.getProcessUserBo() + ")";
    }
}
