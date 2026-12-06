package com.declare.entity.dto;

import com.shy.common.dto.ProjectElectionAnswerDto;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

public class ProjectElectionCommitDto {
    @NotNull
    private Integer shId;
    @NotNull
    private Long executorId;
    @NotEmpty
    private List<ProjectElectionAnswerDto> answers;
    private String handSignUrl;

    public ProjectElectionCommitDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getExecutorId() {
        return this.executorId;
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

    public void setAnswers(final List<ProjectElectionAnswerDto> answers) {
        this.answers = answers;
    }

    public void setHandSignUrl(final String handSignUrl) {
        this.handSignUrl = handSignUrl;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProjectElectionCommitDto)) return false;
        final ProjectElectionCommitDto other = (ProjectElectionCommitDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$executorId = this.getExecutorId();
        final Object other$executorId = other.getExecutorId();
        if (this$executorId == null ? other$executorId != null : !this$executorId.equals(other$executorId)) return false;
        final Object this$answers = this.getAnswers();
        final Object other$answers = other.getAnswers();
        if (this$answers == null ? other$answers != null : !this$answers.equals(other$answers)) return false;
        final Object this$handSignUrl = this.getHandSignUrl();
        final Object other$handSignUrl = other.getHandSignUrl();
        if (this$handSignUrl == null ? other$handSignUrl != null : !this$handSignUrl.equals(other$handSignUrl)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProjectElectionCommitDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $executorId = this.getExecutorId();
        result = result * PRIME + ($executorId == null ? 43 : $executorId.hashCode());
        final Object $answers = this.getAnswers();
        result = result * PRIME + ($answers == null ? 43 : $answers.hashCode());
        final Object $handSignUrl = this.getHandSignUrl();
        result = result * PRIME + ($handSignUrl == null ? 43 : $handSignUrl.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProjectElectionCommitDto(shId=" + this.getShId() + ", executorId=" + this.getExecutorId() + ", answers=" + this.getAnswers() + ", handSignUrl=" + this.getHandSignUrl() + ")";
    }
}
