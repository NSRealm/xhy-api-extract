package com.declare.entity.vo;

import com.shy.common.dto.ProjectElectionAnswerDto;
import com.shy.common.dto.ProjectElectionOptionDto;
import java.util.Date;
import java.util.List;

public class ProjectElectionMmsDetailVo {
    private Long electionId;
    private String sourceBizType;
    private String title;
    private Date startTime;
    private Date endTime;
    private Boolean handSigned;
    private Boolean submitted;
    private Integer executeStatus;
    private Boolean canSubmit;
    private List<ProjectElectionOptionDto> options;
    private List<ProjectElectionAnswerDto> answers;
    private List<ProjectElectionCandidateVo> candidates;

    public ProjectElectionMmsDetailVo() {
    }

    public Long getElectionId() {
        return this.electionId;
    }

    public String getSourceBizType() {
        return this.sourceBizType;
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

    public List<ProjectElectionCandidateVo> getCandidates() {
        return this.candidates;
    }

    public void setElectionId(final Long electionId) {
        this.electionId = electionId;
    }

    public void setSourceBizType(final String sourceBizType) {
        this.sourceBizType = sourceBizType;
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

    public void setCandidates(final List<ProjectElectionCandidateVo> candidates) {
        this.candidates = candidates;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProjectElectionMmsDetailVo)) return false;
        final ProjectElectionMmsDetailVo other = (ProjectElectionMmsDetailVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$electionId = this.getElectionId();
        final Object other$electionId = other.getElectionId();
        if (this$electionId == null ? other$electionId != null : !this$electionId.equals(other$electionId)) return false;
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
        return other instanceof ProjectElectionMmsDetailVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $electionId = this.getElectionId();
        result = result * PRIME + ($electionId == null ? 43 : $electionId.hashCode());
        final Object $handSigned = this.getHandSigned();
        result = result * PRIME + ($handSigned == null ? 43 : $handSigned.hashCode());
        final Object $submitted = this.getSubmitted();
        result = result * PRIME + ($submitted == null ? 43 : $submitted.hashCode());
        final Object $executeStatus = this.getExecuteStatus();
        result = result * PRIME + ($executeStatus == null ? 43 : $executeStatus.hashCode());
        final Object $canSubmit = this.getCanSubmit();
        result = result * PRIME + ($canSubmit == null ? 43 : $canSubmit.hashCode());
        final Object $sourceBizType = this.getSourceBizType();
        result = result * PRIME + ($sourceBizType == null ? 43 : $sourceBizType.hashCode());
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
        return "ProjectElectionMmsDetailVo(electionId=" + this.getElectionId() + ", sourceBizType=" + this.getSourceBizType() + ", title=" + this.getTitle() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", handSigned=" + this.getHandSigned() + ", submitted=" + this.getSubmitted() + ", executeStatus=" + this.getExecuteStatus() + ", canSubmit=" + this.getCanSubmit() + ", options=" + this.getOptions() + ", answers=" + this.getAnswers() + ", candidates=" + this.getCandidates() + ")";
    }
}
