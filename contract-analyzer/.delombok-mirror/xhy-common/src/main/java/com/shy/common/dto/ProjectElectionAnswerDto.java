package com.shy.common.dto;

public class ProjectElectionAnswerDto {
    private Long subjectId;
    private Long optionId;
    /**
     * 待评对象名称（选票明细展示用，取 xhy_election_subject.subject_name）
     */
    private String subjectName;
    /**
     * 选票分类名称（选票明细展示用，取 xhy_election_options.name）
     */
    private String optionName;

    public ProjectElectionAnswerDto() {
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    public Long getOptionId() {
        return this.optionId;
    }

    /**
     * 待评对象名称（选票明细展示用，取 xhy_election_subject.subject_name）
     */
    public String getSubjectName() {
        return this.subjectName;
    }

    /**
     * 选票分类名称（选票明细展示用，取 xhy_election_options.name）
     */
    public String getOptionName() {
        return this.optionName;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    public void setOptionId(final Long optionId) {
        this.optionId = optionId;
    }

    /**
     * 待评对象名称（选票明细展示用，取 xhy_election_subject.subject_name）
     */
    public void setSubjectName(final String subjectName) {
        this.subjectName = subjectName;
    }

    /**
     * 选票分类名称（选票明细展示用，取 xhy_election_options.name）
     */
    public void setOptionName(final String optionName) {
        this.optionName = optionName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProjectElectionAnswerDto)) return false;
        final ProjectElectionAnswerDto other = (ProjectElectionAnswerDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$optionId = this.getOptionId();
        final Object other$optionId = other.getOptionId();
        if (this$optionId == null ? other$optionId != null : !this$optionId.equals(other$optionId)) return false;
        final Object this$subjectName = this.getSubjectName();
        final Object other$subjectName = other.getSubjectName();
        if (this$subjectName == null ? other$subjectName != null : !this$subjectName.equals(other$subjectName)) return false;
        final Object this$optionName = this.getOptionName();
        final Object other$optionName = other.getOptionName();
        if (this$optionName == null ? other$optionName != null : !this$optionName.equals(other$optionName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProjectElectionAnswerDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $optionId = this.getOptionId();
        result = result * PRIME + ($optionId == null ? 43 : $optionId.hashCode());
        final Object $subjectName = this.getSubjectName();
        result = result * PRIME + ($subjectName == null ? 43 : $subjectName.hashCode());
        final Object $optionName = this.getOptionName();
        result = result * PRIME + ($optionName == null ? 43 : $optionName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProjectElectionAnswerDto(subjectId=" + this.getSubjectId() + ", optionId=" + this.getOptionId() + ", subjectName=" + this.getSubjectName() + ", optionName=" + this.getOptionName() + ")";
    }
}
