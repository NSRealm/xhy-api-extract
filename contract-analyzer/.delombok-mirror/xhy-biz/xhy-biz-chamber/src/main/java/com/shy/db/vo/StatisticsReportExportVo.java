package com.shy.db.vo;

import com.alibaba.excel.annotation.ExcelProperty;

/**
 * 运营统计导出
 */
public class StatisticsReportExportVo {
    @ExcelProperty("日期")
    private String date;
    @ExcelProperty("人数")
    private Integer total;

    public StatisticsReportExportVo() {
    }

    public String getDate() {
        return this.date;
    }

    public Integer getTotal() {
        return this.total;
    }

    public void setDate(final String date) {
        this.date = date;
    }

    public void setTotal(final Integer total) {
        this.total = total;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof StatisticsReportExportVo)) return false;
        final StatisticsReportExportVo other = (StatisticsReportExportVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$total = this.getTotal();
        final Object other$total = other.getTotal();
        if (this$total == null ? other$total != null : !this$total.equals(other$total)) return false;
        final Object this$date = this.getDate();
        final Object other$date = other.getDate();
        if (this$date == null ? other$date != null : !this$date.equals(other$date)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof StatisticsReportExportVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $total = this.getTotal();
        result = result * PRIME + ($total == null ? 43 : $total.hashCode());
        final Object $date = this.getDate();
        result = result * PRIME + ($date == null ? 43 : $date.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "StatisticsReportExportVo(date=" + this.getDate() + ", total=" + this.getTotal() + ")";
    }
}
