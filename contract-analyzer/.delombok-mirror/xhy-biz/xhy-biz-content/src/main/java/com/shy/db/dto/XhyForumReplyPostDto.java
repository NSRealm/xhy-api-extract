package com.shy.db.dto;

import com.shy.db.entity.XhyForumReplyPost;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;

/**
 * 论坛回帖实体类dto
 * @author ：ZhaoYuhao
 * @date   ：2025/4/30 15:14
 */
@Schema(description = "论坛回帖信息")
public class XhyForumReplyPostDto extends XhyForumReplyPost implements Serializable {
    /**
     * 当前用户 是否已点赞
     */
    @Schema(description = "当前用户 是否已点赞")
    private Boolean isLike;
    /**
     * 当前回复的来源的内容
     */
    @Schema(description = "当前回复的来源的内容")
    private String sourceContent;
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
    /**
     * 用户昵称
     */
    @Schema(description = "当前回复的来源的用户昵称")
    private String sourceUserNickName;

    public XhyForumReplyPostDto() {
    }

    /**
     * 当前用户 是否已点赞
     */
    public Boolean getIsLike() {
        return this.isLike;
    }

    /**
     * 当前回复的来源的内容
     */
    public String getSourceContent() {
        return this.sourceContent;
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
     * 用户昵称
     */
    public String getSourceUserNickName() {
        return this.sourceUserNickName;
    }

    /**
     * 当前用户 是否已点赞
     */
    public void setIsLike(final Boolean isLike) {
        this.isLike = isLike;
    }

    /**
     * 当前回复的来源的内容
     */
    public void setSourceContent(final String sourceContent) {
        this.sourceContent = sourceContent;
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

    /**
     * 用户昵称
     */
    public void setSourceUserNickName(final String sourceUserNickName) {
        this.sourceUserNickName = sourceUserNickName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyForumReplyPostDto)) return false;
        final XhyForumReplyPostDto other = (XhyForumReplyPostDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$isLike = this.getIsLike();
        final Object other$isLike = other.getIsLike();
        if (this$isLike == null ? other$isLike != null : !this$isLike.equals(other$isLike)) return false;
        final Object this$sourceContent = this.getSourceContent();
        final Object other$sourceContent = other.getSourceContent();
        if (this$sourceContent == null ? other$sourceContent != null : !this$sourceContent.equals(other$sourceContent)) return false;
        final Object this$userNickName = this.getUserNickName();
        final Object other$userNickName = other.getUserNickName();
        if (this$userNickName == null ? other$userNickName != null : !this$userNickName.equals(other$userNickName)) return false;
        final Object this$userAvatar = this.getUserAvatar();
        final Object other$userAvatar = other.getUserAvatar();
        if (this$userAvatar == null ? other$userAvatar != null : !this$userAvatar.equals(other$userAvatar)) return false;
        final Object this$sourceUserNickName = this.getSourceUserNickName();
        final Object other$sourceUserNickName = other.getSourceUserNickName();
        if (this$sourceUserNickName == null ? other$sourceUserNickName != null : !this$sourceUserNickName.equals(other$sourceUserNickName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyForumReplyPostDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $isLike = this.getIsLike();
        result = result * PRIME + ($isLike == null ? 43 : $isLike.hashCode());
        final Object $sourceContent = this.getSourceContent();
        result = result * PRIME + ($sourceContent == null ? 43 : $sourceContent.hashCode());
        final Object $userNickName = this.getUserNickName();
        result = result * PRIME + ($userNickName == null ? 43 : $userNickName.hashCode());
        final Object $userAvatar = this.getUserAvatar();
        result = result * PRIME + ($userAvatar == null ? 43 : $userAvatar.hashCode());
        final Object $sourceUserNickName = this.getSourceUserNickName();
        result = result * PRIME + ($sourceUserNickName == null ? 43 : $sourceUserNickName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyForumReplyPostDto(isLike=" + this.getIsLike() + ", sourceContent=" + this.getSourceContent() + ", userNickName=" + this.getUserNickName() + ", userAvatar=" + this.getUserAvatar() + ", sourceUserNickName=" + this.getSourceUserNickName() + ")";
    }
}
