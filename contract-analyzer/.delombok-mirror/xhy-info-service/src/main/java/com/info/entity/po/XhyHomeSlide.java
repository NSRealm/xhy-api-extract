package com.info.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.shy.common.itfc.HasSort;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 
 * </p>
 *
 * @author 
 * @since 2025-04-23
 */
@TableName("xhy_home_slide")
public class XhyHomeSlide implements Serializable, HasSort<Integer> {
    private static final long serialVersionUID = 1L;
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    /**
     * 商会id
     */
    private Integer shId;
    /**
     * 发布信息类型，0需求 1供应 2企业展示 其余为对应栏目categorySn
     */
    private Integer infoType;
    /**
     * 轮播图片对应的文章id
     */
    private Long articleId;
    /**
     * 轮播顺序号
     */
    private Integer sortOrder;
    /**
     * 主题
     */
    private String slideTitle;
    /**
     * 轮播图片
     */
    private String slideImg;
    /**
     * 发布时间，或上线时间
     */
    private Date publishTime;
    /**
     * 发布的状态
     */
    private Integer publishStatus;
    /**
     * 1-网站轮播图，0-小程序轮播图 2-活动列表轮播图
     */
    private Integer slideType;
    /**
     * 一级类别序列号
     */
    private Integer parentSn;
    /**
     * 小程序判断5时为跳转供求，无其他用途，可用来存放跳转外部小程序appId
     */
    private String wxPath;
    /**
     * 外链
     */
    private String link;
    private Date createTime;
    private Date updateTime;
    /**
     * 是否软删除1表示删除
     */
    @TableLogic
    private Integer deleted;
    private Integer isPc;

    public Integer getId() {
        return this.id;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 发布信息类型，0需求 1供应 2企业展示 其余为对应栏目categorySn
     */
    public Integer getInfoType() {
        return this.infoType;
    }

    /**
     * 轮播图片对应的文章id
     */
    public Long getArticleId() {
        return this.articleId;
    }

    /**
     * 轮播顺序号
     */
    public Integer getSortOrder() {
        return this.sortOrder;
    }

    /**
     * 主题
     */
    public String getSlideTitle() {
        return this.slideTitle;
    }

    /**
     * 轮播图片
     */
    public String getSlideImg() {
        return this.slideImg;
    }

    /**
     * 发布时间，或上线时间
     */
    public Date getPublishTime() {
        return this.publishTime;
    }

    /**
     * 发布的状态
     */
    public Integer getPublishStatus() {
        return this.publishStatus;
    }

    /**
     * 1-网站轮播图，0-小程序轮播图 2-活动列表轮播图
     */
    public Integer getSlideType() {
        return this.slideType;
    }

    /**
     * 一级类别序列号
     */
    public Integer getParentSn() {
        return this.parentSn;
    }

    /**
     * 小程序判断5时为跳转供求，无其他用途，可用来存放跳转外部小程序appId
     */
    public String getWxPath() {
        return this.wxPath;
    }

    /**
     * 外链
     */
    public String getLink() {
        return this.link;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 是否软删除1表示删除
     */
    public Integer getDeleted() {
        return this.deleted;
    }

    public Integer getIsPc() {
        return this.isPc;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 发布信息类型，0需求 1供应 2企业展示 其余为对应栏目categorySn
     */
    public void setInfoType(final Integer infoType) {
        this.infoType = infoType;
    }

    /**
     * 轮播图片对应的文章id
     */
    public void setArticleId(final Long articleId) {
        this.articleId = articleId;
    }

    /**
     * 轮播顺序号
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 主题
     */
    public void setSlideTitle(final String slideTitle) {
        this.slideTitle = slideTitle;
    }

    /**
     * 轮播图片
     */
    public void setSlideImg(final String slideImg) {
        this.slideImg = slideImg;
    }

    /**
     * 发布时间，或上线时间
     */
    public void setPublishTime(final Date publishTime) {
        this.publishTime = publishTime;
    }

    /**
     * 发布的状态
     */
    public void setPublishStatus(final Integer publishStatus) {
        this.publishStatus = publishStatus;
    }

    /**
     * 1-网站轮播图，0-小程序轮播图 2-活动列表轮播图
     */
    public void setSlideType(final Integer slideType) {
        this.slideType = slideType;
    }

    /**
     * 一级类别序列号
     */
    public void setParentSn(final Integer parentSn) {
        this.parentSn = parentSn;
    }

    /**
     * 小程序判断5时为跳转供求，无其他用途，可用来存放跳转外部小程序appId
     */
    public void setWxPath(final String wxPath) {
        this.wxPath = wxPath;
    }

    /**
     * 外链
     */
    public void setLink(final String link) {
        this.link = link;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 是否软删除1表示删除
     */
    public void setDeleted(final Integer deleted) {
        this.deleted = deleted;
    }

    public void setIsPc(final Integer isPc) {
        this.isPc = isPc;
    }
}
