package com.shy.common.dto;

import com.shy.common.dto.export.ExportDto;
import javax.validation.constraints.NotNull;

public class FormFieldAuditDto extends ExportDto {
    @NotNull(message = "shId不能为空")
    private Integer shId;
    private Integer page = 1;
    private Integer limit = 10;
    private Integer auditStatus;
    @NotNull(message = "processType不能为空")
    private Integer processType;

    public FormFieldAuditDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getPage() {
        return this.page;
    }

    public Integer getLimit() {
        return this.limit;
    }

    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    public Integer getProcessType() {
        return this.processType;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setPage(final Integer page) {
        this.page = page;
    }

    public void setLimit(final Integer limit) {
        this.limit = limit;
    }

    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public void setProcessType(final Integer processType) {
        this.processType = processType;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FormFieldAuditDto)) return false;
        final FormFieldAuditDto other = (FormFieldAuditDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$page = this.getPage();
        final Object other$page = other.getPage();
        if (this$page == null ? other$page != null : !this$page.equals(other$page)) return false;
        final Object this$limit = this.getLimit();
        final Object other$limit = other.getLimit();
        if (this$limit == null ? other$limit != null : !this$limit.equals(other$limit)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$processType = this.getProcessType();
        final Object other$processType = other.getProcessType();
        if (this$processType == null ? other$processType != null : !this$processType.equals(other$processType)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FormFieldAuditDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $page = this.getPage();
        result = result * PRIME + ($page == null ? 43 : $page.hashCode());
        final Object $limit = this.getLimit();
        result = result * PRIME + ($limit == null ? 43 : $limit.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $processType = this.getProcessType();
        result = result * PRIME + ($processType == null ? 43 : $processType.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FormFieldAuditDto(shId=" + this.getShId() + ", page=" + this.getPage() + ", limit=" + this.getLimit() + ", auditStatus=" + this.getAuditStatus() + ", processType=" + this.getProcessType() + ")";
    }
}
