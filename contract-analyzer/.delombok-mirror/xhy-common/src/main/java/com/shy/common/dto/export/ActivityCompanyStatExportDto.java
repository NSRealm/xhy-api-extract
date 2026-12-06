package com.shy.common.dto.export;

import javax.validation.constraints.NotNull;

/**
 * 参会者列表「单位视图」导出参数。
 * <p>筛选条件与列表一致（单位名称关键字 + 会员等级），导出单位为维度，不含人员明细。</p>
 */
public class ActivityCompanyStatExportDto extends ExportDto {
    @NotNull(message = "shId不能为空")
    private Integer shId;
    @NotNull(message = "activityId不能为空")
    private Integer activityId;
    /**
     * 单位名称模糊搜索（可空）
     */
    private String keyword;
    /**
     * 会员等级 jobId（可空）
     */
    private Integer jobId;

    public ActivityCompanyStatExportDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getActivityId() {
        return this.activityId;
    }

    /**
     * 单位名称模糊搜索（可空）
     */
    public String getKeyword() {
        return this.keyword;
    }

    /**
     * 会员等级 jobId（可空）
     */
    public Integer getJobId() {
        return this.jobId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setActivityId(final Integer activityId) {
        this.activityId = activityId;
    }

    /**
     * 单位名称模糊搜索（可空）
     */
    public void setKeyword(final String keyword) {
        this.keyword = keyword;
    }

    /**
     * 会员等级 jobId（可空）
     */
    public void setJobId(final Integer jobId) {
        this.jobId = jobId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityCompanyStatExportDto)) return false;
        final ActivityCompanyStatExportDto other = (ActivityCompanyStatExportDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$activityId = this.getActivityId();
        final Object other$activityId = other.getActivityId();
        if (this$activityId == null ? other$activityId != null : !this$activityId.equals(other$activityId)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        final Object this$keyword = this.getKeyword();
        final Object other$keyword = other.getKeyword();
        if (this$keyword == null ? other$keyword != null : !this$keyword.equals(other$keyword)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityCompanyStatExportDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $activityId = this.getActivityId();
        result = result * PRIME + ($activityId == null ? 43 : $activityId.hashCode());
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        final Object $keyword = this.getKeyword();
        result = result * PRIME + ($keyword == null ? 43 : $keyword.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityCompanyStatExportDto(shId=" + this.getShId() + ", activityId=" + this.getActivityId() + ", keyword=" + this.getKeyword() + ", jobId=" + this.getJobId() + ")";
    }
}
