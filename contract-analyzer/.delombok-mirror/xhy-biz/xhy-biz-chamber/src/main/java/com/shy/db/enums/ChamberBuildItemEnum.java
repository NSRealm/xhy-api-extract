package com.shy.db.enums;

import com.shy.db.entity.XhyChamberBuild;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * 协会搭建进度展示项
 */
public enum ChamberBuildItemEnum {
    HAS_WEBSITE("hasWebsite", "是否有网站搭建", XhyChamberBuild::getHasWebsite, XhyChamberBuild::setHasWebsite), SITE_DATA_MIGRATION("siteDataMigration", "原网站数据迁移进度", XhyChamberBuild::getSiteDataMigration, XhyChamberBuild::setSiteDataMigration), DOMAIN_TRANSFER("domainTransfer", "域名转移进度", XhyChamberBuild::getDomainTransfer, XhyChamberBuild::setDomainTransfer), SSL_CERT("sslCert", "SSL证书配置", XhyChamberBuild::getSslCert, XhyChamberBuild::setSslCert), SITE_PAGE("sitePage", "网站页面配置", XhyChamberBuild::getSitePage, XhyChamberBuild::setSitePage), BAIDU_STAT("baiduStat", "百度统计配置", XhyChamberBuild::getBaiduStat, XhyChamberBuild::setBaiduStat), MINA_AUTH("minaAuth", "小程序认证状态", XhyChamberBuild::getMinaAuth, XhyChamberBuild::setMinaAuth), MINA_FILING("minaFiling", "小程序备案状态", XhyChamberBuild::getMinaFiling, XhyChamberBuild::setMinaFiling), WX_PAY("wxPay", "微信支付是否开通", XhyChamberBuild::getWxPay, XhyChamberBuild::setWxPay), MINA_PAGE("minaPage", "小程序页面配置", XhyChamberBuild::getMinaPage, XhyChamberBuild::setMinaPage), MINA_MP_AUTH("minaMpAuth", "小程序和公众号是否授权", XhyChamberBuild::getMinaMpAuth, XhyChamberBuild::setMinaMpAuth), MP_MENU("mpMenu", "公众号菜单配置", XhyChamberBuild::getMpMenu, XhyChamberBuild::setMpMenu), MEMBER_APPLY("memberApply", "入会申请配置", XhyChamberBuild::getMemberApply, XhyChamberBuild::setMemberApply), MEMBER_LEVEL_FEE("memberLevelFee", "会员等级和会费标准配置", XhyChamberBuild::getMemberLevelFee, XhyChamberBuild::setMemberLevelFee), BRANCH_JOB("branchJob", "分支机构和任职配置", XhyChamberBuild::getBranchJob, XhyChamberBuild::setBranchJob), ORGANIZATION("organization", "组织架构配置", XhyChamberBuild::getOrganization, XhyChamberBuild::setOrganization), MEMBER_NO_CERT("memberNoCert", "会员编号和会员证书配置", XhyChamberBuild::getMemberNoCert, XhyChamberBuild::setMemberNoCert), MEMBER_DATA_IMPORT("memberDataImport", "会员数据是否导入", XhyChamberBuild::getMemberDataImport, XhyChamberBuild::setMemberDataImport);
    private final String key;
    private final String label;
    private final Function<XhyChamberBuild, Integer> getter;
    private final BiConsumer<XhyChamberBuild, Integer> setter;

    ChamberBuildItemEnum(String key, String label, Function<XhyChamberBuild, Integer> getter, BiConsumer<XhyChamberBuild, Integer> setter) {
        this.key = key;
        this.label = label;
        this.getter = getter;
        this.setter = setter;
    }

    public Integer readStatus(XhyChamberBuild build) {
        if (build == null) {
            return ChamberBuildStatusEnum.NOT_STARTED.getCode();
        }
        Integer status = getter.apply(build);
        return status == null ? ChamberBuildStatusEnum.NOT_STARTED.getCode() : status;
    }

    public void writeStatus(XhyChamberBuild build, Integer status) {
        setter.accept(build, status);
    }

    public static ChamberBuildItemEnum ofKey(String key) {
        if (key == null) {
            return null;
        }
        for (ChamberBuildItemEnum item : values()) {
            if (item.key.equals(key)) {
                return item;
            }
        }
        return null;
    }

    public String getKey() {
        return this.key;
    }

    public String getLabel() {
        return this.label;
    }

    public Function<XhyChamberBuild, Integer> getGetter() {
        return this.getter;
    }

    public BiConsumer<XhyChamberBuild, Integer> getSetter() {
        return this.setter;
    }
}
