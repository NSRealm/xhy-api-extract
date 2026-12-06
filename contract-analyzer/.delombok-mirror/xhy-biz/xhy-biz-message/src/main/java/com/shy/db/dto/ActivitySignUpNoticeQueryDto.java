package com.shy.db.dto;

import com.shy.common.dto.TenantShIdBody;
import javax.validation.constraints.NotNull;

/**
 * 活动进行中通知对象列表查询参数
 */
public class ActivitySignUpNoticeQueryDto implements TenantShIdBody {
    // 由登录租户覆盖，请求体不再必填。
    private Integer shId;
    @NotNull
    private Integer activityId;
    @NotNull
    private Integer status;
    private Integer page;
    private Integer size;
    private Long tagId;
    private Long agendaId;

    public Integer getPage() {
        return page == null ? 1 : page;
    }

    public Integer getSize() {
        return size == null ? 10 : size;
    }

    public ActivitySignUpNoticeQueryDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getActivityId() {
        return this.activityId;
    }

    public Integer getStatus() {
        return this.status;
    }

    public Long getTagId() {
        return this.tagId;
    }

    public Long getAgendaId() {
        return this.agendaId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setActivityId(final Integer activityId) {
        this.activityId = activityId;
    }

    public void setStatus(final Integer status) {
        this.status = status;
    }

    public void setPage(final Integer page) {
        this.page = page;
    }

    public void setSize(final Integer size) {
        this.size = size;
    }

    public void setTagId(final Long tagId) {
        this.tagId = tagId;
    }

    public void setAgendaId(final Long agendaId) {
        this.agendaId = agendaId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivitySignUpNoticeQueryDto)) return false;
        final ActivitySignUpNoticeQueryDto other = (ActivitySignUpNoticeQueryDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$activityId = this.getActivityId();
        final Object other$activityId = other.getActivityId();
        if (this$activityId == null ? other$activityId != null : !this$activityId.equals(other$activityId)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$page = this.getPage();
        final Object other$page = other.getPage();
        if (this$page == null ? other$page != null : !this$page.equals(other$page)) return false;
        final Object this$size = this.getSize();
        final Object other$size = other.getSize();
        if (this$size == null ? other$size != null : !this$size.equals(other$size)) return false;
        final Object this$tagId = this.getTagId();
        final Object other$tagId = other.getTagId();
        if (this$tagId == null ? other$tagId != null : !this$tagId.equals(other$tagId)) return false;
        final Object this$agendaId = this.getAgendaId();
        final Object other$agendaId = other.getAgendaId();
        if (this$agendaId == null ? other$agendaId != null : !this$agendaId.equals(other$agendaId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivitySignUpNoticeQueryDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $activityId = this.getActivityId();
        result = result * PRIME + ($activityId == null ? 43 : $activityId.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $page = this.getPage();
        result = result * PRIME + ($page == null ? 43 : $page.hashCode());
        final Object $size = this.getSize();
        result = result * PRIME + ($size == null ? 43 : $size.hashCode());
        final Object $tagId = this.getTagId();
        result = result * PRIME + ($tagId == null ? 43 : $tagId.hashCode());
        final Object $agendaId = this.getAgendaId();
        result = result * PRIME + ($agendaId == null ? 43 : $agendaId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivitySignUpNoticeQueryDto(shId=" + this.getShId() + ", activityId=" + this.getActivityId() + ", status=" + this.getStatus() + ", page=" + this.getPage() + ", size=" + this.getSize() + ", tagId=" + this.getTagId() + ", agendaId=" + this.getAgendaId() + ")";
    }
}
