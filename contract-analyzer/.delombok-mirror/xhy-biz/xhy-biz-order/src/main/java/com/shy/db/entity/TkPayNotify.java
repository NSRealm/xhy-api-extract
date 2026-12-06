package com.shy.db.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.common.annotation.Desensitization;
import com.shy.common.enums.DesensitizationTypeEnum;
import com.shy.common.itfc.TaskCommitSupport;
import com.shy.common.util.Valid;
import com.shy.common.itfc.DisposeJobName;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Table(name = "`zp_pay_notify`")
public class TkPayNotify implements Serializable, DisposeJobName, TaskCommitSupport {
    /**
     * 主键
     */
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @NotNull(groups = Valid.Update.class, message = "id can\'t be null")
    private Integer id;
    @Column(name = "`branch_id`")
    private Integer branchId;
    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    @NotNull(message = "shId can\'t be null")
    private Integer shId;
    /**
     * userid
     */
    @Column(name = "`user_id`")
    @NotNull(message = "userId can\'t be null")
    private Long userId;
    @Column(name = "`member_id`")
    @NotNull(message = "memberId can\'t be null")
    private Long memberId;
    @Column(name = "`wx_open_id`")
    @JsonIgnore
    private String wxOpenId;
    /**
     * @see com.shy.db.enums.OrderTypeEnum
     */
    @Column(name = "`order_type`")
    @NotNull(message = "orderType can\'t be null")
    private Integer orderType;
    @Column(name = "`pay_account_id`")
    private Integer payAccountId;
    /**
     * 订单号，目前为jobId
     */
    @Column(name = "`order_sn`")
    private String orderSn;
    /**
     * 订单关联的业务id（项目申报缴费时这里存缴费节点的id）
     */
    @Column(name = "`biz_id`")
    private Long bizId;
    /**
     * 商户订单号
     */
    @Column(name = "`out_trade_no`")
    private String outTradeNo;
    /**
     * 微信支付订单号
     */
    @Column(name = "`transaction_id`")
    private String transactionId;
    /**
     * 订单实际支付金额
     */
    @Column(name = "`total_fee`")
    private BigDecimal totalFee;
    /**
     * 应付金额(票种和附加费用金额)
     */
    @Column(name = "`order_fee`")
    private BigDecimal orderFee;
    /**
     * 退款金额
     */
    @Column(name = "`refund_fee`")
    private BigDecimal refundFee;
    /**
     * 是否软删除1表示删除
     */
    @Column(name = "`deleted`")
    private Integer deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * -4 对公驳回 -3 对公审核未到账  -2 待支付  -1 已退款 0对公待审核 1支付成功
     */
    @Column(name = "`pay_status`")
    private Integer payStatus;
    @Column(name = "`executor_id`")
    private Long executorId;
    @Column(name = "`address_id`")
    private Integer addressId;
    @Column(name = "`express_no`")
    private String expressNo;
    /**
     * 退款状态 0 初始状态 1 等待审核 2 等待退款  3  退款成功 4 拒绝退款
     */
    @Column(name = "`refund_status`")
    private Integer refundStatus;
    /**
     * 申请退款时间/退款时间
     */
    @Column(name = "`refund_time`")
    private Date refundTime;
    @Column(name = "`pay_time`")
    private Date payTime;
    /**
     */
    @Column(name = "`pay_type`")
    private Integer payType;
    @Column(name = "`invoice_id`")
    private Long invoiceId;
    @Column(name = "`note`")
    private String note;
    @Column(name = "`tips`")
    private String tips;
    @Column(name = "`pay_ticket`")
    private String payTicket;
    /**
     * 审核人用户id
     */
    @Column(name = "`audit_user_id`")
    private Long auditUserId;
    @Transient
    private String username;
    @Transient
    private String jobName;
    @Transient
    private BigDecimal membershipFees;
    @Transient
    private String companyName;
    @Transient
    private String companyJob;
    @Transient
    @Desensitization(DesensitizationTypeEnum.MOBILE_PHONE)
    private String mobile;
    @Transient
    private String feeName;
    @Transient
    private String paySubject;
    @Transient
    private String paymentYear;
    @Transient
    private String title;
    @Transient
    private String adminName;
    @Transient
    private Boolean specialTicket;
    @Transient
    private Boolean multiInvoice;
    @Transient
    private Integer invoiceStatus;
    @Transient
    private String invoiceDownloadUrl;
    @Transient
    private String autoInvoiceReason;
    /**
     * 红字发票号码（红冲成功后回填，供列表核对/展示；来自 zp_invoice_record.red_invoice_num）
     */
    @Transient
    private String redInvoiceNum;
    @Transient
    private Boolean notified;
    @Transient
    private String branchName;
    @Transient
    private BigDecimal actualFee;
    @Transient
    private String memberName;
    @Transient
    private String invoiceHeader;
    /**
     * 发票抬头税号
     */
    @Transient
    private String invoiceTaxNo;
    @Transient
    private Long requestId;
    @Transient
    private String auditUserName;
    @Transient
    private Boolean groupDiscountOrder;

    public BigDecimal getActualFee() {
        if (totalFee != null && refundFee != null) {
            return totalFee.subtract(refundFee);
        }
        return totalFee;
    }

    @Transient
    public String getPayResult() {
        if (refundStatus != null && payStatus != null) {
            if (refundStatus == 2) return "等待退款";
            if (refundStatus == 3) return "已退款";
            if (refundStatus == 4) return "拒绝退款";
            if (refundStatus == 5) return "退款中";
            if (payStatus == -1) return "已退款";
            if (refundStatus == 6) return "部分退款";
            if (payStatus == 0) return "待复核";
            if (payStatus == -3) return "未到账";
            if (payStatus == -4) return "驳回重填";
            if (payStatus == 1) {
                if (totalFee == null || totalFee.equals(BigDecimal.ZERO)) {
                    return "无需付款";
                } else {
                    return "已到账";
                }
            }
        }
        return "";
    }

    public TkPayNotify() {
    }

    /**
     * 主键
     */
    public Integer getId() {
        return this.id;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * userid
     */
    public Long getUserId() {
        return this.userId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public String getWxOpenId() {
        return this.wxOpenId;
    }

    /**
     * @see com.shy.db.enums.OrderTypeEnum
     */
    public Integer getOrderType() {
        return this.orderType;
    }

    public Integer getPayAccountId() {
        return this.payAccountId;
    }

    /**
     * 订单号，目前为jobId
     */
    public String getOrderSn() {
        return this.orderSn;
    }

    /**
     * 订单关联的业务id（项目申报缴费时这里存缴费节点的id）
     */
    public Long getBizId() {
        return this.bizId;
    }

    /**
     * 商户订单号
     */
    public String getOutTradeNo() {
        return this.outTradeNo;
    }

    /**
     * 微信支付订单号
     */
    public String getTransactionId() {
        return this.transactionId;
    }

    /**
     * 订单实际支付金额
     */
    public BigDecimal getTotalFee() {
        return this.totalFee;
    }

    /**
     * 应付金额(票种和附加费用金额)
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

    /**
     * 是否软删除1表示删除
     */
    public Integer getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * -4 对公驳回 -3 对公审核未到账  -2 待支付  -1 已退款 0对公待审核 1支付成功
     */
    public Integer getPayStatus() {
        return this.payStatus;
    }

    public Long getExecutorId() {
        return this.executorId;
    }

    public Integer getAddressId() {
        return this.addressId;
    }

    public String getExpressNo() {
        return this.expressNo;
    }

    /**
     * 退款状态 0 初始状态 1 等待审核 2 等待退款  3  退款成功 4 拒绝退款
     */
    public Integer getRefundStatus() {
        return this.refundStatus;
    }

    /**
     * 申请退款时间/退款时间
     */
    public Date getRefundTime() {
        return this.refundTime;
    }

    public Date getPayTime() {
        return this.payTime;
    }

    /**
     */
    public Integer getPayType() {
        return this.payType;
    }

    public Long getInvoiceId() {
        return this.invoiceId;
    }

    public String getNote() {
        return this.note;
    }

    public String getTips() {
        return this.tips;
    }

    public String getPayTicket() {
        return this.payTicket;
    }

    /**
     * 审核人用户id
     */
    public Long getAuditUserId() {
        return this.auditUserId;
    }

    public String getUsername() {
        return this.username;
    }

    public String getJobName() {
        return this.jobName;
    }

    public BigDecimal getMembershipFees() {
        return this.membershipFees;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getFeeName() {
        return this.feeName;
    }

    public String getPaySubject() {
        return this.paySubject;
    }

    public String getPaymentYear() {
        return this.paymentYear;
    }

    public String getTitle() {
        return this.title;
    }

    public String getAdminName() {
        return this.adminName;
    }

    public Boolean getSpecialTicket() {
        return this.specialTicket;
    }

    public Boolean getMultiInvoice() {
        return this.multiInvoice;
    }

    public Integer getInvoiceStatus() {
        return this.invoiceStatus;
    }

    public String getInvoiceDownloadUrl() {
        return this.invoiceDownloadUrl;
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

    public Boolean getNotified() {
        return this.notified;
    }

    public String getBranchName() {
        return this.branchName;
    }

    public String getMemberName() {
        return this.memberName;
    }

    public String getInvoiceHeader() {
        return this.invoiceHeader;
    }

    /**
     * 发票抬头税号
     */
    public String getInvoiceTaxNo() {
        return this.invoiceTaxNo;
    }

    public Long getRequestId() {
        return this.requestId;
    }

    public String getAuditUserName() {
        return this.auditUserName;
    }

    public Boolean getGroupDiscountOrder() {
        return this.groupDiscountOrder;
    }

    /**
     * 主键
     */
    public void setId(final Integer id) {
        this.id = id;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * userid
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    @JsonIgnore
    public void setWxOpenId(final String wxOpenId) {
        this.wxOpenId = wxOpenId;
    }

    /**
     * @see com.shy.db.enums.OrderTypeEnum
     */
    public void setOrderType(final Integer orderType) {
        this.orderType = orderType;
    }

    public void setPayAccountId(final Integer payAccountId) {
        this.payAccountId = payAccountId;
    }

    /**
     * 订单号，目前为jobId
     */
    public void setOrderSn(final String orderSn) {
        this.orderSn = orderSn;
    }

    /**
     * 订单关联的业务id（项目申报缴费时这里存缴费节点的id）
     */
    public void setBizId(final Long bizId) {
        this.bizId = bizId;
    }

    /**
     * 商户订单号
     */
    public void setOutTradeNo(final String outTradeNo) {
        this.outTradeNo = outTradeNo;
    }

    /**
     * 微信支付订单号
     */
    public void setTransactionId(final String transactionId) {
        this.transactionId = transactionId;
    }

    /**
     * 订单实际支付金额
     */
    public void setTotalFee(final BigDecimal totalFee) {
        this.totalFee = totalFee;
    }

    /**
     * 应付金额(票种和附加费用金额)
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

    /**
     * 是否软删除1表示删除
     */
    public void setDeleted(final Integer deleted) {
        this.deleted = deleted;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * -4 对公驳回 -3 对公审核未到账  -2 待支付  -1 已退款 0对公待审核 1支付成功
     */
    public void setPayStatus(final Integer payStatus) {
        this.payStatus = payStatus;
    }

    public void setExecutorId(final Long executorId) {
        this.executorId = executorId;
    }

    public void setAddressId(final Integer addressId) {
        this.addressId = addressId;
    }

    public void setExpressNo(final String expressNo) {
        this.expressNo = expressNo;
    }

    /**
     * 退款状态 0 初始状态 1 等待审核 2 等待退款  3  退款成功 4 拒绝退款
     */
    public void setRefundStatus(final Integer refundStatus) {
        this.refundStatus = refundStatus;
    }

    /**
     * 申请退款时间/退款时间
     */
    public void setRefundTime(final Date refundTime) {
        this.refundTime = refundTime;
    }

    public void setPayTime(final Date payTime) {
        this.payTime = payTime;
    }

    /**
     */
    public void setPayType(final Integer payType) {
        this.payType = payType;
    }

    public void setInvoiceId(final Long invoiceId) {
        this.invoiceId = invoiceId;
    }

    public void setNote(final String note) {
        this.note = note;
    }

    public void setTips(final String tips) {
        this.tips = tips;
    }

    public void setPayTicket(final String payTicket) {
        this.payTicket = payTicket;
    }

    /**
     * 审核人用户id
     */
    public void setAuditUserId(final Long auditUserId) {
        this.auditUserId = auditUserId;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setMembershipFees(final BigDecimal membershipFees) {
        this.membershipFees = membershipFees;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setFeeName(final String feeName) {
        this.feeName = feeName;
    }

    public void setPaySubject(final String paySubject) {
        this.paySubject = paySubject;
    }

    public void setPaymentYear(final String paymentYear) {
        this.paymentYear = paymentYear;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setAdminName(final String adminName) {
        this.adminName = adminName;
    }

    public void setSpecialTicket(final Boolean specialTicket) {
        this.specialTicket = specialTicket;
    }

    public void setMultiInvoice(final Boolean multiInvoice) {
        this.multiInvoice = multiInvoice;
    }

    public void setInvoiceStatus(final Integer invoiceStatus) {
        this.invoiceStatus = invoiceStatus;
    }

    public void setInvoiceDownloadUrl(final String invoiceDownloadUrl) {
        this.invoiceDownloadUrl = invoiceDownloadUrl;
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

    public void setNotified(final Boolean notified) {
        this.notified = notified;
    }

    public void setBranchName(final String branchName) {
        this.branchName = branchName;
    }

    public void setActualFee(final BigDecimal actualFee) {
        this.actualFee = actualFee;
    }

    public void setMemberName(final String memberName) {
        this.memberName = memberName;
    }

    public void setInvoiceHeader(final String invoiceHeader) {
        this.invoiceHeader = invoiceHeader;
    }

    /**
     * 发票抬头税号
     */
    public void setInvoiceTaxNo(final String invoiceTaxNo) {
        this.invoiceTaxNo = invoiceTaxNo;
    }

    public void setRequestId(final Long requestId) {
        this.requestId = requestId;
    }

    public void setAuditUserName(final String auditUserName) {
        this.auditUserName = auditUserName;
    }

    public void setGroupDiscountOrder(final Boolean groupDiscountOrder) {
        this.groupDiscountOrder = groupDiscountOrder;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TkPayNotify)) return false;
        final TkPayNotify other = (TkPayNotify) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$orderType = this.getOrderType();
        final Object other$orderType = other.getOrderType();
        if (this$orderType == null ? other$orderType != null : !this$orderType.equals(other$orderType)) return false;
        final Object this$payAccountId = this.getPayAccountId();
        final Object other$payAccountId = other.getPayAccountId();
        if (this$payAccountId == null ? other$payAccountId != null : !this$payAccountId.equals(other$payAccountId)) return false;
        final Object this$bizId = this.getBizId();
        final Object other$bizId = other.getBizId();
        if (this$bizId == null ? other$bizId != null : !this$bizId.equals(other$bizId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$payStatus = this.getPayStatus();
        final Object other$payStatus = other.getPayStatus();
        if (this$payStatus == null ? other$payStatus != null : !this$payStatus.equals(other$payStatus)) return false;
        final Object this$executorId = this.getExecutorId();
        final Object other$executorId = other.getExecutorId();
        if (this$executorId == null ? other$executorId != null : !this$executorId.equals(other$executorId)) return false;
        final Object this$addressId = this.getAddressId();
        final Object other$addressId = other.getAddressId();
        if (this$addressId == null ? other$addressId != null : !this$addressId.equals(other$addressId)) return false;
        final Object this$refundStatus = this.getRefundStatus();
        final Object other$refundStatus = other.getRefundStatus();
        if (this$refundStatus == null ? other$refundStatus != null : !this$refundStatus.equals(other$refundStatus)) return false;
        final Object this$payType = this.getPayType();
        final Object other$payType = other.getPayType();
        if (this$payType == null ? other$payType != null : !this$payType.equals(other$payType)) return false;
        final Object this$invoiceId = this.getInvoiceId();
        final Object other$invoiceId = other.getInvoiceId();
        if (this$invoiceId == null ? other$invoiceId != null : !this$invoiceId.equals(other$invoiceId)) return false;
        final Object this$auditUserId = this.getAuditUserId();
        final Object other$auditUserId = other.getAuditUserId();
        if (this$auditUserId == null ? other$auditUserId != null : !this$auditUserId.equals(other$auditUserId)) return false;
        final Object this$specialTicket = this.getSpecialTicket();
        final Object other$specialTicket = other.getSpecialTicket();
        if (this$specialTicket == null ? other$specialTicket != null : !this$specialTicket.equals(other$specialTicket)) return false;
        final Object this$multiInvoice = this.getMultiInvoice();
        final Object other$multiInvoice = other.getMultiInvoice();
        if (this$multiInvoice == null ? other$multiInvoice != null : !this$multiInvoice.equals(other$multiInvoice)) return false;
        final Object this$invoiceStatus = this.getInvoiceStatus();
        final Object other$invoiceStatus = other.getInvoiceStatus();
        if (this$invoiceStatus == null ? other$invoiceStatus != null : !this$invoiceStatus.equals(other$invoiceStatus)) return false;
        final Object this$notified = this.getNotified();
        final Object other$notified = other.getNotified();
        if (this$notified == null ? other$notified != null : !this$notified.equals(other$notified)) return false;
        final Object this$requestId = this.getRequestId();
        final Object other$requestId = other.getRequestId();
        if (this$requestId == null ? other$requestId != null : !this$requestId.equals(other$requestId)) return false;
        final Object this$groupDiscountOrder = this.getGroupDiscountOrder();
        final Object other$groupDiscountOrder = other.getGroupDiscountOrder();
        if (this$groupDiscountOrder == null ? other$groupDiscountOrder != null : !this$groupDiscountOrder.equals(other$groupDiscountOrder)) return false;
        final Object this$wxOpenId = this.getWxOpenId();
        final Object other$wxOpenId = other.getWxOpenId();
        if (this$wxOpenId == null ? other$wxOpenId != null : !this$wxOpenId.equals(other$wxOpenId)) return false;
        final Object this$orderSn = this.getOrderSn();
        final Object other$orderSn = other.getOrderSn();
        if (this$orderSn == null ? other$orderSn != null : !this$orderSn.equals(other$orderSn)) return false;
        final Object this$outTradeNo = this.getOutTradeNo();
        final Object other$outTradeNo = other.getOutTradeNo();
        if (this$outTradeNo == null ? other$outTradeNo != null : !this$outTradeNo.equals(other$outTradeNo)) return false;
        final Object this$transactionId = this.getTransactionId();
        final Object other$transactionId = other.getTransactionId();
        if (this$transactionId == null ? other$transactionId != null : !this$transactionId.equals(other$transactionId)) return false;
        final Object this$totalFee = this.getTotalFee();
        final Object other$totalFee = other.getTotalFee();
        if (this$totalFee == null ? other$totalFee != null : !this$totalFee.equals(other$totalFee)) return false;
        final Object this$orderFee = this.getOrderFee();
        final Object other$orderFee = other.getOrderFee();
        if (this$orderFee == null ? other$orderFee != null : !this$orderFee.equals(other$orderFee)) return false;
        final Object this$refundFee = this.getRefundFee();
        final Object other$refundFee = other.getRefundFee();
        if (this$refundFee == null ? other$refundFee != null : !this$refundFee.equals(other$refundFee)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$expressNo = this.getExpressNo();
        final Object other$expressNo = other.getExpressNo();
        if (this$expressNo == null ? other$expressNo != null : !this$expressNo.equals(other$expressNo)) return false;
        final Object this$refundTime = this.getRefundTime();
        final Object other$refundTime = other.getRefundTime();
        if (this$refundTime == null ? other$refundTime != null : !this$refundTime.equals(other$refundTime)) return false;
        final Object this$payTime = this.getPayTime();
        final Object other$payTime = other.getPayTime();
        if (this$payTime == null ? other$payTime != null : !this$payTime.equals(other$payTime)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$tips = this.getTips();
        final Object other$tips = other.getTips();
        if (this$tips == null ? other$tips != null : !this$tips.equals(other$tips)) return false;
        final Object this$payTicket = this.getPayTicket();
        final Object other$payTicket = other.getPayTicket();
        if (this$payTicket == null ? other$payTicket != null : !this$payTicket.equals(other$payTicket)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$membershipFees = this.getMembershipFees();
        final Object other$membershipFees = other.getMembershipFees();
        if (this$membershipFees == null ? other$membershipFees != null : !this$membershipFees.equals(other$membershipFees)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$feeName = this.getFeeName();
        final Object other$feeName = other.getFeeName();
        if (this$feeName == null ? other$feeName != null : !this$feeName.equals(other$feeName)) return false;
        final Object this$paySubject = this.getPaySubject();
        final Object other$paySubject = other.getPaySubject();
        if (this$paySubject == null ? other$paySubject != null : !this$paySubject.equals(other$paySubject)) return false;
        final Object this$paymentYear = this.getPaymentYear();
        final Object other$paymentYear = other.getPaymentYear();
        if (this$paymentYear == null ? other$paymentYear != null : !this$paymentYear.equals(other$paymentYear)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$adminName = this.getAdminName();
        final Object other$adminName = other.getAdminName();
        if (this$adminName == null ? other$adminName != null : !this$adminName.equals(other$adminName)) return false;
        final Object this$invoiceDownloadUrl = this.getInvoiceDownloadUrl();
        final Object other$invoiceDownloadUrl = other.getInvoiceDownloadUrl();
        if (this$invoiceDownloadUrl == null ? other$invoiceDownloadUrl != null : !this$invoiceDownloadUrl.equals(other$invoiceDownloadUrl)) return false;
        final Object this$autoInvoiceReason = this.getAutoInvoiceReason();
        final Object other$autoInvoiceReason = other.getAutoInvoiceReason();
        if (this$autoInvoiceReason == null ? other$autoInvoiceReason != null : !this$autoInvoiceReason.equals(other$autoInvoiceReason)) return false;
        final Object this$redInvoiceNum = this.getRedInvoiceNum();
        final Object other$redInvoiceNum = other.getRedInvoiceNum();
        if (this$redInvoiceNum == null ? other$redInvoiceNum != null : !this$redInvoiceNum.equals(other$redInvoiceNum)) return false;
        final Object this$branchName = this.getBranchName();
        final Object other$branchName = other.getBranchName();
        if (this$branchName == null ? other$branchName != null : !this$branchName.equals(other$branchName)) return false;
        final Object this$actualFee = this.getActualFee();
        final Object other$actualFee = other.getActualFee();
        if (this$actualFee == null ? other$actualFee != null : !this$actualFee.equals(other$actualFee)) return false;
        final Object this$memberName = this.getMemberName();
        final Object other$memberName = other.getMemberName();
        if (this$memberName == null ? other$memberName != null : !this$memberName.equals(other$memberName)) return false;
        final Object this$invoiceHeader = this.getInvoiceHeader();
        final Object other$invoiceHeader = other.getInvoiceHeader();
        if (this$invoiceHeader == null ? other$invoiceHeader != null : !this$invoiceHeader.equals(other$invoiceHeader)) return false;
        final Object this$invoiceTaxNo = this.getInvoiceTaxNo();
        final Object other$invoiceTaxNo = other.getInvoiceTaxNo();
        if (this$invoiceTaxNo == null ? other$invoiceTaxNo != null : !this$invoiceTaxNo.equals(other$invoiceTaxNo)) return false;
        final Object this$auditUserName = this.getAuditUserName();
        final Object other$auditUserName = other.getAuditUserName();
        if (this$auditUserName == null ? other$auditUserName != null : !this$auditUserName.equals(other$auditUserName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof TkPayNotify;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $orderType = this.getOrderType();
        result = result * PRIME + ($orderType == null ? 43 : $orderType.hashCode());
        final Object $payAccountId = this.getPayAccountId();
        result = result * PRIME + ($payAccountId == null ? 43 : $payAccountId.hashCode());
        final Object $bizId = this.getBizId();
        result = result * PRIME + ($bizId == null ? 43 : $bizId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $payStatus = this.getPayStatus();
        result = result * PRIME + ($payStatus == null ? 43 : $payStatus.hashCode());
        final Object $executorId = this.getExecutorId();
        result = result * PRIME + ($executorId == null ? 43 : $executorId.hashCode());
        final Object $addressId = this.getAddressId();
        result = result * PRIME + ($addressId == null ? 43 : $addressId.hashCode());
        final Object $refundStatus = this.getRefundStatus();
        result = result * PRIME + ($refundStatus == null ? 43 : $refundStatus.hashCode());
        final Object $payType = this.getPayType();
        result = result * PRIME + ($payType == null ? 43 : $payType.hashCode());
        final Object $invoiceId = this.getInvoiceId();
        result = result * PRIME + ($invoiceId == null ? 43 : $invoiceId.hashCode());
        final Object $auditUserId = this.getAuditUserId();
        result = result * PRIME + ($auditUserId == null ? 43 : $auditUserId.hashCode());
        final Object $specialTicket = this.getSpecialTicket();
        result = result * PRIME + ($specialTicket == null ? 43 : $specialTicket.hashCode());
        final Object $multiInvoice = this.getMultiInvoice();
        result = result * PRIME + ($multiInvoice == null ? 43 : $multiInvoice.hashCode());
        final Object $invoiceStatus = this.getInvoiceStatus();
        result = result * PRIME + ($invoiceStatus == null ? 43 : $invoiceStatus.hashCode());
        final Object $notified = this.getNotified();
        result = result * PRIME + ($notified == null ? 43 : $notified.hashCode());
        final Object $requestId = this.getRequestId();
        result = result * PRIME + ($requestId == null ? 43 : $requestId.hashCode());
        final Object $groupDiscountOrder = this.getGroupDiscountOrder();
        result = result * PRIME + ($groupDiscountOrder == null ? 43 : $groupDiscountOrder.hashCode());
        final Object $wxOpenId = this.getWxOpenId();
        result = result * PRIME + ($wxOpenId == null ? 43 : $wxOpenId.hashCode());
        final Object $orderSn = this.getOrderSn();
        result = result * PRIME + ($orderSn == null ? 43 : $orderSn.hashCode());
        final Object $outTradeNo = this.getOutTradeNo();
        result = result * PRIME + ($outTradeNo == null ? 43 : $outTradeNo.hashCode());
        final Object $transactionId = this.getTransactionId();
        result = result * PRIME + ($transactionId == null ? 43 : $transactionId.hashCode());
        final Object $totalFee = this.getTotalFee();
        result = result * PRIME + ($totalFee == null ? 43 : $totalFee.hashCode());
        final Object $orderFee = this.getOrderFee();
        result = result * PRIME + ($orderFee == null ? 43 : $orderFee.hashCode());
        final Object $refundFee = this.getRefundFee();
        result = result * PRIME + ($refundFee == null ? 43 : $refundFee.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $expressNo = this.getExpressNo();
        result = result * PRIME + ($expressNo == null ? 43 : $expressNo.hashCode());
        final Object $refundTime = this.getRefundTime();
        result = result * PRIME + ($refundTime == null ? 43 : $refundTime.hashCode());
        final Object $payTime = this.getPayTime();
        result = result * PRIME + ($payTime == null ? 43 : $payTime.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $tips = this.getTips();
        result = result * PRIME + ($tips == null ? 43 : $tips.hashCode());
        final Object $payTicket = this.getPayTicket();
        result = result * PRIME + ($payTicket == null ? 43 : $payTicket.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $membershipFees = this.getMembershipFees();
        result = result * PRIME + ($membershipFees == null ? 43 : $membershipFees.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $feeName = this.getFeeName();
        result = result * PRIME + ($feeName == null ? 43 : $feeName.hashCode());
        final Object $paySubject = this.getPaySubject();
        result = result * PRIME + ($paySubject == null ? 43 : $paySubject.hashCode());
        final Object $paymentYear = this.getPaymentYear();
        result = result * PRIME + ($paymentYear == null ? 43 : $paymentYear.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $adminName = this.getAdminName();
        result = result * PRIME + ($adminName == null ? 43 : $adminName.hashCode());
        final Object $invoiceDownloadUrl = this.getInvoiceDownloadUrl();
        result = result * PRIME + ($invoiceDownloadUrl == null ? 43 : $invoiceDownloadUrl.hashCode());
        final Object $autoInvoiceReason = this.getAutoInvoiceReason();
        result = result * PRIME + ($autoInvoiceReason == null ? 43 : $autoInvoiceReason.hashCode());
        final Object $redInvoiceNum = this.getRedInvoiceNum();
        result = result * PRIME + ($redInvoiceNum == null ? 43 : $redInvoiceNum.hashCode());
        final Object $branchName = this.getBranchName();
        result = result * PRIME + ($branchName == null ? 43 : $branchName.hashCode());
        final Object $actualFee = this.getActualFee();
        result = result * PRIME + ($actualFee == null ? 43 : $actualFee.hashCode());
        final Object $memberName = this.getMemberName();
        result = result * PRIME + ($memberName == null ? 43 : $memberName.hashCode());
        final Object $invoiceHeader = this.getInvoiceHeader();
        result = result * PRIME + ($invoiceHeader == null ? 43 : $invoiceHeader.hashCode());
        final Object $invoiceTaxNo = this.getInvoiceTaxNo();
        result = result * PRIME + ($invoiceTaxNo == null ? 43 : $invoiceTaxNo.hashCode());
        final Object $auditUserName = this.getAuditUserName();
        result = result * PRIME + ($auditUserName == null ? 43 : $auditUserName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TkPayNotify(id=" + this.getId() + ", branchId=" + this.getBranchId() + ", shId=" + this.getShId() + ", userId=" + this.getUserId() + ", memberId=" + this.getMemberId() + ", wxOpenId=" + this.getWxOpenId() + ", orderType=" + this.getOrderType() + ", payAccountId=" + this.getPayAccountId() + ", orderSn=" + this.getOrderSn() + ", bizId=" + this.getBizId() + ", outTradeNo=" + this.getOutTradeNo() + ", transactionId=" + this.getTransactionId() + ", totalFee=" + this.getTotalFee() + ", orderFee=" + this.getOrderFee() + ", refundFee=" + this.getRefundFee() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", payStatus=" + this.getPayStatus() + ", executorId=" + this.getExecutorId() + ", addressId=" + this.getAddressId() + ", expressNo=" + this.getExpressNo() + ", refundStatus=" + this.getRefundStatus() + ", refundTime=" + this.getRefundTime() + ", payTime=" + this.getPayTime() + ", payType=" + this.getPayType() + ", invoiceId=" + this.getInvoiceId() + ", note=" + this.getNote() + ", tips=" + this.getTips() + ", payTicket=" + this.getPayTicket() + ", auditUserId=" + this.getAuditUserId() + ", username=" + this.getUsername() + ", jobName=" + this.getJobName() + ", membershipFees=" + this.getMembershipFees() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", mobile=" + this.getMobile() + ", feeName=" + this.getFeeName() + ", paySubject=" + this.getPaySubject() + ", paymentYear=" + this.getPaymentYear() + ", title=" + this.getTitle() + ", adminName=" + this.getAdminName() + ", specialTicket=" + this.getSpecialTicket() + ", multiInvoice=" + this.getMultiInvoice() + ", invoiceStatus=" + this.getInvoiceStatus() + ", invoiceDownloadUrl=" + this.getInvoiceDownloadUrl() + ", autoInvoiceReason=" + this.getAutoInvoiceReason() + ", redInvoiceNum=" + this.getRedInvoiceNum() + ", notified=" + this.getNotified() + ", branchName=" + this.getBranchName() + ", actualFee=" + this.getActualFee() + ", memberName=" + this.getMemberName() + ", invoiceHeader=" + this.getInvoiceHeader() + ", invoiceTaxNo=" + this.getInvoiceTaxNo() + ", requestId=" + this.getRequestId() + ", auditUserName=" + this.getAuditUserName() + ", groupDiscountOrder=" + this.getGroupDiscountOrder() + ")";
    }
}
