package com.shy.db.dto;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * 管理端新增或编辑活动专家任务信息。
 */
public class SignUpExpertSaveDto {
    /**
     * 新增时必传，编辑时不修改专家
     */
    private Long expertId;
    @NotBlank(message = "专家任务不能为空")
    @Size(max = 100, message = "专家任务不能超过100字")
    private String expertTask;
    @Size(max = 100, message = "劳务费用事项不能超过100字")
    private String laborFeeItem;
    @DecimalMin(value = "0.01", message = "发放劳务费必须大于0")
    @Digits(integer = 8, fraction = 2, message = "发放劳务费最多支持8位整数和2位小数")
    private BigDecimal laborAmount;
    @DecimalMin(value = "0.01", message = "实发金额必须大于0")
    @Digits(integer = 8, fraction = 2, message = "实发金额最多支持8位整数和2位小数")
    private BigDecimal actualAmount;

    public SignUpExpertSaveDto() {
    }

    /**
     * 新增时必传，编辑时不修改专家
     */
    public Long getExpertId() {
        return this.expertId;
    }

    public String getExpertTask() {
        return this.expertTask;
    }

    public String getLaborFeeItem() {
        return this.laborFeeItem;
    }

    public BigDecimal getLaborAmount() {
        return this.laborAmount;
    }

    public BigDecimal getActualAmount() {
        return this.actualAmount;
    }

    /**
     * 新增时必传，编辑时不修改专家
     */
    public void setExpertId(final Long expertId) {
        this.expertId = expertId;
    }

    public void setExpertTask(final String expertTask) {
        this.expertTask = expertTask;
    }

    public void setLaborFeeItem(final String laborFeeItem) {
        this.laborFeeItem = laborFeeItem;
    }

    public void setLaborAmount(final BigDecimal laborAmount) {
        this.laborAmount = laborAmount;
    }

    public void setActualAmount(final BigDecimal actualAmount) {
        this.actualAmount = actualAmount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SignUpExpertSaveDto)) return false;
        final SignUpExpertSaveDto other = (SignUpExpertSaveDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$expertId = this.getExpertId();
        final Object other$expertId = other.getExpertId();
        if (this$expertId == null ? other$expertId != null : !this$expertId.equals(other$expertId)) return false;
        final Object this$expertTask = this.getExpertTask();
        final Object other$expertTask = other.getExpertTask();
        if (this$expertTask == null ? other$expertTask != null : !this$expertTask.equals(other$expertTask)) return false;
        final Object this$laborFeeItem = this.getLaborFeeItem();
        final Object other$laborFeeItem = other.getLaborFeeItem();
        if (this$laborFeeItem == null ? other$laborFeeItem != null : !this$laborFeeItem.equals(other$laborFeeItem)) return false;
        final Object this$laborAmount = this.getLaborAmount();
        final Object other$laborAmount = other.getLaborAmount();
        if (this$laborAmount == null ? other$laborAmount != null : !this$laborAmount.equals(other$laborAmount)) return false;
        final Object this$actualAmount = this.getActualAmount();
        final Object other$actualAmount = other.getActualAmount();
        if (this$actualAmount == null ? other$actualAmount != null : !this$actualAmount.equals(other$actualAmount)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SignUpExpertSaveDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $expertId = this.getExpertId();
        result = result * PRIME + ($expertId == null ? 43 : $expertId.hashCode());
        final Object $expertTask = this.getExpertTask();
        result = result * PRIME + ($expertTask == null ? 43 : $expertTask.hashCode());
        final Object $laborFeeItem = this.getLaborFeeItem();
        result = result * PRIME + ($laborFeeItem == null ? 43 : $laborFeeItem.hashCode());
        final Object $laborAmount = this.getLaborAmount();
        result = result * PRIME + ($laborAmount == null ? 43 : $laborAmount.hashCode());
        final Object $actualAmount = this.getActualAmount();
        result = result * PRIME + ($actualAmount == null ? 43 : $actualAmount.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SignUpExpertSaveDto(expertId=" + this.getExpertId() + ", expertTask=" + this.getExpertTask() + ", laborFeeItem=" + this.getLaborFeeItem() + ", laborAmount=" + this.getLaborAmount() + ", actualAmount=" + this.getActualAmount() + ")";
    }
}
