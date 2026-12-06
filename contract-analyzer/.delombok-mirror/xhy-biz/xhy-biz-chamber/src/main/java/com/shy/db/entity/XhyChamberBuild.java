package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * 协会搭建进度。各配置项取值见 {@link com.shy.db.enums.ChamberBuildStatusEnum}：
 * 0未开始 1配置中 2已配置 3无需配置。
 */
@Table(name = "`xhy_chamber_build`")
public class XhyChamberBuild implements Serializable {
    /**
     * 协会ID，主键；一个协会一条搭建记录
     */
    @Id
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 是否有网站搭建
     */
    @Column(name = "`has_website`")
    private Integer hasWebsite;
    /**
     * 原网站数据迁移进度
     */
    @Column(name = "`site_data_migration`")
    private Integer siteDataMigration;
    /**
     * 域名转移进度
     */
    @Column(name = "`domain_transfer`")
    private Integer domainTransfer;
    /**
     * SSL证书配置
     */
    @Column(name = "`ssl_cert`")
    private Integer sslCert;
    /**
     * 网站页面配置
     */
    @Column(name = "`site_page`")
    private Integer sitePage;
    /**
     * 百度统计配置
     */
    @Column(name = "`baidu_stat`")
    private Integer baiduStat;
    /**
     * 小程序认证状态
     */
    @Column(name = "`mina_auth`")
    private Integer minaAuth;
    /**
     * 小程序备案状态
     */
    @Column(name = "`mina_filing`")
    private Integer minaFiling;
    /**
     * 微信支付是否开通
     */
    @Column(name = "`wx_pay`")
    private Integer wxPay;
    /**
     * 小程序页面配置
     */
    @Column(name = "`mina_page`")
    private Integer minaPage;
    /**
     * 小程序和公众号是否授权
     */
    @Column(name = "`mina_mp_auth`")
    private Integer minaMpAuth;
    /**
     * 公众号菜单配置
     */
    @Column(name = "`mp_menu`")
    private Integer mpMenu;
    /**
     * 入会申请配置
     */
    @Column(name = "`member_apply`")
    private Integer memberApply;
    /**
     * 会员等级和会费标准配置
     */
    @Column(name = "`member_level_fee`")
    private Integer memberLevelFee;
    /**
     * 分支机构和任职配置
     */
    @Column(name = "`branch_job`")
    private Integer branchJob;
    /**
     * 组织架构配置
     */
    @Column(name = "`organization`")
    private Integer organization;
    /**
     * 会员编号和会员证书配置
     */
    @Column(name = "`member_no_cert`")
    private Integer memberNoCert;
    /**
     * 会员数据是否导入
     */
    @Column(name = "`member_data_import`")
    private Integer memberDataImport;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;

    public XhyChamberBuild() {
    }

    /**
     * 协会ID，主键；一个协会一条搭建记录
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 是否有网站搭建
     */
    public Integer getHasWebsite() {
        return this.hasWebsite;
    }

    /**
     * 原网站数据迁移进度
     */
    public Integer getSiteDataMigration() {
        return this.siteDataMigration;
    }

    /**
     * 域名转移进度
     */
    public Integer getDomainTransfer() {
        return this.domainTransfer;
    }

    /**
     * SSL证书配置
     */
    public Integer getSslCert() {
        return this.sslCert;
    }

    /**
     * 网站页面配置
     */
    public Integer getSitePage() {
        return this.sitePage;
    }

    /**
     * 百度统计配置
     */
    public Integer getBaiduStat() {
        return this.baiduStat;
    }

    /**
     * 小程序认证状态
     */
    public Integer getMinaAuth() {
        return this.minaAuth;
    }

    /**
     * 小程序备案状态
     */
    public Integer getMinaFiling() {
        return this.minaFiling;
    }

    /**
     * 微信支付是否开通
     */
    public Integer getWxPay() {
        return this.wxPay;
    }

    /**
     * 小程序页面配置
     */
    public Integer getMinaPage() {
        return this.minaPage;
    }

    /**
     * 小程序和公众号是否授权
     */
    public Integer getMinaMpAuth() {
        return this.minaMpAuth;
    }

    /**
     * 公众号菜单配置
     */
    public Integer getMpMenu() {
        return this.mpMenu;
    }

    /**
     * 入会申请配置
     */
    public Integer getMemberApply() {
        return this.memberApply;
    }

    /**
     * 会员等级和会费标准配置
     */
    public Integer getMemberLevelFee() {
        return this.memberLevelFee;
    }

    /**
     * 分支机构和任职配置
     */
    public Integer getBranchJob() {
        return this.branchJob;
    }

    /**
     * 组织架构配置
     */
    public Integer getOrganization() {
        return this.organization;
    }

    /**
     * 会员编号和会员证书配置
     */
    public Integer getMemberNoCert() {
        return this.memberNoCert;
    }

    /**
     * 会员数据是否导入
     */
    public Integer getMemberDataImport() {
        return this.memberDataImport;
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

    /**
     * 协会ID，主键；一个协会一条搭建记录
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 是否有网站搭建
     */
    public void setHasWebsite(final Integer hasWebsite) {
        this.hasWebsite = hasWebsite;
    }

    /**
     * 原网站数据迁移进度
     */
    public void setSiteDataMigration(final Integer siteDataMigration) {
        this.siteDataMigration = siteDataMigration;
    }

    /**
     * 域名转移进度
     */
    public void setDomainTransfer(final Integer domainTransfer) {
        this.domainTransfer = domainTransfer;
    }

    /**
     * SSL证书配置
     */
    public void setSslCert(final Integer sslCert) {
        this.sslCert = sslCert;
    }

    /**
     * 网站页面配置
     */
    public void setSitePage(final Integer sitePage) {
        this.sitePage = sitePage;
    }

    /**
     * 百度统计配置
     */
    public void setBaiduStat(final Integer baiduStat) {
        this.baiduStat = baiduStat;
    }

    /**
     * 小程序认证状态
     */
    public void setMinaAuth(final Integer minaAuth) {
        this.minaAuth = minaAuth;
    }

    /**
     * 小程序备案状态
     */
    public void setMinaFiling(final Integer minaFiling) {
        this.minaFiling = minaFiling;
    }

    /**
     * 微信支付是否开通
     */
    public void setWxPay(final Integer wxPay) {
        this.wxPay = wxPay;
    }

    /**
     * 小程序页面配置
     */
    public void setMinaPage(final Integer minaPage) {
        this.minaPage = minaPage;
    }

    /**
     * 小程序和公众号是否授权
     */
    public void setMinaMpAuth(final Integer minaMpAuth) {
        this.minaMpAuth = minaMpAuth;
    }

    /**
     * 公众号菜单配置
     */
    public void setMpMenu(final Integer mpMenu) {
        this.mpMenu = mpMenu;
    }

    /**
     * 入会申请配置
     */
    public void setMemberApply(final Integer memberApply) {
        this.memberApply = memberApply;
    }

    /**
     * 会员等级和会费标准配置
     */
    public void setMemberLevelFee(final Integer memberLevelFee) {
        this.memberLevelFee = memberLevelFee;
    }

    /**
     * 分支机构和任职配置
     */
    public void setBranchJob(final Integer branchJob) {
        this.branchJob = branchJob;
    }

    /**
     * 组织架构配置
     */
    public void setOrganization(final Integer organization) {
        this.organization = organization;
    }

    /**
     * 会员编号和会员证书配置
     */
    public void setMemberNoCert(final Integer memberNoCert) {
        this.memberNoCert = memberNoCert;
    }

    /**
     * 会员数据是否导入
     */
    public void setMemberDataImport(final Integer memberDataImport) {
        this.memberDataImport = memberDataImport;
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
        if (!(o instanceof XhyChamberBuild)) return false;
        final XhyChamberBuild other = (XhyChamberBuild) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$hasWebsite = this.getHasWebsite();
        final Object other$hasWebsite = other.getHasWebsite();
        if (this$hasWebsite == null ? other$hasWebsite != null : !this$hasWebsite.equals(other$hasWebsite)) return false;
        final Object this$siteDataMigration = this.getSiteDataMigration();
        final Object other$siteDataMigration = other.getSiteDataMigration();
        if (this$siteDataMigration == null ? other$siteDataMigration != null : !this$siteDataMigration.equals(other$siteDataMigration)) return false;
        final Object this$domainTransfer = this.getDomainTransfer();
        final Object other$domainTransfer = other.getDomainTransfer();
        if (this$domainTransfer == null ? other$domainTransfer != null : !this$domainTransfer.equals(other$domainTransfer)) return false;
        final Object this$sslCert = this.getSslCert();
        final Object other$sslCert = other.getSslCert();
        if (this$sslCert == null ? other$sslCert != null : !this$sslCert.equals(other$sslCert)) return false;
        final Object this$sitePage = this.getSitePage();
        final Object other$sitePage = other.getSitePage();
        if (this$sitePage == null ? other$sitePage != null : !this$sitePage.equals(other$sitePage)) return false;
        final Object this$baiduStat = this.getBaiduStat();
        final Object other$baiduStat = other.getBaiduStat();
        if (this$baiduStat == null ? other$baiduStat != null : !this$baiduStat.equals(other$baiduStat)) return false;
        final Object this$minaAuth = this.getMinaAuth();
        final Object other$minaAuth = other.getMinaAuth();
        if (this$minaAuth == null ? other$minaAuth != null : !this$minaAuth.equals(other$minaAuth)) return false;
        final Object this$minaFiling = this.getMinaFiling();
        final Object other$minaFiling = other.getMinaFiling();
        if (this$minaFiling == null ? other$minaFiling != null : !this$minaFiling.equals(other$minaFiling)) return false;
        final Object this$wxPay = this.getWxPay();
        final Object other$wxPay = other.getWxPay();
        if (this$wxPay == null ? other$wxPay != null : !this$wxPay.equals(other$wxPay)) return false;
        final Object this$minaPage = this.getMinaPage();
        final Object other$minaPage = other.getMinaPage();
        if (this$minaPage == null ? other$minaPage != null : !this$minaPage.equals(other$minaPage)) return false;
        final Object this$minaMpAuth = this.getMinaMpAuth();
        final Object other$minaMpAuth = other.getMinaMpAuth();
        if (this$minaMpAuth == null ? other$minaMpAuth != null : !this$minaMpAuth.equals(other$minaMpAuth)) return false;
        final Object this$mpMenu = this.getMpMenu();
        final Object other$mpMenu = other.getMpMenu();
        if (this$mpMenu == null ? other$mpMenu != null : !this$mpMenu.equals(other$mpMenu)) return false;
        final Object this$memberApply = this.getMemberApply();
        final Object other$memberApply = other.getMemberApply();
        if (this$memberApply == null ? other$memberApply != null : !this$memberApply.equals(other$memberApply)) return false;
        final Object this$memberLevelFee = this.getMemberLevelFee();
        final Object other$memberLevelFee = other.getMemberLevelFee();
        if (this$memberLevelFee == null ? other$memberLevelFee != null : !this$memberLevelFee.equals(other$memberLevelFee)) return false;
        final Object this$branchJob = this.getBranchJob();
        final Object other$branchJob = other.getBranchJob();
        if (this$branchJob == null ? other$branchJob != null : !this$branchJob.equals(other$branchJob)) return false;
        final Object this$organization = this.getOrganization();
        final Object other$organization = other.getOrganization();
        if (this$organization == null ? other$organization != null : !this$organization.equals(other$organization)) return false;
        final Object this$memberNoCert = this.getMemberNoCert();
        final Object other$memberNoCert = other.getMemberNoCert();
        if (this$memberNoCert == null ? other$memberNoCert != null : !this$memberNoCert.equals(other$memberNoCert)) return false;
        final Object this$memberDataImport = this.getMemberDataImport();
        final Object other$memberDataImport = other.getMemberDataImport();
        if (this$memberDataImport == null ? other$memberDataImport != null : !this$memberDataImport.equals(other$memberDataImport)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyChamberBuild;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $hasWebsite = this.getHasWebsite();
        result = result * PRIME + ($hasWebsite == null ? 43 : $hasWebsite.hashCode());
        final Object $siteDataMigration = this.getSiteDataMigration();
        result = result * PRIME + ($siteDataMigration == null ? 43 : $siteDataMigration.hashCode());
        final Object $domainTransfer = this.getDomainTransfer();
        result = result * PRIME + ($domainTransfer == null ? 43 : $domainTransfer.hashCode());
        final Object $sslCert = this.getSslCert();
        result = result * PRIME + ($sslCert == null ? 43 : $sslCert.hashCode());
        final Object $sitePage = this.getSitePage();
        result = result * PRIME + ($sitePage == null ? 43 : $sitePage.hashCode());
        final Object $baiduStat = this.getBaiduStat();
        result = result * PRIME + ($baiduStat == null ? 43 : $baiduStat.hashCode());
        final Object $minaAuth = this.getMinaAuth();
        result = result * PRIME + ($minaAuth == null ? 43 : $minaAuth.hashCode());
        final Object $minaFiling = this.getMinaFiling();
        result = result * PRIME + ($minaFiling == null ? 43 : $minaFiling.hashCode());
        final Object $wxPay = this.getWxPay();
        result = result * PRIME + ($wxPay == null ? 43 : $wxPay.hashCode());
        final Object $minaPage = this.getMinaPage();
        result = result * PRIME + ($minaPage == null ? 43 : $minaPage.hashCode());
        final Object $minaMpAuth = this.getMinaMpAuth();
        result = result * PRIME + ($minaMpAuth == null ? 43 : $minaMpAuth.hashCode());
        final Object $mpMenu = this.getMpMenu();
        result = result * PRIME + ($mpMenu == null ? 43 : $mpMenu.hashCode());
        final Object $memberApply = this.getMemberApply();
        result = result * PRIME + ($memberApply == null ? 43 : $memberApply.hashCode());
        final Object $memberLevelFee = this.getMemberLevelFee();
        result = result * PRIME + ($memberLevelFee == null ? 43 : $memberLevelFee.hashCode());
        final Object $branchJob = this.getBranchJob();
        result = result * PRIME + ($branchJob == null ? 43 : $branchJob.hashCode());
        final Object $organization = this.getOrganization();
        result = result * PRIME + ($organization == null ? 43 : $organization.hashCode());
        final Object $memberNoCert = this.getMemberNoCert();
        result = result * PRIME + ($memberNoCert == null ? 43 : $memberNoCert.hashCode());
        final Object $memberDataImport = this.getMemberDataImport();
        result = result * PRIME + ($memberDataImport == null ? 43 : $memberDataImport.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyChamberBuild(shId=" + this.getShId() + ", hasWebsite=" + this.getHasWebsite() + ", siteDataMigration=" + this.getSiteDataMigration() + ", domainTransfer=" + this.getDomainTransfer() + ", sslCert=" + this.getSslCert() + ", sitePage=" + this.getSitePage() + ", baiduStat=" + this.getBaiduStat() + ", minaAuth=" + this.getMinaAuth() + ", minaFiling=" + this.getMinaFiling() + ", wxPay=" + this.getWxPay() + ", minaPage=" + this.getMinaPage() + ", minaMpAuth=" + this.getMinaMpAuth() + ", mpMenu=" + this.getMpMenu() + ", memberApply=" + this.getMemberApply() + ", memberLevelFee=" + this.getMemberLevelFee() + ", branchJob=" + this.getBranchJob() + ", organization=" + this.getOrganization() + ", memberNoCert=" + this.getMemberNoCert() + ", memberDataImport=" + this.getMemberDataImport() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
