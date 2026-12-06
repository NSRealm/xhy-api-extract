package com.shy.db.spi.order;

import java.math.BigDecimal;

/**
 * 代金券使用记录写入参数 BO —— signup 域经 {@link VoucherSpi} 提交券核销记录，
 * 避免向 order 域暴露 XhySignUpUser 实体。
 */
public class SignUpVoucherUseBo {
    /**
     * 报名用户 ID（xhy_sign_up_user.id）
     */
    private Long signUpUserId;
    /**
     * 代金券 ID
     */
    private Long voucherId;
    /**
     * 受益人用户 ID（实际使用优惠券的人，可能与操作人不同）
     */
    private Long beneficiaryUserId;
    /**
     * 商会 ID
     */
    private Integer shId;
    /**
     * 原始应付金额（多票种 originalFee 汇总，供抵扣金额计算）
     */
    private BigDecimal originFee;

    public SignUpVoucherUseBo() {
    }

    /**
     * 报名用户 ID（xhy_sign_up_user.id）
     */
    public Long getSignUpUserId() {
        return this.signUpUserId;
    }

    /**
     * 代金券 ID
     */
    public Long getVoucherId() {
        return this.voucherId;
    }

    /**
     * 受益人用户 ID（实际使用优惠券的人，可能与操作人不同）
     */
    public Long getBeneficiaryUserId() {
        return this.beneficiaryUserId;
    }

    /**
     * 商会 ID
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 原始应付金额（多票种 originalFee 汇总，供抵扣金额计算）
     */
    public BigDecimal getOriginFee() {
        return this.originFee;
    }

    /**
     * 报名用户 ID（xhy_sign_up_user.id）
     */
    public void setSignUpUserId(final Long signUpUserId) {
        this.signUpUserId = signUpUserId;
    }

    /**
     * 代金券 ID
     */
    public void setVoucherId(final Long voucherId) {
        this.voucherId = voucherId;
    }

    /**
     * 受益人用户 ID（实际使用优惠券的人，可能与操作人不同）
     */
    public void setBeneficiaryUserId(final Long beneficiaryUserId) {
        this.beneficiaryUserId = beneficiaryUserId;
    }

    /**
     * 商会 ID
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 原始应付金额（多票种 originalFee 汇总，供抵扣金额计算）
     */
    public void setOriginFee(final BigDecimal originFee) {
        this.originFee = originFee;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SignUpVoucherUseBo)) return false;
        final SignUpVoucherUseBo other = (SignUpVoucherUseBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$signUpUserId = this.getSignUpUserId();
        final Object other$signUpUserId = other.getSignUpUserId();
        if (this$signUpUserId == null ? other$signUpUserId != null : !this$signUpUserId.equals(other$signUpUserId)) return false;
        final Object this$voucherId = this.getVoucherId();
        final Object other$voucherId = other.getVoucherId();
        if (this$voucherId == null ? other$voucherId != null : !this$voucherId.equals(other$voucherId)) return false;
        final Object this$beneficiaryUserId = this.getBeneficiaryUserId();
        final Object other$beneficiaryUserId = other.getBeneficiaryUserId();
        if (this$beneficiaryUserId == null ? other$beneficiaryUserId != null : !this$beneficiaryUserId.equals(other$beneficiaryUserId)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$originFee = this.getOriginFee();
        final Object other$originFee = other.getOriginFee();
        if (this$originFee == null ? other$originFee != null : !this$originFee.equals(other$originFee)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SignUpVoucherUseBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $signUpUserId = this.getSignUpUserId();
        result = result * PRIME + ($signUpUserId == null ? 43 : $signUpUserId.hashCode());
        final Object $voucherId = this.getVoucherId();
        result = result * PRIME + ($voucherId == null ? 43 : $voucherId.hashCode());
        final Object $beneficiaryUserId = this.getBeneficiaryUserId();
        result = result * PRIME + ($beneficiaryUserId == null ? 43 : $beneficiaryUserId.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $originFee = this.getOriginFee();
        result = result * PRIME + ($originFee == null ? 43 : $originFee.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SignUpVoucherUseBo(signUpUserId=" + this.getSignUpUserId() + ", voucherId=" + this.getVoucherId() + ", beneficiaryUserId=" + this.getBeneficiaryUserId() + ", shId=" + this.getShId() + ", originFee=" + this.getOriginFee() + ")";
    }
}
