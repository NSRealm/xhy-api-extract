package com.shy.common.dto;

import javax.validation.constraints.NotNull;
import java.util.List;

public class AcitivityTagDto implements TenantShIdBody {
    // 管理端由 RequestBodyAdvice 用登录租户覆盖
    private Integer shId;
    @NotNull(message = "signUserIds不能为空")
    private List<Long> signUserIds;
    @NotNull(message = "tagId不能为空")
    private Long tagId;

    public AcitivityTagDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public List<Long> getSignUserIds() {
        return this.signUserIds;
    }

    public Long getTagId() {
        return this.tagId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setSignUserIds(final List<Long> signUserIds) {
        this.signUserIds = signUserIds;
    }

    public void setTagId(final Long tagId) {
        this.tagId = tagId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AcitivityTagDto)) return false;
        final AcitivityTagDto other = (AcitivityTagDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$tagId = this.getTagId();
        final Object other$tagId = other.getTagId();
        if (this$tagId == null ? other$tagId != null : !this$tagId.equals(other$tagId)) return false;
        final Object this$signUserIds = this.getSignUserIds();
        final Object other$signUserIds = other.getSignUserIds();
        if (this$signUserIds == null ? other$signUserIds != null : !this$signUserIds.equals(other$signUserIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AcitivityTagDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $tagId = this.getTagId();
        result = result * PRIME + ($tagId == null ? 43 : $tagId.hashCode());
        final Object $signUserIds = this.getSignUserIds();
        result = result * PRIME + ($signUserIds == null ? 43 : $signUserIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AcitivityTagDto(shId=" + this.getShId() + ", signUserIds=" + this.getSignUserIds() + ", tagId=" + this.getTagId() + ")";
    }
}
