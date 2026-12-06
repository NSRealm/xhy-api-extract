package com.info.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 
 * </p>
 *
 * @author 
 * @since 2025-05-07
 */
@TableName("xhy_web_head")
public class XhyWebHead implements Serializable {
    private static final long serialVersionUID = 1L;
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    private Integer shId;
    /**
     * 站点id
     */
    private Integer siteId;
    /**
     * 网站类型：0 中文网站 1 英文网站
     */
    private Integer webType;
    /**
     * 顶部logo
     */
    private String logo;
    /**
     * 顶部logo显示高度(px)。NULL=沿用旧规则（navType 1 = 顶栏高度 60%，2/3 = 70px）
     */
    private Integer logoHeight;
    /**
     * 顶部logo水平对齐。NULL/0=保持旧版式，1=与全站内容区左对齐，2=贴页面左缘
     */
    private Integer logoAlign;
    /**
     * 顶部logo水平微调(px)，负值左移；仅在有值时生效
     */
    private Integer logoOffsetX;
    /**
     * 顶部背景图
     */
    private String bgImg;
    /**
     * 背景颜色
     */
    private String bgColor;
    /**
     * 字体颜色
     */
    private String fontColor;
    /**
     * 顶部高度
     */
    private Integer headHeight;
    /**
     * 展示天气
     */
    private Boolean showWeather;
    /**
     * 展示会员数量
     */
    private Boolean showMemberCount;
    /**
     * 导航栏位置
     */
    private Integer navType;
    /**
     * 导航栏字体
     */
    private String navFont;
    /**
     * 字体大小
     */
    private Integer navFontSize;
    /**
     * 导航栏宽度 1屏幕宽度 2与内容对齐
     */
    private Integer navWidth;
    /**
     * 导航栏单个宽度
     */
    private Integer navSingleWidth;
    /**
     * 导航栏栏目
     */
    private String navBars;
    /**
     * 官网是否显示登录按钮
     */
    private Boolean pcWebShowLogin;
    /**
     * 官网是否显示搜索按钮
     */
    private Boolean pcWebShowSearch;
    /**
     * 官网搜索分类显示：逗号分隔 tab 白名单(0全部,1新闻,2活动,8风采,4分支机构,10产品)。
     * NULL=六项全开；空串=六项全不选。
     */
    private String pcWebSearchShowTypes;
    /**
     * 是否显示入会申请按钮
     */
    private Boolean canUserApply;
    private Date createTime;
    private Date updateTime;

    public Integer getId() {
        return this.id;
    }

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
     * 网站类型：0 中文网站 1 英文网站
     */
    public Integer getWebType() {
        return this.webType;
    }

    /**
     * 顶部logo
     */
    public String getLogo() {
        return this.logo;
    }

    /**
     * 顶部logo显示高度(px)。NULL=沿用旧规则（navType 1 = 顶栏高度 60%，2/3 = 70px）
     */
    public Integer getLogoHeight() {
        return this.logoHeight;
    }

    /**
     * 顶部logo水平对齐。NULL/0=保持旧版式，1=与全站内容区左对齐，2=贴页面左缘
     */
    public Integer getLogoAlign() {
        return this.logoAlign;
    }

    /**
     * 顶部logo水平微调(px)，负值左移；仅在有值时生效
     */
    public Integer getLogoOffsetX() {
        return this.logoOffsetX;
    }

    /**
     * 顶部背景图
     */
    public String getBgImg() {
        return this.bgImg;
    }

    /**
     * 背景颜色
     */
    public String getBgColor() {
        return this.bgColor;
    }

    /**
     * 字体颜色
     */
    public String getFontColor() {
        return this.fontColor;
    }

    /**
     * 顶部高度
     */
    public Integer getHeadHeight() {
        return this.headHeight;
    }

    /**
     * 展示天气
     */
    public Boolean getShowWeather() {
        return this.showWeather;
    }

    /**
     * 展示会员数量
     */
    public Boolean getShowMemberCount() {
        return this.showMemberCount;
    }

    /**
     * 导航栏位置
     */
    public Integer getNavType() {
        return this.navType;
    }

    /**
     * 导航栏字体
     */
    public String getNavFont() {
        return this.navFont;
    }

    /**
     * 字体大小
     */
    public Integer getNavFontSize() {
        return this.navFontSize;
    }

    /**
     * 导航栏宽度 1屏幕宽度 2与内容对齐
     */
    public Integer getNavWidth() {
        return this.navWidth;
    }

    /**
     * 导航栏单个宽度
     */
    public Integer getNavSingleWidth() {
        return this.navSingleWidth;
    }

    /**
     * 导航栏栏目
     */
    public String getNavBars() {
        return this.navBars;
    }

    /**
     * 官网是否显示登录按钮
     */
    public Boolean getPcWebShowLogin() {
        return this.pcWebShowLogin;
    }

    /**
     * 官网是否显示搜索按钮
     */
    public Boolean getPcWebShowSearch() {
        return this.pcWebShowSearch;
    }

    /**
     * 官网搜索分类显示：逗号分隔 tab 白名单(0全部,1新闻,2活动,8风采,4分支机构,10产品)。
     * NULL=六项全开；空串=六项全不选。
     */
    public String getPcWebSearchShowTypes() {
        return this.pcWebSearchShowTypes;
    }

    /**
     * 是否显示入会申请按钮
     */
    public Boolean getCanUserApply() {
        return this.canUserApply;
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
     * 站点id
     */
    public void setSiteId(final Integer siteId) {
        this.siteId = siteId;
    }

    /**
     * 网站类型：0 中文网站 1 英文网站
     */
    public void setWebType(final Integer webType) {
        this.webType = webType;
    }

    /**
     * 顶部logo
     */
    public void setLogo(final String logo) {
        this.logo = logo;
    }

    /**
     * 顶部logo显示高度(px)。NULL=沿用旧规则（navType 1 = 顶栏高度 60%，2/3 = 70px）
     */
    public void setLogoHeight(final Integer logoHeight) {
        this.logoHeight = logoHeight;
    }

    /**
     * 顶部logo水平对齐。NULL/0=保持旧版式，1=与全站内容区左对齐，2=贴页面左缘
     */
    public void setLogoAlign(final Integer logoAlign) {
        this.logoAlign = logoAlign;
    }

    /**
     * 顶部logo水平微调(px)，负值左移；仅在有值时生效
     */
    public void setLogoOffsetX(final Integer logoOffsetX) {
        this.logoOffsetX = logoOffsetX;
    }

    /**
     * 顶部背景图
     */
    public void setBgImg(final String bgImg) {
        this.bgImg = bgImg;
    }

    /**
     * 背景颜色
     */
    public void setBgColor(final String bgColor) {
        this.bgColor = bgColor;
    }

    /**
     * 字体颜色
     */
    public void setFontColor(final String fontColor) {
        this.fontColor = fontColor;
    }

    /**
     * 顶部高度
     */
    public void setHeadHeight(final Integer headHeight) {
        this.headHeight = headHeight;
    }

    /**
     * 展示天气
     */
    public void setShowWeather(final Boolean showWeather) {
        this.showWeather = showWeather;
    }

    /**
     * 展示会员数量
     */
    public void setShowMemberCount(final Boolean showMemberCount) {
        this.showMemberCount = showMemberCount;
    }

    /**
     * 导航栏位置
     */
    public void setNavType(final Integer navType) {
        this.navType = navType;
    }

    /**
     * 导航栏字体
     */
    public void setNavFont(final String navFont) {
        this.navFont = navFont;
    }

    /**
     * 字体大小
     */
    public void setNavFontSize(final Integer navFontSize) {
        this.navFontSize = navFontSize;
    }

    /**
     * 导航栏宽度 1屏幕宽度 2与内容对齐
     */
    public void setNavWidth(final Integer navWidth) {
        this.navWidth = navWidth;
    }

    /**
     * 导航栏单个宽度
     */
    public void setNavSingleWidth(final Integer navSingleWidth) {
        this.navSingleWidth = navSingleWidth;
    }

    /**
     * 导航栏栏目
     */
    public void setNavBars(final String navBars) {
        this.navBars = navBars;
    }

    /**
     * 官网是否显示登录按钮
     */
    public void setPcWebShowLogin(final Boolean pcWebShowLogin) {
        this.pcWebShowLogin = pcWebShowLogin;
    }

    /**
     * 官网是否显示搜索按钮
     */
    public void setPcWebShowSearch(final Boolean pcWebShowSearch) {
        this.pcWebShowSearch = pcWebShowSearch;
    }

    /**
     * 官网搜索分类显示：逗号分隔 tab 白名单(0全部,1新闻,2活动,8风采,4分支机构,10产品)。
     * NULL=六项全开；空串=六项全不选。
     */
    public void setPcWebSearchShowTypes(final String pcWebSearchShowTypes) {
        this.pcWebSearchShowTypes = pcWebSearchShowTypes;
    }

    /**
     * 是否显示入会申请按钮
     */
    public void setCanUserApply(final Boolean canUserApply) {
        this.canUserApply = canUserApply;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }
}
