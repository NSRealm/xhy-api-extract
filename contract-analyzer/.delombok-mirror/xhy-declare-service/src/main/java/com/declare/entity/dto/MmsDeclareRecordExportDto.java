package com.declare.entity.dto;

/**
 * MMS 申报记录异步导出参数，用户范围由登录态决定。
 */
public class MmsDeclareRecordExportDto extends MmsDeclareRecordSearchDto {
    private Boolean needAttachments;
    private String exportTitle;

    public MmsDeclareRecordExportDto() {
    }

    public Boolean getNeedAttachments() {
        return this.needAttachments;
    }

    public String getExportTitle() {
        return this.exportTitle;
    }

    public void setNeedAttachments(final Boolean needAttachments) {
        this.needAttachments = needAttachments;
    }

    public void setExportTitle(final String exportTitle) {
        this.exportTitle = exportTitle;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MmsDeclareRecordExportDto)) return false;
        final MmsDeclareRecordExportDto other = (MmsDeclareRecordExportDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$needAttachments = this.getNeedAttachments();
        final Object other$needAttachments = other.getNeedAttachments();
        if (this$needAttachments == null ? other$needAttachments != null : !this$needAttachments.equals(other$needAttachments)) return false;
        final Object this$exportTitle = this.getExportTitle();
        final Object other$exportTitle = other.getExportTitle();
        if (this$exportTitle == null ? other$exportTitle != null : !this$exportTitle.equals(other$exportTitle)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MmsDeclareRecordExportDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $needAttachments = this.getNeedAttachments();
        result = result * PRIME + ($needAttachments == null ? 43 : $needAttachments.hashCode());
        final Object $exportTitle = this.getExportTitle();
        result = result * PRIME + ($exportTitle == null ? 43 : $exportTitle.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MmsDeclareRecordExportDto(needAttachments=" + this.getNeedAttachments() + ", exportTitle=" + this.getExportTitle() + ")";
    }
}
