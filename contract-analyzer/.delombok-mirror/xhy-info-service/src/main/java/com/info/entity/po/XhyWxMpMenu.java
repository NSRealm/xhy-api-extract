package com.info.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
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
 * @since 2025-06-19
 */
@TableName("xhy_wx_mp_menu")
public class XhyWxMpMenu implements Serializable {
    private static final long serialVersionUID = 1L;
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    /**
     * 公众号appId
     */
    private String mpAppId;
    /**
     * 父级菜单编号
     */
    private Integer parentNo;
    /**
     * 菜单编号
     */
    @TableField("`no`")
    private Integer no;
    /**
     * 菜单的响应动作类型.
     */
    @TableField("`type`")
    private String type;
    /**
     * 菜单级别 最多二级
     */
    @TableField("`level`")
    private Integer level;
    /**
     * 菜单标题，不超过16个字节，子菜单不超过60个字节.
     */
    @TableField("`name`")
    private String name;
    /**
     * 小程序的appid.
     */
    private String appId;
    /**
     * 小程序的页面路径.
     */
    private String pagePath;
    /**
     * 网页链接.
     */
    private String url;
    /**
     * 菜单KEY值，用于消息接口推送，不超过128字节.
     */
    @TableField("`key`")
    private String key;
    /**
     * 永久素材接口返回的合法media_id.
     */
    private String mediaId;
    /**
     * 图文消息id
     */
    private String articleId;
    /**
     * 文字内容
     */
    private String content;
    private Date createTime;
    private Date updateTime;

    public Integer getId() {
        return this.id;
    }

    /**
     * 公众号appId
     */
    public String getMpAppId() {
        return this.mpAppId;
    }

    /**
     * 父级菜单编号
     */
    public Integer getParentNo() {
        return this.parentNo;
    }

    /**
     * 菜单编号
     */
    public Integer getNo() {
        return this.no;
    }

    /**
     * 菜单的响应动作类型.
     */
    public String getType() {
        return this.type;
    }

    /**
     * 菜单级别 最多二级
     */
    public Integer getLevel() {
        return this.level;
    }

    /**
     * 菜单标题，不超过16个字节，子菜单不超过60个字节.
     */
    public String getName() {
        return this.name;
    }

    /**
     * 小程序的appid.
     */
    public String getAppId() {
        return this.appId;
    }

    /**
     * 小程序的页面路径.
     */
    public String getPagePath() {
        return this.pagePath;
    }

    /**
     * 网页链接.
     */
    public String getUrl() {
        return this.url;
    }

    /**
     * 菜单KEY值，用于消息接口推送，不超过128字节.
     */
    public String getKey() {
        return this.key;
    }

    /**
     * 永久素材接口返回的合法media_id.
     */
    public String getMediaId() {
        return this.mediaId;
    }

    /**
     * 图文消息id
     */
    public String getArticleId() {
        return this.articleId;
    }

    /**
     * 文字内容
     */
    public String getContent() {
        return this.content;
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

    /**
     * 公众号appId
     */
    public void setMpAppId(final String mpAppId) {
        this.mpAppId = mpAppId;
    }

    /**
     * 父级菜单编号
     */
    public void setParentNo(final Integer parentNo) {
        this.parentNo = parentNo;
    }

    /**
     * 菜单编号
     */
    public void setNo(final Integer no) {
        this.no = no;
    }

    /**
     * 菜单的响应动作类型.
     */
    public void setType(final String type) {
        this.type = type;
    }

    /**
     * 菜单级别 最多二级
     */
    public void setLevel(final Integer level) {
        this.level = level;
    }

    /**
     * 菜单标题，不超过16个字节，子菜单不超过60个字节.
     */
    public void setName(final String name) {
        this.name = name;
    }

    /**
     * 小程序的appid.
     */
    public void setAppId(final String appId) {
        this.appId = appId;
    }

    /**
     * 小程序的页面路径.
     */
    public void setPagePath(final String pagePath) {
        this.pagePath = pagePath;
    }

    /**
     * 网页链接.
     */
    public void setUrl(final String url) {
        this.url = url;
    }

    /**
     * 菜单KEY值，用于消息接口推送，不超过128字节.
     */
    public void setKey(final String key) {
        this.key = key;
    }

    /**
     * 永久素材接口返回的合法media_id.
     */
    public void setMediaId(final String mediaId) {
        this.mediaId = mediaId;
    }

    /**
     * 图文消息id
     */
    public void setArticleId(final String articleId) {
        this.articleId = articleId;
    }

    /**
     * 文字内容
     */
    public void setContent(final String content) {
        this.content = content;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }
}
