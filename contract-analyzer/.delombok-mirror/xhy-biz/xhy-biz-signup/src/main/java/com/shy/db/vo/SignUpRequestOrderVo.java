package com.shy.db.vo;

import com.shy.db.util.PayResultDescriptions;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author lxl
 * @Description 报名订单vo
 * @createTime 2023年12月15日 11:58:00
 */
public class SignUpRequestOrderVo {
    private Date registrationTime;
    private String companyName;
    private String username;
    private String feeInfo;
    /**
     * 订单提交时支付金额
     */
    private BigDecimal totalFee = BigDecimal.ZERO;
    /**
     * 订单金额，既票种金额
     */
    private BigDecimal orderFee = BigDecimal.ZERO;
    /**
     * 退款金额
     */
    private BigDecimal refundFee = BigDecimal.ZERO;
    private Integer payStatus;
    private Integer refundStatus = 0;
    private Integer cancelStatus;
    private Integer auditStatus;
    private Integer payType = 4;
    private Long invoiceId;
    private Integer invoice;
    private Integer payId;
    private Boolean groupDiscountOrder;

    public String getPayResult() {
        return PayResultDescriptions.describe(payType, refundStatus, payStatus, totalFee, getOfflinePayed() ? 0 : 1);
    }

    public Integer getInvoice() {
        return invoice == null ? -1 : invoice;
    }

    public boolean getOfflinePayed() {
        return payType == 3 && payStatus == 0;
    }

    /**
     * @deprecated 请使用 {@link PayResultDescriptions#describe}
     */
    @Deprecated
    public static String getPayResult(Integer payType, Integer refundStatus, Integer payStatus, BigDecimal totalFee, Integer offlinePayed) {
        return PayResultDescriptions.describe(payType, refundStatus, payStatus, totalFee, offlinePayed == null ? 1 : offlinePayed);
    }

    public SignUpRequestOrderVo() {
    }

    public Date getRegistrationTime() {
        return this.registrationTime;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getUsername() {
        return this.username;
    }

    public String getFeeInfo() {
        return this.feeInfo;
    }

    /**
     * 订单提交时支付金额
     */
    public BigDecimal getTotalFee() {
        return this.totalFee;
    }

    /**
     * 订单金额，既票种金额
     */
    public BigDecimal getOrderFee() {
        return this.orderFee;
    }

    /**
     * 退款金额
     */
    public BigDecimal getRefundFee() {
        return this.refundFee;
    }

    public Integer getPayStatus() {
        return this.payStatus;
    }

    public Integer getRefundStatus() {
        return this.refundStatus;
    }

    public Integer getCancelStatus() {
        return this.cancelStatus;
    }

    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    public Integer getPayType() {
        return this.payType;
    }

    public Long getInvoiceId() {
        return this.invoiceId;
    }

    public Integer getPayId() {
        return this.payId;
    }

    public Boolean getGroupDiscountOrder() {
        return this.groupDiscountOrder;
    }

    public void setRegistrationTime(final Date registrationTime) {
        this.registrationTime = registrationTime;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setFeeInfo(final String feeInfo) {
        this.feeInfo = feeInfo;
    }

    /**
     * 订单提交时支付金额
     */
    public void setTotalFee(final BigDecimal totalFee) {
        this.totalFee = totalFee;
    }

    /**
     * 订单金额，既票种金额
     */
    public void setOrderFee(final BigDecimal orderFee) {
        this.orderFee = orderFee;
    }

    /**
     * 退款金额
     */
    public void setRefundFee(final BigDecimal refundFee) {
        this.refundFee = refundFee;
    }

    public void setPayStatus(final Integer payStatus) {
        this.payStatus = payStatus;
    }

    public void setRefundStatus(final Integer refundStatus) {
        this.refundStatus = refundStatus;
    }

    public void setCancelStatus(final Integer cancelStatus) {
        this.cancelStatus = cancelStatus;
    }

    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public void setPayType(final Integer payType) {
        this.payType = payType;
    }

    public void setInvoiceId(final Long invoiceId) {
        this.invoiceId = invoiceId;
    }

    public void setInvoice(final Integer invoice) {
        this.invoice = invoice;
    }

    public void setPayId(final Integer payId) {
        this.payId = payId;
    }

    public void setGroupDiscountOrder(final Boolean groupDiscountOrder) {
        this.groupDiscountOrder = groupDiscountOrder;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SignUpRequestOrderVo)) return false;
        final SignUpRequestOrderVo other = (SignUpRequestOrderVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$payStatus = this.getPayStatus();
        final Object other$payStatus = other.getPayStatus();
        if (this$payStatus == null ? other$payStatus != null : !this$payStatus.equals(other$payStatus)) return false;
        final Object this$refundStatus = this.getRefundStatus();
        final Object other$refundStatus = other.getRefundStatus();
        if (this$refundStatus == null ? other$refundStatus != null : !this$refundStatus.equals(other$refundStatus)) return false;
        final Object this$cancelStatus = this.getCancelStatus();
        final Object other$cancelStatus = other.getCancelStatus();
        if (this$cancelStatus == null ? other$cancelStatus != null : !this$cancelStatus.equals(other$cancelStatus)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$payType = this.getPayType();
        final Object other$payType = other.getPayType();
        if (this$payType == null ? other$payType != null : !this$payType.equals(other$payType)) return false;
        final Object this$invoiceId = this.getInvoiceId();
        final Object other$invoiceId = other.getInvoiceId();
        if (this$invoiceId == null ? other$invoiceId != null : !this$invoiceId.equals(other$invoiceId)) return false;
        final Object this$invoice = this.getInvoice();
        final Object other$invoice = other.getInvoice();
        if (this$invoice == null ? other$invoice != null : !this$invoice.equals(other$invoice)) return false;
        final Object this$payId = this.getPayId();
        final Object other$payId = other.getPayId();
        if (this$payId == null ? other$payId != null : !this$payId.equals(other$payId)) return false;
        final Object this$groupDiscountOrder = this.getGroupDiscountOrder();
        final Object other$groupDiscountOrder = other.getGroupDiscountOrder();
        if (this$groupDiscountOrder == null ? other$groupDiscountOrder != null : !this$groupDiscountOrder.equals(other$groupDiscountOrder)) return false;
        final Object this$registrationTime = this.getRegistrationTime();
        final Object other$registrationTime = other.getRegistrationTime();
        if (this$registrationTime == null ? other$registrationTime != null : !this$registrationTime.equals(other$registrationTime)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$feeInfo = this.getFeeInfo();
        final Object other$feeInfo = other.getFeeInfo();
        if (this$feeInfo == null ? other$feeInfo != null : !this$feeInfo.equals(other$feeInfo)) return false;
        final Object this$totalFee = this.getTotalFee();
        final Object other$totalFee = other.getTotalFee();
        if (this$totalFee == null ? other$totalFee != null : !this$totalFee.equals(other$totalFee)) return false;
        final Object this$orderFee = this.getOrderFee();
        final Object other$orderFee = other.getOrderFee();
        if (this$orderFee == null ? other$orderFee != null : !this$orderFee.equals(other$orderFee)) return false;
        final Object this$refundFee = this.getRefundFee();
        final Object other$refundFee = other.getRefundFee();
        if (this$refundFee == null ? other$refundFee != null : !this$refundFee.equals(other$refundFee)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SignUpRequestOrderVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $payStatus = this.getPayStatus();
        result = result * PRIME + ($payStatus == null ? 43 : $payStatus.hashCode());
        final Object $refundStatus = this.getRefundStatus();
        result = result * PRIME + ($refundStatus == null ? 43 : $refundStatus.hashCode());
        final Object $cancelStatus = this.getCancelStatus();
        result = result * PRIME + ($cancelStatus == null ? 43 : $cancelStatus.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $payType = this.getPayType();
        result = result * PRIME + ($payType == null ? 43 : $payType.hashCode());
        final Object $invoiceId = this.getInvoiceId();
        result = result * PRIME + ($invoiceId == null ? 43 : $invoiceId.hashCode());
        final Object $invoice = this.getInvoice();
        result = result * PRIME + ($invoice == null ? 43 : $invoice.hashCode());
        final Object $payId = this.getPayId();
        result = result * PRIME + ($payId == null ? 43 : $payId.hashCode());
        final Object $groupDiscountOrder = this.getGroupDiscountOrder();
        result = result * PRIME + ($groupDiscountOrder == null ? 43 : $groupDiscountOrder.hashCode());
        final Object $registrationTime = this.getRegistrationTime();
        result = result * PRIME + ($registrationTime == null ? 43 : $registrationTime.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $feeInfo = this.getFeeInfo();
        result = result * PRIME + ($feeInfo == null ? 43 : $feeInfo.hashCode());
        final Object $totalFee = this.getTotalFee();
        result = result * PRIME + ($totalFee == null ? 43 : $totalFee.hashCode());
        final Object $orderFee = this.getOrderFee();
        result = result * PRIME + ($orderFee == null ? 43 : $orderFee.hashCode());
        final Object $refundFee = this.getRefundFee();
        result = result * PRIME + ($refundFee == null ? 43 : $refundFee.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SignUpRequestOrderVo(registrationTime=" + this.getRegistrationTime() + ", companyName=" + this.getCompanyName() + ", username=" + this.getUsername() + ", feeInfo=" + this.getFeeInfo() + ", totalFee=" + this.getTotalFee() + ", orderFee=" + this.getOrderFee() + ", refundFee=" + this.getRefundFee() + ", payStatus=" + this.getPayStatus() + ", refundStatus=" + this.getRefundStatus() + ", cancelStatus=" + this.getCancelStatus() + ", auditStatus=" + this.getAuditStatus() + ", payType=" + this.getPayType() + ", invoiceId=" + this.getInvoiceId() + ", invoice=" + this.getInvoice() + ", payId=" + this.getPayId() + ", groupDiscountOrder=" + this.getGroupDiscountOrder() + ")";
    }
}
