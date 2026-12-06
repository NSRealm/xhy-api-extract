package com.shy.db.eleInvoice.dto;

import com.shy.db.enums.InvoiceRetryFailTypeEnum;

/**
 * 确认开票结果：收票二维码图片地址 + 第三方发票号码（写入 zp_invoice_record.invoice_num）
 */
public class InvoiceConfirmResult {
    /**
     * 收票二维码图片 COS 地址
     */
    private String qrCodeImageUrl;
    /**
     * 发票号码（票税通等为 InvoiceListDto.invoiceNum；诺诺等为查询结果字段）
     */
    private String invoiceNum;
    /**
     * 发票状态 InvoiceStatusEnum
     */
    private Integer invoiceStatus;
    /**
     * 需要写入记录的原因/提示（如"该发票已被税局作废…"）：
     * 第三方返回的票况无法用一个状态表达时用它补充说明，由上层写入 zp_invoice_record.auto_invoice_reason 供列表展示
     */
    private String reason;
    /**
     * 处理器已确定的失败类型（仅开票失败时有值）：
     * 平台票况能直接说明"税局侧开具失败/异常"时由处理器填，上层登记重试任务时直接采用，不再解析文案。
     */
    private InvoiceRetryFailTypeEnum failKind;

    /**
     * 收票二维码图片 COS 地址
     */
    public String getQrCodeImageUrl() {
        return this.qrCodeImageUrl;
    }

    /**
     * 发票号码（票税通等为 InvoiceListDto.invoiceNum；诺诺等为查询结果字段）
     */
    public String getInvoiceNum() {
        return this.invoiceNum;
    }

    /**
     * 发票状态 InvoiceStatusEnum
     */
    public Integer getInvoiceStatus() {
        return this.invoiceStatus;
    }

    /**
     * 需要写入记录的原因/提示（如"该发票已被税局作废…"）：
     * 第三方返回的票况无法用一个状态表达时用它补充说明，由上层写入 zp_invoice_record.auto_invoice_reason 供列表展示
     */
    public String getReason() {
        return this.reason;
    }

    /**
     * 处理器已确定的失败类型（仅开票失败时有值）：
     * 平台票况能直接说明"税局侧开具失败/异常"时由处理器填，上层登记重试任务时直接采用，不再解析文案。
     */
    public InvoiceRetryFailTypeEnum getFailKind() {
        return this.failKind;
    }

    /**
     * 收票二维码图片 COS 地址
     */
    public void setQrCodeImageUrl(final String qrCodeImageUrl) {
        this.qrCodeImageUrl = qrCodeImageUrl;
    }

    /**
     * 发票号码（票税通等为 InvoiceListDto.invoiceNum；诺诺等为查询结果字段）
     */
    public void setInvoiceNum(final String invoiceNum) {
        this.invoiceNum = invoiceNum;
    }

    /**
     * 发票状态 InvoiceStatusEnum
     */
    public void setInvoiceStatus(final Integer invoiceStatus) {
        this.invoiceStatus = invoiceStatus;
    }

    /**
     * 需要写入记录的原因/提示（如"该发票已被税局作废…"）：
     * 第三方返回的票况无法用一个状态表达时用它补充说明，由上层写入 zp_invoice_record.auto_invoice_reason 供列表展示
     */
    public void setReason(final String reason) {
        this.reason = reason;
    }

    /**
     * 处理器已确定的失败类型（仅开票失败时有值）：
     * 平台票况能直接说明"税局侧开具失败/异常"时由处理器填，上层登记重试任务时直接采用，不再解析文案。
     */
    public void setFailKind(final InvoiceRetryFailTypeEnum failKind) {
        this.failKind = failKind;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof InvoiceConfirmResult)) return false;
        final InvoiceConfirmResult other = (InvoiceConfirmResult) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$invoiceStatus = this.getInvoiceStatus();
        final Object other$invoiceStatus = other.getInvoiceStatus();
        if (this$invoiceStatus == null ? other$invoiceStatus != null : !this$invoiceStatus.equals(other$invoiceStatus)) return false;
        final Object this$qrCodeImageUrl = this.getQrCodeImageUrl();
        final Object other$qrCodeImageUrl = other.getQrCodeImageUrl();
        if (this$qrCodeImageUrl == null ? other$qrCodeImageUrl != null : !this$qrCodeImageUrl.equals(other$qrCodeImageUrl)) return false;
        final Object this$invoiceNum = this.getInvoiceNum();
        final Object other$invoiceNum = other.getInvoiceNum();
        if (this$invoiceNum == null ? other$invoiceNum != null : !this$invoiceNum.equals(other$invoiceNum)) return false;
        final Object this$reason = this.getReason();
        final Object other$reason = other.getReason();
        if (this$reason == null ? other$reason != null : !this$reason.equals(other$reason)) return false;
        final Object this$failKind = this.getFailKind();
        final Object other$failKind = other.getFailKind();
        if (this$failKind == null ? other$failKind != null : !this$failKind.equals(other$failKind)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof InvoiceConfirmResult;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $invoiceStatus = this.getInvoiceStatus();
        result = result * PRIME + ($invoiceStatus == null ? 43 : $invoiceStatus.hashCode());
        final Object $qrCodeImageUrl = this.getQrCodeImageUrl();
        result = result * PRIME + ($qrCodeImageUrl == null ? 43 : $qrCodeImageUrl.hashCode());
        final Object $invoiceNum = this.getInvoiceNum();
        result = result * PRIME + ($invoiceNum == null ? 43 : $invoiceNum.hashCode());
        final Object $reason = this.getReason();
        result = result * PRIME + ($reason == null ? 43 : $reason.hashCode());
        final Object $failKind = this.getFailKind();
        result = result * PRIME + ($failKind == null ? 43 : $failKind.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "InvoiceConfirmResult(qrCodeImageUrl=" + this.getQrCodeImageUrl() + ", invoiceNum=" + this.getInvoiceNum() + ", invoiceStatus=" + this.getInvoiceStatus() + ", reason=" + this.getReason() + ", failKind=" + this.getFailKind() + ")";
    }

    public InvoiceConfirmResult() {
    }

    public InvoiceConfirmResult(final String qrCodeImageUrl, final String invoiceNum, final Integer invoiceStatus, final String reason, final InvoiceRetryFailTypeEnum failKind) {
        this.qrCodeImageUrl = qrCodeImageUrl;
        this.invoiceNum = invoiceNum;
        this.invoiceStatus = invoiceStatus;
        this.reason = reason;
        this.failKind = failKind;
    }
}
