package com.shy.db.bo;

/**
 * 批改操作人：controller 从登录主体取，service 用于租户校验与 correct_by 写入。
 */
public class CorrectExamOperatorBo {
    private Long userId;
    private Integer shId;

    public Long getUserId() {
        return this.userId;
    }

    public Integer getShId() {
        return this.shId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CorrectExamOperatorBo)) return false;
        final CorrectExamOperatorBo other = (CorrectExamOperatorBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CorrectExamOperatorBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CorrectExamOperatorBo(userId=" + this.getUserId() + ", shId=" + this.getShId() + ")";
    }

    public CorrectExamOperatorBo() {
    }

    public CorrectExamOperatorBo(final Long userId, final Integer shId) {
        this.userId = userId;
        this.shId = shId;
    }
}
