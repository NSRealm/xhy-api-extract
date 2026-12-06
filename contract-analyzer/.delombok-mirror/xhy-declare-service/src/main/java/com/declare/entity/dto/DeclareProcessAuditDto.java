package com.declare.entity.dto;

import com.shy.common.process.dto.ProcessAuditDto;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * @author lxl
 * @Description 流程审核dto
 * @createTime 2024年02月18日 10:36:00
 */
public class DeclareProcessAuditDto extends ProcessAuditDto {
    @Schema(description = "当前需要结束流程的申报记录id")
    private Long recordId;

    public Long getRecordId() {
        return this.recordId;
    }

    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DeclareProcessAuditDto)) return false;
        final DeclareProcessAuditDto other = (DeclareProcessAuditDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DeclareProcessAuditDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DeclareProcessAuditDto(recordId=" + this.getRecordId() + ")";
    }

    public DeclareProcessAuditDto() {
    }
}
