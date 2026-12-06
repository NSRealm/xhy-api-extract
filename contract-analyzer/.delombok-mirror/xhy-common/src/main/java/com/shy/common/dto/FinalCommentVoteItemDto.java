package com.shy.common.dto;

import java.io.Serializable;

public class FinalCommentVoteItemDto implements Serializable {
    private Long id;
    private Long groupId;
    private String title;
    private Integer status;
    private Integer passCount;
    private Integer rejectCount;
    private Integer dropCount;
    private static final long serialVersionUID = 1L;

    public String voteResult() {
        return status == null ? "" : (status == 0 ? "待定" : (status == 1 ? "表决中" : (status == 2 ? "已通过" : (status == -1 ? "未通过" : ""))));
    }

    public FinalCommentVoteItemDto() {
    }

    public Long getId() {
        return this.id;
    }

    public Long getGroupId() {
        return this.groupId;
    }

    public String getTitle() {
        return this.title;
    }

    public Integer getStatus() {
        return this.status;
    }

    public Integer getPassCount() {
        return this.passCount;
    }

    public Integer getRejectCount() {
        return this.rejectCount;
    }

    public Integer getDropCount() {
        return this.dropCount;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setGroupId(final Long groupId) {
        this.groupId = groupId;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setStatus(final Integer status) {
        this.status = status;
    }

    public void setPassCount(final Integer passCount) {
        this.passCount = passCount;
    }

    public void setRejectCount(final Integer rejectCount) {
        this.rejectCount = rejectCount;
    }

    public void setDropCount(final Integer dropCount) {
        this.dropCount = dropCount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FinalCommentVoteItemDto)) return false;
        final FinalCommentVoteItemDto other = (FinalCommentVoteItemDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$groupId = this.getGroupId();
        final Object other$groupId = other.getGroupId();
        if (this$groupId == null ? other$groupId != null : !this$groupId.equals(other$groupId)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$passCount = this.getPassCount();
        final Object other$passCount = other.getPassCount();
        if (this$passCount == null ? other$passCount != null : !this$passCount.equals(other$passCount)) return false;
        final Object this$rejectCount = this.getRejectCount();
        final Object other$rejectCount = other.getRejectCount();
        if (this$rejectCount == null ? other$rejectCount != null : !this$rejectCount.equals(other$rejectCount)) return false;
        final Object this$dropCount = this.getDropCount();
        final Object other$dropCount = other.getDropCount();
        if (this$dropCount == null ? other$dropCount != null : !this$dropCount.equals(other$dropCount)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FinalCommentVoteItemDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $groupId = this.getGroupId();
        result = result * PRIME + ($groupId == null ? 43 : $groupId.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $passCount = this.getPassCount();
        result = result * PRIME + ($passCount == null ? 43 : $passCount.hashCode());
        final Object $rejectCount = this.getRejectCount();
        result = result * PRIME + ($rejectCount == null ? 43 : $rejectCount.hashCode());
        final Object $dropCount = this.getDropCount();
        result = result * PRIME + ($dropCount == null ? 43 : $dropCount.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FinalCommentVoteItemDto(id=" + this.getId() + ", groupId=" + this.getGroupId() + ", title=" + this.getTitle() + ", status=" + this.getStatus() + ", passCount=" + this.getPassCount() + ", rejectCount=" + this.getRejectCount() + ", dropCount=" + this.getDropCount() + ")";
    }
}
