package com.info.entity.po;

import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 公众号素材
 * </p>
 *
 * @author 
 * @since 2025-04-25
 */
@TableName("xhy_wx_mp_material")
public class XhyWxMpMaterial implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    /**
     * 公众号appId
     */
    private String appId;
    /**
     * 素材类型 1图片 2视频 3音频 4图文
     */
    private Integer type;
    /**
     * 图文页的URL，或者，当获取的列表是图片素材列表时，该字段是图片的URL
     */
    private String url;
    /**
     * 图文消息的封面图片素材
     */
    private String thumbUrl;
    /**
     * 图文消息的标题
     */
    private String title;
    /**
     * 素材id
     */
    private String mediaId;
    /**
     * 是否同步到系统新闻
     */
    private Boolean hasSync;
    private Date createTime;
    private Date updateTime;

    public Long getId() {
        return this.id;
    }

    /**
     * 公众号appId
     */
    public String getAppId() {
        return this.appId;
    }

    /**
     * 素材类型 1图片 2视频 3音频 4图文
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 图文页的URL，或者，当获取的列表是图片素材列表时，该字段是图片的URL
     */
    public String getUrl() {
        return this.url;
    }

    /**
     * 图文消息的封面图片素材
     */
    public String getThumbUrl() {
        return this.thumbUrl;
    }

    /**
     * 图文消息的标题
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 素材id
     */
    public String getMediaId() {
        return this.mediaId;
    }

    /**
     * 是否同步到系统新闻
     */
    public Boolean getHasSync() {
        return this.hasSync;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 公众号appId
     */
    public void setAppId(final String appId) {
        this.appId = appId;
    }

    /**
     * 素材类型 1图片 2视频 3音频 4图文
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 图文页的URL，或者，当获取的列表是图片素材列表时，该字段是图片的URL
     */
    public void setUrl(final String url) {
        this.url = url;
    }

    /**
     * 图文消息的封面图片素材
     */
    public void setThumbUrl(final String thumbUrl) {
        this.thumbUrl = thumbUrl;
    }

    /**
     * 图文消息的标题
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 素材id
     */
    public void setMediaId(final String mediaId) {
        this.mediaId = mediaId;
    }

    /**
     * 是否同步到系统新闻
     */
    public void setHasSync(final Boolean hasSync) {
        this.hasSync = hasSync;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }
}
