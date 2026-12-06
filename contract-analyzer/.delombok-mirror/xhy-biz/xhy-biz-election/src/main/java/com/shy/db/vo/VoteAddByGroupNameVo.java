package com.shy.db.vo;

/**
 * 开放接口按分组名称批量创建表决事项出参
 */
public class VoteAddByGroupNameVo {
    /**
     * trim 后实际使用的分组名称
     */
    private String groupName;
    /**
     * 本请求是否新建了普通议事分组
     */
    private Boolean createdGroup;
    /**
     * 成功写入的事项条数
     */
    private Integer count;

    public VoteAddByGroupNameVo() {
    }

    /**
     * trim 后实际使用的分组名称
     */
    public String getGroupName() {
        return this.groupName;
    }

    /**
     * 本请求是否新建了普通议事分组
     */
    public Boolean getCreatedGroup() {
        return this.createdGroup;
    }

    /**
     * 成功写入的事项条数
     */
    public Integer getCount() {
        return this.count;
    }

    /**
     * trim 后实际使用的分组名称
     */
    public void setGroupName(final String groupName) {
        this.groupName = groupName;
    }

    /**
     * 本请求是否新建了普通议事分组
     */
    public void setCreatedGroup(final Boolean createdGroup) {
        this.createdGroup = createdGroup;
    }

    /**
     * 成功写入的事项条数
     */
    public void setCount(final Integer count) {
        this.count = count;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof VoteAddByGroupNameVo)) return false;
        final VoteAddByGroupNameVo other = (VoteAddByGroupNameVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$createdGroup = this.getCreatedGroup();
        final Object other$createdGroup = other.getCreatedGroup();
        if (this$createdGroup == null ? other$createdGroup != null : !this$createdGroup.equals(other$createdGroup)) return false;
        final Object this$count = this.getCount();
        final Object other$count = other.getCount();
        if (this$count == null ? other$count != null : !this$count.equals(other$count)) return false;
        final Object this$groupName = this.getGroupName();
        final Object other$groupName = other.getGroupName();
        if (this$groupName == null ? other$groupName != null : !this$groupName.equals(other$groupName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof VoteAddByGroupNameVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $createdGroup = this.getCreatedGroup();
        result = result * PRIME + ($createdGroup == null ? 43 : $createdGroup.hashCode());
        final Object $count = this.getCount();
        result = result * PRIME + ($count == null ? 43 : $count.hashCode());
        final Object $groupName = this.getGroupName();
        result = result * PRIME + ($groupName == null ? 43 : $groupName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "VoteAddByGroupNameVo(groupName=" + this.getGroupName() + ", createdGroup=" + this.getCreatedGroup() + ", count=" + this.getCount() + ")";
    }
}
