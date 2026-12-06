package com.declare.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * MMS 提交单位审核盖章汇总表
 *
 * @since 2026-11-25
 */
public class CompanySummarySubmitDto {
    @Schema(description = "项目申报id")
    private Long declarationId;
    @Schema(description = "流程节点id（type=companyAudit）")
    private Long nodeId;
    @Schema(description = "盖章件原始文件名")
    private String fileName;
    @Schema(description = "盖章件地址（COS）")
    private String fileUrl;
    @Schema(description = "审核单位id（可空；登录态带单位时忽略此值）")
    private Long companyId;

    public CompanySummarySubmitDto() {
    }

    public Long getDeclarationId() {
        return this.declarationId;
    }

    public Long getNodeId() {
        return this.nodeId;
    }

    public String getFileName() {
        return this.fileName;
    }

    public String getFileUrl() {
        return this.fileUrl;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public void setDeclarationId(final Long declarationId) {
        this.declarationId = declarationId;
    }

    public void setNodeId(final Long nodeId) {
        this.nodeId = nodeId;
    }

    public void setFileName(final String fileName) {
        this.fileName = fileName;
    }

    public void setFileUrl(final String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CompanySummarySubmitDto)) return false;
        final CompanySummarySubmitDto other = (CompanySummarySubmitDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$declarationId = this.getDeclarationId();
        final Object other$declarationId = other.getDeclarationId();
        if (this$declarationId == null ? other$declarationId != null : !this$declarationId.equals(other$declarationId)) return false;
        final Object this$nodeId = this.getNodeId();
        final Object other$nodeId = other.getNodeId();
        if (this$nodeId == null ? other$nodeId != null : !this$nodeId.equals(other$nodeId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$fileName = this.getFileName();
        final Object other$fileName = other.getFileName();
        if (this$fileName == null ? other$fileName != null : !this$fileName.equals(other$fileName)) return false;
        final Object this$fileUrl = this.getFileUrl();
        final Object other$fileUrl = other.getFileUrl();
        if (this$fileUrl == null ? other$fileUrl != null : !this$fileUrl.equals(other$fileUrl)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CompanySummarySubmitDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $declarationId = this.getDeclarationId();
        result = result * PRIME + ($declarationId == null ? 43 : $declarationId.hashCode());
        final Object $nodeId = this.getNodeId();
        result = result * PRIME + ($nodeId == null ? 43 : $nodeId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $fileName = this.getFileName();
        result = result * PRIME + ($fileName == null ? 43 : $fileName.hashCode());
        final Object $fileUrl = this.getFileUrl();
        result = result * PRIME + ($fileUrl == null ? 43 : $fileUrl.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CompanySummarySubmitDto(declarationId=" + this.getDeclarationId() + ", nodeId=" + this.getNodeId() + ", fileName=" + this.getFileName() + ", fileUrl=" + this.getFileUrl() + ", companyId=" + this.getCompanyId() + ")";
    }
}
