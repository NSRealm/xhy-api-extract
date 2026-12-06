package com.shy.db.entity;

import com.shy.common.util.Valid;
import io.swagger.v3.oas.annotations.media.Schema;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 点赞实体类
 */
@Schema(description = "点赞信息")
@Table(name = "xhy_forum_like")
public class XhyForumLike {
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "主键ID")
    private Long id;
    /**
     * 用户ID
     */
    @Column(name = "user_id")
    @Schema(description = "用户ID")
    private Long userId;
    /**
     * 目标ID（帖子ID或回复ID）
     */
    @Column(name = "target_id")
    @Schema(description = "目标ID（帖子ID或回复ID）")
    private Long targetId;
    /**
     * 目标类型（1：帖子，2：回复）
     */
    @Column(name = "target_type")
    @Schema(description = "目标类型（1：帖子，2：回复）")
    private Integer targetType;
    /**
     * 是否删除
     */
    @Column(name = "deleted")
    @Schema(description = "是否删除：false-未删除，true-已删除")
    private Boolean deleted;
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

    public XhyForumLike() {
    }

    /**
     * 主键ID
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 用户ID
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 目标ID（帖子ID或回复ID）
     */
    public Long getTargetId() {
        return this.targetId;
    }

    /**
     * 目标类型（1：帖子，2：回复）
     */
    public Integer getTargetType() {
        return this.targetType;
    }

    /**
     * 是否删除
     */
    public Boolean getDeleted() {
        return this.deleted;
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
     * 主键ID
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 用户ID
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 目标ID（帖子ID或回复ID）
     */
    public void setTargetId(final Long targetId) {
        this.targetId = targetId;
    }

    /**
     * 目标类型（1：帖子，2：回复）
     */
    public void setTargetType(final Integer targetType) {
        this.targetType = targetType;
    }

    /**
     * 是否删除
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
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

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyForumLike)) return false;
        final XhyForumLike other = (XhyForumLike) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$targetId = this.getTargetId();
        final Object other$targetId = other.getTargetId();
        if (this$targetId == null ? other$targetId != null : !this$targetId.equals(other$targetId)) return false;
        final Object this$targetType = this.getTargetType();
        final Object other$targetType = other.getTargetType();
        if (this$targetType == null ? other$targetType != null : !this$targetType.equals(other$targetType)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyForumLike;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $targetId = this.getTargetId();
        result = result * PRIME + ($targetId == null ? 43 : $targetId.hashCode());
        final Object $targetType = this.getTargetType();
        result = result * PRIME + ($targetType == null ? 43 : $targetType.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyForumLike(id=" + this.getId() + ", userId=" + this.getUserId() + ", targetId=" + this.getTargetId() + ", targetType=" + this.getTargetType() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
