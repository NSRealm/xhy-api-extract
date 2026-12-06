package com.shy.db.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonView;
import com.shy.common.dto.TenantShIdBody;
import com.shy.common.enums.ArticleTypeEnum;
import com.shy.common.itfc.HasSort;
import com.shy.common.itfc.ListView;
import com.shy.common.util.ArticleContentUtil;
import com.shy.common.util.Valid;
import org.apache.commons.lang3.StringUtils;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_ad_space`")
public class ZpAdSpace implements Serializable, HasSort<Integer>, TenantShIdBody {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @NotNull(groups = Valid.Update.class, message = "id can\'t be null!")
    @JsonView(ListView.class)
    private Integer id;
    @Column(name = "`sh_id`")
    @JsonView(ListView.class)
    private Integer shId;
    @Column(name = "`banner_img`")
    @NotBlank(groups = Valid.Create.class, message = "bannerImg can\'t be null!")
    @JsonView(ListView.class)
    private String bannerImg;
    @Column(name = "`title`")
    @NotBlank(groups = Valid.Create.class, message = "title can\'t be null!")
    @JsonView(ListView.class)
    private String title;
    /**
     * 指向article_content表
     */
    @Column(name = "`content_id`")
    private Long contentId;
    @Column(name = "`content_url`")
    @JsonInclude(JsonInclude.Include.ALWAYS)
    private String contentUrl;
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    @Column(name = "`online`")
    private Boolean online;
    // 小程序首页广告位列表靠此字段区分「内跳页面 / 外部小程序」；r34022 引入 ListView 视图时漏标，
    // 导致 wx/adSpace 不返回该字段（前端拿到 undefined 恒走内部跳转），故必须纳入 ListView 视图
    /**
     * 跳转类型 0内部跳转 1外部小程序
     */
    @Column(name = "`outer`")
    @NotNull(groups = Valid.Create.class, message = "outer can\'t be null!")
    @JsonView(ListView.class)
    private Boolean outer;
    @Column(name = "`app_id`")
    @JsonView(ListView.class)
    private String appId;
    @Column(name = "`page_path`")
    @JsonView(ListView.class)
    private String pagePath;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Transient
    private String article;

    public String articleContent() {
        return ArticleContentUtil.getFullContent(contentUrl, getShId(), getContentId(), ArticleTypeEnum.AD_SPACE, getUpdateTime());
    }

    private static final long serialVersionUID = 1L;

    public ZpAdSpace() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getBannerImg() {
        return this.bannerImg;
    }

    public String getTitle() {
        return this.title;
    }

    /**
     * 指向article_content表
     */
    public Long getContentId() {
        return this.contentId;
    }

    public String getContentUrl() {
        return this.contentUrl;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Boolean getOnline() {
        return this.online;
    }

    /**
     * 跳转类型 0内部跳转 1外部小程序
     */
    public Boolean getOuter() {
        return this.outer;
    }

    public String getAppId() {
        return this.appId;
    }

    public String getPagePath() {
        return this.pagePath;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public String getArticle() {
        return this.article;
    }

    @JsonView(ListView.class)
    public void setId(final Integer id) {
        this.id = id;
    }

    @JsonView(ListView.class)
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    @JsonView(ListView.class)
    public void setBannerImg(final String bannerImg) {
        this.bannerImg = bannerImg;
    }

    @JsonView(ListView.class)
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 指向article_content表
     */
    public void setContentId(final Long contentId) {
        this.contentId = contentId;
    }

    public void setContentUrl(final String contentUrl) {
        this.contentUrl = contentUrl;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setOnline(final Boolean online) {
        this.online = online;
    }

    /**
     * 跳转类型 0内部跳转 1外部小程序
     */
    @JsonView(ListView.class)
    public void setOuter(final Boolean outer) {
        this.outer = outer;
    }

    @JsonView(ListView.class)
    public void setAppId(final String appId) {
        this.appId = appId;
    }

    @JsonView(ListView.class)
    public void setPagePath(final String pagePath) {
        this.pagePath = pagePath;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setArticle(final String article) {
        this.article = article;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpAdSpace)) return false;
        final ZpAdSpace other = (ZpAdSpace) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$contentId = this.getContentId();
        final Object other$contentId = other.getContentId();
        if (this$contentId == null ? other$contentId != null : !this$contentId.equals(other$contentId)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$online = this.getOnline();
        final Object other$online = other.getOnline();
        if (this$online == null ? other$online != null : !this$online.equals(other$online)) return false;
        final Object this$outer = this.getOuter();
        final Object other$outer = other.getOuter();
        if (this$outer == null ? other$outer != null : !this$outer.equals(other$outer)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$bannerImg = this.getBannerImg();
        final Object other$bannerImg = other.getBannerImg();
        if (this$bannerImg == null ? other$bannerImg != null : !this$bannerImg.equals(other$bannerImg)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$contentUrl = this.getContentUrl();
        final Object other$contentUrl = other.getContentUrl();
        if (this$contentUrl == null ? other$contentUrl != null : !this$contentUrl.equals(other$contentUrl)) return false;
        final Object this$appId = this.getAppId();
        final Object other$appId = other.getAppId();
        if (this$appId == null ? other$appId != null : !this$appId.equals(other$appId)) return false;
        final Object this$pagePath = this.getPagePath();
        final Object other$pagePath = other.getPagePath();
        if (this$pagePath == null ? other$pagePath != null : !this$pagePath.equals(other$pagePath)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$article = this.getArticle();
        final Object other$article = other.getArticle();
        if (this$article == null ? other$article != null : !this$article.equals(other$article)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpAdSpace;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $contentId = this.getContentId();
        result = result * PRIME + ($contentId == null ? 43 : $contentId.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $online = this.getOnline();
        result = result * PRIME + ($online == null ? 43 : $online.hashCode());
        final Object $outer = this.getOuter();
        result = result * PRIME + ($outer == null ? 43 : $outer.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $bannerImg = this.getBannerImg();
        result = result * PRIME + ($bannerImg == null ? 43 : $bannerImg.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $contentUrl = this.getContentUrl();
        result = result * PRIME + ($contentUrl == null ? 43 : $contentUrl.hashCode());
        final Object $appId = this.getAppId();
        result = result * PRIME + ($appId == null ? 43 : $appId.hashCode());
        final Object $pagePath = this.getPagePath();
        result = result * PRIME + ($pagePath == null ? 43 : $pagePath.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $article = this.getArticle();
        result = result * PRIME + ($article == null ? 43 : $article.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpAdSpace(id=" + this.getId() + ", shId=" + this.getShId() + ", bannerImg=" + this.getBannerImg() + ", title=" + this.getTitle() + ", contentId=" + this.getContentId() + ", contentUrl=" + this.getContentUrl() + ", sortOrder=" + this.getSortOrder() + ", online=" + this.getOnline() + ", outer=" + this.getOuter() + ", appId=" + this.getAppId() + ", pagePath=" + this.getPagePath() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", article=" + this.getArticle() + ")";
    }
}
