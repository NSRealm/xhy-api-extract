package com.declare.entity.dto;

import com.shy.common.dto.BaseSearchBo;
import java.util.List;

/**
 * 单位审核申报导出参数
 */
public class CompanyAuditExportDto extends BaseSearchBo {
    private Long companyId;
    private Long declarationId;
    private Integer reviewStatus;
    private Integer auditedStatus;
    /**
     * 指定导出的申报记录 ID；为空则按筛选条件导全部
     */
    private List<Long> recordIds;

    public CompanyAuditExportDto() {
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public Long getDeclarationId() {
        return this.declarationId;
    }

    public Integer getReviewStatus() {
        return this.reviewStatus;
    }

    public Integer getAuditedStatus() {
        return this.auditedStatus;
    }

    /**
     * 指定导出的申报记录 ID；为空则按筛选条件导全部
     */
    public List<Long> getRecordIds() {
        return this.recordIds;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setDeclarationId(final Long declarationId) {
        this.declarationId = declarationId;
    }

    public void setReviewStatus(final Integer reviewStatus) {
        this.reviewStatus = reviewStatus;
    }

    public void setAuditedStatus(final Integer auditedStatus) {
        this.auditedStatus = auditedStatus;
    }

    /**
     * 指定导出的申报记录 ID；为空则按筛选条件导全部
     */
    public void setRecordIds(final List<Long> recordIds) {
        this.recordIds = recordIds;
    }

    @Override
    public String toString() {
        return "CompanyAuditExportDto(companyId=" + this.getCompanyId() + ", declarationId=" + this.getDeclarationId() + ", reviewStatus=" + this.getReviewStatus() + ", auditedStatus=" + this.getAuditedStatus() + ", recordIds=" + this.getRecordIds() + ")";
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CompanyAuditExportDto)) return false;
        final CompanyAuditExportDto other = (CompanyAuditExportDto) o;
        if (!other.canEqual((Object) this)) return false;
        if (!super.equals(o)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$declarationId = this.getDeclarationId();
        final Object other$declarationId = other.getDeclarationId();
        if (this$declarationId == null ? other$declarationId != null : !this$declarationId.equals(other$declarationId)) return false;
        final Object this$reviewStatus = this.getReviewStatus();
        final Object other$reviewStatus = other.getReviewStatus();
        if (this$reviewStatus == null ? other$reviewStatus != null : !this$reviewStatus.equals(other$reviewStatus)) return false;
        final Object this$auditedStatus = this.getAuditedStatus();
        final Object other$auditedStatus = other.getAuditedStatus();
        if (this$auditedStatus == null ? other$auditedStatus != null : !this$auditedStatus.equals(other$auditedStatus)) return false;
        final Object this$recordIds = this.getRecordIds();
        final Object other$recordIds = other.getRecordIds();
        if (this$recordIds == null ? other$recordIds != null : !this$recordIds.equals(other$recordIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CompanyAuditExportDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = super.hashCode();
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $declarationId = this.getDeclarationId();
        result = result * PRIME + ($declarationId == null ? 43 : $declarationId.hashCode());
        final Object $reviewStatus = this.getReviewStatus();
        result = result * PRIME + ($reviewStatus == null ? 43 : $reviewStatus.hashCode());
        final Object $auditedStatus = this.getAuditedStatus();
        result = result * PRIME + ($auditedStatus == null ? 43 : $auditedStatus.hashCode());
        final Object $recordIds = this.getRecordIds();
        result = result * PRIME + ($recordIds == null ? 43 : $recordIds.hashCode());
        return result;
    }
}
