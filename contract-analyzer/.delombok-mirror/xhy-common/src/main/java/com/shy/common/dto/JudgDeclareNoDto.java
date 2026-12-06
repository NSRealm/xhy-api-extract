package com.shy.common.dto;

import java.util.Set;

public class JudgDeclareNoDto {
    private Integer shId;
    private Long subjectId;
    private Long tagId;
    private Set<String> allRecordNos;
    /**
     * 未配置编号规则时是否抛错。提交出号为 false（编号可空）；详情页点生成须为 true。
     */
    private Boolean throwIfNoRule;

    public JudgDeclareNoDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    public Long getTagId() {
        return this.tagId;
    }

    public Set<String> getAllRecordNos() {
        return this.allRecordNos;
    }

    /**
     * 未配置编号规则时是否抛错。提交出号为 false（编号可空）；详情页点生成须为 true。
     */
    public Boolean getThrowIfNoRule() {
        return this.throwIfNoRule;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    public void setTagId(final Long tagId) {
        this.tagId = tagId;
    }

    public void setAllRecordNos(final Set<String> allRecordNos) {
        this.allRecordNos = allRecordNos;
    }

    /**
     * 未配置编号规则时是否抛错。提交出号为 false（编号可空）；详情页点生成须为 true。
     */
    public void setThrowIfNoRule(final Boolean throwIfNoRule) {
        this.throwIfNoRule = throwIfNoRule;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof JudgDeclareNoDto)) return false;
        final JudgDeclareNoDto other = (JudgDeclareNoDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$tagId = this.getTagId();
        final Object other$tagId = other.getTagId();
        if (this$tagId == null ? other$tagId != null : !this$tagId.equals(other$tagId)) return false;
        final Object this$throwIfNoRule = this.getThrowIfNoRule();
        final Object other$throwIfNoRule = other.getThrowIfNoRule();
        if (this$throwIfNoRule == null ? other$throwIfNoRule != null : !this$throwIfNoRule.equals(other$throwIfNoRule)) return false;
        final Object this$allRecordNos = this.getAllRecordNos();
        final Object other$allRecordNos = other.getAllRecordNos();
        if (this$allRecordNos == null ? other$allRecordNos != null : !this$allRecordNos.equals(other$allRecordNos)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof JudgDeclareNoDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $tagId = this.getTagId();
        result = result * PRIME + ($tagId == null ? 43 : $tagId.hashCode());
        final Object $throwIfNoRule = this.getThrowIfNoRule();
        result = result * PRIME + ($throwIfNoRule == null ? 43 : $throwIfNoRule.hashCode());
        final Object $allRecordNos = this.getAllRecordNos();
        result = result * PRIME + ($allRecordNos == null ? 43 : $allRecordNos.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "JudgDeclareNoDto(shId=" + this.getShId() + ", subjectId=" + this.getSubjectId() + ", tagId=" + this.getTagId() + ", allRecordNos=" + this.getAllRecordNos() + ", throwIfNoRule=" + this.getThrowIfNoRule() + ")";
    }
}
