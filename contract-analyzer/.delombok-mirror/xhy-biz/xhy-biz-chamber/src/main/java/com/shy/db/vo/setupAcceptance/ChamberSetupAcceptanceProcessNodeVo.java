package com.shy.db.vo.setupAcceptance;

import java.math.BigDecimal;

public class ChamberSetupAcceptanceProcessNodeVo {
    private Long id;
    private String name;
    private String type;
    private String typeName;
    private Integer sortOrder;
    private Boolean onceNode;
    private BigDecimal feeAmount;
    private Boolean onShow;

    public ChamberSetupAcceptanceProcessNodeVo() {
    }

    public Long getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public String getType() {
        return this.type;
    }

    public String getTypeName() {
        return this.typeName;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Boolean getOnceNode() {
        return this.onceNode;
    }

    public BigDecimal getFeeAmount() {
        return this.feeAmount;
    }

    public Boolean getOnShow() {
        return this.onShow;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public void setType(final String type) {
        this.type = type;
    }

    public void setTypeName(final String typeName) {
        this.typeName = typeName;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setOnceNode(final Boolean onceNode) {
        this.onceNode = onceNode;
    }

    public void setFeeAmount(final BigDecimal feeAmount) {
        this.feeAmount = feeAmount;
    }

    public void setOnShow(final Boolean onShow) {
        this.onShow = onShow;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ChamberSetupAcceptanceProcessNodeVo)) return false;
        final ChamberSetupAcceptanceProcessNodeVo other = (ChamberSetupAcceptanceProcessNodeVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$onceNode = this.getOnceNode();
        final Object other$onceNode = other.getOnceNode();
        if (this$onceNode == null ? other$onceNode != null : !this$onceNode.equals(other$onceNode)) return false;
        final Object this$onShow = this.getOnShow();
        final Object other$onShow = other.getOnShow();
        if (this$onShow == null ? other$onShow != null : !this$onShow.equals(other$onShow)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$typeName = this.getTypeName();
        final Object other$typeName = other.getTypeName();
        if (this$typeName == null ? other$typeName != null : !this$typeName.equals(other$typeName)) return false;
        final Object this$feeAmount = this.getFeeAmount();
        final Object other$feeAmount = other.getFeeAmount();
        if (this$feeAmount == null ? other$feeAmount != null : !this$feeAmount.equals(other$feeAmount)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ChamberSetupAcceptanceProcessNodeVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $onceNode = this.getOnceNode();
        result = result * PRIME + ($onceNode == null ? 43 : $onceNode.hashCode());
        final Object $onShow = this.getOnShow();
        result = result * PRIME + ($onShow == null ? 43 : $onShow.hashCode());
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $typeName = this.getTypeName();
        result = result * PRIME + ($typeName == null ? 43 : $typeName.hashCode());
        final Object $feeAmount = this.getFeeAmount();
        result = result * PRIME + ($feeAmount == null ? 43 : $feeAmount.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ChamberSetupAcceptanceProcessNodeVo(id=" + this.getId() + ", name=" + this.getName() + ", type=" + this.getType() + ", typeName=" + this.getTypeName() + ", sortOrder=" + this.getSortOrder() + ", onceNode=" + this.getOnceNode() + ", feeAmount=" + this.getFeeAmount() + ", onShow=" + this.getOnShow() + ")";
    }
}
