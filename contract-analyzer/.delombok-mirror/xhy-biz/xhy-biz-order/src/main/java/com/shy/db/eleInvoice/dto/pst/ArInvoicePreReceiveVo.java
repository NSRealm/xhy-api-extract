package com.shy.db.eleInvoice.dto.pst;

public class ArInvoicePreReceiveVo {
    private Integer shId;
    private ArInvoicePreReceiveDto arInvoice;

    public ArInvoicePreReceiveVo() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public ArInvoicePreReceiveDto getArInvoice() {
        return this.arInvoice;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setArInvoice(final ArInvoicePreReceiveDto arInvoice) {
        this.arInvoice = arInvoice;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ArInvoicePreReceiveVo)) return false;
        final ArInvoicePreReceiveVo other = (ArInvoicePreReceiveVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$arInvoice = this.getArInvoice();
        final Object other$arInvoice = other.getArInvoice();
        if (this$arInvoice == null ? other$arInvoice != null : !this$arInvoice.equals(other$arInvoice)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ArInvoicePreReceiveVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $arInvoice = this.getArInvoice();
        result = result * PRIME + ($arInvoice == null ? 43 : $arInvoice.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ArInvoicePreReceiveVo(shId=" + this.getShId() + ", arInvoice=" + this.getArInvoice() + ")";
    }
}
