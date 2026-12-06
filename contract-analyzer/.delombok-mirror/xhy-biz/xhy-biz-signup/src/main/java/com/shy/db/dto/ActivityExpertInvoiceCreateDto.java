package com.shy.db.dto;

import javax.validation.constraints.NotNull;

public class ActivityExpertInvoiceCreateDto {
    @NotNull(message = "活动专家记录不能为空")
    private Long id;

    public ActivityExpertInvoiceCreateDto() {
    }

    public Long getId() {
        return this.id;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityExpertInvoiceCreateDto)) return false;
        final ActivityExpertInvoiceCreateDto other = (ActivityExpertInvoiceCreateDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityExpertInvoiceCreateDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityExpertInvoiceCreateDto(id=" + this.getId() + ")";
    }
}
