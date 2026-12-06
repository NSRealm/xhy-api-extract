package com.shy.common.vo;

import java.util.Date;

/**
 * @author jwb
 * @date 2021/12/22 10:42 上午
 */
public class ChamberSeoVo {
    /**
     * 协会id
     */
    private Integer shId;
    /**
     * 站点id
     */
    private Integer siteId;
    /**
     * 协会名称
     */
    private String chamberName;
    /**
     * 官网域名
     */
    private String domainName;
    /**
     * 官网域名-来源，阿里云、腾讯云
     */
    private String domainSource;
    /**
     * logo图片地址
     */
    private String logo;
    /**
     * 官网是否已开启https
     */
    private Byte openHttps;
    /**
     * 是否已完成百度域名认证
     */
    private Byte passedBd;
    private String bdStatCode;
    private Date sslExpireTime;

    public ChamberSeoVo() {
    }

    /**
     * 协会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 站点id
     */
    public Integer getSiteId() {
        return this.siteId;
    }

    /**
     * 协会名称
     */
    public String getChamberName() {
        return this.chamberName;
    }

    /**
     * 官网域名
     */
    public String getDomainName() {
        return this.domainName;
    }

    /**
     * 官网域名-来源，阿里云、腾讯云
     */
    public String getDomainSource() {
        return this.domainSource;
    }

    /**
     * logo图片地址
     */
    public String getLogo() {
        return this.logo;
    }

    /**
     * 官网是否已开启https
     */
    public Byte getOpenHttps() {
        return this.openHttps;
    }

    /**
     * 是否已完成百度域名认证
     */
    public Byte getPassedBd() {
        return this.passedBd;
    }

    public String getBdStatCode() {
        return this.bdStatCode;
    }

    public Date getSslExpireTime() {
        return this.sslExpireTime;
    }

    /**
     * 协会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 站点id
     */
    public void setSiteId(final Integer siteId) {
        this.siteId = siteId;
    }

    /**
     * 协会名称
     */
    public void setChamberName(final String chamberName) {
        this.chamberName = chamberName;
    }

    /**
     * 官网域名
     */
    public void setDomainName(final String domainName) {
        this.domainName = domainName;
    }

    /**
     * 官网域名-来源，阿里云、腾讯云
     */
    public void setDomainSource(final String domainSource) {
        this.domainSource = domainSource;
    }

    /**
     * logo图片地址
     */
    public void setLogo(final String logo) {
        this.logo = logo;
    }

    /**
     * 官网是否已开启https
     */
    public void setOpenHttps(final Byte openHttps) {
        this.openHttps = openHttps;
    }

    /**
     * 是否已完成百度域名认证
     */
    public void setPassedBd(final Byte passedBd) {
        this.passedBd = passedBd;
    }

    public void setBdStatCode(final String bdStatCode) {
        this.bdStatCode = bdStatCode;
    }

    public void setSslExpireTime(final Date sslExpireTime) {
        this.sslExpireTime = sslExpireTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ChamberSeoVo)) return false;
        final ChamberSeoVo other = (ChamberSeoVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$siteId = this.getSiteId();
        final Object other$siteId = other.getSiteId();
        if (this$siteId == null ? other$siteId != null : !this$siteId.equals(other$siteId)) return false;
        final Object this$openHttps = this.getOpenHttps();
        final Object other$openHttps = other.getOpenHttps();
        if (this$openHttps == null ? other$openHttps != null : !this$openHttps.equals(other$openHttps)) return false;
        final Object this$passedBd = this.getPassedBd();
        final Object other$passedBd = other.getPassedBd();
        if (this$passedBd == null ? other$passedBd != null : !this$passedBd.equals(other$passedBd)) return false;
        final Object this$chamberName = this.getChamberName();
        final Object other$chamberName = other.getChamberName();
        if (this$chamberName == null ? other$chamberName != null : !this$chamberName.equals(other$chamberName)) return false;
        final Object this$domainName = this.getDomainName();
        final Object other$domainName = other.getDomainName();
        if (this$domainName == null ? other$domainName != null : !this$domainName.equals(other$domainName)) return false;
        final Object this$domainSource = this.getDomainSource();
        final Object other$domainSource = other.getDomainSource();
        if (this$domainSource == null ? other$domainSource != null : !this$domainSource.equals(other$domainSource)) return false;
        final Object this$logo = this.getLogo();
        final Object other$logo = other.getLogo();
        if (this$logo == null ? other$logo != null : !this$logo.equals(other$logo)) return false;
        final Object this$bdStatCode = this.getBdStatCode();
        final Object other$bdStatCode = other.getBdStatCode();
        if (this$bdStatCode == null ? other$bdStatCode != null : !this$bdStatCode.equals(other$bdStatCode)) return false;
        final Object this$sslExpireTime = this.getSslExpireTime();
        final Object other$sslExpireTime = other.getSslExpireTime();
        if (this$sslExpireTime == null ? other$sslExpireTime != null : !this$sslExpireTime.equals(other$sslExpireTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ChamberSeoVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $siteId = this.getSiteId();
        result = result * PRIME + ($siteId == null ? 43 : $siteId.hashCode());
        final Object $openHttps = this.getOpenHttps();
        result = result * PRIME + ($openHttps == null ? 43 : $openHttps.hashCode());
        final Object $passedBd = this.getPassedBd();
        result = result * PRIME + ($passedBd == null ? 43 : $passedBd.hashCode());
        final Object $chamberName = this.getChamberName();
        result = result * PRIME + ($chamberName == null ? 43 : $chamberName.hashCode());
        final Object $domainName = this.getDomainName();
        result = result * PRIME + ($domainName == null ? 43 : $domainName.hashCode());
        final Object $domainSource = this.getDomainSource();
        result = result * PRIME + ($domainSource == null ? 43 : $domainSource.hashCode());
        final Object $logo = this.getLogo();
        result = result * PRIME + ($logo == null ? 43 : $logo.hashCode());
        final Object $bdStatCode = this.getBdStatCode();
        result = result * PRIME + ($bdStatCode == null ? 43 : $bdStatCode.hashCode());
        final Object $sslExpireTime = this.getSslExpireTime();
        result = result * PRIME + ($sslExpireTime == null ? 43 : $sslExpireTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ChamberSeoVo(shId=" + this.getShId() + ", siteId=" + this.getSiteId() + ", chamberName=" + this.getChamberName() + ", domainName=" + this.getDomainName() + ", domainSource=" + this.getDomainSource() + ", logo=" + this.getLogo() + ", openHttps=" + this.getOpenHttps() + ", passedBd=" + this.getPassedBd() + ", bdStatCode=" + this.getBdStatCode() + ", sslExpireTime=" + this.getSslExpireTime() + ")";
    }
}
