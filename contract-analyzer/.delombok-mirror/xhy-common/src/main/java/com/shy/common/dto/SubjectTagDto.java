package com.shy.common.dto;

import javax.validation.constraints.NotNull;
import java.util.List;

public class SubjectTagDto implements TenantShIdBody {
    private Integer shId;
    @NotNull(message = "subjectIds不能为空")
    private List<Long> subjectIds;
    @NotNull(message = "subjectType不能为空")
    private Integer subjectType;
    @NotNull(message = "tagId不能为空")
    private Integer tagId;

    public SubjectTagDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public List<Long> getSubjectIds() {
        return this.subjectIds;
    }

    public Integer getSubjectType() {
        return this.subjectType;
    }

    public Integer getTagId() {
        return this.tagId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setSubjectIds(final List<Long> subjectIds) {
        this.subjectIds = subjectIds;
    }

    public void setSubjectType(final Integer subjectType) {
        this.subjectType = subjectType;
    }

    public void setTagId(final Integer tagId) {
        this.tagId = tagId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SubjectTagDto)) return false;
        final SubjectTagDto other = (SubjectTagDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$subjectType = this.getSubjectType();
        final Object other$subjectType = other.getSubjectType();
        if (this$subjectType == null ? other$subjectType != null : !this$subjectType.equals(other$subjectType)) return false;
        final Object this$tagId = this.getTagId();
        final Object other$tagId = other.getTagId();
        if (this$tagId == null ? other$tagId != null : !this$tagId.equals(other$tagId)) return false;
        final Object this$subjectIds = this.getSubjectIds();
        final Object other$subjectIds = other.getSubjectIds();
        if (this$subjectIds == null ? other$subjectIds != null : !this$subjectIds.equals(other$subjectIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SubjectTagDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $subjectType = this.getSubjectType();
        result = result * PRIME + ($subjectType == null ? 43 : $subjectType.hashCode());
        final Object $tagId = this.getTagId();
        result = result * PRIME + ($tagId == null ? 43 : $tagId.hashCode());
        final Object $subjectIds = this.getSubjectIds();
        result = result * PRIME + ($subjectIds == null ? 43 : $subjectIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SubjectTagDto(shId=" + this.getShId() + ", subjectIds=" + this.getSubjectIds() + ", subjectType=" + this.getSubjectType() + ", tagId=" + this.getTagId() + ")";
    }
}
