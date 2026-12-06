package com.declare.entity.dto;

import java.io.Serializable;

/**
 * 模块调分公式
 *
 * @since 2026-07-06
 */
public class CategoryScoreFormulaDto implements Serializable {
    /**
     * 评分模块id
     */
    private Long categoryId;
    /**
     * 调分公式，如 [score]*1.1+5
     */
    private String formula;

    public CategoryScoreFormulaDto() {
    }

    /**
     * 评分模块id
     */
    public Long getCategoryId() {
        return this.categoryId;
    }

    /**
     * 调分公式，如 [score]*1.1+5
     */
    public String getFormula() {
        return this.formula;
    }

    /**
     * 评分模块id
     */
    public void setCategoryId(final Long categoryId) {
        this.categoryId = categoryId;
    }

    /**
     * 调分公式，如 [score]*1.1+5
     */
    public void setFormula(final String formula) {
        this.formula = formula;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CategoryScoreFormulaDto)) return false;
        final CategoryScoreFormulaDto other = (CategoryScoreFormulaDto) o;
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
        return other instanceof CategoryScoreFormulaDto;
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
        return "CategoryScoreFormulaDto(categoryId=" + this.getCategoryId() + ", formula=" + this.getFormula() + ")";
    }
}
