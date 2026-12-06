package com.shy.common.dto.export;

import javax.validation.constraints.NotNull;

public class QuestionListExportDto extends ExportDto {
    @NotNull(message = "shId不能为空")
    private Integer shId;
    @NotNull(message = "questionnaireId不能为空")
    private Integer questionnaireId;

    public QuestionListExportDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getQuestionnaireId() {
        return this.questionnaireId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setQuestionnaireId(final Integer questionnaireId) {
        this.questionnaireId = questionnaireId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof QuestionListExportDto)) return false;
        final QuestionListExportDto other = (QuestionListExportDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$questionnaireId = this.getQuestionnaireId();
        final Object other$questionnaireId = other.getQuestionnaireId();
        if (this$questionnaireId == null ? other$questionnaireId != null : !this$questionnaireId.equals(other$questionnaireId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof QuestionListExportDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $questionnaireId = this.getQuestionnaireId();
        result = result * PRIME + ($questionnaireId == null ? 43 : $questionnaireId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "QuestionListExportDto(shId=" + this.getShId() + ", questionnaireId=" + this.getQuestionnaireId() + ")";
    }
}
