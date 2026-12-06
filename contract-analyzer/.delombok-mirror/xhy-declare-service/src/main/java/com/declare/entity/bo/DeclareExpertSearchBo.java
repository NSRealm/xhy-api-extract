package com.declare.entity.bo;

import com.shy.common.bo.ExpertSearchBo;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 专家列表搜索bo
 * @author ：ZhaoYuhao
 * @date   ：2026/2/26 12:28
 */
public class DeclareExpertSearchBo extends ExpertSearchBo {
    @Schema(description = "申报id")
    private Long declareId;
    @Schema(description = "当前工作组。传入后 isAssigned 只表示已在该组")
    private Long groupId;

    public DeclareExpertSearchBo() {
    }

    public Long getDeclareId() {
        return this.declareId;
    }

    public Long getGroupId() {
        return this.groupId;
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
        if (!(o instanceof DeclareExpertSearchBo)) return false;
        final DeclareExpertSearchBo other = (DeclareExpertSearchBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$declareId = this.getDeclareId();
        final Object other$declareId = other.getDeclareId();
        if (this$declareId == null ? other$declareId != null : !this$declareId.equals(other$declareId)) return false;
        final Object this$groupId = this.getGroupId();
        final Object other$groupId = other.getGroupId();
        if (this$groupId == null ? other$groupId != null : !this$groupId.equals(other$groupId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DeclareExpertSearchBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $declareId = this.getDeclareId();
        result = result * PRIME + ($declareId == null ? 43 : $declareId.hashCode());
        final Object $groupId = this.getGroupId();
        result = result * PRIME + ($groupId == null ? 43 : $groupId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DeclareExpertSearchBo(declareId=" + this.getDeclareId() + ", groupId=" + this.getGroupId() + ")";
    }
}
