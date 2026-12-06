package com.shy.common.vo;

public class FieldSearchVo {
    private String fieldKey;
    private String fieldValue;
    //是否模糊匹配
    private boolean canVague;

    public FieldSearchVo() {
    }

    public String getFieldKey() {
        return this.fieldKey;
    }

    public String getFieldValue() {
        return this.fieldValue;
    }

    public boolean isCanVague() {
        return this.canVague;
    }

    public void setFieldKey(final String fieldKey) {
        this.fieldKey = fieldKey;
    }

    public void setFieldValue(final String fieldValue) {
        this.fieldValue = fieldValue;
    }

    public void setCanVague(final boolean canVague) {
        this.canVague = canVague;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FieldSearchVo)) return false;
        final FieldSearchVo other = (FieldSearchVo) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.isCanVague() != other.isCanVague()) return false;
        final Object this$fieldKey = this.getFieldKey();
        final Object other$fieldKey = other.getFieldKey();
        if (this$fieldKey == null ? other$fieldKey != null : !this$fieldKey.equals(other$fieldKey)) return false;
        final Object this$fieldValue = this.getFieldValue();
        final Object other$fieldValue = other.getFieldValue();
        if (this$fieldValue == null ? other$fieldValue != null : !this$fieldValue.equals(other$fieldValue)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FieldSearchVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + (this.isCanVague() ? 79 : 97);
        final Object $fieldKey = this.getFieldKey();
        result = result * PRIME + ($fieldKey == null ? 43 : $fieldKey.hashCode());
        final Object $fieldValue = this.getFieldValue();
        result = result * PRIME + ($fieldValue == null ? 43 : $fieldValue.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FieldSearchVo(fieldKey=" + this.getFieldKey() + ", fieldValue=" + this.getFieldValue() + ", canVague=" + this.isCanVague() + ")";
    }
}
