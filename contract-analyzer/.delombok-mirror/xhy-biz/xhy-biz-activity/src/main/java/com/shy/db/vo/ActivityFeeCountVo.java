package com.shy.db.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.math.BigDecimal;

/**
 * @author Administrator
 */
public class ActivityFeeCountVo {
    /**
     * 职位名称
     */
    private String jobName;
    /**
     * 该职位的总人数
     */
    private Integer peopleNum;
    /**
     * 排序
     */
    @JsonIgnore
    private Integer sortOrder;
    /**
     * 该职位总的缴费金额
     */
    private BigDecimal totalMoney;

    public ActivityFeeCountVo() {
    }

    /**
     * 职位名称
     */
    public String getJobName() {
        return this.jobName;
    }

    /**
     * 该职位的总人数
     */
    public Integer getPeopleNum() {
        return this.peopleNum;
    }

    /**
     * 排序
     */
    public Integer getSortOrder() {
        return this.sortOrder;
    }

    /**
     * 该职位总的缴费金额
     */
    public BigDecimal getTotalMoney() {
        return this.totalMoney;
    }

    /**
     * 职位名称
     */
    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    /**
     * 该职位的总人数
     */
    public void setPeopleNum(final Integer peopleNum) {
        this.peopleNum = peopleNum;
    }

    /**
     * 排序
     */
    @JsonIgnore
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 该职位总的缴费金额
     */
    public void setTotalMoney(final BigDecimal totalMoney) {
        this.totalMoney = totalMoney;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityFeeCountVo)) return false;
        final ActivityFeeCountVo other = (ActivityFeeCountVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$peopleNum = this.getPeopleNum();
        final Object other$peopleNum = other.getPeopleNum();
        if (this$peopleNum == null ? other$peopleNum != null : !this$peopleNum.equals(other$peopleNum)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$totalMoney = this.getTotalMoney();
        final Object other$totalMoney = other.getTotalMoney();
        if (this$totalMoney == null ? other$totalMoney != null : !this$totalMoney.equals(other$totalMoney)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityFeeCountVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $peopleNum = this.getPeopleNum();
        result = result * PRIME + ($peopleNum == null ? 43 : $peopleNum.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $totalMoney = this.getTotalMoney();
        result = result * PRIME + ($totalMoney == null ? 43 : $totalMoney.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityFeeCountVo(jobName=" + this.getJobName() + ", peopleNum=" + this.getPeopleNum() + ", sortOrder=" + this.getSortOrder() + ", totalMoney=" + this.getTotalMoney() + ")";
    }
}
