package com.declare.entity.dto;

import java.io.Serializable;

/**
 * 专家评审信息导出dto
 * @author ：ZhaoYuhao
 * @date   ：2025/10/30 15:17
 */
public class ExpertStatExportDto implements Serializable {
    private Integer shId;
    private Long declareId;
    private Long groupId;

    public Integer getShId() {
        return this.shId;
    }

    public Long getDeclareId() {
        return this.declareId;
    }

    public Long getGroupId() {
        return this.groupId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setDeclareId(final Long declareId) {
        this.declareId = declareId;
    }

    public void setGroupId(final Long groupId) {
        this.groupId = groupId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExpertStatExportDto)) return false;
        final ExpertStatExportDto other = (ExpertStatExportDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$declareId = this.getDeclareId();
        final Object other$declareId = other.getDeclareId();
        if (this$declareId == null ? other$declareId != null : !this$declareId.equals(other$declareId)) return false;
        final Object this$groupId = this.getGroupId();
        final Object other$groupId = other.getGroupId();
        if (this$groupId == null ? other$groupId != null : !this$groupId.equals(other$groupId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExpertStatExportDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $declareId = this.getDeclareId();
        result = result * PRIME + ($declareId == null ? 43 : $declareId.hashCode());
        final Object $groupId = this.getGroupId();
        result = result * PRIME + ($groupId == null ? 43 : $groupId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExpertStatExportDto(shId=" + this.getShId() + ", declareId=" + this.getDeclareId() + ", groupId=" + this.getGroupId() + ")";
    }

    public ExpertStatExportDto() {
    }

    public ExpertStatExportDto(final Integer shId, final Long declareId, final Long groupId) {
        this.shId = shId;
        this.declareId = declareId;
        this.groupId = groupId;
    }
}
