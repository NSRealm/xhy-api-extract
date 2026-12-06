package com.shy.common.dto;

import com.shy.common.bo.FormPageBo;
import java.util.List;

public class FormDocExportDto {
    private Integer shId;
    private Long formId;
    /**
     * recordId formPages 二选一必传
     */
    private Long recordId;
    private List<FormPageBo> formPages;
    private String docTemplate;
    private Integer exportType;
    /**
     * 节点模板同时引用业务主表时，拒绝有歧义的旧字段别名。
     */
    private Boolean validateFieldAliases;
    private String finishCompany;
    private String finishUser;
    private String declare;


    public static class FormDocExportDtoBuilder {
        private Integer shId;
        private Long formId;
        private Long recordId;
        private List<FormPageBo> formPages;
        private String docTemplate;
        private Integer exportType;
        private Boolean validateFieldAliases;
        private String finishCompany;
        private String finishUser;
        private String declare;

        FormDocExportDtoBuilder() {
        }

        /**
         * @return {@code this}.
         */
        public FormDocExportDto.FormDocExportDtoBuilder shId(final Integer shId) {
            this.shId = shId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public FormDocExportDto.FormDocExportDtoBuilder formId(final Long formId) {
            this.formId = formId;
            return this;
        }

        /**
         * recordId formPages 二选一必传
         * @return {@code this}.
         */
        public FormDocExportDto.FormDocExportDtoBuilder recordId(final Long recordId) {
            this.recordId = recordId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public FormDocExportDto.FormDocExportDtoBuilder formPages(final List<FormPageBo> formPages) {
            this.formPages = formPages;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public FormDocExportDto.FormDocExportDtoBuilder docTemplate(final String docTemplate) {
            this.docTemplate = docTemplate;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public FormDocExportDto.FormDocExportDtoBuilder exportType(final Integer exportType) {
            this.exportType = exportType;
            return this;
        }

        /**
         * 节点模板同时引用业务主表时，拒绝有歧义的旧字段别名。
         * @return {@code this}.
         */
        public FormDocExportDto.FormDocExportDtoBuilder validateFieldAliases(final Boolean validateFieldAliases) {
            this.validateFieldAliases = validateFieldAliases;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public FormDocExportDto.FormDocExportDtoBuilder finishCompany(final String finishCompany) {
            this.finishCompany = finishCompany;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public FormDocExportDto.FormDocExportDtoBuilder finishUser(final String finishUser) {
            this.finishUser = finishUser;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public FormDocExportDto.FormDocExportDtoBuilder declare(final String declare) {
            this.declare = declare;
            return this;
        }

        public FormDocExportDto build() {
            return new FormDocExportDto(this.shId, this.formId, this.recordId, this.formPages, this.docTemplate, this.exportType, this.validateFieldAliases, this.finishCompany, this.finishUser, this.declare);
        }

        @Override
        public String toString() {
            return "FormDocExportDto.FormDocExportDtoBuilder(shId=" + this.shId + ", formId=" + this.formId + ", recordId=" + this.recordId + ", formPages=" + this.formPages + ", docTemplate=" + this.docTemplate + ", exportType=" + this.exportType + ", validateFieldAliases=" + this.validateFieldAliases + ", finishCompany=" + this.finishCompany + ", finishUser=" + this.finishUser + ", declare=" + this.declare + ")";
        }
    }

    public static FormDocExportDto.FormDocExportDtoBuilder builder() {
        return new FormDocExportDto.FormDocExportDtoBuilder();
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getFormId() {
        return this.formId;
    }

    /**
     * recordId formPages 二选一必传
     */
    public Long getRecordId() {
        return this.recordId;
    }

    public List<FormPageBo> getFormPages() {
        return this.formPages;
    }

    public String getDocTemplate() {
        return this.docTemplate;
    }

    public Integer getExportType() {
        return this.exportType;
    }

    /**
     * 节点模板同时引用业务主表时，拒绝有歧义的旧字段别名。
     */
    public Boolean getValidateFieldAliases() {
        return this.validateFieldAliases;
    }

    public String getFinishCompany() {
        return this.finishCompany;
    }

    public String getFinishUser() {
        return this.finishUser;
    }

    public String getDeclare() {
        return this.declare;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * recordId formPages 二选一必传
     */
    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    public void setFormPages(final List<FormPageBo> formPages) {
        this.formPages = formPages;
    }

    public void setDocTemplate(final String docTemplate) {
        this.docTemplate = docTemplate;
    }

    public void setExportType(final Integer exportType) {
        this.exportType = exportType;
    }

    /**
     * 节点模板同时引用业务主表时，拒绝有歧义的旧字段别名。
     */
    public void setValidateFieldAliases(final Boolean validateFieldAliases) {
        this.validateFieldAliases = validateFieldAliases;
    }

    public void setFinishCompany(final String finishCompany) {
        this.finishCompany = finishCompany;
    }

    public void setFinishUser(final String finishUser) {
        this.finishUser = finishUser;
    }

    public void setDeclare(final String declare) {
        this.declare = declare;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FormDocExportDto)) return false;
        final FormDocExportDto other = (FormDocExportDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$exportType = this.getExportType();
        final Object other$exportType = other.getExportType();
        if (this$exportType == null ? other$exportType != null : !this$exportType.equals(other$exportType)) return false;
        final Object this$validateFieldAliases = this.getValidateFieldAliases();
        final Object other$validateFieldAliases = other.getValidateFieldAliases();
        if (this$validateFieldAliases == null ? other$validateFieldAliases != null : !this$validateFieldAliases.equals(other$validateFieldAliases)) return false;
        final Object this$formPages = this.getFormPages();
        final Object other$formPages = other.getFormPages();
        if (this$formPages == null ? other$formPages != null : !this$formPages.equals(other$formPages)) return false;
        final Object this$docTemplate = this.getDocTemplate();
        final Object other$docTemplate = other.getDocTemplate();
        if (this$docTemplate == null ? other$docTemplate != null : !this$docTemplate.equals(other$docTemplate)) return false;
        final Object this$finishCompany = this.getFinishCompany();
        final Object other$finishCompany = other.getFinishCompany();
        if (this$finishCompany == null ? other$finishCompany != null : !this$finishCompany.equals(other$finishCompany)) return false;
        final Object this$finishUser = this.getFinishUser();
        final Object other$finishUser = other.getFinishUser();
        if (this$finishUser == null ? other$finishUser != null : !this$finishUser.equals(other$finishUser)) return false;
        final Object this$declare = this.getDeclare();
        final Object other$declare = other.getDeclare();
        if (this$declare == null ? other$declare != null : !this$declare.equals(other$declare)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FormDocExportDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $exportType = this.getExportType();
        result = result * PRIME + ($exportType == null ? 43 : $exportType.hashCode());
        final Object $validateFieldAliases = this.getValidateFieldAliases();
        result = result * PRIME + ($validateFieldAliases == null ? 43 : $validateFieldAliases.hashCode());
        final Object $formPages = this.getFormPages();
        result = result * PRIME + ($formPages == null ? 43 : $formPages.hashCode());
        final Object $docTemplate = this.getDocTemplate();
        result = result * PRIME + ($docTemplate == null ? 43 : $docTemplate.hashCode());
        final Object $finishCompany = this.getFinishCompany();
        result = result * PRIME + ($finishCompany == null ? 43 : $finishCompany.hashCode());
        final Object $finishUser = this.getFinishUser();
        result = result * PRIME + ($finishUser == null ? 43 : $finishUser.hashCode());
        final Object $declare = this.getDeclare();
        result = result * PRIME + ($declare == null ? 43 : $declare.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FormDocExportDto(shId=" + this.getShId() + ", formId=" + this.getFormId() + ", recordId=" + this.getRecordId() + ", formPages=" + this.getFormPages() + ", docTemplate=" + this.getDocTemplate() + ", exportType=" + this.getExportType() + ", validateFieldAliases=" + this.getValidateFieldAliases() + ", finishCompany=" + this.getFinishCompany() + ", finishUser=" + this.getFinishUser() + ", declare=" + this.getDeclare() + ")";
    }

    public FormDocExportDto() {
    }

    public FormDocExportDto(final Integer shId, final Long formId, final Long recordId, final List<FormPageBo> formPages, final String docTemplate, final Integer exportType, final Boolean validateFieldAliases, final String finishCompany, final String finishUser, final String declare) {
        this.shId = shId;
        this.formId = formId;
        this.recordId = recordId;
        this.formPages = formPages;
        this.docTemplate = docTemplate;
        this.exportType = exportType;
        this.validateFieldAliases = validateFieldAliases;
        this.finishCompany = finishCompany;
        this.finishUser = finishUser;
        this.declare = declare;
    }
}
