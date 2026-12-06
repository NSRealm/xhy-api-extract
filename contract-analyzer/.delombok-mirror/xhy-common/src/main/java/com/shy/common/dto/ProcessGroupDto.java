package com.shy.common.dto;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author lxl
 * @Description 分配流程节点审批组dto
 * @createTime 2025年08月22日 11:39:00
 */
public class ProcessGroupDto {
    @NotNull(message = "shId不能为空")
    private Integer shId;
    private Long groupId;
    private Long expertGroupId;
    private String groupName;
    private Boolean isExpert;
    private Integer type;
    private boolean temporary;
    private List<ProcessGroupUserDto> users;

    public ProcessGroupDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getGroupId() {
        return this.groupId;
    }

    public Long getExpertGroupId() {
        return this.expertGroupId;
    }

    public String getGroupName() {
        return this.groupName;
    }

    public Boolean getIsExpert() {
        return this.isExpert;
    }

    public Integer getType() {
        return this.type;
    }

    public boolean isTemporary() {
        return this.temporary;
    }

    public List<ProcessGroupUserDto> getUsers() {
        return this.users;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setGroupId(final Long groupId) {
        this.groupId = groupId;
    }

    public void setExpertGroupId(final Long expertGroupId) {
        this.expertGroupId = expertGroupId;
    }

    public void setGroupName(final String groupName) {
        this.groupName = groupName;
    }

    public void setIsExpert(final Boolean isExpert) {
        this.isExpert = isExpert;
    }

    public void setType(final Integer type) {
        this.type = type;
    }

    public void setTemporary(final boolean temporary) {
        this.temporary = temporary;
    }

    public void setUsers(final List<ProcessGroupUserDto> users) {
        this.users = users;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProcessGroupDto)) return false;
        final ProcessGroupDto other = (ProcessGroupDto) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.isTemporary() != other.isTemporary()) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$groupId = this.getGroupId();
        final Object other$groupId = other.getGroupId();
        if (this$groupId == null ? other$groupId != null : !this$groupId.equals(other$groupId)) return false;
        final Object this$expertGroupId = this.getExpertGroupId();
        final Object other$expertGroupId = other.getExpertGroupId();
        if (this$expertGroupId == null ? other$expertGroupId != null : !this$expertGroupId.equals(other$expertGroupId)) return false;
        final Object this$isExpert = this.getIsExpert();
        final Object other$isExpert = other.getIsExpert();
        if (this$isExpert == null ? other$isExpert != null : !this$isExpert.equals(other$isExpert)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$groupName = this.getGroupName();
        final Object other$groupName = other.getGroupName();
        if (this$groupName == null ? other$groupName != null : !this$groupName.equals(other$groupName)) return false;
        final Object this$users = this.getUsers();
        final Object other$users = other.getUsers();
        if (this$users == null ? other$users != null : !this$users.equals(other$users)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProcessGroupDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + (this.isTemporary() ? 79 : 97);
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $groupId = this.getGroupId();
        result = result * PRIME + ($groupId == null ? 43 : $groupId.hashCode());
        final Object $expertGroupId = this.getExpertGroupId();
        result = result * PRIME + ($expertGroupId == null ? 43 : $expertGroupId.hashCode());
        final Object $isExpert = this.getIsExpert();
        result = result * PRIME + ($isExpert == null ? 43 : $isExpert.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $groupName = this.getGroupName();
        result = result * PRIME + ($groupName == null ? 43 : $groupName.hashCode());
        final Object $users = this.getUsers();
        result = result * PRIME + ($users == null ? 43 : $users.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProcessGroupDto(shId=" + this.getShId() + ", groupId=" + this.getGroupId() + ", expertGroupId=" + this.getExpertGroupId() + ", groupName=" + this.getGroupName() + ", isExpert=" + this.getIsExpert() + ", type=" + this.getType() + ", temporary=" + this.isTemporary() + ", users=" + this.getUsers() + ")";
    }
}
