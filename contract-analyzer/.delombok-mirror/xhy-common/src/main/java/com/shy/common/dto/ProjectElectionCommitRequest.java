package com.shy.common.dto;

import java.util.List;

public class ProjectElectionCommitRequest {
    private Integer shId;
    private Long executorId;
    private Long userId;
    private List<ProjectElectionAnswerDto> answers;
    private String handSignUrl;

    public ProjectElectionCommitRequest() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getExecutorId() {
        return this.executorId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public List<ProjectElectionAnswerDto> getAnswers() {
        return this.answers;
    }

    public String getHandSignUrl() {
        return this.handSignUrl;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setExecutorId(final Long executorId) {
        this.executorId = executorId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setAnswers(final List<ProjectElectionAnswerDto> answers) {
        this.answers = answers;
    }

    public void setHandSignUrl(final String handSignUrl) {
        this.handSignUrl = handSignUrl;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProjectElectionCommitRequest)) return false;
        final ProjectElectionCommitRequest other = (ProjectElectionCommitRequest) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$executorId = this.getExecutorId();
        final Object other$executorId = other.getExecutorId();
        if (this$executorId == null ? other$executorId != null : !this$executorId.equals(other$executorId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$answers = this.getAnswers();
        final Object other$answers = other.getAnswers();
        if (this$answers == null ? other$answers != null : !this$answers.equals(other$answers)) return false;
        final Object this$handSignUrl = this.getHandSignUrl();
        final Object other$handSignUrl = other.getHandSignUrl();
        if (this$handSignUrl == null ? other$handSignUrl != null : !this$handSignUrl.equals(other$handSignUrl)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProjectElectionCommitRequest;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $executorId = this.getExecutorId();
        result = result * PRIME + ($executorId == null ? 43 : $executorId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $answers = this.getAnswers();
        result = result * PRIME + ($answers == null ? 43 : $answers.hashCode());
        final Object $handSignUrl = this.getHandSignUrl();
        result = result * PRIME + ($handSignUrl == null ? 43 : $handSignUrl.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProjectElectionCommitRequest(shId=" + this.getShId() + ", executorId=" + this.getExecutorId() + ", userId=" + this.getUserId() + ", answers=" + this.getAnswers() + ", handSignUrl=" + this.getHandSignUrl() + ")";
    }
}
