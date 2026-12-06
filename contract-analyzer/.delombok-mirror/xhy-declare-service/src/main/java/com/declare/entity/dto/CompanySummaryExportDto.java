package com.declare.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 单位审核汇总表批量下载（导出任务参数）
 *
 * @since 2026-11-25
 */
public class CompanySummaryExportDto {
    @Schema(description = "协会id")
    private Integer shId;
    @Schema(description = "项目申报id")
    private Long declarationId;
    @Schema(description = "流程节点id（type=companyAudit）")
    private Long nodeId;
    @Schema(description = "审核单位id集合，为空表示当前筛选下全部已提交")
    private List<Long> companyIds;
    @Schema(description = "导出标题（同时供导出列表展示）")
    private String exportTitle;
    /**
     * 导出任务框架用它判断是否等待 COS 压缩回调：这里是打包下载，固定 true
     */
    @Schema(description = "是否需要打包附件")
    private Boolean needAttachments = Boolean.TRUE;

    public CompanySummaryExportDto() {
    }

    public Integer getShId() {
        return this.shId;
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

    public String getExportTitle() {
        return this.exportTitle;
    }

    /**
     * 导出任务框架用它判断是否等待 COS 压缩回调：这里是打包下载，固定 true
     */
    public Boolean getNeedAttachments() {
        return this.needAttachments;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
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

    public void setExportTitle(final String exportTitle) {
        this.exportTitle = exportTitle;
    }

    /**
     * 导出任务框架用它判断是否等待 COS 压缩回调：这里是打包下载，固定 true
     */
    public void setNeedAttachments(final Boolean needAttachments) {
        this.needAttachments = needAttachments;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CompanySummaryExportDto)) return false;
        final CompanySummaryExportDto other = (CompanySummaryExportDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$declarationId = this.getDeclarationId();
        final Object other$declarationId = other.getDeclarationId();
        if (this$declarationId == null ? other$declarationId != null : !this$declarationId.equals(other$declarationId)) return false;
        final Object this$nodeId = this.getNodeId();
        final Object other$nodeId = other.getNodeId();
        if (this$nodeId == null ? other$nodeId != null : !this$nodeId.equals(other$nodeId)) return false;
        final Object this$needAttachments = this.getNeedAttachments();
        final Object other$needAttachments = other.getNeedAttachments();
        if (this$needAttachments == null ? other$needAttachments != null : !this$needAttachments.equals(other$needAttachments)) return false;
        final Object this$companyIds = this.getCompanyIds();
        final Object other$companyIds = other.getCompanyIds();
        if (this$companyIds == null ? other$companyIds != null : !this$companyIds.equals(other$companyIds)) return false;
        final Object this$exportTitle = this.getExportTitle();
        final Object other$exportTitle = other.getExportTitle();
        if (this$exportTitle == null ? other$exportTitle != null : !this$exportTitle.equals(other$exportTitle)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CompanySummaryExportDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $declarationId = this.getDeclarationId();
        result = result * PRIME + ($declarationId == null ? 43 : $declarationId.hashCode());
        final Object $nodeId = this.getNodeId();
        result = result * PRIME + ($nodeId == null ? 43 : $nodeId.hashCode());
        final Object $needAttachments = this.getNeedAttachments();
        result = result * PRIME + ($needAttachments == null ? 43 : $needAttachments.hashCode());
        final Object $companyIds = this.getCompanyIds();
        result = result * PRIME + ($companyIds == null ? 43 : $companyIds.hashCode());
        final Object $exportTitle = this.getExportTitle();
        result = result * PRIME + ($exportTitle == null ? 43 : $exportTitle.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CompanySummaryExportDto(shId=" + this.getShId() + ", declarationId=" + this.getDeclarationId() + ", nodeId=" + this.getNodeId() + ", companyIds=" + this.getCompanyIds() + ", exportTitle=" + this.getExportTitle() + ", needAttachments=" + this.getNeedAttachments() + ")";
    }
}
