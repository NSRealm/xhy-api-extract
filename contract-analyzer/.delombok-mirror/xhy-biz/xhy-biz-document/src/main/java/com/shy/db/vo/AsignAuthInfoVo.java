package com.shy.db.vo;

/**
 * 爱签授权信息（接口 1 出参）。
 * <p>
 * 除 {@code authed} / {@code asignPersonId}（取自本地授权行）外全部实时查爱签
 * （identityInfo + authorizedInfo + 企业成员），本地不落库：
 * 企业名、经办人姓名、认证时间、到期时间都会在爱签侧变化，存副本必然与真实状态不一致。
 */
public class AsignAuthInfoVo {
    /**
     * 是否可用：本地有 companyId 且 personId，且爱签侧 authStatus=1、authorizedIdentityInfo=1
     */
    private Boolean authed;
    /**
     * 爱签企业名称（实时查回）
     */
    private String asignCompanyName;
    /**
     * 本地落库的经办人ID（personId 只能从授权回调获得）
     */
    private String asignPersonId;
    /**
     * 经办人姓名：按 companyId + personId 反查爱签企业成员得到（回调不带姓名，本地也补不出来）。
     * 查不到时为空，前端回退显示上面的 ID，不影响认证结论。
     */
    private String asignPersonName;
    /**
     * 认证时间（爱签侧返回，原样透出）
     */
    private String certificationTime;
    /**
     * 授权到期时间（取 authorizedInfo 的 expireTime，不自己算 365 天）
     */
    private String authExpireTime;
    /**
     * 是否已过期：仅用于前端标红提示，不做本地硬拦截（真过期以爱签 102023 为准）
     */
    private Boolean expired;
    /**
     * 爱签不可用（网络/鉴权失败）时为 true：此时 authed 按本地有无 companyId 判断
     */
    private Boolean syncError;

    public AsignAuthInfoVo() {
    }

    /**
     * 是否可用：本地有 companyId 且 personId，且爱签侧 authStatus=1、authorizedIdentityInfo=1
     */
    public Boolean getAuthed() {
        return this.authed;
    }

    /**
     * 爱签企业名称（实时查回）
     */
    public String getAsignCompanyName() {
        return this.asignCompanyName;
    }

    /**
     * 本地落库的经办人ID（personId 只能从授权回调获得）
     */
    public String getAsignPersonId() {
        return this.asignPersonId;
    }

    /**
     * 经办人姓名：按 companyId + personId 反查爱签企业成员得到（回调不带姓名，本地也补不出来）。
     * 查不到时为空，前端回退显示上面的 ID，不影响认证结论。
     */
    public String getAsignPersonName() {
        return this.asignPersonName;
    }

    /**
     * 认证时间（爱签侧返回，原样透出）
     */
    public String getCertificationTime() {
        return this.certificationTime;
    }

    /**
     * 授权到期时间（取 authorizedInfo 的 expireTime，不自己算 365 天）
     */
    public String getAuthExpireTime() {
        return this.authExpireTime;
    }

    /**
     * 是否已过期：仅用于前端标红提示，不做本地硬拦截（真过期以爱签 102023 为准）
     */
    public Boolean getExpired() {
        return this.expired;
    }

    /**
     * 爱签不可用（网络/鉴权失败）时为 true：此时 authed 按本地有无 companyId 判断
     */
    public Boolean getSyncError() {
        return this.syncError;
    }

    /**
     * 是否可用：本地有 companyId 且 personId，且爱签侧 authStatus=1、authorizedIdentityInfo=1
     */
    public void setAuthed(final Boolean authed) {
        this.authed = authed;
    }

    /**
     * 爱签企业名称（实时查回）
     */
    public void setAsignCompanyName(final String asignCompanyName) {
        this.asignCompanyName = asignCompanyName;
    }

    /**
     * 本地落库的经办人ID（personId 只能从授权回调获得）
     */
    public void setAsignPersonId(final String asignPersonId) {
        this.asignPersonId = asignPersonId;
    }

    /**
     * 经办人姓名：按 companyId + personId 反查爱签企业成员得到（回调不带姓名，本地也补不出来）。
     * 查不到时为空，前端回退显示上面的 ID，不影响认证结论。
     */
    public void setAsignPersonName(final String asignPersonName) {
        this.asignPersonName = asignPersonName;
    }

    /**
     * 认证时间（爱签侧返回，原样透出）
     */
    public void setCertificationTime(final String certificationTime) {
        this.certificationTime = certificationTime;
    }

    /**
     * 授权到期时间（取 authorizedInfo 的 expireTime，不自己算 365 天）
     */
    public void setAuthExpireTime(final String authExpireTime) {
        this.authExpireTime = authExpireTime;
    }

    /**
     * 是否已过期：仅用于前端标红提示，不做本地硬拦截（真过期以爱签 102023 为准）
     */
    public void setExpired(final Boolean expired) {
        this.expired = expired;
    }

    /**
     * 爱签不可用（网络/鉴权失败）时为 true：此时 authed 按本地有无 companyId 判断
     */
    public void setSyncError(final Boolean syncError) {
        this.syncError = syncError;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AsignAuthInfoVo)) return false;
        final AsignAuthInfoVo other = (AsignAuthInfoVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$authed = this.getAuthed();
        final Object other$authed = other.getAuthed();
        if (this$authed == null ? other$authed != null : !this$authed.equals(other$authed)) return false;
        final Object this$expired = this.getExpired();
        final Object other$expired = other.getExpired();
        if (this$expired == null ? other$expired != null : !this$expired.equals(other$expired)) return false;
        final Object this$syncError = this.getSyncError();
        final Object other$syncError = other.getSyncError();
        if (this$syncError == null ? other$syncError != null : !this$syncError.equals(other$syncError)) return false;
        final Object this$asignCompanyName = this.getAsignCompanyName();
        final Object other$asignCompanyName = other.getAsignCompanyName();
        if (this$asignCompanyName == null ? other$asignCompanyName != null : !this$asignCompanyName.equals(other$asignCompanyName)) return false;
        final Object this$asignPersonId = this.getAsignPersonId();
        final Object other$asignPersonId = other.getAsignPersonId();
        if (this$asignPersonId == null ? other$asignPersonId != null : !this$asignPersonId.equals(other$asignPersonId)) return false;
        final Object this$asignPersonName = this.getAsignPersonName();
        final Object other$asignPersonName = other.getAsignPersonName();
        if (this$asignPersonName == null ? other$asignPersonName != null : !this$asignPersonName.equals(other$asignPersonName)) return false;
        final Object this$certificationTime = this.getCertificationTime();
        final Object other$certificationTime = other.getCertificationTime();
        if (this$certificationTime == null ? other$certificationTime != null : !this$certificationTime.equals(other$certificationTime)) return false;
        final Object this$authExpireTime = this.getAuthExpireTime();
        final Object other$authExpireTime = other.getAuthExpireTime();
        if (this$authExpireTime == null ? other$authExpireTime != null : !this$authExpireTime.equals(other$authExpireTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AsignAuthInfoVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $authed = this.getAuthed();
        result = result * PRIME + ($authed == null ? 43 : $authed.hashCode());
        final Object $expired = this.getExpired();
        result = result * PRIME + ($expired == null ? 43 : $expired.hashCode());
        final Object $syncError = this.getSyncError();
        result = result * PRIME + ($syncError == null ? 43 : $syncError.hashCode());
        final Object $asignCompanyName = this.getAsignCompanyName();
        result = result * PRIME + ($asignCompanyName == null ? 43 : $asignCompanyName.hashCode());
        final Object $asignPersonId = this.getAsignPersonId();
        result = result * PRIME + ($asignPersonId == null ? 43 : $asignPersonId.hashCode());
        final Object $asignPersonName = this.getAsignPersonName();
        result = result * PRIME + ($asignPersonName == null ? 43 : $asignPersonName.hashCode());
        final Object $certificationTime = this.getCertificationTime();
        result = result * PRIME + ($certificationTime == null ? 43 : $certificationTime.hashCode());
        final Object $authExpireTime = this.getAuthExpireTime();
        result = result * PRIME + ($authExpireTime == null ? 43 : $authExpireTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AsignAuthInfoVo(authed=" + this.getAuthed() + ", asignCompanyName=" + this.getAsignCompanyName() + ", asignPersonId=" + this.getAsignPersonId() + ", asignPersonName=" + this.getAsignPersonName() + ", certificationTime=" + this.getCertificationTime() + ", authExpireTime=" + this.getAuthExpireTime() + ", expired=" + this.getExpired() + ", syncError=" + this.getSyncError() + ")";
    }
}
