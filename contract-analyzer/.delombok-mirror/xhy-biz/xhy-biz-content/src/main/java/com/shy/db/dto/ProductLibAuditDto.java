package com.shy.db.dto;

import java.io.Serializable;

/**
 * 产品库审核入参。
 */
public class ProductLibAuditDto implements Serializable {
    private Integer shId;
    private Long id;
    /**
     * 1 通过 / -1 驳回
     */
    private Integer auditStatus;
    /**
     * 产品编号：通过时必填
     */
    private String productNo;
    /**
     * 驳回原因：驳回时必填
     */
    private String reason;
    private static final long serialVersionUID = 1L;

    public ProductLibAuditDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getId() {
        return this.id;
    }

    /**
     * 1 通过 / -1 驳回
     */
    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    /**
     * 产品编号：通过时必填
     */
    public String getProductNo() {
        return this.productNo;
    }

    /**
     * 驳回原因：驳回时必填
     */
    public String getReason() {
        return this.reason;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 1 通过 / -1 驳回
     */
    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    /**
     * 产品编号：通过时必填
     */
    public void setProductNo(final String productNo) {
        this.productNo = productNo;
    }

    /**
     * 驳回原因：驳回时必填
     */
    public void setReason(final String reason) {
        this.reason = reason;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProductLibAuditDto)) return false;
        final ProductLibAuditDto other = (ProductLibAuditDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$productNo = this.getProductNo();
        final Object other$productNo = other.getProductNo();
        if (this$productNo == null ? other$productNo != null : !this$productNo.equals(other$productNo)) return false;
        final Object this$reason = this.getReason();
        final Object other$reason = other.getReason();
        if (this$reason == null ? other$reason != null : !this$reason.equals(other$reason)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProductLibAuditDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $productNo = this.getProductNo();
        result = result * PRIME + ($productNo == null ? 43 : $productNo.hashCode());
        final Object $reason = this.getReason();
        result = result * PRIME + ($reason == null ? 43 : $reason.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProductLibAuditDto(shId=" + this.getShId() + ", id=" + this.getId() + ", auditStatus=" + this.getAuditStatus() + ", productNo=" + this.getProductNo() + ", reason=" + this.getReason() + ")";
    }
}
