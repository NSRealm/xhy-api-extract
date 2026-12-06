package com.declare.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 保存单位审核汇总表模版
 *
 * @since 2026-11-25
 */
public class CompanySummaryTemplateSaveDto {
    @Schema(description = "项目申报id")
    private Long declarationId;
    @Schema(description = "流程节点id（type=companyAudit）")
    private Long nodeId;
    @Schema(description = "模版名称")
    private String docName;
    @Schema(description = "模版文件地址（docx）")
    private String docUrl;

    public CompanySummaryTemplateSaveDto() {
    }

    public Long getDeclarationId() {
        return this.declarationId;
    }

    public Long getNodeId() {
        return this.nodeId;
    }

    public String getDocName() {
        return this.docName;
    }

    public String getDocUrl() {
        return this.docUrl;
    }

    public void setDeclarationId(final Long declarationId) {
        this.declarationId = declarationId;
    }

    public void setNodeId(final Long nodeId) {
        this.nodeId = nodeId;
    }

    public void setDocName(final String docName) {
        this.docName = docName;
    }

    public void setDocUrl(final String docUrl) {
        this.docUrl = docUrl;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CompanySummaryTemplateSaveDto)) return false;
        final CompanySummaryTemplateSaveDto other = (CompanySummaryTemplateSaveDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$declarationId = this.getDeclarationId();
        final Object other$declarationId = other.getDeclarationId();
        if (this$declarationId == null ? other$declarationId != null : !this$declarationId.equals(other$declarationId)) return false;
        final Object this$nodeId = this.getNodeId();
        final Object other$nodeId = other.getNodeId();
        if (this$nodeId == null ? other$nodeId != null : !this$nodeId.equals(other$nodeId)) return false;
        final Object this$docName = this.getDocName();
        final Object other$docName = other.getDocName();
        if (this$docName == null ? other$docName != null : !this$docName.equals(other$docName)) return false;
        final Object this$docUrl = this.getDocUrl();
        final Object other$docUrl = other.getDocUrl();
        if (this$docUrl == null ? other$docUrl != null : !this$docUrl.equals(other$docUrl)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CompanySummaryTemplateSaveDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $declarationId = this.getDeclarationId();
        result = result * PRIME + ($declarationId == null ? 43 : $declarationId.hashCode());
        final Object $nodeId = this.getNodeId();
        result = result * PRIME + ($nodeId == null ? 43 : $nodeId.hashCode());
        final Object $docName = this.getDocName();
        result = result * PRIME + ($docName == null ? 43 : $docName.hashCode());
        final Object $docUrl = this.getDocUrl();
        result = result * PRIME + ($docUrl == null ? 43 : $docUrl.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CompanySummaryTemplateSaveDto(declarationId=" + this.getDeclarationId() + ", nodeId=" + this.getNodeId() + ", docName=" + this.getDocName() + ", docUrl=" + this.getDocUrl() + ")";
    }
}
