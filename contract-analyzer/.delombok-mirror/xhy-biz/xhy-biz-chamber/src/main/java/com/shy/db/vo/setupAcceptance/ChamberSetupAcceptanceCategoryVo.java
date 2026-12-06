package com.shy.db.vo.setupAcceptance;

import java.util.List;

public class ChamberSetupAcceptanceCategoryVo {
    private String categoryName;
    private List<ChamberSetupAcceptanceItemVo> items;

    public ChamberSetupAcceptanceCategoryVo() {
    }

    public String getCategoryName() {
        return this.categoryName;
    }

    public List<ChamberSetupAcceptanceItemVo> getItems() {
        return this.items;
    }

    public void setCategoryName(final String categoryName) {
        this.categoryName = categoryName;
    }

    public void setItems(final List<ChamberSetupAcceptanceItemVo> items) {
        this.items = items;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ChamberSetupAcceptanceCategoryVo)) return false;
        final ChamberSetupAcceptanceCategoryVo other = (ChamberSetupAcceptanceCategoryVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$categoryName = this.getCategoryName();
        final Object other$categoryName = other.getCategoryName();
        if (this$categoryName == null ? other$categoryName != null : !this$categoryName.equals(other$categoryName)) return false;
        final Object this$items = this.getItems();
        final Object other$items = other.getItems();
        if (this$items == null ? other$items != null : !this$items.equals(other$items)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ChamberSetupAcceptanceCategoryVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $categoryName = this.getCategoryName();
        result = result * PRIME + ($categoryName == null ? 43 : $categoryName.hashCode());
        final Object $items = this.getItems();
        result = result * PRIME + ($items == null ? 43 : $items.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ChamberSetupAcceptanceCategoryVo(categoryName=" + this.getCategoryName() + ", items=" + this.getItems() + ")";
    }
}
