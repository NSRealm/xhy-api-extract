package com.shy.db.eleInvoice.dto;

public class InvoiceTypeDto {
    private String invoiceTypeNo;
    private String invoiceTypeName;

    public InvoiceTypeDto() {
    }

    public String getInvoiceTypeNo() {
        return this.invoiceTypeNo;
    }

    public String getInvoiceTypeName() {
        return this.invoiceTypeName;
    }

    public void setInvoiceTypeNo(final String invoiceTypeNo) {
        this.invoiceTypeNo = invoiceTypeNo;
    }

    public void setInvoiceTypeName(final String invoiceTypeName) {
        this.invoiceTypeName = invoiceTypeName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof InvoiceTypeDto)) return false;
        final InvoiceTypeDto other = (InvoiceTypeDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$invoiceTypeNo = this.getInvoiceTypeNo();
        final Object other$invoiceTypeNo = other.getInvoiceTypeNo();
        if (this$invoiceTypeNo == null ? other$invoiceTypeNo != null : !this$invoiceTypeNo.equals(other$invoiceTypeNo)) return false;
        final Object this$invoiceTypeName = this.getInvoiceTypeName();
        final Object other$invoiceTypeName = other.getInvoiceTypeName();
        if (this$invoiceTypeName == null ? other$invoiceTypeName != null : !this$invoiceTypeName.equals(other$invoiceTypeName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof InvoiceTypeDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $invoiceTypeNo = this.getInvoiceTypeNo();
        result = result * PRIME + ($invoiceTypeNo == null ? 43 : $invoiceTypeNo.hashCode());
        final Object $invoiceTypeName = this.getInvoiceTypeName();
        result = result * PRIME + ($invoiceTypeName == null ? 43 : $invoiceTypeName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "InvoiceTypeDto(invoiceTypeNo=" + this.getInvoiceTypeNo() + ", invoiceTypeName=" + this.getInvoiceTypeName() + ")";
    }
}
