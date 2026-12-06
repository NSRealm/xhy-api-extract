package com.shy.common.dto;

import java.io.Serializable;

/**
 * 专家评审打分类别空项修正配置
 */
public class ScoreCategoryEmptyCorrectConfig implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long categoryId;
    private String formula;

    public ScoreCategoryEmptyCorrectConfig() {
    }

    public Long getCategoryId() {
        return this.categoryId;
    }

    public String getFormula() {
        return this.formula;
    }

    public void setCategoryId(final Long categoryId) {
        this.categoryId = categoryId;
    }

    public void setFormula(final String formula) {
        this.formula = formula;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ScoreCategoryEmptyCorrectConfig)) return false;
        final ScoreCategoryEmptyCorrectConfig other = (ScoreCategoryEmptyCorrectConfig) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$categoryId = this.getCategoryId();
        final Object other$categoryId = other.getCategoryId();
        if (this$categoryId == null ? other$categoryId != null : !this$categoryId.equals(other$categoryId)) return false;
        final Object this$formula = this.getFormula();
        final Object other$formula = other.getFormula();
        if (this$formula == null ? other$formula != null : !this$formula.equals(other$formula)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ScoreCategoryEmptyCorrectConfig;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $categoryId = this.getCategoryId();
        result = result * PRIME + ($categoryId == null ? 43 : $categoryId.hashCode());
        final Object $formula = this.getFormula();
        result = result * PRIME + ($formula == null ? 43 : $formula.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ScoreCategoryEmptyCorrectConfig(categoryId=" + this.getCategoryId() + ", formula=" + this.getFormula() + ")";
    }
}
