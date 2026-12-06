package com.shy.common.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.Date;
import java.util.List;

/**
 * @author lxl
 * @Description
 * @createTime 2026年02月27日 10:40:00
 */
public class ArticleDto {
    private Integer id;
    private Integer shId;
    /**
     * 标题
     */
    @NotBlank(message = "文章标题不能为空！")
    private String title;
    private String thumbImg;
    private Date publishTime;
    private String oldHtmlId;
    private boolean openOuterLink = false;
    private String remoteUrl;
    private Long commitUser;
    /**
     * 标题
     */
    @NotBlank(message = "文章内容不能为空！")
    private String content;
    @NotEmpty(message = "文章栏目不能为空！")
    private List<Integer> categoryIds;
    private String contentUrl;

    public ArticleDto() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 标题
     */
    public String getTitle() {
        return this.title;
    }

    public String getThumbImg() {
        return this.thumbImg;
    }

    public Date getPublishTime() {
        return this.publishTime;
    }

    public String getOldHtmlId() {
        return this.oldHtmlId;
    }

    public boolean isOpenOuterLink() {
        return this.openOuterLink;
    }

    public String getRemoteUrl() {
        return this.remoteUrl;
    }

    public Long getCommitUser() {
        return this.commitUser;
    }

    /**
     * 标题
     */
    public String getContent() {
        return this.content;
    }

    public List<Integer> getCategoryIds() {
        return this.categoryIds;
    }

    public String getContentUrl() {
        return this.contentUrl;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 标题
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    public void setPublishTime(final Date publishTime) {
        this.publishTime = publishTime;
    }

    public void setOldHtmlId(final String oldHtmlId) {
        this.oldHtmlId = oldHtmlId;
    }

    public void setOpenOuterLink(final boolean openOuterLink) {
        this.openOuterLink = openOuterLink;
    }

    public void setRemoteUrl(final String remoteUrl) {
        this.remoteUrl = remoteUrl;
    }

    public void setCommitUser(final Long commitUser) {
        this.commitUser = commitUser;
    }

    /**
     * 标题
     */
    public void setContent(final String content) {
        this.content = content;
    }

    public void setCategoryIds(final List<Integer> categoryIds) {
        this.categoryIds = categoryIds;
    }

    public void setContentUrl(final String contentUrl) {
        this.contentUrl = contentUrl;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ArticleDto)) return false;
        final ArticleDto other = (ArticleDto) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.isOpenOuterLink() != other.isOpenOuterLink()) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$commitUser = this.getCommitUser();
        final Object other$commitUser = other.getCommitUser();
        if (this$commitUser == null ? other$commitUser != null : !this$commitUser.equals(other$commitUser)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$thumbImg = this.getThumbImg();
        final Object other$thumbImg = other.getThumbImg();
        if (this$thumbImg == null ? other$thumbImg != null : !this$thumbImg.equals(other$thumbImg)) return false;
        final Object this$publishTime = this.getPublishTime();
        final Object other$publishTime = other.getPublishTime();
        if (this$publishTime == null ? other$publishTime != null : !this$publishTime.equals(other$publishTime)) return false;
        final Object this$oldHtmlId = this.getOldHtmlId();
        final Object other$oldHtmlId = other.getOldHtmlId();
        if (this$oldHtmlId == null ? other$oldHtmlId != null : !this$oldHtmlId.equals(other$oldHtmlId)) return false;
        final Object this$remoteUrl = this.getRemoteUrl();
        final Object other$remoteUrl = other.getRemoteUrl();
        if (this$remoteUrl == null ? other$remoteUrl != null : !this$remoteUrl.equals(other$remoteUrl)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$categoryIds = this.getCategoryIds();
        final Object other$categoryIds = other.getCategoryIds();
        if (this$categoryIds == null ? other$categoryIds != null : !this$categoryIds.equals(other$categoryIds)) return false;
        final Object this$contentUrl = this.getContentUrl();
        final Object other$contentUrl = other.getContentUrl();
        if (this$contentUrl == null ? other$contentUrl != null : !this$contentUrl.equals(other$contentUrl)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ArticleDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + (this.isOpenOuterLink() ? 79 : 97);
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $commitUser = this.getCommitUser();
        result = result * PRIME + ($commitUser == null ? 43 : $commitUser.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $thumbImg = this.getThumbImg();
        result = result * PRIME + ($thumbImg == null ? 43 : $thumbImg.hashCode());
        final Object $publishTime = this.getPublishTime();
        result = result * PRIME + ($publishTime == null ? 43 : $publishTime.hashCode());
        final Object $oldHtmlId = this.getOldHtmlId();
        result = result * PRIME + ($oldHtmlId == null ? 43 : $oldHtmlId.hashCode());
        final Object $remoteUrl = this.getRemoteUrl();
        result = result * PRIME + ($remoteUrl == null ? 43 : $remoteUrl.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $categoryIds = this.getCategoryIds();
        result = result * PRIME + ($categoryIds == null ? 43 : $categoryIds.hashCode());
        final Object $contentUrl = this.getContentUrl();
        result = result * PRIME + ($contentUrl == null ? 43 : $contentUrl.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ArticleDto(id=" + this.getId() + ", shId=" + this.getShId() + ", title=" + this.getTitle() + ", thumbImg=" + this.getThumbImg() + ", publishTime=" + this.getPublishTime() + ", oldHtmlId=" + this.getOldHtmlId() + ", openOuterLink=" + this.isOpenOuterLink() + ", remoteUrl=" + this.getRemoteUrl() + ", commitUser=" + this.getCommitUser() + ", content=" + this.getContent() + ", categoryIds=" + this.getCategoryIds() + ", contentUrl=" + this.getContentUrl() + ")";
    }
}
