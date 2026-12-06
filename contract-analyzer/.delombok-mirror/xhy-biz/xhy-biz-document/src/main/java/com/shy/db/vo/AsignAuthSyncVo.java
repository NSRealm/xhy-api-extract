package com.shy.db.vo;

/**
 * 兜底同步认证结果（接口 3 出参）：回调没到时由页面「我已认证，刷新」触发。
 */
public class AsignAuthSyncVo {
    private Boolean authed;
    private String asignCompanyName;
    /**
     * 需要重新认证：identityInfo 能拿到 companyId，但 personId 只有授权回调给得出，
     * 若本地仍为空说明回调没到 → 前端提示「请重新认证一次」。
     */
    private Boolean needReauth;

    public AsignAuthSyncVo() {
    }

    public Boolean getAuthed() {
        return this.authed;
    }

    public String getAsignCompanyName() {
        return this.asignCompanyName;
    }

    /**
     * 需要重新认证：identityInfo 能拿到 companyId，但 personId 只有授权回调给得出，
     * 若本地仍为空说明回调没到 → 前端提示「请重新认证一次」。
     */
    public Boolean getNeedReauth() {
        return this.needReauth;
    }

    public void setAuthed(final Boolean authed) {
        this.authed = authed;
    }

    public void setAsignCompanyName(final String asignCompanyName) {
        this.asignCompanyName = asignCompanyName;
    }

    /**
     * 需要重新认证：identityInfo 能拿到 companyId，但 personId 只有授权回调给得出，
     * 若本地仍为空说明回调没到 → 前端提示「请重新认证一次」。
     */
    public void setNeedReauth(final Boolean needReauth) {
        this.needReauth = needReauth;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AsignAuthSyncVo)) return false;
        final AsignAuthSyncVo other = (AsignAuthSyncVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$authed = this.getAuthed();
        final Object other$authed = other.getAuthed();
        if (this$authed == null ? other$authed != null : !this$authed.equals(other$authed)) return false;
        final Object this$needReauth = this.getNeedReauth();
        final Object other$needReauth = other.getNeedReauth();
        if (this$needReauth == null ? other$needReauth != null : !this$needReauth.equals(other$needReauth)) return false;
        final Object this$asignCompanyName = this.getAsignCompanyName();
        final Object other$asignCompanyName = other.getAsignCompanyName();
        if (this$asignCompanyName == null ? other$asignCompanyName != null : !this$asignCompanyName.equals(other$asignCompanyName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AsignAuthSyncVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $authed = this.getAuthed();
        result = result * PRIME + ($authed == null ? 43 : $authed.hashCode());
        final Object $needReauth = this.getNeedReauth();
        result = result * PRIME + ($needReauth == null ? 43 : $needReauth.hashCode());
        final Object $asignCompanyName = this.getAsignCompanyName();
        result = result * PRIME + ($asignCompanyName == null ? 43 : $asignCompanyName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AsignAuthSyncVo(authed=" + this.getAuthed() + ", asignCompanyName=" + this.getAsignCompanyName() + ", needReauth=" + this.getNeedReauth() + ")";
    }
}
