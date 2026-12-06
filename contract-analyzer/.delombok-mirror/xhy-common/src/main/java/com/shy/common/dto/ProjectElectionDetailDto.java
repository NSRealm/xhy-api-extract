package com.shy.common.dto;

import java.util.Date;
import java.util.List;

public class ProjectElectionDetailDto {
    private Long electionId;
    private Long taskId;
    private String title;
    private Date startTime;
    private Date endTime;
    private Boolean handSigned;
    private Boolean submitted;
    private Integer executeStatus;
    private Boolean canSubmit;
    private List<ProjectElectionOptionDto> options;
    private List<ProjectElectionAnswerDto> answers;
    private List<Subject> candidates;


    public static class Subject {
        private Long subjectId;
        private String name;
        private String description;

        public Subject() {
        }

        public Long getSubjectId() {
            return this.subjectId;
        }

        public String getName() {
            return this.name;
        }

        public String getDescription() {
            return this.description;
        }

        public void setSubjectId(final Long subjectId) {
            this.subjectId = subjectId;
        }

        public void setName(final String name) {
            this.name = name;
        }

        public void setDescription(final String description) {
            this.description = description;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof ProjectElectionDetailDto.Subject)) return false;
            final ProjectElectionDetailDto.Subject other = (ProjectElectionDetailDto.Subject) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$subjectId = this.getSubjectId();
            final Object other$subjectId = other.getSubjectId();
            if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
            final Object this$name = this.getName();
            final Object other$name = other.getName();
            if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
            final Object this$description = this.getDescription();
            final Object other$description = other.getDescription();
            if (this$description == null ? other$description != null : !this$description.equals(other$description)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof ProjectElectionDetailDto.Subject;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $subjectId = this.getSubjectId();
            result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
            final Object $name = this.getName();
            result = result * PRIME + ($name == null ? 43 : $name.hashCode());
            final Object $description = this.getDescription();
            result = result * PRIME + ($description == null ? 43 : $description.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "ProjectElectionDetailDto.Subject(subjectId=" + this.getSubjectId() + ", name=" + this.getName() + ", description=" + this.getDescription() + ")";
        }
    }

    public ProjectElectionDetailDto() {
    }

    public Long getElectionId() {
        return this.electionId;
    }

    public Long getTaskId() {
        return this.taskId;
    }

    public String getTitle() {
        return this.title;
    }

    public Date getStartTime() {
        return this.startTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    public Boolean getHandSigned() {
        return this.handSigned;
    }

    public Boolean getSubmitted() {
        return this.submitted;
    }

    public Integer getExecuteStatus() {
        return this.executeStatus;
    }

    public Boolean getCanSubmit() {
        return this.canSubmit;
    }

    public List<ProjectElectionOptionDto> getOptions() {
        return this.options;
    }

    public List<ProjectElectionAnswerDto> getAnswers() {
        return this.answers;
    }

    public List<Subject> getCandidates() {
        return this.candidates;
    }

    public void setElectionId(final Long electionId) {
        this.electionId = electionId;
    }

    public void setTaskId(final Long taskId) {
        this.taskId = taskId;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    public void setHandSigned(final Boolean handSigned) {
        this.handSigned = handSigned;
    }

    public void setSubmitted(final Boolean submitted) {
        this.submitted = submitted;
    }

    public void setExecuteStatus(final Integer executeStatus) {
        this.executeStatus = executeStatus;
    }

    public void setCanSubmit(final Boolean canSubmit) {
        this.canSubmit = canSubmit;
    }

    public void setOptions(final List<ProjectElectionOptionDto> options) {
        this.options = options;
    }

    public void setAnswers(final List<ProjectElectionAnswerDto> answers) {
        this.answers = answers;
    }

    public void setCandidates(final List<Subject> candidates) {
        this.candidates = candidates;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProjectElectionDetailDto)) return false;
        final ProjectElectionDetailDto other = (ProjectElectionDetailDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$electionId = this.getElectionId();
        final Object other$electionId = other.getElectionId();
        if (this$electionId == null ? other$electionId != null : !this$electionId.equals(other$electionId)) return false;
        final Object this$taskId = this.getTaskId();
        final Object other$taskId = other.getTaskId();
        if (this$taskId == null ? other$taskId != null : !this$taskId.equals(other$taskId)) return false;
        final Object this$handSigned = this.getHandSigned();
        final Object other$handSigned = other.getHandSigned();
        if (this$handSigned == null ? other$handSigned != null : !this$handSigned.equals(other$handSigned)) return false;
        final Object this$submitted = this.getSubmitted();
        final Object other$submitted = other.getSubmitted();
        if (this$submitted == null ? other$submitted != null : !this$submitted.equals(other$submitted)) return false;
        final Object this$executeStatus = this.getExecuteStatus();
        final Object other$executeStatus = other.getExecuteStatus();
        if (this$executeStatus == null ? other$executeStatus != null : !this$executeStatus.equals(other$executeStatus)) return false;
        final Object this$canSubmit = this.getCanSubmit();
        final Object other$canSubmit = other.getCanSubmit();
        if (this$canSubmit == null ? other$canSubmit != null : !this$canSubmit.equals(other$canSubmit)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$options = this.getOptions();
        final Object other$options = other.getOptions();
        if (this$options == null ? other$options != null : !this$options.equals(other$options)) return false;
        final Object this$answers = this.getAnswers();
        final Object other$answers = other.getAnswers();
        if (this$answers == null ? other$answers != null : !this$answers.equals(other$answers)) return false;
        final Object this$candidates = this.getCandidates();
        final Object other$candidates = other.getCandidates();
        if (this$candidates == null ? other$candidates != null : !this$candidates.equals(other$candidates)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProjectElectionDetailDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $electionId = this.getElectionId();
        result = result * PRIME + ($electionId == null ? 43 : $electionId.hashCode());
        final Object $taskId = this.getTaskId();
        result = result * PRIME + ($taskId == null ? 43 : $taskId.hashCode());
        final Object $handSigned = this.getHandSigned();
        result = result * PRIME + ($handSigned == null ? 43 : $handSigned.hashCode());
        final Object $submitted = this.getSubmitted();
        result = result * PRIME + ($submitted == null ? 43 : $submitted.hashCode());
        final Object $executeStatus = this.getExecuteStatus();
        result = result * PRIME + ($executeStatus == null ? 43 : $executeStatus.hashCode());
        final Object $canSubmit = this.getCanSubmit();
        result = result * PRIME + ($canSubmit == null ? 43 : $canSubmit.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $options = this.getOptions();
        result = result * PRIME + ($options == null ? 43 : $options.hashCode());
        final Object $answers = this.getAnswers();
        result = result * PRIME + ($answers == null ? 43 : $answers.hashCode());
        final Object $candidates = this.getCandidates();
        result = result * PRIME + ($candidates == null ? 43 : $candidates.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProjectElectionDetailDto(electionId=" + this.getElectionId() + ", taskId=" + this.getTaskId() + ", title=" + this.getTitle() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", handSigned=" + this.getHandSigned() + ", submitted=" + this.getSubmitted() + ", executeStatus=" + this.getExecuteStatus() + ", canSubmit=" + this.getCanSubmit() + ", options=" + this.getOptions() + ", answers=" + this.getAnswers() + ", candidates=" + this.getCandidates() + ")";
    }
}
