package com.shy.common.dto.export;

import javax.validation.constraints.NotNull;
import java.util.Date;

public class ActivityUserExportDto extends ExportDto {
    @NotNull(message = "shId不能为空")
    private Integer shId;
    @NotNull(message = "activityId不能为空")
    private Integer activityId;
    private Long registrationId;
    private Boolean needAttachments = false;
    private Date checkStartTime;
    private Date checkEndTime;
    private Integer registerStatus;
    private Long adminId;
    private Long agendaId;
    private Integer checkStatus;
    private Integer tagId;
    private String field = "username";
    private String keyword;
    private String sortBy;

    public ActivityUserExportDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getActivityId() {
        return this.activityId;
    }

    public Long getRegistrationId() {
        return this.registrationId;
    }

    public Boolean getNeedAttachments() {
        return this.needAttachments;
    }

    public Date getCheckStartTime() {
        return this.checkStartTime;
    }

    public Date getCheckEndTime() {
        return this.checkEndTime;
    }

    public Integer getRegisterStatus() {
        return this.registerStatus;
    }

    public Long getAdminId() {
        return this.adminId;
    }

    public Long getAgendaId() {
        return this.agendaId;
    }

    public Integer getCheckStatus() {
        return this.checkStatus;
    }

    public Integer getTagId() {
        return this.tagId;
    }

    public String getField() {
        return this.field;
    }

    public String getKeyword() {
        return this.keyword;
    }

    public String getSortBy() {
        return this.sortBy;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setActivityId(final Integer activityId) {
        this.activityId = activityId;
    }

    public void setRegistrationId(final Long registrationId) {
        this.registrationId = registrationId;
    }

    public void setNeedAttachments(final Boolean needAttachments) {
        this.needAttachments = needAttachments;
    }

    public void setCheckStartTime(final Date checkStartTime) {
        this.checkStartTime = checkStartTime;
    }

    public void setCheckEndTime(final Date checkEndTime) {
        this.checkEndTime = checkEndTime;
    }

    public void setRegisterStatus(final Integer registerStatus) {
        this.registerStatus = registerStatus;
    }

    public void setAdminId(final Long adminId) {
        this.adminId = adminId;
    }

    public void setAgendaId(final Long agendaId) {
        this.agendaId = agendaId;
    }

    public void setCheckStatus(final Integer checkStatus) {
        this.checkStatus = checkStatus;
    }

    public void setTagId(final Integer tagId) {
        this.tagId = tagId;
    }

    public void setField(final String field) {
        this.field = field;
    }

    public void setKeyword(final String keyword) {
        this.keyword = keyword;
    }

    public void setSortBy(final String sortBy) {
        this.sortBy = sortBy;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityUserExportDto)) return false;
        final ActivityUserExportDto other = (ActivityUserExportDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$activityId = this.getActivityId();
        final Object other$activityId = other.getActivityId();
        if (this$activityId == null ? other$activityId != null : !this$activityId.equals(other$activityId)) return false;
        final Object this$registrationId = this.getRegistrationId();
        final Object other$registrationId = other.getRegistrationId();
        if (this$registrationId == null ? other$registrationId != null : !this$registrationId.equals(other$registrationId)) return false;
        final Object this$needAttachments = this.getNeedAttachments();
        final Object other$needAttachments = other.getNeedAttachments();
        if (this$needAttachments == null ? other$needAttachments != null : !this$needAttachments.equals(other$needAttachments)) return false;
        final Object this$registerStatus = this.getRegisterStatus();
        final Object other$registerStatus = other.getRegisterStatus();
        if (this$registerStatus == null ? other$registerStatus != null : !this$registerStatus.equals(other$registerStatus)) return false;
        final Object this$adminId = this.getAdminId();
        final Object other$adminId = other.getAdminId();
        if (this$adminId == null ? other$adminId != null : !this$adminId.equals(other$adminId)) return false;
        final Object this$agendaId = this.getAgendaId();
        final Object other$agendaId = other.getAgendaId();
        if (this$agendaId == null ? other$agendaId != null : !this$agendaId.equals(other$agendaId)) return false;
        final Object this$checkStatus = this.getCheckStatus();
        final Object other$checkStatus = other.getCheckStatus();
        if (this$checkStatus == null ? other$checkStatus != null : !this$checkStatus.equals(other$checkStatus)) return false;
        final Object this$tagId = this.getTagId();
        final Object other$tagId = other.getTagId();
        if (this$tagId == null ? other$tagId != null : !this$tagId.equals(other$tagId)) return false;
        final Object this$checkStartTime = this.getCheckStartTime();
        final Object other$checkStartTime = other.getCheckStartTime();
        if (this$checkStartTime == null ? other$checkStartTime != null : !this$checkStartTime.equals(other$checkStartTime)) return false;
        final Object this$checkEndTime = this.getCheckEndTime();
        final Object other$checkEndTime = other.getCheckEndTime();
        if (this$checkEndTime == null ? other$checkEndTime != null : !this$checkEndTime.equals(other$checkEndTime)) return false;
        final Object this$field = this.getField();
        final Object other$field = other.getField();
        if (this$field == null ? other$field != null : !this$field.equals(other$field)) return false;
        final Object this$keyword = this.getKeyword();
        final Object other$keyword = other.getKeyword();
        if (this$keyword == null ? other$keyword != null : !this$keyword.equals(other$keyword)) return false;
        final Object this$sortBy = this.getSortBy();
        final Object other$sortBy = other.getSortBy();
        if (this$sortBy == null ? other$sortBy != null : !this$sortBy.equals(other$sortBy)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityUserExportDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $activityId = this.getActivityId();
        result = result * PRIME + ($activityId == null ? 43 : $activityId.hashCode());
        final Object $registrationId = this.getRegistrationId();
        result = result * PRIME + ($registrationId == null ? 43 : $registrationId.hashCode());
        final Object $needAttachments = this.getNeedAttachments();
        result = result * PRIME + ($needAttachments == null ? 43 : $needAttachments.hashCode());
        final Object $registerStatus = this.getRegisterStatus();
        result = result * PRIME + ($registerStatus == null ? 43 : $registerStatus.hashCode());
        final Object $adminId = this.getAdminId();
        result = result * PRIME + ($adminId == null ? 43 : $adminId.hashCode());
        final Object $agendaId = this.getAgendaId();
        result = result * PRIME + ($agendaId == null ? 43 : $agendaId.hashCode());
        final Object $checkStatus = this.getCheckStatus();
        result = result * PRIME + ($checkStatus == null ? 43 : $checkStatus.hashCode());
        final Object $tagId = this.getTagId();
        result = result * PRIME + ($tagId == null ? 43 : $tagId.hashCode());
        final Object $checkStartTime = this.getCheckStartTime();
        result = result * PRIME + ($checkStartTime == null ? 43 : $checkStartTime.hashCode());
        final Object $checkEndTime = this.getCheckEndTime();
        result = result * PRIME + ($checkEndTime == null ? 43 : $checkEndTime.hashCode());
        final Object $field = this.getField();
        result = result * PRIME + ($field == null ? 43 : $field.hashCode());
        final Object $keyword = this.getKeyword();
        result = result * PRIME + ($keyword == null ? 43 : $keyword.hashCode());
        final Object $sortBy = this.getSortBy();
        result = result * PRIME + ($sortBy == null ? 43 : $sortBy.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityUserExportDto(shId=" + this.getShId() + ", activityId=" + this.getActivityId() + ", registrationId=" + this.getRegistrationId() + ", needAttachments=" + this.getNeedAttachments() + ", checkStartTime=" + this.getCheckStartTime() + ", checkEndTime=" + this.getCheckEndTime() + ", registerStatus=" + this.getRegisterStatus() + ", adminId=" + this.getAdminId() + ", agendaId=" + this.getAgendaId() + ", checkStatus=" + this.getCheckStatus() + ", tagId=" + this.getTagId() + ", field=" + this.getField() + ", keyword=" + this.getKeyword() + ", sortBy=" + this.getSortBy() + ")";
    }
}
