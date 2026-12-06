package com.declare.entity.dto;

import java.io.Serializable;
import java.util.List;

/**
 * 批量提交专家评审
 */
public class BatchExpertSubmitRequest implements Serializable {
    private List<ExpertSubmitDto> items;

    public BatchExpertSubmitRequest() {
    }

    public List<ExpertSubmitDto> getItems() {
        return this.items;
    }

    public void setItems(final List<ExpertSubmitDto> items) {
        this.items = items;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof BatchExpertSubmitRequest)) return false;
        final BatchExpertSubmitRequest other = (BatchExpertSubmitRequest) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$items = this.getItems();
        final Object other$items = other.getItems();
        if (this$items == null ? other$items != null : !this$items.equals(other$items)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof BatchExpertSubmitRequest;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $items = this.getItems();
        result = result * PRIME + ($items == null ? 43 : $items.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "BatchExpertSubmitRequest(items=" + this.getItems() + ")";
    }
}
