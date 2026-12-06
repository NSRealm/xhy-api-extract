package com.shy.db.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 单位管理员拒绝预报名
 */
public class CompanyPreRejectDto {
    @NotNull(message = "preId不能为空")
    private Long preId;
    @NotBlank(message = "请填写拒绝原因")
    private String rejectReason;

    public CompanyPreRejectDto() {
    }

    public Long getPreId() {
        return this.preId;
    }

    public String getRejectReason() {
        return this.rejectReason;
    }

    public void setPreId(final Long preId) {
        this.preId = preId;
    }

    public void setRejectReason(final String rejectReason) {
        this.rejectReason = rejectReason;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CompanyPreRejectDto)) return false;
        final CompanyPreRejectDto other = (CompanyPreRejectDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$preId = this.getPreId();
        final Object other$preId = other.getPreId();
        if (this$preId == null ? other$preId != null : !this$preId.equals(other$preId)) return false;
        final Object this$rejectReason = this.getRejectReason();
        final Object other$rejectReason = other.getRejectReason();
        if (this$rejectReason == null ? other$rejectReason != null : !this$rejectReason.equals(other$rejectReason)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CompanyPreRejectDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $preId = this.getPreId();
        result = result * PRIME + ($preId == null ? 43 : $preId.hashCode());
        final Object $rejectReason = this.getRejectReason();
        result = result * PRIME + ($rejectReason == null ? 43 : $rejectReason.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CompanyPreRejectDto(preId=" + this.getPreId() + ", rejectReason=" + this.getRejectReason() + ")";
    }
}
