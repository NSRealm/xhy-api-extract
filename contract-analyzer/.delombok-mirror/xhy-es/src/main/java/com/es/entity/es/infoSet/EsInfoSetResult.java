package com.es.entity.es.infoSet;

import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

@Document(indexName = "#{@esAttribute.getInfoSetShardIndex()}")
public class EsInfoSetResult {
    @Field(type = FieldType.Keyword)
    private String fieldKey;
    @Field(type = FieldType.Keyword)
    private String fieldValue;
    @Field(type = FieldType.Text)
    private String fieldValueText;
    @Field(type = FieldType.Double)
    private Double fieldValueNum;

    public static Double toFieldValueNum(String fieldValue) {
        if (fieldValue == null || fieldValue.trim().isEmpty()) {
            return null;
        }
        try {
            return Double.parseDouble(fieldValue.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }


    public static class EsInfoSetResultBuilder {
        private String fieldKey;
        private String fieldValue;
        private String fieldValueText;
        private Double fieldValueNum;

        EsInfoSetResultBuilder() {
        }

        /**
         * @return {@code this}.
         */
        public EsInfoSetResult.EsInfoSetResultBuilder fieldKey(final String fieldKey) {
            this.fieldKey = fieldKey;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public EsInfoSetResult.EsInfoSetResultBuilder fieldValue(final String fieldValue) {
            this.fieldValue = fieldValue;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public EsInfoSetResult.EsInfoSetResultBuilder fieldValueText(final String fieldValueText) {
            this.fieldValueText = fieldValueText;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public EsInfoSetResult.EsInfoSetResultBuilder fieldValueNum(final Double fieldValueNum) {
            this.fieldValueNum = fieldValueNum;
            return this;
        }

        public EsInfoSetResult build() {
            return new EsInfoSetResult(this.fieldKey, this.fieldValue, this.fieldValueText, this.fieldValueNum);
        }

        @Override
        public String toString() {
            return "EsInfoSetResult.EsInfoSetResultBuilder(fieldKey=" + this.fieldKey + ", fieldValue=" + this.fieldValue + ", fieldValueText=" + this.fieldValueText + ", fieldValueNum=" + this.fieldValueNum + ")";
        }
    }

    public static EsInfoSetResult.EsInfoSetResultBuilder builder() {
        return new EsInfoSetResult.EsInfoSetResultBuilder();
    }

    public String getFieldKey() {
        return this.fieldKey;
    }

    public String getFieldValue() {
        return this.fieldValue;
    }

    public String getFieldValueText() {
        return this.fieldValueText;
    }

    public Double getFieldValueNum() {
        return this.fieldValueNum;
    }

    public void setFieldKey(final String fieldKey) {
        this.fieldKey = fieldKey;
    }

    public void setFieldValue(final String fieldValue) {
        this.fieldValue = fieldValue;
    }

    public void setFieldValueText(final String fieldValueText) {
        this.fieldValueText = fieldValueText;
    }

    public void setFieldValueNum(final Double fieldValueNum) {
        this.fieldValueNum = fieldValueNum;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof EsInfoSetResult)) return false;
        final EsInfoSetResult other = (EsInfoSetResult) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$fieldValueNum = this.getFieldValueNum();
        final Object other$fieldValueNum = other.getFieldValueNum();
        if (this$fieldValueNum == null ? other$fieldValueNum != null : !this$fieldValueNum.equals(other$fieldValueNum)) return false;
        final Object this$fieldKey = this.getFieldKey();
        final Object other$fieldKey = other.getFieldKey();
        if (this$fieldKey == null ? other$fieldKey != null : !this$fieldKey.equals(other$fieldKey)) return false;
        final Object this$fieldValue = this.getFieldValue();
        final Object other$fieldValue = other.getFieldValue();
        if (this$fieldValue == null ? other$fieldValue != null : !this$fieldValue.equals(other$fieldValue)) return false;
        final Object this$fieldValueText = this.getFieldValueText();
        final Object other$fieldValueText = other.getFieldValueText();
        if (this$fieldValueText == null ? other$fieldValueText != null : !this$fieldValueText.equals(other$fieldValueText)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof EsInfoSetResult;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $fieldValueNum = this.getFieldValueNum();
        result = result * PRIME + ($fieldValueNum == null ? 43 : $fieldValueNum.hashCode());
        final Object $fieldKey = this.getFieldKey();
        result = result * PRIME + ($fieldKey == null ? 43 : $fieldKey.hashCode());
        final Object $fieldValue = this.getFieldValue();
        result = result * PRIME + ($fieldValue == null ? 43 : $fieldValue.hashCode());
        final Object $fieldValueText = this.getFieldValueText();
        result = result * PRIME + ($fieldValueText == null ? 43 : $fieldValueText.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "EsInfoSetResult(fieldKey=" + this.getFieldKey() + ", fieldValue=" + this.getFieldValue() + ", fieldValueText=" + this.getFieldValueText() + ", fieldValueNum=" + this.getFieldValueNum() + ")";
    }

    public EsInfoSetResult(final String fieldKey, final String fieldValue, final String fieldValueText, final Double fieldValueNum) {
        this.fieldKey = fieldKey;
        this.fieldValue = fieldValue;
        this.fieldValueText = fieldValueText;
        this.fieldValueNum = fieldValueNum;
    }

    public EsInfoSetResult() {
    }
}
