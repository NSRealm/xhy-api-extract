package com.shy.db.eleInvoice.dto;

public class AppIdVo {
    /**
     * 开票设备的appId
     */
    private String jAppId;
    /**
     * 开票设备别名
     */
    private String jAlias;
    /**
     * 开票类型
     */
    private String plx;
    /**
     * 办税人姓名（票税通设备所属开票人；开票时作为 maker 的权威来源，替代配置值）
     */
    private String bsryxm;

    public AppIdVo() {
    }

    /**
     * 开票设备的appId
     */
    public String getJAppId() {
        return this.jAppId;
    }

    /**
     * 开票设备别名
     */
    public String getJAlias() {
        return this.jAlias;
    }

    /**
     * 开票类型
     */
    public String getPlx() {
        return this.plx;
    }

    /**
     * 办税人姓名（票税通设备所属开票人；开票时作为 maker 的权威来源，替代配置值）
     */
    public String getBsryxm() {
        return this.bsryxm;
    }

    /**
     * 开票设备的appId
     */
    public void setJAppId(final String jAppId) {
        this.jAppId = jAppId;
    }

    /**
     * 开票设备别名
     */
    public void setJAlias(final String jAlias) {
        this.jAlias = jAlias;
    }

    /**
     * 开票类型
     */
    public void setPlx(final String plx) {
        this.plx = plx;
    }

    /**
     * 办税人姓名（票税通设备所属开票人；开票时作为 maker 的权威来源，替代配置值）
     */
    public void setBsryxm(final String bsryxm) {
        this.bsryxm = bsryxm;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AppIdVo)) return false;
        final AppIdVo other = (AppIdVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$jAppId = this.getJAppId();
        final Object other$jAppId = other.getJAppId();
        if (this$jAppId == null ? other$jAppId != null : !this$jAppId.equals(other$jAppId)) return false;
        final Object this$jAlias = this.getJAlias();
        final Object other$jAlias = other.getJAlias();
        if (this$jAlias == null ? other$jAlias != null : !this$jAlias.equals(other$jAlias)) return false;
        final Object this$plx = this.getPlx();
        final Object other$plx = other.getPlx();
        if (this$plx == null ? other$plx != null : !this$plx.equals(other$plx)) return false;
        final Object this$bsryxm = this.getBsryxm();
        final Object other$bsryxm = other.getBsryxm();
        if (this$bsryxm == null ? other$bsryxm != null : !this$bsryxm.equals(other$bsryxm)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AppIdVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $jAppId = this.getJAppId();
        result = result * PRIME + ($jAppId == null ? 43 : $jAppId.hashCode());
        final Object $jAlias = this.getJAlias();
        result = result * PRIME + ($jAlias == null ? 43 : $jAlias.hashCode());
        final Object $plx = this.getPlx();
        result = result * PRIME + ($plx == null ? 43 : $plx.hashCode());
        final Object $bsryxm = this.getBsryxm();
        result = result * PRIME + ($bsryxm == null ? 43 : $bsryxm.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AppIdVo(jAppId=" + this.getJAppId() + ", jAlias=" + this.getJAlias() + ", plx=" + this.getPlx() + ", bsryxm=" + this.getBsryxm() + ")";
    }
}
