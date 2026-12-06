package com.shy.common.dto;

/**
 * @author lxl
 * @Description 用户服务号openId
 * @createTime 2023年10月17日 17:54:00
 */
public class XhyUserMpOpenId {
    private String mpOpenId;
    private Long userId;

    public XhyUserMpOpenId() {
    }

    public String getMpOpenId() {
        return this.mpOpenId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public void setMpOpenId(final String mpOpenId) {
        this.mpOpenId = mpOpenId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyUserMpOpenId)) return false;
        final XhyUserMpOpenId other = (XhyUserMpOpenId) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$mpOpenId = this.getMpOpenId();
        final Object other$mpOpenId = other.getMpOpenId();
        if (this$mpOpenId == null ? other$mpOpenId != null : !this$mpOpenId.equals(other$mpOpenId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyUserMpOpenId;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $mpOpenId = this.getMpOpenId();
        result = result * PRIME + ($mpOpenId == null ? 43 : $mpOpenId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyUserMpOpenId(mpOpenId=" + this.getMpOpenId() + ", userId=" + this.getUserId() + ")";
    }
}
