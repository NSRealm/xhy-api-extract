package com.shy.common.bo;

/**
 * 活动资源分配 / 会议排座通知占位符数据
 */
public class ActivityResourceMsgBo {
    private Integer resourceId;
    private Long userId;
    private String tableName;
    private String groupNo;

    public ActivityResourceMsgBo() {
    }

    public Integer getResourceId() {
        return this.resourceId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public String getTableName() {
        return this.tableName;
    }

    public String getGroupNo() {
        return this.groupNo;
    }

    public void setResourceId(final Integer resourceId) {
        this.resourceId = resourceId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setTableName(final String tableName) {
        this.tableName = tableName;
    }

    public void setGroupNo(final String groupNo) {
        this.groupNo = groupNo;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityResourceMsgBo)) return false;
        final ActivityResourceMsgBo other = (ActivityResourceMsgBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$resourceId = this.getResourceId();
        final Object other$resourceId = other.getResourceId();
        if (this$resourceId == null ? other$resourceId != null : !this$resourceId.equals(other$resourceId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$tableName = this.getTableName();
        final Object other$tableName = other.getTableName();
        if (this$tableName == null ? other$tableName != null : !this$tableName.equals(other$tableName)) return false;
        final Object this$groupNo = this.getGroupNo();
        final Object other$groupNo = other.getGroupNo();
        if (this$groupNo == null ? other$groupNo != null : !this$groupNo.equals(other$groupNo)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityResourceMsgBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $resourceId = this.getResourceId();
        result = result * PRIME + ($resourceId == null ? 43 : $resourceId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $tableName = this.getTableName();
        result = result * PRIME + ($tableName == null ? 43 : $tableName.hashCode());
        final Object $groupNo = this.getGroupNo();
        result = result * PRIME + ($groupNo == null ? 43 : $groupNo.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityResourceMsgBo(resourceId=" + this.getResourceId() + ", userId=" + this.getUserId() + ", tableName=" + this.getTableName() + ", groupNo=" + this.getGroupNo() + ")";
    }
}
