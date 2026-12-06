package com.shy.common.dto.export;

import javax.validation.constraints.NotNull;
import java.util.List;

public class WorkCommissionExportDto extends ExportDto {
    // 登录租户，服务端覆盖，避免前端伪造租户
    private Integer shId;
    @NotNull(message = "questionnaireId不能为空")
    private Integer questionnaireId;
    private List<Long> workCommissionIds;
    private Boolean needAttachments = false;

    public WorkCommissionExportDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getQuestionnaireId() {
        return this.questionnaireId;
    }

    public List<Long> getWorkCommissionIds() {
        return this.workCommissionIds;
    }

    public Boolean getNeedAttachments() {
        return this.needAttachments;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setQuestionnaireId(final Integer questionnaireId) {
        this.questionnaireId = questionnaireId;
    }

    public void setWorkCommissionIds(final List<Long> workCommissionIds) {
        this.workCommissionIds = workCommissionIds;
    }

    public void setNeedAttachments(final Boolean needAttachments) {
        this.needAttachments = needAttachments;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof WorkCommissionExportDto)) return false;
        final WorkCommissionExportDto other = (WorkCommissionExportDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$questionnaireId = this.getQuestionnaireId();
        final Object other$questionnaireId = other.getQuestionnaireId();
        if (this$questionnaireId == null ? other$questionnaireId != null : !this$questionnaireId.equals(other$questionnaireId)) return false;
        final Object this$needAttachments = this.getNeedAttachments();
        final Object other$needAttachments = other.getNeedAttachments();
        if (this$needAttachments == null ? other$needAttachments != null : !this$needAttachments.equals(other$needAttachments)) return false;
        final Object this$workCommissionIds = this.getWorkCommissionIds();
        final Object other$workCommissionIds = other.getWorkCommissionIds();
        if (this$workCommissionIds == null ? other$workCommissionIds != null : !this$workCommissionIds.equals(other$workCommissionIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof WorkCommissionExportDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $questionnaireId = this.getQuestionnaireId();
        result = result * PRIME + ($questionnaireId == null ? 43 : $questionnaireId.hashCode());
        final Object $needAttachments = this.getNeedAttachments();
        result = result * PRIME + ($needAttachments == null ? 43 : $needAttachments.hashCode());
        final Object $workCommissionIds = this.getWorkCommissionIds();
        result = result * PRIME + ($workCommissionIds == null ? 43 : $workCommissionIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "WorkCommissionExportDto(shId=" + this.getShId() + ", questionnaireId=" + this.getQuestionnaireId() + ", workCommissionIds=" + this.getWorkCommissionIds() + ", needAttachments=" + this.getNeedAttachments() + ")";
    }
}
