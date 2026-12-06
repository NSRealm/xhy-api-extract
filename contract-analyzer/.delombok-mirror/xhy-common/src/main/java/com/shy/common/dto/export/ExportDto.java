package com.shy.common.dto.export;

public class ExportDto {
    private String exportTitle;
    private Boolean needAttachments;
    private Boolean needPage;

    public Boolean getNeedAttachments() {
        return needAttachments != null ? needAttachments : false;
    }

    public Boolean getNeedPage() {
        return needPage == null || needPage;
    }

    public ExportDto() {
    }

    public String getExportTitle() {
        return this.exportTitle;
    }

    public void setExportTitle(final String exportTitle) {
        this.exportTitle = exportTitle;
    }

    public void setNeedAttachments(final Boolean needAttachments) {
        this.needAttachments = needAttachments;
    }

    public void setNeedPage(final Boolean needPage) {
        this.needPage = needPage;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExportDto)) return false;
        final ExportDto other = (ExportDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$needAttachments = this.getNeedAttachments();
        final Object other$needAttachments = other.getNeedAttachments();
        if (this$needAttachments == null ? other$needAttachments != null : !this$needAttachments.equals(other$needAttachments)) return false;
        final Object this$needPage = this.getNeedPage();
        final Object other$needPage = other.getNeedPage();
        if (this$needPage == null ? other$needPage != null : !this$needPage.equals(other$needPage)) return false;
        final Object this$exportTitle = this.getExportTitle();
        final Object other$exportTitle = other.getExportTitle();
        if (this$exportTitle == null ? other$exportTitle != null : !this$exportTitle.equals(other$exportTitle)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExportDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $needAttachments = this.getNeedAttachments();
        result = result * PRIME + ($needAttachments == null ? 43 : $needAttachments.hashCode());
        final Object $needPage = this.getNeedPage();
        result = result * PRIME + ($needPage == null ? 43 : $needPage.hashCode());
        final Object $exportTitle = this.getExportTitle();
        result = result * PRIME + ($exportTitle == null ? 43 : $exportTitle.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExportDto(exportTitle=" + this.getExportTitle() + ", needAttachments=" + this.getNeedAttachments() + ", needPage=" + this.getNeedPage() + ")";
    }
}
