package com.shy.common.dto;

/**
 * @author lxl
 * @Description 证书全局配置
 * @createTime 2024年11月21日 14:44:00
 */
public class GlobalCertConfig {
    /**
     * 会费过期是否展示证书
     */
    private boolean oweFeeDisplay;
    /**
     * 是否自动下线过期证书
     */
    private boolean expiredAutoOffline;

    public GlobalCertConfig() {
    }

    /**
     * 会费过期是否展示证书
     */
    public boolean isOweFeeDisplay() {
        return this.oweFeeDisplay;
    }

    /**
     * 是否自动下线过期证书
     */
    public boolean isExpiredAutoOffline() {
        return this.expiredAutoOffline;
    }

    /**
     * 会费过期是否展示证书
     */
    public void setOweFeeDisplay(final boolean oweFeeDisplay) {
        this.oweFeeDisplay = oweFeeDisplay;
    }

    /**
     * 是否自动下线过期证书
     */
    public void setExpiredAutoOffline(final boolean expiredAutoOffline) {
        this.expiredAutoOffline = expiredAutoOffline;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof GlobalCertConfig)) return false;
        final GlobalCertConfig other = (GlobalCertConfig) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.isOweFeeDisplay() != other.isOweFeeDisplay()) return false;
        if (this.isExpiredAutoOffline() != other.isExpiredAutoOffline()) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof GlobalCertConfig;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + (this.isOweFeeDisplay() ? 79 : 97);
        result = result * PRIME + (this.isExpiredAutoOffline() ? 79 : 97);
        return result;
    }

    @Override
    public String toString() {
        return "GlobalCertConfig(oweFeeDisplay=" + this.isOweFeeDisplay() + ", expiredAutoOffline=" + this.isExpiredAutoOffline() + ")";
    }
}
