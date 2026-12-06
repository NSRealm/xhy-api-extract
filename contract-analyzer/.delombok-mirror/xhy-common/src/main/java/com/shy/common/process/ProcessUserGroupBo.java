package com.shy.common.process;

import java.util.Date;
import java.util.List;

public class ProcessUserGroupBo {
    private Long id;
    private Integer shId;
    /**
     * 组名
     */
    private String groupName;
    private Date createTime;
    private Date updateTime;
    private String groupUserNames;
    private String groupUserIds;
    private List<ProcessUserBo> groupUserList;

    /**
     * 仅供前端级联选择使用
     */
    public Long getValue() {
        return id;
    }

    public String getLabel() {
        return groupName;
    }

    public ProcessUserGroupBo() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 组名
     */
    public String getGroupName() {
        return this.groupName;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public String getGroupUserNames() {
        return this.groupUserNames;
    }

    public String getGroupUserIds() {
        return this.groupUserIds;
    }

    public List<ProcessUserBo> getGroupUserList() {
        return this.groupUserList;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 组名
     */
    public void setGroupName(final String groupName) {
        this.groupName = groupName;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setGroupUserNames(final String groupUserNames) {
        this.groupUserNames = groupUserNames;
    }

    public void setGroupUserIds(final String groupUserIds) {
        this.groupUserIds = groupUserIds;
    }

    public void setGroupUserList(final List<ProcessUserBo> groupUserList) {
        this.groupUserList = groupUserList;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProcessUserGroupBo)) return false;
        final ProcessUserGroupBo other = (ProcessUserGroupBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$groupName = this.getGroupName();
        final Object other$groupName = other.getGroupName();
        if (this$groupName == null ? other$groupName != null : !this$groupName.equals(other$groupName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$groupUserNames = this.getGroupUserNames();
        final Object other$groupUserNames = other.getGroupUserNames();
        if (this$groupUserNames == null ? other$groupUserNames != null : !this$groupUserNames.equals(other$groupUserNames)) return false;
        final Object this$groupUserIds = this.getGroupUserIds();
        final Object other$groupUserIds = other.getGroupUserIds();
        if (this$groupUserIds == null ? other$groupUserIds != null : !this$groupUserIds.equals(other$groupUserIds)) return false;
        final Object this$groupUserList = this.getGroupUserList();
        final Object other$groupUserList = other.getGroupUserList();
        if (this$groupUserList == null ? other$groupUserList != null : !this$groupUserList.equals(other$groupUserList)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProcessUserGroupBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $groupName = this.getGroupName();
        result = result * PRIME + ($groupName == null ? 43 : $groupName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $groupUserNames = this.getGroupUserNames();
        result = result * PRIME + ($groupUserNames == null ? 43 : $groupUserNames.hashCode());
        final Object $groupUserIds = this.getGroupUserIds();
        result = result * PRIME + ($groupUserIds == null ? 43 : $groupUserIds.hashCode());
        final Object $groupUserList = this.getGroupUserList();
        result = result * PRIME + ($groupUserList == null ? 43 : $groupUserList.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProcessUserGroupBo(id=" + this.getId() + ", shId=" + this.getShId() + ", groupName=" + this.getGroupName() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", groupUserNames=" + this.getGroupUserNames() + ", groupUserIds=" + this.getGroupUserIds() + ", groupUserList=" + this.getGroupUserList() + ")";
    }
}
