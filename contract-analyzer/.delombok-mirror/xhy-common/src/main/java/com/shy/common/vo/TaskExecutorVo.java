package com.shy.common.vo;

import java.util.Date;

/**
 * @author lxl
 * @Description 任务执行人vo
 * @createTime 2025年01月07日 15:07:00
 */
public class TaskExecutorVo {
    private Long id;
    private Integer shId;
    private Integer memberType;
    private Long taskId;
    private Long subjectId;
    private Integer subjectType;
    private Long executeUser;
    private Long resultId;
    private Boolean executeStatus;
    /**
     * 保留 -1/0/1 原始任务状态，避免 Boolean 映射丢失“已失效”。
     */
    private Integer executeStatusCode;
    private Date finishTime;
    private Date createTime;
    private Date updateTime;
    private String jobName;
    private String memberName;
    /**
     * 会员身份：会员身份名称（如“理事单位”“副会长单位”），为空时按会员类型回退“单位会员/个人会员”；
     * 非会员用户显示“用户”。
     */
    private String memberIdentity;
    /**
     * 执行人：任务最终落实到的具体人。会员大会取会员代表人；理事会/专委会取任职人；
     * 用户组/专家组/用户取本人。取不到时为空。
     */
    private String personName;
    /**
     * 执行人手机号，用于联系催促；取不到时为空。
     */
    private String personMobile;
    private String executorName;
    /**
     * 任务来源业务：normalVote/finalCommentVote 等，供前端跳转区分。
     */
    private String sourceBizType;

    public TaskExecutorVo() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public Long getTaskId() {
        return this.taskId;
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    public Integer getSubjectType() {
        return this.subjectType;
    }

    public Long getExecuteUser() {
        return this.executeUser;
    }

    public Long getResultId() {
        return this.resultId;
    }

    public Boolean getExecuteStatus() {
        return this.executeStatus;
    }

    /**
     * 保留 -1/0/1 原始任务状态，避免 Boolean 映射丢失“已失效”。
     */
    public Integer getExecuteStatusCode() {
        return this.executeStatusCode;
    }

    public Date getFinishTime() {
        return this.finishTime;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getMemberName() {
        return this.memberName;
    }

    /**
     * 会员身份：会员身份名称（如“理事单位”“副会长单位”），为空时按会员类型回退“单位会员/个人会员”；
     * 非会员用户显示“用户”。
     */
    public String getMemberIdentity() {
        return this.memberIdentity;
    }

    /**
     * 执行人：任务最终落实到的具体人。会员大会取会员代表人；理事会/专委会取任职人；
     * 用户组/专家组/用户取本人。取不到时为空。
     */
    public String getPersonName() {
        return this.personName;
    }

    /**
     * 执行人手机号，用于联系催促；取不到时为空。
     */
    public String getPersonMobile() {
        return this.personMobile;
    }

    public String getExecutorName() {
        return this.executorName;
    }

    /**
     * 任务来源业务：normalVote/finalCommentVote 等，供前端跳转区分。
     */
    public String getSourceBizType() {
        return this.sourceBizType;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setTaskId(final Long taskId) {
        this.taskId = taskId;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    public void setSubjectType(final Integer subjectType) {
        this.subjectType = subjectType;
    }

    public void setExecuteUser(final Long executeUser) {
        this.executeUser = executeUser;
    }

    public void setResultId(final Long resultId) {
        this.resultId = resultId;
    }

    public void setExecuteStatus(final Boolean executeStatus) {
        this.executeStatus = executeStatus;
    }

    /**
     * 保留 -1/0/1 原始任务状态，避免 Boolean 映射丢失“已失效”。
     */
    public void setExecuteStatusCode(final Integer executeStatusCode) {
        this.executeStatusCode = executeStatusCode;
    }

    public void setFinishTime(final Date finishTime) {
        this.finishTime = finishTime;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setMemberName(final String memberName) {
        this.memberName = memberName;
    }

    /**
     * 会员身份：会员身份名称（如“理事单位”“副会长单位”），为空时按会员类型回退“单位会员/个人会员”；
     * 非会员用户显示“用户”。
     */
    public void setMemberIdentity(final String memberIdentity) {
        this.memberIdentity = memberIdentity;
    }

    /**
     * 执行人：任务最终落实到的具体人。会员大会取会员代表人；理事会/专委会取任职人；
     * 用户组/专家组/用户取本人。取不到时为空。
     */
    public void setPersonName(final String personName) {
        this.personName = personName;
    }

    /**
     * 执行人手机号，用于联系催促；取不到时为空。
     */
    public void setPersonMobile(final String personMobile) {
        this.personMobile = personMobile;
    }

    public void setExecutorName(final String executorName) {
        this.executorName = executorName;
    }

    /**
     * 任务来源业务：normalVote/finalCommentVote 等，供前端跳转区分。
     */
    public void setSourceBizType(final String sourceBizType) {
        this.sourceBizType = sourceBizType;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TaskExecutorVo)) return false;
        final TaskExecutorVo other = (TaskExecutorVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$taskId = this.getTaskId();
        final Object other$taskId = other.getTaskId();
        if (this$taskId == null ? other$taskId != null : !this$taskId.equals(other$taskId)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$subjectType = this.getSubjectType();
        final Object other$subjectType = other.getSubjectType();
        if (this$subjectType == null ? other$subjectType != null : !this$subjectType.equals(other$subjectType)) return false;
        final Object this$executeUser = this.getExecuteUser();
        final Object other$executeUser = other.getExecuteUser();
        if (this$executeUser == null ? other$executeUser != null : !this$executeUser.equals(other$executeUser)) return false;
        final Object this$resultId = this.getResultId();
        final Object other$resultId = other.getResultId();
        if (this$resultId == null ? other$resultId != null : !this$resultId.equals(other$resultId)) return false;
        final Object this$executeStatus = this.getExecuteStatus();
        final Object other$executeStatus = other.getExecuteStatus();
        if (this$executeStatus == null ? other$executeStatus != null : !this$executeStatus.equals(other$executeStatus)) return false;
        final Object this$executeStatusCode = this.getExecuteStatusCode();
        final Object other$executeStatusCode = other.getExecuteStatusCode();
        if (this$executeStatusCode == null ? other$executeStatusCode != null : !this$executeStatusCode.equals(other$executeStatusCode)) return false;
        final Object this$finishTime = this.getFinishTime();
        final Object other$finishTime = other.getFinishTime();
        if (this$finishTime == null ? other$finishTime != null : !this$finishTime.equals(other$finishTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$memberName = this.getMemberName();
        final Object other$memberName = other.getMemberName();
        if (this$memberName == null ? other$memberName != null : !this$memberName.equals(other$memberName)) return false;
        final Object this$memberIdentity = this.getMemberIdentity();
        final Object other$memberIdentity = other.getMemberIdentity();
        if (this$memberIdentity == null ? other$memberIdentity != null : !this$memberIdentity.equals(other$memberIdentity)) return false;
        final Object this$personName = this.getPersonName();
        final Object other$personName = other.getPersonName();
        if (this$personName == null ? other$personName != null : !this$personName.equals(other$personName)) return false;
        final Object this$personMobile = this.getPersonMobile();
        final Object other$personMobile = other.getPersonMobile();
        if (this$personMobile == null ? other$personMobile != null : !this$personMobile.equals(other$personMobile)) return false;
        final Object this$executorName = this.getExecutorName();
        final Object other$executorName = other.getExecutorName();
        if (this$executorName == null ? other$executorName != null : !this$executorName.equals(other$executorName)) return false;
        final Object this$sourceBizType = this.getSourceBizType();
        final Object other$sourceBizType = other.getSourceBizType();
        if (this$sourceBizType == null ? other$sourceBizType != null : !this$sourceBizType.equals(other$sourceBizType)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof TaskExecutorVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $taskId = this.getTaskId();
        result = result * PRIME + ($taskId == null ? 43 : $taskId.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $subjectType = this.getSubjectType();
        result = result * PRIME + ($subjectType == null ? 43 : $subjectType.hashCode());
        final Object $executeUser = this.getExecuteUser();
        result = result * PRIME + ($executeUser == null ? 43 : $executeUser.hashCode());
        final Object $resultId = this.getResultId();
        result = result * PRIME + ($resultId == null ? 43 : $resultId.hashCode());
        final Object $executeStatus = this.getExecuteStatus();
        result = result * PRIME + ($executeStatus == null ? 43 : $executeStatus.hashCode());
        final Object $executeStatusCode = this.getExecuteStatusCode();
        result = result * PRIME + ($executeStatusCode == null ? 43 : $executeStatusCode.hashCode());
        final Object $finishTime = this.getFinishTime();
        result = result * PRIME + ($finishTime == null ? 43 : $finishTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $memberName = this.getMemberName();
        result = result * PRIME + ($memberName == null ? 43 : $memberName.hashCode());
        final Object $memberIdentity = this.getMemberIdentity();
        result = result * PRIME + ($memberIdentity == null ? 43 : $memberIdentity.hashCode());
        final Object $personName = this.getPersonName();
        result = result * PRIME + ($personName == null ? 43 : $personName.hashCode());
        final Object $personMobile = this.getPersonMobile();
        result = result * PRIME + ($personMobile == null ? 43 : $personMobile.hashCode());
        final Object $executorName = this.getExecutorName();
        result = result * PRIME + ($executorName == null ? 43 : $executorName.hashCode());
        final Object $sourceBizType = this.getSourceBizType();
        result = result * PRIME + ($sourceBizType == null ? 43 : $sourceBizType.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TaskExecutorVo(id=" + this.getId() + ", shId=" + this.getShId() + ", memberType=" + this.getMemberType() + ", taskId=" + this.getTaskId() + ", subjectId=" + this.getSubjectId() + ", subjectType=" + this.getSubjectType() + ", executeUser=" + this.getExecuteUser() + ", resultId=" + this.getResultId() + ", executeStatus=" + this.getExecuteStatus() + ", executeStatusCode=" + this.getExecuteStatusCode() + ", finishTime=" + this.getFinishTime() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", jobName=" + this.getJobName() + ", memberName=" + this.getMemberName() + ", memberIdentity=" + this.getMemberIdentity() + ", personName=" + this.getPersonName() + ", personMobile=" + this.getPersonMobile() + ", executorName=" + this.getExecutorName() + ", sourceBizType=" + this.getSourceBizType() + ")";
    }
}
