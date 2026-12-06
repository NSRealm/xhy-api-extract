package com.shy.common.bo;

import java.util.Date;

public class WebDomainSiteBo {
    private Integer id;
    private Integer shId;
    /**
     * 官网域名
     */
    private String domain;
    /**
     * 是否主站点
     */
    private Boolean mainSite;
    /**
     * 域名到期时间
     */
    private Date domainExpired;
    /**
     * 官网域名-来源，阿里云、腾讯云
     */
    private String domainSource;
    /**
     * title左侧logo
     */
    private String logo;
    /**
     * title左侧logo
     */
    private String title;
    /**
     * 网站关键字
     */
    private String keyword;
    /**
     * 网站关键字
     */
    private String bdCode;
    /**
     * 百度统计
     */
    private String bdStatCode;
    private Integer styleType;
    private String assistColor;
    /**
     * 网站简介
     */
    private String description;
    /**
     * 官网是否已开启https
     */
    private Byte openHttps;
    /**
     * 官网是否已开启英文网站
     */
    private Integer openEnglish;
    /**
     * 是否已完成百度域名认证
     */
    private Byte passedBd;
    /**
     * https证书失效时间
     */
    private Date sslExpireTime;
    private Boolean deleted;
    private Date createTime;
    private Date updateTime;

    public WebDomainSiteBo() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 官网域名
     */
    public String getDomain() {
        return this.domain;
    }

    /**
     * 是否主站点
     */
    public Boolean getMainSite() {
        return this.mainSite;
    }

    /**
     * 域名到期时间
     */
    public Date getDomainExpired() {
        return this.domainExpired;
    }

    /**
     * 官网域名-来源，阿里云、腾讯云
     */
    public String getDomainSource() {
        return this.domainSource;
    }

    /**
     * title左侧logo
     */
    public String getLogo() {
        return this.logo;
    }

    /**
     * title左侧logo
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 网站关键字
     */
    public String getKeyword() {
        return this.keyword;
    }

    /**
     * 网站关键字
     */
    public String getBdCode() {
        return this.bdCode;
    }

    /**
     * 百度统计
     */
    public String getBdStatCode() {
        return this.bdStatCode;
    }

    public Integer getStyleType() {
        return this.styleType;
    }

    public String getAssistColor() {
        return this.assistColor;
    }

    /**
     * 网站简介
     */
    public String getDescription() {
        return this.description;
    }

    /**
     * 官网是否已开启https
     */
    public Byte getOpenHttps() {
        return this.openHttps;
    }

    /**
     * 官网是否已开启英文网站
     */
    public Integer getOpenEnglish() {
        return this.openEnglish;
    }

    /**
     * 是否已完成百度域名认证
     */
    public Byte getPassedBd() {
        return this.passedBd;
    }

    /**
     * https证书失效时间
     */
    public Date getSslExpireTime() {
        return this.sslExpireTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 官网域名
     */
    public void setDomain(final String domain) {
        this.domain = domain;
    }

    /**
     * 是否主站点
     */
    public void setMainSite(final Boolean mainSite) {
        this.mainSite = mainSite;
    }

    /**
     * 域名到期时间
     */
    public void setDomainExpired(final Date domainExpired) {
        this.domainExpired = domainExpired;
    }

    /**
     * 官网域名-来源，阿里云、腾讯云
     */
    public void setDomainSource(final String domainSource) {
        this.domainSource = domainSource;
    }

    /**
     * title左侧logo
     */
    public void setLogo(final String logo) {
        this.logo = logo;
    }

    /**
     * title左侧logo
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 网站关键字
     */
    public void setKeyword(final String keyword) {
        this.keyword = keyword;
    }

    /**
     * 网站关键字
     */
    public void setBdCode(final String bdCode) {
        this.bdCode = bdCode;
    }

    /**
     * 百度统计
     */
    public void setBdStatCode(final String bdStatCode) {
        this.bdStatCode = bdStatCode;
    }

    public void setStyleType(final Integer styleType) {
        this.styleType = styleType;
    }

    public void setAssistColor(final String assistColor) {
        this.assistColor = assistColor;
    }

    /**
     * 网站简介
     */
    public void setDescription(final String description) {
        this.description = description;
    }

    /**
     * 官网是否已开启https
     */
    public void setOpenHttps(final Byte openHttps) {
        this.openHttps = openHttps;
    }

    /**
     * 官网是否已开启英文网站
     */
    public void setOpenEnglish(final Integer openEnglish) {
        this.openEnglish = openEnglish;
    }

    /**
     * 是否已完成百度域名认证
     */
    public void setPassedBd(final Byte passedBd) {
        this.passedBd = passedBd;
    }

    /**
     * https证书失效时间
     */
    public void setSslExpireTime(final Date sslExpireTime) {
        this.sslExpireTime = sslExpireTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof WebDomainSiteBo)) return false;
        final WebDomainSiteBo other = (WebDomainSiteBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$mainSite = this.getMainSite();
        final Object other$mainSite = other.getMainSite();
        if (this$mainSite == null ? other$mainSite != null : !this$mainSite.equals(other$mainSite)) return false;
        final Object this$styleType = this.getStyleType();
        final Object other$styleType = other.getStyleType();
        if (this$styleType == null ? other$styleType != null : !this$styleType.equals(other$styleType)) return false;
        final Object this$openHttps = this.getOpenHttps();
        final Object other$openHttps = other.getOpenHttps();
        if (this$openHttps == null ? other$openHttps != null : !this$openHttps.equals(other$openHttps)) return false;
        final Object this$openEnglish = this.getOpenEnglish();
        final Object other$openEnglish = other.getOpenEnglish();
        if (this$openEnglish == null ? other$openEnglish != null : !this$openEnglish.equals(other$openEnglish)) return false;
        final Object this$passedBd = this.getPassedBd();
        final Object other$passedBd = other.getPassedBd();
        if (this$passedBd == null ? other$passedBd != null : !this$passedBd.equals(other$passedBd)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$domain = this.getDomain();
        final Object other$domain = other.getDomain();
        if (this$domain == null ? other$domain != null : !this$domain.equals(other$domain)) return false;
        final Object this$domainExpired = this.getDomainExpired();
        final Object other$domainExpired = other.getDomainExpired();
        if (this$domainExpired == null ? other$domainExpired != null : !this$domainExpired.equals(other$domainExpired)) return false;
        final Object this$domainSource = this.getDomainSource();
        final Object other$domainSource = other.getDomainSource();
        if (this$domainSource == null ? other$domainSource != null : !this$domainSource.equals(other$domainSource)) return false;
        final Object this$logo = this.getLogo();
        final Object other$logo = other.getLogo();
        if (this$logo == null ? other$logo != null : !this$logo.equals(other$logo)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$keyword = this.getKeyword();
        final Object other$keyword = other.getKeyword();
        if (this$keyword == null ? other$keyword != null : !this$keyword.equals(other$keyword)) return false;
        final Object this$bdCode = this.getBdCode();
        final Object other$bdCode = other.getBdCode();
        if (this$bdCode == null ? other$bdCode != null : !this$bdCode.equals(other$bdCode)) return false;
        final Object this$bdStatCode = this.getBdStatCode();
        final Object other$bdStatCode = other.getBdStatCode();
        if (this$bdStatCode == null ? other$bdStatCode != null : !this$bdStatCode.equals(other$bdStatCode)) return false;
        final Object this$assistColor = this.getAssistColor();
        final Object other$assistColor = other.getAssistColor();
        if (this$assistColor == null ? other$assistColor != null : !this$assistColor.equals(other$assistColor)) return false;
        final Object this$description = this.getDescription();
        final Object other$description = other.getDescription();
        if (this$description == null ? other$description != null : !this$description.equals(other$description)) return false;
        final Object this$sslExpireTime = this.getSslExpireTime();
        final Object other$sslExpireTime = other.getSslExpireTime();
        if (this$sslExpireTime == null ? other$sslExpireTime != null : !this$sslExpireTime.equals(other$sslExpireTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof WebDomainSiteBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $mainSite = this.getMainSite();
        result = result * PRIME + ($mainSite == null ? 43 : $mainSite.hashCode());
        final Object $styleType = this.getStyleType();
        result = result * PRIME + ($styleType == null ? 43 : $styleType.hashCode());
        final Object $openHttps = this.getOpenHttps();
        result = result * PRIME + ($openHttps == null ? 43 : $openHttps.hashCode());
        final Object $openEnglish = this.getOpenEnglish();
        result = result * PRIME + ($openEnglish == null ? 43 : $openEnglish.hashCode());
        final Object $passedBd = this.getPassedBd();
        result = result * PRIME + ($passedBd == null ? 43 : $passedBd.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $domain = this.getDomain();
        result = result * PRIME + ($domain == null ? 43 : $domain.hashCode());
        final Object $domainExpired = this.getDomainExpired();
        result = result * PRIME + ($domainExpired == null ? 43 : $domainExpired.hashCode());
        final Object $domainSource = this.getDomainSource();
        result = result * PRIME + ($domainSource == null ? 43 : $domainSource.hashCode());
        final Object $logo = this.getLogo();
        result = result * PRIME + ($logo == null ? 43 : $logo.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $keyword = this.getKeyword();
        result = result * PRIME + ($keyword == null ? 43 : $keyword.hashCode());
        final Object $bdCode = this.getBdCode();
        result = result * PRIME + ($bdCode == null ? 43 : $bdCode.hashCode());
        final Object $bdStatCode = this.getBdStatCode();
        result = result * PRIME + ($bdStatCode == null ? 43 : $bdStatCode.hashCode());
        final Object $assistColor = this.getAssistColor();
        result = result * PRIME + ($assistColor == null ? 43 : $assistColor.hashCode());
        final Object $description = this.getDescription();
        result = result * PRIME + ($description == null ? 43 : $description.hashCode());
        final Object $sslExpireTime = this.getSslExpireTime();
        result = result * PRIME + ($sslExpireTime == null ? 43 : $sslExpireTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "WebDomainSiteBo(id=" + this.getId() + ", shId=" + this.getShId() + ", domain=" + this.getDomain() + ", mainSite=" + this.getMainSite() + ", domainExpired=" + this.getDomainExpired() + ", domainSource=" + this.getDomainSource() + ", logo=" + this.getLogo() + ", title=" + this.getTitle() + ", keyword=" + this.getKeyword() + ", bdCode=" + this.getBdCode() + ", bdStatCode=" + this.getBdStatCode() + ", styleType=" + this.getStyleType() + ", assistColor=" + this.getAssistColor() + ", description=" + this.getDescription() + ", openHttps=" + this.getOpenHttps() + ", openEnglish=" + this.getOpenEnglish() + ", passedBd=" + this.getPassedBd() + ", sslExpireTime=" + this.getSslExpireTime() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
