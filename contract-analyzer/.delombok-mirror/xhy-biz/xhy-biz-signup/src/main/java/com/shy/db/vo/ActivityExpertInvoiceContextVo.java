package com.shy.db.vo;

import java.math.BigDecimal;

public class ActivityExpertInvoiceContextVo {
    private Long id;
    private String activityName;
    private String projectItem;
    private BigDecimal amount;
    private Long invoiceAgencyId;
    private Boolean created;

    public ActivityExpertInvoiceContextVo() {
    }

    public Long getId() {
        return this.id;
    }

    public String getActivityName() {
        return this.activityName;
    }

    public String getProjectItem() {
        return this.projectItem;
    }

    public BigDecimal getAmount() {
        return this.amount;
    }

    public Long getInvoiceAgencyId() {
        return this.invoiceAgencyId;
    }

    public Boolean getCreated() {
        return this.created;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setActivityName(final String activityName) {
        this.activityName = activityName;
    }

    public void setProjectItem(final String projectItem) {
        this.projectItem = projectItem;
    }

    public void setAmount(final BigDecimal amount) {
        this.amount = amount;
    }

    public void setInvoiceAgencyId(final Long invoiceAgencyId) {
        this.invoiceAgencyId = invoiceAgencyId;
    }

    public void setCreated(final Boolean created) {
        this.created = created;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityExpertInvoiceContextVo)) return false;
        final ActivityExpertInvoiceContextVo other = (ActivityExpertInvoiceContextVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$invoiceAgencyId = this.getInvoiceAgencyId();
        final Object other$invoiceAgencyId = other.getInvoiceAgencyId();
        if (this$invoiceAgencyId == null ? other$invoiceAgencyId != null : !this$invoiceAgencyId.equals(other$invoiceAgencyId)) return false;
        final Object this$created = this.getCreated();
        final Object other$created = other.getCreated();
        if (this$created == null ? other$created != null : !this$created.equals(other$created)) return false;
        final Object this$activityName = this.getActivityName();
        final Object other$activityName = other.getActivityName();
        if (this$activityName == null ? other$activityName != null : !this$activityName.equals(other$activityName)) return false;
        final Object this$projectItem = this.getProjectItem();
        final Object other$projectItem = other.getProjectItem();
        if (this$projectItem == null ? other$projectItem != null : !this$projectItem.equals(other$projectItem)) return false;
        final Object this$amount = this.getAmount();
        final Object other$amount = other.getAmount();
        if (this$amount == null ? other$amount != null : !this$amount.equals(other$amount)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityExpertInvoiceContextVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $invoiceAgencyId = this.getInvoiceAgencyId();
        result = result * PRIME + ($invoiceAgencyId == null ? 43 : $invoiceAgencyId.hashCode());
        final Object $created = this.getCreated();
        result = result * PRIME + ($created == null ? 43 : $created.hashCode());
        final Object $activityName = this.getActivityName();
        result = result * PRIME + ($activityName == null ? 43 : $activityName.hashCode());
        final Object $projectItem = this.getProjectItem();
        result = result * PRIME + ($projectItem == null ? 43 : $projectItem.hashCode());
        final Object $amount = this.getAmount();
        result = result * PRIME + ($amount == null ? 43 : $amount.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityExpertInvoiceContextVo(id=" + this.getId() + ", activityName=" + this.getActivityName() + ", projectItem=" + this.getProjectItem() + ", amount=" + this.getAmount() + ", invoiceAgencyId=" + this.getInvoiceAgencyId() + ", created=" + this.getCreated() + ")";
    }
}
