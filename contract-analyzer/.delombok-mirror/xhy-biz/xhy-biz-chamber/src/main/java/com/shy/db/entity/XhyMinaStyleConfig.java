package com.shy.db.entity;

import com.shy.common.dto.HomeModuleConfigJson;
import com.shy.common.dto.MyMenuConfigJson;
import com.shy.common.mybatis.annotation.ApiDeprecated;
import com.shy.common.mybatis.annotation.JavaType;
import com.shy.common.mybatis.typeHandler.EntityTypeHandler;
import com.shy.common.mybatis.typeHandler.ListTypeHandler;
import com.shy.common.util.JsonUtils;
import com.shy.db.bo.MinaBottomConfigBo;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.type.BaseTypeHandler;
import tk.mybatis.mapper.annotation.ColumnType;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Table(name = "`xhy_mina_style_config`")
public class XhyMinaStyleConfig implements Serializable {
    /**
     * shId
     */
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    /**
     * 企业展示申请描述
     */
    @Column(name = "`ad_desc`")
    private String adDesc;
    /**
     * 广告位展现形式 1 水平滚动 2 上下铺开
     */
    @Column(name = "`ad_show_type`")
    private Integer adShowType;
    /**
     * 搜索框样式 1-全圆角, 2-小圆角
     */
    @Column(name = "`search_box_style`")
    private Integer searchBoxStyle;
    /**
     * 1-小程序显示会长风采，2-小程序显示会员风采
     */
    @Column(name = "`member_title`")
    private Byte memberTitle;
    /**
     * 小程序按钮的形状1-圆形，2-圆角方形
     */
    @Column(name = "`icon_shape`")
    private Byte iconShape;
    /**
     * 小程序皮肤颜色,默认蓝色
     */
    @Column(name = "`wx_skin`")
    private String wxSkin;
    /**
     * 小程序顶部背景色渐变开关
     */
    @Column(name = "`bg_gradient`")
    private Boolean bgGradient;
    /**
     * 是否展示小程序首页轮播标题 1展示 0不展示
     */
    @Column(name = "`show_slice_title`")
    private Boolean showSliceTitle;
    /**
     * 小程序自定义顶部颜色
     */
    @Column(name = "`custom_top_color`")
    private String customTopColor;
    /**
     * 小程序顶部背景色渐变终止色
     */
    @Column(name = "`custom_top_color2`")
    private String customTopColor2;
    /**
     * 小程序自定义底部颜色
     */
    @Column(name = "`custom_bottom_color`")
    private String customBottomColor;
    /**
     * 小程序界面背景颜色配置
     */
    @Column(name = "`layer_bg_color`")
    private String layerBgColor;
    /**
     * 小程序首页欢迎图
     */
    @Column(name = "`welcome_img`")
    private String welcomeImg;
    /**
     * 欢迎页面背景图片
     */
    @Column(name = "`background_img`")
    private String backgroundImg;
    /**
     * 小程序首页展示模块
     */
    @Column(name = "`home_modules`")
    private String homeModules;
    @Column(name = "`home_module_json`")
    @ColumnType(typeHandler = EntityTypeHandler.class)
    @JavaType(HomeModuleConfigJson.class)
    private HomeModuleConfigJson homeModuleJson;
    /**
     * 小程序我的菜单配置
     */
    @Column(name = "`my_menu_config`")
    private String myMenuConfig;
    @Column(name = "`my_menu_config_json`")
    @ColumnType(typeHandler = EntityTypeHandler.class)
    @JavaType(MyMenuConfigJson.class)
    private MyMenuConfigJson myMenuConfigJson;
    /**
     * 风采概况是否展示
     */
    @Column(name = "`guide_show`")
    private Boolean guideShow;
    @Column(name = "`chamber_guide_title`")
    private String chamberGuideTitle;
    @Column(name = "`member_guide_title`")
    private String memberGuideTitle;
    @Column(name = "`news_title`")
    private String newsTitle;
    /**
     * 首页活动标题
     */
    @Column(name = "`activity_title`")
    private String activityTitle;
    /**
     * 首页显示的置顶+最新活动的标题
     */
    @Column(name = "`latest_activity_title`")
    private String latestActivityTitle;
    /**
     * 小程序首页地图标题
     */
    @Column(name = "`map_title`")
    private String mapTitle;
    /**
     * 小程序首页企业展示标题
     */
    @Column(name = "`company_show_title`")
    private String companyShowTitle;
    /**
     * 页面底色
     */
    @Column(name = "`mina_bgColor`")
    private String minaBgColor;
    /**
     * 小程序首页卡片阴影开关
     */
    @Column(name = "`mina_card_switch`")
    private Boolean minaCardSwitch;
    /**
     * 首页搜索栏默认提示内容
     */
    @Column(name = "`search_nav_place_holder`")
    private String searchNavPlaceHolder;
    /**
     * 显示的轮播图数量
     */
    @Column(name = "`home_slide_num`")
    private Integer homeSlideNum;
    /**
     * 首页在线课堂标题
     */
    @Column(name = "`classroom_title`")
    private String classroomTitle;
    /**
     * 首页在线培训标题
     */
    @Column(name = "`training_title`")
    private String trainingTitle;
    /**
     * 首页专家风采标题
     */
    @Column(name = "`expert_guide_title`")
    private String expertGuideTitle;
    /**
     * 企业展示样式类型 0 小图展示 1 大图展示
     */
    @Column(name = "`company_show_style_type`")
    private Integer companyShowStyleType;
    /**
     * 小程序版权
     */
    @Column(name = "`mina_copyright`")
    private String minaCopyright;
    /**
     * 小程序展示已结束的活动
     */
    @Column(name = "`show_over_activity`")
    private Boolean showOverActivity;
    /**
     * 活动详情是否显示结束时间
     */
    @Column(name = "`show_activity_end_time`")
    private Boolean showActivityEndTime;
    /**
     * 文章是否展示栏目名称
     */
    @Column(name = "`show_article_category`")
    private Boolean showArticleCategory;
    /**
     * 文章栏目是否显示"全部"标签
     */
    @Column(name = "`show_category_all_tab`")
    private Boolean showCategoryAllTab;
    /**
     * 展示新闻已读人员
     */
    @Column(name = "`show_article_views`")
    private Boolean showArticleViews;
    /**
     * 我的页面配置
     */
    @Column(name = "`mine_page_setting`")
    private Integer minePageSetting;
    /**
     * 会员地图名称
     */
    @Column(name = "`user_map_title`")
    private String userMapTitle;
    /**
     * 小程序界面中 积分排行榜的显示配置
     *   2 是否显示贡献积分榜
     *  1 是否显示活跃积分榜
     */
    @Column(name = "`score_board_visible_config`")
    private Integer scoreBoardVisibleConfig;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * 最新供求标题
     */
    @Column(name = "`latest_supply_title`")
    private String latestSupplyTitle;
    /**
     * 小程序是否显示底部的第二个标签 动态
     */
    @ApiDeprecated(version = "4.6")
    @Column(name = "`show_bottom_news_tab`")
    private Boolean showBottomNewsTab;
    /**
     * 小程序是否显示底部的第三个标签 活动
     */
    @ApiDeprecated(version = "4.6")
    @Column(name = "`show_bottom_activity_tab`")
    private Boolean showBottomActivityTab;
    /**
     * 底部按钮文字，逗号分隔
     */
    @ApiDeprecated(version = "4.6")
    @Column(name = "`custom_bottom_text`")
    private String customBottomText;
    /**
     * 小程序底部导航栏配置  4.6版本后的小程序以该配置为准
     */
    @Schema(description = "小程序底部导航栏配置  4.6版本后的小程序以该配置为准")
    @JavaType(MinaBottomConfigBo.class)
    @ColumnType(typeHandler = ListTypeHandler.class)
    @Column(name = "`custom_bottom_config`")
    private List<MinaBottomConfigBo> customBottomConfig;
    /**
     * 是否开启隐私弹窗
     */
    @Column(name = "`show_privacy_policy`")
    private Boolean showPrivacyPolicy;
    @Transient
    private Integer shId;
    private static final long serialVersionUID = 1L;

    public Integer getId() {
        return id == null ? shId : id;
    }

    public String getHomeModules() {
        return homeModuleJson == null ? homeModules : homeModuleJson.getFunctionIds().stream().map(String::valueOf).collect(Collectors.joining(","));
    }

    public String getMyMenuConfig() {
        return myMenuConfigJson == null ? myMenuConfig : JsonUtils.objectToJson(myMenuConfigJson.getConfigs());
    }

    public String themeColor() {
        if (wxSkin == null) {
            return "#154BAD";
        }
        String themeColor;
        switch (wxSkin) {
        case "自定义": 
            themeColor = customTopColor;
            break;
        case "红色": 
            themeColor = "#AD1534";
            break;
        case "橙色": 
            themeColor = "#F5AA2E";
            break;
        case "香槟色": 
            themeColor = "#D1B58A";
            break;
        case "紫色": 
            themeColor = "#715AD3";
            break;
        default: 
            themeColor = "#154BAD";
        }
        if (StringUtils.isBlank(themeColor)) {
            themeColor = "#154BAD";
        }
        return themeColor;
    }

    public XhyMinaStyleConfig() {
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
     * 搜索框样式 1-全圆角, 2-小圆角
     */
    public Integer getSearchBoxStyle() {
        return this.searchBoxStyle;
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

    public HomeModuleConfigJson getHomeModuleJson() {
        return this.homeModuleJson;
    }

    public MyMenuConfigJson getMyMenuConfigJson() {
        return this.myMenuConfigJson;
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
     * 文章栏目是否显示"全部"标签
     */
    public Boolean getShowCategoryAllTab() {
        return this.showCategoryAllTab;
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
     * 小程序界面中 积分排行榜的显示配置
     *   2 是否显示贡献积分榜
     *  1 是否显示活跃积分榜
     */
    public Integer getScoreBoardVisibleConfig() {
        return this.scoreBoardVisibleConfig;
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
     * 底部按钮文字，逗号分隔
     */
    public String getCustomBottomText() {
        return this.customBottomText;
    }

    /**
     * 小程序底部导航栏配置  4.6版本后的小程序以该配置为准
     */
    public List<MinaBottomConfigBo> getCustomBottomConfig() {
        return this.customBottomConfig;
    }

    /**
     * 是否开启隐私弹窗
     */
    public Boolean getShowPrivacyPolicy() {
        return this.showPrivacyPolicy;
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
     * 搜索框样式 1-全圆角, 2-小圆角
     */
    public void setSearchBoxStyle(final Integer searchBoxStyle) {
        this.searchBoxStyle = searchBoxStyle;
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

    public void setHomeModuleJson(final HomeModuleConfigJson homeModuleJson) {
        this.homeModuleJson = homeModuleJson;
    }

    /**
     * 小程序我的菜单配置
     */
    public void setMyMenuConfig(final String myMenuConfig) {
        this.myMenuConfig = myMenuConfig;
    }

    public void setMyMenuConfigJson(final MyMenuConfigJson myMenuConfigJson) {
        this.myMenuConfigJson = myMenuConfigJson;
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
     * 文章栏目是否显示"全部"标签
     */
    public void setShowCategoryAllTab(final Boolean showCategoryAllTab) {
        this.showCategoryAllTab = showCategoryAllTab;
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
     * 小程序界面中 积分排行榜的显示配置
     *   2 是否显示贡献积分榜
     *  1 是否显示活跃积分榜
     */
    public void setScoreBoardVisibleConfig(final Integer scoreBoardVisibleConfig) {
        this.scoreBoardVisibleConfig = scoreBoardVisibleConfig;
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
     * 底部按钮文字，逗号分隔
     */
    public void setCustomBottomText(final String customBottomText) {
        this.customBottomText = customBottomText;
    }

    /**
     * 小程序底部导航栏配置  4.6版本后的小程序以该配置为准
     */
    public void setCustomBottomConfig(final List<MinaBottomConfigBo> customBottomConfig) {
        this.customBottomConfig = customBottomConfig;
    }

    /**
     * 是否开启隐私弹窗
     */
    public void setShowPrivacyPolicy(final Boolean showPrivacyPolicy) {
        this.showPrivacyPolicy = showPrivacyPolicy;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyMinaStyleConfig)) return false;
        final XhyMinaStyleConfig other = (XhyMinaStyleConfig) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$adShowType = this.getAdShowType();
        final Object other$adShowType = other.getAdShowType();
        if (this$adShowType == null ? other$adShowType != null : !this$adShowType.equals(other$adShowType)) return false;
        final Object this$searchBoxStyle = this.getSearchBoxStyle();
        final Object other$searchBoxStyle = other.getSearchBoxStyle();
        if (this$searchBoxStyle == null ? other$searchBoxStyle != null : !this$searchBoxStyle.equals(other$searchBoxStyle)) return false;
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
        final Object this$showCategoryAllTab = this.getShowCategoryAllTab();
        final Object other$showCategoryAllTab = other.getShowCategoryAllTab();
        if (this$showCategoryAllTab == null ? other$showCategoryAllTab != null : !this$showCategoryAllTab.equals(other$showCategoryAllTab)) return false;
        final Object this$showArticleViews = this.getShowArticleViews();
        final Object other$showArticleViews = other.getShowArticleViews();
        if (this$showArticleViews == null ? other$showArticleViews != null : !this$showArticleViews.equals(other$showArticleViews)) return false;
        final Object this$minePageSetting = this.getMinePageSetting();
        final Object other$minePageSetting = other.getMinePageSetting();
        if (this$minePageSetting == null ? other$minePageSetting != null : !this$minePageSetting.equals(other$minePageSetting)) return false;
        final Object this$scoreBoardVisibleConfig = this.getScoreBoardVisibleConfig();
        final Object other$scoreBoardVisibleConfig = other.getScoreBoardVisibleConfig();
        if (this$scoreBoardVisibleConfig == null ? other$scoreBoardVisibleConfig != null : !this$scoreBoardVisibleConfig.equals(other$scoreBoardVisibleConfig)) return false;
        final Object this$showBottomNewsTab = this.getShowBottomNewsTab();
        final Object other$showBottomNewsTab = other.getShowBottomNewsTab();
        if (this$showBottomNewsTab == null ? other$showBottomNewsTab != null : !this$showBottomNewsTab.equals(other$showBottomNewsTab)) return false;
        final Object this$showBottomActivityTab = this.getShowBottomActivityTab();
        final Object other$showBottomActivityTab = other.getShowBottomActivityTab();
        if (this$showBottomActivityTab == null ? other$showBottomActivityTab != null : !this$showBottomActivityTab.equals(other$showBottomActivityTab)) return false;
        final Object this$showPrivacyPolicy = this.getShowPrivacyPolicy();
        final Object other$showPrivacyPolicy = other.getShowPrivacyPolicy();
        if (this$showPrivacyPolicy == null ? other$showPrivacyPolicy != null : !this$showPrivacyPolicy.equals(other$showPrivacyPolicy)) return false;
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
        final Object this$homeModuleJson = this.getHomeModuleJson();
        final Object other$homeModuleJson = other.getHomeModuleJson();
        if (this$homeModuleJson == null ? other$homeModuleJson != null : !this$homeModuleJson.equals(other$homeModuleJson)) return false;
        final Object this$myMenuConfig = this.getMyMenuConfig();
        final Object other$myMenuConfig = other.getMyMenuConfig();
        if (this$myMenuConfig == null ? other$myMenuConfig != null : !this$myMenuConfig.equals(other$myMenuConfig)) return false;
        final Object this$myMenuConfigJson = this.getMyMenuConfigJson();
        final Object other$myMenuConfigJson = other.getMyMenuConfigJson();
        if (this$myMenuConfigJson == null ? other$myMenuConfigJson != null : !this$myMenuConfigJson.equals(other$myMenuConfigJson)) return false;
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
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$latestSupplyTitle = this.getLatestSupplyTitle();
        final Object other$latestSupplyTitle = other.getLatestSupplyTitle();
        if (this$latestSupplyTitle == null ? other$latestSupplyTitle != null : !this$latestSupplyTitle.equals(other$latestSupplyTitle)) return false;
        final Object this$customBottomText = this.getCustomBottomText();
        final Object other$customBottomText = other.getCustomBottomText();
        if (this$customBottomText == null ? other$customBottomText != null : !this$customBottomText.equals(other$customBottomText)) return false;
        final Object this$customBottomConfig = this.getCustomBottomConfig();
        final Object other$customBottomConfig = other.getCustomBottomConfig();
        if (this$customBottomConfig == null ? other$customBottomConfig != null : !this$customBottomConfig.equals(other$customBottomConfig)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyMinaStyleConfig;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $adShowType = this.getAdShowType();
        result = result * PRIME + ($adShowType == null ? 43 : $adShowType.hashCode());
        final Object $searchBoxStyle = this.getSearchBoxStyle();
        result = result * PRIME + ($searchBoxStyle == null ? 43 : $searchBoxStyle.hashCode());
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
        final Object $companyShowStyleType = this.getCompanyShowStyleType();
        result = result * PRIME + ($companyShowStyleType == null ? 43 : $companyShowStyleType.hashCode());
        final Object $showOverActivity = this.getShowOverActivity();
        result = result * PRIME + ($showOverActivity == null ? 43 : $showOverActivity.hashCode());
        final Object $showActivityEndTime = this.getShowActivityEndTime();
        result = result * PRIME + ($showActivityEndTime == null ? 43 : $showActivityEndTime.hashCode());
        final Object $showArticleCategory = this.getShowArticleCategory();
        result = result * PRIME + ($showArticleCategory == null ? 43 : $showArticleCategory.hashCode());
        final Object $showCategoryAllTab = this.getShowCategoryAllTab();
        result = result * PRIME + ($showCategoryAllTab == null ? 43 : $showCategoryAllTab.hashCode());
        final Object $showArticleViews = this.getShowArticleViews();
        result = result * PRIME + ($showArticleViews == null ? 43 : $showArticleViews.hashCode());
        final Object $minePageSetting = this.getMinePageSetting();
        result = result * PRIME + ($minePageSetting == null ? 43 : $minePageSetting.hashCode());
        final Object $scoreBoardVisibleConfig = this.getScoreBoardVisibleConfig();
        result = result * PRIME + ($scoreBoardVisibleConfig == null ? 43 : $scoreBoardVisibleConfig.hashCode());
        final Object $showBottomNewsTab = this.getShowBottomNewsTab();
        result = result * PRIME + ($showBottomNewsTab == null ? 43 : $showBottomNewsTab.hashCode());
        final Object $showBottomActivityTab = this.getShowBottomActivityTab();
        result = result * PRIME + ($showBottomActivityTab == null ? 43 : $showBottomActivityTab.hashCode());
        final Object $showPrivacyPolicy = this.getShowPrivacyPolicy();
        result = result * PRIME + ($showPrivacyPolicy == null ? 43 : $showPrivacyPolicy.hashCode());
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
        final Object $layerBgColor = this.getLayerBgColor();
        result = result * PRIME + ($layerBgColor == null ? 43 : $layerBgColor.hashCode());
        final Object $welcomeImg = this.getWelcomeImg();
        result = result * PRIME + ($welcomeImg == null ? 43 : $welcomeImg.hashCode());
        final Object $backgroundImg = this.getBackgroundImg();
        result = result * PRIME + ($backgroundImg == null ? 43 : $backgroundImg.hashCode());
        final Object $homeModules = this.getHomeModules();
        result = result * PRIME + ($homeModules == null ? 43 : $homeModules.hashCode());
        final Object $homeModuleJson = this.getHomeModuleJson();
        result = result * PRIME + ($homeModuleJson == null ? 43 : $homeModuleJson.hashCode());
        final Object $myMenuConfig = this.getMyMenuConfig();
        result = result * PRIME + ($myMenuConfig == null ? 43 : $myMenuConfig.hashCode());
        final Object $myMenuConfigJson = this.getMyMenuConfigJson();
        result = result * PRIME + ($myMenuConfigJson == null ? 43 : $myMenuConfigJson.hashCode());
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
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $latestSupplyTitle = this.getLatestSupplyTitle();
        result = result * PRIME + ($latestSupplyTitle == null ? 43 : $latestSupplyTitle.hashCode());
        final Object $customBottomText = this.getCustomBottomText();
        result = result * PRIME + ($customBottomText == null ? 43 : $customBottomText.hashCode());
        final Object $customBottomConfig = this.getCustomBottomConfig();
        result = result * PRIME + ($customBottomConfig == null ? 43 : $customBottomConfig.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyMinaStyleConfig(id=" + this.getId() + ", adDesc=" + this.getAdDesc() + ", adShowType=" + this.getAdShowType() + ", searchBoxStyle=" + this.getSearchBoxStyle() + ", memberTitle=" + this.getMemberTitle() + ", iconShape=" + this.getIconShape() + ", wxSkin=" + this.getWxSkin() + ", bgGradient=" + this.getBgGradient() + ", showSliceTitle=" + this.getShowSliceTitle() + ", customTopColor=" + this.getCustomTopColor() + ", customTopColor2=" + this.getCustomTopColor2() + ", customBottomColor=" + this.getCustomBottomColor() + ", layerBgColor=" + this.getLayerBgColor() + ", welcomeImg=" + this.getWelcomeImg() + ", backgroundImg=" + this.getBackgroundImg() + ", homeModules=" + this.getHomeModules() + ", homeModuleJson=" + this.getHomeModuleJson() + ", myMenuConfig=" + this.getMyMenuConfig() + ", myMenuConfigJson=" + this.getMyMenuConfigJson() + ", guideShow=" + this.getGuideShow() + ", chamberGuideTitle=" + this.getChamberGuideTitle() + ", memberGuideTitle=" + this.getMemberGuideTitle() + ", newsTitle=" + this.getNewsTitle() + ", activityTitle=" + this.getActivityTitle() + ", latestActivityTitle=" + this.getLatestActivityTitle() + ", mapTitle=" + this.getMapTitle() + ", companyShowTitle=" + this.getCompanyShowTitle() + ", minaBgColor=" + this.getMinaBgColor() + ", minaCardSwitch=" + this.getMinaCardSwitch() + ", searchNavPlaceHolder=" + this.getSearchNavPlaceHolder() + ", homeSlideNum=" + this.getHomeSlideNum() + ", classroomTitle=" + this.getClassroomTitle() + ", trainingTitle=" + this.getTrainingTitle() + ", expertGuideTitle=" + this.getExpertGuideTitle() + ", companyShowStyleType=" + this.getCompanyShowStyleType() + ", minaCopyright=" + this.getMinaCopyright() + ", showOverActivity=" + this.getShowOverActivity() + ", showActivityEndTime=" + this.getShowActivityEndTime() + ", showArticleCategory=" + this.getShowArticleCategory() + ", showCategoryAllTab=" + this.getShowCategoryAllTab() + ", showArticleViews=" + this.getShowArticleViews() + ", minePageSetting=" + this.getMinePageSetting() + ", userMapTitle=" + this.getUserMapTitle() + ", scoreBoardVisibleConfig=" + this.getScoreBoardVisibleConfig() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", latestSupplyTitle=" + this.getLatestSupplyTitle() + ", showBottomNewsTab=" + this.getShowBottomNewsTab() + ", showBottomActivityTab=" + this.getShowBottomActivityTab() + ", customBottomText=" + this.getCustomBottomText() + ", customBottomConfig=" + this.getCustomBottomConfig() + ", showPrivacyPolicy=" + this.getShowPrivacyPolicy() + ", shId=" + this.getShId() + ")";
    }
}
