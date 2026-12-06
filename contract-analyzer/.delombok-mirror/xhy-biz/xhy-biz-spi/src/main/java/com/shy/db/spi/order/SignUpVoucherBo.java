package com.shy.db.spi.order;

import java.math.BigDecimal;

/**
 * 代金券跨域投影 BO —— 供 signup 域经 {@link VoucherSpi} 读取券信息，
 * 用于解除 signup -> order 的编译期依赖（替代 XhyVoucher 实体）。
 * 仅保留报名校验/核销记录所需的字段子集。
 */
public class SignUpVoucherBo {
    /**
     * 持有主体类型：单位
     */
    public static final int OWNER_TYPE_COMPANY = 0;
    /**
     * 持有主体类型：个人
     */
    public static final int OWNER_TYPE_PERSONAL = 1;
    /**
     * 券 ID
     */
    private Long id;
    /**
     * 券业务类型
     */
    private Integer type;
    /**
     * 关联业务 ID（活动/培训等）
     */
    private Long subjectId;
    /**
     * 持有主体类型：0-单位，1-个人
     */
    private Integer ownerType;
    /**
     * 持有主体 ID
     */
    private Long ownerId;
    /**
     * 抵扣金额
     */
    private BigDecimal amount;
    /**
     * 总数量
     */
    private Integer quantity;
    /**
     * 已使用数量
     */
    private Integer usedQuantity;

    /**
     * 是否单位券（报名校验时判断归属用）
     */
    public boolean isCompanyVoucher() {
        return ownerType != null && ownerType == OWNER_TYPE_COMPANY;
    }

    /**
     * 是否个人券（报名校验时判断归属用）
     */
    public boolean isPersonalVoucher() {
        return ownerType != null && ownerType == OWNER_TYPE_PERSONAL;
    }

    public SignUpVoucherBo() {
    }

    /**
     * 券 ID
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 券业务类型
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 关联业务 ID（活动/培训等）
     */
    public Long getSubjectId() {
        return this.subjectId;
    }

    /**
     * 持有主体类型：0-单位，1-个人
     */
    public Integer getOwnerType() {
        return this.ownerType;
    }

    /**
     * 持有主体 ID
     */
    public Long getOwnerId() {
        return this.ownerId;
    }

    /**
     * 抵扣金额
     */
    public BigDecimal getAmount() {
        return this.amount;
    }

    /**
     * 总数量
     */
    public Integer getQuantity() {
        return this.quantity;
    }

    /**
     * 已使用数量
     */
    public Integer getUsedQuantity() {
        return this.usedQuantity;
    }

    /**
     * 券 ID
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 券业务类型
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 关联业务 ID（活动/培训等）
     */
    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    /**
     * 持有主体类型：0-单位，1-个人
     */
    public void setOwnerType(final Integer ownerType) {
        this.ownerType = ownerType;
    }

    /**
     * 持有主体 ID
     */
    public void setOwnerId(final Long ownerId) {
        this.ownerId = ownerId;
    }

    /**
     * 抵扣金额
     */
    public void setAmount(final BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * 总数量
     */
    public void setQuantity(final Integer quantity) {
        this.quantity = quantity;
    }

    /**
     * 已使用数量
     */
    public void setUsedQuantity(final Integer usedQuantity) {
        this.usedQuantity = usedQuantity;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SignUpVoucherBo)) return false;
        final SignUpVoucherBo other = (SignUpVoucherBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$ownerType = this.getOwnerType();
        final Object other$ownerType = other.getOwnerType();
        if (this$ownerType == null ? other$ownerType != null : !this$ownerType.equals(other$ownerType)) return false;
        final Object this$ownerId = this.getOwnerId();
        final Object other$ownerId = other.getOwnerId();
        if (this$ownerId == null ? other$ownerId != null : !this$ownerId.equals(other$ownerId)) return false;
        final Object this$quantity = this.getQuantity();
        final Object other$quantity = other.getQuantity();
        if (this$quantity == null ? other$quantity != null : !this$quantity.equals(other$quantity)) return false;
        final Object this$usedQuantity = this.getUsedQuantity();
        final Object other$usedQuantity = other.getUsedQuantity();
        if (this$usedQuantity == null ? other$usedQuantity != null : !this$usedQuantity.equals(other$usedQuantity)) return false;
        final Object this$amount = this.getAmount();
        final Object other$amount = other.getAmount();
        if (this$amount == null ? other$amount != null : !this$amount.equals(other$amount)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SignUpVoucherBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $ownerType = this.getOwnerType();
        result = result * PRIME + ($ownerType == null ? 43 : $ownerType.hashCode());
        final Object $ownerId = this.getOwnerId();
        result = result * PRIME + ($ownerId == null ? 43 : $ownerId.hashCode());
        final Object $quantity = this.getQuantity();
        result = result * PRIME + ($quantity == null ? 43 : $quantity.hashCode());
        final Object $usedQuantity = this.getUsedQuantity();
        result = result * PRIME + ($usedQuantity == null ? 43 : $usedQuantity.hashCode());
        final Object $amount = this.getAmount();
        result = result * PRIME + ($amount == null ? 43 : $amount.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SignUpVoucherBo(id=" + this.getId() + ", type=" + this.getType() + ", subjectId=" + this.getSubjectId() + ", ownerType=" + this.getOwnerType() + ", ownerId=" + this.getOwnerId() + ", amount=" + this.getAmount() + ", quantity=" + this.getQuantity() + ", usedQuantity=" + this.getUsedQuantity() + ")";
    }
}
