package com.shy.db.process.operator;

import com.shy.common.process.ProcessUserBo;
import java.util.ArrayList;
import java.util.List;

/**
 * 操作人解析结果：一次解析同时给出「该谁审 / 该通知谁」与「界面上显示谁」。
 */
public class OperateUserResolved {
    /**
     * 审批候选人（权限判定、通知对象、会签成员的基准口径）
     */
    private List<Long> userIds = new ArrayList<>();
    /**
     * 展示名（如「张三」「XX专委会-主任」「XX公司单位管理员」）
     */
    private String displayName;
    /**
     * 组内成员明细：仅用户组的批量展示需要（前端展示组员列表），其余类型为空。
     * 单条展示不需要该字段，保持为空即可。
     */
    private List<ProcessUserBo> groupUsers;

    /**
     * 无人可解析：通知不发、展示不显示、权限拒绝
     */
    public static OperateUserResolved empty() {
        return new OperateUserResolved();
    }

    public OperateUserResolved() {
    }

    /**
     * 审批候选人（权限判定、通知对象、会签成员的基准口径）
     */
    public List<Long> getUserIds() {
        return this.userIds;
    }

    /**
     * 展示名（如「张三」「XX专委会-主任」「XX公司单位管理员」）
     */
    public String getDisplayName() {
        return this.displayName;
    }

    /**
     * 组内成员明细：仅用户组的批量展示需要（前端展示组员列表），其余类型为空。
     * 单条展示不需要该字段，保持为空即可。
     */
    public List<ProcessUserBo> getGroupUsers() {
        return this.groupUsers;
    }

    /**
     * 审批候选人（权限判定、通知对象、会签成员的基准口径）
     */
    public void setUserIds(final List<Long> userIds) {
        this.userIds = userIds;
    }

    /**
     * 展示名（如「张三」「XX专委会-主任」「XX公司单位管理员」）
     */
    public void setDisplayName(final String displayName) {
        this.displayName = displayName;
    }

    /**
     * 组内成员明细：仅用户组的批量展示需要（前端展示组员列表），其余类型为空。
     * 单条展示不需要该字段，保持为空即可。
     */
    public void setGroupUsers(final List<ProcessUserBo> groupUsers) {
        this.groupUsers = groupUsers;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof OperateUserResolved)) return false;
        final OperateUserResolved other = (OperateUserResolved) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$userIds = this.getUserIds();
        final Object other$userIds = other.getUserIds();
        if (this$userIds == null ? other$userIds != null : !this$userIds.equals(other$userIds)) return false;
        final Object this$displayName = this.getDisplayName();
        final Object other$displayName = other.getDisplayName();
        if (this$displayName == null ? other$displayName != null : !this$displayName.equals(other$displayName)) return false;
        final Object this$groupUsers = this.getGroupUsers();
        final Object other$groupUsers = other.getGroupUsers();
        if (this$groupUsers == null ? other$groupUsers != null : !this$groupUsers.equals(other$groupUsers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof OperateUserResolved;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $userIds = this.getUserIds();
        result = result * PRIME + ($userIds == null ? 43 : $userIds.hashCode());
        final Object $displayName = this.getDisplayName();
        result = result * PRIME + ($displayName == null ? 43 : $displayName.hashCode());
        final Object $groupUsers = this.getGroupUsers();
        result = result * PRIME + ($groupUsers == null ? 43 : $groupUsers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "OperateUserResolved(userIds=" + this.getUserIds() + ", displayName=" + this.getDisplayName() + ", groupUsers=" + this.getGroupUsers() + ")";
    }
}
