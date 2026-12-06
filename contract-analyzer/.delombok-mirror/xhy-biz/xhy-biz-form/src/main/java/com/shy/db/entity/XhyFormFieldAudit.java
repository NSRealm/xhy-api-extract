package com.shy.db.entity;

import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.ProcessUserInfoBo;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.JsonUtils;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Table(name = "`xhy_form_field_audit`")
public class XhyFormFieldAudit extends ProcessUserInfoBo implements Serializable {
    private static final long serialVersionUID = 1L;
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 表单类型
     */
    @Column(name = "`process_type`")
    private Integer processType;
    /**
     * 流程ID
     */
    @Column(name = "`process_id`")
    private Long processId;
    /**
     * 被修改的字段ID
     */
    @Column(name = "`field_id`")
    private Long fieldId;
    /**
     * 修改的答案ID
     */
    @Column(name = "`answer_id`")
    private Long answerId;
    @Column(name = "`record_id`")
    private Long recordId;
    @Column(name = "`source_answer`")
    private String sourceAnswer;
    /**
     * 修改后的答案
     */
    @Column(name = "`new_answer`")
    private String newAnswer;
    /**
     * 0 待审核  1 审核通过 -1 审核驳回
     */
    @Column(name = "`audit_status`")
    private Integer auditStatus;
    /**
     * 审核备注
     */
    @Column(name = "`audit_remark`")
    private String auditRemark;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private String fieldName;
    @Transient
    private String paramType;
    @Transient
    private String subjectName;

    @Transient
    public String getNewAnswerShow() {
        if (CommonUtil.isNotBlank(newAnswer)) {
            List<FormAnswerItem> answerItemList = JsonUtils.jsonToList(newAnswer, FormAnswerItem.class);
            return answerItemList.stream().map(FormAnswerItem::getAnswer).collect(Collectors.joining(","));
        }
        return "";
    }

    public XhyFormFieldAudit() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 表单类型
     */
    public Integer getProcessType() {
        return this.processType;
    }

    /**
     * 流程ID
     */
    public Long getProcessId() {
        return this.processId;
    }

    /**
     * 被修改的字段ID
     */
    public Long getFieldId() {
        return this.fieldId;
    }

    /**
     * 修改的答案ID
     */
    public Long getAnswerId() {
        return this.answerId;
    }

    public Long getRecordId() {
        return this.recordId;
    }

    public String getSourceAnswer() {
        return this.sourceAnswer;
    }

    /**
     * 修改后的答案
     */
    public String getNewAnswer() {
        return this.newAnswer;
    }

    /**
     * 0 待审核  1 审核通过 -1 审核驳回
     */
    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    /**
     * 审核备注
     */
    public String getAuditRemark() {
        return this.auditRemark;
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

    public String getFieldName() {
        return this.fieldName;
    }

    public String getParamType() {
        return this.paramType;
    }

    public String getSubjectName() {
        return this.subjectName;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 表单类型
     */
    public void setProcessType(final Integer processType) {
        this.processType = processType;
    }

    /**
     * 流程ID
     */
    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    /**
     * 被修改的字段ID
     */
    public void setFieldId(final Long fieldId) {
        this.fieldId = fieldId;
    }

    /**
     * 修改的答案ID
     */
    public void setAnswerId(final Long answerId) {
        this.answerId = answerId;
    }

    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    public void setSourceAnswer(final String sourceAnswer) {
        this.sourceAnswer = sourceAnswer;
    }

    /**
     * 修改后的答案
     */
    public void setNewAnswer(final String newAnswer) {
        this.newAnswer = newAnswer;
    }

    /**
     * 0 待审核  1 审核通过 -1 审核驳回
     */
    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    /**
     * 审核备注
     */
    public void setAuditRemark(final String auditRemark) {
        this.auditRemark = auditRemark;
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

    public void setFieldName(final String fieldName) {
        this.fieldName = fieldName;
    }

    public void setParamType(final String paramType) {
        this.paramType = paramType;
    }

    public void setSubjectName(final String subjectName) {
        this.subjectName = subjectName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyFormFieldAudit)) return false;
        final XhyFormFieldAudit other = (XhyFormFieldAudit) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$processType = this.getProcessType();
        final Object other$processType = other.getProcessType();
        if (this$processType == null ? other$processType != null : !this$processType.equals(other$processType)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$fieldId = this.getFieldId();
        final Object other$fieldId = other.getFieldId();
        if (this$fieldId == null ? other$fieldId != null : !this$fieldId.equals(other$fieldId)) return false;
        final Object this$answerId = this.getAnswerId();
        final Object other$answerId = other.getAnswerId();
        if (this$answerId == null ? other$answerId != null : !this$answerId.equals(other$answerId)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$sourceAnswer = this.getSourceAnswer();
        final Object other$sourceAnswer = other.getSourceAnswer();
        if (this$sourceAnswer == null ? other$sourceAnswer != null : !this$sourceAnswer.equals(other$sourceAnswer)) return false;
        final Object this$newAnswer = this.getNewAnswer();
        final Object other$newAnswer = other.getNewAnswer();
        if (this$newAnswer == null ? other$newAnswer != null : !this$newAnswer.equals(other$newAnswer)) return false;
        final Object this$auditRemark = this.getAuditRemark();
        final Object other$auditRemark = other.getAuditRemark();
        if (this$auditRemark == null ? other$auditRemark != null : !this$auditRemark.equals(other$auditRemark)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$fieldName = this.getFieldName();
        final Object other$fieldName = other.getFieldName();
        if (this$fieldName == null ? other$fieldName != null : !this$fieldName.equals(other$fieldName)) return false;
        final Object this$paramType = this.getParamType();
        final Object other$paramType = other.getParamType();
        if (this$paramType == null ? other$paramType != null : !this$paramType.equals(other$paramType)) return false;
        final Object this$subjectName = this.getSubjectName();
        final Object other$subjectName = other.getSubjectName();
        if (this$subjectName == null ? other$subjectName != null : !this$subjectName.equals(other$subjectName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyFormFieldAudit;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $processType = this.getProcessType();
        result = result * PRIME + ($processType == null ? 43 : $processType.hashCode());
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $fieldId = this.getFieldId();
        result = result * PRIME + ($fieldId == null ? 43 : $fieldId.hashCode());
        final Object $answerId = this.getAnswerId();
        result = result * PRIME + ($answerId == null ? 43 : $answerId.hashCode());
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $sourceAnswer = this.getSourceAnswer();
        result = result * PRIME + ($sourceAnswer == null ? 43 : $sourceAnswer.hashCode());
        final Object $newAnswer = this.getNewAnswer();
        result = result * PRIME + ($newAnswer == null ? 43 : $newAnswer.hashCode());
        final Object $auditRemark = this.getAuditRemark();
        result = result * PRIME + ($auditRemark == null ? 43 : $auditRemark.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $fieldName = this.getFieldName();
        result = result * PRIME + ($fieldName == null ? 43 : $fieldName.hashCode());
        final Object $paramType = this.getParamType();
        result = result * PRIME + ($paramType == null ? 43 : $paramType.hashCode());
        final Object $subjectName = this.getSubjectName();
        result = result * PRIME + ($subjectName == null ? 43 : $subjectName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyFormFieldAudit(id=" + this.getId() + ", shId=" + this.getShId() + ", processType=" + this.getProcessType() + ", processId=" + this.getProcessId() + ", fieldId=" + this.getFieldId() + ", answerId=" + this.getAnswerId() + ", recordId=" + this.getRecordId() + ", sourceAnswer=" + this.getSourceAnswer() + ", newAnswer=" + this.getNewAnswer() + ", auditStatus=" + this.getAuditStatus() + ", auditRemark=" + this.getAuditRemark() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", fieldName=" + this.getFieldName() + ", paramType=" + this.getParamType() + ", subjectName=" + this.getSubjectName() + ")";
    }
}
