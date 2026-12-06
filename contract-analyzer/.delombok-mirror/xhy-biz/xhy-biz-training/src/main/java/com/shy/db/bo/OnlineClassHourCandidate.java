package com.shy.db.bo;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 5.10.0 数据迁移：待补的在线课堂学时。一人一课时只保留一条。
 */
public class OnlineClassHourCandidate {
    /**
     * 观看记录 id。同一人同一课时有多条时，时间相同留更小的这条，重复执行结果不变。
     */
    private Long interactiveId;
    private Long userId;
    /**
     * 课时 id，写入学时流水的 source_id。
     */
    private Long sourceId;
    /**
     * 观看最后改写时间，当作学时发生时间。观看表没有单独的获得学时时间。
     */
    private Date watchedAt;
    private BigDecimal classHours;
    private String title;

    public OnlineClassHourCandidate() {
    }

    /**
     * 观看记录 id。同一人同一课时有多条时，时间相同留更小的这条，重复执行结果不变。
     */
    public Long getInteractiveId() {
        return this.interactiveId;
    }

    public Long getUserId() {
        return this.userId;
    }

    /**
     * 课时 id，写入学时流水的 source_id。
     */
    public Long getSourceId() {
        return this.sourceId;
    }

    /**
     * 观看最后改写时间，当作学时发生时间。观看表没有单独的获得学时时间。
     */
    public Date getWatchedAt() {
        return this.watchedAt;
    }

    public BigDecimal getClassHours() {
        return this.classHours;
    }

    public String getTitle() {
        return this.title;
    }

    /**
     * 观看记录 id。同一人同一课时有多条时，时间相同留更小的这条，重复执行结果不变。
     */
    public void setInteractiveId(final Long interactiveId) {
        this.interactiveId = interactiveId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 课时 id，写入学时流水的 source_id。
     */
    public void setSourceId(final Long sourceId) {
        this.sourceId = sourceId;
    }

    /**
     * 观看最后改写时间，当作学时发生时间。观看表没有单独的获得学时时间。
     */
    public void setWatchedAt(final Date watchedAt) {
        this.watchedAt = watchedAt;
    }

    public void setClassHours(final BigDecimal classHours) {
        this.classHours = classHours;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof OnlineClassHourCandidate)) return false;
        final OnlineClassHourCandidate other = (OnlineClassHourCandidate) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$interactiveId = this.getInteractiveId();
        final Object other$interactiveId = other.getInteractiveId();
        if (this$interactiveId == null ? other$interactiveId != null : !this$interactiveId.equals(other$interactiveId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$sourceId = this.getSourceId();
        final Object other$sourceId = other.getSourceId();
        if (this$sourceId == null ? other$sourceId != null : !this$sourceId.equals(other$sourceId)) return false;
        final Object this$watchedAt = this.getWatchedAt();
        final Object other$watchedAt = other.getWatchedAt();
        if (this$watchedAt == null ? other$watchedAt != null : !this$watchedAt.equals(other$watchedAt)) return false;
        final Object this$classHours = this.getClassHours();
        final Object other$classHours = other.getClassHours();
        if (this$classHours == null ? other$classHours != null : !this$classHours.equals(other$classHours)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof OnlineClassHourCandidate;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $interactiveId = this.getInteractiveId();
        result = result * PRIME + ($interactiveId == null ? 43 : $interactiveId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $sourceId = this.getSourceId();
        result = result * PRIME + ($sourceId == null ? 43 : $sourceId.hashCode());
        final Object $watchedAt = this.getWatchedAt();
        result = result * PRIME + ($watchedAt == null ? 43 : $watchedAt.hashCode());
        final Object $classHours = this.getClassHours();
        result = result * PRIME + ($classHours == null ? 43 : $classHours.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "OnlineClassHourCandidate(interactiveId=" + this.getInteractiveId() + ", userId=" + this.getUserId() + ", sourceId=" + this.getSourceId() + ", watchedAt=" + this.getWatchedAt() + ", classHours=" + this.getClassHours() + ", title=" + this.getTitle() + ")";
    }
}
