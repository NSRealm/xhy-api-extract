package com.shy.db.dto;

import com.shy.common.dto.BaseSearchBo;
import com.shy.common.dto.TenantShIdBody;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 继续教育（及后续可复用）报名列表搜索入参，不依赖活动 {@code activityId}。
 */
public class ContinueEducationSignUserSearchDto extends BaseSearchBo implements TenantShIdBody {
    @NotNull(message = "educationId can\'t be null")
    private Long educationId;
    /**
     * 报名状态；默认由服务端置为 1（报名成功，与活动列表 SQL 语义一致时为 in (1,6)）
     */
    private Integer registrationStatus;
    private List<Long> columnIds;

    public ContinueEducationSignUserSearchDto() {
    }

    public Long getEducationId() {
        return this.educationId;
    }

    /**
     * 报名状态；默认由服务端置为 1（报名成功，与活动列表 SQL 语义一致时为 in (1,6)）
     */
    public Integer getRegistrationStatus() {
        return this.registrationStatus;
    }

    public List<Long> getColumnIds() {
        return this.columnIds;
    }

    public void setEducationId(final Long educationId) {
        this.educationId = educationId;
    }

    /**
     * 报名状态；默认由服务端置为 1（报名成功，与活动列表 SQL 语义一致时为 in (1,6)）
     */
    public void setRegistrationStatus(final Integer registrationStatus) {
        this.registrationStatus = registrationStatus;
    }

    public void setColumnIds(final List<Long> columnIds) {
        this.columnIds = columnIds;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ContinueEducationSignUserSearchDto)) return false;
        final ContinueEducationSignUserSearchDto other = (ContinueEducationSignUserSearchDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$educationId = this.getEducationId();
        final Object other$educationId = other.getEducationId();
        if (this$educationId == null ? other$educationId != null : !this$educationId.equals(other$educationId)) return false;
        final Object this$registrationStatus = this.getRegistrationStatus();
        final Object other$registrationStatus = other.getRegistrationStatus();
        if (this$registrationStatus == null ? other$registrationStatus != null : !this$registrationStatus.equals(other$registrationStatus)) return false;
        final Object this$columnIds = this.getColumnIds();
        final Object other$columnIds = other.getColumnIds();
        if (this$columnIds == null ? other$columnIds != null : !this$columnIds.equals(other$columnIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ContinueEducationSignUserSearchDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $educationId = this.getEducationId();
        result = result * PRIME + ($educationId == null ? 43 : $educationId.hashCode());
        final Object $registrationStatus = this.getRegistrationStatus();
        result = result * PRIME + ($registrationStatus == null ? 43 : $registrationStatus.hashCode());
        final Object $columnIds = this.getColumnIds();
        result = result * PRIME + ($columnIds == null ? 43 : $columnIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ContinueEducationSignUserSearchDto(educationId=" + this.getEducationId() + ", registrationStatus=" + this.getRegistrationStatus() + ", columnIds=" + this.getColumnIds() + ")";
    }
}
