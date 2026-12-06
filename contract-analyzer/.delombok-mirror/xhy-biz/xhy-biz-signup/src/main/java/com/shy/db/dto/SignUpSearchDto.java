package com.shy.db.dto;

import com.shy.common.dto.BaseSearchBo;
import com.shy.common.dto.TenantShIdBody;
import com.shy.common.dto.DateDuration;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @Description 报名列表搜索
 */
public class SignUpSearchDto extends BaseSearchBo implements TenantShIdBody {
    @NotNull(message = "activityId can\'t be null!")
    private Integer activityId;
    /**
     * 报名方式
     */
    private Long registrationId;
    /**
     * 报名状态
     */
    private Integer registrationStatus;
    /**
     * 签到状态
     */
    private Integer checkStatus;
    /**
     * 签到时间
     */
    private DateDuration checkTime;
    /**
     * 活动环节
     */
    private Long agendaId;
    /**
     * 渠道来源
     */
    private String channelSource;
    /**
     * 管理员
     */
    private Long adminId;
    /**
     * 身份标签
     */
    private Long tagId;
    private String adminNote;
    /**
     * 综合搜索
     */
    private String keyword;
    /**
     * 报名单位 id（参会者列表「单位视图」展开人员小表时使用，可选）
     */
    private Long companyId;
    private List<Long> columnIds;

    public SignUpSearchDto() {
    }

    public Integer getActivityId() {
        return this.activityId;
    }

    /**
     * 报名方式
     */
    public Long getRegistrationId() {
        return this.registrationId;
    }

    /**
     * 报名状态
     */
    public Integer getRegistrationStatus() {
        return this.registrationStatus;
    }

    /**
     * 签到状态
     */
    public Integer getCheckStatus() {
        return this.checkStatus;
    }

    /**
     * 签到时间
     */
    public DateDuration getCheckTime() {
        return this.checkTime;
    }

    /**
     * 活动环节
     */
    public Long getAgendaId() {
        return this.agendaId;
    }

    /**
     * 渠道来源
     */
    public String getChannelSource() {
        return this.channelSource;
    }

    /**
     * 管理员
     */
    public Long getAdminId() {
        return this.adminId;
    }

    /**
     * 身份标签
     */
    public Long getTagId() {
        return this.tagId;
    }

    public String getAdminNote() {
        return this.adminNote;
    }

    /**
     * 综合搜索
     */
    public String getKeyword() {
        return this.keyword;
    }

    /**
     * 报名单位 id（参会者列表「单位视图」展开人员小表时使用，可选）
     */
    public Long getCompanyId() {
        return this.companyId;
    }

    public List<Long> getColumnIds() {
        return this.columnIds;
    }

    public void setActivityId(final Integer activityId) {
        this.activityId = activityId;
    }

    /**
     * 报名方式
     */
    public void setRegistrationId(final Long registrationId) {
        this.registrationId = registrationId;
    }

    /**
     * 报名状态
     */
    public void setRegistrationStatus(final Integer registrationStatus) {
        this.registrationStatus = registrationStatus;
    }

    /**
     * 签到状态
     */
    public void setCheckStatus(final Integer checkStatus) {
        this.checkStatus = checkStatus;
    }

    /**
     * 签到时间
     */
    public void setCheckTime(final DateDuration checkTime) {
        this.checkTime = checkTime;
    }

    /**
     * 活动环节
     */
    public void setAgendaId(final Long agendaId) {
        this.agendaId = agendaId;
    }

    /**
     * 渠道来源
     */
    public void setChannelSource(final String channelSource) {
        this.channelSource = channelSource;
    }

    /**
     * 管理员
     */
    public void setAdminId(final Long adminId) {
        this.adminId = adminId;
    }

    /**
     * 身份标签
     */
    public void setTagId(final Long tagId) {
        this.tagId = tagId;
    }

    public void setAdminNote(final String adminNote) {
        this.adminNote = adminNote;
    }

    /**
     * 综合搜索
     */
    public void setKeyword(final String keyword) {
        this.keyword = keyword;
    }

    /**
     * 报名单位 id（参会者列表「单位视图」展开人员小表时使用，可选）
     */
    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setColumnIds(final List<Long> columnIds) {
        this.columnIds = columnIds;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SignUpSearchDto)) return false;
        final SignUpSearchDto other = (SignUpSearchDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$activityId = this.getActivityId();
        final Object other$activityId = other.getActivityId();
        if (this$activityId == null ? other$activityId != null : !this$activityId.equals(other$activityId)) return false;
        final Object this$registrationId = this.getRegistrationId();
        final Object other$registrationId = other.getRegistrationId();
        if (this$registrationId == null ? other$registrationId != null : !this$registrationId.equals(other$registrationId)) return false;
        final Object this$registrationStatus = this.getRegistrationStatus();
        final Object other$registrationStatus = other.getRegistrationStatus();
        if (this$registrationStatus == null ? other$registrationStatus != null : !this$registrationStatus.equals(other$registrationStatus)) return false;
        final Object this$checkStatus = this.getCheckStatus();
        final Object other$checkStatus = other.getCheckStatus();
        if (this$checkStatus == null ? other$checkStatus != null : !this$checkStatus.equals(other$checkStatus)) return false;
        final Object this$agendaId = this.getAgendaId();
        final Object other$agendaId = other.getAgendaId();
        if (this$agendaId == null ? other$agendaId != null : !this$agendaId.equals(other$agendaId)) return false;
        final Object this$adminId = this.getAdminId();
        final Object other$adminId = other.getAdminId();
        if (this$adminId == null ? other$adminId != null : !this$adminId.equals(other$adminId)) return false;
        final Object this$tagId = this.getTagId();
        final Object other$tagId = other.getTagId();
        if (this$tagId == null ? other$tagId != null : !this$tagId.equals(other$tagId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$checkTime = this.getCheckTime();
        final Object other$checkTime = other.getCheckTime();
        if (this$checkTime == null ? other$checkTime != null : !this$checkTime.equals(other$checkTime)) return false;
        final Object this$channelSource = this.getChannelSource();
        final Object other$channelSource = other.getChannelSource();
        if (this$channelSource == null ? other$channelSource != null : !this$channelSource.equals(other$channelSource)) return false;
        final Object this$adminNote = this.getAdminNote();
        final Object other$adminNote = other.getAdminNote();
        if (this$adminNote == null ? other$adminNote != null : !this$adminNote.equals(other$adminNote)) return false;
        final Object this$keyword = this.getKeyword();
        final Object other$keyword = other.getKeyword();
        if (this$keyword == null ? other$keyword != null : !this$keyword.equals(other$keyword)) return false;
        final Object this$columnIds = this.getColumnIds();
        final Object other$columnIds = other.getColumnIds();
        if (this$columnIds == null ? other$columnIds != null : !this$columnIds.equals(other$columnIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SignUpSearchDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $activityId = this.getActivityId();
        result = result * PRIME + ($activityId == null ? 43 : $activityId.hashCode());
        final Object $registrationId = this.getRegistrationId();
        result = result * PRIME + ($registrationId == null ? 43 : $registrationId.hashCode());
        final Object $registrationStatus = this.getRegistrationStatus();
        result = result * PRIME + ($registrationStatus == null ? 43 : $registrationStatus.hashCode());
        final Object $checkStatus = this.getCheckStatus();
        result = result * PRIME + ($checkStatus == null ? 43 : $checkStatus.hashCode());
        final Object $agendaId = this.getAgendaId();
        result = result * PRIME + ($agendaId == null ? 43 : $agendaId.hashCode());
        final Object $adminId = this.getAdminId();
        result = result * PRIME + ($adminId == null ? 43 : $adminId.hashCode());
        final Object $tagId = this.getTagId();
        result = result * PRIME + ($tagId == null ? 43 : $tagId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $checkTime = this.getCheckTime();
        result = result * PRIME + ($checkTime == null ? 43 : $checkTime.hashCode());
        final Object $channelSource = this.getChannelSource();
        result = result * PRIME + ($channelSource == null ? 43 : $channelSource.hashCode());
        final Object $adminNote = this.getAdminNote();
        result = result * PRIME + ($adminNote == null ? 43 : $adminNote.hashCode());
        final Object $keyword = this.getKeyword();
        result = result * PRIME + ($keyword == null ? 43 : $keyword.hashCode());
        final Object $columnIds = this.getColumnIds();
        result = result * PRIME + ($columnIds == null ? 43 : $columnIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SignUpSearchDto(activityId=" + this.getActivityId() + ", registrationId=" + this.getRegistrationId() + ", registrationStatus=" + this.getRegistrationStatus() + ", checkStatus=" + this.getCheckStatus() + ", checkTime=" + this.getCheckTime() + ", agendaId=" + this.getAgendaId() + ", channelSource=" + this.getChannelSource() + ", adminId=" + this.getAdminId() + ", tagId=" + this.getTagId() + ", adminNote=" + this.getAdminNote() + ", keyword=" + this.getKeyword() + ", companyId=" + this.getCompanyId() + ", columnIds=" + this.getColumnIds() + ")";
    }
}
