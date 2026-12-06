package com.shy.db.vo;

/**
 * 协会当前合同年流量汇总，给超管抽屉和详情页头使用。
 */
public class ChamberRecentFlowVo {
    private Integer productId;
    private String productName;
    /**
     * 版本整年额度，单位 TB。无法对应版本时为空。
     */
    private Integer limitTb;
    /**
     * 当前合同年已用流量，单位 TB，两位小数。没有合同到期日时为空。
     */
    private String usedTb;
    private Boolean overLimit;
    private String periodStart;
    private String periodEnd;

    public ChamberRecentFlowVo() {
    }

    public Integer getProductId() {
        return this.productId;
    }

    public String getProductName() {
        return this.productName;
    }

    /**
     * 版本整年额度，单位 TB。无法对应版本时为空。
     */
    public Integer getLimitTb() {
        return this.limitTb;
    }

    /**
     * 当前合同年已用流量，单位 TB，两位小数。没有合同到期日时为空。
     */
    public String getUsedTb() {
        return this.usedTb;
    }

    public Boolean getOverLimit() {
        return this.overLimit;
    }

    public String getPeriodStart() {
        return this.periodStart;
    }

    public String getPeriodEnd() {
        return this.periodEnd;
    }

    public void setProductId(final Integer productId) {
        this.productId = productId;
    }

    public void setProductName(final String productName) {
        this.productName = productName;
    }

    /**
     * 版本整年额度，单位 TB。无法对应版本时为空。
     */
    public void setLimitTb(final Integer limitTb) {
        this.limitTb = limitTb;
    }

    /**
     * 当前合同年已用流量，单位 TB，两位小数。没有合同到期日时为空。
     */
    public void setUsedTb(final String usedTb) {
        this.usedTb = usedTb;
    }

    public void setOverLimit(final Boolean overLimit) {
        this.overLimit = overLimit;
    }

    public void setPeriodStart(final String periodStart) {
        this.periodStart = periodStart;
    }

    public void setPeriodEnd(final String periodEnd) {
        this.periodEnd = periodEnd;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ChamberRecentFlowVo)) return false;
        final ChamberRecentFlowVo other = (ChamberRecentFlowVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$productId = this.getProductId();
        final Object other$productId = other.getProductId();
        if (this$productId == null ? other$productId != null : !this$productId.equals(other$productId)) return false;
        final Object this$limitTb = this.getLimitTb();
        final Object other$limitTb = other.getLimitTb();
        if (this$limitTb == null ? other$limitTb != null : !this$limitTb.equals(other$limitTb)) return false;
        final Object this$overLimit = this.getOverLimit();
        final Object other$overLimit = other.getOverLimit();
        if (this$overLimit == null ? other$overLimit != null : !this$overLimit.equals(other$overLimit)) return false;
        final Object this$productName = this.getProductName();
        final Object other$productName = other.getProductName();
        if (this$productName == null ? other$productName != null : !this$productName.equals(other$productName)) return false;
        final Object this$usedTb = this.getUsedTb();
        final Object other$usedTb = other.getUsedTb();
        if (this$usedTb == null ? other$usedTb != null : !this$usedTb.equals(other$usedTb)) return false;
        final Object this$periodStart = this.getPeriodStart();
        final Object other$periodStart = other.getPeriodStart();
        if (this$periodStart == null ? other$periodStart != null : !this$periodStart.equals(other$periodStart)) return false;
        final Object this$periodEnd = this.getPeriodEnd();
        final Object other$periodEnd = other.getPeriodEnd();
        if (this$periodEnd == null ? other$periodEnd != null : !this$periodEnd.equals(other$periodEnd)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ChamberRecentFlowVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $productId = this.getProductId();
        result = result * PRIME + ($productId == null ? 43 : $productId.hashCode());
        final Object $limitTb = this.getLimitTb();
        result = result * PRIME + ($limitTb == null ? 43 : $limitTb.hashCode());
        final Object $overLimit = this.getOverLimit();
        result = result * PRIME + ($overLimit == null ? 43 : $overLimit.hashCode());
        final Object $productName = this.getProductName();
        result = result * PRIME + ($productName == null ? 43 : $productName.hashCode());
        final Object $usedTb = this.getUsedTb();
        result = result * PRIME + ($usedTb == null ? 43 : $usedTb.hashCode());
        final Object $periodStart = this.getPeriodStart();
        result = result * PRIME + ($periodStart == null ? 43 : $periodStart.hashCode());
        final Object $periodEnd = this.getPeriodEnd();
        result = result * PRIME + ($periodEnd == null ? 43 : $periodEnd.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ChamberRecentFlowVo(productId=" + this.getProductId() + ", productName=" + this.getProductName() + ", limitTb=" + this.getLimitTb() + ", usedTb=" + this.getUsedTb() + ", overLimit=" + this.getOverLimit() + ", periodStart=" + this.getPeriodStart() + ", periodEnd=" + this.getPeriodEnd() + ")";
    }
}
