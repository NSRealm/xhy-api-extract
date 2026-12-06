package com.shy.db.bo;

import com.alibaba.excel.annotation.ExcelProperty;
import javax.persistence.Transient;
import java.math.BigDecimal;

public class InvoiceOperateLogExportBo {
    @ExcelProperty("发票记录ID")
    private Long invoiceRecordId;
    @ExcelProperty("订单ID")
    private Long orderId;
    @ExcelProperty("订单编号")
    private String outTradeNo;
    @ExcelProperty("发票抬头")
    private String invoiceHeader;
    @ExcelProperty("发票金额")
    private BigDecimal invoiceValue;
    @ExcelProperty("操作类型")
    private String optType;
    @ExcelProperty("操作结果")
    private String optStatus;
    @ExcelProperty("操作人")
    private String optUserName;
    @ExcelProperty("操作时间")
    private String optTime;
    /**
     * 失败/结果说明：失败原因，或红冲成功的红字发票号；历史记录与成功记录为空
     */
    @ExcelProperty("失败原因")
    private String reason;

    public InvoiceOperateLogExportBo() {
    }

    public Long getInvoiceRecordId() {
        return this.invoiceRecordId;
    }

    public Long getOrderId() {
        return this.orderId;
    }

    public String getOutTradeNo() {
        return this.outTradeNo;
    }

    public String getInvoiceHeader() {
        return this.invoiceHeader;
    }

    public BigDecimal getInvoiceValue() {
        return this.invoiceValue;
    }

    public String getOptType() {
        return this.optType;
    }

    public String getOptStatus() {
        return this.optStatus;
    }

    public String getOptUserName() {
        return this.optUserName;
    }

    public String getOptTime() {
        return this.optTime;
    }

    /**
     * 失败/结果说明：失败原因，或红冲成功的红字发票号；历史记录与成功记录为空
     */
    public String getReason() {
        return this.reason;
    }

    public void setInvoiceRecordId(final Long invoiceRecordId) {
        this.invoiceRecordId = invoiceRecordId;
    }

    public void setOrderId(final Long orderId) {
        this.orderId = orderId;
    }

    public void setOutTradeNo(final String outTradeNo) {
        this.outTradeNo = outTradeNo;
    }

    public void setInvoiceHeader(final String invoiceHeader) {
        this.invoiceHeader = invoiceHeader;
    }

    public void setInvoiceValue(final BigDecimal invoiceValue) {
        this.invoiceValue = invoiceValue;
    }

    public void setOptType(final String optType) {
        this.optType = optType;
    }

    public void setOptStatus(final String optStatus) {
        this.optStatus = optStatus;
    }

    public void setOptUserName(final String optUserName) {
        this.optUserName = optUserName;
    }

    public void setOptTime(final String optTime) {
        this.optTime = optTime;
    }

    /**
     * 失败/结果说明：失败原因，或红冲成功的红字发票号；历史记录与成功记录为空
     */
    public void setReason(final String reason) {
        this.reason = reason;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof InvoiceOperateLogExportBo)) return false;
        final InvoiceOperateLogExportBo other = (InvoiceOperateLogExportBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$invoiceRecordId = this.getInvoiceRecordId();
        final Object other$invoiceRecordId = other.getInvoiceRecordId();
        if (this$invoiceRecordId == null ? other$invoiceRecordId != null : !this$invoiceRecordId.equals(other$invoiceRecordId)) return false;
        final Object this$orderId = this.getOrderId();
        final Object other$orderId = other.getOrderId();
        if (this$orderId == null ? other$orderId != null : !this$orderId.equals(other$orderId)) return false;
        final Object this$outTradeNo = this.getOutTradeNo();
        final Object other$outTradeNo = other.getOutTradeNo();
        if (this$outTradeNo == null ? other$outTradeNo != null : !this$outTradeNo.equals(other$outTradeNo)) return false;
        final Object this$invoiceHeader = this.getInvoiceHeader();
        final Object other$invoiceHeader = other.getInvoiceHeader();
        if (this$invoiceHeader == null ? other$invoiceHeader != null : !this$invoiceHeader.equals(other$invoiceHeader)) return false;
        final Object this$invoiceValue = this.getInvoiceValue();
        final Object other$invoiceValue = other.getInvoiceValue();
        if (this$invoiceValue == null ? other$invoiceValue != null : !this$invoiceValue.equals(other$invoiceValue)) return false;
        final Object this$optType = this.getOptType();
        final Object other$optType = other.getOptType();
        if (this$optType == null ? other$optType != null : !this$optType.equals(other$optType)) return false;
        final Object this$optStatus = this.getOptStatus();
        final Object other$optStatus = other.getOptStatus();
        if (this$optStatus == null ? other$optStatus != null : !this$optStatus.equals(other$optStatus)) return false;
        final Object this$optUserName = this.getOptUserName();
        final Object other$optUserName = other.getOptUserName();
        if (this$optUserName == null ? other$optUserName != null : !this$optUserName.equals(other$optUserName)) return false;
        final Object this$optTime = this.getOptTime();
        final Object other$optTime = other.getOptTime();
        if (this$optTime == null ? other$optTime != null : !this$optTime.equals(other$optTime)) return false;
        final Object this$reason = this.getReason();
        final Object other$reason = other.getReason();
        if (this$reason == null ? other$reason != null : !this$reason.equals(other$reason)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof InvoiceOperateLogExportBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $invoiceRecordId = this.getInvoiceRecordId();
        result = result * PRIME + ($invoiceRecordId == null ? 43 : $invoiceRecordId.hashCode());
        final Object $orderId = this.getOrderId();
        result = result * PRIME + ($orderId == null ? 43 : $orderId.hashCode());
        final Object $outTradeNo = this.getOutTradeNo();
        result = result * PRIME + ($outTradeNo == null ? 43 : $outTradeNo.hashCode());
        final Object $invoiceHeader = this.getInvoiceHeader();
        result = result * PRIME + ($invoiceHeader == null ? 43 : $invoiceHeader.hashCode());
        final Object $invoiceValue = this.getInvoiceValue();
        result = result * PRIME + ($invoiceValue == null ? 43 : $invoiceValue.hashCode());
        final Object $optType = this.getOptType();
        result = result * PRIME + ($optType == null ? 43 : $optType.hashCode());
        final Object $optStatus = this.getOptStatus();
        result = result * PRIME + ($optStatus == null ? 43 : $optStatus.hashCode());
        final Object $optUserName = this.getOptUserName();
        result = result * PRIME + ($optUserName == null ? 43 : $optUserName.hashCode());
        final Object $optTime = this.getOptTime();
        result = result * PRIME + ($optTime == null ? 43 : $optTime.hashCode());
        final Object $reason = this.getReason();
        result = result * PRIME + ($reason == null ? 43 : $reason.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "InvoiceOperateLogExportBo(invoiceRecordId=" + this.getInvoiceRecordId() + ", orderId=" + this.getOrderId() + ", outTradeNo=" + this.getOutTradeNo() + ", invoiceHeader=" + this.getInvoiceHeader() + ", invoiceValue=" + this.getInvoiceValue() + ", optType=" + this.getOptType() + ", optStatus=" + this.getOptStatus() + ", optUserName=" + this.getOptUserName() + ", optTime=" + this.getOptTime() + ", reason=" + this.getReason() + ")";
    }
}
