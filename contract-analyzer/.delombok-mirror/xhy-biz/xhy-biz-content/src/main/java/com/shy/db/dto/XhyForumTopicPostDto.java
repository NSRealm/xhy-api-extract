package com.shy.db.dto;

import com.shy.db.entity.XhyForumTopicPost;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;

/**
 * 论坛主题帖实体类dto
 * @author ：ZhaoYuhao
 * @date   ：2025/4/30 15:14
 */
@Schema(description = "论坛主题帖信息")
public class XhyForumTopicPostDto extends XhyForumTopicPost implements Serializable {
    /**
     * 当前用户 是否已点赞
     */
    @Schema(description = "当前用户 是否已点赞")
    private Boolean isLike;
    /**
     * 用户昵称
     */
    @Schema(description = "用户昵称")
    private String userNickName;
    /**
     * 用户头像
     */
    @Schema(description = "用户头像")
    private String userAvatar;

    public XhyForumTopicPostDto() {
    }

    /**
     * 当前用户 是否已点赞
     */
    public Boolean getIsLike() {
        return this.isLike;
    }

    /**
     * 用户昵称
     */
    public String getUserNickName() {
        return this.userNickName;
    }

    /**
     * 用户头像
     */
    public String getUserAvatar() {
        return this.userAvatar;
    }

    /**
     * 当前用户 是否已点赞
     */
    public void setIsLike(final Boolean isLike) {
        this.isLike = isLike;
    }

    /**
     * 用户昵称
     */
    public void setUserNickName(final String userNickName) {
        this.userNickName = userNickName;
    }

    /**
     * 用户头像
     */
    public void setUserAvatar(final String userAvatar) {
        this.userAvatar = userAvatar;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyForumTopicPostDto)) return false;
        final XhyForumTopicPostDto other = (XhyForumTopicPostDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$isLike = this.getIsLike();
        final Object other$isLike = other.getIsLike();
        if (this$isLike == null ? other$isLike != null : !this$isLike.equals(other$isLike)) return false;
        final Object this$userNickName = this.getUserNickName();
        final Object other$userNickName = other.getUserNickName();
        if (this$userNickName == null ? other$userNickName != null : !this$userNickName.equals(other$userNickName)) return false;
        final Object this$userAvatar = this.getUserAvatar();
        final Object other$userAvatar = other.getUserAvatar();
        if (this$userAvatar == null ? other$userAvatar != null : !this$userAvatar.equals(other$userAvatar)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyForumTopicPostDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $isLike = this.getIsLike();
        result = result * PRIME + ($isLike == null ? 43 : $isLike.hashCode());
        final Object $userNickName = this.getUserNickName();
        result = result * PRIME + ($userNickName == null ? 43 : $userNickName.hashCode());
        final Object $userAvatar = this.getUserAvatar();
        result = result * PRIME + ($userAvatar == null ? 43 : $userAvatar.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyForumTopicPostDto(isLike=" + this.getIsLike() + ", userNickName=" + this.getUserNickName() + ", userAvatar=" + this.getUserAvatar() + ")";
    }
}
