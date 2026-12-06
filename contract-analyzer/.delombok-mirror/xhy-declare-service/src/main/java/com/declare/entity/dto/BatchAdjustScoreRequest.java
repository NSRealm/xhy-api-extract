package com.declare.entity.dto;

import java.io.Serializable;
import java.util.List;

/**
 * 批量调整专家会审修正分请求
 *
 * @since 2026-07-06
 */
public class BatchAdjustScoreRequest implements Serializable {
    /**
     * 商会id
     */
    private Integer shId;
    /**
     * 轮次id列表
     */
    private List<Long> roundIds;
    /**
     * 调整类型：total 按总分 / category 按模块分
     */
    private String adjustType;
    /**
     * 总分调分公式（adjustType=total 时使用）
     */
    private String formula;
    /**
     * 模块调分公式列表（adjustType=category 时使用）
     */
    private List<CategoryScoreFormulaDto> categoryFormulas;

    public BatchAdjustScoreRequest() {
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 轮次id列表
     */
    public List<Long> getRoundIds() {
        return this.roundIds;
    }

    /**
     * 调整类型：total 按总分 / category 按模块分
     */
    public String getAdjustType() {
        return this.adjustType;
    }

    /**
     * 总分调分公式（adjustType=total 时使用）
     */
    public String getFormula() {
        return this.formula;
    }

    /**
     * 模块调分公式列表（adjustType=category 时使用）
     */
    public List<CategoryScoreFormulaDto> getCategoryFormulas() {
        return this.categoryFormulas;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 轮次id列表
     */
    public void setRoundIds(final List<Long> roundIds) {
        this.roundIds = roundIds;
    }

    /**
     * 调整类型：total 按总分 / category 按模块分
     */
    public void setAdjustType(final String adjustType) {
        this.adjustType = adjustType;
    }

    /**
     * 总分调分公式（adjustType=total 时使用）
     */
    public void setFormula(final String formula) {
        this.formula = formula;
    }

    /**
     * 模块调分公式列表（adjustType=category 时使用）
     */
    public void setCategoryFormulas(final List<CategoryScoreFormulaDto> categoryFormulas) {
        this.categoryFormulas = categoryFormulas;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof BatchAdjustScoreRequest)) return false;
        final BatchAdjustScoreRequest other = (BatchAdjustScoreRequest) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$roundIds = this.getRoundIds();
        final Object other$roundIds = other.getRoundIds();
        if (this$roundIds == null ? other$roundIds != null : !this$roundIds.equals(other$roundIds)) return false;
        final Object this$adjustType = this.getAdjustType();
        final Object other$adjustType = other.getAdjustType();
        if (this$adjustType == null ? other$adjustType != null : !this$adjustType.equals(other$adjustType)) return false;
        final Object this$formula = this.getFormula();
        final Object other$formula = other.getFormula();
        if (this$formula == null ? other$formula != null : !this$formula.equals(other$formula)) return false;
        final Object this$categoryFormulas = this.getCategoryFormulas();
        final Object other$categoryFormulas = other.getCategoryFormulas();
        if (this$categoryFormulas == null ? other$categoryFormulas != null : !this$categoryFormulas.equals(other$categoryFormulas)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof BatchAdjustScoreRequest;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $roundIds = this.getRoundIds();
        result = result * PRIME + ($roundIds == null ? 43 : $roundIds.hashCode());
        final Object $adjustType = this.getAdjustType();
        result = result * PRIME + ($adjustType == null ? 43 : $adjustType.hashCode());
        final Object $formula = this.getFormula();
        result = result * PRIME + ($formula == null ? 43 : $formula.hashCode());
        final Object $categoryFormulas = this.getCategoryFormulas();
        result = result * PRIME + ($categoryFormulas == null ? 43 : $categoryFormulas.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "BatchAdjustScoreRequest(shId=" + this.getShId() + ", roundIds=" + this.getRoundIds() + ", adjustType=" + this.getAdjustType() + ", formula=" + this.getFormula() + ", categoryFormulas=" + this.getCategoryFormulas() + ")";
    }
}
