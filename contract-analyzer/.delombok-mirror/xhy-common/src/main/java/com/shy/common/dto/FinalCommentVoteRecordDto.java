package com.shy.common.dto;

import java.io.Serializable;

public class FinalCommentVoteRecordDto implements Serializable {
    private Long recordId;
    private String title;
    /**
     * 发起投票时的评审结果快照
     */
    private Long resultTypeIdSnapshot;
    private String resultTypeNameSnapshot;
    /**
     * 表决事项id（创建表决后回填，仅用于 launch 接口返回值）
     */
    private Long voteId;
    private static final long serialVersionUID = 1L;

    public FinalCommentVoteRecordDto() {
    }

    public Long getRecordId() {
        return this.recordId;
    }

    public String getTitle() {
        return this.title;
    }

    /**
     * 发起投票时的评审结果快照
     */
    public Long getResultTypeIdSnapshot() {
        return this.resultTypeIdSnapshot;
    }

    public String getResultTypeNameSnapshot() {
        return this.resultTypeNameSnapshot;
    }

    /**
     * 表决事项id（创建表决后回填，仅用于 launch 接口返回值）
     */
    public Long getVoteId() {
        return this.voteId;
    }

    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 发起投票时的评审结果快照
     */
    public void setResultTypeIdSnapshot(final Long resultTypeIdSnapshot) {
        this.resultTypeIdSnapshot = resultTypeIdSnapshot;
    }

    public void setResultTypeNameSnapshot(final String resultTypeNameSnapshot) {
        this.resultTypeNameSnapshot = resultTypeNameSnapshot;
    }

    /**
     * 表决事项id（创建表决后回填，仅用于 launch 接口返回值）
     */
    public void setVoteId(final Long voteId) {
        this.voteId = voteId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FinalCommentVoteRecordDto)) return false;
        final FinalCommentVoteRecordDto other = (FinalCommentVoteRecordDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$resultTypeIdSnapshot = this.getResultTypeIdSnapshot();
        final Object other$resultTypeIdSnapshot = other.getResultTypeIdSnapshot();
        if (this$resultTypeIdSnapshot == null ? other$resultTypeIdSnapshot != null : !this$resultTypeIdSnapshot.equals(other$resultTypeIdSnapshot)) return false;
        final Object this$voteId = this.getVoteId();
        final Object other$voteId = other.getVoteId();
        if (this$voteId == null ? other$voteId != null : !this$voteId.equals(other$voteId)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$resultTypeNameSnapshot = this.getResultTypeNameSnapshot();
        final Object other$resultTypeNameSnapshot = other.getResultTypeNameSnapshot();
        if (this$resultTypeNameSnapshot == null ? other$resultTypeNameSnapshot != null : !this$resultTypeNameSnapshot.equals(other$resultTypeNameSnapshot)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FinalCommentVoteRecordDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $resultTypeIdSnapshot = this.getResultTypeIdSnapshot();
        result = result * PRIME + ($resultTypeIdSnapshot == null ? 43 : $resultTypeIdSnapshot.hashCode());
        final Object $voteId = this.getVoteId();
        result = result * PRIME + ($voteId == null ? 43 : $voteId.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $resultTypeNameSnapshot = this.getResultTypeNameSnapshot();
        result = result * PRIME + ($resultTypeNameSnapshot == null ? 43 : $resultTypeNameSnapshot.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FinalCommentVoteRecordDto(recordId=" + this.getRecordId() + ", title=" + this.getTitle() + ", resultTypeIdSnapshot=" + this.getResultTypeIdSnapshot() + ", resultTypeNameSnapshot=" + this.getResultTypeNameSnapshot() + ", voteId=" + this.getVoteId() + ")";
    }
}
