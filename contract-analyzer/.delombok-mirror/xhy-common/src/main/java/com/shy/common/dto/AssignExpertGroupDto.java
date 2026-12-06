package com.shy.common.dto;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author lxl
 * @Description 分配工作组dto
 * @createTime 2025年08月22日 11:39:00
 */
public class AssignExpertGroupDto {
    @NotNull(message = "shId不能为空")
    private Integer shId;
    @NotEmpty(message = "recordIds不能为空")
    private List<Long> recordIds;
    @NotNull(message = "groupId不能为空")
    private Long groupId;

    public Integer getShId() {
        return this.shId;
    }

    public List<Long> getRecordIds() {
        return this.recordIds;
    }

    public Long getGroupId() {
        return this.groupId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setRecordIds(final List<Long> recordIds) {
        this.recordIds = recordIds;
    }

    public void setGroupId(final Long groupId) {
        this.groupId = groupId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AssignExpertGroupDto)) return false;
        final AssignExpertGroupDto other = (AssignExpertGroupDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$groupId = this.getGroupId();
        final Object other$groupId = other.getGroupId();
        if (this$groupId == null ? other$groupId != null : !this$groupId.equals(other$groupId)) return false;
        final Object this$recordIds = this.getRecordIds();
        final Object other$recordIds = other.getRecordIds();
        if (this$recordIds == null ? other$recordIds != null : !this$recordIds.equals(other$recordIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AssignExpertGroupDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $groupId = this.getGroupId();
        result = result * PRIME + ($groupId == null ? 43 : $groupId.hashCode());
        final Object $recordIds = this.getRecordIds();
        result = result * PRIME + ($recordIds == null ? 43 : $recordIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AssignExpertGroupDto(shId=" + this.getShId() + ", recordIds=" + this.getRecordIds() + ", groupId=" + this.getGroupId() + ")";
    }

    public AssignExpertGroupDto() {
    }

    public AssignExpertGroupDto(final Integer shId, final List<Long> recordIds, final Long groupId) {
        this.shId = shId;
        this.recordIds = recordIds;
        this.groupId = groupId;
    }
}
