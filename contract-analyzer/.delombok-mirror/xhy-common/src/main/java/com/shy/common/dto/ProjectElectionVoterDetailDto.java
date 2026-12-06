package com.shy.common.dto;

import java.util.Date;
import java.util.List;

public class ProjectElectionVoterDetailDto {
    private Long userId;
    private List<ProjectElectionAnswerDto> answers;
    private Date submitTime;
    private String handSignUrl;

    public ProjectElectionVoterDetailDto() {
    }

    public Long getUserId() {
        return this.userId;
    }

    public List<ProjectElectionAnswerDto> getAnswers() {
        return this.answers;
    }

    public Date getSubmitTime() {
        return this.submitTime;
    }

    public String getHandSignUrl() {
        return this.handSignUrl;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setAnswers(final List<ProjectElectionAnswerDto> answers) {
        this.answers = answers;
    }

    public void setSubmitTime(final Date submitTime) {
        this.submitTime = submitTime;
    }

    public void setHandSignUrl(final String handSignUrl) {
        this.handSignUrl = handSignUrl;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProjectElectionVoterDetailDto)) return false;
        final ProjectElectionVoterDetailDto other = (ProjectElectionVoterDetailDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$answers = this.getAnswers();
        final Object other$answers = other.getAnswers();
        if (this$answers == null ? other$answers != null : !this$answers.equals(other$answers)) return false;
        final Object this$submitTime = this.getSubmitTime();
        final Object other$submitTime = other.getSubmitTime();
        if (this$submitTime == null ? other$submitTime != null : !this$submitTime.equals(other$submitTime)) return false;
        final Object this$handSignUrl = this.getHandSignUrl();
        final Object other$handSignUrl = other.getHandSignUrl();
        if (this$handSignUrl == null ? other$handSignUrl != null : !this$handSignUrl.equals(other$handSignUrl)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProjectElectionVoterDetailDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $answers = this.getAnswers();
        result = result * PRIME + ($answers == null ? 43 : $answers.hashCode());
        final Object $submitTime = this.getSubmitTime();
        result = result * PRIME + ($submitTime == null ? 43 : $submitTime.hashCode());
        final Object $handSignUrl = this.getHandSignUrl();
        result = result * PRIME + ($handSignUrl == null ? 43 : $handSignUrl.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProjectElectionVoterDetailDto(userId=" + this.getUserId() + ", answers=" + this.getAnswers() + ", submitTime=" + this.getSubmitTime() + ", handSignUrl=" + this.getHandSignUrl() + ")";
    }
}
