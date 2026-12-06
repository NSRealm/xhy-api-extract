package com.shy.common.entity;

/**
 * @author lxl
 * @Description 编号规则选项对应值
 * @createTime 2025年05月07日 10:23:00
 */
public class NoRuleOptionValue {
    private Integer id;
    private String value;

    public NoRuleOptionValue() {
    }

    public Integer getId() {
        return this.id;
    }

    public String getValue() {
        return this.value;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setValue(final String value) {
        this.value = value;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof NoRuleOptionValue)) return false;
        final NoRuleOptionValue other = (NoRuleOptionValue) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$value = this.getValue();
        final Object other$value = other.getValue();
        if (this$value == null ? other$value != null : !this$value.equals(other$value)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof NoRuleOptionValue;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $value = this.getValue();
        result = result * PRIME + ($value == null ? 43 : $value.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "NoRuleOptionValue(id=" + this.getId() + ", value=" + this.getValue() + ")";
    }
}
