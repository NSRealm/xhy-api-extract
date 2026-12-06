package com.declare.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Date;

/**
 * MMS 单位审核汇总表配置：一个配了模版的单位审核节点一行
 *
 * @since 2026-11-25
 */
public class CompanySummaryConfigVo {
    @Schema(description = "流程节点id")
    private Long nodeId;
    @Schema(description = "流程节点名称")
    private String nodeName;
    @Schema(description = "该节点是否配置了汇总表模版")
    private Boolean hasTemplate;
    @Schema(description = "本单位是否已提交盖章件")
    private Boolean submitted;
    @Schema(description = "盖章件文件名")
    private String fileName;
    @Schema(description = "盖章件地址")
    private String fileUrl;
    @Schema(description = "提交时间")
    private Date submitTime;

    public CompanySummaryConfigVo() {
    }

    public Long getNodeId() {
        return this.nodeId;
    }

    public String getNodeName() {
        return this.nodeName;
    }

    public Boolean getHasTemplate() {
        return this.hasTemplate;
    }

    public Boolean getSubmitted() {
        return this.submitted;
    }

    public String getFileName() {
        return this.fileName;
    }

    public String getFileUrl() {
        return this.fileUrl;
    }

    public Date getSubmitTime() {
        return this.submitTime;
    }

    public void setNodeId(final Long nodeId) {
        this.nodeId = nodeId;
    }

    public void setNodeName(final String nodeName) {
        this.nodeName = nodeName;
    }

    public void setHasTemplate(final Boolean hasTemplate) {
        this.hasTemplate = hasTemplate;
    }

    public void setSubmitted(final Boolean submitted) {
        this.submitted = submitted;
    }

    public void setFileName(final String fileName) {
        this.fileName = fileName;
    }

    public void setFileUrl(final String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public void setSubmitTime(final Date submitTime) {
        this.submitTime = submitTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CompanySummaryConfigVo)) return false;
        final CompanySummaryConfigVo other = (CompanySummaryConfigVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$nodeId = this.getNodeId();
        final Object other$nodeId = other.getNodeId();
        if (this$nodeId == null ? other$nodeId != null : !this$nodeId.equals(other$nodeId)) return false;
        final Object this$hasTemplate = this.getHasTemplate();
        final Object other$hasTemplate = other.getHasTemplate();
        if (this$hasTemplate == null ? other$hasTemplate != null : !this$hasTemplate.equals(other$hasTemplate)) return false;
        final Object this$submitted = this.getSubmitted();
        final Object other$submitted = other.getSubmitted();
        if (this$submitted == null ? other$submitted != null : !this$submitted.equals(other$submitted)) return false;
        final Object this$nodeName = this.getNodeName();
        final Object other$nodeName = other.getNodeName();
        if (this$nodeName == null ? other$nodeName != null : !this$nodeName.equals(other$nodeName)) return false;
        final Object this$fileName = this.getFileName();
        final Object other$fileName = other.getFileName();
        if (this$fileName == null ? other$fileName != null : !this$fileName.equals(other$fileName)) return false;
        final Object this$fileUrl = this.getFileUrl();
        final Object other$fileUrl = other.getFileUrl();
        if (this$fileUrl == null ? other$fileUrl != null : !this$fileUrl.equals(other$fileUrl)) return false;
        final Object this$submitTime = this.getSubmitTime();
        final Object other$submitTime = other.getSubmitTime();
        if (this$submitTime == null ? other$submitTime != null : !this$submitTime.equals(other$submitTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CompanySummaryConfigVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $nodeId = this.getNodeId();
        result = result * PRIME + ($nodeId == null ? 43 : $nodeId.hashCode());
        final Object $hasTemplate = this.getHasTemplate();
        result = result * PRIME + ($hasTemplate == null ? 43 : $hasTemplate.hashCode());
        final Object $submitted = this.getSubmitted();
        result = result * PRIME + ($submitted == null ? 43 : $submitted.hashCode());
        final Object $nodeName = this.getNodeName();
        result = result * PRIME + ($nodeName == null ? 43 : $nodeName.hashCode());
        final Object $fileName = this.getFileName();
        result = result * PRIME + ($fileName == null ? 43 : $fileName.hashCode());
        final Object $fileUrl = this.getFileUrl();
        result = result * PRIME + ($fileUrl == null ? 43 : $fileUrl.hashCode());
        final Object $submitTime = this.getSubmitTime();
        result = result * PRIME + ($submitTime == null ? 43 : $submitTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CompanySummaryConfigVo(nodeId=" + this.getNodeId() + ", nodeName=" + this.getNodeName() + ", hasTemplate=" + this.getHasTemplate() + ", submitted=" + this.getSubmitted() + ", fileName=" + this.getFileName() + ", fileUrl=" + this.getFileUrl() + ", submitTime=" + this.getSubmitTime() + ")";
    }
}
