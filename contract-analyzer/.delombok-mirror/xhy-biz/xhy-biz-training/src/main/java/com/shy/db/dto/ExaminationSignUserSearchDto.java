package com.shy.db.dto;

import com.shy.common.dto.BaseSearchBo;
import com.shy.common.dto.TenantShIdBody;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 在线考试报名列表查询参数。
 */
public class ExaminationSignUserSearchDto extends BaseSearchBo implements TenantShIdBody {
    @NotNull(message = "examinationId can\'t be null")
    private Long examinationId;
    private List<Long> columnIds;

    public ExaminationSignUserSearchDto() {
    }

    public Long getExaminationId() {
        return this.examinationId;
    }

    public List<Long> getColumnIds() {
        return this.columnIds;
    }

    public void setExaminationId(final Long examinationId) {
        this.examinationId = examinationId;
    }

    public void setColumnIds(final List<Long> columnIds) {
        this.columnIds = columnIds;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExaminationSignUserSearchDto)) return false;
        final ExaminationSignUserSearchDto other = (ExaminationSignUserSearchDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$examinationId = this.getExaminationId();
        final Object other$examinationId = other.getExaminationId();
        if (this$examinationId == null ? other$examinationId != null : !this$examinationId.equals(other$examinationId)) return false;
        final Object this$columnIds = this.getColumnIds();
        final Object other$columnIds = other.getColumnIds();
        if (this$columnIds == null ? other$columnIds != null : !this$columnIds.equals(other$columnIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExaminationSignUserSearchDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $examinationId = this.getExaminationId();
        result = result * PRIME + ($examinationId == null ? 43 : $examinationId.hashCode());
        final Object $columnIds = this.getColumnIds();
        result = result * PRIME + ($columnIds == null ? 43 : $columnIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExaminationSignUserSearchDto(examinationId=" + this.getExaminationId() + ", columnIds=" + this.getColumnIds() + ")";
    }
}
