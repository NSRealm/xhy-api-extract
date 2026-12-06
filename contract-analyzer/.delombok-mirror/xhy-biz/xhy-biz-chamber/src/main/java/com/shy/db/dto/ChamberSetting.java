package com.shy.db.dto;

import com.alibaba.fastjson.JSONObject;
import com.shy.common.mybatis.typeHandler.JsonTypeHandler;
import com.shy.common.util.CommonUtil;
import tk.mybatis.mapper.annotation.ColumnType;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

public class ChamberSetting implements Serializable {
    /**
     * shId
     */
    private Integer id;
    private Integer shId;
    /**
     * 企业展示申请描述
     */
    private String adDesc;
    /**
     * 名片类型 1旧版 2新版
     */
    private Byte cardType;
    /**
     * 会员名片顶部logo
     */
    private String cardLogo;
    private String customTopColor;
    private String customBottomColor;
    private String customBottomText;
    private String userMapTitle;
    private String layerBgColor;
    /**
     * 管理员只看自己分配的会员
     */
    private Boolean justLookFollow;
    /**
     * 文件库文件是否能下载
     */
    private Boolean fileDownloadEnable;
    /**
     * 文件库列表展示全部
     */
    private Boolean fileShowAll;
    /**
     * 列表手机号是否掩码
     */
    private Boolean listCoverMobile;
    /**
     * 小程序展示已结束的活动
     */
    private Boolean showOverActivity;
    /**
     * 小程序界面中 积分排行榜的显示配置
     * 2 是否显示贡献积分榜
     * 1 是否显示活跃积分榜
     */
    private Integer scoreBoardVisibleConfig;
    /**
     * 1-小程序显示会长风采，2-小程序显示会员风采
     */
    private Byte memberTitle;
    private Byte sessionYears;
    /**
     * 小程序按钮的形状1-圆形，2-圆角方形
     */
    private Byte iconShape;
    /**
     * 小程序皮肤颜色,默认蓝色
     */
    private String wxSkin;
    /**
     * 通讯录籍贯展示级别  1地级市 2县级市
     */
    private Byte nativeLevel;
    /**
     * 通讯录展示籍贯的父级行政编码
     */
    private String nativeCode;
    private String regionCode;
    private Byte regionLevel;
    private String minaBgColor;
    private Boolean bgGradient;
    /**
     * 是否展示小程序首页轮播标题 1展示 0不展示
     */
    private Boolean showSliceTitle;
    private String customTopColor2;
    private Boolean minaCardSwitch;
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
    private Byte memberProbation = 0;
    /**
     * 新会员试用期
     */
    private Integer articleNewFlag;
    /**
     * 头条显示类型
     */
    private String headlineShow;
    /**
     * 通讯录分类显示 1 职务  2 组织架构 3 行业 4 籍贯 5 区域
     */
    private String mallListCategory;
    /**
     * 通讯录标签 1 行业 2 会龄 3 社会职务 4 籍贯 5 区域
     */
    private String mallListTag;
    /**
     * 联系显示 1 负责人 2 联系人
     */
    private String mallListContact;
    /**
     * 通讯录总会名称
     */
    private String mallListPrimaryName;
    /**
     * 通讯录是否展示分支机构
     */
    private Integer mallListBranchShow;
    /**
     * 通讯录是否隔离展示:总会会员只能看总会的，分支机构的会员只能看自己分支机构的
     */
    private Integer mallListBranchDivide;
    /**
     * 小程序展示的评论类型 1 活动 2 新闻 3 相册 4 供求
     */
    private String commentType;
    /**
     * 可申请入会的类型 1限单位 2限个人 3 单位和个人都可申请
     */
    private String accessMemberType;
    /**
     * 可申请的任职类型 1限个人 2限单位 3单位和个人都可申请任职（库字段 NOT NULL DEFAULT 3）
     */
    private Byte accessOfferType;
    /**
     * 允许非会员申请任职：0 关 1 开
     */
    private Byte allowNonMemberOffer;
    /**
     * 每会籍在任任职数量上限；空或 0 表示不限制
     */
    private Integer maxCommitteeOffer;
    private Integer minePageSetting;
    /**
     * 风采概况是否展示
     */
    private Boolean guideShow;
    /**
     * 小程序版权
     */
    private String minaCopyright;
    /**
     * 小程序首页欢迎图
     */
    private String welcomeImg;
    /**
     * 欢迎页面背景图片
     */
    private String backgroundImg;
    /**
     * 小程序首页展示模块
     */
    private String homeModules;
    /**
     */
    private String chamberGuideTitle;
    /**
     */
    private String memberGuideTitle;
    /**
     */
    private String activityTitle;
    /**
     * 首页显示的置顶+最新活动的标题
     */
    private String latestActivityTitle;
    /**
     */
    private String mapTitle;
    /**
     */
    private String companyShowTitle;
    /**
     * 通讯录默认显示筛选类型  1 职务 2 组织架构  3 行业 4 籍贯 5 区域
     */
    private Byte phoneListType;
    /**
     */
    private String newsTitle;
    /**
     * 视频号ID
     */
    private String wxChannelId;
    private Integer showType;
    private String applyConfig;
    /**
     * 小程序我的菜单配置 json字符串
     */
    private String myMenuConfig;
    /**
     * 优惠设置（json格式）：{discount:false, coupon: false}
     */
    private String couponConfig;
    /**
     * 会费缴纳是否可选职务
     */
    private Boolean memberFeeChosen;
    /**
     * 会费缴纳可选择缴纳几年
     */
    private Boolean memberFeeYearDynamic;
    /**
     * 自然年缴费模式下仅允许缴纳当前自然年度
     */
    private Boolean memberFeeNaturalYearCurrentOnly;
    /**
     * 会员证书生成底板配置，位移运算 （企业低1位，个人低2位），位值为0竖版 1横版
     */
    private Integer memberCertTemplate;
    /**
     * 兼容 3.1.6可移除
     * 服务窗口展示方式  1-服务列表 2-分类层级
     */
    private Integer serviceShowType;
    /**
     * 申请成为会员的弹窗提示信息
     */
    private String memberApplyTips;
    /**
     * 首页搜索栏默认提示内容
     */
    private String searchNavPlaceHolder;
    /**
     * 分支机构栏目显示 配置
     */
    private String branchColumnConfig;
    /**
     * 分支机构分类展示
     */
    private String branchCategoryConfig;
    /**
     * 默认申请入会的类型配置 1个人会员 2单位会员
     */
    private Byte applyTypeConfig;
    private Date createTime;
    private Date updateTime;
    /**
     * 会费缴费说明
     */
    private String paymentDescription;
    private Integer defaultPersonalCert;
    private Integer defaultCompanyCert;
    private Boolean openBehalfApply;
    private Boolean hideViews;
    private String mmsRouteSetting;
    /**
     * mms登录方式配置 位移运算控制
     * 2 是否显示短信登录
     * 1 是否显示账密登录
     */
    private Integer mmsLoginConfig;
    private Integer mmsImproveType;
    private String certConfig;
    /**
     * 显示的轮播图数量
     */
    private Integer homeSlideNum;
    /**
     * 版本是否支持海外用户 false
     */
    private Boolean supportOverseasUser;
    /**
     * 默认地区 +86
     */
    private String defaultArea;
    @ColumnType(typeHandler = JsonTypeHandler.class)
    private JSONObject waterMarkConfig;
    /**
     * 小程序是否显示底部的第二个标签 动态
     */
    private Boolean showBottomNewsTab;
    /**
     * 小程序是否显示底部的第三个标签 活动
     */
    private Boolean showBottomActivityTab;
    /**
     * 首页在线课堂标题
     */
    private String classroomTitle;
    /**
     * 首页在线培训标题
     */
    private String trainingTitle;
    /**
     * 首页专家风采标题
     */
    private String expertGuideTitle;
    /**
     * 个人会员和单位会员是否共用一套编号规则
     */
    private Boolean sharedMemberNoRule;
    /**
     * 企业展示样式类型 0 小图展示 1 大图展示
     */
    private Integer companyShowStyleType;
    private Boolean exchangeCardEnable;
    private Boolean showMemberCount;
    @Transient
    private List<MmsRouteDto> mmsRouteDto;
    @Transient
    private Boolean autoInvoice;
    @Transient
    private String logo;
    @Transient
    private String purpose;
    private static final long serialVersionUID = 1L;

    /**
     * 是否开启会员折扣
     *
     * @return
     */
    @Transient
    public Boolean getOpenDiscount() {
        try {
            if (CommonUtil.isNotBlank(couponConfig)) {
                JSONObject couponObj = JSONObject.parseObject(couponConfig);
                if (couponObj.containsKey("discount") && couponObj.getBoolean("discount")) {
                    return true;
                }
            }
        } catch (Exception e) {
        }
        return false;
    }

    public ChamberSetting() {
    }

    /**
     * shId
     */
    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 企业展示申请描述
     */
    public String getAdDesc() {
        return this.adDesc;
    }

    /**
     * 名片类型 1旧版 2新版
     */
    public Byte getCardType() {
        return this.cardType;
    }

    /**
     * 会员名片顶部logo
     */
    public String getCardLogo() {
        return this.cardLogo;
    }

    public String getCustomTopColor() {
        return this.customTopColor;
    }

    public String getCustomBottomColor() {
        return this.customBottomColor;
    }

    public String getCustomBottomText() {
        return this.customBottomText;
    }

    public String getUserMapTitle() {
        return this.userMapTitle;
    }

    public String getLayerBgColor() {
        return this.layerBgColor;
    }

    /**
     * 管理员只看自己分配的会员
     */
    public Boolean getJustLookFollow() {
        return this.justLookFollow;
    }

    /**
     * 文件库文件是否能下载
     */
    public Boolean getFileDownloadEnable() {
        return this.fileDownloadEnable;
    }

    /**
     * 文件库列表展示全部
     */
    public Boolean getFileShowAll() {
        return this.fileShowAll;
    }

    /**
     * 列表手机号是否掩码
     */
    public Boolean getListCoverMobile() {
        return this.listCoverMobile;
    }

    /**
     * 小程序展示已结束的活动
     */
    public Boolean getShowOverActivity() {
        return this.showOverActivity;
    }

    /**
     * 小程序界面中 积分排行榜的显示配置
     * 2 是否显示贡献积分榜
     * 1 是否显示活跃积分榜
     */
    public Integer getScoreBoardVisibleConfig() {
        return this.scoreBoardVisibleConfig;
    }

    /**
     * 1-小程序显示会长风采，2-小程序显示会员风采
     */
    public Byte getMemberTitle() {
        return this.memberTitle;
    }

    public Byte getSessionYears() {
        return this.sessionYears;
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

    public String getRegionCode() {
        return this.regionCode;
    }

    public Byte getRegionLevel() {
        return this.regionLevel;
    }

    public String getMinaBgColor() {
        return this.minaBgColor;
    }

    public Boolean getBgGradient() {
        return this.bgGradient;
    }

    /**
     * 是否展示小程序首页轮播标题 1展示 0不展示
     */
    public Boolean getShowSliceTitle() {
        return this.showSliceTitle;
    }

    public String getCustomTopColor2() {
        return this.customTopColor2;
    }

    public Boolean getMinaCardSwitch() {
        return this.minaCardSwitch;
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
     * 新会员试用期
     */
    public Integer getArticleNewFlag() {
        return this.articleNewFlag;
    }

    /**
     * 头条显示类型
     */
    public String getHeadlineShow() {
        return this.headlineShow;
    }

    /**
     * 通讯录分类显示 1 职务  2 组织架构 3 行业 4 籍贯 5 区域
     */
    public String getMallListCategory() {
        return this.mallListCategory;
    }

    /**
     * 通讯录标签 1 行业 2 会龄 3 社会职务 4 籍贯 5 区域
     */
    public String getMallListTag() {
        return this.mallListTag;
    }

    /**
     * 联系显示 1 负责人 2 联系人
     */
    public String getMallListContact() {
        return this.mallListContact;
    }

    /**
     * 通讯录总会名称
     */
    public String getMallListPrimaryName() {
        return this.mallListPrimaryName;
    }

    /**
     * 通讯录是否展示分支机构
     */
    public Integer getMallListBranchShow() {
        return this.mallListBranchShow;
    }

    /**
     * 通讯录是否隔离展示:总会会员只能看总会的，分支机构的会员只能看自己分支机构的
     */
    public Integer getMallListBranchDivide() {
        return this.mallListBranchDivide;
    }

    /**
     * 小程序展示的评论类型 1 活动 2 新闻 3 相册 4 供求
     */
    public String getCommentType() {
        return this.commentType;
    }

    /**
     * 可申请入会的类型 1限单位 2限个人 3 单位和个人都可申请
     */
    public String getAccessMemberType() {
        return this.accessMemberType;
    }

    /**
     * 可申请的任职类型 1限个人 2限单位 3单位和个人都可申请任职（库字段 NOT NULL DEFAULT 3）
     */
    public Byte getAccessOfferType() {
        return this.accessOfferType;
    }

    /**
     * 允许非会员申请任职：0 关 1 开
     */
    public Byte getAllowNonMemberOffer() {
        return this.allowNonMemberOffer;
    }

    /**
     * 每会籍在任任职数量上限；空或 0 表示不限制
     */
    public Integer getMaxCommitteeOffer() {
        return this.maxCommitteeOffer;
    }

    public Integer getMinePageSetting() {
        return this.minePageSetting;
    }

    /**
     * 风采概况是否展示
     */
    public Boolean getGuideShow() {
        return this.guideShow;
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

    /**
     * 欢迎页面背景图片
     */
    public String getBackgroundImg() {
        return this.backgroundImg;
    }

    /**
     * 小程序首页展示模块
     */
    public String getHomeModules() {
        return this.homeModules;
    }

    /**
     */
    public String getChamberGuideTitle() {
        return this.chamberGuideTitle;
    }

    /**
     */
    public String getMemberGuideTitle() {
        return this.memberGuideTitle;
    }

    /**
     */
    public String getActivityTitle() {
        return this.activityTitle;
    }

    /**
     * 首页显示的置顶+最新活动的标题
     */
    public String getLatestActivityTitle() {
        return this.latestActivityTitle;
    }

    /**
     */
    public String getMapTitle() {
        return this.mapTitle;
    }

    /**
     */
    public String getCompanyShowTitle() {
        return this.companyShowTitle;
    }

    /**
     * 通讯录默认显示筛选类型  1 职务 2 组织架构  3 行业 4 籍贯 5 区域
     */
    public Byte getPhoneListType() {
        return this.phoneListType;
    }

    /**
     */
    public String getNewsTitle() {
        return this.newsTitle;
    }

    /**
     * 视频号ID
     */
    public String getWxChannelId() {
        return this.wxChannelId;
    }

    public Integer getShowType() {
        return this.showType;
    }

    public String getApplyConfig() {
        return this.applyConfig;
    }

    /**
     * 小程序我的菜单配置 json字符串
     */
    public String getMyMenuConfig() {
        return this.myMenuConfig;
    }

    /**
     * 优惠设置（json格式）：{discount:false, coupon: false}
     */
    public String getCouponConfig() {
        return this.couponConfig;
    }

    /**
     * 会费缴纳是否可选职务
     */
    public Boolean getMemberFeeChosen() {
        return this.memberFeeChosen;
    }

    /**
     * 会费缴纳可选择缴纳几年
     */
    public Boolean getMemberFeeYearDynamic() {
        return this.memberFeeYearDynamic;
    }

    /**
     * 自然年缴费模式下仅允许缴纳当前自然年度
     */
    public Boolean getMemberFeeNaturalYearCurrentOnly() {
        return this.memberFeeNaturalYearCurrentOnly;
    }

    /**
     * 会员证书生成底板配置，位移运算 （企业低1位，个人低2位），位值为0竖版 1横版
     */
    public Integer getMemberCertTemplate() {
        return this.memberCertTemplate;
    }

    /**
     * 兼容 3.1.6可移除
     * 服务窗口展示方式  1-服务列表 2-分类层级
     */
    public Integer getServiceShowType() {
        return this.serviceShowType;
    }

    /**
     * 申请成为会员的弹窗提示信息
     */
    public String getMemberApplyTips() {
        return this.memberApplyTips;
    }

    /**
     * 首页搜索栏默认提示内容
     */
    public String getSearchNavPlaceHolder() {
        return this.searchNavPlaceHolder;
    }

    /**
     * 分支机构栏目显示 配置
     */
    public String getBranchColumnConfig() {
        return this.branchColumnConfig;
    }

    /**
     * 分支机构分类展示
     */
    public String getBranchCategoryConfig() {
        return this.branchCategoryConfig;
    }

    /**
     * 默认申请入会的类型配置 1个人会员 2单位会员
     */
    public Byte getApplyTypeConfig() {
        return this.applyTypeConfig;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 会费缴费说明
     */
    public String getPaymentDescription() {
        return this.paymentDescription;
    }

    public Integer getDefaultPersonalCert() {
        return this.defaultPersonalCert;
    }

    public Integer getDefaultCompanyCert() {
        return this.defaultCompanyCert;
    }

    public Boolean getOpenBehalfApply() {
        return this.openBehalfApply;
    }

    public Boolean getHideViews() {
        return this.hideViews;
    }

    public String getMmsRouteSetting() {
        return this.mmsRouteSetting;
    }

    /**
     * mms登录方式配置 位移运算控制
     * 2 是否显示短信登录
     * 1 是否显示账密登录
     */
    public Integer getMmsLoginConfig() {
        return this.mmsLoginConfig;
    }

    public Integer getMmsImproveType() {
        return this.mmsImproveType;
    }

    public String getCertConfig() {
        return this.certConfig;
    }

    /**
     * 显示的轮播图数量
     */
    public Integer getHomeSlideNum() {
        return this.homeSlideNum;
    }

    /**
     * 版本是否支持海外用户 false
     */
    public Boolean getSupportOverseasUser() {
        return this.supportOverseasUser;
    }

    /**
     * 默认地区 +86
     */
    public String getDefaultArea() {
        return this.defaultArea;
    }

    public JSONObject getWaterMarkConfig() {
        return this.waterMarkConfig;
    }

    /**
     * 小程序是否显示底部的第二个标签 动态
     */
    public Boolean getShowBottomNewsTab() {
        return this.showBottomNewsTab;
    }

    /**
     * 小程序是否显示底部的第三个标签 活动
     */
    public Boolean getShowBottomActivityTab() {
        return this.showBottomActivityTab;
    }

    /**
     * 首页在线课堂标题
     */
    public String getClassroomTitle() {
        return this.classroomTitle;
    }

    /**
     * 首页在线培训标题
     */
    public String getTrainingTitle() {
        return this.trainingTitle;
    }

    /**
     * 首页专家风采标题
     */
    public String getExpertGuideTitle() {
        return this.expertGuideTitle;
    }

    /**
     * 个人会员和单位会员是否共用一套编号规则
     */
    public Boolean getSharedMemberNoRule() {
        return this.sharedMemberNoRule;
    }

    /**
     * 企业展示样式类型 0 小图展示 1 大图展示
     */
    public Integer getCompanyShowStyleType() {
        return this.companyShowStyleType;
    }

    public Boolean getExchangeCardEnable() {
        return this.exchangeCardEnable;
    }

    public Boolean getShowMemberCount() {
        return this.showMemberCount;
    }

    public List<MmsRouteDto> getMmsRouteDto() {
        return this.mmsRouteDto;
    }

    public Boolean getAutoInvoice() {
        return this.autoInvoice;
    }

    public String getLogo() {
        return this.logo;
    }

    public String getPurpose() {
        return this.purpose;
    }

    /**
     * shId
     */
    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 企业展示申请描述
     */
    public void setAdDesc(final String adDesc) {
        this.adDesc = adDesc;
    }

    /**
     * 名片类型 1旧版 2新版
     */
    public void setCardType(final Byte cardType) {
        this.cardType = cardType;
    }

    /**
     * 会员名片顶部logo
     */
    public void setCardLogo(final String cardLogo) {
        this.cardLogo = cardLogo;
    }

    public void setCustomTopColor(final String customTopColor) {
        this.customTopColor = customTopColor;
    }

    public void setCustomBottomColor(final String customBottomColor) {
        this.customBottomColor = customBottomColor;
    }

    public void setCustomBottomText(final String customBottomText) {
        this.customBottomText = customBottomText;
    }

    public void setUserMapTitle(final String userMapTitle) {
        this.userMapTitle = userMapTitle;
    }

    public void setLayerBgColor(final String layerBgColor) {
        this.layerBgColor = layerBgColor;
    }

    /**
     * 管理员只看自己分配的会员
     */
    public void setJustLookFollow(final Boolean justLookFollow) {
        this.justLookFollow = justLookFollow;
    }

    /**
     * 文件库文件是否能下载
     */
    public void setFileDownloadEnable(final Boolean fileDownloadEnable) {
        this.fileDownloadEnable = fileDownloadEnable;
    }

    /**
     * 文件库列表展示全部
     */
    public void setFileShowAll(final Boolean fileShowAll) {
        this.fileShowAll = fileShowAll;
    }

    /**
     * 列表手机号是否掩码
     */
    public void setListCoverMobile(final Boolean listCoverMobile) {
        this.listCoverMobile = listCoverMobile;
    }

    /**
     * 小程序展示已结束的活动
     */
    public void setShowOverActivity(final Boolean showOverActivity) {
        this.showOverActivity = showOverActivity;
    }

    /**
     * 小程序界面中 积分排行榜的显示配置
     * 2 是否显示贡献积分榜
     * 1 是否显示活跃积分榜
     */
    public void setScoreBoardVisibleConfig(final Integer scoreBoardVisibleConfig) {
        this.scoreBoardVisibleConfig = scoreBoardVisibleConfig;
    }

    /**
     * 1-小程序显示会长风采，2-小程序显示会员风采
     */
    public void setMemberTitle(final Byte memberTitle) {
        this.memberTitle = memberTitle;
    }

    public void setSessionYears(final Byte sessionYears) {
        this.sessionYears = sessionYears;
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

    public void setRegionCode(final String regionCode) {
        this.regionCode = regionCode;
    }

    public void setRegionLevel(final Byte regionLevel) {
        this.regionLevel = regionLevel;
    }

    public void setMinaBgColor(final String minaBgColor) {
        this.minaBgColor = minaBgColor;
    }

    public void setBgGradient(final Boolean bgGradient) {
        this.bgGradient = bgGradient;
    }

    /**
     * 是否展示小程序首页轮播标题 1展示 0不展示
     */
    public void setShowSliceTitle(final Boolean showSliceTitle) {
        this.showSliceTitle = showSliceTitle;
    }

    public void setCustomTopColor2(final String customTopColor2) {
        this.customTopColor2 = customTopColor2;
    }

    public void setMinaCardSwitch(final Boolean minaCardSwitch) {
        this.minaCardSwitch = minaCardSwitch;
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
     * 新会员试用期
     */
    public void setArticleNewFlag(final Integer articleNewFlag) {
        this.articleNewFlag = articleNewFlag;
    }

    /**
     * 头条显示类型
     */
    public void setHeadlineShow(final String headlineShow) {
        this.headlineShow = headlineShow;
    }

    /**
     * 通讯录分类显示 1 职务  2 组织架构 3 行业 4 籍贯 5 区域
     */
    public void setMallListCategory(final String mallListCategory) {
        this.mallListCategory = mallListCategory;
    }

    /**
     * 通讯录标签 1 行业 2 会龄 3 社会职务 4 籍贯 5 区域
     */
    public void setMallListTag(final String mallListTag) {
        this.mallListTag = mallListTag;
    }

    /**
     * 联系显示 1 负责人 2 联系人
     */
    public void setMallListContact(final String mallListContact) {
        this.mallListContact = mallListContact;
    }

    /**
     * 通讯录总会名称
     */
    public void setMallListPrimaryName(final String mallListPrimaryName) {
        this.mallListPrimaryName = mallListPrimaryName;
    }

    /**
     * 通讯录是否展示分支机构
     */
    public void setMallListBranchShow(final Integer mallListBranchShow) {
        this.mallListBranchShow = mallListBranchShow;
    }

    /**
     * 通讯录是否隔离展示:总会会员只能看总会的，分支机构的会员只能看自己分支机构的
     */
    public void setMallListBranchDivide(final Integer mallListBranchDivide) {
        this.mallListBranchDivide = mallListBranchDivide;
    }

    /**
     * 小程序展示的评论类型 1 活动 2 新闻 3 相册 4 供求
     */
    public void setCommentType(final String commentType) {
        this.commentType = commentType;
    }

    /**
     * 可申请入会的类型 1限单位 2限个人 3 单位和个人都可申请
     */
    public void setAccessMemberType(final String accessMemberType) {
        this.accessMemberType = accessMemberType;
    }

    /**
     * 可申请的任职类型 1限个人 2限单位 3单位和个人都可申请任职（库字段 NOT NULL DEFAULT 3）
     */
    public void setAccessOfferType(final Byte accessOfferType) {
        this.accessOfferType = accessOfferType;
    }

    /**
     * 允许非会员申请任职：0 关 1 开
     */
    public void setAllowNonMemberOffer(final Byte allowNonMemberOffer) {
        this.allowNonMemberOffer = allowNonMemberOffer;
    }

    /**
     * 每会籍在任任职数量上限；空或 0 表示不限制
     */
    public void setMaxCommitteeOffer(final Integer maxCommitteeOffer) {
        this.maxCommitteeOffer = maxCommitteeOffer;
    }

    public void setMinePageSetting(final Integer minePageSetting) {
        this.minePageSetting = minePageSetting;
    }

    /**
     * 风采概况是否展示
     */
    public void setGuideShow(final Boolean guideShow) {
        this.guideShow = guideShow;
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

    /**
     * 欢迎页面背景图片
     */
    public void setBackgroundImg(final String backgroundImg) {
        this.backgroundImg = backgroundImg;
    }

    /**
     * 小程序首页展示模块
     */
    public void setHomeModules(final String homeModules) {
        this.homeModules = homeModules;
    }

    /**
     */
    public void setChamberGuideTitle(final String chamberGuideTitle) {
        this.chamberGuideTitle = chamberGuideTitle;
    }

    /**
     */
    public void setMemberGuideTitle(final String memberGuideTitle) {
        this.memberGuideTitle = memberGuideTitle;
    }

    /**
     */
    public void setActivityTitle(final String activityTitle) {
        this.activityTitle = activityTitle;
    }

    /**
     * 首页显示的置顶+最新活动的标题
     */
    public void setLatestActivityTitle(final String latestActivityTitle) {
        this.latestActivityTitle = latestActivityTitle;
    }

    /**
     */
    public void setMapTitle(final String mapTitle) {
        this.mapTitle = mapTitle;
    }

    /**
     */
    public void setCompanyShowTitle(final String companyShowTitle) {
        this.companyShowTitle = companyShowTitle;
    }

    /**
     * 通讯录默认显示筛选类型  1 职务 2 组织架构  3 行业 4 籍贯 5 区域
     */
    public void setPhoneListType(final Byte phoneListType) {
        this.phoneListType = phoneListType;
    }

    /**
     */
    public void setNewsTitle(final String newsTitle) {
        this.newsTitle = newsTitle;
    }

    /**
     * 视频号ID
     */
    public void setWxChannelId(final String wxChannelId) {
        this.wxChannelId = wxChannelId;
    }

    public void setShowType(final Integer showType) {
        this.showType = showType;
    }

    public void setApplyConfig(final String applyConfig) {
        this.applyConfig = applyConfig;
    }

    /**
     * 小程序我的菜单配置 json字符串
     */
    public void setMyMenuConfig(final String myMenuConfig) {
        this.myMenuConfig = myMenuConfig;
    }

    /**
     * 优惠设置（json格式）：{discount:false, coupon: false}
     */
    public void setCouponConfig(final String couponConfig) {
        this.couponConfig = couponConfig;
    }

    /**
     * 会费缴纳是否可选职务
     */
    public void setMemberFeeChosen(final Boolean memberFeeChosen) {
        this.memberFeeChosen = memberFeeChosen;
    }

    /**
     * 会费缴纳可选择缴纳几年
     */
    public void setMemberFeeYearDynamic(final Boolean memberFeeYearDynamic) {
        this.memberFeeYearDynamic = memberFeeYearDynamic;
    }

    /**
     * 自然年缴费模式下仅允许缴纳当前自然年度
     */
    public void setMemberFeeNaturalYearCurrentOnly(final Boolean memberFeeNaturalYearCurrentOnly) {
        this.memberFeeNaturalYearCurrentOnly = memberFeeNaturalYearCurrentOnly;
    }

    /**
     * 会员证书生成底板配置，位移运算 （企业低1位，个人低2位），位值为0竖版 1横版
     */
    public void setMemberCertTemplate(final Integer memberCertTemplate) {
        this.memberCertTemplate = memberCertTemplate;
    }

    /**
     * 兼容 3.1.6可移除
     * 服务窗口展示方式  1-服务列表 2-分类层级
     */
    public void setServiceShowType(final Integer serviceShowType) {
        this.serviceShowType = serviceShowType;
    }

    /**
     * 申请成为会员的弹窗提示信息
     */
    public void setMemberApplyTips(final String memberApplyTips) {
        this.memberApplyTips = memberApplyTips;
    }

    /**
     * 首页搜索栏默认提示内容
     */
    public void setSearchNavPlaceHolder(final String searchNavPlaceHolder) {
        this.searchNavPlaceHolder = searchNavPlaceHolder;
    }

    /**
     * 分支机构栏目显示 配置
     */
    public void setBranchColumnConfig(final String branchColumnConfig) {
        this.branchColumnConfig = branchColumnConfig;
    }

    /**
     * 分支机构分类展示
     */
    public void setBranchCategoryConfig(final String branchCategoryConfig) {
        this.branchCategoryConfig = branchCategoryConfig;
    }

    /**
     * 默认申请入会的类型配置 1个人会员 2单位会员
     */
    public void setApplyTypeConfig(final Byte applyTypeConfig) {
        this.applyTypeConfig = applyTypeConfig;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 会费缴费说明
     */
    public void setPaymentDescription(final String paymentDescription) {
        this.paymentDescription = paymentDescription;
    }

    public void setDefaultPersonalCert(final Integer defaultPersonalCert) {
        this.defaultPersonalCert = defaultPersonalCert;
    }

    public void setDefaultCompanyCert(final Integer defaultCompanyCert) {
        this.defaultCompanyCert = defaultCompanyCert;
    }

    public void setOpenBehalfApply(final Boolean openBehalfApply) {
        this.openBehalfApply = openBehalfApply;
    }

    public void setHideViews(final Boolean hideViews) {
        this.hideViews = hideViews;
    }

    public void setMmsRouteSetting(final String mmsRouteSetting) {
        this.mmsRouteSetting = mmsRouteSetting;
    }

    /**
     * mms登录方式配置 位移运算控制
     * 2 是否显示短信登录
     * 1 是否显示账密登录
     */
    public void setMmsLoginConfig(final Integer mmsLoginConfig) {
        this.mmsLoginConfig = mmsLoginConfig;
    }

    public void setMmsImproveType(final Integer mmsImproveType) {
        this.mmsImproveType = mmsImproveType;
    }

    public void setCertConfig(final String certConfig) {
        this.certConfig = certConfig;
    }

    /**
     * 显示的轮播图数量
     */
    public void setHomeSlideNum(final Integer homeSlideNum) {
        this.homeSlideNum = homeSlideNum;
    }

    /**
     * 版本是否支持海外用户 false
     */
    public void setSupportOverseasUser(final Boolean supportOverseasUser) {
        this.supportOverseasUser = supportOverseasUser;
    }

    /**
     * 默认地区 +86
     */
    public void setDefaultArea(final String defaultArea) {
        this.defaultArea = defaultArea;
    }

    public void setWaterMarkConfig(final JSONObject waterMarkConfig) {
        this.waterMarkConfig = waterMarkConfig;
    }

    /**
     * 小程序是否显示底部的第二个标签 动态
     */
    public void setShowBottomNewsTab(final Boolean showBottomNewsTab) {
        this.showBottomNewsTab = showBottomNewsTab;
    }

    /**
     * 小程序是否显示底部的第三个标签 活动
     */
    public void setShowBottomActivityTab(final Boolean showBottomActivityTab) {
        this.showBottomActivityTab = showBottomActivityTab;
    }

    /**
     * 首页在线课堂标题
     */
    public void setClassroomTitle(final String classroomTitle) {
        this.classroomTitle = classroomTitle;
    }

    /**
     * 首页在线培训标题
     */
    public void setTrainingTitle(final String trainingTitle) {
        this.trainingTitle = trainingTitle;
    }

    /**
     * 首页专家风采标题
     */
    public void setExpertGuideTitle(final String expertGuideTitle) {
        this.expertGuideTitle = expertGuideTitle;
    }

    /**
     * 个人会员和单位会员是否共用一套编号规则
     */
    public void setSharedMemberNoRule(final Boolean sharedMemberNoRule) {
        this.sharedMemberNoRule = sharedMemberNoRule;
    }

    /**
     * 企业展示样式类型 0 小图展示 1 大图展示
     */
    public void setCompanyShowStyleType(final Integer companyShowStyleType) {
        this.companyShowStyleType = companyShowStyleType;
    }

    public void setExchangeCardEnable(final Boolean exchangeCardEnable) {
        this.exchangeCardEnable = exchangeCardEnable;
    }

    public void setShowMemberCount(final Boolean showMemberCount) {
        this.showMemberCount = showMemberCount;
    }

    public void setMmsRouteDto(final List<MmsRouteDto> mmsRouteDto) {
        this.mmsRouteDto = mmsRouteDto;
    }

    public void setAutoInvoice(final Boolean autoInvoice) {
        this.autoInvoice = autoInvoice;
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
        if (!(o instanceof ChamberSetting)) return false;
        final ChamberSetting other = (ChamberSetting) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$cardType = this.getCardType();
        final Object other$cardType = other.getCardType();
        if (this$cardType == null ? other$cardType != null : !this$cardType.equals(other$cardType)) return false;
        final Object this$justLookFollow = this.getJustLookFollow();
        final Object other$justLookFollow = other.getJustLookFollow();
        if (this$justLookFollow == null ? other$justLookFollow != null : !this$justLookFollow.equals(other$justLookFollow)) return false;
        final Object this$fileDownloadEnable = this.getFileDownloadEnable();
        final Object other$fileDownloadEnable = other.getFileDownloadEnable();
        if (this$fileDownloadEnable == null ? other$fileDownloadEnable != null : !this$fileDownloadEnable.equals(other$fileDownloadEnable)) return false;
        final Object this$fileShowAll = this.getFileShowAll();
        final Object other$fileShowAll = other.getFileShowAll();
        if (this$fileShowAll == null ? other$fileShowAll != null : !this$fileShowAll.equals(other$fileShowAll)) return false;
        final Object this$listCoverMobile = this.getListCoverMobile();
        final Object other$listCoverMobile = other.getListCoverMobile();
        if (this$listCoverMobile == null ? other$listCoverMobile != null : !this$listCoverMobile.equals(other$listCoverMobile)) return false;
        final Object this$showOverActivity = this.getShowOverActivity();
        final Object other$showOverActivity = other.getShowOverActivity();
        if (this$showOverActivity == null ? other$showOverActivity != null : !this$showOverActivity.equals(other$showOverActivity)) return false;
        final Object this$scoreBoardVisibleConfig = this.getScoreBoardVisibleConfig();
        final Object other$scoreBoardVisibleConfig = other.getScoreBoardVisibleConfig();
        if (this$scoreBoardVisibleConfig == null ? other$scoreBoardVisibleConfig != null : !this$scoreBoardVisibleConfig.equals(other$scoreBoardVisibleConfig)) return false;
        final Object this$memberTitle = this.getMemberTitle();
        final Object other$memberTitle = other.getMemberTitle();
        if (this$memberTitle == null ? other$memberTitle != null : !this$memberTitle.equals(other$memberTitle)) return false;
        final Object this$sessionYears = this.getSessionYears();
        final Object other$sessionYears = other.getSessionYears();
        if (this$sessionYears == null ? other$sessionYears != null : !this$sessionYears.equals(other$sessionYears)) return false;
        final Object this$iconShape = this.getIconShape();
        final Object other$iconShape = other.getIconShape();
        if (this$iconShape == null ? other$iconShape != null : !this$iconShape.equals(other$iconShape)) return false;
        final Object this$nativeLevel = this.getNativeLevel();
        final Object other$nativeLevel = other.getNativeLevel();
        if (this$nativeLevel == null ? other$nativeLevel != null : !this$nativeLevel.equals(other$nativeLevel)) return false;
        final Object this$regionLevel = this.getRegionLevel();
        final Object other$regionLevel = other.getRegionLevel();
        if (this$regionLevel == null ? other$regionLevel != null : !this$regionLevel.equals(other$regionLevel)) return false;
        final Object this$bgGradient = this.getBgGradient();
        final Object other$bgGradient = other.getBgGradient();
        if (this$bgGradient == null ? other$bgGradient != null : !this$bgGradient.equals(other$bgGradient)) return false;
        final Object this$showSliceTitle = this.getShowSliceTitle();
        final Object other$showSliceTitle = other.getShowSliceTitle();
        if (this$showSliceTitle == null ? other$showSliceTitle != null : !this$showSliceTitle.equals(other$showSliceTitle)) return false;
        final Object this$minaCardSwitch = this.getMinaCardSwitch();
        final Object other$minaCardSwitch = other.getMinaCardSwitch();
        if (this$minaCardSwitch == null ? other$minaCardSwitch != null : !this$minaCardSwitch.equals(other$minaCardSwitch)) return false;
        final Object this$supplyLimit = this.getSupplyLimit();
        final Object other$supplyLimit = other.getSupplyLimit();
        if (this$supplyLimit == null ? other$supplyLimit != null : !this$supplyLimit.equals(other$supplyLimit)) return false;
        final Object this$demandLimit = this.getDemandLimit();
        final Object other$demandLimit = other.getDemandLimit();
        if (this$demandLimit == null ? other$demandLimit != null : !this$demandLimit.equals(other$demandLimit)) return false;
        final Object this$memberProbation = this.getMemberProbation();
        final Object other$memberProbation = other.getMemberProbation();
        if (this$memberProbation == null ? other$memberProbation != null : !this$memberProbation.equals(other$memberProbation)) return false;
        final Object this$articleNewFlag = this.getArticleNewFlag();
        final Object other$articleNewFlag = other.getArticleNewFlag();
        if (this$articleNewFlag == null ? other$articleNewFlag != null : !this$articleNewFlag.equals(other$articleNewFlag)) return false;
        final Object this$mallListBranchShow = this.getMallListBranchShow();
        final Object other$mallListBranchShow = other.getMallListBranchShow();
        if (this$mallListBranchShow == null ? other$mallListBranchShow != null : !this$mallListBranchShow.equals(other$mallListBranchShow)) return false;
        final Object this$mallListBranchDivide = this.getMallListBranchDivide();
        final Object other$mallListBranchDivide = other.getMallListBranchDivide();
        if (this$mallListBranchDivide == null ? other$mallListBranchDivide != null : !this$mallListBranchDivide.equals(other$mallListBranchDivide)) return false;
        final Object this$accessOfferType = this.getAccessOfferType();
        final Object other$accessOfferType = other.getAccessOfferType();
        if (this$accessOfferType == null ? other$accessOfferType != null : !this$accessOfferType.equals(other$accessOfferType)) return false;
        final Object this$allowNonMemberOffer = this.getAllowNonMemberOffer();
        final Object other$allowNonMemberOffer = other.getAllowNonMemberOffer();
        if (this$allowNonMemberOffer == null ? other$allowNonMemberOffer != null : !this$allowNonMemberOffer.equals(other$allowNonMemberOffer)) return false;
        final Object this$maxCommitteeOffer = this.getMaxCommitteeOffer();
        final Object other$maxCommitteeOffer = other.getMaxCommitteeOffer();
        if (this$maxCommitteeOffer == null ? other$maxCommitteeOffer != null : !this$maxCommitteeOffer.equals(other$maxCommitteeOffer)) return false;
        final Object this$minePageSetting = this.getMinePageSetting();
        final Object other$minePageSetting = other.getMinePageSetting();
        if (this$minePageSetting == null ? other$minePageSetting != null : !this$minePageSetting.equals(other$minePageSetting)) return false;
        final Object this$guideShow = this.getGuideShow();
        final Object other$guideShow = other.getGuideShow();
        if (this$guideShow == null ? other$guideShow != null : !this$guideShow.equals(other$guideShow)) return false;
        final Object this$phoneListType = this.getPhoneListType();
        final Object other$phoneListType = other.getPhoneListType();
        if (this$phoneListType == null ? other$phoneListType != null : !this$phoneListType.equals(other$phoneListType)) return false;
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
        final Object this$memberCertTemplate = this.getMemberCertTemplate();
        final Object other$memberCertTemplate = other.getMemberCertTemplate();
        if (this$memberCertTemplate == null ? other$memberCertTemplate != null : !this$memberCertTemplate.equals(other$memberCertTemplate)) return false;
        final Object this$serviceShowType = this.getServiceShowType();
        final Object other$serviceShowType = other.getServiceShowType();
        if (this$serviceShowType == null ? other$serviceShowType != null : !this$serviceShowType.equals(other$serviceShowType)) return false;
        final Object this$applyTypeConfig = this.getApplyTypeConfig();
        final Object other$applyTypeConfig = other.getApplyTypeConfig();
        if (this$applyTypeConfig == null ? other$applyTypeConfig != null : !this$applyTypeConfig.equals(other$applyTypeConfig)) return false;
        final Object this$defaultPersonalCert = this.getDefaultPersonalCert();
        final Object other$defaultPersonalCert = other.getDefaultPersonalCert();
        if (this$defaultPersonalCert == null ? other$defaultPersonalCert != null : !this$defaultPersonalCert.equals(other$defaultPersonalCert)) return false;
        final Object this$defaultCompanyCert = this.getDefaultCompanyCert();
        final Object other$defaultCompanyCert = other.getDefaultCompanyCert();
        if (this$defaultCompanyCert == null ? other$defaultCompanyCert != null : !this$defaultCompanyCert.equals(other$defaultCompanyCert)) return false;
        final Object this$openBehalfApply = this.getOpenBehalfApply();
        final Object other$openBehalfApply = other.getOpenBehalfApply();
        if (this$openBehalfApply == null ? other$openBehalfApply != null : !this$openBehalfApply.equals(other$openBehalfApply)) return false;
        final Object this$hideViews = this.getHideViews();
        final Object other$hideViews = other.getHideViews();
        if (this$hideViews == null ? other$hideViews != null : !this$hideViews.equals(other$hideViews)) return false;
        final Object this$mmsLoginConfig = this.getMmsLoginConfig();
        final Object other$mmsLoginConfig = other.getMmsLoginConfig();
        if (this$mmsLoginConfig == null ? other$mmsLoginConfig != null : !this$mmsLoginConfig.equals(other$mmsLoginConfig)) return false;
        final Object this$mmsImproveType = this.getMmsImproveType();
        final Object other$mmsImproveType = other.getMmsImproveType();
        if (this$mmsImproveType == null ? other$mmsImproveType != null : !this$mmsImproveType.equals(other$mmsImproveType)) return false;
        final Object this$homeSlideNum = this.getHomeSlideNum();
        final Object other$homeSlideNum = other.getHomeSlideNum();
        if (this$homeSlideNum == null ? other$homeSlideNum != null : !this$homeSlideNum.equals(other$homeSlideNum)) return false;
        final Object this$supportOverseasUser = this.getSupportOverseasUser();
        final Object other$supportOverseasUser = other.getSupportOverseasUser();
        if (this$supportOverseasUser == null ? other$supportOverseasUser != null : !this$supportOverseasUser.equals(other$supportOverseasUser)) return false;
        final Object this$showBottomNewsTab = this.getShowBottomNewsTab();
        final Object other$showBottomNewsTab = other.getShowBottomNewsTab();
        if (this$showBottomNewsTab == null ? other$showBottomNewsTab != null : !this$showBottomNewsTab.equals(other$showBottomNewsTab)) return false;
        final Object this$showBottomActivityTab = this.getShowBottomActivityTab();
        final Object other$showBottomActivityTab = other.getShowBottomActivityTab();
        if (this$showBottomActivityTab == null ? other$showBottomActivityTab != null : !this$showBottomActivityTab.equals(other$showBottomActivityTab)) return false;
        final Object this$sharedMemberNoRule = this.getSharedMemberNoRule();
        final Object other$sharedMemberNoRule = other.getSharedMemberNoRule();
        if (this$sharedMemberNoRule == null ? other$sharedMemberNoRule != null : !this$sharedMemberNoRule.equals(other$sharedMemberNoRule)) return false;
        final Object this$companyShowStyleType = this.getCompanyShowStyleType();
        final Object other$companyShowStyleType = other.getCompanyShowStyleType();
        if (this$companyShowStyleType == null ? other$companyShowStyleType != null : !this$companyShowStyleType.equals(other$companyShowStyleType)) return false;
        final Object this$exchangeCardEnable = this.getExchangeCardEnable();
        final Object other$exchangeCardEnable = other.getExchangeCardEnable();
        if (this$exchangeCardEnable == null ? other$exchangeCardEnable != null : !this$exchangeCardEnable.equals(other$exchangeCardEnable)) return false;
        final Object this$showMemberCount = this.getShowMemberCount();
        final Object other$showMemberCount = other.getShowMemberCount();
        if (this$showMemberCount == null ? other$showMemberCount != null : !this$showMemberCount.equals(other$showMemberCount)) return false;
        final Object this$autoInvoice = this.getAutoInvoice();
        final Object other$autoInvoice = other.getAutoInvoice();
        if (this$autoInvoice == null ? other$autoInvoice != null : !this$autoInvoice.equals(other$autoInvoice)) return false;
        final Object this$adDesc = this.getAdDesc();
        final Object other$adDesc = other.getAdDesc();
        if (this$adDesc == null ? other$adDesc != null : !this$adDesc.equals(other$adDesc)) return false;
        final Object this$cardLogo = this.getCardLogo();
        final Object other$cardLogo = other.getCardLogo();
        if (this$cardLogo == null ? other$cardLogo != null : !this$cardLogo.equals(other$cardLogo)) return false;
        final Object this$customTopColor = this.getCustomTopColor();
        final Object other$customTopColor = other.getCustomTopColor();
        if (this$customTopColor == null ? other$customTopColor != null : !this$customTopColor.equals(other$customTopColor)) return false;
        final Object this$customBottomColor = this.getCustomBottomColor();
        final Object other$customBottomColor = other.getCustomBottomColor();
        if (this$customBottomColor == null ? other$customBottomColor != null : !this$customBottomColor.equals(other$customBottomColor)) return false;
        final Object this$customBottomText = this.getCustomBottomText();
        final Object other$customBottomText = other.getCustomBottomText();
        if (this$customBottomText == null ? other$customBottomText != null : !this$customBottomText.equals(other$customBottomText)) return false;
        final Object this$userMapTitle = this.getUserMapTitle();
        final Object other$userMapTitle = other.getUserMapTitle();
        if (this$userMapTitle == null ? other$userMapTitle != null : !this$userMapTitle.equals(other$userMapTitle)) return false;
        final Object this$layerBgColor = this.getLayerBgColor();
        final Object other$layerBgColor = other.getLayerBgColor();
        if (this$layerBgColor == null ? other$layerBgColor != null : !this$layerBgColor.equals(other$layerBgColor)) return false;
        final Object this$wxSkin = this.getWxSkin();
        final Object other$wxSkin = other.getWxSkin();
        if (this$wxSkin == null ? other$wxSkin != null : !this$wxSkin.equals(other$wxSkin)) return false;
        final Object this$nativeCode = this.getNativeCode();
        final Object other$nativeCode = other.getNativeCode();
        if (this$nativeCode == null ? other$nativeCode != null : !this$nativeCode.equals(other$nativeCode)) return false;
        final Object this$regionCode = this.getRegionCode();
        final Object other$regionCode = other.getRegionCode();
        if (this$regionCode == null ? other$regionCode != null : !this$regionCode.equals(other$regionCode)) return false;
        final Object this$minaBgColor = this.getMinaBgColor();
        final Object other$minaBgColor = other.getMinaBgColor();
        if (this$minaBgColor == null ? other$minaBgColor != null : !this$minaBgColor.equals(other$minaBgColor)) return false;
        final Object this$customTopColor2 = this.getCustomTopColor2();
        final Object other$customTopColor2 = other.getCustomTopColor2();
        if (this$customTopColor2 == null ? other$customTopColor2 != null : !this$customTopColor2.equals(other$customTopColor2)) return false;
        final Object this$headlineShow = this.getHeadlineShow();
        final Object other$headlineShow = other.getHeadlineShow();
        if (this$headlineShow == null ? other$headlineShow != null : !this$headlineShow.equals(other$headlineShow)) return false;
        final Object this$mallListCategory = this.getMallListCategory();
        final Object other$mallListCategory = other.getMallListCategory();
        if (this$mallListCategory == null ? other$mallListCategory != null : !this$mallListCategory.equals(other$mallListCategory)) return false;
        final Object this$mallListTag = this.getMallListTag();
        final Object other$mallListTag = other.getMallListTag();
        if (this$mallListTag == null ? other$mallListTag != null : !this$mallListTag.equals(other$mallListTag)) return false;
        final Object this$mallListContact = this.getMallListContact();
        final Object other$mallListContact = other.getMallListContact();
        if (this$mallListContact == null ? other$mallListContact != null : !this$mallListContact.equals(other$mallListContact)) return false;
        final Object this$mallListPrimaryName = this.getMallListPrimaryName();
        final Object other$mallListPrimaryName = other.getMallListPrimaryName();
        if (this$mallListPrimaryName == null ? other$mallListPrimaryName != null : !this$mallListPrimaryName.equals(other$mallListPrimaryName)) return false;
        final Object this$commentType = this.getCommentType();
        final Object other$commentType = other.getCommentType();
        if (this$commentType == null ? other$commentType != null : !this$commentType.equals(other$commentType)) return false;
        final Object this$accessMemberType = this.getAccessMemberType();
        final Object other$accessMemberType = other.getAccessMemberType();
        if (this$accessMemberType == null ? other$accessMemberType != null : !this$accessMemberType.equals(other$accessMemberType)) return false;
        final Object this$minaCopyright = this.getMinaCopyright();
        final Object other$minaCopyright = other.getMinaCopyright();
        if (this$minaCopyright == null ? other$minaCopyright != null : !this$minaCopyright.equals(other$minaCopyright)) return false;
        final Object this$welcomeImg = this.getWelcomeImg();
        final Object other$welcomeImg = other.getWelcomeImg();
        if (this$welcomeImg == null ? other$welcomeImg != null : !this$welcomeImg.equals(other$welcomeImg)) return false;
        final Object this$backgroundImg = this.getBackgroundImg();
        final Object other$backgroundImg = other.getBackgroundImg();
        if (this$backgroundImg == null ? other$backgroundImg != null : !this$backgroundImg.equals(other$backgroundImg)) return false;
        final Object this$homeModules = this.getHomeModules();
        final Object other$homeModules = other.getHomeModules();
        if (this$homeModules == null ? other$homeModules != null : !this$homeModules.equals(other$homeModules)) return false;
        final Object this$chamberGuideTitle = this.getChamberGuideTitle();
        final Object other$chamberGuideTitle = other.getChamberGuideTitle();
        if (this$chamberGuideTitle == null ? other$chamberGuideTitle != null : !this$chamberGuideTitle.equals(other$chamberGuideTitle)) return false;
        final Object this$memberGuideTitle = this.getMemberGuideTitle();
        final Object other$memberGuideTitle = other.getMemberGuideTitle();
        if (this$memberGuideTitle == null ? other$memberGuideTitle != null : !this$memberGuideTitle.equals(other$memberGuideTitle)) return false;
        final Object this$activityTitle = this.getActivityTitle();
        final Object other$activityTitle = other.getActivityTitle();
        if (this$activityTitle == null ? other$activityTitle != null : !this$activityTitle.equals(other$activityTitle)) return false;
        final Object this$latestActivityTitle = this.getLatestActivityTitle();
        final Object other$latestActivityTitle = other.getLatestActivityTitle();
        if (this$latestActivityTitle == null ? other$latestActivityTitle != null : !this$latestActivityTitle.equals(other$latestActivityTitle)) return false;
        final Object this$mapTitle = this.getMapTitle();
        final Object other$mapTitle = other.getMapTitle();
        if (this$mapTitle == null ? other$mapTitle != null : !this$mapTitle.equals(other$mapTitle)) return false;
        final Object this$companyShowTitle = this.getCompanyShowTitle();
        final Object other$companyShowTitle = other.getCompanyShowTitle();
        if (this$companyShowTitle == null ? other$companyShowTitle != null : !this$companyShowTitle.equals(other$companyShowTitle)) return false;
        final Object this$newsTitle = this.getNewsTitle();
        final Object other$newsTitle = other.getNewsTitle();
        if (this$newsTitle == null ? other$newsTitle != null : !this$newsTitle.equals(other$newsTitle)) return false;
        final Object this$wxChannelId = this.getWxChannelId();
        final Object other$wxChannelId = other.getWxChannelId();
        if (this$wxChannelId == null ? other$wxChannelId != null : !this$wxChannelId.equals(other$wxChannelId)) return false;
        final Object this$applyConfig = this.getApplyConfig();
        final Object other$applyConfig = other.getApplyConfig();
        if (this$applyConfig == null ? other$applyConfig != null : !this$applyConfig.equals(other$applyConfig)) return false;
        final Object this$myMenuConfig = this.getMyMenuConfig();
        final Object other$myMenuConfig = other.getMyMenuConfig();
        if (this$myMenuConfig == null ? other$myMenuConfig != null : !this$myMenuConfig.equals(other$myMenuConfig)) return false;
        final Object this$couponConfig = this.getCouponConfig();
        final Object other$couponConfig = other.getCouponConfig();
        if (this$couponConfig == null ? other$couponConfig != null : !this$couponConfig.equals(other$couponConfig)) return false;
        final Object this$memberApplyTips = this.getMemberApplyTips();
        final Object other$memberApplyTips = other.getMemberApplyTips();
        if (this$memberApplyTips == null ? other$memberApplyTips != null : !this$memberApplyTips.equals(other$memberApplyTips)) return false;
        final Object this$searchNavPlaceHolder = this.getSearchNavPlaceHolder();
        final Object other$searchNavPlaceHolder = other.getSearchNavPlaceHolder();
        if (this$searchNavPlaceHolder == null ? other$searchNavPlaceHolder != null : !this$searchNavPlaceHolder.equals(other$searchNavPlaceHolder)) return false;
        final Object this$branchColumnConfig = this.getBranchColumnConfig();
        final Object other$branchColumnConfig = other.getBranchColumnConfig();
        if (this$branchColumnConfig == null ? other$branchColumnConfig != null : !this$branchColumnConfig.equals(other$branchColumnConfig)) return false;
        final Object this$branchCategoryConfig = this.getBranchCategoryConfig();
        final Object other$branchCategoryConfig = other.getBranchCategoryConfig();
        if (this$branchCategoryConfig == null ? other$branchCategoryConfig != null : !this$branchCategoryConfig.equals(other$branchCategoryConfig)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$paymentDescription = this.getPaymentDescription();
        final Object other$paymentDescription = other.getPaymentDescription();
        if (this$paymentDescription == null ? other$paymentDescription != null : !this$paymentDescription.equals(other$paymentDescription)) return false;
        final Object this$mmsRouteSetting = this.getMmsRouteSetting();
        final Object other$mmsRouteSetting = other.getMmsRouteSetting();
        if (this$mmsRouteSetting == null ? other$mmsRouteSetting != null : !this$mmsRouteSetting.equals(other$mmsRouteSetting)) return false;
        final Object this$certConfig = this.getCertConfig();
        final Object other$certConfig = other.getCertConfig();
        if (this$certConfig == null ? other$certConfig != null : !this$certConfig.equals(other$certConfig)) return false;
        final Object this$defaultArea = this.getDefaultArea();
        final Object other$defaultArea = other.getDefaultArea();
        if (this$defaultArea == null ? other$defaultArea != null : !this$defaultArea.equals(other$defaultArea)) return false;
        final Object this$waterMarkConfig = this.getWaterMarkConfig();
        final Object other$waterMarkConfig = other.getWaterMarkConfig();
        if (this$waterMarkConfig == null ? other$waterMarkConfig != null : !this$waterMarkConfig.equals(other$waterMarkConfig)) return false;
        final Object this$classroomTitle = this.getClassroomTitle();
        final Object other$classroomTitle = other.getClassroomTitle();
        if (this$classroomTitle == null ? other$classroomTitle != null : !this$classroomTitle.equals(other$classroomTitle)) return false;
        final Object this$trainingTitle = this.getTrainingTitle();
        final Object other$trainingTitle = other.getTrainingTitle();
        if (this$trainingTitle == null ? other$trainingTitle != null : !this$trainingTitle.equals(other$trainingTitle)) return false;
        final Object this$expertGuideTitle = this.getExpertGuideTitle();
        final Object other$expertGuideTitle = other.getExpertGuideTitle();
        if (this$expertGuideTitle == null ? other$expertGuideTitle != null : !this$expertGuideTitle.equals(other$expertGuideTitle)) return false;
        final Object this$mmsRouteDto = this.getMmsRouteDto();
        final Object other$mmsRouteDto = other.getMmsRouteDto();
        if (this$mmsRouteDto == null ? other$mmsRouteDto != null : !this$mmsRouteDto.equals(other$mmsRouteDto)) return false;
        final Object this$logo = this.getLogo();
        final Object other$logo = other.getLogo();
        if (this$logo == null ? other$logo != null : !this$logo.equals(other$logo)) return false;
        final Object this$purpose = this.getPurpose();
        final Object other$purpose = other.getPurpose();
        if (this$purpose == null ? other$purpose != null : !this$purpose.equals(other$purpose)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ChamberSetting;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $cardType = this.getCardType();
        result = result * PRIME + ($cardType == null ? 43 : $cardType.hashCode());
        final Object $justLookFollow = this.getJustLookFollow();
        result = result * PRIME + ($justLookFollow == null ? 43 : $justLookFollow.hashCode());
        final Object $fileDownloadEnable = this.getFileDownloadEnable();
        result = result * PRIME + ($fileDownloadEnable == null ? 43 : $fileDownloadEnable.hashCode());
        final Object $fileShowAll = this.getFileShowAll();
        result = result * PRIME + ($fileShowAll == null ? 43 : $fileShowAll.hashCode());
        final Object $listCoverMobile = this.getListCoverMobile();
        result = result * PRIME + ($listCoverMobile == null ? 43 : $listCoverMobile.hashCode());
        final Object $showOverActivity = this.getShowOverActivity();
        result = result * PRIME + ($showOverActivity == null ? 43 : $showOverActivity.hashCode());
        final Object $scoreBoardVisibleConfig = this.getScoreBoardVisibleConfig();
        result = result * PRIME + ($scoreBoardVisibleConfig == null ? 43 : $scoreBoardVisibleConfig.hashCode());
        final Object $memberTitle = this.getMemberTitle();
        result = result * PRIME + ($memberTitle == null ? 43 : $memberTitle.hashCode());
        final Object $sessionYears = this.getSessionYears();
        result = result * PRIME + ($sessionYears == null ? 43 : $sessionYears.hashCode());
        final Object $iconShape = this.getIconShape();
        result = result * PRIME + ($iconShape == null ? 43 : $iconShape.hashCode());
        final Object $nativeLevel = this.getNativeLevel();
        result = result * PRIME + ($nativeLevel == null ? 43 : $nativeLevel.hashCode());
        final Object $regionLevel = this.getRegionLevel();
        result = result * PRIME + ($regionLevel == null ? 43 : $regionLevel.hashCode());
        final Object $bgGradient = this.getBgGradient();
        result = result * PRIME + ($bgGradient == null ? 43 : $bgGradient.hashCode());
        final Object $showSliceTitle = this.getShowSliceTitle();
        result = result * PRIME + ($showSliceTitle == null ? 43 : $showSliceTitle.hashCode());
        final Object $minaCardSwitch = this.getMinaCardSwitch();
        result = result * PRIME + ($minaCardSwitch == null ? 43 : $minaCardSwitch.hashCode());
        final Object $supplyLimit = this.getSupplyLimit();
        result = result * PRIME + ($supplyLimit == null ? 43 : $supplyLimit.hashCode());
        final Object $demandLimit = this.getDemandLimit();
        result = result * PRIME + ($demandLimit == null ? 43 : $demandLimit.hashCode());
        final Object $memberProbation = this.getMemberProbation();
        result = result * PRIME + ($memberProbation == null ? 43 : $memberProbation.hashCode());
        final Object $articleNewFlag = this.getArticleNewFlag();
        result = result * PRIME + ($articleNewFlag == null ? 43 : $articleNewFlag.hashCode());
        final Object $mallListBranchShow = this.getMallListBranchShow();
        result = result * PRIME + ($mallListBranchShow == null ? 43 : $mallListBranchShow.hashCode());
        final Object $mallListBranchDivide = this.getMallListBranchDivide();
        result = result * PRIME + ($mallListBranchDivide == null ? 43 : $mallListBranchDivide.hashCode());
        final Object $accessOfferType = this.getAccessOfferType();
        result = result * PRIME + ($accessOfferType == null ? 43 : $accessOfferType.hashCode());
        final Object $allowNonMemberOffer = this.getAllowNonMemberOffer();
        result = result * PRIME + ($allowNonMemberOffer == null ? 43 : $allowNonMemberOffer.hashCode());
        final Object $maxCommitteeOffer = this.getMaxCommitteeOffer();
        result = result * PRIME + ($maxCommitteeOffer == null ? 43 : $maxCommitteeOffer.hashCode());
        final Object $minePageSetting = this.getMinePageSetting();
        result = result * PRIME + ($minePageSetting == null ? 43 : $minePageSetting.hashCode());
        final Object $guideShow = this.getGuideShow();
        result = result * PRIME + ($guideShow == null ? 43 : $guideShow.hashCode());
        final Object $phoneListType = this.getPhoneListType();
        result = result * PRIME + ($phoneListType == null ? 43 : $phoneListType.hashCode());
        final Object $showType = this.getShowType();
        result = result * PRIME + ($showType == null ? 43 : $showType.hashCode());
        final Object $memberFeeChosen = this.getMemberFeeChosen();
        result = result * PRIME + ($memberFeeChosen == null ? 43 : $memberFeeChosen.hashCode());
        final Object $memberFeeYearDynamic = this.getMemberFeeYearDynamic();
        result = result * PRIME + ($memberFeeYearDynamic == null ? 43 : $memberFeeYearDynamic.hashCode());
        final Object $memberFeeNaturalYearCurrentOnly = this.getMemberFeeNaturalYearCurrentOnly();
        result = result * PRIME + ($memberFeeNaturalYearCurrentOnly == null ? 43 : $memberFeeNaturalYearCurrentOnly.hashCode());
        final Object $memberCertTemplate = this.getMemberCertTemplate();
        result = result * PRIME + ($memberCertTemplate == null ? 43 : $memberCertTemplate.hashCode());
        final Object $serviceShowType = this.getServiceShowType();
        result = result * PRIME + ($serviceShowType == null ? 43 : $serviceShowType.hashCode());
        final Object $applyTypeConfig = this.getApplyTypeConfig();
        result = result * PRIME + ($applyTypeConfig == null ? 43 : $applyTypeConfig.hashCode());
        final Object $defaultPersonalCert = this.getDefaultPersonalCert();
        result = result * PRIME + ($defaultPersonalCert == null ? 43 : $defaultPersonalCert.hashCode());
        final Object $defaultCompanyCert = this.getDefaultCompanyCert();
        result = result * PRIME + ($defaultCompanyCert == null ? 43 : $defaultCompanyCert.hashCode());
        final Object $openBehalfApply = this.getOpenBehalfApply();
        result = result * PRIME + ($openBehalfApply == null ? 43 : $openBehalfApply.hashCode());
        final Object $hideViews = this.getHideViews();
        result = result * PRIME + ($hideViews == null ? 43 : $hideViews.hashCode());
        final Object $mmsLoginConfig = this.getMmsLoginConfig();
        result = result * PRIME + ($mmsLoginConfig == null ? 43 : $mmsLoginConfig.hashCode());
        final Object $mmsImproveType = this.getMmsImproveType();
        result = result * PRIME + ($mmsImproveType == null ? 43 : $mmsImproveType.hashCode());
        final Object $homeSlideNum = this.getHomeSlideNum();
        result = result * PRIME + ($homeSlideNum == null ? 43 : $homeSlideNum.hashCode());
        final Object $supportOverseasUser = this.getSupportOverseasUser();
        result = result * PRIME + ($supportOverseasUser == null ? 43 : $supportOverseasUser.hashCode());
        final Object $showBottomNewsTab = this.getShowBottomNewsTab();
        result = result * PRIME + ($showBottomNewsTab == null ? 43 : $showBottomNewsTab.hashCode());
        final Object $showBottomActivityTab = this.getShowBottomActivityTab();
        result = result * PRIME + ($showBottomActivityTab == null ? 43 : $showBottomActivityTab.hashCode());
        final Object $sharedMemberNoRule = this.getSharedMemberNoRule();
        result = result * PRIME + ($sharedMemberNoRule == null ? 43 : $sharedMemberNoRule.hashCode());
        final Object $companyShowStyleType = this.getCompanyShowStyleType();
        result = result * PRIME + ($companyShowStyleType == null ? 43 : $companyShowStyleType.hashCode());
        final Object $exchangeCardEnable = this.getExchangeCardEnable();
        result = result * PRIME + ($exchangeCardEnable == null ? 43 : $exchangeCardEnable.hashCode());
        final Object $showMemberCount = this.getShowMemberCount();
        result = result * PRIME + ($showMemberCount == null ? 43 : $showMemberCount.hashCode());
        final Object $autoInvoice = this.getAutoInvoice();
        result = result * PRIME + ($autoInvoice == null ? 43 : $autoInvoice.hashCode());
        final Object $adDesc = this.getAdDesc();
        result = result * PRIME + ($adDesc == null ? 43 : $adDesc.hashCode());
        final Object $cardLogo = this.getCardLogo();
        result = result * PRIME + ($cardLogo == null ? 43 : $cardLogo.hashCode());
        final Object $customTopColor = this.getCustomTopColor();
        result = result * PRIME + ($customTopColor == null ? 43 : $customTopColor.hashCode());
        final Object $customBottomColor = this.getCustomBottomColor();
        result = result * PRIME + ($customBottomColor == null ? 43 : $customBottomColor.hashCode());
        final Object $customBottomText = this.getCustomBottomText();
        result = result * PRIME + ($customBottomText == null ? 43 : $customBottomText.hashCode());
        final Object $userMapTitle = this.getUserMapTitle();
        result = result * PRIME + ($userMapTitle == null ? 43 : $userMapTitle.hashCode());
        final Object $layerBgColor = this.getLayerBgColor();
        result = result * PRIME + ($layerBgColor == null ? 43 : $layerBgColor.hashCode());
        final Object $wxSkin = this.getWxSkin();
        result = result * PRIME + ($wxSkin == null ? 43 : $wxSkin.hashCode());
        final Object $nativeCode = this.getNativeCode();
        result = result * PRIME + ($nativeCode == null ? 43 : $nativeCode.hashCode());
        final Object $regionCode = this.getRegionCode();
        result = result * PRIME + ($regionCode == null ? 43 : $regionCode.hashCode());
        final Object $minaBgColor = this.getMinaBgColor();
        result = result * PRIME + ($minaBgColor == null ? 43 : $minaBgColor.hashCode());
        final Object $customTopColor2 = this.getCustomTopColor2();
        result = result * PRIME + ($customTopColor2 == null ? 43 : $customTopColor2.hashCode());
        final Object $headlineShow = this.getHeadlineShow();
        result = result * PRIME + ($headlineShow == null ? 43 : $headlineShow.hashCode());
        final Object $mallListCategory = this.getMallListCategory();
        result = result * PRIME + ($mallListCategory == null ? 43 : $mallListCategory.hashCode());
        final Object $mallListTag = this.getMallListTag();
        result = result * PRIME + ($mallListTag == null ? 43 : $mallListTag.hashCode());
        final Object $mallListContact = this.getMallListContact();
        result = result * PRIME + ($mallListContact == null ? 43 : $mallListContact.hashCode());
        final Object $mallListPrimaryName = this.getMallListPrimaryName();
        result = result * PRIME + ($mallListPrimaryName == null ? 43 : $mallListPrimaryName.hashCode());
        final Object $commentType = this.getCommentType();
        result = result * PRIME + ($commentType == null ? 43 : $commentType.hashCode());
        final Object $accessMemberType = this.getAccessMemberType();
        result = result * PRIME + ($accessMemberType == null ? 43 : $accessMemberType.hashCode());
        final Object $minaCopyright = this.getMinaCopyright();
        result = result * PRIME + ($minaCopyright == null ? 43 : $minaCopyright.hashCode());
        final Object $welcomeImg = this.getWelcomeImg();
        result = result * PRIME + ($welcomeImg == null ? 43 : $welcomeImg.hashCode());
        final Object $backgroundImg = this.getBackgroundImg();
        result = result * PRIME + ($backgroundImg == null ? 43 : $backgroundImg.hashCode());
        final Object $homeModules = this.getHomeModules();
        result = result * PRIME + ($homeModules == null ? 43 : $homeModules.hashCode());
        final Object $chamberGuideTitle = this.getChamberGuideTitle();
        result = result * PRIME + ($chamberGuideTitle == null ? 43 : $chamberGuideTitle.hashCode());
        final Object $memberGuideTitle = this.getMemberGuideTitle();
        result = result * PRIME + ($memberGuideTitle == null ? 43 : $memberGuideTitle.hashCode());
        final Object $activityTitle = this.getActivityTitle();
        result = result * PRIME + ($activityTitle == null ? 43 : $activityTitle.hashCode());
        final Object $latestActivityTitle = this.getLatestActivityTitle();
        result = result * PRIME + ($latestActivityTitle == null ? 43 : $latestActivityTitle.hashCode());
        final Object $mapTitle = this.getMapTitle();
        result = result * PRIME + ($mapTitle == null ? 43 : $mapTitle.hashCode());
        final Object $companyShowTitle = this.getCompanyShowTitle();
        result = result * PRIME + ($companyShowTitle == null ? 43 : $companyShowTitle.hashCode());
        final Object $newsTitle = this.getNewsTitle();
        result = result * PRIME + ($newsTitle == null ? 43 : $newsTitle.hashCode());
        final Object $wxChannelId = this.getWxChannelId();
        result = result * PRIME + ($wxChannelId == null ? 43 : $wxChannelId.hashCode());
        final Object $applyConfig = this.getApplyConfig();
        result = result * PRIME + ($applyConfig == null ? 43 : $applyConfig.hashCode());
        final Object $myMenuConfig = this.getMyMenuConfig();
        result = result * PRIME + ($myMenuConfig == null ? 43 : $myMenuConfig.hashCode());
        final Object $couponConfig = this.getCouponConfig();
        result = result * PRIME + ($couponConfig == null ? 43 : $couponConfig.hashCode());
        final Object $memberApplyTips = this.getMemberApplyTips();
        result = result * PRIME + ($memberApplyTips == null ? 43 : $memberApplyTips.hashCode());
        final Object $searchNavPlaceHolder = this.getSearchNavPlaceHolder();
        result = result * PRIME + ($searchNavPlaceHolder == null ? 43 : $searchNavPlaceHolder.hashCode());
        final Object $branchColumnConfig = this.getBranchColumnConfig();
        result = result * PRIME + ($branchColumnConfig == null ? 43 : $branchColumnConfig.hashCode());
        final Object $branchCategoryConfig = this.getBranchCategoryConfig();
        result = result * PRIME + ($branchCategoryConfig == null ? 43 : $branchCategoryConfig.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $paymentDescription = this.getPaymentDescription();
        result = result * PRIME + ($paymentDescription == null ? 43 : $paymentDescription.hashCode());
        final Object $mmsRouteSetting = this.getMmsRouteSetting();
        result = result * PRIME + ($mmsRouteSetting == null ? 43 : $mmsRouteSetting.hashCode());
        final Object $certConfig = this.getCertConfig();
        result = result * PRIME + ($certConfig == null ? 43 : $certConfig.hashCode());
        final Object $defaultArea = this.getDefaultArea();
        result = result * PRIME + ($defaultArea == null ? 43 : $defaultArea.hashCode());
        final Object $waterMarkConfig = this.getWaterMarkConfig();
        result = result * PRIME + ($waterMarkConfig == null ? 43 : $waterMarkConfig.hashCode());
        final Object $classroomTitle = this.getClassroomTitle();
        result = result * PRIME + ($classroomTitle == null ? 43 : $classroomTitle.hashCode());
        final Object $trainingTitle = this.getTrainingTitle();
        result = result * PRIME + ($trainingTitle == null ? 43 : $trainingTitle.hashCode());
        final Object $expertGuideTitle = this.getExpertGuideTitle();
        result = result * PRIME + ($expertGuideTitle == null ? 43 : $expertGuideTitle.hashCode());
        final Object $mmsRouteDto = this.getMmsRouteDto();
        result = result * PRIME + ($mmsRouteDto == null ? 43 : $mmsRouteDto.hashCode());
        final Object $logo = this.getLogo();
        result = result * PRIME + ($logo == null ? 43 : $logo.hashCode());
        final Object $purpose = this.getPurpose();
        result = result * PRIME + ($purpose == null ? 43 : $purpose.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ChamberSetting(id=" + this.getId() + ", shId=" + this.getShId() + ", adDesc=" + this.getAdDesc() + ", cardType=" + this.getCardType() + ", cardLogo=" + this.getCardLogo() + ", customTopColor=" + this.getCustomTopColor() + ", customBottomColor=" + this.getCustomBottomColor() + ", customBottomText=" + this.getCustomBottomText() + ", userMapTitle=" + this.getUserMapTitle() + ", layerBgColor=" + this.getLayerBgColor() + ", justLookFollow=" + this.getJustLookFollow() + ", fileDownloadEnable=" + this.getFileDownloadEnable() + ", fileShowAll=" + this.getFileShowAll() + ", listCoverMobile=" + this.getListCoverMobile() + ", showOverActivity=" + this.getShowOverActivity() + ", scoreBoardVisibleConfig=" + this.getScoreBoardVisibleConfig() + ", memberTitle=" + this.getMemberTitle() + ", sessionYears=" + this.getSessionYears() + ", iconShape=" + this.getIconShape() + ", wxSkin=" + this.getWxSkin() + ", nativeLevel=" + this.getNativeLevel() + ", nativeCode=" + this.getNativeCode() + ", regionCode=" + this.getRegionCode() + ", regionLevel=" + this.getRegionLevel() + ", minaBgColor=" + this.getMinaBgColor() + ", bgGradient=" + this.getBgGradient() + ", showSliceTitle=" + this.getShowSliceTitle() + ", customTopColor2=" + this.getCustomTopColor2() + ", minaCardSwitch=" + this.getMinaCardSwitch() + ", supplyLimit=" + this.getSupplyLimit() + ", demandLimit=" + this.getDemandLimit() + ", memberProbation=" + this.getMemberProbation() + ", articleNewFlag=" + this.getArticleNewFlag() + ", headlineShow=" + this.getHeadlineShow() + ", mallListCategory=" + this.getMallListCategory() + ", mallListTag=" + this.getMallListTag() + ", mallListContact=" + this.getMallListContact() + ", mallListPrimaryName=" + this.getMallListPrimaryName() + ", mallListBranchShow=" + this.getMallListBranchShow() + ", mallListBranchDivide=" + this.getMallListBranchDivide() + ", commentType=" + this.getCommentType() + ", accessMemberType=" + this.getAccessMemberType() + ", accessOfferType=" + this.getAccessOfferType() + ", allowNonMemberOffer=" + this.getAllowNonMemberOffer() + ", maxCommitteeOffer=" + this.getMaxCommitteeOffer() + ", minePageSetting=" + this.getMinePageSetting() + ", guideShow=" + this.getGuideShow() + ", minaCopyright=" + this.getMinaCopyright() + ", welcomeImg=" + this.getWelcomeImg() + ", backgroundImg=" + this.getBackgroundImg() + ", homeModules=" + this.getHomeModules() + ", chamberGuideTitle=" + this.getChamberGuideTitle() + ", memberGuideTitle=" + this.getMemberGuideTitle() + ", activityTitle=" + this.getActivityTitle() + ", latestActivityTitle=" + this.getLatestActivityTitle() + ", mapTitle=" + this.getMapTitle() + ", companyShowTitle=" + this.getCompanyShowTitle() + ", phoneListType=" + this.getPhoneListType() + ", newsTitle=" + this.getNewsTitle() + ", wxChannelId=" + this.getWxChannelId() + ", showType=" + this.getShowType() + ", applyConfig=" + this.getApplyConfig() + ", myMenuConfig=" + this.getMyMenuConfig() + ", couponConfig=" + this.getCouponConfig() + ", memberFeeChosen=" + this.getMemberFeeChosen() + ", memberFeeYearDynamic=" + this.getMemberFeeYearDynamic() + ", memberFeeNaturalYearCurrentOnly=" + this.getMemberFeeNaturalYearCurrentOnly() + ", memberCertTemplate=" + this.getMemberCertTemplate() + ", serviceShowType=" + this.getServiceShowType() + ", memberApplyTips=" + this.getMemberApplyTips() + ", searchNavPlaceHolder=" + this.getSearchNavPlaceHolder() + ", branchColumnConfig=" + this.getBranchColumnConfig() + ", branchCategoryConfig=" + this.getBranchCategoryConfig() + ", applyTypeConfig=" + this.getApplyTypeConfig() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", paymentDescription=" + this.getPaymentDescription() + ", defaultPersonalCert=" + this.getDefaultPersonalCert() + ", defaultCompanyCert=" + this.getDefaultCompanyCert() + ", openBehalfApply=" + this.getOpenBehalfApply() + ", hideViews=" + this.getHideViews() + ", mmsRouteSetting=" + this.getMmsRouteSetting() + ", mmsLoginConfig=" + this.getMmsLoginConfig() + ", mmsImproveType=" + this.getMmsImproveType() + ", certConfig=" + this.getCertConfig() + ", homeSlideNum=" + this.getHomeSlideNum() + ", supportOverseasUser=" + this.getSupportOverseasUser() + ", defaultArea=" + this.getDefaultArea() + ", waterMarkConfig=" + this.getWaterMarkConfig() + ", showBottomNewsTab=" + this.getShowBottomNewsTab() + ", showBottomActivityTab=" + this.getShowBottomActivityTab() + ", classroomTitle=" + this.getClassroomTitle() + ", trainingTitle=" + this.getTrainingTitle() + ", expertGuideTitle=" + this.getExpertGuideTitle() + ", sharedMemberNoRule=" + this.getSharedMemberNoRule() + ", companyShowStyleType=" + this.getCompanyShowStyleType() + ", exchangeCardEnable=" + this.getExchangeCardEnable() + ", showMemberCount=" + this.getShowMemberCount() + ", mmsRouteDto=" + this.getMmsRouteDto() + ", autoInvoice=" + this.getAutoInvoice() + ", logo=" + this.getLogo() + ", purpose=" + this.getPurpose() + ")";
    }
}
