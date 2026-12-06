package com.shy.db.vo;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 * @since : 2023/7/7
 */
public class StatSignUpUser {
    private Long subjectId;
    private Integer userCount;

    public StatSignUpUser() {
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    public Integer getUserCount() {
        return this.userCount;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    public void setUserCount(final Integer userCount) {
        this.userCount = userCount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof StatSignUpUser)) return false;
        final StatSignUpUser other = (StatSignUpUser) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$userCount = this.getUserCount();
        final Object other$userCount = other.getUserCount();
        if (this$userCount == null ? other$userCount != null : !this$userCount.equals(other$userCount)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof StatSignUpUser;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $userCount = this.getUserCount();
        result = result * PRIME + ($userCount == null ? 43 : $userCount.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "StatSignUpUser(subjectId=" + this.getSubjectId() + ", userCount=" + this.getUserCount() + ")";
    }
}
