package com.shy.common.dto.export;

import java.util.Date;

/**
 * 会费缴纳统计导出参数（导出任务 req_params）。
 * 按年统计用 year/payed，按届统计用 startYear/endYear/sessionNum，两组参数互斥使用。
 *
 * @author ：ZhaoYuhao
 * @date   ：2026/9/14
 */
public class MemberFeeExportDto extends ExportDto {
    /**
     * 登录租户，服务端覆盖
     */
    private Integer shId;
    /**
     * 按年统计：年份，如 2026
     */
    private String year;
    /**
     * 按年统计：缴费状态，true 已缴 / false 待缴 / 不传表示全部
     */
    private Boolean payed;
    /**
     * 按届统计：届起始日期
     */
    private Date startYear;
    /**
     * 按届统计：届结束日期
     */
    private Date endYear;
    /**
     * 按届统计：届数，仅用于导出文件命名
     */
    private Integer sessionNum;
    /**
     * 关键字：会员姓名或单位名称
     */
    private String keyword;
    /**
     * 分会：0 本会 / 不传全部 / 大于 0 指定分会
     */
    private Integer branchId;
    /**
     * 会员等级 id
     */
    private Integer jobId;

    public MemberFeeExportDto() {
    }

    /**
     * 登录租户，服务端覆盖
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 按年统计：年份，如 2026
     */
    public String getYear() {
        return this.year;
    }

    /**
     * 按年统计：缴费状态，true 已缴 / false 待缴 / 不传表示全部
     */
    public Boolean getPayed() {
        return this.payed;
    }

    /**
     * 按届统计：届起始日期
     */
    public Date getStartYear() {
        return this.startYear;
    }

    /**
     * 按届统计：届结束日期
     */
    public Date getEndYear() {
        return this.endYear;
    }

    /**
     * 按届统计：届数，仅用于导出文件命名
     */
    public Integer getSessionNum() {
        return this.sessionNum;
    }

    /**
     * 关键字：会员姓名或单位名称
     */
    public String getKeyword() {
        return this.keyword;
    }

    /**
     * 分会：0 本会 / 不传全部 / 大于 0 指定分会
     */
    public Integer getBranchId() {
        return this.branchId;
    }

    /**
     * 会员等级 id
     */
    public Integer getJobId() {
        return this.jobId;
    }

    /**
     * 登录租户，服务端覆盖
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 按年统计：年份，如 2026
     */
    public void setYear(final String year) {
        this.year = year;
    }

    /**
     * 按年统计：缴费状态，true 已缴 / false 待缴 / 不传表示全部
     */
    public void setPayed(final Boolean payed) {
        this.payed = payed;
    }

    /**
     * 按届统计：届起始日期
     */
    public void setStartYear(final Date startYear) {
        this.startYear = startYear;
    }

    /**
     * 按届统计：届结束日期
     */
    public void setEndYear(final Date endYear) {
        this.endYear = endYear;
    }

    /**
     * 按届统计：届数，仅用于导出文件命名
     */
    public void setSessionNum(final Integer sessionNum) {
        this.sessionNum = sessionNum;
    }

    /**
     * 关键字：会员姓名或单位名称
     */
    public void setKeyword(final String keyword) {
        this.keyword = keyword;
    }

    /**
     * 分会：0 本会 / 不传全部 / 大于 0 指定分会
     */
    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    /**
     * 会员等级 id
     */
    public void setJobId(final Integer jobId) {
        this.jobId = jobId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberFeeExportDto)) return false;
        final MemberFeeExportDto other = (MemberFeeExportDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$payed = this.getPayed();
        final Object other$payed = other.getPayed();
        if (this$payed == null ? other$payed != null : !this$payed.equals(other$payed)) return false;
        final Object this$sessionNum = this.getSessionNum();
        final Object other$sessionNum = other.getSessionNum();
        if (this$sessionNum == null ? other$sessionNum != null : !this$sessionNum.equals(other$sessionNum)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        final Object this$year = this.getYear();
        final Object other$year = other.getYear();
        if (this$year == null ? other$year != null : !this$year.equals(other$year)) return false;
        final Object this$startYear = this.getStartYear();
        final Object other$startYear = other.getStartYear();
        if (this$startYear == null ? other$startYear != null : !this$startYear.equals(other$startYear)) return false;
        final Object this$endYear = this.getEndYear();
        final Object other$endYear = other.getEndYear();
        if (this$endYear == null ? other$endYear != null : !this$endYear.equals(other$endYear)) return false;
        final Object this$keyword = this.getKeyword();
        final Object other$keyword = other.getKeyword();
        if (this$keyword == null ? other$keyword != null : !this$keyword.equals(other$keyword)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberFeeExportDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $payed = this.getPayed();
        result = result * PRIME + ($payed == null ? 43 : $payed.hashCode());
        final Object $sessionNum = this.getSessionNum();
        result = result * PRIME + ($sessionNum == null ? 43 : $sessionNum.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        final Object $year = this.getYear();
        result = result * PRIME + ($year == null ? 43 : $year.hashCode());
        final Object $startYear = this.getStartYear();
        result = result * PRIME + ($startYear == null ? 43 : $startYear.hashCode());
        final Object $endYear = this.getEndYear();
        result = result * PRIME + ($endYear == null ? 43 : $endYear.hashCode());
        final Object $keyword = this.getKeyword();
        result = result * PRIME + ($keyword == null ? 43 : $keyword.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberFeeExportDto(shId=" + this.getShId() + ", year=" + this.getYear() + ", payed=" + this.getPayed() + ", startYear=" + this.getStartYear() + ", endYear=" + this.getEndYear() + ", sessionNum=" + this.getSessionNum() + ", keyword=" + this.getKeyword() + ", branchId=" + this.getBranchId() + ", jobId=" + this.getJobId() + ")";
    }
}
