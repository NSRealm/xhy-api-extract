package com.shy.db.vo.setupAcceptance;

import java.util.List;

public class ChamberSetupAcceptanceSummaryVo {
    private List<ChamberSetupAcceptanceItemBriefVo> passedItems;
    private List<ChamberSetupAcceptanceItemBriefVo> failedItems;
    private List<ChamberSetupAcceptanceItemBriefVo> warnItems;
    private List<ChamberSetupAcceptanceItemBriefVo> manualItems;

    public ChamberSetupAcceptanceSummaryVo() {
    }

    public List<ChamberSetupAcceptanceItemBriefVo> getPassedItems() {
        return this.passedItems;
    }

    public List<ChamberSetupAcceptanceItemBriefVo> getFailedItems() {
        return this.failedItems;
    }

    public List<ChamberSetupAcceptanceItemBriefVo> getWarnItems() {
        return this.warnItems;
    }

    public List<ChamberSetupAcceptanceItemBriefVo> getManualItems() {
        return this.manualItems;
    }

    public void setPassedItems(final List<ChamberSetupAcceptanceItemBriefVo> passedItems) {
        this.passedItems = passedItems;
    }

    public void setFailedItems(final List<ChamberSetupAcceptanceItemBriefVo> failedItems) {
        this.failedItems = failedItems;
    }

    public void setWarnItems(final List<ChamberSetupAcceptanceItemBriefVo> warnItems) {
        this.warnItems = warnItems;
    }

    public void setManualItems(final List<ChamberSetupAcceptanceItemBriefVo> manualItems) {
        this.manualItems = manualItems;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ChamberSetupAcceptanceSummaryVo)) return false;
        final ChamberSetupAcceptanceSummaryVo other = (ChamberSetupAcceptanceSummaryVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$passedItems = this.getPassedItems();
        final Object other$passedItems = other.getPassedItems();
        if (this$passedItems == null ? other$passedItems != null : !this$passedItems.equals(other$passedItems)) return false;
        final Object this$failedItems = this.getFailedItems();
        final Object other$failedItems = other.getFailedItems();
        if (this$failedItems == null ? other$failedItems != null : !this$failedItems.equals(other$failedItems)) return false;
        final Object this$warnItems = this.getWarnItems();
        final Object other$warnItems = other.getWarnItems();
        if (this$warnItems == null ? other$warnItems != null : !this$warnItems.equals(other$warnItems)) return false;
        final Object this$manualItems = this.getManualItems();
        final Object other$manualItems = other.getManualItems();
        if (this$manualItems == null ? other$manualItems != null : !this$manualItems.equals(other$manualItems)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ChamberSetupAcceptanceSummaryVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $passedItems = this.getPassedItems();
        result = result * PRIME + ($passedItems == null ? 43 : $passedItems.hashCode());
        final Object $failedItems = this.getFailedItems();
        result = result * PRIME + ($failedItems == null ? 43 : $failedItems.hashCode());
        final Object $warnItems = this.getWarnItems();
        result = result * PRIME + ($warnItems == null ? 43 : $warnItems.hashCode());
        final Object $manualItems = this.getManualItems();
        result = result * PRIME + ($manualItems == null ? 43 : $manualItems.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ChamberSetupAcceptanceSummaryVo(passedItems=" + this.getPassedItems() + ", failedItems=" + this.getFailedItems() + ", warnItems=" + this.getWarnItems() + ", manualItems=" + this.getManualItems() + ")";
    }
}
