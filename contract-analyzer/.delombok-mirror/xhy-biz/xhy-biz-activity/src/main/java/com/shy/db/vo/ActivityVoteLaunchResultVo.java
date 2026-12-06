package com.shy.db.vo;

/**
 * 活动表决发起/同步结果。
 * <p>noticeSent=false 表示任务已落库但通知发送失败，前端提示"可手动重发"。</p>
 */
public class ActivityVoteLaunchResultVo {
    /**
     * 任务 id
     */
    private Long taskId;
    /**
     * 本次名单人数（会员数，一人一票）
     */
    private Integer attendeeCount;
    /**
     * 本次同步新增人数（仅同步接口有值）
     */
    private Integer addedCount;
    /**
     * 通知是否发送成功（未勾选通知时为 false，需结合 noticeSkipped 判断）
     */
    private Boolean noticeSent;
    /**
     * 是否因用户未勾选"发送通知"而跳过（跳过不算失败，前端提示可手动补发）
     */
    private Boolean noticeSkipped;

    public ActivityVoteLaunchResultVo() {
    }

    /**
     * 任务 id
     */
    public Long getTaskId() {
        return this.taskId;
    }

    /**
     * 本次名单人数（会员数，一人一票）
     */
    public Integer getAttendeeCount() {
        return this.attendeeCount;
    }

    /**
     * 本次同步新增人数（仅同步接口有值）
     */
    public Integer getAddedCount() {
        return this.addedCount;
    }

    /**
     * 通知是否发送成功（未勾选通知时为 false，需结合 noticeSkipped 判断）
     */
    public Boolean getNoticeSent() {
        return this.noticeSent;
    }

    /**
     * 是否因用户未勾选"发送通知"而跳过（跳过不算失败，前端提示可手动补发）
     */
    public Boolean getNoticeSkipped() {
        return this.noticeSkipped;
    }

    /**
     * 任务 id
     */
    public void setTaskId(final Long taskId) {
        this.taskId = taskId;
    }

    /**
     * 本次名单人数（会员数，一人一票）
     */
    public void setAttendeeCount(final Integer attendeeCount) {
        this.attendeeCount = attendeeCount;
    }

    /**
     * 本次同步新增人数（仅同步接口有值）
     */
    public void setAddedCount(final Integer addedCount) {
        this.addedCount = addedCount;
    }

    /**
     * 通知是否发送成功（未勾选通知时为 false，需结合 noticeSkipped 判断）
     */
    public void setNoticeSent(final Boolean noticeSent) {
        this.noticeSent = noticeSent;
    }

    /**
     * 是否因用户未勾选"发送通知"而跳过（跳过不算失败，前端提示可手动补发）
     */
    public void setNoticeSkipped(final Boolean noticeSkipped) {
        this.noticeSkipped = noticeSkipped;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityVoteLaunchResultVo)) return false;
        final ActivityVoteLaunchResultVo other = (ActivityVoteLaunchResultVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$taskId = this.getTaskId();
        final Object other$taskId = other.getTaskId();
        if (this$taskId == null ? other$taskId != null : !this$taskId.equals(other$taskId)) return false;
        final Object this$attendeeCount = this.getAttendeeCount();
        final Object other$attendeeCount = other.getAttendeeCount();
        if (this$attendeeCount == null ? other$attendeeCount != null : !this$attendeeCount.equals(other$attendeeCount)) return false;
        final Object this$addedCount = this.getAddedCount();
        final Object other$addedCount = other.getAddedCount();
        if (this$addedCount == null ? other$addedCount != null : !this$addedCount.equals(other$addedCount)) return false;
        final Object this$noticeSent = this.getNoticeSent();
        final Object other$noticeSent = other.getNoticeSent();
        if (this$noticeSent == null ? other$noticeSent != null : !this$noticeSent.equals(other$noticeSent)) return false;
        final Object this$noticeSkipped = this.getNoticeSkipped();
        final Object other$noticeSkipped = other.getNoticeSkipped();
        if (this$noticeSkipped == null ? other$noticeSkipped != null : !this$noticeSkipped.equals(other$noticeSkipped)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityVoteLaunchResultVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $taskId = this.getTaskId();
        result = result * PRIME + ($taskId == null ? 43 : $taskId.hashCode());
        final Object $attendeeCount = this.getAttendeeCount();
        result = result * PRIME + ($attendeeCount == null ? 43 : $attendeeCount.hashCode());
        final Object $addedCount = this.getAddedCount();
        result = result * PRIME + ($addedCount == null ? 43 : $addedCount.hashCode());
        final Object $noticeSent = this.getNoticeSent();
        result = result * PRIME + ($noticeSent == null ? 43 : $noticeSent.hashCode());
        final Object $noticeSkipped = this.getNoticeSkipped();
        result = result * PRIME + ($noticeSkipped == null ? 43 : $noticeSkipped.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityVoteLaunchResultVo(taskId=" + this.getTaskId() + ", attendeeCount=" + this.getAttendeeCount() + ", addedCount=" + this.getAddedCount() + ", noticeSent=" + this.getNoticeSent() + ", noticeSkipped=" + this.getNoticeSkipped() + ")";
    }
}
