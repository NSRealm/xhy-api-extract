package com.declare.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Date;

/**
 * 单位审核汇总表看板行：一个审核单位一行
 *
 * @since 2026-11-25
 */
public class CompanySummaryRowVo {
    @Schema(description = "审核单位id")
    private Long companyId;
    @Schema(description = "审核单位名称")
    private String companyName;
    @Schema(description = "审核项目数（该单位在本主题被指派审核的申报记录条数，草稿不计）")
    private Integer recordCount;
    @Schema(description = "是否已提交盖章件")
    private Boolean submitted;
    @Schema(description = "盖章件文件名")
    private String fileName;
    @Schema(description = "盖章件地址")
    private String fileUrl;
    @Schema(description = "提交时间")
    private Date submitTime;

    public CompanySummaryRowVo() {
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public Integer getRecordCount() {
        return this.recordCount;
    }

    public Boolean getSubmitted() {
        return this.submitted;
    }

    public String getFileName() {
        return this.fileName;
    }

    public String getFileUrl() {
        return this.fileUrl;
    }

    public Date getSubmitTime() {
        return this.submitTime;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setRecordCount(final Integer recordCount) {
        this.recordCount = recordCount;
    }

    public void setSubmitted(final Boolean submitted) {
        this.submitted = submitted;
    }

    public void setFileName(final String fileName) {
        this.fileName = fileName;
    }

    public void setFileUrl(final String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public void setSubmitTime(final Date submitTime) {
        this.submitTime = submitTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CompanySummaryRowVo)) return false;
        final CompanySummaryRowVo other = (CompanySummaryRowVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$recordCount = this.getRecordCount();
        final Object other$recordCount = other.getRecordCount();
        if (this$recordCount == null ? other$recordCount != null : !this$recordCount.equals(other$recordCount)) return false;
        final Object this$submitted = this.getSubmitted();
        final Object other$submitted = other.getSubmitted();
        if (this$submitted == null ? other$submitted != null : !this$submitted.equals(other$submitted)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$fileName = this.getFileName();
        final Object other$fileName = other.getFileName();
        if (this$fileName == null ? other$fileName != null : !this$fileName.equals(other$fileName)) return false;
        final Object this$fileUrl = this.getFileUrl();
        final Object other$fileUrl = other.getFileUrl();
        if (this$fileUrl == null ? other$fileUrl != null : !this$fileUrl.equals(other$fileUrl)) return false;
        final Object this$submitTime = this.getSubmitTime();
        final Object other$submitTime = other.getSubmitTime();
        if (this$submitTime == null ? other$submitTime != null : !this$submitTime.equals(other$submitTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CompanySummaryRowVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $recordCount = this.getRecordCount();
        result = result * PRIME + ($recordCount == null ? 43 : $recordCount.hashCode());
        final Object $submitted = this.getSubmitted();
        result = result * PRIME + ($submitted == null ? 43 : $submitted.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $fileName = this.getFileName();
        result = result * PRIME + ($fileName == null ? 43 : $fileName.hashCode());
        final Object $fileUrl = this.getFileUrl();
        result = result * PRIME + ($fileUrl == null ? 43 : $fileUrl.hashCode());
        final Object $submitTime = this.getSubmitTime();
        result = result * PRIME + ($submitTime == null ? 43 : $submitTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CompanySummaryRowVo(companyId=" + this.getCompanyId() + ", companyName=" + this.getCompanyName() + ", recordCount=" + this.getRecordCount() + ", submitted=" + this.getSubmitted() + ", fileName=" + this.getFileName() + ", fileUrl=" + this.getFileUrl() + ", submitTime=" + this.getSubmitTime() + ")";
    }
}
