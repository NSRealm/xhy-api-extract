package com.shy.db.vo;

import java.util.List;

/**
 * 订单详情（含明细列表及订单摘要信息）
 */
public class PayNotifyOrderDetailVo {
    private List<?> list;
    /**
     * 订单编号
     */
    private String outTradeNo;
    /**
     * 开票状态，与订单列表 invoiceStatus 语义一致
     */
    private Integer invoiceStatus;
    /**
     * 订单备注
     */
    private String note;

    public PayNotifyOrderDetailVo() {
    }

    public List<?> getList() {
        return this.list;
    }

    /**
     * 订单编号
     */
    public String getOutTradeNo() {
        return this.outTradeNo;
    }

    /**
     * 开票状态，与订单列表 invoiceStatus 语义一致
     */
    public Integer getInvoiceStatus() {
        return this.invoiceStatus;
    }

    /**
     * 订单备注
     */
    public String getNote() {
        return this.note;
    }

    public void setList(final List<?> list) {
        this.list = list;
    }

    /**
     * 订单编号
     */
    public void setOutTradeNo(final String outTradeNo) {
        this.outTradeNo = outTradeNo;
    }

    /**
     * 开票状态，与订单列表 invoiceStatus 语义一致
     */
    public void setInvoiceStatus(final Integer invoiceStatus) {
        this.invoiceStatus = invoiceStatus;
    }

    /**
     * 订单备注
     */
    public void setNote(final String note) {
        this.note = note;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PayNotifyOrderDetailVo)) return false;
        final PayNotifyOrderDetailVo other = (PayNotifyOrderDetailVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$invoiceStatus = this.getInvoiceStatus();
        final Object other$invoiceStatus = other.getInvoiceStatus();
        if (this$invoiceStatus == null ? other$invoiceStatus != null : !this$invoiceStatus.equals(other$invoiceStatus)) return false;
        final Object this$list = this.getList();
        final Object other$list = other.getList();
        if (this$list == null ? other$list != null : !this$list.equals(other$list)) return false;
        final Object this$outTradeNo = this.getOutTradeNo();
        final Object other$outTradeNo = other.getOutTradeNo();
        if (this$outTradeNo == null ? other$outTradeNo != null : !this$outTradeNo.equals(other$outTradeNo)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PayNotifyOrderDetailVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $invoiceStatus = this.getInvoiceStatus();
        result = result * PRIME + ($invoiceStatus == null ? 43 : $invoiceStatus.hashCode());
        final Object $list = this.getList();
        result = result * PRIME + ($list == null ? 43 : $list.hashCode());
        final Object $outTradeNo = this.getOutTradeNo();
        result = result * PRIME + ($outTradeNo == null ? 43 : $outTradeNo.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PayNotifyOrderDetailVo(list=" + this.getList() + ", outTradeNo=" + this.getOutTradeNo() + ", invoiceStatus=" + this.getInvoiceStatus() + ", note=" + this.getNote() + ")";
    }
}
