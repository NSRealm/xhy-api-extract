package com.shy.common.dto.export;

import javax.validation.constraints.NotNull;

public class KnowledgeRaceExportDto extends ExportDto {
    private Integer shId;
    @NotNull(message = "raceId不能为空")
    private Long raceId;
    private Long examinationId;

    public KnowledgeRaceExportDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getRaceId() {
        return this.raceId;
    }

    public Long getExaminationId() {
        return this.examinationId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setRaceId(final Long raceId) {
        this.raceId = raceId;
    }

    public void setExaminationId(final Long examinationId) {
        this.examinationId = examinationId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof KnowledgeRaceExportDto)) return false;
        final KnowledgeRaceExportDto other = (KnowledgeRaceExportDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$raceId = this.getRaceId();
        final Object other$raceId = other.getRaceId();
        if (this$raceId == null ? other$raceId != null : !this$raceId.equals(other$raceId)) return false;
        final Object this$examinationId = this.getExaminationId();
        final Object other$examinationId = other.getExaminationId();
        if (this$examinationId == null ? other$examinationId != null : !this$examinationId.equals(other$examinationId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof KnowledgeRaceExportDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $raceId = this.getRaceId();
        result = result * PRIME + ($raceId == null ? 43 : $raceId.hashCode());
        final Object $examinationId = this.getExaminationId();
        result = result * PRIME + ($examinationId == null ? 43 : $examinationId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "KnowledgeRaceExportDto(shId=" + this.getShId() + ", raceId=" + this.getRaceId() + ", examinationId=" + this.getExaminationId() + ")";
    }
}
