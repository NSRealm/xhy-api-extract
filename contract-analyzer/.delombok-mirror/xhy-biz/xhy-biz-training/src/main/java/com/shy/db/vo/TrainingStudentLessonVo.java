package com.shy.db.vo;

/**
 * 学员课时学习进度。
 */
public class TrainingStudentLessonVo {
    private Long lessonId;
    private String title;
    private Integer videoDuration;
    private Integer watchedDuration;
    private Integer progress;
    private Boolean hoursAdded;

    public TrainingStudentLessonVo() {
    }

    public Long getLessonId() {
        return this.lessonId;
    }

    public String getTitle() {
        return this.title;
    }

    public Integer getVideoDuration() {
        return this.videoDuration;
    }

    public Integer getWatchedDuration() {
        return this.watchedDuration;
    }

    public Integer getProgress() {
        return this.progress;
    }

    public Boolean getHoursAdded() {
        return this.hoursAdded;
    }

    public void setLessonId(final Long lessonId) {
        this.lessonId = lessonId;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setVideoDuration(final Integer videoDuration) {
        this.videoDuration = videoDuration;
    }

    public void setWatchedDuration(final Integer watchedDuration) {
        this.watchedDuration = watchedDuration;
    }

    public void setProgress(final Integer progress) {
        this.progress = progress;
    }

    public void setHoursAdded(final Boolean hoursAdded) {
        this.hoursAdded = hoursAdded;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TrainingStudentLessonVo)) return false;
        final TrainingStudentLessonVo other = (TrainingStudentLessonVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$lessonId = this.getLessonId();
        final Object other$lessonId = other.getLessonId();
        if (this$lessonId == null ? other$lessonId != null : !this$lessonId.equals(other$lessonId)) return false;
        final Object this$videoDuration = this.getVideoDuration();
        final Object other$videoDuration = other.getVideoDuration();
        if (this$videoDuration == null ? other$videoDuration != null : !this$videoDuration.equals(other$videoDuration)) return false;
        final Object this$watchedDuration = this.getWatchedDuration();
        final Object other$watchedDuration = other.getWatchedDuration();
        if (this$watchedDuration == null ? other$watchedDuration != null : !this$watchedDuration.equals(other$watchedDuration)) return false;
        final Object this$progress = this.getProgress();
        final Object other$progress = other.getProgress();
        if (this$progress == null ? other$progress != null : !this$progress.equals(other$progress)) return false;
        final Object this$hoursAdded = this.getHoursAdded();
        final Object other$hoursAdded = other.getHoursAdded();
        if (this$hoursAdded == null ? other$hoursAdded != null : !this$hoursAdded.equals(other$hoursAdded)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof TrainingStudentLessonVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $lessonId = this.getLessonId();
        result = result * PRIME + ($lessonId == null ? 43 : $lessonId.hashCode());
        final Object $videoDuration = this.getVideoDuration();
        result = result * PRIME + ($videoDuration == null ? 43 : $videoDuration.hashCode());
        final Object $watchedDuration = this.getWatchedDuration();
        result = result * PRIME + ($watchedDuration == null ? 43 : $watchedDuration.hashCode());
        final Object $progress = this.getProgress();
        result = result * PRIME + ($progress == null ? 43 : $progress.hashCode());
        final Object $hoursAdded = this.getHoursAdded();
        result = result * PRIME + ($hoursAdded == null ? 43 : $hoursAdded.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TrainingStudentLessonVo(lessonId=" + this.getLessonId() + ", title=" + this.getTitle() + ", videoDuration=" + this.getVideoDuration() + ", watchedDuration=" + this.getWatchedDuration() + ", progress=" + this.getProgress() + ", hoursAdded=" + this.getHoursAdded() + ")";
    }
}
