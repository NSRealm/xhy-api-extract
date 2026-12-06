package com.shy.common.vo;

import com.shy.common.bo.FormFieldBo;
import java.util.List;

/**
 * @author lxl
 * @Description 动态表单带字段答案vo
 * @createTime 2024年06月19日 12:07:00
 */
public class FormFields {
        private Long formId;
        private List<FormFieldBo> fieldList;


        public static class FormFieldsBuilder {
                private Long formId;
                private List<FormFieldBo> fieldList;

                FormFieldsBuilder() {
                }

                /**
                 * @return {@code this}.
                 */
                public FormFields.FormFieldsBuilder formId(final Long formId) {
                        this.formId = formId;
                        return this;
                }

                /**
                 * @return {@code this}.
                 */
                public FormFields.FormFieldsBuilder fieldList(final List<FormFieldBo> fieldList) {
                        this.fieldList = fieldList;
                        return this;
                }

                public FormFields build() {
                        return new FormFields(this.formId, this.fieldList);
                }

                @Override
                public String toString() {
                        return "FormFields.FormFieldsBuilder(formId=" + this.formId + ", fieldList=" + this.fieldList + ")";
                }
        }

        public static FormFields.FormFieldsBuilder builder() {
                return new FormFields.FormFieldsBuilder();
        }

        public Long getFormId() {
                return this.formId;
        }

        public List<FormFieldBo> getFieldList() {
                return this.fieldList;
        }

        public void setFormId(final Long formId) {
                this.formId = formId;
        }

        public void setFieldList(final List<FormFieldBo> fieldList) {
                this.fieldList = fieldList;
        }

        @Override
        public boolean equals(final Object o) {
                if (o == this) return true;
                if (!(o instanceof FormFields)) return false;
                final FormFields other = (FormFields) o;
                if (!other.canEqual((Object) this)) return false;
                final Object this$formId = this.getFormId();
                final Object other$formId = other.getFormId();
                if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
                final Object this$fieldList = this.getFieldList();
                final Object other$fieldList = other.getFieldList();
                if (this$fieldList == null ? other$fieldList != null : !this$fieldList.equals(other$fieldList)) return false;
                return true;
        }

        protected boolean canEqual(final Object other) {
                return other instanceof FormFields;
        }

        @Override
        public int hashCode() {
                final int PRIME = 59;
                int result = 1;
                final Object $formId = this.getFormId();
                result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
                final Object $fieldList = this.getFieldList();
                result = result * PRIME + ($fieldList == null ? 43 : $fieldList.hashCode());
                return result;
        }

        @Override
        public String toString() {
                return "FormFields(formId=" + this.getFormId() + ", fieldList=" + this.getFieldList() + ")";
        }

        public FormFields(final Long formId, final List<FormFieldBo> fieldList) {
                this.formId = formId;
                this.fieldList = fieldList;
        }

        public FormFields() {
        }
}
