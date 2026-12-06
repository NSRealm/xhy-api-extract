package com.shy.db.spi.order;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 代金券使用记录实体（跨域投影）。
 * 供 signup 域经 {@link VoucherSpi} 读取券使用记录展示，解除 signup -> order 的编译期依赖。
 */
public class VoucherRecordInfo implements Serializable {
    /**
     * 主键id
     */
    private Long id;
    /**
     * 代金券id
     */
    private Long voucherId;
    /**
     * 关联xhy_sign_up_user表
     */
    private Long signUpUserId;
    /**
     * 实际抵扣金额
     */
    private BigDecimal deductionAmount;
    /**
     * 受益人用户id（实际使用优惠券的人，可能与操作人不同）
     */
    private Long beneficiaryUserId;
    /**
     * 使用数量
     */
    private Integer useQuantity;
    /**
     * 核销状态：0-已核销，1-已撤销
     */
    private Integer useStatus;
    /**
     * 核销备注
     */
    private String remark;
    /**
     * 核销时间
     */
    private Date useTime;
    /**
     * 撤销时间
     */
    private Date cancelTime;
    /**
     * 撤销原因
     */
    private String cancelReason;
    /**
     * 代金券金额
     */
    private BigDecimal amount;
    /**
     * 代金券名称/描述
     */
    private String voucherName;

    public VoucherRecordInfo() {
    }

    /**
     * 主键id
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 代金券id
     */
    public Long getVoucherId() {
        return this.voucherId;
    }

    /**
     * 关联xhy_sign_up_user表
     */
    public Long getSignUpUserId() {
        return this.signUpUserId;
    }

    /**
     * 实际抵扣金额
     */
    public BigDecimal getDeductionAmount() {
        return this.deductionAmount;
    }

    /**
     * 受益人用户id（实际使用优惠券的人，可能与操作人不同）
     */
    public Long getBeneficiaryUserId() {
        return this.beneficiaryUserId;
    }

    /**
     * 使用数量
     */
    public Integer getUseQuantity() {
        return this.useQuantity;
    }

    /**
     * 核销状态：0-已核销，1-已撤销
     */
    public Integer getUseStatus() {
        return this.useStatus;
    }

    /**
     * 核销备注
     */
    public String getRemark() {
        return this.remark;
    }

    /**
     * 核销时间
     */
    public Date getUseTime() {
        return this.useTime;
    }

    /**
     * 撤销时间
     */
    public Date getCancelTime() {
        return this.cancelTime;
    }

    /**
     * 撤销原因
     */
    public String getCancelReason() {
        return this.cancelReason;
    }

    /**
     * 代金券金额
     */
    public BigDecimal getAmount() {
        return this.amount;
    }

    /**
     * 代金券名称/描述
     */
    public String getVoucherName() {
        return this.voucherName;
    }

    /**
     * 主键id
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 代金券id
     */
    public void setVoucherId(final Long voucherId) {
        this.voucherId = voucherId;
    }

    /**
     * 关联xhy_sign_up_user表
     */
    public void setSignUpUserId(final Long signUpUserId) {
        this.signUpUserId = signUpUserId;
    }

    /**
     * 实际抵扣金额
     */
    public void setDeductionAmount(final BigDecimal deductionAmount) {
        this.deductionAmount = deductionAmount;
    }

    /**
     * 受益人用户id（实际使用优惠券的人，可能与操作人不同）
     */
    public void setBeneficiaryUserId(final Long beneficiaryUserId) {
        this.beneficiaryUserId = beneficiaryUserId;
    }

    /**
     * 使用数量
     */
    public void setUseQuantity(final Integer useQuantity) {
        this.useQuantity = useQuantity;
    }

    /**
     * 核销状态：0-已核销，1-已撤销
     */
    public void setUseStatus(final Integer useStatus) {
        this.useStatus = useStatus;
    }

    /**
     * 核销备注
     */
    public void setRemark(final String remark) {
        this.remark = remark;
    }

    /**
     * 核销时间
     */
    public void setUseTime(final Date useTime) {
        this.useTime = useTime;
    }

    /**
     * 撤销时间
     */
    public void setCancelTime(final Date cancelTime) {
        this.cancelTime = cancelTime;
    }

    /**
     * 撤销原因
     */
    public void setCancelReason(final String cancelReason) {
        this.cancelReason = cancelReason;
    }

    /**
     * 代金券金额
     */
    public void setAmount(final BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * 代金券名称/描述
     */
    public void setVoucherName(final String voucherName) {
        this.voucherName = voucherName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof VoucherRecordInfo)) return false;
        final VoucherRecordInfo other = (VoucherRecordInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$voucherId = this.getVoucherId();
        final Object other$voucherId = other.getVoucherId();
        if (this$voucherId == null ? other$voucherId != null : !this$voucherId.equals(other$voucherId)) return false;
        final Object this$signUpUserId = this.getSignUpUserId();
        final Object other$signUpUserId = other.getSignUpUserId();
        if (this$signUpUserId == null ? other$signUpUserId != null : !this$signUpUserId.equals(other$signUpUserId)) return false;
        final Object this$beneficiaryUserId = this.getBeneficiaryUserId();
        final Object other$beneficiaryUserId = other.getBeneficiaryUserId();
        if (this$beneficiaryUserId == null ? other$beneficiaryUserId != null : !this$beneficiaryUserId.equals(other$beneficiaryUserId)) return false;
        final Object this$useQuantity = this.getUseQuantity();
        final Object other$useQuantity = other.getUseQuantity();
        if (this$useQuantity == null ? other$useQuantity != null : !this$useQuantity.equals(other$useQuantity)) return false;
        final Object this$useStatus = this.getUseStatus();
        final Object other$useStatus = other.getUseStatus();
        if (this$useStatus == null ? other$useStatus != null : !this$useStatus.equals(other$useStatus)) return false;
        final Object this$deductionAmount = this.getDeductionAmount();
        final Object other$deductionAmount = other.getDeductionAmount();
        if (this$deductionAmount == null ? other$deductionAmount != null : !this$deductionAmount.equals(other$deductionAmount)) return false;
        final Object this$remark = this.getRemark();
        final Object other$remark = other.getRemark();
        if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
        final Object this$useTime = this.getUseTime();
        final Object other$useTime = other.getUseTime();
        if (this$useTime == null ? other$useTime != null : !this$useTime.equals(other$useTime)) return false;
        final Object this$cancelTime = this.getCancelTime();
        final Object other$cancelTime = other.getCancelTime();
        if (this$cancelTime == null ? other$cancelTime != null : !this$cancelTime.equals(other$cancelTime)) return false;
        final Object this$cancelReason = this.getCancelReason();
        final Object other$cancelReason = other.getCancelReason();
        if (this$cancelReason == null ? other$cancelReason != null : !this$cancelReason.equals(other$cancelReason)) return false;
        final Object this$amount = this.getAmount();
        final Object other$amount = other.getAmount();
        if (this$amount == null ? other$amount != null : !this$amount.equals(other$amount)) return false;
        final Object this$voucherName = this.getVoucherName();
        final Object other$voucherName = other.getVoucherName();
        if (this$voucherName == null ? other$voucherName != null : !this$voucherName.equals(other$voucherName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof VoucherRecordInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $voucherId = this.getVoucherId();
        result = result * PRIME + ($voucherId == null ? 43 : $voucherId.hashCode());
        final Object $signUpUserId = this.getSignUpUserId();
        result = result * PRIME + ($signUpUserId == null ? 43 : $signUpUserId.hashCode());
        final Object $beneficiaryUserId = this.getBeneficiaryUserId();
        result = result * PRIME + ($beneficiaryUserId == null ? 43 : $beneficiaryUserId.hashCode());
        final Object $useQuantity = this.getUseQuantity();
        result = result * PRIME + ($useQuantity == null ? 43 : $useQuantity.hashCode());
        final Object $useStatus = this.getUseStatus();
        result = result * PRIME + ($useStatus == null ? 43 : $useStatus.hashCode());
        final Object $deductionAmount = this.getDeductionAmount();
        result = result * PRIME + ($deductionAmount == null ? 43 : $deductionAmount.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        final Object $useTime = this.getUseTime();
        result = result * PRIME + ($useTime == null ? 43 : $useTime.hashCode());
        final Object $cancelTime = this.getCancelTime();
        result = result * PRIME + ($cancelTime == null ? 43 : $cancelTime.hashCode());
        final Object $cancelReason = this.getCancelReason();
        result = result * PRIME + ($cancelReason == null ? 43 : $cancelReason.hashCode());
        final Object $amount = this.getAmount();
        result = result * PRIME + ($amount == null ? 43 : $amount.hashCode());
        final Object $voucherName = this.getVoucherName();
        result = result * PRIME + ($voucherName == null ? 43 : $voucherName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "VoucherRecordInfo(id=" + this.getId() + ", voucherId=" + this.getVoucherId() + ", signUpUserId=" + this.getSignUpUserId() + ", deductionAmount=" + this.getDeductionAmount() + ", beneficiaryUserId=" + this.getBeneficiaryUserId() + ", useQuantity=" + this.getUseQuantity() + ", useStatus=" + this.getUseStatus() + ", remark=" + this.getRemark() + ", useTime=" + this.getUseTime() + ", cancelTime=" + this.getCancelTime() + ", cancelReason=" + this.getCancelReason() + ", amount=" + this.getAmount() + ", voucherName=" + this.getVoucherName() + ")";
    }
}
