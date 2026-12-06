package com.declare.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 批量下载单位审核汇总表
 *
 * @since 2026-11-25
 */
public class CompanySummaryBatchDownloadDto {
    @Schema(description = "项目申报id")
    private Long declarationId;
    @Schema(description = "流程节点id（type=companyAudit）")
    private Long nodeId;
    @Schema(description = "审核单位id集合，为空表示当前筛选下全部已提交")
    private List<Long> companyIds;

    public CompanySummaryBatchDownloadDto() {
    }

    public Long getDeclarationId() {
        return this.declarationId;
    }

    public Long getNodeId() {
        return this.nodeId;
    }

    public List<Long> getCompanyIds() {
        return this.companyIds;
    }

    public void setDeclarationId(final Long declarationId) {
        this.declarationId = declarationId;
    }

    public void setNodeId(final Long nodeId) {
        this.nodeId = nodeId;
    }

    public void setCompanyIds(final List<Long> companyIds) {
        this.companyIds = companyIds;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CompanySummaryBatchDownloadDto)) return false;
        final CompanySummaryBatchDownloadDto other = (CompanySummaryBatchDownloadDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$declarationId = this.getDeclarationId();
        final Object other$declarationId = other.getDeclarationId();
        if (this$declarationId == null ? other$declarationId != null : !this$declarationId.equals(other$declarationId)) return false;
        final Object this$nodeId = this.getNodeId();
        final Object other$nodeId = other.getNodeId();
        if (this$nodeId == null ? other$nodeId != null : !this$nodeId.equals(other$nodeId)) return false;
        final Object this$companyIds = this.getCompanyIds();
        final Object other$companyIds = other.getCompanyIds();
        if (this$companyIds == null ? other$companyIds != null : !this$companyIds.equals(other$companyIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CompanySummaryBatchDownloadDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $declarationId = this.getDeclarationId();
        result = result * PRIME + ($declarationId == null ? 43 : $declarationId.hashCode());
        final Object $nodeId = this.getNodeId();
        result = result * PRIME + ($nodeId == null ? 43 : $nodeId.hashCode());
        final Object $companyIds = this.getCompanyIds();
        result = result * PRIME + ($companyIds == null ? 43 : $companyIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CompanySummaryBatchDownloadDto(declarationId=" + this.getDeclarationId() + ", nodeId=" + this.getNodeId() + ", companyIds=" + this.getCompanyIds() + ")";
    }
}
