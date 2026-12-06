package com.declare.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Date;

/**
 * 单位审核汇总表模版信息
 *
 * @since 2026-11-25
 */
public class CompanySummaryTemplateVo {
    @Schema(description = "模版id")
    private Long templateId;
    @Schema(description = "模版名称")
    private String docName;
    @Schema(description = "模版文件地址")
    private String docUrl;
    @Schema(description = "导出格式：0-word 1-pdf")
    private Integer exportType;
    @Schema(description = "更新时间")
    private Date updateTime;

    public CompanySummaryTemplateVo() {
    }

    public Long getTemplateId() {
        return this.templateId;
    }

    public String getDocName() {
        return this.docName;
    }

    public String getDocUrl() {
        return this.docUrl;
    }

    public Integer getExportType() {
        return this.exportType;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public void setTemplateId(final Long templateId) {
        this.templateId = templateId;
    }

    public void setDocName(final String docName) {
        this.docName = docName;
    }

    public void setDocUrl(final String docUrl) {
        this.docUrl = docUrl;
    }

    public void setExportType(final Integer exportType) {
        this.exportType = exportType;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CompanySummaryTemplateVo)) return false;
        final CompanySummaryTemplateVo other = (CompanySummaryTemplateVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$templateId = this.getTemplateId();
        final Object other$templateId = other.getTemplateId();
        if (this$templateId == null ? other$templateId != null : !this$templateId.equals(other$templateId)) return false;
        final Object this$exportType = this.getExportType();
        final Object other$exportType = other.getExportType();
        if (this$exportType == null ? other$exportType != null : !this$exportType.equals(other$exportType)) return false;
        final Object this$docName = this.getDocName();
        final Object other$docName = other.getDocName();
        if (this$docName == null ? other$docName != null : !this$docName.equals(other$docName)) return false;
        final Object this$docUrl = this.getDocUrl();
        final Object other$docUrl = other.getDocUrl();
        if (this$docUrl == null ? other$docUrl != null : !this$docUrl.equals(other$docUrl)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CompanySummaryTemplateVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $templateId = this.getTemplateId();
        result = result * PRIME + ($templateId == null ? 43 : $templateId.hashCode());
        final Object $exportType = this.getExportType();
        result = result * PRIME + ($exportType == null ? 43 : $exportType.hashCode());
        final Object $docName = this.getDocName();
        result = result * PRIME + ($docName == null ? 43 : $docName.hashCode());
        final Object $docUrl = this.getDocUrl();
        result = result * PRIME + ($docUrl == null ? 43 : $docUrl.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CompanySummaryTemplateVo(templateId=" + this.getTemplateId() + ", docName=" + this.getDocName() + ", docUrl=" + this.getDocUrl() + ", exportType=" + this.getExportType() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
