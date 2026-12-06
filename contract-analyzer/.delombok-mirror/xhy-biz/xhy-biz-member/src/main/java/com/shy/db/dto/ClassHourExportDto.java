package com.shy.db.dto;

import com.shy.common.dto.export.ExportDto;

/**
 * 学时汇总导出任务参数。year 为空时导出全部年度。
 */
public class ClassHourExportDto extends ExportDto {
    private Integer shId;
    /**
     * 统计年份，空表示全部年度
     */
    private Integer year;
    /**
     * 关键字：单位名称、姓名、身份证、手机号
     */
    private String username;

    public ClassHourExportDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 统计年份，空表示全部年度
     */
    public Integer getYear() {
        return this.year;
    }

    /**
     * 关键字：单位名称、姓名、身份证、手机号
     */
    public String getUsername() {
        return this.username;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 统计年份，空表示全部年度
     */
    public void setYear(final Integer year) {
        this.year = year;
    }

    /**
     * 关键字：单位名称、姓名、身份证、手机号
     */
    public void setUsername(final String username) {
        this.username = username;
    }

    @Override
    public String toString() {
        return "ClassHourExportDto(shId=" + this.getShId() + ", year=" + this.getYear() + ", username=" + this.getUsername() + ")";
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ClassHourExportDto)) return false;
        final ClassHourExportDto other = (ClassHourExportDto) o;
        if (!other.canEqual((Object) this)) return false;
        if (!super.equals(o)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$year = this.getYear();
        final Object other$year = other.getYear();
        if (this$year == null ? other$year != null : !this$year.equals(other$year)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ClassHourExportDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = super.hashCode();
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $year = this.getYear();
        result = result * PRIME + ($year == null ? 43 : $year.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        return result;
    }
}
