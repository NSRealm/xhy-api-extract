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
 * 论坛回帖实体类
 * 用于存储论坛的回帖信息
 *
 * @author shy
 * @since 2024-04-29
 */
@Schema(description = "论坛回帖信息")
@Table(name = "xhy_forum_reply_post")
public class XhyForumReplyPost implements TenantShIdBody {
    /**
     * 回帖ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "回帖ID")
    @NotNull(groups = Valid.Update.class, message = "id不能为空")
    private Long id;
    /**
     * 协会ID
     */
    @Column(name = "sh_id")
    @Schema(description = "协会ID")
    private Integer shId;
    /**
     * 回帖内容
     */
    @Column(name = "content")
    @Schema(description = "回帖内容")
    @NotNull(groups = Valid.Create.class, message = "回帖内容不能为空")
    @Size(max = 500, groups = {Valid.Create.class, Valid.Update.class}, message = "回帖内容不能超过500字符!")
    private String content;
    /**
     * 回帖图片
     */
    @Column(name = "picture")
    @Schema(description = "回帖图片")
    @Size(max = 2000, groups = {Valid.Create.class, Valid.Update.class}, message = "图片链接长度超过限制!")
    private String picture;
    /**
     * 所属主题帖ID
     */
    @Column(name = "topic_id")
    @Schema(description = "所属主题帖ID")
    @NotNull(groups = Valid.Create.class, message = "所属主题帖ID不能为空")
    private Long topicId;
    /**
     * 父回帖ID，如果是直接回复主题帖则为null
     */
    @Column(name = "parent_id")
    @Schema(description = "父回帖ID，如果是直接回复主题帖则为null")
    private Long parentId;
    /**
     * 发帖用户ID
     */
    @Column(name = "user_id")
    @Schema(description = "发帖用户ID")
    private Long userId;
    /**
     * 点赞次数
     */
    @Column(name = "like_count")
    @Schema(description = "点赞次数")
    private Integer likeCount;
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
    /**
     * 是否置顶：false-未置顶，true-已置顶
     */
    @Column(name = "is_top")
    @Schema(description = "是否置顶：false-未置顶，true-已置顶")
    private Boolean isTop;

    public XhyForumReplyPost() {
    }

    /**
     * 回帖ID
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
     * 回帖内容
     */
    public String getContent() {
        return this.content;
    }

    /**
     * 回帖图片
     */
    public String getPicture() {
        return this.picture;
    }

    /**
     * 所属主题帖ID
     */
    public Long getTopicId() {
        return this.topicId;
    }

    /**
     * 父回帖ID，如果是直接回复主题帖则为null
     */
    public Long getParentId() {
        return this.parentId;
    }

    /**
     * 发帖用户ID
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 点赞次数
     */
    public Integer getLikeCount() {
        return this.likeCount;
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
     * 是否置顶：false-未置顶，true-已置顶
     */
    public Boolean getIsTop() {
        return this.isTop;
    }

    /**
     * 回帖ID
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
     * 回帖内容
     */
    public void setContent(final String content) {
        this.content = content;
    }

    /**
     * 回帖图片
     */
    public void setPicture(final String picture) {
        this.picture = picture;
    }

    /**
     * 所属主题帖ID
     */
    public void setTopicId(final Long topicId) {
        this.topicId = topicId;
    }

    /**
     * 父回帖ID，如果是直接回复主题帖则为null
     */
    public void setParentId(final Long parentId) {
        this.parentId = parentId;
    }

    /**
     * 发帖用户ID
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 点赞次数
     */
    public void setLikeCount(final Integer likeCount) {
        this.likeCount = likeCount;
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

    /**
     * 是否置顶：false-未置顶，true-已置顶
     */
    public void setIsTop(final Boolean isTop) {
        this.isTop = isTop;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyForumReplyPost)) return false;
        final XhyForumReplyPost other = (XhyForumReplyPost) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$topicId = this.getTopicId();
        final Object other$topicId = other.getTopicId();
        if (this$topicId == null ? other$topicId != null : !this$topicId.equals(other$topicId)) return false;
        final Object this$parentId = this.getParentId();
        final Object other$parentId = other.getParentId();
        if (this$parentId == null ? other$parentId != null : !this$parentId.equals(other$parentId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$likeCount = this.getLikeCount();
        final Object other$likeCount = other.getLikeCount();
        if (this$likeCount == null ? other$likeCount != null : !this$likeCount.equals(other$likeCount)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$isTop = this.getIsTop();
        final Object other$isTop = other.getIsTop();
        if (this$isTop == null ? other$isTop != null : !this$isTop.equals(other$isTop)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$picture = this.getPicture();
        final Object other$picture = other.getPicture();
        if (this$picture == null ? other$picture != null : !this$picture.equals(other$picture)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyForumReplyPost;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $topicId = this.getTopicId();
        result = result * PRIME + ($topicId == null ? 43 : $topicId.hashCode());
        final Object $parentId = this.getParentId();
        result = result * PRIME + ($parentId == null ? 43 : $parentId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $likeCount = this.getLikeCount();
        result = result * PRIME + ($likeCount == null ? 43 : $likeCount.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $isTop = this.getIsTop();
        result = result * PRIME + ($isTop == null ? 43 : $isTop.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $picture = this.getPicture();
        result = result * PRIME + ($picture == null ? 43 : $picture.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyForumReplyPost(id=" + this.getId() + ", shId=" + this.getShId() + ", content=" + this.getContent() + ", picture=" + this.getPicture() + ", topicId=" + this.getTopicId() + ", parentId=" + this.getParentId() + ", userId=" + this.getUserId() + ", likeCount=" + this.getLikeCount() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", isTop=" + this.getIsTop() + ")";
    }
}
