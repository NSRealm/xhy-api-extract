package com.shy.db.vo;

/**
 * 小程序专委会详情的关注状态。不返回关注人数，也不返回上限数字；
 * 已达等级上限时用 {@link #LIMIT}、等级配置为 0 时用 {@link #FORBIDDEN} 告诉前端把按钮置灰。
 */
public class CommitteeFollowStatusVo {
    public static final String OK = "OK";
    public static final String NOT_LOGIN = "NOT_LOGIN";
    public static final String NOT_MEMBER = "NOT_MEMBER";
    public static final String APPLY_CLOSED = "APPLY_CLOSED";
    public static final String EXPIRED = "EXPIRED";
    public static final String NOT_COMMITTEE = "NOT_COMMITTEE";
    public static final String OFFLINE = "OFFLINE";
    /**
     * 当前会籍已关注数达到会员等级上限，不能新增关注（仍可取关）
     */
    public static final String LIMIT = "LIMIT";
    /**
     * 会员等级配置为 0：不允许关注任何专委会（已关注的仍可取关）
     */
    public static final String FORBIDDEN = "FORBIDDEN";
    private boolean followed;
    /**
     * 当前身份能否新关注。已关注时前端以 followed 为准允许取关。
     */
    private boolean canFollow;
    private String reason;

    public CommitteeFollowStatusVo() {
    }

    public boolean isFollowed() {
        return this.followed;
    }

    /**
     * 当前身份能否新关注。已关注时前端以 followed 为准允许取关。
     */
    public boolean isCanFollow() {
        return this.canFollow;
    }

    public String getReason() {
        return this.reason;
    }

    public void setFollowed(final boolean followed) {
        this.followed = followed;
    }

    /**
     * 当前身份能否新关注。已关注时前端以 followed 为准允许取关。
     */
    public void setCanFollow(final boolean canFollow) {
        this.canFollow = canFollow;
    }

    public void setReason(final String reason) {
        this.reason = reason;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CommitteeFollowStatusVo)) return false;
        final CommitteeFollowStatusVo other = (CommitteeFollowStatusVo) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.isFollowed() != other.isFollowed()) return false;
        if (this.isCanFollow() != other.isCanFollow()) return false;
        final Object this$reason = this.getReason();
        final Object other$reason = other.getReason();
        if (this$reason == null ? other$reason != null : !this$reason.equals(other$reason)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CommitteeFollowStatusVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + (this.isFollowed() ? 79 : 97);
        result = result * PRIME + (this.isCanFollow() ? 79 : 97);
        final Object $reason = this.getReason();
        result = result * PRIME + ($reason == null ? 43 : $reason.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CommitteeFollowStatusVo(followed=" + this.isFollowed() + ", canFollow=" + this.isCanFollow() + ", reason=" + this.getReason() + ")";
    }
}
