package com.shy.common.dto;

import java.util.Date;

/**
 * @author lxl
 * @Description
 * @createTime 2025年08月08日 09:54:00
 */
public class WxMpMenuDto {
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
    private Integer no;
    /**
     * 菜单的响应动作类型.
     */
    private String type;
    /**
     * 菜单级别 最多二级
     */
    private Integer level;
    /**
     * 菜单标题，不超过16个字节，子菜单不超过60个字节.
     */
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

    public WxMpMenuDto() {
    }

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

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof WxMpMenuDto)) return false;
        final WxMpMenuDto other = (WxMpMenuDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$parentNo = this.getParentNo();
        final Object other$parentNo = other.getParentNo();
        if (this$parentNo == null ? other$parentNo != null : !this$parentNo.equals(other$parentNo)) return false;
        final Object this$no = this.getNo();
        final Object other$no = other.getNo();
        if (this$no == null ? other$no != null : !this$no.equals(other$no)) return false;
        final Object this$level = this.getLevel();
        final Object other$level = other.getLevel();
        if (this$level == null ? other$level != null : !this$level.equals(other$level)) return false;
        final Object this$mpAppId = this.getMpAppId();
        final Object other$mpAppId = other.getMpAppId();
        if (this$mpAppId == null ? other$mpAppId != null : !this$mpAppId.equals(other$mpAppId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        final Object this$appId = this.getAppId();
        final Object other$appId = other.getAppId();
        if (this$appId == null ? other$appId != null : !this$appId.equals(other$appId)) return false;
        final Object this$pagePath = this.getPagePath();
        final Object other$pagePath = other.getPagePath();
        if (this$pagePath == null ? other$pagePath != null : !this$pagePath.equals(other$pagePath)) return false;
        final Object this$url = this.getUrl();
        final Object other$url = other.getUrl();
        if (this$url == null ? other$url != null : !this$url.equals(other$url)) return false;
        final Object this$key = this.getKey();
        final Object other$key = other.getKey();
        if (this$key == null ? other$key != null : !this$key.equals(other$key)) return false;
        final Object this$mediaId = this.getMediaId();
        final Object other$mediaId = other.getMediaId();
        if (this$mediaId == null ? other$mediaId != null : !this$mediaId.equals(other$mediaId)) return false;
        final Object this$articleId = this.getArticleId();
        final Object other$articleId = other.getArticleId();
        if (this$articleId == null ? other$articleId != null : !this$articleId.equals(other$articleId)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof WxMpMenuDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $parentNo = this.getParentNo();
        result = result * PRIME + ($parentNo == null ? 43 : $parentNo.hashCode());
        final Object $no = this.getNo();
        result = result * PRIME + ($no == null ? 43 : $no.hashCode());
        final Object $level = this.getLevel();
        result = result * PRIME + ($level == null ? 43 : $level.hashCode());
        final Object $mpAppId = this.getMpAppId();
        result = result * PRIME + ($mpAppId == null ? 43 : $mpAppId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        final Object $appId = this.getAppId();
        result = result * PRIME + ($appId == null ? 43 : $appId.hashCode());
        final Object $pagePath = this.getPagePath();
        result = result * PRIME + ($pagePath == null ? 43 : $pagePath.hashCode());
        final Object $url = this.getUrl();
        result = result * PRIME + ($url == null ? 43 : $url.hashCode());
        final Object $key = this.getKey();
        result = result * PRIME + ($key == null ? 43 : $key.hashCode());
        final Object $mediaId = this.getMediaId();
        result = result * PRIME + ($mediaId == null ? 43 : $mediaId.hashCode());
        final Object $articleId = this.getArticleId();
        result = result * PRIME + ($articleId == null ? 43 : $articleId.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "WxMpMenuDto(id=" + this.getId() + ", mpAppId=" + this.getMpAppId() + ", parentNo=" + this.getParentNo() + ", no=" + this.getNo() + ", type=" + this.getType() + ", level=" + this.getLevel() + ", name=" + this.getName() + ", appId=" + this.getAppId() + ", pagePath=" + this.getPagePath() + ", url=" + this.getUrl() + ", key=" + this.getKey() + ", mediaId=" + this.getMediaId() + ", articleId=" + this.getArticleId() + ", content=" + this.getContent() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
