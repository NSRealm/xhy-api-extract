package com.es.entity.es.member;

import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;
import org.springframework.data.elasticsearch.annotations.MultiField;
import org.springframework.data.elasticsearch.annotations.InnerField;

/**
 * ES会员动态字段实体类
 * 用于存储动态表单的字段答案
 */
public class EsMemberField {
    /**
     * 字段名称
     */
    @Field(type = FieldType.Keyword)
    private String fieldName;
    /**
     * 字段值
     */
    @MultiField(mainField = @Field(type = FieldType.Text, analyzer = "ik_max_word"), otherFields = {@InnerField(suffix = "keyword", type = FieldType.Keyword, ignoreAbove = 256)})
    private String value;


    public static class EsMemberFieldBuilder {
        private String fieldName;
        private String value;

        EsMemberFieldBuilder() {
        }

        /**
         * 字段名称
         * @return {@code this}.
         */
        public EsMemberField.EsMemberFieldBuilder fieldName(final String fieldName) {
            this.fieldName = fieldName;
            return this;
        }

        /**
         * 字段值
         * @return {@code this}.
         */
        public EsMemberField.EsMemberFieldBuilder value(final String value) {
            this.value = value;
            return this;
        }

        public EsMemberField build() {
            return new EsMemberField(this.fieldName, this.value);
        }

        @Override
        public String toString() {
            return "EsMemberField.EsMemberFieldBuilder(fieldName=" + this.fieldName + ", value=" + this.value + ")";
        }
    }

    public static EsMemberField.EsMemberFieldBuilder builder() {
        return new EsMemberField.EsMemberFieldBuilder();
    }

    /**
     * 字段名称
     */
    public String getFieldName() {
        return this.fieldName;
    }

    /**
     * 字段值
     */
    public String getValue() {
        return this.value;
    }

    /**
     * 字段名称
     */
    public void setFieldName(final String fieldName) {
        this.fieldName = fieldName;
    }

    /**
     * 字段值
     */
    public void setValue(final String value) {
        this.value = value;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof EsMemberField)) return false;
        final EsMemberField other = (EsMemberField) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$fieldName = this.getFieldName();
        final Object other$fieldName = other.getFieldName();
        if (this$fieldName == null ? other$fieldName != null : !this$fieldName.equals(other$fieldName)) return false;
        final Object this$value = this.getValue();
        final Object other$value = other.getValue();
        if (this$value == null ? other$value != null : !this$value.equals(other$value)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof EsMemberField;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $fieldName = this.getFieldName();
        result = result * PRIME + ($fieldName == null ? 43 : $fieldName.hashCode());
        final Object $value = this.getValue();
        result = result * PRIME + ($value == null ? 43 : $value.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "EsMemberField(fieldName=" + this.getFieldName() + ", value=" + this.getValue() + ")";
    }

    public EsMemberField(final String fieldName, final String value) {
        this.fieldName = fieldName;
        this.value = value;
    }

    public EsMemberField() {
    }
}
