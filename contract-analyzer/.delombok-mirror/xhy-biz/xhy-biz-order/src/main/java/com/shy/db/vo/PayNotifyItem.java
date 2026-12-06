package com.shy.db.vo;

import com.shy.db.util.PayResultDescriptions;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author lxl
 * @date 2022/1/5
 * @desc
 */
public class PayNotifyItem {
    private Integer notifyId;
    private String title;
    private BigDecimal fees;
    private Integer orderType;
    private Integer payStatus;
    private Integer refundStatus;
    private Long paySettingSubjectId;
    private Date createTime;
    private String payType;
    private Integer IPayType;
    private Integer buyNum;
    private String downloadUrl;
    private String qrCode;
    private String payTicket;
    private String paySubject;
    private String tips;
    private String expressNo;
    private Boolean canInvoice;
    private Integer invoiceStatus;
    private Long invoiceId;
    private String orderExpressNo;
    /**
     * 会费缴纳订单（{@link com.shy.db.enums.OrderTypeEnum#MEMBER_FEE}）时，对应会员身份类型；其它订单类型为 null。
     */
    private Integer memberType;

    public String getPayResult() {
        return PayResultDescriptions.describe(IPayType, refundStatus, payStatus, fees, IPayType != null && IPayType == 3 && payStatus != null && payStatus == 0 ? 0 : 1);
    }

    public PayNotifyItem() {
    }

    public Integer getNotifyId() {
        return this.notifyId;
    }

    public String getTitle() {
        return this.title;
    }

    public BigDecimal getFees() {
        return this.fees;
    }

    public Integer getOrderType() {
        return this.orderType;
    }

    public Integer getPayStatus() {
        return this.payStatus;
    }

    public Integer getRefundStatus() {
        return this.refundStatus;
    }

    public Long getPaySettingSubjectId() {
        return this.paySettingSubjectId;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public String getPayType() {
        return this.payType;
    }

    public Integer getIPayType() {
        return this.IPayType;
    }

    public Integer getBuyNum() {
        return this.buyNum;
    }

    public String getDownloadUrl() {
        return this.downloadUrl;
    }

    public String getQrCode() {
        return this.qrCode;
    }

    public String getPayTicket() {
        return this.payTicket;
    }

    public String getPaySubject() {
        return this.paySubject;
    }

    public String getTips() {
        return this.tips;
    }

    public String getExpressNo() {
        return this.expressNo;
    }

    public Boolean getCanInvoice() {
        return this.canInvoice;
    }

    public Integer getInvoiceStatus() {
        return this.invoiceStatus;
    }

    public Long getInvoiceId() {
        return this.invoiceId;
    }

    public String getOrderExpressNo() {
        return this.orderExpressNo;
    }

    /**
     * 会费缴纳订单（{@link com.shy.db.enums.OrderTypeEnum#MEMBER_FEE}）时，对应会员身份类型；其它订单类型为 null。
     */
    public Integer getMemberType() {
        return this.memberType;
    }

    public void setNotifyId(final Integer notifyId) {
        this.notifyId = notifyId;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setFees(final BigDecimal fees) {
        this.fees = fees;
    }

    public void setOrderType(final Integer orderType) {
        this.orderType = orderType;
    }

    public void setPayStatus(final Integer payStatus) {
        this.payStatus = payStatus;
    }

    public void setRefundStatus(final Integer refundStatus) {
        this.refundStatus = refundStatus;
    }

    public void setPaySettingSubjectId(final Long paySettingSubjectId) {
        this.paySettingSubjectId = paySettingSubjectId;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setPayType(final String payType) {
        this.payType = payType;
    }

    public void setIPayType(final Integer IPayType) {
        this.IPayType = IPayType;
    }

    public void setBuyNum(final Integer buyNum) {
        this.buyNum = buyNum;
    }

    public void setDownloadUrl(final String downloadUrl) {
        this.downloadUrl = downloadUrl;
    }

    public void setQrCode(final String qrCode) {
        this.qrCode = qrCode;
    }

    public void setPayTicket(final String payTicket) {
        this.payTicket = payTicket;
    }

    public void setPaySubject(final String paySubject) {
        this.paySubject = paySubject;
    }

    public void setTips(final String tips) {
        this.tips = tips;
    }

    public void setExpressNo(final String expressNo) {
        this.expressNo = expressNo;
    }

    public void setCanInvoice(final Boolean canInvoice) {
        this.canInvoice = canInvoice;
    }

    public void setInvoiceStatus(final Integer invoiceStatus) {
        this.invoiceStatus = invoiceStatus;
    }

    public void setInvoiceId(final Long invoiceId) {
        this.invoiceId = invoiceId;
    }

    public void setOrderExpressNo(final String orderExpressNo) {
        this.orderExpressNo = orderExpressNo;
    }

    /**
     * 会费缴纳订单（{@link com.shy.db.enums.OrderTypeEnum#MEMBER_FEE}）时，对应会员身份类型；其它订单类型为 null。
     */
    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PayNotifyItem)) return false;
        final PayNotifyItem other = (PayNotifyItem) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$notifyId = this.getNotifyId();
        final Object other$notifyId = other.getNotifyId();
        if (this$notifyId == null ? other$notifyId != null : !this$notifyId.equals(other$notifyId)) return false;
        final Object this$orderType = this.getOrderType();
        final Object other$orderType = other.getOrderType();
        if (this$orderType == null ? other$orderType != null : !this$orderType.equals(other$orderType)) return false;
        final Object this$payStatus = this.getPayStatus();
        final Object other$payStatus = other.getPayStatus();
        if (this$payStatus == null ? other$payStatus != null : !this$payStatus.equals(other$payStatus)) return false;
        final Object this$refundStatus = this.getRefundStatus();
        final Object other$refundStatus = other.getRefundStatus();
        if (this$refundStatus == null ? other$refundStatus != null : !this$refundStatus.equals(other$refundStatus)) return false;
        final Object this$paySettingSubjectId = this.getPaySettingSubjectId();
        final Object other$paySettingSubjectId = other.getPaySettingSubjectId();
        if (this$paySettingSubjectId == null ? other$paySettingSubjectId != null : !this$paySettingSubjectId.equals(other$paySettingSubjectId)) return false;
        final Object this$IPayType = this.getIPayType();
        final Object other$IPayType = other.getIPayType();
        if (this$IPayType == null ? other$IPayType != null : !this$IPayType.equals(other$IPayType)) return false;
        final Object this$buyNum = this.getBuyNum();
        final Object other$buyNum = other.getBuyNum();
        if (this$buyNum == null ? other$buyNum != null : !this$buyNum.equals(other$buyNum)) return false;
        final Object this$canInvoice = this.getCanInvoice();
        final Object other$canInvoice = other.getCanInvoice();
        if (this$canInvoice == null ? other$canInvoice != null : !this$canInvoice.equals(other$canInvoice)) return false;
        final Object this$invoiceStatus = this.getInvoiceStatus();
        final Object other$invoiceStatus = other.getInvoiceStatus();
        if (this$invoiceStatus == null ? other$invoiceStatus != null : !this$invoiceStatus.equals(other$invoiceStatus)) return false;
        final Object this$invoiceId = this.getInvoiceId();
        final Object other$invoiceId = other.getInvoiceId();
        if (this$invoiceId == null ? other$invoiceId != null : !this$invoiceId.equals(other$invoiceId)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$fees = this.getFees();
        final Object other$fees = other.getFees();
        if (this$fees == null ? other$fees != null : !this$fees.equals(other$fees)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$payType = this.getPayType();
        final Object other$payType = other.getPayType();
        if (this$payType == null ? other$payType != null : !this$payType.equals(other$payType)) return false;
        final Object this$downloadUrl = this.getDownloadUrl();
        final Object other$downloadUrl = other.getDownloadUrl();
        if (this$downloadUrl == null ? other$downloadUrl != null : !this$downloadUrl.equals(other$downloadUrl)) return false;
        final Object this$qrCode = this.getQrCode();
        final Object other$qrCode = other.getQrCode();
        if (this$qrCode == null ? other$qrCode != null : !this$qrCode.equals(other$qrCode)) return false;
        final Object this$payTicket = this.getPayTicket();
        final Object other$payTicket = other.getPayTicket();
        if (this$payTicket == null ? other$payTicket != null : !this$payTicket.equals(other$payTicket)) return false;
        final Object this$paySubject = this.getPaySubject();
        final Object other$paySubject = other.getPaySubject();
        if (this$paySubject == null ? other$paySubject != null : !this$paySubject.equals(other$paySubject)) return false;
        final Object this$tips = this.getTips();
        final Object other$tips = other.getTips();
        if (this$tips == null ? other$tips != null : !this$tips.equals(other$tips)) return false;
        final Object this$expressNo = this.getExpressNo();
        final Object other$expressNo = other.getExpressNo();
        if (this$expressNo == null ? other$expressNo != null : !this$expressNo.equals(other$expressNo)) return false;
        final Object this$orderExpressNo = this.getOrderExpressNo();
        final Object other$orderExpressNo = other.getOrderExpressNo();
        if (this$orderExpressNo == null ? other$orderExpressNo != null : !this$orderExpressNo.equals(other$orderExpressNo)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PayNotifyItem;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $notifyId = this.getNotifyId();
        result = result * PRIME + ($notifyId == null ? 43 : $notifyId.hashCode());
        final Object $orderType = this.getOrderType();
        result = result * PRIME + ($orderType == null ? 43 : $orderType.hashCode());
        final Object $payStatus = this.getPayStatus();
        result = result * PRIME + ($payStatus == null ? 43 : $payStatus.hashCode());
        final Object $refundStatus = this.getRefundStatus();
        result = result * PRIME + ($refundStatus == null ? 43 : $refundStatus.hashCode());
        final Object $paySettingSubjectId = this.getPaySettingSubjectId();
        result = result * PRIME + ($paySettingSubjectId == null ? 43 : $paySettingSubjectId.hashCode());
        final Object $IPayType = this.getIPayType();
        result = result * PRIME + ($IPayType == null ? 43 : $IPayType.hashCode());
        final Object $buyNum = this.getBuyNum();
        result = result * PRIME + ($buyNum == null ? 43 : $buyNum.hashCode());
        final Object $canInvoice = this.getCanInvoice();
        result = result * PRIME + ($canInvoice == null ? 43 : $canInvoice.hashCode());
        final Object $invoiceStatus = this.getInvoiceStatus();
        result = result * PRIME + ($invoiceStatus == null ? 43 : $invoiceStatus.hashCode());
        final Object $invoiceId = this.getInvoiceId();
        result = result * PRIME + ($invoiceId == null ? 43 : $invoiceId.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $fees = this.getFees();
        result = result * PRIME + ($fees == null ? 43 : $fees.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $payType = this.getPayType();
        result = result * PRIME + ($payType == null ? 43 : $payType.hashCode());
        final Object $downloadUrl = this.getDownloadUrl();
        result = result * PRIME + ($downloadUrl == null ? 43 : $downloadUrl.hashCode());
        final Object $qrCode = this.getQrCode();
        result = result * PRIME + ($qrCode == null ? 43 : $qrCode.hashCode());
        final Object $payTicket = this.getPayTicket();
        result = result * PRIME + ($payTicket == null ? 43 : $payTicket.hashCode());
        final Object $paySubject = this.getPaySubject();
        result = result * PRIME + ($paySubject == null ? 43 : $paySubject.hashCode());
        final Object $tips = this.getTips();
        result = result * PRIME + ($tips == null ? 43 : $tips.hashCode());
        final Object $expressNo = this.getExpressNo();
        result = result * PRIME + ($expressNo == null ? 43 : $expressNo.hashCode());
        final Object $orderExpressNo = this.getOrderExpressNo();
        result = result * PRIME + ($orderExpressNo == null ? 43 : $orderExpressNo.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PayNotifyItem(notifyId=" + this.getNotifyId() + ", title=" + this.getTitle() + ", fees=" + this.getFees() + ", orderType=" + this.getOrderType() + ", payStatus=" + this.getPayStatus() + ", refundStatus=" + this.getRefundStatus() + ", paySettingSubjectId=" + this.getPaySettingSubjectId() + ", createTime=" + this.getCreateTime() + ", payType=" + this.getPayType() + ", IPayType=" + this.getIPayType() + ", buyNum=" + this.getBuyNum() + ", downloadUrl=" + this.getDownloadUrl() + ", qrCode=" + this.getQrCode() + ", payTicket=" + this.getPayTicket() + ", paySubject=" + this.getPaySubject() + ", tips=" + this.getTips() + ", expressNo=" + this.getExpressNo() + ", canInvoice=" + this.getCanInvoice() + ", invoiceStatus=" + this.getInvoiceStatus() + ", invoiceId=" + this.getInvoiceId() + ", orderExpressNo=" + this.getOrderExpressNo() + ", memberType=" + this.getMemberType() + ")";
    }
}
