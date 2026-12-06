package com.shy.db.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 学员培训记录。
 */
public class TrainingStudentCourseVo {
    private Long courseId;
    private String courseTitle;
    private Date registrationTime;
    private Long signUserId;
    private Long requestId;
    private String feeName;
    /**
     * 报名实际支付金额，拼进票种括号后不再单独返回。
     */
    @JsonIgnore
    private BigDecimal cost;
    private Integer progress;

    public TrainingStudentCourseVo() {
    }

    public Long getCourseId() {
        return this.courseId;
    }

    public String getCourseTitle() {
        return this.courseTitle;
    }

    public Date getRegistrationTime() {
        return this.registrationTime;
    }

    public Long getSignUserId() {
        return this.signUserId;
    }

    public Long getRequestId() {
        return this.requestId;
    }

    public String getFeeName() {
        return this.feeName;
    }

    /**
     * 报名实际支付金额，拼进票种括号后不再单独返回。
     */
    public BigDecimal getCost() {
        return this.cost;
    }

    public Integer getProgress() {
        return this.progress;
    }

    public void setCourseId(final Long courseId) {
        this.courseId = courseId;
    }

    public void setCourseTitle(final String courseTitle) {
        this.courseTitle = courseTitle;
    }

    public void setRegistrationTime(final Date registrationTime) {
        this.registrationTime = registrationTime;
    }

    public void setSignUserId(final Long signUserId) {
        this.signUserId = signUserId;
    }

    public void setRequestId(final Long requestId) {
        this.requestId = requestId;
    }

    public void setFeeName(final String feeName) {
        this.feeName = feeName;
    }

    /**
     * 报名实际支付金额，拼进票种括号后不再单独返回。
     */
    @JsonIgnore
    public void setCost(final BigDecimal cost) {
        this.cost = cost;
    }

    public void setProgress(final Integer progress) {
        this.progress = progress;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TrainingStudentCourseVo)) return false;
        final TrainingStudentCourseVo other = (TrainingStudentCourseVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$courseId = this.getCourseId();
        final Object other$courseId = other.getCourseId();
        if (this$courseId == null ? other$courseId != null : !this$courseId.equals(other$courseId)) return false;
        final Object this$signUserId = this.getSignUserId();
        final Object other$signUserId = other.getSignUserId();
        if (this$signUserId == null ? other$signUserId != null : !this$signUserId.equals(other$signUserId)) return false;
        final Object this$requestId = this.getRequestId();
        final Object other$requestId = other.getRequestId();
        if (this$requestId == null ? other$requestId != null : !this$requestId.equals(other$requestId)) return false;
        final Object this$progress = this.getProgress();
        final Object other$progress = other.getProgress();
        if (this$progress == null ? other$progress != null : !this$progress.equals(other$progress)) return false;
        final Object this$courseTitle = this.getCourseTitle();
        final Object other$courseTitle = other.getCourseTitle();
        if (this$courseTitle == null ? other$courseTitle != null : !this$courseTitle.equals(other$courseTitle)) return false;
        final Object this$registrationTime = this.getRegistrationTime();
        final Object other$registrationTime = other.getRegistrationTime();
        if (this$registrationTime == null ? other$registrationTime != null : !this$registrationTime.equals(other$registrationTime)) return false;
        final Object this$feeName = this.getFeeName();
        final Object other$feeName = other.getFeeName();
        if (this$feeName == null ? other$feeName != null : !this$feeName.equals(other$feeName)) return false;
        final Object this$cost = this.getCost();
        final Object other$cost = other.getCost();
        if (this$cost == null ? other$cost != null : !this$cost.equals(other$cost)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof TrainingStudentCourseVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $courseId = this.getCourseId();
        result = result * PRIME + ($courseId == null ? 43 : $courseId.hashCode());
        final Object $signUserId = this.getSignUserId();
        result = result * PRIME + ($signUserId == null ? 43 : $signUserId.hashCode());
        final Object $requestId = this.getRequestId();
        result = result * PRIME + ($requestId == null ? 43 : $requestId.hashCode());
        final Object $progress = this.getProgress();
        result = result * PRIME + ($progress == null ? 43 : $progress.hashCode());
        final Object $courseTitle = this.getCourseTitle();
        result = result * PRIME + ($courseTitle == null ? 43 : $courseTitle.hashCode());
        final Object $registrationTime = this.getRegistrationTime();
        result = result * PRIME + ($registrationTime == null ? 43 : $registrationTime.hashCode());
        final Object $feeName = this.getFeeName();
        result = result * PRIME + ($feeName == null ? 43 : $feeName.hashCode());
        final Object $cost = this.getCost();
        result = result * PRIME + ($cost == null ? 43 : $cost.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TrainingStudentCourseVo(courseId=" + this.getCourseId() + ", courseTitle=" + this.getCourseTitle() + ", registrationTime=" + this.getRegistrationTime() + ", signUserId=" + this.getSignUserId() + ", requestId=" + this.getRequestId() + ", feeName=" + this.getFeeName() + ", cost=" + this.getCost() + ", progress=" + this.getProgress() + ")";
    }
}
