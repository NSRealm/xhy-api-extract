package com.shy.common.vo;

/**
 * @author lxl
 * @Description
 * @createTime 2024年03月22日 16:14:00
 */
public class ChamberBaseConfig {
    /**
     * 目标协会，服务端按登录身份解析后覆盖
     */
    private Integer shId;
    private String logo;
    private String purpose;

    public ChamberBaseConfig() {
    }

    /**
     * 目标协会，服务端按登录身份解析后覆盖
     */
    public Integer getShId() {
        return this.shId;
    }

    public String getLogo() {
        return this.logo;
    }

    public String getPurpose() {
        return this.purpose;
    }

    /**
     * 目标协会，服务端按登录身份解析后覆盖
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setLogo(final String logo) {
        this.logo = logo;
    }

    public void setPurpose(final String purpose) {
        this.purpose = purpose;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ChamberBaseConfig)) return false;
        final ChamberBaseConfig other = (ChamberBaseConfig) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$logo = this.getLogo();
        final Object other$logo = other.getLogo();
        if (this$logo == null ? other$logo != null : !this$logo.equals(other$logo)) return false;
        final Object this$purpose = this.getPurpose();
        final Object other$purpose = other.getPurpose();
        if (this$purpose == null ? other$purpose != null : !this$purpose.equals(other$purpose)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ChamberBaseConfig;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $logo = this.getLogo();
        result = result * PRIME + ($logo == null ? 43 : $logo.hashCode());
        final Object $purpose = this.getPurpose();
        result = result * PRIME + ($purpose == null ? 43 : $purpose.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ChamberBaseConfig(shId=" + this.getShId() + ", logo=" + this.getLogo() + ", purpose=" + this.getPurpose() + ")";
    }
}
