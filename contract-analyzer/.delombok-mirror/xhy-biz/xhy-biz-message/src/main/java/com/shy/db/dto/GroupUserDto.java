package com.shy.db.dto;

import com.shy.db.entity.ZpGroupUser;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author lxl
 * @date 2022/1/11
 * @desc
 */
public class GroupUserDto {
    @NotNull(message = "groupId can\'t be null!")
    private Long groupId;
    private List<Long> deleteIds;
    private List<ZpGroupUser> addGroupUsers;

    public GroupUserDto() {
    }

    public Long getGroupId() {
        return this.groupId;
    }

    public List<Long> getDeleteIds() {
        return this.deleteIds;
    }

    public List<ZpGroupUser> getAddGroupUsers() {
        return this.addGroupUsers;
    }

    public void setGroupId(final Long groupId) {
        this.groupId = groupId;
    }

    public void setDeleteIds(final List<Long> deleteIds) {
        this.deleteIds = deleteIds;
    }

    public void setAddGroupUsers(final List<ZpGroupUser> addGroupUsers) {
        this.addGroupUsers = addGroupUsers;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof GroupUserDto)) return false;
        final GroupUserDto other = (GroupUserDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$groupId = this.getGroupId();
        final Object other$groupId = other.getGroupId();
        if (this$groupId == null ? other$groupId != null : !this$groupId.equals(other$groupId)) return false;
        final Object this$deleteIds = this.getDeleteIds();
        final Object other$deleteIds = other.getDeleteIds();
        if (this$deleteIds == null ? other$deleteIds != null : !this$deleteIds.equals(other$deleteIds)) return false;
        final Object this$addGroupUsers = this.getAddGroupUsers();
        final Object other$addGroupUsers = other.getAddGroupUsers();
        if (this$addGroupUsers == null ? other$addGroupUsers != null : !this$addGroupUsers.equals(other$addGroupUsers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof GroupUserDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $groupId = this.getGroupId();
        result = result * PRIME + ($groupId == null ? 43 : $groupId.hashCode());
        final Object $deleteIds = this.getDeleteIds();
        result = result * PRIME + ($deleteIds == null ? 43 : $deleteIds.hashCode());
        final Object $addGroupUsers = this.getAddGroupUsers();
        result = result * PRIME + ($addGroupUsers == null ? 43 : $addGroupUsers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "GroupUserDto(groupId=" + this.getGroupId() + ", deleteIds=" + this.getDeleteIds() + ", addGroupUsers=" + this.getAddGroupUsers() + ")";
    }
}
