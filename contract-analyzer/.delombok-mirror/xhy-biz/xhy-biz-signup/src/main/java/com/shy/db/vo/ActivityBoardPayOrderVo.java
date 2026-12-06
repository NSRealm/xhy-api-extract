package com.shy.db.vo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 活动看板 - 报名缴费订单列表行（口径与 {@link ActivityBoardPayVo} / getBoardPaySummary 一致）
 *
 * @author xhy
 */
public class ActivityBoardPayOrderVo implements Serializable {
    private Long id;
    private Long requestId;
    private String outTradeNo;
    private Date payTime;
    private BigDecimal totalFee;
    private BigDecimal refundFee;
    private Integer payType;
    private Integer payStatus;
    private Integer refundStatus;
    private String transactionId;
    private String note;
    /**
     * 开票状态：无发票记录时为 -1
     */
    private Integer invoiceStatus;
    private String username;
    private String mobile;
    private String companyName;
    /**
     * 参会者姓名，逗号拼接
     */
    private String paySubject;
    private String feeName;
    /**
     * 订单类型（活动报名=3）
     */
    private Integer orderType;
    private Long invoiceId;
    private String invoiceDownloadUrl;
    private Boolean notified;
    private Boolean specialTicket;
    private Boolean multiInvoice;
    private String autoInvoiceReason;
    /**
     * 红字发票号码（红冲成功后回填，供列表核对/展示；来自 zp_invoice_record.red_invoice_num）
     */
    private String redInvoiceNum;
    private Long addressId;
    private String expressNo;
    private String invoiceHeader;
    private static final long serialVersionUID = 1L;

    public ActivityBoardPayOrderVo() {
    }

    public Long getId() {
        return this.id;
    }

    public Long getRequestId() {
        return this.requestId;
    }

    public String getOutTradeNo() {
        return this.outTradeNo;
    }

    public Date getPayTime() {
        return this.payTime;
    }

    public BigDecimal getTotalFee() {
        return this.totalFee;
    }

    public BigDecimal getRefundFee() {
        return this.refundFee;
    }

    public Integer getPayType() {
        return this.payType;
    }

    public Integer getPayStatus() {
        return this.payStatus;
    }

    public Integer getRefundStatus() {
        return this.refundStatus;
    }

    public String getTransactionId() {
        return this.transactionId;
    }

    public String getNote() {
        return this.note;
    }

    /**
     * 开票状态：无发票记录时为 -1
     */
    public Integer getInvoiceStatus() {
        return this.invoiceStatus;
    }

    public String getUsername() {
        return this.username;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    /**
     * 参会者姓名，逗号拼接
     */
    public String getPaySubject() {
        return this.paySubject;
    }

    public String getFeeName() {
        return this.feeName;
    }

    /**
     * 订单类型（活动报名=3）
     */
    public Integer getOrderType() {
        return this.orderType;
    }

    public Long getInvoiceId() {
        return this.invoiceId;
    }

    public String getInvoiceDownloadUrl() {
        return this.invoiceDownloadUrl;
    }

    public Boolean getNotified() {
        return this.notified;
    }

    public Boolean getSpecialTicket() {
        return this.specialTicket;
    }

    public Boolean getMultiInvoice() {
        return this.multiInvoice;
    }

    public String getAutoInvoiceReason() {
        return this.autoInvoiceReason;
    }

    /**
     * 红字发票号码（红冲成功后回填，供列表核对/展示；来自 zp_invoice_record.red_invoice_num）
     */
    public String getRedInvoiceNum() {
        return this.redInvoiceNum;
    }

    public Long getAddressId() {
        return this.addressId;
    }

    public String getExpressNo() {
        return this.expressNo;
    }

    public String getInvoiceHeader() {
        return this.invoiceHeader;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setRequestId(final Long requestId) {
        this.requestId = requestId;
    }

    public void setOutTradeNo(final String outTradeNo) {
        this.outTradeNo = outTradeNo;
    }

    public void setPayTime(final Date payTime) {
        this.payTime = payTime;
    }

    public void setTotalFee(final BigDecimal totalFee) {
        this.totalFee = totalFee;
    }

    public void setRefundFee(final BigDecimal refundFee) {
        this.refundFee = refundFee;
    }

    public void setPayType(final Integer payType) {
        this.payType = payType;
    }

    public void setPayStatus(final Integer payStatus) {
        this.payStatus = payStatus;
    }

    public void setRefundStatus(final Integer refundStatus) {
        this.refundStatus = refundStatus;
    }

    public void setTransactionId(final String transactionId) {
        this.transactionId = transactionId;
    }

    public void setNote(final String note) {
        this.note = note;
    }

    /**
     * 开票状态：无发票记录时为 -1
     */
    public void setInvoiceStatus(final Integer invoiceStatus) {
        this.invoiceStatus = invoiceStatus;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    /**
     * 参会者姓名，逗号拼接
     */
    public void setPaySubject(final String paySubject) {
        this.paySubject = paySubject;
    }

    public void setFeeName(final String feeName) {
        this.feeName = feeName;
    }

    /**
     * 订单类型（活动报名=3）
     */
    public void setOrderType(final Integer orderType) {
        this.orderType = orderType;
    }

    public void setInvoiceId(final Long invoiceId) {
        this.invoiceId = invoiceId;
    }

    public void setInvoiceDownloadUrl(final String invoiceDownloadUrl) {
        this.invoiceDownloadUrl = invoiceDownloadUrl;
    }

    public void setNotified(final Boolean notified) {
        this.notified = notified;
    }

    public void setSpecialTicket(final Boolean specialTicket) {
        this.specialTicket = specialTicket;
    }

    public void setMultiInvoice(final Boolean multiInvoice) {
        this.multiInvoice = multiInvoice;
    }

    public void setAutoInvoiceReason(final String autoInvoiceReason) {
        this.autoInvoiceReason = autoInvoiceReason;
    }

    /**
     * 红字发票号码（红冲成功后回填，供列表核对/展示；来自 zp_invoice_record.red_invoice_num）
     */
    public void setRedInvoiceNum(final String redInvoiceNum) {
        this.redInvoiceNum = redInvoiceNum;
    }

    public void setAddressId(final Long addressId) {
        this.addressId = addressId;
    }

    public void setExpressNo(final String expressNo) {
        this.expressNo = expressNo;
    }

    public void setInvoiceHeader(final String invoiceHeader) {
        this.invoiceHeader = invoiceHeader;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityBoardPayOrderVo)) return false;
        final ActivityBoardPayOrderVo other = (ActivityBoardPayOrderVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$requestId = this.getRequestId();
        final Object other$requestId = other.getRequestId();
        if (this$requestId == null ? other$requestId != null : !this$requestId.equals(other$requestId)) return false;
        final Object this$payType = this.getPayType();
        final Object other$payType = other.getPayType();
        if (this$payType == null ? other$payType != null : !this$payType.equals(other$payType)) return false;
        final Object this$payStatus = this.getPayStatus();
        final Object other$payStatus = other.getPayStatus();
        if (this$payStatus == null ? other$payStatus != null : !this$payStatus.equals(other$payStatus)) return false;
        final Object this$refundStatus = this.getRefundStatus();
        final Object other$refundStatus = other.getRefundStatus();
        if (this$refundStatus == null ? other$refundStatus != null : !this$refundStatus.equals(other$refundStatus)) return false;
        final Object this$invoiceStatus = this.getInvoiceStatus();
        final Object other$invoiceStatus = other.getInvoiceStatus();
        if (this$invoiceStatus == null ? other$invoiceStatus != null : !this$invoiceStatus.equals(other$invoiceStatus)) return false;
        final Object this$orderType = this.getOrderType();
        final Object other$orderType = other.getOrderType();
        if (this$orderType == null ? other$orderType != null : !this$orderType.equals(other$orderType)) return false;
        final Object this$invoiceId = this.getInvoiceId();
        final Object other$invoiceId = other.getInvoiceId();
        if (this$invoiceId == null ? other$invoiceId != null : !this$invoiceId.equals(other$invoiceId)) return false;
        final Object this$notified = this.getNotified();
        final Object other$notified = other.getNotified();
        if (this$notified == null ? other$notified != null : !this$notified.equals(other$notified)) return false;
        final Object this$specialTicket = this.getSpecialTicket();
        final Object other$specialTicket = other.getSpecialTicket();
        if (this$specialTicket == null ? other$specialTicket != null : !this$specialTicket.equals(other$specialTicket)) return false;
        final Object this$multiInvoice = this.getMultiInvoice();
        final Object other$multiInvoice = other.getMultiInvoice();
        if (this$multiInvoice == null ? other$multiInvoice != null : !this$multiInvoice.equals(other$multiInvoice)) return false;
        final Object this$addressId = this.getAddressId();
        final Object other$addressId = other.getAddressId();
        if (this$addressId == null ? other$addressId != null : !this$addressId.equals(other$addressId)) return false;
        final Object this$outTradeNo = this.getOutTradeNo();
        final Object other$outTradeNo = other.getOutTradeNo();
        if (this$outTradeNo == null ? other$outTradeNo != null : !this$outTradeNo.equals(other$outTradeNo)) return false;
        final Object this$payTime = this.getPayTime();
        final Object other$payTime = other.getPayTime();
        if (this$payTime == null ? other$payTime != null : !this$payTime.equals(other$payTime)) return false;
        final Object this$totalFee = this.getTotalFee();
        final Object other$totalFee = other.getTotalFee();
        if (this$totalFee == null ? other$totalFee != null : !this$totalFee.equals(other$totalFee)) return false;
        final Object this$refundFee = this.getRefundFee();
        final Object other$refundFee = other.getRefundFee();
        if (this$refundFee == null ? other$refundFee != null : !this$refundFee.equals(other$refundFee)) return false;
        final Object this$transactionId = this.getTransactionId();
        final Object other$transactionId = other.getTransactionId();
        if (this$transactionId == null ? other$transactionId != null : !this$transactionId.equals(other$transactionId)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$paySubject = this.getPaySubject();
        final Object other$paySubject = other.getPaySubject();
        if (this$paySubject == null ? other$paySubject != null : !this$paySubject.equals(other$paySubject)) return false;
        final Object this$feeName = this.getFeeName();
        final Object other$feeName = other.getFeeName();
        if (this$feeName == null ? other$feeName != null : !this$feeName.equals(other$feeName)) return false;
        final Object this$invoiceDownloadUrl = this.getInvoiceDownloadUrl();
        final Object other$invoiceDownloadUrl = other.getInvoiceDownloadUrl();
        if (this$invoiceDownloadUrl == null ? other$invoiceDownloadUrl != null : !this$invoiceDownloadUrl.equals(other$invoiceDownloadUrl)) return false;
        final Object this$autoInvoiceReason = this.getAutoInvoiceReason();
        final Object other$autoInvoiceReason = other.getAutoInvoiceReason();
        if (this$autoInvoiceReason == null ? other$autoInvoiceReason != null : !this$autoInvoiceReason.equals(other$autoInvoiceReason)) return false;
        final Object this$redInvoiceNum = this.getRedInvoiceNum();
        final Object other$redInvoiceNum = other.getRedInvoiceNum();
        if (this$redInvoiceNum == null ? other$redInvoiceNum != null : !this$redInvoiceNum.equals(other$redInvoiceNum)) return false;
        final Object this$expressNo = this.getExpressNo();
        final Object other$expressNo = other.getExpressNo();
        if (this$expressNo == null ? other$expressNo != null : !this$expressNo.equals(other$expressNo)) return false;
        final Object this$invoiceHeader = this.getInvoiceHeader();
        final Object other$invoiceHeader = other.getInvoiceHeader();
        if (this$invoiceHeader == null ? other$invoiceHeader != null : !this$invoiceHeader.equals(other$invoiceHeader)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityBoardPayOrderVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $requestId = this.getRequestId();
        result = result * PRIME + ($requestId == null ? 43 : $requestId.hashCode());
        final Object $payType = this.getPayType();
        result = result * PRIME + ($payType == null ? 43 : $payType.hashCode());
        final Object $payStatus = this.getPayStatus();
        result = result * PRIME + ($payStatus == null ? 43 : $payStatus.hashCode());
        final Object $refundStatus = this.getRefundStatus();
        result = result * PRIME + ($refundStatus == null ? 43 : $refundStatus.hashCode());
        final Object $invoiceStatus = this.getInvoiceStatus();
        result = result * PRIME + ($invoiceStatus == null ? 43 : $invoiceStatus.hashCode());
        final Object $orderType = this.getOrderType();
        result = result * PRIME + ($orderType == null ? 43 : $orderType.hashCode());
        final Object $invoiceId = this.getInvoiceId();
        result = result * PRIME + ($invoiceId == null ? 43 : $invoiceId.hashCode());
        final Object $notified = this.getNotified();
        result = result * PRIME + ($notified == null ? 43 : $notified.hashCode());
        final Object $specialTicket = this.getSpecialTicket();
        result = result * PRIME + ($specialTicket == null ? 43 : $specialTicket.hashCode());
        final Object $multiInvoice = this.getMultiInvoice();
        result = result * PRIME + ($multiInvoice == null ? 43 : $multiInvoice.hashCode());
        final Object $addressId = this.getAddressId();
        result = result * PRIME + ($addressId == null ? 43 : $addressId.hashCode());
        final Object $outTradeNo = this.getOutTradeNo();
        result = result * PRIME + ($outTradeNo == null ? 43 : $outTradeNo.hashCode());
        final Object $payTime = this.getPayTime();
        result = result * PRIME + ($payTime == null ? 43 : $payTime.hashCode());
        final Object $totalFee = this.getTotalFee();
        result = result * PRIME + ($totalFee == null ? 43 : $totalFee.hashCode());
        final Object $refundFee = this.getRefundFee();
        result = result * PRIME + ($refundFee == null ? 43 : $refundFee.hashCode());
        final Object $transactionId = this.getTransactionId();
        result = result * PRIME + ($transactionId == null ? 43 : $transactionId.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $paySubject = this.getPaySubject();
        result = result * PRIME + ($paySubject == null ? 43 : $paySubject.hashCode());
        final Object $feeName = this.getFeeName();
        result = result * PRIME + ($feeName == null ? 43 : $feeName.hashCode());
        final Object $invoiceDownloadUrl = this.getInvoiceDownloadUrl();
        result = result * PRIME + ($invoiceDownloadUrl == null ? 43 : $invoiceDownloadUrl.hashCode());
        final Object $autoInvoiceReason = this.getAutoInvoiceReason();
        result = result * PRIME + ($autoInvoiceReason == null ? 43 : $autoInvoiceReason.hashCode());
        final Object $redInvoiceNum = this.getRedInvoiceNum();
        result = result * PRIME + ($redInvoiceNum == null ? 43 : $redInvoiceNum.hashCode());
        final Object $expressNo = this.getExpressNo();
        result = result * PRIME + ($expressNo == null ? 43 : $expressNo.hashCode());
        final Object $invoiceHeader = this.getInvoiceHeader();
        result = result * PRIME + ($invoiceHeader == null ? 43 : $invoiceHeader.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityBoardPayOrderVo(id=" + this.getId() + ", requestId=" + this.getRequestId() + ", outTradeNo=" + this.getOutTradeNo() + ", payTime=" + this.getPayTime() + ", totalFee=" + this.getTotalFee() + ", refundFee=" + this.getRefundFee() + ", payType=" + this.getPayType() + ", payStatus=" + this.getPayStatus() + ", refundStatus=" + this.getRefundStatus() + ", transactionId=" + this.getTransactionId() + ", note=" + this.getNote() + ", invoiceStatus=" + this.getInvoiceStatus() + ", username=" + this.getUsername() + ", mobile=" + this.getMobile() + ", companyName=" + this.getCompanyName() + ", paySubject=" + this.getPaySubject() + ", feeName=" + this.getFeeName() + ", orderType=" + this.getOrderType() + ", invoiceId=" + this.getInvoiceId() + ", invoiceDownloadUrl=" + this.getInvoiceDownloadUrl() + ", notified=" + this.getNotified() + ", specialTicket=" + this.getSpecialTicket() + ", multiInvoice=" + this.getMultiInvoice() + ", autoInvoiceReason=" + this.getAutoInvoiceReason() + ", redInvoiceNum=" + this.getRedInvoiceNum() + ", addressId=" + this.getAddressId() + ", expressNo=" + this.getExpressNo() + ", invoiceHeader=" + this.getInvoiceHeader() + ")";
    }
}
