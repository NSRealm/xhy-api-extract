package com.declare.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 单位审核汇总表下载（每次按当前数据实时生成，不落库）
 *
 * @since 2026-11-25
 */
public class CompanySummaryDownloadVo {
    @Schema(description = "生成文件地址")
    private String fileUrl;
    @Schema(description = "建议文件名（不含后缀）")
    private String fileName;

    public String getFileUrl() {
        return this.fileUrl;
    }

    public String getFileName() {
        return this.fileName;
    }

    public void setFileUrl(final String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public void setFileName(final String fileName) {
        this.fileName = fileName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CompanySummaryDownloadVo)) return false;
        final CompanySummaryDownloadVo other = (CompanySummaryDownloadVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$fileUrl = this.getFileUrl();
        final Object other$fileUrl = other.getFileUrl();
        if (this$fileUrl == null ? other$fileUrl != null : !this$fileUrl.equals(other$fileUrl)) return false;
        final Object this$fileName = this.getFileName();
        final Object other$fileName = other.getFileName();
        if (this$fileName == null ? other$fileName != null : !this$fileName.equals(other$fileName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CompanySummaryDownloadVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $fileUrl = this.getFileUrl();
        result = result * PRIME + ($fileUrl == null ? 43 : $fileUrl.hashCode());
        final Object $fileName = this.getFileName();
        result = result * PRIME + ($fileName == null ? 43 : $fileName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CompanySummaryDownloadVo(fileUrl=" + this.getFileUrl() + ", fileName=" + this.getFileName() + ")";
    }

    public CompanySummaryDownloadVo() {
    }

    public CompanySummaryDownloadVo(final String fileUrl, final String fileName) {
        this.fileUrl = fileUrl;
        this.fileName = fileName;
    }
}
