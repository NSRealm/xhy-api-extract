package com.shy.db.dto;

/**
 * @author lxl
 * @Description 专家标签
 * @createTime 2023年08月17日 12:32:00
 */
public class ExpertTagInfo {
    private Long expertId;
    private String tagName;
    private String tagIds;

    public ExpertTagInfo() {
    }

    public Long getExpertId() {
        return this.expertId;
    }

    public String getTagName() {
        return this.tagName;
    }

    public String getTagIds() {
        return this.tagIds;
    }

    public void setExpertId(final Long expertId) {
        this.expertId = expertId;
    }

    public void setTagName(final String tagName) {
        this.tagName = tagName;
    }

    public void setTagIds(final String tagIds) {
        this.tagIds = tagIds;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExpertTagInfo)) return false;
        final ExpertTagInfo other = (ExpertTagInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$expertId = this.getExpertId();
        final Object other$expertId = other.getExpertId();
        if (this$expertId == null ? other$expertId != null : !this$expertId.equals(other$expertId)) return false;
        final Object this$tagName = this.getTagName();
        final Object other$tagName = other.getTagName();
        if (this$tagName == null ? other$tagName != null : !this$tagName.equals(other$tagName)) return false;
        final Object this$tagIds = this.getTagIds();
        final Object other$tagIds = other.getTagIds();
        if (this$tagIds == null ? other$tagIds != null : !this$tagIds.equals(other$tagIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExpertTagInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $expertId = this.getExpertId();
        result = result * PRIME + ($expertId == null ? 43 : $expertId.hashCode());
        final Object $tagName = this.getTagName();
        result = result * PRIME + ($tagName == null ? 43 : $tagName.hashCode());
        final Object $tagIds = this.getTagIds();
        result = result * PRIME + ($tagIds == null ? 43 : $tagIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExpertTagInfo(expertId=" + this.getExpertId() + ", tagName=" + this.getTagName() + ", tagIds=" + this.getTagIds() + ")";
    }
}
