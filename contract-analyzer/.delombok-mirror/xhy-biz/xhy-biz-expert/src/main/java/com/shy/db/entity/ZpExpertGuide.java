package com.shy.db.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.shy.common.dto.TenantShIdBody;
import com.shy.common.util.Valid;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_expert_guide`")
public class ZpExpertGuide implements Serializable, TenantShIdBody {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @NotNull(groups = Valid.Update.class, message = "id can\'t be null!")
    private Integer id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`expert_id`")
    @NotNull(groups = Valid.Create.class, message = "expertId can\'t be null!")
    private Long expertId;
    @Column(name = "`user_id`")
    @NotNull(groups = Valid.Create.class, message = "userId can\'t be null!")
    private Long userId;
    @Column(name = "`publish_status`")
    private Boolean publishStatus;
    @Column(name = "`thumb_img`")
    private String thumbImg;
    @Column(name = "`content_id`")
    private Long contentId;
    @Column(name = "`content_url`")
    @JsonInclude(JsonInclude.Include.ALWAYS)
    private String contentUrl;
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    @Column(name = "`content_style`")
    private Integer contentStyle;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private String content;
    /**
     * 用户名称
     */
    @Transient
    private String username;
    private static final long serialVersionUID = 1L;

    public ZpExpertGuide() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getExpertId() {
        return this.expertId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Boolean getPublishStatus() {
        return this.publishStatus;
    }

    public String getThumbImg() {
        return this.thumbImg;
    }

    public Long getContentId() {
        return this.contentId;
    }

    public String getContentUrl() {
        return this.contentUrl;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Integer getContentStyle() {
        return this.contentStyle;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public String getContent() {
        return this.content;
    }

    /**
     * 用户名称
     */
    public String getUsername() {
        return this.username;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setExpertId(final Long expertId) {
        this.expertId = expertId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setPublishStatus(final Boolean publishStatus) {
        this.publishStatus = publishStatus;
    }

    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    public void setContentId(final Long contentId) {
        this.contentId = contentId;
    }

    public void setContentUrl(final String contentUrl) {
        this.contentUrl = contentUrl;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setContentStyle(final Integer contentStyle) {
        this.contentStyle = contentStyle;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setContent(final String content) {
        this.content = content;
    }

    /**
     * 用户名称
     */
    public void setUsername(final String username) {
        this.username = username;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpExpertGuide)) return false;
        final ZpExpertGuide other = (ZpExpertGuide) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$expertId = this.getExpertId();
        final Object other$expertId = other.getExpertId();
        if (this$expertId == null ? other$expertId != null : !this$expertId.equals(other$expertId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$publishStatus = this.getPublishStatus();
        final Object other$publishStatus = other.getPublishStatus();
        if (this$publishStatus == null ? other$publishStatus != null : !this$publishStatus.equals(other$publishStatus)) return false;
        final Object this$contentId = this.getContentId();
        final Object other$contentId = other.getContentId();
        if (this$contentId == null ? other$contentId != null : !this$contentId.equals(other$contentId)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$contentStyle = this.getContentStyle();
        final Object other$contentStyle = other.getContentStyle();
        if (this$contentStyle == null ? other$contentStyle != null : !this$contentStyle.equals(other$contentStyle)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$thumbImg = this.getThumbImg();
        final Object other$thumbImg = other.getThumbImg();
        if (this$thumbImg == null ? other$thumbImg != null : !this$thumbImg.equals(other$thumbImg)) return false;
        final Object this$contentUrl = this.getContentUrl();
        final Object other$contentUrl = other.getContentUrl();
        if (this$contentUrl == null ? other$contentUrl != null : !this$contentUrl.equals(other$contentUrl)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpExpertGuide;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $expertId = this.getExpertId();
        result = result * PRIME + ($expertId == null ? 43 : $expertId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $publishStatus = this.getPublishStatus();
        result = result * PRIME + ($publishStatus == null ? 43 : $publishStatus.hashCode());
        final Object $contentId = this.getContentId();
        result = result * PRIME + ($contentId == null ? 43 : $contentId.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $contentStyle = this.getContentStyle();
        result = result * PRIME + ($contentStyle == null ? 43 : $contentStyle.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $thumbImg = this.getThumbImg();
        result = result * PRIME + ($thumbImg == null ? 43 : $thumbImg.hashCode());
        final Object $contentUrl = this.getContentUrl();
        result = result * PRIME + ($contentUrl == null ? 43 : $contentUrl.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpExpertGuide(id=" + this.getId() + ", shId=" + this.getShId() + ", expertId=" + this.getExpertId() + ", userId=" + this.getUserId() + ", publishStatus=" + this.getPublishStatus() + ", thumbImg=" + this.getThumbImg() + ", contentId=" + this.getContentId() + ", contentUrl=" + this.getContentUrl() + ", sortOrder=" + this.getSortOrder() + ", contentStyle=" + this.getContentStyle() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", content=" + this.getContent() + ", username=" + this.getUsername() + ")";
    }
}
