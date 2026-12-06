package com.info.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 官网全局配置
 * </p>
 *
 * @author 
 * @since 2025-05-07
 */
@TableName("xhy_web_global")
public class XhyWebGlobal implements Serializable {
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
     * 全局主题色
     */
    private String themeColor;
    /**
     * 辅助色
     */
    private String subColor;
    /**
     * 列表展示形式 1标题+配图 2纯标题
     */
    private Integer articleShowType;
    /**
     * 菜单位置 1左侧 2右侧
     */
    private Integer menuAside;
    /**
     * 菜单样式
     */
    private Integer menuStyleType;
    /**
     * 右侧悬浮图
     */
    private String floatImage;
    /**
     * 悬浮图链接
     */
    private String floatLink;
    /**
     * 悬浮方式 1固定右侧 2首页漂浮
     */
    private Integer floatType;
    /**
     * 官网小程序图片开关
     */
    private Integer appletCodeSwitch;
    /**
     * 页面背景图
     */
    private String globalBgImg;
    /**
     * 模块标题背景图
     */
    private String titleBackImg;
    /**
     * 模块标题样式
     */
    private Integer titleStyle;
    /**
     * 模块样式
     */
    private String moduleStyle;
    /**
     * 是否启用全局调灰样式
     */
    private Boolean openGrayStyle;
    /**
     * 是否显示前言摘要
     */
    private Boolean showForeword;
    /**
     * 是否置顶变黑
     */
    private Boolean toppingColor;
    /**
     * 轮播滚动时间间隔
     */
    private Integer flipSpeed;
    /**
     * 首页宽度
     */
    private Integer themeWidth;
    /**
     * 浏览量隐藏 0隐藏 1不隐藏
     */
    private Boolean viewDisplay;
    /**
     * 是否允许复制：true允许，false禁止选择复制并拦截F12
     */
    private Boolean allowCopy;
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
     * 全局主题色
     */
    public String getThemeColor() {
        return this.themeColor;
    }

    /**
     * 辅助色
     */
    public String getSubColor() {
        return this.subColor;
    }

    /**
     * 列表展示形式 1标题+配图 2纯标题
     */
    public Integer getArticleShowType() {
        return this.articleShowType;
    }

    /**
     * 菜单位置 1左侧 2右侧
     */
    public Integer getMenuAside() {
        return this.menuAside;
    }

    /**
     * 菜单样式
     */
    public Integer getMenuStyleType() {
        return this.menuStyleType;
    }

    /**
     * 右侧悬浮图
     */
    public String getFloatImage() {
        return this.floatImage;
    }

    /**
     * 悬浮图链接
     */
    public String getFloatLink() {
        return this.floatLink;
    }

    /**
     * 悬浮方式 1固定右侧 2首页漂浮
     */
    public Integer getFloatType() {
        return this.floatType;
    }

    /**
     * 官网小程序图片开关
     */
    public Integer getAppletCodeSwitch() {
        return this.appletCodeSwitch;
    }

    /**
     * 页面背景图
     */
    public String getGlobalBgImg() {
        return this.globalBgImg;
    }

    /**
     * 模块标题背景图
     */
    public String getTitleBackImg() {
        return this.titleBackImg;
    }

    /**
     * 模块标题样式
     */
    public Integer getTitleStyle() {
        return this.titleStyle;
    }

    /**
     * 模块样式
     */
    public String getModuleStyle() {
        return this.moduleStyle;
    }

    /**
     * 是否启用全局调灰样式
     */
    public Boolean getOpenGrayStyle() {
        return this.openGrayStyle;
    }

    /**
     * 是否显示前言摘要
     */
    public Boolean getShowForeword() {
        return this.showForeword;
    }

    /**
     * 是否置顶变黑
     */
    public Boolean getToppingColor() {
        return this.toppingColor;
    }

    /**
     * 轮播滚动时间间隔
     */
    public Integer getFlipSpeed() {
        return this.flipSpeed;
    }

    /**
     * 首页宽度
     */
    public Integer getThemeWidth() {
        return this.themeWidth;
    }

    /**
     * 浏览量隐藏 0隐藏 1不隐藏
     */
    public Boolean getViewDisplay() {
        return this.viewDisplay;
    }

    /**
     * 是否允许复制：true允许，false禁止选择复制并拦截F12
     */
    public Boolean getAllowCopy() {
        return this.allowCopy;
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
     * 全局主题色
     */
    public void setThemeColor(final String themeColor) {
        this.themeColor = themeColor;
    }

    /**
     * 辅助色
     */
    public void setSubColor(final String subColor) {
        this.subColor = subColor;
    }

    /**
     * 列表展示形式 1标题+配图 2纯标题
     */
    public void setArticleShowType(final Integer articleShowType) {
        this.articleShowType = articleShowType;
    }

    /**
     * 菜单位置 1左侧 2右侧
     */
    public void setMenuAside(final Integer menuAside) {
        this.menuAside = menuAside;
    }

    /**
     * 菜单样式
     */
    public void setMenuStyleType(final Integer menuStyleType) {
        this.menuStyleType = menuStyleType;
    }

    /**
     * 右侧悬浮图
     */
    public void setFloatImage(final String floatImage) {
        this.floatImage = floatImage;
    }

    /**
     * 悬浮图链接
     */
    public void setFloatLink(final String floatLink) {
        this.floatLink = floatLink;
    }

    /**
     * 悬浮方式 1固定右侧 2首页漂浮
     */
    public void setFloatType(final Integer floatType) {
        this.floatType = floatType;
    }

    /**
     * 官网小程序图片开关
     */
    public void setAppletCodeSwitch(final Integer appletCodeSwitch) {
        this.appletCodeSwitch = appletCodeSwitch;
    }

    /**
     * 页面背景图
     */
    public void setGlobalBgImg(final String globalBgImg) {
        this.globalBgImg = globalBgImg;
    }

    /**
     * 模块标题背景图
     */
    public void setTitleBackImg(final String titleBackImg) {
        this.titleBackImg = titleBackImg;
    }

    /**
     * 模块标题样式
     */
    public void setTitleStyle(final Integer titleStyle) {
        this.titleStyle = titleStyle;
    }

    /**
     * 模块样式
     */
    public void setModuleStyle(final String moduleStyle) {
        this.moduleStyle = moduleStyle;
    }

    /**
     * 是否启用全局调灰样式
     */
    public void setOpenGrayStyle(final Boolean openGrayStyle) {
        this.openGrayStyle = openGrayStyle;
    }

    /**
     * 是否显示前言摘要
     */
    public void setShowForeword(final Boolean showForeword) {
        this.showForeword = showForeword;
    }

    /**
     * 是否置顶变黑
     */
    public void setToppingColor(final Boolean toppingColor) {
        this.toppingColor = toppingColor;
    }

    /**
     * 轮播滚动时间间隔
     */
    public void setFlipSpeed(final Integer flipSpeed) {
        this.flipSpeed = flipSpeed;
    }

    /**
     * 首页宽度
     */
    public void setThemeWidth(final Integer themeWidth) {
        this.themeWidth = themeWidth;
    }

    /**
     * 浏览量隐藏 0隐藏 1不隐藏
     */
    public void setViewDisplay(final Boolean viewDisplay) {
        this.viewDisplay = viewDisplay;
    }

    /**
     * 是否允许复制：true允许，false禁止选择复制并拦截F12
     */
    public void setAllowCopy(final Boolean allowCopy) {
        this.allowCopy = allowCopy;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }
}
