package com.declare.entity.bo;

import org.springframework.stereotype.Component;
import com.declare.entity.po.XhyProjectExpertGroup;
import java.util.List;

/**
 * @author
 * @since 2025-09-22
 */
public class XhyProjectExpertGroupBo extends XhyProjectExpertGroup {
    private List<XhyProjectExpertGroupUserBo> users;
    /**
     * 当前用户在该组是否组长。只用于「我的工作组」接口，不是表字段。
     */
    private Boolean isLeader;

    public XhyProjectExpertGroupBo() {
    }

    public List<XhyProjectExpertGroupUserBo> getUsers() {
        return this.users;
    }

    /**
     * 当前用户在该组是否组长。只用于「我的工作组」接口，不是表字段。
     */
    public Boolean getIsLeader() {
        return this.isLeader;
    }

    public void setUsers(final List<XhyProjectExpertGroupUserBo> users) {
        this.users = users;
    }

    /**
     * 当前用户在该组是否组长。只用于「我的工作组」接口，不是表字段。
     */
    public void setIsLeader(final Boolean isLeader) {
        this.isLeader = isLeader;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyProjectExpertGroupBo)) return false;
        final XhyProjectExpertGroupBo other = (XhyProjectExpertGroupBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$isLeader = this.getIsLeader();
        final Object other$isLeader = other.getIsLeader();
        if (this$isLeader == null ? other$isLeader != null : !this$isLeader.equals(other$isLeader)) return false;
        final Object this$users = this.getUsers();
        final Object other$users = other.getUsers();
        if (this$users == null ? other$users != null : !this$users.equals(other$users)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyProjectExpertGroupBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $isLeader = this.getIsLeader();
        result = result * PRIME + ($isLeader == null ? 43 : $isLeader.hashCode());
        final Object $users = this.getUsers();
        result = result * PRIME + ($users == null ? 43 : $users.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyProjectExpertGroupBo(users=" + this.getUsers() + ", isLeader=" + this.getIsLeader() + ")";
    }
}
