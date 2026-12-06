package com.shy.common.vo;

import java.util.Date;

/**
 * 专家查看分配给自己的申报记录数据传输类
 */
public class DeclareRecordExpertVo {
    /**
     * 申报记录id
     */
    private Long id;
    /**
     * 申报ID
     */
    private Long declareId;
    private Long processLogId;
    /**
     * 申报主题
     */
    private String title;
    /**
     * 协会id
     */
    private Integer shId;
    /**
     * 项目申报id
     */
    private Long declarationId;
    /**
     * 提交人userId
     */
    private Long userId;
    /**
     * 评审编号
     */
    private String reviewNo;
    /**
     * 评审表单id
     */
    private Long reviewForm;
    /**
     * 项目名称
     */
    private String projectName;
    /**
     * 项目类型
     */
    private String projectType;
    /**
     * 申报主体类型  1 单位 2 个人
     */
    private Integer declarationSubject;
    /**
     * 申报人
     */
    private String declarer;
    /**
     * 申报人
     */
    private String jobName;
    /**
     * 提交人
     */
    private String submitUsername;
    /**
     * 联系方式
     */
    private String submitMobile;
    /**
     * 申报联系人
     */
    private String contactName;
    /**
     * 申报联系人电话
     */
    private String contactMobile;
    /**
     * 评审状态 -1 驳回 0 待审核 1待评审 2已通过
     */
    private Integer status;
    /**
     * 驳回原因
     */
    private String rejectReason;
    /**
     * 评审意见
     */
    private String reviewOpinion;
    private Date createTime;
    private Date updateTime;
    private Boolean deleted;
    /**
     * 分配给专家的申报记录映射id
     */
    private Long recordExpertId;
    private Long recordId;
    private Long expertId;
    /**
     * 专家评审这条申报记录的状态 0 未评审 1 已评审
     */
    private Integer expertReviewStatus;
    /**
     * 流程模板ID
     */
    private Integer processTemplateId;
    /**
     * 流程实例ID
     */
    private Long processId;
    /**
     * 流程表单ID
     */
    private Long formId;

    /**
     * 申报记录id
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 申报ID
     */
    public void setDeclareId(final Long declareId) {
        this.declareId = declareId;
    }

    public void setProcessLogId(final Long processLogId) {
        this.processLogId = processLogId;
    }

    /**
     * 申报主题
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 协会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 项目申报id
     */
    public void setDeclarationId(final Long declarationId) {
        this.declarationId = declarationId;
    }

    /**
     * 提交人userId
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 评审编号
     */
    public void setReviewNo(final String reviewNo) {
        this.reviewNo = reviewNo;
    }

    /**
     * 评审表单id
     */
    public void setReviewForm(final Long reviewForm) {
        this.reviewForm = reviewForm;
    }

    /**
     * 项目名称
     */
    public void setProjectName(final String projectName) {
        this.projectName = projectName;
    }

    /**
     * 项目类型
     */
    public void setProjectType(final String projectType) {
        this.projectType = projectType;
    }

    /**
     * 申报主体类型  1 单位 2 个人
     */
    public void setDeclarationSubject(final Integer declarationSubject) {
        this.declarationSubject = declarationSubject;
    }

    /**
     * 申报人
     */
    public void setDeclarer(final String declarer) {
        this.declarer = declarer;
    }

    /**
     * 申报人
     */
    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    /**
     * 提交人
     */
    public void setSubmitUsername(final String submitUsername) {
        this.submitUsername = submitUsername;
    }

    /**
     * 联系方式
     */
    public void setSubmitMobile(final String submitMobile) {
        this.submitMobile = submitMobile;
    }

    /**
     * 申报联系人
     */
    public void setContactName(final String contactName) {
        this.contactName = contactName;
    }

    /**
     * 申报联系人电话
     */
    public void setContactMobile(final String contactMobile) {
        this.contactMobile = contactMobile;
    }

    /**
     * 评审状态 -1 驳回 0 待审核 1待评审 2已通过
     */
    public void setStatus(final Integer status) {
        this.status = status;
    }

    /**
     * 驳回原因
     */
    public void setRejectReason(final String rejectReason) {
        this.rejectReason = rejectReason;
    }

    /**
     * 评审意见
     */
    public void setReviewOpinion(final String reviewOpinion) {
        this.reviewOpinion = reviewOpinion;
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

    /**
     * 分配给专家的申报记录映射id
     */
    public void setRecordExpertId(final Long recordExpertId) {
        this.recordExpertId = recordExpertId;
    }

    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    public void setExpertId(final Long expertId) {
        this.expertId = expertId;
    }

    /**
     * 专家评审这条申报记录的状态 0 未评审 1 已评审
     */
    public void setExpertReviewStatus(final Integer expertReviewStatus) {
        this.expertReviewStatus = expertReviewStatus;
    }

    /**
     * 流程模板ID
     */
    public void setProcessTemplateId(final Integer processTemplateId) {
        this.processTemplateId = processTemplateId;
    }

    /**
     * 流程实例ID
     */
    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    /**
     * 流程表单ID
     */
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 申报记录id
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 申报ID
     */
    public Long getDeclareId() {
        return this.declareId;
    }

    public Long getProcessLogId() {
        return this.processLogId;
    }

    /**
     * 申报主题
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 协会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 项目申报id
     */
    public Long getDeclarationId() {
        return this.declarationId;
    }

    /**
     * 提交人userId
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 评审编号
     */
    public String getReviewNo() {
        return this.reviewNo;
    }

    /**
     * 评审表单id
     */
    public Long getReviewForm() {
        return this.reviewForm;
    }

    /**
     * 项目名称
     */
    public String getProjectName() {
        return this.projectName;
    }

    /**
     * 项目类型
     */
    public String getProjectType() {
        return this.projectType;
    }

    /**
     * 申报主体类型  1 单位 2 个人
     */
    public Integer getDeclarationSubject() {
        return this.declarationSubject;
    }

    /**
     * 申报人
     */
    public String getDeclarer() {
        return this.declarer;
    }

    /**
     * 申报人
     */
    public String getJobName() {
        return this.jobName;
    }

    /**
     * 提交人
     */
    public String getSubmitUsername() {
        return this.submitUsername;
    }

    /**
     * 联系方式
     */
    public String getSubmitMobile() {
        return this.submitMobile;
    }

    /**
     * 申报联系人
     */
    public String getContactName() {
        return this.contactName;
    }

    /**
     * 申报联系人电话
     */
    public String getContactMobile() {
        return this.contactMobile;
    }

    /**
     * 评审状态 -1 驳回 0 待审核 1待评审 2已通过
     */
    public Integer getStatus() {
        return this.status;
    }

    /**
     * 驳回原因
     */
    public String getRejectReason() {
        return this.rejectReason;
    }

    /**
     * 评审意见
     */
    public String getReviewOpinion() {
        return this.reviewOpinion;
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

    /**
     * 分配给专家的申报记录映射id
     */
    public Long getRecordExpertId() {
        return this.recordExpertId;
    }

    public Long getRecordId() {
        return this.recordId;
    }

    public Long getExpertId() {
        return this.expertId;
    }

    /**
     * 专家评审这条申报记录的状态 0 未评审 1 已评审
     */
    public Integer getExpertReviewStatus() {
        return this.expertReviewStatus;
    }

    /**
     * 流程模板ID
     */
    public Integer getProcessTemplateId() {
        return this.processTemplateId;
    }

    /**
     * 流程实例ID
     */
    public Long getProcessId() {
        return this.processId;
    }

    /**
     * 流程表单ID
     */
    public Long getFormId() {
        return this.formId;
    }
}
