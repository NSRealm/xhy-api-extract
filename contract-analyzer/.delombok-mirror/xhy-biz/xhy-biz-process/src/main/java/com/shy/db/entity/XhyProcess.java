package com.shy.db.entity;

import com.shy.common.process.ProcessUserBo;
import com.shy.common.process.enums.ProcessStatusEnum;
import com.shy.common.process.enums.ProcessTypeEnum;
import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;
import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

@Table(name = "`xhy_process`")
public class XhyProcess implements Serializable {
    @Id
    @Column(name = "`id`")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 主体ID
     */
    @Column(name = "`subject_id`")
    private Long subjectId;
    /**
     * 主体父ID 例如项目申报ID 便于查询统计使用
     */
    @Column(name = "`parent_subject_id`")
    private Long parentSubjectId;
    /**
     * 主体类型：0 入会申请 1 项目申报
     */
    @Column(name = "`process_type`")
    private Integer processType;
    /**
     * 流程状态
     * @see ProcessStatusEnum
     */
    @Column(name = "`process_status`")
    private Integer processStatus;
    /**
     * 流程模板ID
     */
    @Column(name = "`process_template_id`")
    private Integer processTemplateId;
    /**
     * 当前流程节点ID
     */
    @Column(name = "`node_id`")
    private Long nodeId;
    @Column(name = "`reject_remark`")
    private String rejectRemark;
    /**
     * 申请人ID
     */
    @Column(name = "`apply_user`")
    private Long applyUser;
    @Column(name = "`operate_user`")
    private Long operateUser;
    @Column(name = "`operate_user_type`")
    private String operateUserType;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private String applySubject;

    @Transient
    public String getProcessStatusShow() {
        ProcessStatusEnum statusEnum = ProcessStatusEnum.getByType(processStatus);
        return statusEnum == null ? "" : statusEnum.getDesc();
    }

    @Transient
    public String getProcessTypeShow() {
        ProcessTypeEnum typeEnum = ProcessTypeEnum.getByType(processType);
        return typeEnum.getDesc();
    }

    private static final long serialVersionUID = 1L;

    public ProcessUserBo buildUserBo() {
        ProcessUserBo userBo = new ProcessUserBo();
        userBo.setProcessId(getId());
        userBo.setSubjectId(getSubjectId());
        userBo.setRejectRemark(getRejectRemark());
        userBo.setProcessStatus(getProcessStatus());
        userBo.setNodeId(getNodeId());
        userBo.setId(operateUser);
        userBo.setType(operateUserType);
        return userBo;
    }

    public XhyProcess() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 主体ID
     */
    public Long getSubjectId() {
        return this.subjectId;
    }

    /**
     * 主体父ID 例如项目申报ID 便于查询统计使用
     */
    public Long getParentSubjectId() {
        return this.parentSubjectId;
    }

    /**
     * 主体类型：0 入会申请 1 项目申报
     */
    public Integer getProcessType() {
        return this.processType;
    }

    /**
     * 流程状态
     * @see ProcessStatusEnum
     */
    public Integer getProcessStatus() {
        return this.processStatus;
    }

    /**
     * 流程模板ID
     */
    public Integer getProcessTemplateId() {
        return this.processTemplateId;
    }

    /**
     * 当前流程节点ID
     */
    public Long getNodeId() {
        return this.nodeId;
    }

    public String getRejectRemark() {
        return this.rejectRemark;
    }

    /**
     * 申请人ID
     */
    public Long getApplyUser() {
        return this.applyUser;
    }

    public Long getOperateUser() {
        return this.operateUser;
    }

    public String getOperateUserType() {
        return this.operateUserType;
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

    public String getApplySubject() {
        return this.applySubject;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 主体ID
     */
    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    /**
     * 主体父ID 例如项目申报ID 便于查询统计使用
     */
    public void setParentSubjectId(final Long parentSubjectId) {
        this.parentSubjectId = parentSubjectId;
    }

    /**
     * 主体类型：0 入会申请 1 项目申报
     */
    public void setProcessType(final Integer processType) {
        this.processType = processType;
    }

    /**
     * 流程状态
     * @see ProcessStatusEnum
     */
    public void setProcessStatus(final Integer processStatus) {
        this.processStatus = processStatus;
    }

    /**
     * 流程模板ID
     */
    public void setProcessTemplateId(final Integer processTemplateId) {
        this.processTemplateId = processTemplateId;
    }

    /**
     * 当前流程节点ID
     */
    public void setNodeId(final Long nodeId) {
        this.nodeId = nodeId;
    }

    public void setRejectRemark(final String rejectRemark) {
        this.rejectRemark = rejectRemark;
    }

    /**
     * 申请人ID
     */
    public void setApplyUser(final Long applyUser) {
        this.applyUser = applyUser;
    }

    public void setOperateUser(final Long operateUser) {
        this.operateUser = operateUser;
    }

    public void setOperateUserType(final String operateUserType) {
        this.operateUserType = operateUserType;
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

    public void setApplySubject(final String applySubject) {
        this.applySubject = applySubject;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyProcess)) return false;
        final XhyProcess other = (XhyProcess) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$parentSubjectId = this.getParentSubjectId();
        final Object other$parentSubjectId = other.getParentSubjectId();
        if (this$parentSubjectId == null ? other$parentSubjectId != null : !this$parentSubjectId.equals(other$parentSubjectId)) return false;
        final Object this$processType = this.getProcessType();
        final Object other$processType = other.getProcessType();
        if (this$processType == null ? other$processType != null : !this$processType.equals(other$processType)) return false;
        final Object this$processStatus = this.getProcessStatus();
        final Object other$processStatus = other.getProcessStatus();
        if (this$processStatus == null ? other$processStatus != null : !this$processStatus.equals(other$processStatus)) return false;
        final Object this$processTemplateId = this.getProcessTemplateId();
        final Object other$processTemplateId = other.getProcessTemplateId();
        if (this$processTemplateId == null ? other$processTemplateId != null : !this$processTemplateId.equals(other$processTemplateId)) return false;
        final Object this$nodeId = this.getNodeId();
        final Object other$nodeId = other.getNodeId();
        if (this$nodeId == null ? other$nodeId != null : !this$nodeId.equals(other$nodeId)) return false;
        final Object this$applyUser = this.getApplyUser();
        final Object other$applyUser = other.getApplyUser();
        if (this$applyUser == null ? other$applyUser != null : !this$applyUser.equals(other$applyUser)) return false;
        final Object this$operateUser = this.getOperateUser();
        final Object other$operateUser = other.getOperateUser();
        if (this$operateUser == null ? other$operateUser != null : !this$operateUser.equals(other$operateUser)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$rejectRemark = this.getRejectRemark();
        final Object other$rejectRemark = other.getRejectRemark();
        if (this$rejectRemark == null ? other$rejectRemark != null : !this$rejectRemark.equals(other$rejectRemark)) return false;
        final Object this$operateUserType = this.getOperateUserType();
        final Object other$operateUserType = other.getOperateUserType();
        if (this$operateUserType == null ? other$operateUserType != null : !this$operateUserType.equals(other$operateUserType)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$applySubject = this.getApplySubject();
        final Object other$applySubject = other.getApplySubject();
        if (this$applySubject == null ? other$applySubject != null : !this$applySubject.equals(other$applySubject)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyProcess;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $parentSubjectId = this.getParentSubjectId();
        result = result * PRIME + ($parentSubjectId == null ? 43 : $parentSubjectId.hashCode());
        final Object $processType = this.getProcessType();
        result = result * PRIME + ($processType == null ? 43 : $processType.hashCode());
        final Object $processStatus = this.getProcessStatus();
        result = result * PRIME + ($processStatus == null ? 43 : $processStatus.hashCode());
        final Object $processTemplateId = this.getProcessTemplateId();
        result = result * PRIME + ($processTemplateId == null ? 43 : $processTemplateId.hashCode());
        final Object $nodeId = this.getNodeId();
        result = result * PRIME + ($nodeId == null ? 43 : $nodeId.hashCode());
        final Object $applyUser = this.getApplyUser();
        result = result * PRIME + ($applyUser == null ? 43 : $applyUser.hashCode());
        final Object $operateUser = this.getOperateUser();
        result = result * PRIME + ($operateUser == null ? 43 : $operateUser.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $rejectRemark = this.getRejectRemark();
        result = result * PRIME + ($rejectRemark == null ? 43 : $rejectRemark.hashCode());
        final Object $operateUserType = this.getOperateUserType();
        result = result * PRIME + ($operateUserType == null ? 43 : $operateUserType.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $applySubject = this.getApplySubject();
        result = result * PRIME + ($applySubject == null ? 43 : $applySubject.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyProcess(id=" + this.getId() + ", shId=" + this.getShId() + ", subjectId=" + this.getSubjectId() + ", parentSubjectId=" + this.getParentSubjectId() + ", processType=" + this.getProcessType() + ", processStatus=" + this.getProcessStatus() + ", processTemplateId=" + this.getProcessTemplateId() + ", nodeId=" + this.getNodeId() + ", rejectRemark=" + this.getRejectRemark() + ", applyUser=" + this.getApplyUser() + ", operateUser=" + this.getOperateUser() + ", operateUserType=" + this.getOperateUserType() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", applySubject=" + this.getApplySubject() + ")";
    }
}
