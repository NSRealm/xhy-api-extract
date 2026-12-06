package com.shy.db.dto;

import com.shy.common.dto.TenantShIdBody;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 批量操作任职候选
 */
public class OfferCandidateBatchDto implements TenantShIdBody {
    @NotNull(message = "shId不能为空")
    private Integer shId;
    @NotNull(message = "branchId不能为空")
    private Integer branchId;
    @NotEmpty(message = "请选择候选记录")
    private List<Long> ids;

    public OfferCandidateBatchDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public List<Long> getIds() {
        return this.ids;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setIds(final List<Long> ids) {
        this.ids = ids;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof OfferCandidateBatchDto)) return false;
        final OfferCandidateBatchDto other = (OfferCandidateBatchDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$ids = this.getIds();
        final Object other$ids = other.getIds();
        if (this$ids == null ? other$ids != null : !this$ids.equals(other$ids)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof OfferCandidateBatchDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $ids = this.getIds();
        result = result * PRIME + ($ids == null ? 43 : $ids.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "OfferCandidateBatchDto(shId=" + this.getShId() + ", branchId=" + this.getBranchId() + ", ids=" + this.getIds() + ")";
    }
}
