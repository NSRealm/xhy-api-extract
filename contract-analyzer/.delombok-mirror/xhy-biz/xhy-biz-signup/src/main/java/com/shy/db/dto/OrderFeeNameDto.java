package com.shy.db.dto;

/**
 * @author lxl
 * @Description
 * @createTime 2023年09月01日 10:47:00
 */
public class OrderFeeNameDto {
    private Integer pyId;
    private String feeNames;
    private Long requestId;

    public OrderFeeNameDto() {
    }

    public Integer getPyId() {
        return this.pyId;
    }

    public String getFeeNames() {
        return this.feeNames;
    }

    public Long getRequestId() {
        return this.requestId;
    }

    public void setPyId(final Integer pyId) {
        this.pyId = pyId;
    }

    public void setFeeNames(final String feeNames) {
        this.feeNames = feeNames;
    }

    public void setRequestId(final Long requestId) {
        this.requestId = requestId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof OrderFeeNameDto)) return false;
        final OrderFeeNameDto other = (OrderFeeNameDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$pyId = this.getPyId();
        final Object other$pyId = other.getPyId();
        if (this$pyId == null ? other$pyId != null : !this$pyId.equals(other$pyId)) return false;
        final Object this$requestId = this.getRequestId();
        final Object other$requestId = other.getRequestId();
        if (this$requestId == null ? other$requestId != null : !this$requestId.equals(other$requestId)) return false;
        final Object this$feeNames = this.getFeeNames();
        final Object other$feeNames = other.getFeeNames();
        if (this$feeNames == null ? other$feeNames != null : !this$feeNames.equals(other$feeNames)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof OrderFeeNameDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $pyId = this.getPyId();
        result = result * PRIME + ($pyId == null ? 43 : $pyId.hashCode());
        final Object $requestId = this.getRequestId();
        result = result * PRIME + ($requestId == null ? 43 : $requestId.hashCode());
        final Object $feeNames = this.getFeeNames();
        result = result * PRIME + ($feeNames == null ? 43 : $feeNames.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "OrderFeeNameDto(pyId=" + this.getPyId() + ", feeNames=" + this.getFeeNames() + ", requestId=" + this.getRequestId() + ")";
    }
}
