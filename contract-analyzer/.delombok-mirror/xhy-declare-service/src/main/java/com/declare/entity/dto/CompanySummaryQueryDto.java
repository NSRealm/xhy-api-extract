package com.declare.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 单位审核汇总表看板查询条件
 *
 * @since 2026-11-25
 */
public class CompanySummaryQueryDto {
    @Schema(description = "协会id")
    private Integer shId;
    @Schema(description = "项目申报id")
    private Long declarationId;
    @Schema(description = "流程节点id（type=companyAudit）")
    private Long nodeId;
    /**
     * 审核单位id集合：前端按单位名称搜索后传入；为空表示不按单位过滤。
     * 显式传空集合时由调用方转成「不可能命中」的值，避免退化成全量。
     */
    @Schema(description = "审核单位id集合")
    private List<Long> companyIds;
    /**
     * 汇总表状态：null/0 全部、1 已提交、2 待提交
     */
    @Schema(description = "汇总表状态：0全部 1已提交 2待提交")
    private Integer status;
    @Schema(description = "页码")
    private Integer page = 1;
    @Schema(description = "每页条数")
    private Integer size = 10;

    public CompanySummaryQueryDto() {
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

    /**
     * 审核单位id集合：前端按单位名称搜索后传入；为空表示不按单位过滤。
     * 显式传空集合时由调用方转成「不可能命中」的值，避免退化成全量。
     */
    public List<Long> getCompanyIds() {
        return this.companyIds;
    }

    /**
     * 汇总表状态：null/0 全部、1 已提交、2 待提交
     */
    public Integer getStatus() {
        return this.status;
    }

    public Integer getPage() {
        return this.page;
    }

    public Integer getSize() {
        return this.size;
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

    /**
     * 审核单位id集合：前端按单位名称搜索后传入；为空表示不按单位过滤。
     * 显式传空集合时由调用方转成「不可能命中」的值，避免退化成全量。
     */
    public void setCompanyIds(final List<Long> companyIds) {
        this.companyIds = companyIds;
    }

    /**
     * 汇总表状态：null/0 全部、1 已提交、2 待提交
     */
    public void setStatus(final Integer status) {
        this.status = status;
    }

    public void setPage(final Integer page) {
        this.page = page;
    }

    public void setSize(final Integer size) {
        this.size = size;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CompanySummaryQueryDto)) return false;
        final CompanySummaryQueryDto other = (CompanySummaryQueryDto) o;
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
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$page = this.getPage();
        final Object other$page = other.getPage();
        if (this$page == null ? other$page != null : !this$page.equals(other$page)) return false;
        final Object this$size = this.getSize();
        final Object other$size = other.getSize();
        if (this$size == null ? other$size != null : !this$size.equals(other$size)) return false;
        final Object this$companyIds = this.getCompanyIds();
        final Object other$companyIds = other.getCompanyIds();
        if (this$companyIds == null ? other$companyIds != null : !this$companyIds.equals(other$companyIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CompanySummaryQueryDto;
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
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $page = this.getPage();
        result = result * PRIME + ($page == null ? 43 : $page.hashCode());
        final Object $size = this.getSize();
        result = result * PRIME + ($size == null ? 43 : $size.hashCode());
        final Object $companyIds = this.getCompanyIds();
        result = result * PRIME + ($companyIds == null ? 43 : $companyIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CompanySummaryQueryDto(shId=" + this.getShId() + ", declarationId=" + this.getDeclarationId() + ", nodeId=" + this.getNodeId() + ", companyIds=" + this.getCompanyIds() + ", status=" + this.getStatus() + ", page=" + this.getPage() + ", size=" + this.getSize() + ")";
    }
}
