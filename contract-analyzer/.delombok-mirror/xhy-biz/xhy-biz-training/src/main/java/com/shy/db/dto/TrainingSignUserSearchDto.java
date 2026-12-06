package com.shy.db.dto;

import com.shy.common.dto.BaseSearchBo;
import com.shy.common.dto.TenantShIdBody;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * 在线课程报名列表查询参数。
 */
public class TrainingSignUserSearchDto extends BaseSearchBo implements TenantShIdBody {
    @NotNull(message = "courseId can\'t be null")
    private Long courseId;
    private Boolean certAward;
    private Integer registrationStatus;
    private BigDecimal classHoursMin;
    private BigDecimal classHoursMax;
    private List<Long> columnIds;

    public TrainingSignUserSearchDto() {
    }

    public Long getCourseId() {
        return this.courseId;
    }

    public Boolean getCertAward() {
        return this.certAward;
    }

    public Integer getRegistrationStatus() {
        return this.registrationStatus;
    }

    public BigDecimal getClassHoursMin() {
        return this.classHoursMin;
    }

    public BigDecimal getClassHoursMax() {
        return this.classHoursMax;
    }

    public List<Long> getColumnIds() {
        return this.columnIds;
    }

    public void setCourseId(final Long courseId) {
        this.courseId = courseId;
    }

    public void setCertAward(final Boolean certAward) {
        this.certAward = certAward;
    }

    public void setRegistrationStatus(final Integer registrationStatus) {
        this.registrationStatus = registrationStatus;
    }

    public void setClassHoursMin(final BigDecimal classHoursMin) {
        this.classHoursMin = classHoursMin;
    }

    public void setClassHoursMax(final BigDecimal classHoursMax) {
        this.classHoursMax = classHoursMax;
    }

    public void setColumnIds(final List<Long> columnIds) {
        this.columnIds = columnIds;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TrainingSignUserSearchDto)) return false;
        final TrainingSignUserSearchDto other = (TrainingSignUserSearchDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$courseId = this.getCourseId();
        final Object other$courseId = other.getCourseId();
        if (this$courseId == null ? other$courseId != null : !this$courseId.equals(other$courseId)) return false;
        final Object this$certAward = this.getCertAward();
        final Object other$certAward = other.getCertAward();
        if (this$certAward == null ? other$certAward != null : !this$certAward.equals(other$certAward)) return false;
        final Object this$registrationStatus = this.getRegistrationStatus();
        final Object other$registrationStatus = other.getRegistrationStatus();
        if (this$registrationStatus == null ? other$registrationStatus != null : !this$registrationStatus.equals(other$registrationStatus)) return false;
        final Object this$classHoursMin = this.getClassHoursMin();
        final Object other$classHoursMin = other.getClassHoursMin();
        if (this$classHoursMin == null ? other$classHoursMin != null : !this$classHoursMin.equals(other$classHoursMin)) return false;
        final Object this$classHoursMax = this.getClassHoursMax();
        final Object other$classHoursMax = other.getClassHoursMax();
        if (this$classHoursMax == null ? other$classHoursMax != null : !this$classHoursMax.equals(other$classHoursMax)) return false;
        final Object this$columnIds = this.getColumnIds();
        final Object other$columnIds = other.getColumnIds();
        if (this$columnIds == null ? other$columnIds != null : !this$columnIds.equals(other$columnIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof TrainingSignUserSearchDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $courseId = this.getCourseId();
        result = result * PRIME + ($courseId == null ? 43 : $courseId.hashCode());
        final Object $certAward = this.getCertAward();
        result = result * PRIME + ($certAward == null ? 43 : $certAward.hashCode());
        final Object $registrationStatus = this.getRegistrationStatus();
        result = result * PRIME + ($registrationStatus == null ? 43 : $registrationStatus.hashCode());
        final Object $classHoursMin = this.getClassHoursMin();
        result = result * PRIME + ($classHoursMin == null ? 43 : $classHoursMin.hashCode());
        final Object $classHoursMax = this.getClassHoursMax();
        result = result * PRIME + ($classHoursMax == null ? 43 : $classHoursMax.hashCode());
        final Object $columnIds = this.getColumnIds();
        result = result * PRIME + ($columnIds == null ? 43 : $columnIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TrainingSignUserSearchDto(courseId=" + this.getCourseId() + ", certAward=" + this.getCertAward() + ", registrationStatus=" + this.getRegistrationStatus() + ", classHoursMin=" + this.getClassHoursMin() + ", classHoursMax=" + this.getClassHoursMax() + ", columnIds=" + this.getColumnIds() + ")";
    }
}
