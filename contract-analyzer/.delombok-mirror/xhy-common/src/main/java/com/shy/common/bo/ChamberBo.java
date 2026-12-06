package com.shy.common.bo;

import com.shy.common.annotation.Desensitization;
import com.shy.common.enums.DesensitizationTypeEnum;
import javax.persistence.Transient;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

public class ChamberBo implements Serializable {
    private String noticeOrder;
    private String webSkin;
    private String shortName;
    private String note;
    private Boolean invoiceHeaderCheck;
    private Integer chamberType;
    private Integer memberTypeExist;
    private Integer showType;
    private String packageIds;
    private Boolean memberFeeChosen;
    private Boolean memberFeeYearDynamic;
    private Boolean memberFeeNaturalYearCurrentOnly;
    private Boolean independentBranch;
    /**
     * 1-小程序显示会长风采，2-小程序显示会员风采
     */
    private Byte memberTitle;
    /**
     * 小程序按钮的形状1-圆形，2-圆角方形
     */
    private Byte iconShape;
    /**
     * 小程序皮肤颜色,默认蓝色
     */
    private String wxSkin;
    private Boolean mobileVisible;
    /**
     * 通讯录籍贯展示级别  1地级市 2县级市
     */
    private Byte nativeLevel;
    /**
     * 通讯录展示籍贯的父级行政编码
     */
    private String nativeCode;
    /**
     * 允许会员每日发布供应最大次数
     */
    private Byte supplyLimit;
    /**
     * 允许会员每日发布需求最大次数
     */
    private Byte demandLimit;
    /**
     * 新会员试用期
     */
    private Byte memberProbation;
    /**
     * 头条显示类型
     */
    private String headlineShow;
    /**
     * 小程序展示的评论类型 1活动 2新闻 3相册 4供求
     */
    private String commentType;
    /**
     * 申请入圈开关
     */
    private Boolean canApplyCircle;
    /**
     * 商会自定义入会申请文档cos地址
     */
    private String applyDocUrl;
    /**
     * 小程序版权
     */
    private String minaCopyright;
    /**
     * 小程序首页欢迎图
     */
    private String welcomeImg;
    private Integer id;
    /**
     * 商会名字
     */
    private String name;
    /**
     * 商会图片
     */
    private String logo;
    private String purpose;
    /**
     * appid
     */
    @Desensitization(DesensitizationTypeEnum.BLANK)
    private String appid;
    @Desensitization(DesensitizationTypeEnum.BLANK)
    private String secret;
    private Integer allowPay;
    /**
     * 产品等级
     */
    private Integer productId;
    private Integer status;
    /**
     * 是否缴费
     */
    private Integer paid;
    /**
     * 产品实际到期时间
     */
    private Date expireTime;
    /**
     * 合同到期时间
     */
    private Date contractExpireTime;
    /**
     * 首次合同开始时间
     */
    private Date firstContractStartTime;
    /**
     * 合同附件（当前存放链接用,分隔）
     */
    private String contractAttachment;
    /**
     * 软删除
     */
    private Integer deleted;
    private Date establishTime;
    private Date createTime;
    private Date updateTime;
    /**
     * 二维码
     */
    private String wxacode;
    /**
     * 公众号的APPID
     */
    @Desensitization(DesensitizationTypeEnum.BLANK)
    private String wxsAppid;
    /**
     * 公众号的secret
     */
    @Desensitization(DesensitizationTypeEnum.BLANK)
    private String wxsSecret;
    /**
     * 公众号的secret
     */
    @Desensitization(DesensitizationTypeEnum.BLANK)
    private Boolean wxsGrant;
    /**
     * 分会id，默认为0,用于分会表没有总会信息的问题
     */
    private Integer branchId;
    /**
     * 小程序版本
     */
    private String appVersion;
    /**
     * 商会地址
     */
    private String address;
    /**
     * 短信剩余数量
     */
    private Integer smsNumber;
    private String closeSms;
    private String webDomain;
    private Long saleId;
    private Integer haveBranch;
    private String saleName;
    /**
     * 短信签名
     */
    private String smsSign;
    private String memberApplyTips;
    private Boolean openBehalfApply;
    /**
     * 自动开票
     */
    private Boolean autoInvoice;
    /**
     * 税号
     */
    private String taxId;
    /**
     * 版本是否支持海外用户 false
     */
    private Boolean supportOverseasUser;
    /**
     * 完善个人信息，头像是否必传
     */
    private Boolean avatarMust;
    /**
     * 默认地区 +86
     */
    private String defaultArea;
    /**
     * 已使用的插件数量
     */
    private Integer packageNum;
    /**
     * 个人会员数量
     */
    private Integer personalMemberNum;
    /**
     * 单位会员数量
     */
    private Integer companyMemberNum;
    /**
     * 分支机构数量
     */
    private Integer branchNum;
    /**
     * 已用存储空间大小
     */
    private Float cosFileSize;
    private Boolean cooperateStatus;
    private Boolean minaStatus;
    /**
     * 网站搬运状态
     */
    private Boolean siteTransport;
    /**
     * 备案状态
     */
    private Boolean filings;
    /**
     * 搭建状态
     */
    private Boolean buildStatus;

    public ChamberBo() {
    }

    public String getNoticeOrder() {
        return this.noticeOrder;
    }

    public String getWebSkin() {
        return this.webSkin;
    }

    public String getShortName() {
        return this.shortName;
    }

    public String getNote() {
        return this.note;
    }

    public Boolean getInvoiceHeaderCheck() {
        return this.invoiceHeaderCheck;
    }

    public Integer getChamberType() {
        return this.chamberType;
    }

    public Integer getMemberTypeExist() {
        return this.memberTypeExist;
    }

    public Integer getShowType() {
        return this.showType;
    }

    public String getPackageIds() {
        return this.packageIds;
    }

    public Boolean getMemberFeeChosen() {
        return this.memberFeeChosen;
    }

    public Boolean getMemberFeeYearDynamic() {
        return this.memberFeeYearDynamic;
    }

    public Boolean getMemberFeeNaturalYearCurrentOnly() {
        return this.memberFeeNaturalYearCurrentOnly;
    }

    public Boolean getIndependentBranch() {
        return this.independentBranch;
    }

    /**
     * 1-小程序显示会长风采，2-小程序显示会员风采
     */
    public Byte getMemberTitle() {
        return this.memberTitle;
    }

    /**
     * 小程序按钮的形状1-圆形，2-圆角方形
     */
    public Byte getIconShape() {
        return this.iconShape;
    }

    /**
     * 小程序皮肤颜色,默认蓝色
     */
    public String getWxSkin() {
        return this.wxSkin;
    }

    public Boolean getMobileVisible() {
        return this.mobileVisible;
    }

    /**
     * 通讯录籍贯展示级别  1地级市 2县级市
     */
    public Byte getNativeLevel() {
        return this.nativeLevel;
    }

    /**
     * 通讯录展示籍贯的父级行政编码
     */
    public String getNativeCode() {
        return this.nativeCode;
    }

    /**
     * 允许会员每日发布供应最大次数
     */
    public Byte getSupplyLimit() {
        return this.supplyLimit;
    }

    /**
     * 允许会员每日发布需求最大次数
     */
    public Byte getDemandLimit() {
        return this.demandLimit;
    }

    /**
     * 新会员试用期
     */
    public Byte getMemberProbation() {
        return this.memberProbation;
    }

    /**
     * 头条显示类型
     */
    public String getHeadlineShow() {
        return this.headlineShow;
    }

    /**
     * 小程序展示的评论类型 1活动 2新闻 3相册 4供求
     */
    public String getCommentType() {
        return this.commentType;
    }

    /**
     * 申请入圈开关
     */
    public Boolean getCanApplyCircle() {
        return this.canApplyCircle;
    }

    /**
     * 商会自定义入会申请文档cos地址
     */
    public String getApplyDocUrl() {
        return this.applyDocUrl;
    }

    /**
     * 小程序版权
     */
    public String getMinaCopyright() {
        return this.minaCopyright;
    }

    /**
     * 小程序首页欢迎图
     */
    public String getWelcomeImg() {
        return this.welcomeImg;
    }

    public Integer getId() {
        return this.id;
    }

    /**
     * 商会名字
     */
    public String getName() {
        return this.name;
    }

    /**
     * 商会图片
     */
    public String getLogo() {
        return this.logo;
    }

    public String getPurpose() {
        return this.purpose;
    }

    /**
     * appid
     */
    public String getAppid() {
        return this.appid;
    }

    public String getSecret() {
        return this.secret;
    }

    public Integer getAllowPay() {
        return this.allowPay;
    }

    /**
     * 产品等级
     */
    public Integer getProductId() {
        return this.productId;
    }

    public Integer getStatus() {
        return this.status;
    }

    /**
     * 是否缴费
     */
    public Integer getPaid() {
        return this.paid;
    }

    /**
     * 产品实际到期时间
     */
    public Date getExpireTime() {
        return this.expireTime;
    }

    /**
     * 合同到期时间
     */
    public Date getContractExpireTime() {
        return this.contractExpireTime;
    }

    /**
     * 首次合同开始时间
     */
    public Date getFirstContractStartTime() {
        return this.firstContractStartTime;
    }

    /**
     * 合同附件（当前存放链接用,分隔）
     */
    public String getContractAttachment() {
        return this.contractAttachment;
    }

    /**
     * 软删除
     */
    public Integer getDeleted() {
        return this.deleted;
    }

    public Date getEstablishTime() {
        return this.establishTime;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 二维码
     */
    public String getWxacode() {
        return this.wxacode;
    }

    /**
     * 公众号的APPID
     */
    public String getWxsAppid() {
        return this.wxsAppid;
    }

    /**
     * 公众号的secret
     */
    public String getWxsSecret() {
        return this.wxsSecret;
    }

    /**
     * 公众号的secret
     */
    public Boolean getWxsGrant() {
        return this.wxsGrant;
    }

    /**
     * 分会id，默认为0,用于分会表没有总会信息的问题
     */
    public Integer getBranchId() {
        return this.branchId;
    }

    /**
     * 小程序版本
     */
    public String getAppVersion() {
        return this.appVersion;
    }

    /**
     * 商会地址
     */
    public String getAddress() {
        return this.address;
    }

    /**
     * 短信剩余数量
     */
    public Integer getSmsNumber() {
        return this.smsNumber;
    }

    public String getCloseSms() {
        return this.closeSms;
    }

    public String getWebDomain() {
        return this.webDomain;
    }

    public Long getSaleId() {
        return this.saleId;
    }

    public Integer getHaveBranch() {
        return this.haveBranch;
    }

    public String getSaleName() {
        return this.saleName;
    }

    /**
     * 短信签名
     */
    public String getSmsSign() {
        return this.smsSign;
    }

    public String getMemberApplyTips() {
        return this.memberApplyTips;
    }

    public Boolean getOpenBehalfApply() {
        return this.openBehalfApply;
    }

    /**
     * 自动开票
     */
    public Boolean getAutoInvoice() {
        return this.autoInvoice;
    }

    /**
     * 税号
     */
    public String getTaxId() {
        return this.taxId;
    }

    /**
     * 版本是否支持海外用户 false
     */
    public Boolean getSupportOverseasUser() {
        return this.supportOverseasUser;
    }

    /**
     * 完善个人信息，头像是否必传
     */
    public Boolean getAvatarMust() {
        return this.avatarMust;
    }

    /**
     * 默认地区 +86
     */
    public String getDefaultArea() {
        return this.defaultArea;
    }

    /**
     * 已使用的插件数量
     */
    public Integer getPackageNum() {
        return this.packageNum;
    }

    /**
     * 个人会员数量
     */
    public Integer getPersonalMemberNum() {
        return this.personalMemberNum;
    }

    /**
     * 单位会员数量
     */
    public Integer getCompanyMemberNum() {
        return this.companyMemberNum;
    }

    /**
     * 分支机构数量
     */
    public Integer getBranchNum() {
        return this.branchNum;
    }

    /**
     * 已用存储空间大小
     */
    public Float getCosFileSize() {
        return this.cosFileSize;
    }

    public Boolean getCooperateStatus() {
        return this.cooperateStatus;
    }

    public Boolean getMinaStatus() {
        return this.minaStatus;
    }

    /**
     * 网站搬运状态
     */
    public Boolean getSiteTransport() {
        return this.siteTransport;
    }

    /**
     * 备案状态
     */
    public Boolean getFilings() {
        return this.filings;
    }

    /**
     * 搭建状态
     */
    public Boolean getBuildStatus() {
        return this.buildStatus;
    }

    public void setNoticeOrder(final String noticeOrder) {
        this.noticeOrder = noticeOrder;
    }

    public void setWebSkin(final String webSkin) {
        this.webSkin = webSkin;
    }

    public void setShortName(final String shortName) {
        this.shortName = shortName;
    }

    public void setNote(final String note) {
        this.note = note;
    }

    public void setInvoiceHeaderCheck(final Boolean invoiceHeaderCheck) {
        this.invoiceHeaderCheck = invoiceHeaderCheck;
    }

    public void setChamberType(final Integer chamberType) {
        this.chamberType = chamberType;
    }

    public void setMemberTypeExist(final Integer memberTypeExist) {
        this.memberTypeExist = memberTypeExist;
    }

    public void setShowType(final Integer showType) {
        this.showType = showType;
    }

    public void setPackageIds(final String packageIds) {
        this.packageIds = packageIds;
    }

    public void setMemberFeeChosen(final Boolean memberFeeChosen) {
        this.memberFeeChosen = memberFeeChosen;
    }

    public void setMemberFeeYearDynamic(final Boolean memberFeeYearDynamic) {
        this.memberFeeYearDynamic = memberFeeYearDynamic;
    }

    public void setMemberFeeNaturalYearCurrentOnly(final Boolean memberFeeNaturalYearCurrentOnly) {
        this.memberFeeNaturalYearCurrentOnly = memberFeeNaturalYearCurrentOnly;
    }

    public void setIndependentBranch(final Boolean independentBranch) {
        this.independentBranch = independentBranch;
    }

    /**
     * 1-小程序显示会长风采，2-小程序显示会员风采
     */
    public void setMemberTitle(final Byte memberTitle) {
        this.memberTitle = memberTitle;
    }

    /**
     * 小程序按钮的形状1-圆形，2-圆角方形
     */
    public void setIconShape(final Byte iconShape) {
        this.iconShape = iconShape;
    }

    /**
     * 小程序皮肤颜色,默认蓝色
     */
    public void setWxSkin(final String wxSkin) {
        this.wxSkin = wxSkin;
    }

    public void setMobileVisible(final Boolean mobileVisible) {
        this.mobileVisible = mobileVisible;
    }

    /**
     * 通讯录籍贯展示级别  1地级市 2县级市
     */
    public void setNativeLevel(final Byte nativeLevel) {
        this.nativeLevel = nativeLevel;
    }

    /**
     * 通讯录展示籍贯的父级行政编码
     */
    public void setNativeCode(final String nativeCode) {
        this.nativeCode = nativeCode;
    }

    /**
     * 允许会员每日发布供应最大次数
     */
    public void setSupplyLimit(final Byte supplyLimit) {
        this.supplyLimit = supplyLimit;
    }

    /**
     * 允许会员每日发布需求最大次数
     */
    public void setDemandLimit(final Byte demandLimit) {
        this.demandLimit = demandLimit;
    }

    /**
     * 新会员试用期
     */
    public void setMemberProbation(final Byte memberProbation) {
        this.memberProbation = memberProbation;
    }

    /**
     * 头条显示类型
     */
    public void setHeadlineShow(final String headlineShow) {
        this.headlineShow = headlineShow;
    }

    /**
     * 小程序展示的评论类型 1活动 2新闻 3相册 4供求
     */
    public void setCommentType(final String commentType) {
        this.commentType = commentType;
    }

    /**
     * 申请入圈开关
     */
    public void setCanApplyCircle(final Boolean canApplyCircle) {
        this.canApplyCircle = canApplyCircle;
    }

    /**
     * 商会自定义入会申请文档cos地址
     */
    public void setApplyDocUrl(final String applyDocUrl) {
        this.applyDocUrl = applyDocUrl;
    }

    /**
     * 小程序版权
     */
    public void setMinaCopyright(final String minaCopyright) {
        this.minaCopyright = minaCopyright;
    }

    /**
     * 小程序首页欢迎图
     */
    public void setWelcomeImg(final String welcomeImg) {
        this.welcomeImg = welcomeImg;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 商会名字
     */
    public void setName(final String name) {
        this.name = name;
    }

    /**
     * 商会图片
     */
    public void setLogo(final String logo) {
        this.logo = logo;
    }

    public void setPurpose(final String purpose) {
        this.purpose = purpose;
    }

    /**
     * appid
     */
    public void setAppid(final String appid) {
        this.appid = appid;
    }

    public void setSecret(final String secret) {
        this.secret = secret;
    }

    public void setAllowPay(final Integer allowPay) {
        this.allowPay = allowPay;
    }

    /**
     * 产品等级
     */
    public void setProductId(final Integer productId) {
        this.productId = productId;
    }

    public void setStatus(final Integer status) {
        this.status = status;
    }

    /**
     * 是否缴费
     */
    public void setPaid(final Integer paid) {
        this.paid = paid;
    }

    /**
     * 产品实际到期时间
     */
    public void setExpireTime(final Date expireTime) {
        this.expireTime = expireTime;
    }

    /**
     * 合同到期时间
     */
    public void setContractExpireTime(final Date contractExpireTime) {
        this.contractExpireTime = contractExpireTime;
    }

    /**
     * 首次合同开始时间
     */
    public void setFirstContractStartTime(final Date firstContractStartTime) {
        this.firstContractStartTime = firstContractStartTime;
    }

    /**
     * 合同附件（当前存放链接用,分隔）
     */
    public void setContractAttachment(final String contractAttachment) {
        this.contractAttachment = contractAttachment;
    }

    /**
     * 软删除
     */
    public void setDeleted(final Integer deleted) {
        this.deleted = deleted;
    }

    public void setEstablishTime(final Date establishTime) {
        this.establishTime = establishTime;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 二维码
     */
    public void setWxacode(final String wxacode) {
        this.wxacode = wxacode;
    }

    /**
     * 公众号的APPID
     */
    public void setWxsAppid(final String wxsAppid) {
        this.wxsAppid = wxsAppid;
    }

    /**
     * 公众号的secret
     */
    public void setWxsSecret(final String wxsSecret) {
        this.wxsSecret = wxsSecret;
    }

    /**
     * 公众号的secret
     */
    public void setWxsGrant(final Boolean wxsGrant) {
        this.wxsGrant = wxsGrant;
    }

    /**
     * 分会id，默认为0,用于分会表没有总会信息的问题
     */
    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    /**
     * 小程序版本
     */
    public void setAppVersion(final String appVersion) {
        this.appVersion = appVersion;
    }

    /**
     * 商会地址
     */
    public void setAddress(final String address) {
        this.address = address;
    }

    /**
     * 短信剩余数量
     */
    public void setSmsNumber(final Integer smsNumber) {
        this.smsNumber = smsNumber;
    }

    public void setCloseSms(final String closeSms) {
        this.closeSms = closeSms;
    }

    public void setWebDomain(final String webDomain) {
        this.webDomain = webDomain;
    }

    public void setSaleId(final Long saleId) {
        this.saleId = saleId;
    }

    public void setHaveBranch(final Integer haveBranch) {
        this.haveBranch = haveBranch;
    }

    public void setSaleName(final String saleName) {
        this.saleName = saleName;
    }

    /**
     * 短信签名
     */
    public void setSmsSign(final String smsSign) {
        this.smsSign = smsSign;
    }

    public void setMemberApplyTips(final String memberApplyTips) {
        this.memberApplyTips = memberApplyTips;
    }

    public void setOpenBehalfApply(final Boolean openBehalfApply) {
        this.openBehalfApply = openBehalfApply;
    }

    /**
     * 自动开票
     */
    public void setAutoInvoice(final Boolean autoInvoice) {
        this.autoInvoice = autoInvoice;
    }

    /**
     * 税号
     */
    public void setTaxId(final String taxId) {
        this.taxId = taxId;
    }

    /**
     * 版本是否支持海外用户 false
     */
    public void setSupportOverseasUser(final Boolean supportOverseasUser) {
        this.supportOverseasUser = supportOverseasUser;
    }

    /**
     * 完善个人信息，头像是否必传
     */
    public void setAvatarMust(final Boolean avatarMust) {
        this.avatarMust = avatarMust;
    }

    /**
     * 默认地区 +86
     */
    public void setDefaultArea(final String defaultArea) {
        this.defaultArea = defaultArea;
    }

    /**
     * 已使用的插件数量
     */
    public void setPackageNum(final Integer packageNum) {
        this.packageNum = packageNum;
    }

    /**
     * 个人会员数量
     */
    public void setPersonalMemberNum(final Integer personalMemberNum) {
        this.personalMemberNum = personalMemberNum;
    }

    /**
     * 单位会员数量
     */
    public void setCompanyMemberNum(final Integer companyMemberNum) {
        this.companyMemberNum = companyMemberNum;
    }

    /**
     * 分支机构数量
     */
    public void setBranchNum(final Integer branchNum) {
        this.branchNum = branchNum;
    }

    /**
     * 已用存储空间大小
     */
    public void setCosFileSize(final Float cosFileSize) {
        this.cosFileSize = cosFileSize;
    }

    public void setCooperateStatus(final Boolean cooperateStatus) {
        this.cooperateStatus = cooperateStatus;
    }

    public void setMinaStatus(final Boolean minaStatus) {
        this.minaStatus = minaStatus;
    }

    /**
     * 网站搬运状态
     */
    public void setSiteTransport(final Boolean siteTransport) {
        this.siteTransport = siteTransport;
    }

    /**
     * 备案状态
     */
    public void setFilings(final Boolean filings) {
        this.filings = filings;
    }

    /**
     * 搭建状态
     */
    public void setBuildStatus(final Boolean buildStatus) {
        this.buildStatus = buildStatus;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ChamberBo)) return false;
        final ChamberBo other = (ChamberBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$invoiceHeaderCheck = this.getInvoiceHeaderCheck();
        final Object other$invoiceHeaderCheck = other.getInvoiceHeaderCheck();
        if (this$invoiceHeaderCheck == null ? other$invoiceHeaderCheck != null : !this$invoiceHeaderCheck.equals(other$invoiceHeaderCheck)) return false;
        final Object this$chamberType = this.getChamberType();
        final Object other$chamberType = other.getChamberType();
        if (this$chamberType == null ? other$chamberType != null : !this$chamberType.equals(other$chamberType)) return false;
        final Object this$memberTypeExist = this.getMemberTypeExist();
        final Object other$memberTypeExist = other.getMemberTypeExist();
        if (this$memberTypeExist == null ? other$memberTypeExist != null : !this$memberTypeExist.equals(other$memberTypeExist)) return false;
        final Object this$showType = this.getShowType();
        final Object other$showType = other.getShowType();
        if (this$showType == null ? other$showType != null : !this$showType.equals(other$showType)) return false;
        final Object this$memberFeeChosen = this.getMemberFeeChosen();
        final Object other$memberFeeChosen = other.getMemberFeeChosen();
        if (this$memberFeeChosen == null ? other$memberFeeChosen != null : !this$memberFeeChosen.equals(other$memberFeeChosen)) return false;
        final Object this$memberFeeYearDynamic = this.getMemberFeeYearDynamic();
        final Object other$memberFeeYearDynamic = other.getMemberFeeYearDynamic();
        if (this$memberFeeYearDynamic == null ? other$memberFeeYearDynamic != null : !this$memberFeeYearDynamic.equals(other$memberFeeYearDynamic)) return false;
        final Object this$memberFeeNaturalYearCurrentOnly = this.getMemberFeeNaturalYearCurrentOnly();
        final Object other$memberFeeNaturalYearCurrentOnly = other.getMemberFeeNaturalYearCurrentOnly();
        if (this$memberFeeNaturalYearCurrentOnly == null ? other$memberFeeNaturalYearCurrentOnly != null : !this$memberFeeNaturalYearCurrentOnly.equals(other$memberFeeNaturalYearCurrentOnly)) return false;
        final Object this$independentBranch = this.getIndependentBranch();
        final Object other$independentBranch = other.getIndependentBranch();
        if (this$independentBranch == null ? other$independentBranch != null : !this$independentBranch.equals(other$independentBranch)) return false;
        final Object this$memberTitle = this.getMemberTitle();
        final Object other$memberTitle = other.getMemberTitle();
        if (this$memberTitle == null ? other$memberTitle != null : !this$memberTitle.equals(other$memberTitle)) return false;
        final Object this$iconShape = this.getIconShape();
        final Object other$iconShape = other.getIconShape();
        if (this$iconShape == null ? other$iconShape != null : !this$iconShape.equals(other$iconShape)) return false;
        final Object this$mobileVisible = this.getMobileVisible();
        final Object other$mobileVisible = other.getMobileVisible();
        if (this$mobileVisible == null ? other$mobileVisible != null : !this$mobileVisible.equals(other$mobileVisible)) return false;
        final Object this$nativeLevel = this.getNativeLevel();
        final Object other$nativeLevel = other.getNativeLevel();
        if (this$nativeLevel == null ? other$nativeLevel != null : !this$nativeLevel.equals(other$nativeLevel)) return false;
        final Object this$supplyLimit = this.getSupplyLimit();
        final Object other$supplyLimit = other.getSupplyLimit();
        if (this$supplyLimit == null ? other$supplyLimit != null : !this$supplyLimit.equals(other$supplyLimit)) return false;
        final Object this$demandLimit = this.getDemandLimit();
        final Object other$demandLimit = other.getDemandLimit();
        if (this$demandLimit == null ? other$demandLimit != null : !this$demandLimit.equals(other$demandLimit)) return false;
        final Object this$memberProbation = this.getMemberProbation();
        final Object other$memberProbation = other.getMemberProbation();
        if (this$memberProbation == null ? other$memberProbation != null : !this$memberProbation.equals(other$memberProbation)) return false;
        final Object this$canApplyCircle = this.getCanApplyCircle();
        final Object other$canApplyCircle = other.getCanApplyCircle();
        if (this$canApplyCircle == null ? other$canApplyCircle != null : !this$canApplyCircle.equals(other$canApplyCircle)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$allowPay = this.getAllowPay();
        final Object other$allowPay = other.getAllowPay();
        if (this$allowPay == null ? other$allowPay != null : !this$allowPay.equals(other$allowPay)) return false;
        final Object this$productId = this.getProductId();
        final Object other$productId = other.getProductId();
        if (this$productId == null ? other$productId != null : !this$productId.equals(other$productId)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$paid = this.getPaid();
        final Object other$paid = other.getPaid();
        if (this$paid == null ? other$paid != null : !this$paid.equals(other$paid)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$wxsGrant = this.getWxsGrant();
        final Object other$wxsGrant = other.getWxsGrant();
        if (this$wxsGrant == null ? other$wxsGrant != null : !this$wxsGrant.equals(other$wxsGrant)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$smsNumber = this.getSmsNumber();
        final Object other$smsNumber = other.getSmsNumber();
        if (this$smsNumber == null ? other$smsNumber != null : !this$smsNumber.equals(other$smsNumber)) return false;
        final Object this$saleId = this.getSaleId();
        final Object other$saleId = other.getSaleId();
        if (this$saleId == null ? other$saleId != null : !this$saleId.equals(other$saleId)) return false;
        final Object this$haveBranch = this.getHaveBranch();
        final Object other$haveBranch = other.getHaveBranch();
        if (this$haveBranch == null ? other$haveBranch != null : !this$haveBranch.equals(other$haveBranch)) return false;
        final Object this$openBehalfApply = this.getOpenBehalfApply();
        final Object other$openBehalfApply = other.getOpenBehalfApply();
        if (this$openBehalfApply == null ? other$openBehalfApply != null : !this$openBehalfApply.equals(other$openBehalfApply)) return false;
        final Object this$autoInvoice = this.getAutoInvoice();
        final Object other$autoInvoice = other.getAutoInvoice();
        if (this$autoInvoice == null ? other$autoInvoice != null : !this$autoInvoice.equals(other$autoInvoice)) return false;
        final Object this$supportOverseasUser = this.getSupportOverseasUser();
        final Object other$supportOverseasUser = other.getSupportOverseasUser();
        if (this$supportOverseasUser == null ? other$supportOverseasUser != null : !this$supportOverseasUser.equals(other$supportOverseasUser)) return false;
        final Object this$avatarMust = this.getAvatarMust();
        final Object other$avatarMust = other.getAvatarMust();
        if (this$avatarMust == null ? other$avatarMust != null : !this$avatarMust.equals(other$avatarMust)) return false;
        final Object this$packageNum = this.getPackageNum();
        final Object other$packageNum = other.getPackageNum();
        if (this$packageNum == null ? other$packageNum != null : !this$packageNum.equals(other$packageNum)) return false;
        final Object this$personalMemberNum = this.getPersonalMemberNum();
        final Object other$personalMemberNum = other.getPersonalMemberNum();
        if (this$personalMemberNum == null ? other$personalMemberNum != null : !this$personalMemberNum.equals(other$personalMemberNum)) return false;
        final Object this$companyMemberNum = this.getCompanyMemberNum();
        final Object other$companyMemberNum = other.getCompanyMemberNum();
        if (this$companyMemberNum == null ? other$companyMemberNum != null : !this$companyMemberNum.equals(other$companyMemberNum)) return false;
        final Object this$branchNum = this.getBranchNum();
        final Object other$branchNum = other.getBranchNum();
        if (this$branchNum == null ? other$branchNum != null : !this$branchNum.equals(other$branchNum)) return false;
        final Object this$cosFileSize = this.getCosFileSize();
        final Object other$cosFileSize = other.getCosFileSize();
        if (this$cosFileSize == null ? other$cosFileSize != null : !this$cosFileSize.equals(other$cosFileSize)) return false;
        final Object this$cooperateStatus = this.getCooperateStatus();
        final Object other$cooperateStatus = other.getCooperateStatus();
        if (this$cooperateStatus == null ? other$cooperateStatus != null : !this$cooperateStatus.equals(other$cooperateStatus)) return false;
        final Object this$minaStatus = this.getMinaStatus();
        final Object other$minaStatus = other.getMinaStatus();
        if (this$minaStatus == null ? other$minaStatus != null : !this$minaStatus.equals(other$minaStatus)) return false;
        final Object this$siteTransport = this.getSiteTransport();
        final Object other$siteTransport = other.getSiteTransport();
        if (this$siteTransport == null ? other$siteTransport != null : !this$siteTransport.equals(other$siteTransport)) return false;
        final Object this$filings = this.getFilings();
        final Object other$filings = other.getFilings();
        if (this$filings == null ? other$filings != null : !this$filings.equals(other$filings)) return false;
        final Object this$buildStatus = this.getBuildStatus();
        final Object other$buildStatus = other.getBuildStatus();
        if (this$buildStatus == null ? other$buildStatus != null : !this$buildStatus.equals(other$buildStatus)) return false;
        final Object this$noticeOrder = this.getNoticeOrder();
        final Object other$noticeOrder = other.getNoticeOrder();
        if (this$noticeOrder == null ? other$noticeOrder != null : !this$noticeOrder.equals(other$noticeOrder)) return false;
        final Object this$webSkin = this.getWebSkin();
        final Object other$webSkin = other.getWebSkin();
        if (this$webSkin == null ? other$webSkin != null : !this$webSkin.equals(other$webSkin)) return false;
        final Object this$shortName = this.getShortName();
        final Object other$shortName = other.getShortName();
        if (this$shortName == null ? other$shortName != null : !this$shortName.equals(other$shortName)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$packageIds = this.getPackageIds();
        final Object other$packageIds = other.getPackageIds();
        if (this$packageIds == null ? other$packageIds != null : !this$packageIds.equals(other$packageIds)) return false;
        final Object this$wxSkin = this.getWxSkin();
        final Object other$wxSkin = other.getWxSkin();
        if (this$wxSkin == null ? other$wxSkin != null : !this$wxSkin.equals(other$wxSkin)) return false;
        final Object this$nativeCode = this.getNativeCode();
        final Object other$nativeCode = other.getNativeCode();
        if (this$nativeCode == null ? other$nativeCode != null : !this$nativeCode.equals(other$nativeCode)) return false;
        final Object this$headlineShow = this.getHeadlineShow();
        final Object other$headlineShow = other.getHeadlineShow();
        if (this$headlineShow == null ? other$headlineShow != null : !this$headlineShow.equals(other$headlineShow)) return false;
        final Object this$commentType = this.getCommentType();
        final Object other$commentType = other.getCommentType();
        if (this$commentType == null ? other$commentType != null : !this$commentType.equals(other$commentType)) return false;
        final Object this$applyDocUrl = this.getApplyDocUrl();
        final Object other$applyDocUrl = other.getApplyDocUrl();
        if (this$applyDocUrl == null ? other$applyDocUrl != null : !this$applyDocUrl.equals(other$applyDocUrl)) return false;
        final Object this$minaCopyright = this.getMinaCopyright();
        final Object other$minaCopyright = other.getMinaCopyright();
        if (this$minaCopyright == null ? other$minaCopyright != null : !this$minaCopyright.equals(other$minaCopyright)) return false;
        final Object this$welcomeImg = this.getWelcomeImg();
        final Object other$welcomeImg = other.getWelcomeImg();
        if (this$welcomeImg == null ? other$welcomeImg != null : !this$welcomeImg.equals(other$welcomeImg)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        final Object this$logo = this.getLogo();
        final Object other$logo = other.getLogo();
        if (this$logo == null ? other$logo != null : !this$logo.equals(other$logo)) return false;
        final Object this$purpose = this.getPurpose();
        final Object other$purpose = other.getPurpose();
        if (this$purpose == null ? other$purpose != null : !this$purpose.equals(other$purpose)) return false;
        final Object this$appid = this.getAppid();
        final Object other$appid = other.getAppid();
        if (this$appid == null ? other$appid != null : !this$appid.equals(other$appid)) return false;
        final Object this$secret = this.getSecret();
        final Object other$secret = other.getSecret();
        if (this$secret == null ? other$secret != null : !this$secret.equals(other$secret)) return false;
        final Object this$expireTime = this.getExpireTime();
        final Object other$expireTime = other.getExpireTime();
        if (this$expireTime == null ? other$expireTime != null : !this$expireTime.equals(other$expireTime)) return false;
        final Object this$contractExpireTime = this.getContractExpireTime();
        final Object other$contractExpireTime = other.getContractExpireTime();
        if (this$contractExpireTime == null ? other$contractExpireTime != null : !this$contractExpireTime.equals(other$contractExpireTime)) return false;
        final Object this$firstContractStartTime = this.getFirstContractStartTime();
        final Object other$firstContractStartTime = other.getFirstContractStartTime();
        if (this$firstContractStartTime == null ? other$firstContractStartTime != null : !this$firstContractStartTime.equals(other$firstContractStartTime)) return false;
        final Object this$contractAttachment = this.getContractAttachment();
        final Object other$contractAttachment = other.getContractAttachment();
        if (this$contractAttachment == null ? other$contractAttachment != null : !this$contractAttachment.equals(other$contractAttachment)) return false;
        final Object this$establishTime = this.getEstablishTime();
        final Object other$establishTime = other.getEstablishTime();
        if (this$establishTime == null ? other$establishTime != null : !this$establishTime.equals(other$establishTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$wxacode = this.getWxacode();
        final Object other$wxacode = other.getWxacode();
        if (this$wxacode == null ? other$wxacode != null : !this$wxacode.equals(other$wxacode)) return false;
        final Object this$wxsAppid = this.getWxsAppid();
        final Object other$wxsAppid = other.getWxsAppid();
        if (this$wxsAppid == null ? other$wxsAppid != null : !this$wxsAppid.equals(other$wxsAppid)) return false;
        final Object this$wxsSecret = this.getWxsSecret();
        final Object other$wxsSecret = other.getWxsSecret();
        if (this$wxsSecret == null ? other$wxsSecret != null : !this$wxsSecret.equals(other$wxsSecret)) return false;
        final Object this$appVersion = this.getAppVersion();
        final Object other$appVersion = other.getAppVersion();
        if (this$appVersion == null ? other$appVersion != null : !this$appVersion.equals(other$appVersion)) return false;
        final Object this$address = this.getAddress();
        final Object other$address = other.getAddress();
        if (this$address == null ? other$address != null : !this$address.equals(other$address)) return false;
        final Object this$closeSms = this.getCloseSms();
        final Object other$closeSms = other.getCloseSms();
        if (this$closeSms == null ? other$closeSms != null : !this$closeSms.equals(other$closeSms)) return false;
        final Object this$webDomain = this.getWebDomain();
        final Object other$webDomain = other.getWebDomain();
        if (this$webDomain == null ? other$webDomain != null : !this$webDomain.equals(other$webDomain)) return false;
        final Object this$saleName = this.getSaleName();
        final Object other$saleName = other.getSaleName();
        if (this$saleName == null ? other$saleName != null : !this$saleName.equals(other$saleName)) return false;
        final Object this$smsSign = this.getSmsSign();
        final Object other$smsSign = other.getSmsSign();
        if (this$smsSign == null ? other$smsSign != null : !this$smsSign.equals(other$smsSign)) return false;
        final Object this$memberApplyTips = this.getMemberApplyTips();
        final Object other$memberApplyTips = other.getMemberApplyTips();
        if (this$memberApplyTips == null ? other$memberApplyTips != null : !this$memberApplyTips.equals(other$memberApplyTips)) return false;
        final Object this$taxId = this.getTaxId();
        final Object other$taxId = other.getTaxId();
        if (this$taxId == null ? other$taxId != null : !this$taxId.equals(other$taxId)) return false;
        final Object this$defaultArea = this.getDefaultArea();
        final Object other$defaultArea = other.getDefaultArea();
        if (this$defaultArea == null ? other$defaultArea != null : !this$defaultArea.equals(other$defaultArea)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ChamberBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $invoiceHeaderCheck = this.getInvoiceHeaderCheck();
        result = result * PRIME + ($invoiceHeaderCheck == null ? 43 : $invoiceHeaderCheck.hashCode());
        final Object $chamberType = this.getChamberType();
        result = result * PRIME + ($chamberType == null ? 43 : $chamberType.hashCode());
        final Object $memberTypeExist = this.getMemberTypeExist();
        result = result * PRIME + ($memberTypeExist == null ? 43 : $memberTypeExist.hashCode());
        final Object $showType = this.getShowType();
        result = result * PRIME + ($showType == null ? 43 : $showType.hashCode());
        final Object $memberFeeChosen = this.getMemberFeeChosen();
        result = result * PRIME + ($memberFeeChosen == null ? 43 : $memberFeeChosen.hashCode());
        final Object $memberFeeYearDynamic = this.getMemberFeeYearDynamic();
        result = result * PRIME + ($memberFeeYearDynamic == null ? 43 : $memberFeeYearDynamic.hashCode());
        final Object $memberFeeNaturalYearCurrentOnly = this.getMemberFeeNaturalYearCurrentOnly();
        result = result * PRIME + ($memberFeeNaturalYearCurrentOnly == null ? 43 : $memberFeeNaturalYearCurrentOnly.hashCode());
        final Object $independentBranch = this.getIndependentBranch();
        result = result * PRIME + ($independentBranch == null ? 43 : $independentBranch.hashCode());
        final Object $memberTitle = this.getMemberTitle();
        result = result * PRIME + ($memberTitle == null ? 43 : $memberTitle.hashCode());
        final Object $iconShape = this.getIconShape();
        result = result * PRIME + ($iconShape == null ? 43 : $iconShape.hashCode());
        final Object $mobileVisible = this.getMobileVisible();
        result = result * PRIME + ($mobileVisible == null ? 43 : $mobileVisible.hashCode());
        final Object $nativeLevel = this.getNativeLevel();
        result = result * PRIME + ($nativeLevel == null ? 43 : $nativeLevel.hashCode());
        final Object $supplyLimit = this.getSupplyLimit();
        result = result * PRIME + ($supplyLimit == null ? 43 : $supplyLimit.hashCode());
        final Object $demandLimit = this.getDemandLimit();
        result = result * PRIME + ($demandLimit == null ? 43 : $demandLimit.hashCode());
        final Object $memberProbation = this.getMemberProbation();
        result = result * PRIME + ($memberProbation == null ? 43 : $memberProbation.hashCode());
        final Object $canApplyCircle = this.getCanApplyCircle();
        result = result * PRIME + ($canApplyCircle == null ? 43 : $canApplyCircle.hashCode());
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $allowPay = this.getAllowPay();
        result = result * PRIME + ($allowPay == null ? 43 : $allowPay.hashCode());
        final Object $productId = this.getProductId();
        result = result * PRIME + ($productId == null ? 43 : $productId.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $paid = this.getPaid();
        result = result * PRIME + ($paid == null ? 43 : $paid.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $wxsGrant = this.getWxsGrant();
        result = result * PRIME + ($wxsGrant == null ? 43 : $wxsGrant.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $smsNumber = this.getSmsNumber();
        result = result * PRIME + ($smsNumber == null ? 43 : $smsNumber.hashCode());
        final Object $saleId = this.getSaleId();
        result = result * PRIME + ($saleId == null ? 43 : $saleId.hashCode());
        final Object $haveBranch = this.getHaveBranch();
        result = result * PRIME + ($haveBranch == null ? 43 : $haveBranch.hashCode());
        final Object $openBehalfApply = this.getOpenBehalfApply();
        result = result * PRIME + ($openBehalfApply == null ? 43 : $openBehalfApply.hashCode());
        final Object $autoInvoice = this.getAutoInvoice();
        result = result * PRIME + ($autoInvoice == null ? 43 : $autoInvoice.hashCode());
        final Object $supportOverseasUser = this.getSupportOverseasUser();
        result = result * PRIME + ($supportOverseasUser == null ? 43 : $supportOverseasUser.hashCode());
        final Object $avatarMust = this.getAvatarMust();
        result = result * PRIME + ($avatarMust == null ? 43 : $avatarMust.hashCode());
        final Object $packageNum = this.getPackageNum();
        result = result * PRIME + ($packageNum == null ? 43 : $packageNum.hashCode());
        final Object $personalMemberNum = this.getPersonalMemberNum();
        result = result * PRIME + ($personalMemberNum == null ? 43 : $personalMemberNum.hashCode());
        final Object $companyMemberNum = this.getCompanyMemberNum();
        result = result * PRIME + ($companyMemberNum == null ? 43 : $companyMemberNum.hashCode());
        final Object $branchNum = this.getBranchNum();
        result = result * PRIME + ($branchNum == null ? 43 : $branchNum.hashCode());
        final Object $cosFileSize = this.getCosFileSize();
        result = result * PRIME + ($cosFileSize == null ? 43 : $cosFileSize.hashCode());
        final Object $cooperateStatus = this.getCooperateStatus();
        result = result * PRIME + ($cooperateStatus == null ? 43 : $cooperateStatus.hashCode());
        final Object $minaStatus = this.getMinaStatus();
        result = result * PRIME + ($minaStatus == null ? 43 : $minaStatus.hashCode());
        final Object $siteTransport = this.getSiteTransport();
        result = result * PRIME + ($siteTransport == null ? 43 : $siteTransport.hashCode());
        final Object $filings = this.getFilings();
        result = result * PRIME + ($filings == null ? 43 : $filings.hashCode());
        final Object $buildStatus = this.getBuildStatus();
        result = result * PRIME + ($buildStatus == null ? 43 : $buildStatus.hashCode());
        final Object $noticeOrder = this.getNoticeOrder();
        result = result * PRIME + ($noticeOrder == null ? 43 : $noticeOrder.hashCode());
        final Object $webSkin = this.getWebSkin();
        result = result * PRIME + ($webSkin == null ? 43 : $webSkin.hashCode());
        final Object $shortName = this.getShortName();
        result = result * PRIME + ($shortName == null ? 43 : $shortName.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $packageIds = this.getPackageIds();
        result = result * PRIME + ($packageIds == null ? 43 : $packageIds.hashCode());
        final Object $wxSkin = this.getWxSkin();
        result = result * PRIME + ($wxSkin == null ? 43 : $wxSkin.hashCode());
        final Object $nativeCode = this.getNativeCode();
        result = result * PRIME + ($nativeCode == null ? 43 : $nativeCode.hashCode());
        final Object $headlineShow = this.getHeadlineShow();
        result = result * PRIME + ($headlineShow == null ? 43 : $headlineShow.hashCode());
        final Object $commentType = this.getCommentType();
        result = result * PRIME + ($commentType == null ? 43 : $commentType.hashCode());
        final Object $applyDocUrl = this.getApplyDocUrl();
        result = result * PRIME + ($applyDocUrl == null ? 43 : $applyDocUrl.hashCode());
        final Object $minaCopyright = this.getMinaCopyright();
        result = result * PRIME + ($minaCopyright == null ? 43 : $minaCopyright.hashCode());
        final Object $welcomeImg = this.getWelcomeImg();
        result = result * PRIME + ($welcomeImg == null ? 43 : $welcomeImg.hashCode());
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        final Object $logo = this.getLogo();
        result = result * PRIME + ($logo == null ? 43 : $logo.hashCode());
        final Object $purpose = this.getPurpose();
        result = result * PRIME + ($purpose == null ? 43 : $purpose.hashCode());
        final Object $appid = this.getAppid();
        result = result * PRIME + ($appid == null ? 43 : $appid.hashCode());
        final Object $secret = this.getSecret();
        result = result * PRIME + ($secret == null ? 43 : $secret.hashCode());
        final Object $expireTime = this.getExpireTime();
        result = result * PRIME + ($expireTime == null ? 43 : $expireTime.hashCode());
        final Object $contractExpireTime = this.getContractExpireTime();
        result = result * PRIME + ($contractExpireTime == null ? 43 : $contractExpireTime.hashCode());
        final Object $firstContractStartTime = this.getFirstContractStartTime();
        result = result * PRIME + ($firstContractStartTime == null ? 43 : $firstContractStartTime.hashCode());
        final Object $contractAttachment = this.getContractAttachment();
        result = result * PRIME + ($contractAttachment == null ? 43 : $contractAttachment.hashCode());
        final Object $establishTime = this.getEstablishTime();
        result = result * PRIME + ($establishTime == null ? 43 : $establishTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $wxacode = this.getWxacode();
        result = result * PRIME + ($wxacode == null ? 43 : $wxacode.hashCode());
        final Object $wxsAppid = this.getWxsAppid();
        result = result * PRIME + ($wxsAppid == null ? 43 : $wxsAppid.hashCode());
        final Object $wxsSecret = this.getWxsSecret();
        result = result * PRIME + ($wxsSecret == null ? 43 : $wxsSecret.hashCode());
        final Object $appVersion = this.getAppVersion();
        result = result * PRIME + ($appVersion == null ? 43 : $appVersion.hashCode());
        final Object $address = this.getAddress();
        result = result * PRIME + ($address == null ? 43 : $address.hashCode());
        final Object $closeSms = this.getCloseSms();
        result = result * PRIME + ($closeSms == null ? 43 : $closeSms.hashCode());
        final Object $webDomain = this.getWebDomain();
        result = result * PRIME + ($webDomain == null ? 43 : $webDomain.hashCode());
        final Object $saleName = this.getSaleName();
        result = result * PRIME + ($saleName == null ? 43 : $saleName.hashCode());
        final Object $smsSign = this.getSmsSign();
        result = result * PRIME + ($smsSign == null ? 43 : $smsSign.hashCode());
        final Object $memberApplyTips = this.getMemberApplyTips();
        result = result * PRIME + ($memberApplyTips == null ? 43 : $memberApplyTips.hashCode());
        final Object $taxId = this.getTaxId();
        result = result * PRIME + ($taxId == null ? 43 : $taxId.hashCode());
        final Object $defaultArea = this.getDefaultArea();
        result = result * PRIME + ($defaultArea == null ? 43 : $defaultArea.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ChamberBo(noticeOrder=" + this.getNoticeOrder() + ", webSkin=" + this.getWebSkin() + ", shortName=" + this.getShortName() + ", note=" + this.getNote() + ", invoiceHeaderCheck=" + this.getInvoiceHeaderCheck() + ", chamberType=" + this.getChamberType() + ", memberTypeExist=" + this.getMemberTypeExist() + ", showType=" + this.getShowType() + ", packageIds=" + this.getPackageIds() + ", memberFeeChosen=" + this.getMemberFeeChosen() + ", memberFeeYearDynamic=" + this.getMemberFeeYearDynamic() + ", memberFeeNaturalYearCurrentOnly=" + this.getMemberFeeNaturalYearCurrentOnly() + ", independentBranch=" + this.getIndependentBranch() + ", memberTitle=" + this.getMemberTitle() + ", iconShape=" + this.getIconShape() + ", wxSkin=" + this.getWxSkin() + ", mobileVisible=" + this.getMobileVisible() + ", nativeLevel=" + this.getNativeLevel() + ", nativeCode=" + this.getNativeCode() + ", supplyLimit=" + this.getSupplyLimit() + ", demandLimit=" + this.getDemandLimit() + ", memberProbation=" + this.getMemberProbation() + ", headlineShow=" + this.getHeadlineShow() + ", commentType=" + this.getCommentType() + ", canApplyCircle=" + this.getCanApplyCircle() + ", applyDocUrl=" + this.getApplyDocUrl() + ", minaCopyright=" + this.getMinaCopyright() + ", welcomeImg=" + this.getWelcomeImg() + ", id=" + this.getId() + ", name=" + this.getName() + ", logo=" + this.getLogo() + ", purpose=" + this.getPurpose() + ", appid=" + this.getAppid() + ", secret=" + this.getSecret() + ", allowPay=" + this.getAllowPay() + ", productId=" + this.getProductId() + ", status=" + this.getStatus() + ", paid=" + this.getPaid() + ", expireTime=" + this.getExpireTime() + ", contractExpireTime=" + this.getContractExpireTime() + ", firstContractStartTime=" + this.getFirstContractStartTime() + ", contractAttachment=" + this.getContractAttachment() + ", deleted=" + this.getDeleted() + ", establishTime=" + this.getEstablishTime() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", wxacode=" + this.getWxacode() + ", wxsAppid=" + this.getWxsAppid() + ", wxsSecret=" + this.getWxsSecret() + ", wxsGrant=" + this.getWxsGrant() + ", branchId=" + this.getBranchId() + ", appVersion=" + this.getAppVersion() + ", address=" + this.getAddress() + ", smsNumber=" + this.getSmsNumber() + ", closeSms=" + this.getCloseSms() + ", webDomain=" + this.getWebDomain() + ", saleId=" + this.getSaleId() + ", haveBranch=" + this.getHaveBranch() + ", saleName=" + this.getSaleName() + ", smsSign=" + this.getSmsSign() + ", memberApplyTips=" + this.getMemberApplyTips() + ", openBehalfApply=" + this.getOpenBehalfApply() + ", autoInvoice=" + this.getAutoInvoice() + ", taxId=" + this.getTaxId() + ", supportOverseasUser=" + this.getSupportOverseasUser() + ", avatarMust=" + this.getAvatarMust() + ", defaultArea=" + this.getDefaultArea() + ", packageNum=" + this.getPackageNum() + ", personalMemberNum=" + this.getPersonalMemberNum() + ", companyMemberNum=" + this.getCompanyMemberNum() + ", branchNum=" + this.getBranchNum() + ", cosFileSize=" + this.getCosFileSize() + ", cooperateStatus=" + this.getCooperateStatus() + ", minaStatus=" + this.getMinaStatus() + ", siteTransport=" + this.getSiteTransport() + ", filings=" + this.getFilings() + ", buildStatus=" + this.getBuildStatus() + ")";
    }
}
