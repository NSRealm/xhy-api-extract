package com.shy.db.vo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 单位待报名池
 */
public class CompanyPrePendingPoolVo {
    private Long companyId;
    private String companyName;
    private Integer count;
    private BigDecimal totalFee;
    private List<CompanyPrePendingItemVo> list;

    public List<CompanyPrePendingItemVo> getList() {
        return list == null ? new ArrayList<>(0) : list;
    }

    public CompanyPrePendingPoolVo() {
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public Integer getCount() {
        return this.count;
    }

    public BigDecimal getTotalFee() {
        return this.totalFee;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCount(final Integer count) {
        this.count = count;
    }

    public void setTotalFee(final BigDecimal totalFee) {
        this.totalFee = totalFee;
    }

    public void setList(final List<CompanyPrePendingItemVo> list) {
        this.list = list;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CompanyPrePendingPoolVo)) return false;
        final CompanyPrePendingPoolVo other = (CompanyPrePendingPoolVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$count = this.getCount();
        final Object other$count = other.getCount();
        if (this$count == null ? other$count != null : !this$count.equals(other$count)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$totalFee = this.getTotalFee();
        final Object other$totalFee = other.getTotalFee();
        if (this$totalFee == null ? other$totalFee != null : !this$totalFee.equals(other$totalFee)) return false;
        final Object this$list = this.getList();
        final Object other$list = other.getList();
        if (this$list == null ? other$list != null : !this$list.equals(other$list)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CompanyPrePendingPoolVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $count = this.getCount();
        result = result * PRIME + ($count == null ? 43 : $count.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $totalFee = this.getTotalFee();
        result = result * PRIME + ($totalFee == null ? 43 : $totalFee.hashCode());
        final Object $list = this.getList();
        result = result * PRIME + ($list == null ? 43 : $list.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CompanyPrePendingPoolVo(companyId=" + this.getCompanyId() + ", companyName=" + this.getCompanyName() + ", count=" + this.getCount() + ", totalFee=" + this.getTotalFee() + ", list=" + this.getList() + ")";
    }
}
