package com.info.entity.po;

import com.baomidou.mybatisplus.annotation.*;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 协会官网站点配置
 * </p>
 *
 * @author
 * @since 2025-05-07
 */
@TableName("xhy_web_domain_site")
public class XhyWebDomainSite implements Serializable {
    private static final long serialVersionUID = 1L;
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    private Integer shId;
    /**
     * 官网域名
     */
    private String domain;
    /**
     * 域名到期时间
     */
    private Date domainExpired;
    /**
     * 域名来源
     */
    private String domainSource;
    /**
     * 是否为英文站点
     */
    private Boolean englishSite;
    /**
     * 是否主站点
     */
    private Boolean mainSite;
    /**
     * title左侧logo
     */
    private String logo;
    /**
     * 网站title
     */
    private String title;
    /**
     * 皮肤风格 1标准 2简约
     */
    private Integer styleType;
    /**
     * 辅助配色
     */
    private String assistColor;
    /**
     * 网站关键字
     */
    private String keyword;
    /**
     * 网站简介
     */
    private String description;
    /**
     * 百度统计code
     */
    private String bdStatCode;
    /**
     * 百度站点验证码
     */
    private String bdCode;
    /**
     * Bing站点验证码（写入官网 head 的 msvalidate.01）
     */
    private String bingCode;
    /**
     * 导航栏配置，json
     */
    private String navBars;
    /**
     * 官网是否已开启https
     */
    private Byte openHttps;
    /**
     * 是否开启英文网站
     */
    private Integer openEnglish;
    /**
     * 是否已完成百度推广域名验证
     */
    private Byte passedBd;
    /**
     * https证书失效时间
     */
    private Date httpsCrtExpireTime;
    @TableLogic
    private Boolean deleted;
    private Date createTime;
    private Date updateTime;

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
     * 域名到期时间
     */
    public Date getDomainExpired() {
        return this.domainExpired;
    }

    /**
     * 域名来源
     */
    public String getDomainSource() {
        return this.domainSource;
    }

    /**
     * 是否为英文站点
     */
    public Boolean getEnglishSite() {
        return this.englishSite;
    }

    /**
     * 是否主站点
     */
    public Boolean getMainSite() {
        return this.mainSite;
    }

    /**
     * title左侧logo
     */
    public String getLogo() {
        return this.logo;
    }

    /**
     * 网站title
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 皮肤风格 1标准 2简约
     */
    public Integer getStyleType() {
        return this.styleType;
    }

    /**
     * 辅助配色
     */
    public String getAssistColor() {
        return this.assistColor;
    }

    /**
     * 网站关键字
     */
    public String getKeyword() {
        return this.keyword;
    }

    /**
     * 网站简介
     */
    public String getDescription() {
        return this.description;
    }

    /**
     * 百度统计code
     */
    public String getBdStatCode() {
        return this.bdStatCode;
    }

    /**
     * 百度站点验证码
     */
    public String getBdCode() {
        return this.bdCode;
    }

    /**
     * Bing站点验证码（写入官网 head 的 msvalidate.01）
     */
    public String getBingCode() {
        return this.bingCode;
    }

    /**
     * 导航栏配置，json
     */
    public String getNavBars() {
        return this.navBars;
    }

    /**
     * 官网是否已开启https
     */
    public Byte getOpenHttps() {
        return this.openHttps;
    }

    /**
     * 是否开启英文网站
     */
    public Integer getOpenEnglish() {
        return this.openEnglish;
    }

    /**
     * 是否已完成百度推广域名验证
     */
    public Byte getPassedBd() {
        return this.passedBd;
    }

    /**
     * https证书失效时间
     */
    public Date getHttpsCrtExpireTime() {
        return this.httpsCrtExpireTime;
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
     * 域名到期时间
     */
    public void setDomainExpired(final Date domainExpired) {
        this.domainExpired = domainExpired;
    }

    /**
     * 域名来源
     */
    public void setDomainSource(final String domainSource) {
        this.domainSource = domainSource;
    }

    /**
     * 是否为英文站点
     */
    public void setEnglishSite(final Boolean englishSite) {
        this.englishSite = englishSite;
    }

    /**
     * 是否主站点
     */
    public void setMainSite(final Boolean mainSite) {
        this.mainSite = mainSite;
    }

    /**
     * title左侧logo
     */
    public void setLogo(final String logo) {
        this.logo = logo;
    }

    /**
     * 网站title
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 皮肤风格 1标准 2简约
     */
    public void setStyleType(final Integer styleType) {
        this.styleType = styleType;
    }

    /**
     * 辅助配色
     */
    public void setAssistColor(final String assistColor) {
        this.assistColor = assistColor;
    }

    /**
     * 网站关键字
     */
    public void setKeyword(final String keyword) {
        this.keyword = keyword;
    }

    /**
     * 网站简介
     */
    public void setDescription(final String description) {
        this.description = description;
    }

    /**
     * 百度统计code
     */
    public void setBdStatCode(final String bdStatCode) {
        this.bdStatCode = bdStatCode;
    }

    /**
     * 百度站点验证码
     */
    public void setBdCode(final String bdCode) {
        this.bdCode = bdCode;
    }

    /**
     * Bing站点验证码（写入官网 head 的 msvalidate.01）
     */
    public void setBingCode(final String bingCode) {
        this.bingCode = bingCode;
    }

    /**
     * 导航栏配置，json
     */
    public void setNavBars(final String navBars) {
        this.navBars = navBars;
    }

    /**
     * 官网是否已开启https
     */
    public void setOpenHttps(final Byte openHttps) {
        this.openHttps = openHttps;
    }

    /**
     * 是否开启英文网站
     */
    public void setOpenEnglish(final Integer openEnglish) {
        this.openEnglish = openEnglish;
    }

    /**
     * 是否已完成百度推广域名验证
     */
    public void setPassedBd(final Byte passedBd) {
        this.passedBd = passedBd;
    }

    /**
     * https证书失效时间
     */
    public void setHttpsCrtExpireTime(final Date httpsCrtExpireTime) {
        this.httpsCrtExpireTime = httpsCrtExpireTime;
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
}
