package com.shy.db.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Schema(description = "代金券信息bo")
public class VoucherInfoBo implements Serializable {
    /**
     * 业务类型：0-活动
     */
    @NotNull(message = "业务类型不能为空！")
    @Schema(description = "业务类型：0-活动")
    private Integer type;
    /**
     * 关联的业务id
     */
    @NotNull(message = "关联业务id不能为空！")
    @Schema(description = "关联的业务ID")
    private Long subjectId;
    /**
     * 抵扣金额
     */
    @NotNull(message = "抵扣金额不能为空！")
    @Schema(description = "抵扣金额")
    private BigDecimal amount;
    /**
     * 有效期开始时间
     */
    @Schema(description = "有效期开始时间")
    private Date validStartTime;
    /**
     * 有效期结束时间
     */
    @Schema(description = "有效期结束时间")
    private Date validEndTime;
    /**
     * 代金券数量
     */
    @Min(value = 1, message = "代金券数量错误！")
    @Schema(description = "代金券数量")
    private Integer quantity;
    /**
     * 代金券名称/描述
     */
    @Schema(description = "代金券名称/描述")
    private String voucherName;
    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;
    private static final long serialVersionUID = 1L;

    public VoucherInfoBo() {
    }

    /**
     * 业务类型：0-活动
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 关联的业务id
     */
    public Long getSubjectId() {
        return this.subjectId;
    }

    /**
     * 抵扣金额
     */
    public BigDecimal getAmount() {
        return this.amount;
    }

    /**
     * 有效期开始时间
     */
    public Date getValidStartTime() {
        return this.validStartTime;
    }

    /**
     * 有效期结束时间
     */
    public Date getValidEndTime() {
        return this.validEndTime;
    }

    /**
     * 代金券数量
     */
    public Integer getQuantity() {
        return this.quantity;
    }

    /**
     * 代金券名称/描述
     */
    public String getVoucherName() {
        return this.voucherName;
    }

    /**
     * 备注
     */
    public String getRemark() {
        return this.remark;
    }

    /**
     * 业务类型：0-活动
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 关联的业务id
     */
    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    /**
     * 抵扣金额
     */
    public void setAmount(final BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * 有效期开始时间
     */
    public void setValidStartTime(final Date validStartTime) {
        this.validStartTime = validStartTime;
    }

    /**
     * 有效期结束时间
     */
    public void setValidEndTime(final Date validEndTime) {
        this.validEndTime = validEndTime;
    }

    /**
     * 代金券数量
     */
    public void setQuantity(final Integer quantity) {
        this.quantity = quantity;
    }

    /**
     * 代金券名称/描述
     */
    public void setVoucherName(final String voucherName) {
        this.voucherName = voucherName;
    }

    /**
     * 备注
     */
    public void setRemark(final String remark) {
        this.remark = remark;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof VoucherInfoBo)) return false;
        final VoucherInfoBo other = (VoucherInfoBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$quantity = this.getQuantity();
        final Object other$quantity = other.getQuantity();
        if (this$quantity == null ? other$quantity != null : !this$quantity.equals(other$quantity)) return false;
        final Object this$amount = this.getAmount();
        final Object other$amount = other.getAmount();
        if (this$amount == null ? other$amount != null : !this$amount.equals(other$amount)) return false;
        final Object this$validStartTime = this.getValidStartTime();
        final Object other$validStartTime = other.getValidStartTime();
        if (this$validStartTime == null ? other$validStartTime != null : !this$validStartTime.equals(other$validStartTime)) return false;
        final Object this$validEndTime = this.getValidEndTime();
        final Object other$validEndTime = other.getValidEndTime();
        if (this$validEndTime == null ? other$validEndTime != null : !this$validEndTime.equals(other$validEndTime)) return false;
        final Object this$voucherName = this.getVoucherName();
        final Object other$voucherName = other.getVoucherName();
        if (this$voucherName == null ? other$voucherName != null : !this$voucherName.equals(other$voucherName)) return false;
        final Object this$remark = this.getRemark();
        final Object other$remark = other.getRemark();
        if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof VoucherInfoBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $quantity = this.getQuantity();
        result = result * PRIME + ($quantity == null ? 43 : $quantity.hashCode());
        final Object $amount = this.getAmount();
        result = result * PRIME + ($amount == null ? 43 : $amount.hashCode());
        final Object $validStartTime = this.getValidStartTime();
        result = result * PRIME + ($validStartTime == null ? 43 : $validStartTime.hashCode());
        final Object $validEndTime = this.getValidEndTime();
        result = result * PRIME + ($validEndTime == null ? 43 : $validEndTime.hashCode());
        final Object $voucherName = this.getVoucherName();
        result = result * PRIME + ($voucherName == null ? 43 : $voucherName.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "VoucherInfoBo(type=" + this.getType() + ", subjectId=" + this.getSubjectId() + ", amount=" + this.getAmount() + ", validStartTime=" + this.getValidStartTime() + ", validEndTime=" + this.getValidEndTime() + ", quantity=" + this.getQuantity() + ", voucherName=" + this.getVoucherName() + ", remark=" + this.getRemark() + ")";
    }
}
