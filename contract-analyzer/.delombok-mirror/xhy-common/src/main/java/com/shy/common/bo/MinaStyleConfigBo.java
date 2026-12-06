package com.shy.common.bo;

import javax.persistence.Transient;
import java.io.Serializable;
import java.util.Date;

public class MinaStyleConfigBo implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * shId
     */
    private Integer id;
    /**
     * 企业展示申请描述
     */
    private String adDesc;
    /**
     * 广告位展现形式 1 水平滚动 2 上下铺开
     */
    private Integer adShowType;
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
    /**
     * 小程序顶部背景色渐变开关
     */
    private Boolean bgGradient;
    /**
     * 是否展示小程序首页轮播标题 1展示 0不展示
     */
    private Boolean showSliceTitle;
    /**
     * 小程序自定义顶部颜色
     */
    private String customTopColor;
    /**
     * 小程序顶部背景色渐变终止色
     */
    private String customTopColor2;
    /**
     * 小程序自定义底部颜色
     */
    private String customBottomColor;
    /**
     * 底部按钮文字，逗号分隔
     */
    private String customBottomText;
    /**
     * 小程序界面背景颜色配置
     */
    private String layerBgColor;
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
     * 风采概况是否展示
     */
    private Boolean guideShow;
    private String chamberGuideTitle;
    private String memberGuideTitle;
    private String newsTitle;
    /**
     * 首页活动标题
     */
    private String activityTitle;
    /**
     * 首页显示的置顶+最新活动的标题
     */
    private String latestActivityTitle;
    /**
     * 小程序首页地图标题
     */
    private String mapTitle;
    /**
     * 小程序首页企业展示标题
     */
    private String companyShowTitle;
    /**
     * 页面底色
     */
    private String minaBgColor;
    /**
     * 小程序首页卡片阴影开关
     */
    private Boolean minaCardSwitch;
    /**
     * 首页搜索栏默认提示内容
     */
    private String searchNavPlaceHolder;
    /**
     * 显示的轮播图数量
     */
    private Integer homeSlideNum;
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
     * 企业展示样式类型 0 小图展示 1 大图展示
     */
    private Integer companyShowStyleType;
    /**
     * 小程序版权
     */
    private String minaCopyright;
    /**
     * 小程序展示已结束的活动
     */
    private Boolean showOverActivity;
    /**
     * 活动详情是否显示结束时间
     */
    private Boolean showActivityEndTime;
    /**
     * 文章是否展示栏目名称
     */
    private Boolean showArticleCategory;
    /**
     * 展示新闻已读人员
     */
    private Boolean showArticleViews;
    /**
     * 我的页面配置
     */
    private Integer minePageSetting;
    /**
     * 会员地图名称
     */
    private String userMapTitle;
    /**
     * 小程序我的菜单配置
     */
    private String myMenuConfig;
    /**
     * 小程序界面中 积分排行榜的显示配置
     * 2 是否显示贡献积分榜
     * 1 是否显示活跃积分榜
     */
    private Integer scoreBoardVisibleConfig;
    /**
     * 服务窗口展示方式  1-服务列表 2-分类层级
     */
    private Integer serviceShowType;
    private Date createTime;
    private Date updateTime;
    /**
     * 最新供求标题
     */
    private String latestSupplyTitle;
    @Transient
    private Integer shId;

    public Integer getId() {
        return id == null ? shId : id;
    }

    public MinaStyleConfigBo() {
    }

    /**
     * 企业展示申请描述
     */
    public String getAdDesc() {
        return this.adDesc;
    }

    /**
     * 广告位展现形式 1 水平滚动 2 上下铺开
     */
    public Integer getAdShowType() {
        return this.adShowType;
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

    /**
     * 小程序顶部背景色渐变开关
     */
    public Boolean getBgGradient() {
        return this.bgGradient;
    }

    /**
     * 是否展示小程序首页轮播标题 1展示 0不展示
     */
    public Boolean getShowSliceTitle() {
        return this.showSliceTitle;
    }

    /**
     * 小程序自定义顶部颜色
     */
    public String getCustomTopColor() {
        return this.customTopColor;
    }

    /**
     * 小程序顶部背景色渐变终止色
     */
    public String getCustomTopColor2() {
        return this.customTopColor2;
    }

    /**
     * 小程序自定义底部颜色
     */
    public String getCustomBottomColor() {
        return this.customBottomColor;
    }

    /**
     * 底部按钮文字，逗号分隔
     */
    public String getCustomBottomText() {
        return this.customBottomText;
    }

    /**
     * 小程序界面背景颜色配置
     */
    public String getLayerBgColor() {
        return this.layerBgColor;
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
     * 风采概况是否展示
     */
    public Boolean getGuideShow() {
        return this.guideShow;
    }

    public String getChamberGuideTitle() {
        return this.chamberGuideTitle;
    }

    public String getMemberGuideTitle() {
        return this.memberGuideTitle;
    }

    public String getNewsTitle() {
        return this.newsTitle;
    }

    /**
     * 首页活动标题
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
     * 小程序首页地图标题
     */
    public String getMapTitle() {
        return this.mapTitle;
    }

    /**
     * 小程序首页企业展示标题
     */
    public String getCompanyShowTitle() {
        return this.companyShowTitle;
    }

    /**
     * 页面底色
     */
    public String getMinaBgColor() {
        return this.minaBgColor;
    }

    /**
     * 小程序首页卡片阴影开关
     */
    public Boolean getMinaCardSwitch() {
        return this.minaCardSwitch;
    }

    /**
     * 首页搜索栏默认提示内容
     */
    public String getSearchNavPlaceHolder() {
        return this.searchNavPlaceHolder;
    }

    /**
     * 显示的轮播图数量
     */
    public Integer getHomeSlideNum() {
        return this.homeSlideNum;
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
     * 企业展示样式类型 0 小图展示 1 大图展示
     */
    public Integer getCompanyShowStyleType() {
        return this.companyShowStyleType;
    }

    /**
     * 小程序版权
     */
    public String getMinaCopyright() {
        return this.minaCopyright;
    }

    /**
     * 小程序展示已结束的活动
     */
    public Boolean getShowOverActivity() {
        return this.showOverActivity;
    }

    /**
     * 活动详情是否显示结束时间
     */
    public Boolean getShowActivityEndTime() {
        return this.showActivityEndTime;
    }

    /**
     * 文章是否展示栏目名称
     */
    public Boolean getShowArticleCategory() {
        return this.showArticleCategory;
    }

    /**
     * 展示新闻已读人员
     */
    public Boolean getShowArticleViews() {
        return this.showArticleViews;
    }

    /**
     * 我的页面配置
     */
    public Integer getMinePageSetting() {
        return this.minePageSetting;
    }

    /**
     * 会员地图名称
     */
    public String getUserMapTitle() {
        return this.userMapTitle;
    }

    /**
     * 小程序我的菜单配置
     */
    public String getMyMenuConfig() {
        return this.myMenuConfig;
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
     * 服务窗口展示方式  1-服务列表 2-分类层级
     */
    public Integer getServiceShowType() {
        return this.serviceShowType;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 最新供求标题
     */
    public String getLatestSupplyTitle() {
        return this.latestSupplyTitle;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * shId
     */
    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 企业展示申请描述
     */
    public void setAdDesc(final String adDesc) {
        this.adDesc = adDesc;
    }

    /**
     * 广告位展现形式 1 水平滚动 2 上下铺开
     */
    public void setAdShowType(final Integer adShowType) {
        this.adShowType = adShowType;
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

    /**
     * 小程序顶部背景色渐变开关
     */
    public void setBgGradient(final Boolean bgGradient) {
        this.bgGradient = bgGradient;
    }

    /**
     * 是否展示小程序首页轮播标题 1展示 0不展示
     */
    public void setShowSliceTitle(final Boolean showSliceTitle) {
        this.showSliceTitle = showSliceTitle;
    }

    /**
     * 小程序自定义顶部颜色
     */
    public void setCustomTopColor(final String customTopColor) {
        this.customTopColor = customTopColor;
    }

    /**
     * 小程序顶部背景色渐变终止色
     */
    public void setCustomTopColor2(final String customTopColor2) {
        this.customTopColor2 = customTopColor2;
    }

    /**
     * 小程序自定义底部颜色
     */
    public void setCustomBottomColor(final String customBottomColor) {
        this.customBottomColor = customBottomColor;
    }

    /**
     * 底部按钮文字，逗号分隔
     */
    public void setCustomBottomText(final String customBottomText) {
        this.customBottomText = customBottomText;
    }

    /**
     * 小程序界面背景颜色配置
     */
    public void setLayerBgColor(final String layerBgColor) {
        this.layerBgColor = layerBgColor;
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
     * 风采概况是否展示
     */
    public void setGuideShow(final Boolean guideShow) {
        this.guideShow = guideShow;
    }

    public void setChamberGuideTitle(final String chamberGuideTitle) {
        this.chamberGuideTitle = chamberGuideTitle;
    }

    public void setMemberGuideTitle(final String memberGuideTitle) {
        this.memberGuideTitle = memberGuideTitle;
    }

    public void setNewsTitle(final String newsTitle) {
        this.newsTitle = newsTitle;
    }

    /**
     * 首页活动标题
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
     * 小程序首页地图标题
     */
    public void setMapTitle(final String mapTitle) {
        this.mapTitle = mapTitle;
    }

    /**
     * 小程序首页企业展示标题
     */
    public void setCompanyShowTitle(final String companyShowTitle) {
        this.companyShowTitle = companyShowTitle;
    }

    /**
     * 页面底色
     */
    public void setMinaBgColor(final String minaBgColor) {
        this.minaBgColor = minaBgColor;
    }

    /**
     * 小程序首页卡片阴影开关
     */
    public void setMinaCardSwitch(final Boolean minaCardSwitch) {
        this.minaCardSwitch = minaCardSwitch;
    }

    /**
     * 首页搜索栏默认提示内容
     */
    public void setSearchNavPlaceHolder(final String searchNavPlaceHolder) {
        this.searchNavPlaceHolder = searchNavPlaceHolder;
    }

    /**
     * 显示的轮播图数量
     */
    public void setHomeSlideNum(final Integer homeSlideNum) {
        this.homeSlideNum = homeSlideNum;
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
     * 企业展示样式类型 0 小图展示 1 大图展示
     */
    public void setCompanyShowStyleType(final Integer companyShowStyleType) {
        this.companyShowStyleType = companyShowStyleType;
    }

    /**
     * 小程序版权
     */
    public void setMinaCopyright(final String minaCopyright) {
        this.minaCopyright = minaCopyright;
    }

    /**
     * 小程序展示已结束的活动
     */
    public void setShowOverActivity(final Boolean showOverActivity) {
        this.showOverActivity = showOverActivity;
    }

    /**
     * 活动详情是否显示结束时间
     */
    public void setShowActivityEndTime(final Boolean showActivityEndTime) {
        this.showActivityEndTime = showActivityEndTime;
    }

    /**
     * 文章是否展示栏目名称
     */
    public void setShowArticleCategory(final Boolean showArticleCategory) {
        this.showArticleCategory = showArticleCategory;
    }

    /**
     * 展示新闻已读人员
     */
    public void setShowArticleViews(final Boolean showArticleViews) {
        this.showArticleViews = showArticleViews;
    }

    /**
     * 我的页面配置
     */
    public void setMinePageSetting(final Integer minePageSetting) {
        this.minePageSetting = minePageSetting;
    }

    /**
     * 会员地图名称
     */
    public void setUserMapTitle(final String userMapTitle) {
        this.userMapTitle = userMapTitle;
    }

    /**
     * 小程序我的菜单配置
     */
    public void setMyMenuConfig(final String myMenuConfig) {
        this.myMenuConfig = myMenuConfig;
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
     * 服务窗口展示方式  1-服务列表 2-分类层级
     */
    public void setServiceShowType(final Integer serviceShowType) {
        this.serviceShowType = serviceShowType;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 最新供求标题
     */
    public void setLatestSupplyTitle(final String latestSupplyTitle) {
        this.latestSupplyTitle = latestSupplyTitle;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MinaStyleConfigBo)) return false;
        final MinaStyleConfigBo other = (MinaStyleConfigBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$adShowType = this.getAdShowType();
        final Object other$adShowType = other.getAdShowType();
        if (this$adShowType == null ? other$adShowType != null : !this$adShowType.equals(other$adShowType)) return false;
        final Object this$memberTitle = this.getMemberTitle();
        final Object other$memberTitle = other.getMemberTitle();
        if (this$memberTitle == null ? other$memberTitle != null : !this$memberTitle.equals(other$memberTitle)) return false;
        final Object this$iconShape = this.getIconShape();
        final Object other$iconShape = other.getIconShape();
        if (this$iconShape == null ? other$iconShape != null : !this$iconShape.equals(other$iconShape)) return false;
        final Object this$bgGradient = this.getBgGradient();
        final Object other$bgGradient = other.getBgGradient();
        if (this$bgGradient == null ? other$bgGradient != null : !this$bgGradient.equals(other$bgGradient)) return false;
        final Object this$showSliceTitle = this.getShowSliceTitle();
        final Object other$showSliceTitle = other.getShowSliceTitle();
        if (this$showSliceTitle == null ? other$showSliceTitle != null : !this$showSliceTitle.equals(other$showSliceTitle)) return false;
        final Object this$guideShow = this.getGuideShow();
        final Object other$guideShow = other.getGuideShow();
        if (this$guideShow == null ? other$guideShow != null : !this$guideShow.equals(other$guideShow)) return false;
        final Object this$minaCardSwitch = this.getMinaCardSwitch();
        final Object other$minaCardSwitch = other.getMinaCardSwitch();
        if (this$minaCardSwitch == null ? other$minaCardSwitch != null : !this$minaCardSwitch.equals(other$minaCardSwitch)) return false;
        final Object this$homeSlideNum = this.getHomeSlideNum();
        final Object other$homeSlideNum = other.getHomeSlideNum();
        if (this$homeSlideNum == null ? other$homeSlideNum != null : !this$homeSlideNum.equals(other$homeSlideNum)) return false;
        final Object this$showBottomNewsTab = this.getShowBottomNewsTab();
        final Object other$showBottomNewsTab = other.getShowBottomNewsTab();
        if (this$showBottomNewsTab == null ? other$showBottomNewsTab != null : !this$showBottomNewsTab.equals(other$showBottomNewsTab)) return false;
        final Object this$showBottomActivityTab = this.getShowBottomActivityTab();
        final Object other$showBottomActivityTab = other.getShowBottomActivityTab();
        if (this$showBottomActivityTab == null ? other$showBottomActivityTab != null : !this$showBottomActivityTab.equals(other$showBottomActivityTab)) return false;
        final Object this$companyShowStyleType = this.getCompanyShowStyleType();
        final Object other$companyShowStyleType = other.getCompanyShowStyleType();
        if (this$companyShowStyleType == null ? other$companyShowStyleType != null : !this$companyShowStyleType.equals(other$companyShowStyleType)) return false;
        final Object this$showOverActivity = this.getShowOverActivity();
        final Object other$showOverActivity = other.getShowOverActivity();
        if (this$showOverActivity == null ? other$showOverActivity != null : !this$showOverActivity.equals(other$showOverActivity)) return false;
        final Object this$showActivityEndTime = this.getShowActivityEndTime();
        final Object other$showActivityEndTime = other.getShowActivityEndTime();
        if (this$showActivityEndTime == null ? other$showActivityEndTime != null : !this$showActivityEndTime.equals(other$showActivityEndTime)) return false;
        final Object this$showArticleCategory = this.getShowArticleCategory();
        final Object other$showArticleCategory = other.getShowArticleCategory();
        if (this$showArticleCategory == null ? other$showArticleCategory != null : !this$showArticleCategory.equals(other$showArticleCategory)) return false;
        final Object this$showArticleViews = this.getShowArticleViews();
        final Object other$showArticleViews = other.getShowArticleViews();
        if (this$showArticleViews == null ? other$showArticleViews != null : !this$showArticleViews.equals(other$showArticleViews)) return false;
        final Object this$minePageSetting = this.getMinePageSetting();
        final Object other$minePageSetting = other.getMinePageSetting();
        if (this$minePageSetting == null ? other$minePageSetting != null : !this$minePageSetting.equals(other$minePageSetting)) return false;
        final Object this$scoreBoardVisibleConfig = this.getScoreBoardVisibleConfig();
        final Object other$scoreBoardVisibleConfig = other.getScoreBoardVisibleConfig();
        if (this$scoreBoardVisibleConfig == null ? other$scoreBoardVisibleConfig != null : !this$scoreBoardVisibleConfig.equals(other$scoreBoardVisibleConfig)) return false;
        final Object this$serviceShowType = this.getServiceShowType();
        final Object other$serviceShowType = other.getServiceShowType();
        if (this$serviceShowType == null ? other$serviceShowType != null : !this$serviceShowType.equals(other$serviceShowType)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$adDesc = this.getAdDesc();
        final Object other$adDesc = other.getAdDesc();
        if (this$adDesc == null ? other$adDesc != null : !this$adDesc.equals(other$adDesc)) return false;
        final Object this$wxSkin = this.getWxSkin();
        final Object other$wxSkin = other.getWxSkin();
        if (this$wxSkin == null ? other$wxSkin != null : !this$wxSkin.equals(other$wxSkin)) return false;
        final Object this$customTopColor = this.getCustomTopColor();
        final Object other$customTopColor = other.getCustomTopColor();
        if (this$customTopColor == null ? other$customTopColor != null : !this$customTopColor.equals(other$customTopColor)) return false;
        final Object this$customTopColor2 = this.getCustomTopColor2();
        final Object other$customTopColor2 = other.getCustomTopColor2();
        if (this$customTopColor2 == null ? other$customTopColor2 != null : !this$customTopColor2.equals(other$customTopColor2)) return false;
        final Object this$customBottomColor = this.getCustomBottomColor();
        final Object other$customBottomColor = other.getCustomBottomColor();
        if (this$customBottomColor == null ? other$customBottomColor != null : !this$customBottomColor.equals(other$customBottomColor)) return false;
        final Object this$customBottomText = this.getCustomBottomText();
        final Object other$customBottomText = other.getCustomBottomText();
        if (this$customBottomText == null ? other$customBottomText != null : !this$customBottomText.equals(other$customBottomText)) return false;
        final Object this$layerBgColor = this.getLayerBgColor();
        final Object other$layerBgColor = other.getLayerBgColor();
        if (this$layerBgColor == null ? other$layerBgColor != null : !this$layerBgColor.equals(other$layerBgColor)) return false;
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
        final Object this$newsTitle = this.getNewsTitle();
        final Object other$newsTitle = other.getNewsTitle();
        if (this$newsTitle == null ? other$newsTitle != null : !this$newsTitle.equals(other$newsTitle)) return false;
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
        final Object this$minaBgColor = this.getMinaBgColor();
        final Object other$minaBgColor = other.getMinaBgColor();
        if (this$minaBgColor == null ? other$minaBgColor != null : !this$minaBgColor.equals(other$minaBgColor)) return false;
        final Object this$searchNavPlaceHolder = this.getSearchNavPlaceHolder();
        final Object other$searchNavPlaceHolder = other.getSearchNavPlaceHolder();
        if (this$searchNavPlaceHolder == null ? other$searchNavPlaceHolder != null : !this$searchNavPlaceHolder.equals(other$searchNavPlaceHolder)) return false;
        final Object this$classroomTitle = this.getClassroomTitle();
        final Object other$classroomTitle = other.getClassroomTitle();
        if (this$classroomTitle == null ? other$classroomTitle != null : !this$classroomTitle.equals(other$classroomTitle)) return false;
        final Object this$trainingTitle = this.getTrainingTitle();
        final Object other$trainingTitle = other.getTrainingTitle();
        if (this$trainingTitle == null ? other$trainingTitle != null : !this$trainingTitle.equals(other$trainingTitle)) return false;
        final Object this$expertGuideTitle = this.getExpertGuideTitle();
        final Object other$expertGuideTitle = other.getExpertGuideTitle();
        if (this$expertGuideTitle == null ? other$expertGuideTitle != null : !this$expertGuideTitle.equals(other$expertGuideTitle)) return false;
        final Object this$minaCopyright = this.getMinaCopyright();
        final Object other$minaCopyright = other.getMinaCopyright();
        if (this$minaCopyright == null ? other$minaCopyright != null : !this$minaCopyright.equals(other$minaCopyright)) return false;
        final Object this$userMapTitle = this.getUserMapTitle();
        final Object other$userMapTitle = other.getUserMapTitle();
        if (this$userMapTitle == null ? other$userMapTitle != null : !this$userMapTitle.equals(other$userMapTitle)) return false;
        final Object this$myMenuConfig = this.getMyMenuConfig();
        final Object other$myMenuConfig = other.getMyMenuConfig();
        if (this$myMenuConfig == null ? other$myMenuConfig != null : !this$myMenuConfig.equals(other$myMenuConfig)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$latestSupplyTitle = this.getLatestSupplyTitle();
        final Object other$latestSupplyTitle = other.getLatestSupplyTitle();
        if (this$latestSupplyTitle == null ? other$latestSupplyTitle != null : !this$latestSupplyTitle.equals(other$latestSupplyTitle)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MinaStyleConfigBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $adShowType = this.getAdShowType();
        result = result * PRIME + ($adShowType == null ? 43 : $adShowType.hashCode());
        final Object $memberTitle = this.getMemberTitle();
        result = result * PRIME + ($memberTitle == null ? 43 : $memberTitle.hashCode());
        final Object $iconShape = this.getIconShape();
        result = result * PRIME + ($iconShape == null ? 43 : $iconShape.hashCode());
        final Object $bgGradient = this.getBgGradient();
        result = result * PRIME + ($bgGradient == null ? 43 : $bgGradient.hashCode());
        final Object $showSliceTitle = this.getShowSliceTitle();
        result = result * PRIME + ($showSliceTitle == null ? 43 : $showSliceTitle.hashCode());
        final Object $guideShow = this.getGuideShow();
        result = result * PRIME + ($guideShow == null ? 43 : $guideShow.hashCode());
        final Object $minaCardSwitch = this.getMinaCardSwitch();
        result = result * PRIME + ($minaCardSwitch == null ? 43 : $minaCardSwitch.hashCode());
        final Object $homeSlideNum = this.getHomeSlideNum();
        result = result * PRIME + ($homeSlideNum == null ? 43 : $homeSlideNum.hashCode());
        final Object $showBottomNewsTab = this.getShowBottomNewsTab();
        result = result * PRIME + ($showBottomNewsTab == null ? 43 : $showBottomNewsTab.hashCode());
        final Object $showBottomActivityTab = this.getShowBottomActivityTab();
        result = result * PRIME + ($showBottomActivityTab == null ? 43 : $showBottomActivityTab.hashCode());
        final Object $companyShowStyleType = this.getCompanyShowStyleType();
        result = result * PRIME + ($companyShowStyleType == null ? 43 : $companyShowStyleType.hashCode());
        final Object $showOverActivity = this.getShowOverActivity();
        result = result * PRIME + ($showOverActivity == null ? 43 : $showOverActivity.hashCode());
        final Object $showActivityEndTime = this.getShowActivityEndTime();
        result = result * PRIME + ($showActivityEndTime == null ? 43 : $showActivityEndTime.hashCode());
        final Object $showArticleCategory = this.getShowArticleCategory();
        result = result * PRIME + ($showArticleCategory == null ? 43 : $showArticleCategory.hashCode());
        final Object $showArticleViews = this.getShowArticleViews();
        result = result * PRIME + ($showArticleViews == null ? 43 : $showArticleViews.hashCode());
        final Object $minePageSetting = this.getMinePageSetting();
        result = result * PRIME + ($minePageSetting == null ? 43 : $minePageSetting.hashCode());
        final Object $scoreBoardVisibleConfig = this.getScoreBoardVisibleConfig();
        result = result * PRIME + ($scoreBoardVisibleConfig == null ? 43 : $scoreBoardVisibleConfig.hashCode());
        final Object $serviceShowType = this.getServiceShowType();
        result = result * PRIME + ($serviceShowType == null ? 43 : $serviceShowType.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $adDesc = this.getAdDesc();
        result = result * PRIME + ($adDesc == null ? 43 : $adDesc.hashCode());
        final Object $wxSkin = this.getWxSkin();
        result = result * PRIME + ($wxSkin == null ? 43 : $wxSkin.hashCode());
        final Object $customTopColor = this.getCustomTopColor();
        result = result * PRIME + ($customTopColor == null ? 43 : $customTopColor.hashCode());
        final Object $customTopColor2 = this.getCustomTopColor2();
        result = result * PRIME + ($customTopColor2 == null ? 43 : $customTopColor2.hashCode());
        final Object $customBottomColor = this.getCustomBottomColor();
        result = result * PRIME + ($customBottomColor == null ? 43 : $customBottomColor.hashCode());
        final Object $customBottomText = this.getCustomBottomText();
        result = result * PRIME + ($customBottomText == null ? 43 : $customBottomText.hashCode());
        final Object $layerBgColor = this.getLayerBgColor();
        result = result * PRIME + ($layerBgColor == null ? 43 : $layerBgColor.hashCode());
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
        final Object $newsTitle = this.getNewsTitle();
        result = result * PRIME + ($newsTitle == null ? 43 : $newsTitle.hashCode());
        final Object $activityTitle = this.getActivityTitle();
        result = result * PRIME + ($activityTitle == null ? 43 : $activityTitle.hashCode());
        final Object $latestActivityTitle = this.getLatestActivityTitle();
        result = result * PRIME + ($latestActivityTitle == null ? 43 : $latestActivityTitle.hashCode());
        final Object $mapTitle = this.getMapTitle();
        result = result * PRIME + ($mapTitle == null ? 43 : $mapTitle.hashCode());
        final Object $companyShowTitle = this.getCompanyShowTitle();
        result = result * PRIME + ($companyShowTitle == null ? 43 : $companyShowTitle.hashCode());
        final Object $minaBgColor = this.getMinaBgColor();
        result = result * PRIME + ($minaBgColor == null ? 43 : $minaBgColor.hashCode());
        final Object $searchNavPlaceHolder = this.getSearchNavPlaceHolder();
        result = result * PRIME + ($searchNavPlaceHolder == null ? 43 : $searchNavPlaceHolder.hashCode());
        final Object $classroomTitle = this.getClassroomTitle();
        result = result * PRIME + ($classroomTitle == null ? 43 : $classroomTitle.hashCode());
        final Object $trainingTitle = this.getTrainingTitle();
        result = result * PRIME + ($trainingTitle == null ? 43 : $trainingTitle.hashCode());
        final Object $expertGuideTitle = this.getExpertGuideTitle();
        result = result * PRIME + ($expertGuideTitle == null ? 43 : $expertGuideTitle.hashCode());
        final Object $minaCopyright = this.getMinaCopyright();
        result = result * PRIME + ($minaCopyright == null ? 43 : $minaCopyright.hashCode());
        final Object $userMapTitle = this.getUserMapTitle();
        result = result * PRIME + ($userMapTitle == null ? 43 : $userMapTitle.hashCode());
        final Object $myMenuConfig = this.getMyMenuConfig();
        result = result * PRIME + ($myMenuConfig == null ? 43 : $myMenuConfig.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $latestSupplyTitle = this.getLatestSupplyTitle();
        result = result * PRIME + ($latestSupplyTitle == null ? 43 : $latestSupplyTitle.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MinaStyleConfigBo(id=" + this.getId() + ", adDesc=" + this.getAdDesc() + ", adShowType=" + this.getAdShowType() + ", memberTitle=" + this.getMemberTitle() + ", iconShape=" + this.getIconShape() + ", wxSkin=" + this.getWxSkin() + ", bgGradient=" + this.getBgGradient() + ", showSliceTitle=" + this.getShowSliceTitle() + ", customTopColor=" + this.getCustomTopColor() + ", customTopColor2=" + this.getCustomTopColor2() + ", customBottomColor=" + this.getCustomBottomColor() + ", customBottomText=" + this.getCustomBottomText() + ", layerBgColor=" + this.getLayerBgColor() + ", welcomeImg=" + this.getWelcomeImg() + ", backgroundImg=" + this.getBackgroundImg() + ", homeModules=" + this.getHomeModules() + ", guideShow=" + this.getGuideShow() + ", chamberGuideTitle=" + this.getChamberGuideTitle() + ", memberGuideTitle=" + this.getMemberGuideTitle() + ", newsTitle=" + this.getNewsTitle() + ", activityTitle=" + this.getActivityTitle() + ", latestActivityTitle=" + this.getLatestActivityTitle() + ", mapTitle=" + this.getMapTitle() + ", companyShowTitle=" + this.getCompanyShowTitle() + ", minaBgColor=" + this.getMinaBgColor() + ", minaCardSwitch=" + this.getMinaCardSwitch() + ", searchNavPlaceHolder=" + this.getSearchNavPlaceHolder() + ", homeSlideNum=" + this.getHomeSlideNum() + ", showBottomNewsTab=" + this.getShowBottomNewsTab() + ", showBottomActivityTab=" + this.getShowBottomActivityTab() + ", classroomTitle=" + this.getClassroomTitle() + ", trainingTitle=" + this.getTrainingTitle() + ", expertGuideTitle=" + this.getExpertGuideTitle() + ", companyShowStyleType=" + this.getCompanyShowStyleType() + ", minaCopyright=" + this.getMinaCopyright() + ", showOverActivity=" + this.getShowOverActivity() + ", showActivityEndTime=" + this.getShowActivityEndTime() + ", showArticleCategory=" + this.getShowArticleCategory() + ", showArticleViews=" + this.getShowArticleViews() + ", minePageSetting=" + this.getMinePageSetting() + ", userMapTitle=" + this.getUserMapTitle() + ", myMenuConfig=" + this.getMyMenuConfig() + ", scoreBoardVisibleConfig=" + this.getScoreBoardVisibleConfig() + ", serviceShowType=" + this.getServiceShowType() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", latestSupplyTitle=" + this.getLatestSupplyTitle() + ", shId=" + this.getShId() + ")";
    }
}
