package com.shy.common.entity;

/**
 * @author lxl
 * @Description
 * @createTime 2025年05月13日 11:45:00
 */
public class RegionSelection {
    private Integer id;
    private String codeValue;
    private String label;
    private Integer len;

    public RegionSelection() {
    }

    public Integer getId() {
        return this.id;
    }

    public String getCodeValue() {
        return this.codeValue;
    }

    public String getLabel() {
        return this.label;
    }

    public Integer getLen() {
        return this.len;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setCodeValue(final String codeValue) {
        this.codeValue = codeValue;
    }

    public void setLabel(final String label) {
        this.label = label;
    }

    public void setLen(final Integer len) {
        this.len = len;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof RegionSelection)) return false;
        final RegionSelection other = (RegionSelection) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$len = this.getLen();
        final Object other$len = other.getLen();
        if (this$len == null ? other$len != null : !this$len.equals(other$len)) return false;
        final Object this$codeValue = this.getCodeValue();
        final Object other$codeValue = other.getCodeValue();
        if (this$codeValue == null ? other$codeValue != null : !this$codeValue.equals(other$codeValue)) return false;
        final Object this$label = this.getLabel();
        final Object other$label = other.getLabel();
        if (this$label == null ? other$label != null : !this$label.equals(other$label)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof RegionSelection;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $len = this.getLen();
        result = result * PRIME + ($len == null ? 43 : $len.hashCode());
        final Object $codeValue = this.getCodeValue();
        result = result * PRIME + ($codeValue == null ? 43 : $codeValue.hashCode());
        final Object $label = this.getLabel();
        result = result * PRIME + ($label == null ? 43 : $label.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "RegionSelection(id=" + this.getId() + ", codeValue=" + this.getCodeValue() + ", label=" + this.getLabel() + ", len=" + this.getLen() + ")";
    }
}
