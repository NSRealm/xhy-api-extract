package com.declare.entity.vo;

import java.util.Date;

/**
 * 已实际提交的流程文件，不返回其他节点的答案正文。
 */
public class ProcessDocumentVo {
    private String sourceType;
    private Long logId;
    private Long nodeId;
    private Long formId;
    private String nodeName;
    private String operateUserName;
    private String operateCompanyName;
    private Date createTime;
    private String fileUrl;

    public ProcessDocumentVo() {
    }

    public String getSourceType() {
        return this.sourceType;
    }

    public Long getLogId() {
        return this.logId;
    }

    public Long getNodeId() {
        return this.nodeId;
    }

    public Long getFormId() {
        return this.formId;
    }

    public String getNodeName() {
        return this.nodeName;
    }

    public String getOperateUserName() {
        return this.operateUserName;
    }

    public String getOperateCompanyName() {
        return this.operateCompanyName;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public String getFileUrl() {
        return this.fileUrl;
    }

    public void setSourceType(final String sourceType) {
        this.sourceType = sourceType;
    }

    public void setLogId(final Long logId) {
        this.logId = logId;
    }

    public void setNodeId(final Long nodeId) {
        this.nodeId = nodeId;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setNodeName(final String nodeName) {
        this.nodeName = nodeName;
    }

    public void setOperateUserName(final String operateUserName) {
        this.operateUserName = operateUserName;
    }

    public void setOperateCompanyName(final String operateCompanyName) {
        this.operateCompanyName = operateCompanyName;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setFileUrl(final String fileUrl) {
        this.fileUrl = fileUrl;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProcessDocumentVo)) return false;
        final ProcessDocumentVo other = (ProcessDocumentVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$logId = this.getLogId();
        final Object other$logId = other.getLogId();
        if (this$logId == null ? other$logId != null : !this$logId.equals(other$logId)) return false;
        final Object this$nodeId = this.getNodeId();
        final Object other$nodeId = other.getNodeId();
        if (this$nodeId == null ? other$nodeId != null : !this$nodeId.equals(other$nodeId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$sourceType = this.getSourceType();
        final Object other$sourceType = other.getSourceType();
        if (this$sourceType == null ? other$sourceType != null : !this$sourceType.equals(other$sourceType)) return false;
        final Object this$nodeName = this.getNodeName();
        final Object other$nodeName = other.getNodeName();
        if (this$nodeName == null ? other$nodeName != null : !this$nodeName.equals(other$nodeName)) return false;
        final Object this$operateUserName = this.getOperateUserName();
        final Object other$operateUserName = other.getOperateUserName();
        if (this$operateUserName == null ? other$operateUserName != null : !this$operateUserName.equals(other$operateUserName)) return false;
        final Object this$operateCompanyName = this.getOperateCompanyName();
        final Object other$operateCompanyName = other.getOperateCompanyName();
        if (this$operateCompanyName == null ? other$operateCompanyName != null : !this$operateCompanyName.equals(other$operateCompanyName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$fileUrl = this.getFileUrl();
        final Object other$fileUrl = other.getFileUrl();
        if (this$fileUrl == null ? other$fileUrl != null : !this$fileUrl.equals(other$fileUrl)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProcessDocumentVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $logId = this.getLogId();
        result = result * PRIME + ($logId == null ? 43 : $logId.hashCode());
        final Object $nodeId = this.getNodeId();
        result = result * PRIME + ($nodeId == null ? 43 : $nodeId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $sourceType = this.getSourceType();
        result = result * PRIME + ($sourceType == null ? 43 : $sourceType.hashCode());
        final Object $nodeName = this.getNodeName();
        result = result * PRIME + ($nodeName == null ? 43 : $nodeName.hashCode());
        final Object $operateUserName = this.getOperateUserName();
        result = result * PRIME + ($operateUserName == null ? 43 : $operateUserName.hashCode());
        final Object $operateCompanyName = this.getOperateCompanyName();
        result = result * PRIME + ($operateCompanyName == null ? 43 : $operateCompanyName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $fileUrl = this.getFileUrl();
        result = result * PRIME + ($fileUrl == null ? 43 : $fileUrl.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProcessDocumentVo(sourceType=" + this.getSourceType() + ", logId=" + this.getLogId() + ", nodeId=" + this.getNodeId() + ", formId=" + this.getFormId() + ", nodeName=" + this.getNodeName() + ", operateUserName=" + this.getOperateUserName() + ", operateCompanyName=" + this.getOperateCompanyName() + ", createTime=" + this.getCreateTime() + ", fileUrl=" + this.getFileUrl() + ")";
    }
}
