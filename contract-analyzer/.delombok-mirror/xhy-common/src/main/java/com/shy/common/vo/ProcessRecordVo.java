package com.shy.common.vo;

import java.util.Date;

public class ProcessRecordVo {
    private Long processId;
    /**
     * 专家分配的项目申报id
     */
    private Long subjectId;
    /**
     * 是否能编辑已评审记录
     */
    private Integer canEditor;
    private Long processLogId;
    //当前流程节点ID
    private Long nodeId;
    private Integer operateStatus;
    private String nodeName;
    private String nodeType;
    private String remark;
    private String auditResultType;
    private Long nodeFormId;
    private Integer reviewed;
    private Boolean canRollback;
    private Date createTime;
    /**
     * 单位审核日志操作人（用户 id），待审分支为空
     */
    private Long operateUser;

    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    /**
     * 专家分配的项目申报id
     */
    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    /**
     * 是否能编辑已评审记录
     */
    public void setCanEditor(final Integer canEditor) {
        this.canEditor = canEditor;
    }

    public void setProcessLogId(final Long processLogId) {
        this.processLogId = processLogId;
    }

    public void setNodeId(final Long nodeId) {
        this.nodeId = nodeId;
    }

    public void setOperateStatus(final Integer operateStatus) {
        this.operateStatus = operateStatus;
    }

    public void setNodeName(final String nodeName) {
        this.nodeName = nodeName;
    }

    public void setNodeType(final String nodeType) {
        this.nodeType = nodeType;
    }

    public void setRemark(final String remark) {
        this.remark = remark;
    }

    public void setAuditResultType(final String auditResultType) {
        this.auditResultType = auditResultType;
    }

    public void setNodeFormId(final Long nodeFormId) {
        this.nodeFormId = nodeFormId;
    }

    public void setReviewed(final Integer reviewed) {
        this.reviewed = reviewed;
    }

    public void setCanRollback(final Boolean canRollback) {
        this.canRollback = canRollback;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 单位审核日志操作人（用户 id），待审分支为空
     */
    public void setOperateUser(final Long operateUser) {
        this.operateUser = operateUser;
    }

    public Long getProcessId() {
        return this.processId;
    }

    /**
     * 专家分配的项目申报id
     */
    public Long getSubjectId() {
        return this.subjectId;
    }

    /**
     * 是否能编辑已评审记录
     */
    public Integer getCanEditor() {
        return this.canEditor;
    }

    public Long getProcessLogId() {
        return this.processLogId;
    }

    public Long getNodeId() {
        return this.nodeId;
    }

    public Integer getOperateStatus() {
        return this.operateStatus;
    }

    public String getNodeName() {
        return this.nodeName;
    }

    public String getNodeType() {
        return this.nodeType;
    }

    public String getRemark() {
        return this.remark;
    }

    public String getAuditResultType() {
        return this.auditResultType;
    }

    public Long getNodeFormId() {
        return this.nodeFormId;
    }

    public Integer getReviewed() {
        return this.reviewed;
    }

    public Boolean getCanRollback() {
        return this.canRollback;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 单位审核日志操作人（用户 id），待审分支为空
     */
    public Long getOperateUser() {
        return this.operateUser;
    }
}
