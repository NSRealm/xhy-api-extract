package com.shy.db.bo;

import java.util.List;

/**
 * @Description 专家筛选条件解析出的 id 集合（列表与导出共用同一套口径）
 * <p>
 * 「更多搜索」的表单字段答案存在专家表单/属人池里，先查出命中的记录 id 再回查专家；
 * 专家类型归属同样换算成属人池的用户 id 集合。导出必须复用这套结果，否则会忽略页面上
 * 已生效的搜索条件把整个专家库导出去。
 */
public class ExpertFilterIdsBo {
    /**
     * 专家表单（zp_expert_info.id）命中记录 id；null 表示该维度不限制
     */
    private List<Long> expertIds;
    /**
     * 属人池（xhy_user.id）命中记录 id；null 表示该维度不限制
     */
    private List<Long> userIds;
    /**
     * 默认专家类型要排除的用户 id（已归到其它启用中的专家类型）
     */
    private List<Long> excludeUserIds;
    /**
     * true 表示条件不可能命中任何专家（如某类型下一个人都没有）
     */
    private boolean empty;

    public ExpertFilterIdsBo() {
    }

    /**
     * 专家表单（zp_expert_info.id）命中记录 id；null 表示该维度不限制
     */
    public List<Long> getExpertIds() {
        return this.expertIds;
    }

    /**
     * 属人池（xhy_user.id）命中记录 id；null 表示该维度不限制
     */
    public List<Long> getUserIds() {
        return this.userIds;
    }

    /**
     * 默认专家类型要排除的用户 id（已归到其它启用中的专家类型）
     */
    public List<Long> getExcludeUserIds() {
        return this.excludeUserIds;
    }

    /**
     * true 表示条件不可能命中任何专家（如某类型下一个人都没有）
     */
    public boolean isEmpty() {
        return this.empty;
    }

    /**
     * 专家表单（zp_expert_info.id）命中记录 id；null 表示该维度不限制
     */
    public void setExpertIds(final List<Long> expertIds) {
        this.expertIds = expertIds;
    }

    /**
     * 属人池（xhy_user.id）命中记录 id；null 表示该维度不限制
     */
    public void setUserIds(final List<Long> userIds) {
        this.userIds = userIds;
    }

    /**
     * 默认专家类型要排除的用户 id（已归到其它启用中的专家类型）
     */
    public void setExcludeUserIds(final List<Long> excludeUserIds) {
        this.excludeUserIds = excludeUserIds;
    }

    /**
     * true 表示条件不可能命中任何专家（如某类型下一个人都没有）
     */
    public void setEmpty(final boolean empty) {
        this.empty = empty;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExpertFilterIdsBo)) return false;
        final ExpertFilterIdsBo other = (ExpertFilterIdsBo) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.isEmpty() != other.isEmpty()) return false;
        final Object this$expertIds = this.getExpertIds();
        final Object other$expertIds = other.getExpertIds();
        if (this$expertIds == null ? other$expertIds != null : !this$expertIds.equals(other$expertIds)) return false;
        final Object this$userIds = this.getUserIds();
        final Object other$userIds = other.getUserIds();
        if (this$userIds == null ? other$userIds != null : !this$userIds.equals(other$userIds)) return false;
        final Object this$excludeUserIds = this.getExcludeUserIds();
        final Object other$excludeUserIds = other.getExcludeUserIds();
        if (this$excludeUserIds == null ? other$excludeUserIds != null : !this$excludeUserIds.equals(other$excludeUserIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExpertFilterIdsBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + (this.isEmpty() ? 79 : 97);
        final Object $expertIds = this.getExpertIds();
        result = result * PRIME + ($expertIds == null ? 43 : $expertIds.hashCode());
        final Object $userIds = this.getUserIds();
        result = result * PRIME + ($userIds == null ? 43 : $userIds.hashCode());
        final Object $excludeUserIds = this.getExcludeUserIds();
        result = result * PRIME + ($excludeUserIds == null ? 43 : $excludeUserIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExpertFilterIdsBo(expertIds=" + this.getExpertIds() + ", userIds=" + this.getUserIds() + ", excludeUserIds=" + this.getExcludeUserIds() + ", empty=" + this.isEmpty() + ")";
    }
}
