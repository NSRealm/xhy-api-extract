package com.shy.common.dto;

import java.util.Date;
import java.util.List;

public class ProjectElectionCreateRequest {
    private Integer shId;
    private String sourceBizType;
    private Long sourceBizId;
    private String title;
    private Date startTime;
    private Date endTime;
    private Boolean handSigned;
    private Long targetId;
    private List<Long> voterUserIds;
    private List<ProjectElectionOptionDto> options;
    private List<Subject> subjects;


    public static class Subject {
        private Long subjectId;
        private Long bizId;
        private String name;
        private String description;

        public Subject() {
        }

        public Long getSubjectId() {
            return this.subjectId;
        }

        public Long getBizId() {
            return this.bizId;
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

        public void setBizId(final Long bizId) {
            this.bizId = bizId;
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
            if (!(o instanceof ProjectElectionCreateRequest.Subject)) return false;
            final ProjectElectionCreateRequest.Subject other = (ProjectElectionCreateRequest.Subject) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$subjectId = this.getSubjectId();
            final Object other$subjectId = other.getSubjectId();
            if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
            final Object this$bizId = this.getBizId();
            final Object other$bizId = other.getBizId();
            if (this$bizId == null ? other$bizId != null : !this$bizId.equals(other$bizId)) return false;
            final Object this$name = this.getName();
            final Object other$name = other.getName();
            if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
            final Object this$description = this.getDescription();
            final Object other$description = other.getDescription();
            if (this$description == null ? other$description != null : !this$description.equals(other$description)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof ProjectElectionCreateRequest.Subject;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $subjectId = this.getSubjectId();
            result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
            final Object $bizId = this.getBizId();
            result = result * PRIME + ($bizId == null ? 43 : $bizId.hashCode());
            final Object $name = this.getName();
            result = result * PRIME + ($name == null ? 43 : $name.hashCode());
            final Object $description = this.getDescription();
            result = result * PRIME + ($description == null ? 43 : $description.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "ProjectElectionCreateRequest.Subject(subjectId=" + this.getSubjectId() + ", bizId=" + this.getBizId() + ", name=" + this.getName() + ", description=" + this.getDescription() + ")";
        }
    }

    public ProjectElectionCreateRequest() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getSourceBizType() {
        return this.sourceBizType;
    }

    public Long getSourceBizId() {
        return this.sourceBizId;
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

    public Long getTargetId() {
        return this.targetId;
    }

    public List<Long> getVoterUserIds() {
        return this.voterUserIds;
    }

    public List<ProjectElectionOptionDto> getOptions() {
        return this.options;
    }

    public List<Subject> getSubjects() {
        return this.subjects;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setSourceBizType(final String sourceBizType) {
        this.sourceBizType = sourceBizType;
    }

    public void setSourceBizId(final Long sourceBizId) {
        this.sourceBizId = sourceBizId;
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

    public void setTargetId(final Long targetId) {
        this.targetId = targetId;
    }

    public void setVoterUserIds(final List<Long> voterUserIds) {
        this.voterUserIds = voterUserIds;
    }

    public void setOptions(final List<ProjectElectionOptionDto> options) {
        this.options = options;
    }

    public void setSubjects(final List<Subject> subjects) {
        this.subjects = subjects;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProjectElectionCreateRequest)) return false;
        final ProjectElectionCreateRequest other = (ProjectElectionCreateRequest) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$sourceBizId = this.getSourceBizId();
        final Object other$sourceBizId = other.getSourceBizId();
        if (this$sourceBizId == null ? other$sourceBizId != null : !this$sourceBizId.equals(other$sourceBizId)) return false;
        final Object this$handSigned = this.getHandSigned();
        final Object other$handSigned = other.getHandSigned();
        if (this$handSigned == null ? other$handSigned != null : !this$handSigned.equals(other$handSigned)) return false;
        final Object this$targetId = this.getTargetId();
        final Object other$targetId = other.getTargetId();
        if (this$targetId == null ? other$targetId != null : !this$targetId.equals(other$targetId)) return false;
        final Object this$sourceBizType = this.getSourceBizType();
        final Object other$sourceBizType = other.getSourceBizType();
        if (this$sourceBizType == null ? other$sourceBizType != null : !this$sourceBizType.equals(other$sourceBizType)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$voterUserIds = this.getVoterUserIds();
        final Object other$voterUserIds = other.getVoterUserIds();
        if (this$voterUserIds == null ? other$voterUserIds != null : !this$voterUserIds.equals(other$voterUserIds)) return false;
        final Object this$options = this.getOptions();
        final Object other$options = other.getOptions();
        if (this$options == null ? other$options != null : !this$options.equals(other$options)) return false;
        final Object this$subjects = this.getSubjects();
        final Object other$subjects = other.getSubjects();
        if (this$subjects == null ? other$subjects != null : !this$subjects.equals(other$subjects)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProjectElectionCreateRequest;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $sourceBizId = this.getSourceBizId();
        result = result * PRIME + ($sourceBizId == null ? 43 : $sourceBizId.hashCode());
        final Object $handSigned = this.getHandSigned();
        result = result * PRIME + ($handSigned == null ? 43 : $handSigned.hashCode());
        final Object $targetId = this.getTargetId();
        result = result * PRIME + ($targetId == null ? 43 : $targetId.hashCode());
        final Object $sourceBizType = this.getSourceBizType();
        result = result * PRIME + ($sourceBizType == null ? 43 : $sourceBizType.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $voterUserIds = this.getVoterUserIds();
        result = result * PRIME + ($voterUserIds == null ? 43 : $voterUserIds.hashCode());
        final Object $options = this.getOptions();
        result = result * PRIME + ($options == null ? 43 : $options.hashCode());
        final Object $subjects = this.getSubjects();
        result = result * PRIME + ($subjects == null ? 43 : $subjects.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProjectElectionCreateRequest(shId=" + this.getShId() + ", sourceBizType=" + this.getSourceBizType() + ", sourceBizId=" + this.getSourceBizId() + ", title=" + this.getTitle() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", handSigned=" + this.getHandSigned() + ", targetId=" + this.getTargetId() + ", voterUserIds=" + this.getVoterUserIds() + ", options=" + this.getOptions() + ", subjects=" + this.getSubjects() + ")";
    }
}
