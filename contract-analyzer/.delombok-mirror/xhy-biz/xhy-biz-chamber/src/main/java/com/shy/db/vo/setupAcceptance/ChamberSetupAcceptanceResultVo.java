package com.shy.db.vo.setupAcceptance;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class ChamberSetupAcceptanceResultVo {
    private Integer shId;
    private String chamberName;
    private Integer chamberType;
    private Integer totalCount;
    private Integer passCount;
    private Integer failCount;
    private Integer warnCount;
    private Integer manualCount;
    private ChamberSetupAcceptanceSummaryVo summary;
    private List<ChamberSetupAcceptanceCategoryVo> categories;
    private ChamberSetupAcceptanceProcessFlowsVo processFlows;

    public ChamberSetupAcceptanceResultVo() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getChamberName() {
        return this.chamberName;
    }

    public Integer getChamberType() {
        return this.chamberType;
    }

    public Integer getTotalCount() {
        return this.totalCount;
    }

    public Integer getPassCount() {
        return this.passCount;
    }

    public Integer getFailCount() {
        return this.failCount;
    }

    public Integer getWarnCount() {
        return this.warnCount;
    }

    public Integer getManualCount() {
        return this.manualCount;
    }

    public ChamberSetupAcceptanceSummaryVo getSummary() {
        return this.summary;
    }

    public List<ChamberSetupAcceptanceCategoryVo> getCategories() {
        return this.categories;
    }

    public ChamberSetupAcceptanceProcessFlowsVo getProcessFlows() {
        return this.processFlows;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setChamberName(final String chamberName) {
        this.chamberName = chamberName;
    }

    public void setChamberType(final Integer chamberType) {
        this.chamberType = chamberType;
    }

    public void setTotalCount(final Integer totalCount) {
        this.totalCount = totalCount;
    }

    public void setPassCount(final Integer passCount) {
        this.passCount = passCount;
    }

    public void setFailCount(final Integer failCount) {
        this.failCount = failCount;
    }

    public void setWarnCount(final Integer warnCount) {
        this.warnCount = warnCount;
    }

    public void setManualCount(final Integer manualCount) {
        this.manualCount = manualCount;
    }

    public void setSummary(final ChamberSetupAcceptanceSummaryVo summary) {
        this.summary = summary;
    }

    public void setCategories(final List<ChamberSetupAcceptanceCategoryVo> categories) {
        this.categories = categories;
    }

    public void setProcessFlows(final ChamberSetupAcceptanceProcessFlowsVo processFlows) {
        this.processFlows = processFlows;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ChamberSetupAcceptanceResultVo)) return false;
        final ChamberSetupAcceptanceResultVo other = (ChamberSetupAcceptanceResultVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$chamberType = this.getChamberType();
        final Object other$chamberType = other.getChamberType();
        if (this$chamberType == null ? other$chamberType != null : !this$chamberType.equals(other$chamberType)) return false;
        final Object this$totalCount = this.getTotalCount();
        final Object other$totalCount = other.getTotalCount();
        if (this$totalCount == null ? other$totalCount != null : !this$totalCount.equals(other$totalCount)) return false;
        final Object this$passCount = this.getPassCount();
        final Object other$passCount = other.getPassCount();
        if (this$passCount == null ? other$passCount != null : !this$passCount.equals(other$passCount)) return false;
        final Object this$failCount = this.getFailCount();
        final Object other$failCount = other.getFailCount();
        if (this$failCount == null ? other$failCount != null : !this$failCount.equals(other$failCount)) return false;
        final Object this$warnCount = this.getWarnCount();
        final Object other$warnCount = other.getWarnCount();
        if (this$warnCount == null ? other$warnCount != null : !this$warnCount.equals(other$warnCount)) return false;
        final Object this$manualCount = this.getManualCount();
        final Object other$manualCount = other.getManualCount();
        if (this$manualCount == null ? other$manualCount != null : !this$manualCount.equals(other$manualCount)) return false;
        final Object this$chamberName = this.getChamberName();
        final Object other$chamberName = other.getChamberName();
        if (this$chamberName == null ? other$chamberName != null : !this$chamberName.equals(other$chamberName)) return false;
        final Object this$summary = this.getSummary();
        final Object other$summary = other.getSummary();
        if (this$summary == null ? other$summary != null : !this$summary.equals(other$summary)) return false;
        final Object this$categories = this.getCategories();
        final Object other$categories = other.getCategories();
        if (this$categories == null ? other$categories != null : !this$categories.equals(other$categories)) return false;
        final Object this$processFlows = this.getProcessFlows();
        final Object other$processFlows = other.getProcessFlows();
        if (this$processFlows == null ? other$processFlows != null : !this$processFlows.equals(other$processFlows)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ChamberSetupAcceptanceResultVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $chamberType = this.getChamberType();
        result = result * PRIME + ($chamberType == null ? 43 : $chamberType.hashCode());
        final Object $totalCount = this.getTotalCount();
        result = result * PRIME + ($totalCount == null ? 43 : $totalCount.hashCode());
        final Object $passCount = this.getPassCount();
        result = result * PRIME + ($passCount == null ? 43 : $passCount.hashCode());
        final Object $failCount = this.getFailCount();
        result = result * PRIME + ($failCount == null ? 43 : $failCount.hashCode());
        final Object $warnCount = this.getWarnCount();
        result = result * PRIME + ($warnCount == null ? 43 : $warnCount.hashCode());
        final Object $manualCount = this.getManualCount();
        result = result * PRIME + ($manualCount == null ? 43 : $manualCount.hashCode());
        final Object $chamberName = this.getChamberName();
        result = result * PRIME + ($chamberName == null ? 43 : $chamberName.hashCode());
        final Object $summary = this.getSummary();
        result = result * PRIME + ($summary == null ? 43 : $summary.hashCode());
        final Object $categories = this.getCategories();
        result = result * PRIME + ($categories == null ? 43 : $categories.hashCode());
        final Object $processFlows = this.getProcessFlows();
        result = result * PRIME + ($processFlows == null ? 43 : $processFlows.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ChamberSetupAcceptanceResultVo(shId=" + this.getShId() + ", chamberName=" + this.getChamberName() + ", chamberType=" + this.getChamberType() + ", totalCount=" + this.getTotalCount() + ", passCount=" + this.getPassCount() + ", failCount=" + this.getFailCount() + ", warnCount=" + this.getWarnCount() + ", manualCount=" + this.getManualCount() + ", summary=" + this.getSummary() + ", categories=" + this.getCategories() + ", processFlows=" + this.getProcessFlows() + ")";
    }
}
