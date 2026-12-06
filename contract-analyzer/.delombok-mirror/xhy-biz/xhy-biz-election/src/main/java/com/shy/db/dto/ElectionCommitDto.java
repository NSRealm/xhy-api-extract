package com.shy.db.dto;

import com.shy.db.entity.XhyElectionAnswer;
import java.util.List;

public class ElectionCommitDto {
    private Integer shId;
    private Long userId;
    private Long electionId;
    private List<XhyElectionAnswer> answerList;
    private String handSignUrl;

    public ElectionCommitDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getElectionId() {
        return this.electionId;
    }

    public List<XhyElectionAnswer> getAnswerList() {
        return this.answerList;
    }

    public String getHandSignUrl() {
        return this.handSignUrl;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setElectionId(final Long electionId) {
        this.electionId = electionId;
    }

    public void setAnswerList(final List<XhyElectionAnswer> answerList) {
        this.answerList = answerList;
    }

    public void setHandSignUrl(final String handSignUrl) {
        this.handSignUrl = handSignUrl;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ElectionCommitDto)) return false;
        final ElectionCommitDto other = (ElectionCommitDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$electionId = this.getElectionId();
        final Object other$electionId = other.getElectionId();
        if (this$electionId == null ? other$electionId != null : !this$electionId.equals(other$electionId)) return false;
        final Object this$answerList = this.getAnswerList();
        final Object other$answerList = other.getAnswerList();
        if (this$answerList == null ? other$answerList != null : !this$answerList.equals(other$answerList)) return false;
        final Object this$handSignUrl = this.getHandSignUrl();
        final Object other$handSignUrl = other.getHandSignUrl();
        if (this$handSignUrl == null ? other$handSignUrl != null : !this$handSignUrl.equals(other$handSignUrl)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ElectionCommitDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $electionId = this.getElectionId();
        result = result * PRIME + ($electionId == null ? 43 : $electionId.hashCode());
        final Object $answerList = this.getAnswerList();
        result = result * PRIME + ($answerList == null ? 43 : $answerList.hashCode());
        final Object $handSignUrl = this.getHandSignUrl();
        result = result * PRIME + ($handSignUrl == null ? 43 : $handSignUrl.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ElectionCommitDto(shId=" + this.getShId() + ", userId=" + this.getUserId() + ", electionId=" + this.getElectionId() + ", answerList=" + this.getAnswerList() + ", handSignUrl=" + this.getHandSignUrl() + ")";
    }
}
