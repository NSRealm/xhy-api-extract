package com.shy.db.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 学员考试记录。
 */
public class TrainingStudentExamVo {
    private Long examinationId;
    private String examinationTitle;
    private String source;
    private Date registrationTime;
    private String feeName;
    /**
     * 报名实际支付金额，拼进票种括号后不再单独返回。
     */
    @JsonIgnore
    private BigDecimal cost;
    private Long signUserId;
    private Long requestId;
    private Long courseId;

    public TrainingStudentExamVo() {
    }

    public Long getExaminationId() {
        return this.examinationId;
    }

    public String getExaminationTitle() {
        return this.examinationTitle;
    }

    public String getSource() {
        return this.source;
    }

    public Date getRegistrationTime() {
        return this.registrationTime;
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

    public Long getSignUserId() {
        return this.signUserId;
    }

    public Long getRequestId() {
        return this.requestId;
    }

    public Long getCourseId() {
        return this.courseId;
    }

    public void setExaminationId(final Long examinationId) {
        this.examinationId = examinationId;
    }

    public void setExaminationTitle(final String examinationTitle) {
        this.examinationTitle = examinationTitle;
    }

    public void setSource(final String source) {
        this.source = source;
    }

    public void setRegistrationTime(final Date registrationTime) {
        this.registrationTime = registrationTime;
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

    public void setSignUserId(final Long signUserId) {
        this.signUserId = signUserId;
    }

    public void setRequestId(final Long requestId) {
        this.requestId = requestId;
    }

    public void setCourseId(final Long courseId) {
        this.courseId = courseId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TrainingStudentExamVo)) return false;
        final TrainingStudentExamVo other = (TrainingStudentExamVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$examinationId = this.getExaminationId();
        final Object other$examinationId = other.getExaminationId();
        if (this$examinationId == null ? other$examinationId != null : !this$examinationId.equals(other$examinationId)) return false;
        final Object this$signUserId = this.getSignUserId();
        final Object other$signUserId = other.getSignUserId();
        if (this$signUserId == null ? other$signUserId != null : !this$signUserId.equals(other$signUserId)) return false;
        final Object this$requestId = this.getRequestId();
        final Object other$requestId = other.getRequestId();
        if (this$requestId == null ? other$requestId != null : !this$requestId.equals(other$requestId)) return false;
        final Object this$courseId = this.getCourseId();
        final Object other$courseId = other.getCourseId();
        if (this$courseId == null ? other$courseId != null : !this$courseId.equals(other$courseId)) return false;
        final Object this$examinationTitle = this.getExaminationTitle();
        final Object other$examinationTitle = other.getExaminationTitle();
        if (this$examinationTitle == null ? other$examinationTitle != null : !this$examinationTitle.equals(other$examinationTitle)) return false;
        final Object this$source = this.getSource();
        final Object other$source = other.getSource();
        if (this$source == null ? other$source != null : !this$source.equals(other$source)) return false;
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
        return other instanceof TrainingStudentExamVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $examinationId = this.getExaminationId();
        result = result * PRIME + ($examinationId == null ? 43 : $examinationId.hashCode());
        final Object $signUserId = this.getSignUserId();
        result = result * PRIME + ($signUserId == null ? 43 : $signUserId.hashCode());
        final Object $requestId = this.getRequestId();
        result = result * PRIME + ($requestId == null ? 43 : $requestId.hashCode());
        final Object $courseId = this.getCourseId();
        result = result * PRIME + ($courseId == null ? 43 : $courseId.hashCode());
        final Object $examinationTitle = this.getExaminationTitle();
        result = result * PRIME + ($examinationTitle == null ? 43 : $examinationTitle.hashCode());
        final Object $source = this.getSource();
        result = result * PRIME + ($source == null ? 43 : $source.hashCode());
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
        return "TrainingStudentExamVo(examinationId=" + this.getExaminationId() + ", examinationTitle=" + this.getExaminationTitle() + ", source=" + this.getSource() + ", registrationTime=" + this.getRegistrationTime() + ", feeName=" + this.getFeeName() + ", cost=" + this.getCost() + ", signUserId=" + this.getSignUserId() + ", requestId=" + this.getRequestId() + ", courseId=" + this.getCourseId() + ")";
    }
}
