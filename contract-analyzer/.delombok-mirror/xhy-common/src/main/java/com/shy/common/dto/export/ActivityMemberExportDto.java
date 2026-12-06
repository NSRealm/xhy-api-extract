package com.shy.common.dto.export;

import javax.validation.constraints.NotNull;

public class ActivityMemberExportDto extends ExportDto {
    @NotNull(message = "shId不能为空")
    private Integer shId;
    @NotNull(message = "activityId不能为空")
    private Integer activityId;
    private Integer exportMemberType = 0;

    public ActivityMemberExportDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getActivityId() {
        return this.activityId;
    }

    public Integer getExportMemberType() {
        return this.exportMemberType;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setActivityId(final Integer activityId) {
        this.activityId = activityId;
    }

    public void setExportMemberType(final Integer exportMemberType) {
        this.exportMemberType = exportMemberType;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityMemberExportDto)) return false;
        final ActivityMemberExportDto other = (ActivityMemberExportDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$activityId = this.getActivityId();
        final Object other$activityId = other.getActivityId();
        if (this$activityId == null ? other$activityId != null : !this$activityId.equals(other$activityId)) return false;
        final Object this$exportMemberType = this.getExportMemberType();
        final Object other$exportMemberType = other.getExportMemberType();
        if (this$exportMemberType == null ? other$exportMemberType != null : !this$exportMemberType.equals(other$exportMemberType)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityMemberExportDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $activityId = this.getActivityId();
        result = result * PRIME + ($activityId == null ? 43 : $activityId.hashCode());
        final Object $exportMemberType = this.getExportMemberType();
        result = result * PRIME + ($exportMemberType == null ? 43 : $exportMemberType.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityMemberExportDto(shId=" + this.getShId() + ", activityId=" + this.getActivityId() + ", exportMemberType=" + this.getExportMemberType() + ")";
    }
}
