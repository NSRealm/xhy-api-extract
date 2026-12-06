package com.shy.common.vo;

import java.io.Serializable;

/**
 * 专家抽签导出请求
 */
public class ExpertExtractExportDto implements Serializable {
    private Integer shId;
    private Integer extractId;
    /**
     * avoid-回避名单 codes-编号对照表 drawResults-中签编号名单 bundle-三表合一打包(xlsx 多 sheet)
     */
    private String type;
    /**
     * 导出任务标题，使用抽签标题
     */
    private String exportTitle;

    public ExpertExtractExportDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getExtractId() {
        return this.extractId;
    }

    /**
     * avoid-回避名单 codes-编号对照表 drawResults-中签编号名单 bundle-三表合一打包(xlsx 多 sheet)
     */
    public String getType() {
        return this.type;
    }

    /**
     * 导出任务标题，使用抽签标题
     */
    public String getExportTitle() {
        return this.exportTitle;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setExtractId(final Integer extractId) {
        this.extractId = extractId;
    }

    /**
     * avoid-回避名单 codes-编号对照表 drawResults-中签编号名单 bundle-三表合一打包(xlsx 多 sheet)
     */
    public void setType(final String type) {
        this.type = type;
    }

    /**
     * 导出任务标题，使用抽签标题
     */
    public void setExportTitle(final String exportTitle) {
        this.exportTitle = exportTitle;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExpertExtractExportDto)) return false;
        final ExpertExtractExportDto other = (ExpertExtractExportDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$extractId = this.getExtractId();
        final Object other$extractId = other.getExtractId();
        if (this$extractId == null ? other$extractId != null : !this$extractId.equals(other$extractId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$exportTitle = this.getExportTitle();
        final Object other$exportTitle = other.getExportTitle();
        if (this$exportTitle == null ? other$exportTitle != null : !this$exportTitle.equals(other$exportTitle)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExpertExtractExportDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $extractId = this.getExtractId();
        result = result * PRIME + ($extractId == null ? 43 : $extractId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $exportTitle = this.getExportTitle();
        result = result * PRIME + ($exportTitle == null ? 43 : $exportTitle.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExpertExtractExportDto(shId=" + this.getShId() + ", extractId=" + this.getExtractId() + ", type=" + this.getType() + ", exportTitle=" + this.getExportTitle() + ")";
    }
}
