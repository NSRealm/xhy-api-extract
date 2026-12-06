package com.shy.db.entity;

import com.shy.common.dto.TenantShIdBody;
import com.shy.common.util.Valid;
import io.swagger.v3.oas.annotations.media.Schema;
import javax.persistence.*;
import javax.validation.constraints.Max;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Date;

/**
 * 论坛主题帖实体类
 * 用于存储论坛的主题帖信息
 *
 * @author shy
 * @since 2024-04-29
 */
@Schema(description = "论坛主题帖信息")
@Table(name = "xhy_forum_topic_post")
public class XhyForumTopicPost implements TenantShIdBody {
    /**
     * 主题帖ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "主题帖ID")
    @NotNull(groups = Valid.Update.class, message = "id不能为空")
    private Long id;
    /**
     * 协会ID
     */
    @Column(name = "sh_id")
    @Schema(description = "协会ID")
    private Integer shId;
    /**
     * 主题帖标题
     */
    @Column(name = "title")
    @Schema(description = "主题帖标题")
    @NotNull(groups = Valid.Create.class, message = "主题帖标题不能为空")
    @Size(max = 200, groups = {Valid.Create.class, Valid.Update.class}, message = "标题长度不能超过200字符!")
    private String title;
    /**
     * 主题帖内容
     */
    @Column(name = "content")
    @Schema(description = "主题帖内容")
    @NotNull(groups = Valid.Create.class, message = "主题帖内容不能为空")
    private String content;
    /**
     * 所属板块ID
     */
    @Column(name = "category_id")
    @Schema(description = "所属板块ID")
    @NotNull(groups = Valid.Create.class, message = "所属板块ID不能为空")
    private Long categoryId;
    /**
     * 发帖用户ID
     */
    @Column(name = "user_id")
    @Schema(description = "发帖用户ID")
    private Long userId;
    /**
     * 浏览次数
     */
    @Column(name = "view_count")
    @Schema(description = "浏览次数")
    private Integer viewCount;
    /**
     * 点赞次数
     */
    @Column(name = "like_count")
    @Schema(description = "点赞次数")
    private Integer likeCount;
    /**
     * 评论次数
     */
    @Column(name = "comment_count")
    @Schema(description = "评论次数")
    private Integer commentCount;
    /**
     * 是否置顶：false-未置顶，true-已置顶
     */
    @Column(name = "is_top")
    @Schema(description = "是否置顶：false-未置顶，true-已置顶")
    private Boolean isTop;
    /**
     * 创建时间
     */
    @Column(name = "create_time")
    @Schema(description = "创建时间")
    private Date createTime;
    /**
     * 更新时间
     */
    @Column(name = "update_time")
    @Schema(description = "更新时间")
    private Date updateTime;
    /**
     * 是否删除：false-未删除，true-已删除
     */
    @Column(name = "deleted")
    @Schema(description = "是否删除：false-未删除，true-已删除")
    private Boolean deleted;

    public XhyForumTopicPost() {
    }

    /**
     * 主题帖ID
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 协会ID
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 主题帖标题
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 主题帖内容
     */
    public String getContent() {
        return this.content;
    }

    /**
     * 所属板块ID
     */
    public Long getCategoryId() {
        return this.categoryId;
    }

    /**
     * 发帖用户ID
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 浏览次数
     */
    public Integer getViewCount() {
        return this.viewCount;
    }

    /**
     * 点赞次数
     */
    public Integer getLikeCount() {
        return this.likeCount;
    }

    /**
     * 评论次数
     */
    public Integer getCommentCount() {
        return this.commentCount;
    }

    /**
     * 是否置顶：false-未置顶，true-已置顶
     */
    public Boolean getIsTop() {
        return this.isTop;
    }

    /**
     * 创建时间
     */
    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 更新时间
     */
    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 是否删除：false-未删除，true-已删除
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * 主题帖ID
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 协会ID
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 主题帖标题
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 主题帖内容
     */
    public void setContent(final String content) {
        this.content = content;
    }

    /**
     * 所属板块ID
     */
    public void setCategoryId(final Long categoryId) {
        this.categoryId = categoryId;
    }

    /**
     * 发帖用户ID
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 浏览次数
     */
    public void setViewCount(final Integer viewCount) {
        this.viewCount = viewCount;
    }

    /**
     * 点赞次数
     */
    public void setLikeCount(final Integer likeCount) {
        this.likeCount = likeCount;
    }

    /**
     * 评论次数
     */
    public void setCommentCount(final Integer commentCount) {
        this.commentCount = commentCount;
    }

    /**
     * 是否置顶：false-未置顶，true-已置顶
     */
    public void setIsTop(final Boolean isTop) {
        this.isTop = isTop;
    }

    /**
     * 创建时间
     */
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 更新时间
     */
    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 是否删除：false-未删除，true-已删除
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyForumTopicPost)) return false;
        final XhyForumTopicPost other = (XhyForumTopicPost) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$categoryId = this.getCategoryId();
        final Object other$categoryId = other.getCategoryId();
        if (this$categoryId == null ? other$categoryId != null : !this$categoryId.equals(other$categoryId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$viewCount = this.getViewCount();
        final Object other$viewCount = other.getViewCount();
        if (this$viewCount == null ? other$viewCount != null : !this$viewCount.equals(other$viewCount)) return false;
        final Object this$likeCount = this.getLikeCount();
        final Object other$likeCount = other.getLikeCount();
        if (this$likeCount == null ? other$likeCount != null : !this$likeCount.equals(other$likeCount)) return false;
        final Object this$commentCount = this.getCommentCount();
        final Object other$commentCount = other.getCommentCount();
        if (this$commentCount == null ? other$commentCount != null : !this$commentCount.equals(other$commentCount)) return false;
        final Object this$isTop = this.getIsTop();
        final Object other$isTop = other.getIsTop();
        if (this$isTop == null ? other$isTop != null : !this$isTop.equals(other$isTop)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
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
        return other instanceof XhyForumTopicPost;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $categoryId = this.getCategoryId();
        result = result * PRIME + ($categoryId == null ? 43 : $categoryId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $viewCount = this.getViewCount();
        result = result * PRIME + ($viewCount == null ? 43 : $viewCount.hashCode());
        final Object $likeCount = this.getLikeCount();
        result = result * PRIME + ($likeCount == null ? 43 : $likeCount.hashCode());
        final Object $commentCount = this.getCommentCount();
        result = result * PRIME + ($commentCount == null ? 43 : $commentCount.hashCode());
        final Object $isTop = this.getIsTop();
        result = result * PRIME + ($isTop == null ? 43 : $isTop.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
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
        return "XhyForumTopicPost(id=" + this.getId() + ", shId=" + this.getShId() + ", title=" + this.getTitle() + ", content=" + this.getContent() + ", categoryId=" + this.getCategoryId() + ", userId=" + this.getUserId() + ", viewCount=" + this.getViewCount() + ", likeCount=" + this.getLikeCount() + ", commentCount=" + this.getCommentCount() + ", isTop=" + this.getIsTop() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
