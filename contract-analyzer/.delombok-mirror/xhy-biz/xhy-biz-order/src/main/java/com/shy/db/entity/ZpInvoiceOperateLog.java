package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Table(name = "`zp_invoice_operate_log`")
public class ZpInvoiceOperateLog implements Serializable {
    private static final long serialVersionUID = 1L;
    @Id
    @Column(name = "`id`")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`invoice_record_id`")
    private Long invoiceRecordId;
    @Column(name = "`order_id`")
    private Long orderId;
    @Column(name = "`invoice_value`")
    private BigDecimal invoiceValue;
    @Column(name = "`invoice_header`")
    private String invoiceHeader;
    @Column(name = "`opt_type`")
    private Integer optType;
    @Column(name = "`opt_status`")
    private Integer optStatus;
    @Column(name = "`opt_user`")
    private Long optUser;
    @Column(name = "`opt_time`")
    private Date optTime;
    /**
     * 失败/结果说明：失败时写原因（已做用户可见文案清洗），红冲成功写红字发票号，成功留空
     */
    @Column(name = "`reason`")
    private String reason;
    @Transient
    private String optUserName;
    @Transient
    private String title;
    @Transient
    private Integer orderType;
    @Transient
    private String outTradeNo;


    public static class ZpInvoiceOperateLogBuilder {
        private Long id;
        private Integer shId;
        private Long invoiceRecordId;
        private Long orderId;
        private BigDecimal invoiceValue;
        private String invoiceHeader;
        private Integer optType;
        private Integer optStatus;
        private Long optUser;
        private Date optTime;
        private String reason;
        private String optUserName;
        private String title;
        private Integer orderType;
        private String outTradeNo;

        ZpInvoiceOperateLogBuilder() {
        }

        /**
         * @return {@code this}.
         */
        public ZpInvoiceOperateLog.ZpInvoiceOperateLogBuilder id(final Long id) {
            this.id = id;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ZpInvoiceOperateLog.ZpInvoiceOperateLogBuilder shId(final Integer shId) {
            this.shId = shId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ZpInvoiceOperateLog.ZpInvoiceOperateLogBuilder invoiceRecordId(final Long invoiceRecordId) {
            this.invoiceRecordId = invoiceRecordId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ZpInvoiceOperateLog.ZpInvoiceOperateLogBuilder orderId(final Long orderId) {
            this.orderId = orderId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ZpInvoiceOperateLog.ZpInvoiceOperateLogBuilder invoiceValue(final BigDecimal invoiceValue) {
            this.invoiceValue = invoiceValue;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ZpInvoiceOperateLog.ZpInvoiceOperateLogBuilder invoiceHeader(final String invoiceHeader) {
            this.invoiceHeader = invoiceHeader;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ZpInvoiceOperateLog.ZpInvoiceOperateLogBuilder optType(final Integer optType) {
            this.optType = optType;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ZpInvoiceOperateLog.ZpInvoiceOperateLogBuilder optStatus(final Integer optStatus) {
            this.optStatus = optStatus;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ZpInvoiceOperateLog.ZpInvoiceOperateLogBuilder optUser(final Long optUser) {
            this.optUser = optUser;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ZpInvoiceOperateLog.ZpInvoiceOperateLogBuilder optTime(final Date optTime) {
            this.optTime = optTime;
            return this;
        }

        /**
         * 失败/结果说明：失败时写原因（已做用户可见文案清洗），红冲成功写红字发票号，成功留空
         * @return {@code this}.
         */
        public ZpInvoiceOperateLog.ZpInvoiceOperateLogBuilder reason(final String reason) {
            this.reason = reason;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ZpInvoiceOperateLog.ZpInvoiceOperateLogBuilder optUserName(final String optUserName) {
            this.optUserName = optUserName;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ZpInvoiceOperateLog.ZpInvoiceOperateLogBuilder title(final String title) {
            this.title = title;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ZpInvoiceOperateLog.ZpInvoiceOperateLogBuilder orderType(final Integer orderType) {
            this.orderType = orderType;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ZpInvoiceOperateLog.ZpInvoiceOperateLogBuilder outTradeNo(final String outTradeNo) {
            this.outTradeNo = outTradeNo;
            return this;
        }

        public ZpInvoiceOperateLog build() {
            return new ZpInvoiceOperateLog(this.id, this.shId, this.invoiceRecordId, this.orderId, this.invoiceValue, this.invoiceHeader, this.optType, this.optStatus, this.optUser, this.optTime, this.reason, this.optUserName, this.title, this.orderType, this.outTradeNo);
        }

        @Override
        public String toString() {
            return "ZpInvoiceOperateLog.ZpInvoiceOperateLogBuilder(id=" + this.id + ", shId=" + this.shId + ", invoiceRecordId=" + this.invoiceRecordId + ", orderId=" + this.orderId + ", invoiceValue=" + this.invoiceValue + ", invoiceHeader=" + this.invoiceHeader + ", optType=" + this.optType + ", optStatus=" + this.optStatus + ", optUser=" + this.optUser + ", optTime=" + this.optTime + ", reason=" + this.reason + ", optUserName=" + this.optUserName + ", title=" + this.title + ", orderType=" + this.orderType + ", outTradeNo=" + this.outTradeNo + ")";
        }
    }

    public static ZpInvoiceOperateLog.ZpInvoiceOperateLogBuilder builder() {
        return new ZpInvoiceOperateLog.ZpInvoiceOperateLogBuilder();
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getInvoiceRecordId() {
        return this.invoiceRecordId;
    }

    public Long getOrderId() {
        return this.orderId;
    }

    public BigDecimal getInvoiceValue() {
        return this.invoiceValue;
    }

    public String getInvoiceHeader() {
        return this.invoiceHeader;
    }

    public Integer getOptType() {
        return this.optType;
    }

    public Integer getOptStatus() {
        return this.optStatus;
    }

    public Long getOptUser() {
        return this.optUser;
    }

    public Date getOptTime() {
        return this.optTime;
    }

    /**
     * 失败/结果说明：失败时写原因（已做用户可见文案清洗），红冲成功写红字发票号，成功留空
     */
    public String getReason() {
        return this.reason;
    }

    public String getOptUserName() {
        return this.optUserName;
    }

    public String getTitle() {
        return this.title;
    }

    public Integer getOrderType() {
        return this.orderType;
    }

    public String getOutTradeNo() {
        return this.outTradeNo;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setInvoiceRecordId(final Long invoiceRecordId) {
        this.invoiceRecordId = invoiceRecordId;
    }

    public void setOrderId(final Long orderId) {
        this.orderId = orderId;
    }

    public void setInvoiceValue(final BigDecimal invoiceValue) {
        this.invoiceValue = invoiceValue;
    }

    public void setInvoiceHeader(final String invoiceHeader) {
        this.invoiceHeader = invoiceHeader;
    }

    public void setOptType(final Integer optType) {
        this.optType = optType;
    }

    public void setOptStatus(final Integer optStatus) {
        this.optStatus = optStatus;
    }

    public void setOptUser(final Long optUser) {
        this.optUser = optUser;
    }

    public void setOptTime(final Date optTime) {
        this.optTime = optTime;
    }

    /**
     * 失败/结果说明：失败时写原因（已做用户可见文案清洗），红冲成功写红字发票号，成功留空
     */
    public void setReason(final String reason) {
        this.reason = reason;
    }

    public void setOptUserName(final String optUserName) {
        this.optUserName = optUserName;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setOrderType(final Integer orderType) {
        this.orderType = orderType;
    }

    public void setOutTradeNo(final String outTradeNo) {
        this.outTradeNo = outTradeNo;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpInvoiceOperateLog)) return false;
        final ZpInvoiceOperateLog other = (ZpInvoiceOperateLog) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$invoiceRecordId = this.getInvoiceRecordId();
        final Object other$invoiceRecordId = other.getInvoiceRecordId();
        if (this$invoiceRecordId == null ? other$invoiceRecordId != null : !this$invoiceRecordId.equals(other$invoiceRecordId)) return false;
        final Object this$orderId = this.getOrderId();
        final Object other$orderId = other.getOrderId();
        if (this$orderId == null ? other$orderId != null : !this$orderId.equals(other$orderId)) return false;
        final Object this$optType = this.getOptType();
        final Object other$optType = other.getOptType();
        if (this$optType == null ? other$optType != null : !this$optType.equals(other$optType)) return false;
        final Object this$optStatus = this.getOptStatus();
        final Object other$optStatus = other.getOptStatus();
        if (this$optStatus == null ? other$optStatus != null : !this$optStatus.equals(other$optStatus)) return false;
        final Object this$optUser = this.getOptUser();
        final Object other$optUser = other.getOptUser();
        if (this$optUser == null ? other$optUser != null : !this$optUser.equals(other$optUser)) return false;
        final Object this$orderType = this.getOrderType();
        final Object other$orderType = other.getOrderType();
        if (this$orderType == null ? other$orderType != null : !this$orderType.equals(other$orderType)) return false;
        final Object this$invoiceValue = this.getInvoiceValue();
        final Object other$invoiceValue = other.getInvoiceValue();
        if (this$invoiceValue == null ? other$invoiceValue != null : !this$invoiceValue.equals(other$invoiceValue)) return false;
        final Object this$invoiceHeader = this.getInvoiceHeader();
        final Object other$invoiceHeader = other.getInvoiceHeader();
        if (this$invoiceHeader == null ? other$invoiceHeader != null : !this$invoiceHeader.equals(other$invoiceHeader)) return false;
        final Object this$optTime = this.getOptTime();
        final Object other$optTime = other.getOptTime();
        if (this$optTime == null ? other$optTime != null : !this$optTime.equals(other$optTime)) return false;
        final Object this$reason = this.getReason();
        final Object other$reason = other.getReason();
        if (this$reason == null ? other$reason != null : !this$reason.equals(other$reason)) return false;
        final Object this$optUserName = this.getOptUserName();
        final Object other$optUserName = other.getOptUserName();
        if (this$optUserName == null ? other$optUserName != null : !this$optUserName.equals(other$optUserName)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$outTradeNo = this.getOutTradeNo();
        final Object other$outTradeNo = other.getOutTradeNo();
        if (this$outTradeNo == null ? other$outTradeNo != null : !this$outTradeNo.equals(other$outTradeNo)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpInvoiceOperateLog;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $invoiceRecordId = this.getInvoiceRecordId();
        result = result * PRIME + ($invoiceRecordId == null ? 43 : $invoiceRecordId.hashCode());
        final Object $orderId = this.getOrderId();
        result = result * PRIME + ($orderId == null ? 43 : $orderId.hashCode());
        final Object $optType = this.getOptType();
        result = result * PRIME + ($optType == null ? 43 : $optType.hashCode());
        final Object $optStatus = this.getOptStatus();
        result = result * PRIME + ($optStatus == null ? 43 : $optStatus.hashCode());
        final Object $optUser = this.getOptUser();
        result = result * PRIME + ($optUser == null ? 43 : $optUser.hashCode());
        final Object $orderType = this.getOrderType();
        result = result * PRIME + ($orderType == null ? 43 : $orderType.hashCode());
        final Object $invoiceValue = this.getInvoiceValue();
        result = result * PRIME + ($invoiceValue == null ? 43 : $invoiceValue.hashCode());
        final Object $invoiceHeader = this.getInvoiceHeader();
        result = result * PRIME + ($invoiceHeader == null ? 43 : $invoiceHeader.hashCode());
        final Object $optTime = this.getOptTime();
        result = result * PRIME + ($optTime == null ? 43 : $optTime.hashCode());
        final Object $reason = this.getReason();
        result = result * PRIME + ($reason == null ? 43 : $reason.hashCode());
        final Object $optUserName = this.getOptUserName();
        result = result * PRIME + ($optUserName == null ? 43 : $optUserName.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $outTradeNo = this.getOutTradeNo();
        result = result * PRIME + ($outTradeNo == null ? 43 : $outTradeNo.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpInvoiceOperateLog(id=" + this.getId() + ", shId=" + this.getShId() + ", invoiceRecordId=" + this.getInvoiceRecordId() + ", orderId=" + this.getOrderId() + ", invoiceValue=" + this.getInvoiceValue() + ", invoiceHeader=" + this.getInvoiceHeader() + ", optType=" + this.getOptType() + ", optStatus=" + this.getOptStatus() + ", optUser=" + this.getOptUser() + ", optTime=" + this.getOptTime() + ", reason=" + this.getReason() + ", optUserName=" + this.getOptUserName() + ", title=" + this.getTitle() + ", orderType=" + this.getOrderType() + ", outTradeNo=" + this.getOutTradeNo() + ")";
    }

    public ZpInvoiceOperateLog() {
    }

    public ZpInvoiceOperateLog(final Long id, final Integer shId, final Long invoiceRecordId, final Long orderId, final BigDecimal invoiceValue, final String invoiceHeader, final Integer optType, final Integer optStatus, final Long optUser, final Date optTime, final String reason, final String optUserName, final String title, final Integer orderType, final String outTradeNo) {
        this.id = id;
        this.shId = shId;
        this.invoiceRecordId = invoiceRecordId;
        this.orderId = orderId;
        this.invoiceValue = invoiceValue;
        this.invoiceHeader = invoiceHeader;
        this.optType = optType;
        this.optStatus = optStatus;
        this.optUser = optUser;
        this.optTime = optTime;
        this.reason = reason;
        this.optUserName = optUserName;
        this.title = title;
        this.orderType = orderType;
        this.outTradeNo = outTradeNo;
    }
}
