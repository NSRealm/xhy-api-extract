package com.shy.common.dto;

import java.io.Serializable;

/**
 * 申报记录的评审结果展示名（表决列表等场景按 recordId 回填）
 */
public class DeclareRecordResultLabelDto implements Serializable {
    private Long recordId;
    private String resultLabel;

    public DeclareRecordResultLabelDto() {
    }

    public Long getRecordId() {
        return this.recordId;
    }

    public String getResultLabel() {
        return this.resultLabel;
    }

    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    public void setResultLabel(final String resultLabel) {
        this.resultLabel = resultLabel;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DeclareRecordResultLabelDto)) return false;
        final DeclareRecordResultLabelDto other = (DeclareRecordResultLabelDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$resultLabel = this.getResultLabel();
        final Object other$resultLabel = other.getResultLabel();
        if (this$resultLabel == null ? other$resultLabel != null : !this$resultLabel.equals(other$resultLabel)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DeclareRecordResultLabelDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $resultLabel = this.getResultLabel();
        result = result * PRIME + ($resultLabel == null ? 43 : $resultLabel.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DeclareRecordResultLabelDto(recordId=" + this.getRecordId() + ", resultLabel=" + this.getResultLabel() + ")";
    }
}
