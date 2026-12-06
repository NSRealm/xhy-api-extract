package com.shy.db.eleInvoice.dto.pst;

public class InvoiceCommonDataVo {
    private String taxNo;
    private String taxName;

    public InvoiceCommonDataVo() {
    }

    public String getTaxNo() {
        return this.taxNo;
    }

    public String getTaxName() {
        return this.taxName;
    }

    public void setTaxNo(final String taxNo) {
        this.taxNo = taxNo;
    }

    public void setTaxName(final String taxName) {
        this.taxName = taxName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof InvoiceCommonDataVo)) return false;
        final InvoiceCommonDataVo other = (InvoiceCommonDataVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$taxNo = this.getTaxNo();
        final Object other$taxNo = other.getTaxNo();
        if (this$taxNo == null ? other$taxNo != null : !this$taxNo.equals(other$taxNo)) return false;
        final Object this$taxName = this.getTaxName();
        final Object other$taxName = other.getTaxName();
        if (this$taxName == null ? other$taxName != null : !this$taxName.equals(other$taxName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof InvoiceCommonDataVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $taxNo = this.getTaxNo();
        result = result * PRIME + ($taxNo == null ? 43 : $taxNo.hashCode());
        final Object $taxName = this.getTaxName();
        result = result * PRIME + ($taxName == null ? 43 : $taxName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "InvoiceCommonDataVo(taxNo=" + this.getTaxNo() + ", taxName=" + this.getTaxName() + ")";
    }
}
