package com.shy.db.dto;

import java.io.Serializable;

/**
 * 短信统计dto
 * @author ：ZhaoYuhao
 * @date   ：2025/6/25 17:43
 */
public class SmsStatisticsDto implements Serializable {
    /**
     * 短信总金额
     */
    private Integer totalMoney;
    /**
     * 短信总数量
     */
    private Integer totalCount;

    public SmsStatisticsDto() {
    }

    /**
     * 短信总金额
     */
    public Integer getTotalMoney() {
        return this.totalMoney;
    }

    /**
     * 短信总数量
     */
    public Integer getTotalCount() {
        return this.totalCount;
    }

    /**
     * 短信总金额
     */
    public void setTotalMoney(final Integer totalMoney) {
        this.totalMoney = totalMoney;
    }

    /**
     * 短信总数量
     */
    public void setTotalCount(final Integer totalCount) {
        this.totalCount = totalCount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SmsStatisticsDto)) return false;
        final SmsStatisticsDto other = (SmsStatisticsDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$totalMoney = this.getTotalMoney();
        final Object other$totalMoney = other.getTotalMoney();
        if (this$totalMoney == null ? other$totalMoney != null : !this$totalMoney.equals(other$totalMoney)) return false;
        final Object this$totalCount = this.getTotalCount();
        final Object other$totalCount = other.getTotalCount();
        if (this$totalCount == null ? other$totalCount != null : !this$totalCount.equals(other$totalCount)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SmsStatisticsDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $totalMoney = this.getTotalMoney();
        result = result * PRIME + ($totalMoney == null ? 43 : $totalMoney.hashCode());
        final Object $totalCount = this.getTotalCount();
        result = result * PRIME + ($totalCount == null ? 43 : $totalCount.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SmsStatisticsDto(totalMoney=" + this.getTotalMoney() + ", totalCount=" + this.getTotalCount() + ")";
    }
}
