package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Table(name = "`xhy_chamber_order`")
public class XhyChamberOrder implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`admin_id`")
    private Long adminId;
    @Column(name = "`total_fee`")
    private BigDecimal totalFee;
    @Column(name = "`order_type`")
    private Integer orderType;
    @Column(name = "`order_sn`")
    private String orderSn;
    @Column(name = "`note`")
    private String note;
    @Column(name = "`subject_id`")
    private Long subjectId;
    @Column(name = "`pay_no`")
    private String payNo;
    @Column(name = "`pay_status`")
    private Integer payStatus;
    @Column(name = "`refund_status`")
    private Integer refundStatus;
    @Column(name = "`pay_time`")
    private Date payTime;
    /**
     * 财务填报支付时间（对账用，与系统 pay_time 区分）
     */
    @Column(name = "`pay_time_manual`")
    private Date payTimeManual;
    /**
     * 财务填报收款方 {@link com.shy.db.enums.PayeeEnum}
     */
    @Column(name = "`payee`")
    private Integer payee;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Integer deleted;
    @Column(name = "`invoice_record_id`")
    private Long invoiceRecordId;
    @Column(name = "`proof_url`")
    private String proofUrl;
    @Column(name = "`contract_url`")
    private String contractUrl;
    @Column(name = "`pay_type`")
    private Integer payType;
    @Column(name = "`is_deal`")
    private Boolean isDeal;
    @Column(name = "`need_invoice`")
    private Boolean needInvoice;
    @Column(name = "`purchase_type`")
    private Integer purchaseType;
    @Column(name = "`status`")
    private Integer status;
    /**
     * SSL 配置状态 0未配置 1配置中 2域名解析 3证书签发 4订单驳回 5证书撤销 6已部署
     */
    @Column(name = "`ssl_config_status`")
    private Integer sslConfigStatus;
    /**
     * 信查查证书订单 ID
     */
    @Column(name = "`ssl_xin_order_id`")
    private String sslXinOrderId;
    /**
     * 信查查证书 ID，自动更新回调按此匹配
     */
    @Column(name = "`cert_id`")
    private String certId;
    private static final long serialVersionUID = 1L;
    @Transient
    private String chamberName;
    @Transient
    private String goodsName;
    @Transient
    private String activityTitle;
    @Transient
    private String adminName;
    @Transient
    private String adminMobile;

    public XhyChamberOrder() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getAdminId() {
        return this.adminId;
    }

    public BigDecimal getTotalFee() {
        return this.totalFee;
    }

    public Integer getOrderType() {
        return this.orderType;
    }

    public String getOrderSn() {
        return this.orderSn;
    }

    public String getNote() {
        return this.note;
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    public String getPayNo() {
        return this.payNo;
    }

    public Integer getPayStatus() {
        return this.payStatus;
    }

    public Integer getRefundStatus() {
        return this.refundStatus;
    }

    public Date getPayTime() {
        return this.payTime;
    }

    /**
     * 财务填报支付时间（对账用，与系统 pay_time 区分）
     */
    public Date getPayTimeManual() {
        return this.payTimeManual;
    }

    /**
     * 财务填报收款方 {@link com.shy.db.enums.PayeeEnum}
     */
    public Integer getPayee() {
        return this.payee;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Integer getDeleted() {
        return this.deleted;
    }

    public Long getInvoiceRecordId() {
        return this.invoiceRecordId;
    }

    public String getProofUrl() {
        return this.proofUrl;
    }

    public String getContractUrl() {
        return this.contractUrl;
    }

    public Integer getPayType() {
        return this.payType;
    }

    public Boolean getIsDeal() {
        return this.isDeal;
    }

    public Boolean getNeedInvoice() {
        return this.needInvoice;
    }

    public Integer getPurchaseType() {
        return this.purchaseType;
    }

    public Integer getStatus() {
        return this.status;
    }

    /**
     * SSL 配置状态 0未配置 1配置中 2域名解析 3证书签发 4订单驳回 5证书撤销 6已部署
     */
    public Integer getSslConfigStatus() {
        return this.sslConfigStatus;
    }

    /**
     * 信查查证书订单 ID
     */
    public String getSslXinOrderId() {
        return this.sslXinOrderId;
    }

    /**
     * 信查查证书 ID，自动更新回调按此匹配
     */
    public String getCertId() {
        return this.certId;
    }

    public String getChamberName() {
        return this.chamberName;
    }

    public String getGoodsName() {
        return this.goodsName;
    }

    public String getActivityTitle() {
        return this.activityTitle;
    }

    public String getAdminName() {
        return this.adminName;
    }

    public String getAdminMobile() {
        return this.adminMobile;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setAdminId(final Long adminId) {
        this.adminId = adminId;
    }

    public void setTotalFee(final BigDecimal totalFee) {
        this.totalFee = totalFee;
    }

    public void setOrderType(final Integer orderType) {
        this.orderType = orderType;
    }

    public void setOrderSn(final String orderSn) {
        this.orderSn = orderSn;
    }

    public void setNote(final String note) {
        this.note = note;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    public void setPayNo(final String payNo) {
        this.payNo = payNo;
    }

    public void setPayStatus(final Integer payStatus) {
        this.payStatus = payStatus;
    }

    public void setRefundStatus(final Integer refundStatus) {
        this.refundStatus = refundStatus;
    }

    public void setPayTime(final Date payTime) {
        this.payTime = payTime;
    }

    /**
     * 财务填报支付时间（对账用，与系统 pay_time 区分）
     */
    public void setPayTimeManual(final Date payTimeManual) {
        this.payTimeManual = payTimeManual;
    }

    /**
     * 财务填报收款方 {@link com.shy.db.enums.PayeeEnum}
     */
    public void setPayee(final Integer payee) {
        this.payee = payee;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Integer deleted) {
        this.deleted = deleted;
    }

    public void setInvoiceRecordId(final Long invoiceRecordId) {
        this.invoiceRecordId = invoiceRecordId;
    }

    public void setProofUrl(final String proofUrl) {
        this.proofUrl = proofUrl;
    }

    public void setContractUrl(final String contractUrl) {
        this.contractUrl = contractUrl;
    }

    public void setPayType(final Integer payType) {
        this.payType = payType;
    }

    public void setIsDeal(final Boolean isDeal) {
        this.isDeal = isDeal;
    }

    public void setNeedInvoice(final Boolean needInvoice) {
        this.needInvoice = needInvoice;
    }

    public void setPurchaseType(final Integer purchaseType) {
        this.purchaseType = purchaseType;
    }

    public void setStatus(final Integer status) {
        this.status = status;
    }

    /**
     * SSL 配置状态 0未配置 1配置中 2域名解析 3证书签发 4订单驳回 5证书撤销 6已部署
     */
    public void setSslConfigStatus(final Integer sslConfigStatus) {
        this.sslConfigStatus = sslConfigStatus;
    }

    /**
     * 信查查证书订单 ID
     */
    public void setSslXinOrderId(final String sslXinOrderId) {
        this.sslXinOrderId = sslXinOrderId;
    }

    /**
     * 信查查证书 ID，自动更新回调按此匹配
     */
    public void setCertId(final String certId) {
        this.certId = certId;
    }

    public void setChamberName(final String chamberName) {
        this.chamberName = chamberName;
    }

    public void setGoodsName(final String goodsName) {
        this.goodsName = goodsName;
    }

    public void setActivityTitle(final String activityTitle) {
        this.activityTitle = activityTitle;
    }

    public void setAdminName(final String adminName) {
        this.adminName = adminName;
    }

    public void setAdminMobile(final String adminMobile) {
        this.adminMobile = adminMobile;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyChamberOrder)) return false;
        final XhyChamberOrder other = (XhyChamberOrder) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$adminId = this.getAdminId();
        final Object other$adminId = other.getAdminId();
        if (this$adminId == null ? other$adminId != null : !this$adminId.equals(other$adminId)) return false;
        final Object this$orderType = this.getOrderType();
        final Object other$orderType = other.getOrderType();
        if (this$orderType == null ? other$orderType != null : !this$orderType.equals(other$orderType)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$payStatus = this.getPayStatus();
        final Object other$payStatus = other.getPayStatus();
        if (this$payStatus == null ? other$payStatus != null : !this$payStatus.equals(other$payStatus)) return false;
        final Object this$refundStatus = this.getRefundStatus();
        final Object other$refundStatus = other.getRefundStatus();
        if (this$refundStatus == null ? other$refundStatus != null : !this$refundStatus.equals(other$refundStatus)) return false;
        final Object this$payee = this.getPayee();
        final Object other$payee = other.getPayee();
        if (this$payee == null ? other$payee != null : !this$payee.equals(other$payee)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$invoiceRecordId = this.getInvoiceRecordId();
        final Object other$invoiceRecordId = other.getInvoiceRecordId();
        if (this$invoiceRecordId == null ? other$invoiceRecordId != null : !this$invoiceRecordId.equals(other$invoiceRecordId)) return false;
        final Object this$payType = this.getPayType();
        final Object other$payType = other.getPayType();
        if (this$payType == null ? other$payType != null : !this$payType.equals(other$payType)) return false;
        final Object this$isDeal = this.getIsDeal();
        final Object other$isDeal = other.getIsDeal();
        if (this$isDeal == null ? other$isDeal != null : !this$isDeal.equals(other$isDeal)) return false;
        final Object this$needInvoice = this.getNeedInvoice();
        final Object other$needInvoice = other.getNeedInvoice();
        if (this$needInvoice == null ? other$needInvoice != null : !this$needInvoice.equals(other$needInvoice)) return false;
        final Object this$purchaseType = this.getPurchaseType();
        final Object other$purchaseType = other.getPurchaseType();
        if (this$purchaseType == null ? other$purchaseType != null : !this$purchaseType.equals(other$purchaseType)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$sslConfigStatus = this.getSslConfigStatus();
        final Object other$sslConfigStatus = other.getSslConfigStatus();
        if (this$sslConfigStatus == null ? other$sslConfigStatus != null : !this$sslConfigStatus.equals(other$sslConfigStatus)) return false;
        final Object this$totalFee = this.getTotalFee();
        final Object other$totalFee = other.getTotalFee();
        if (this$totalFee == null ? other$totalFee != null : !this$totalFee.equals(other$totalFee)) return false;
        final Object this$orderSn = this.getOrderSn();
        final Object other$orderSn = other.getOrderSn();
        if (this$orderSn == null ? other$orderSn != null : !this$orderSn.equals(other$orderSn)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$payNo = this.getPayNo();
        final Object other$payNo = other.getPayNo();
        if (this$payNo == null ? other$payNo != null : !this$payNo.equals(other$payNo)) return false;
        final Object this$payTime = this.getPayTime();
        final Object other$payTime = other.getPayTime();
        if (this$payTime == null ? other$payTime != null : !this$payTime.equals(other$payTime)) return false;
        final Object this$payTimeManual = this.getPayTimeManual();
        final Object other$payTimeManual = other.getPayTimeManual();
        if (this$payTimeManual == null ? other$payTimeManual != null : !this$payTimeManual.equals(other$payTimeManual)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$proofUrl = this.getProofUrl();
        final Object other$proofUrl = other.getProofUrl();
        if (this$proofUrl == null ? other$proofUrl != null : !this$proofUrl.equals(other$proofUrl)) return false;
        final Object this$contractUrl = this.getContractUrl();
        final Object other$contractUrl = other.getContractUrl();
        if (this$contractUrl == null ? other$contractUrl != null : !this$contractUrl.equals(other$contractUrl)) return false;
        final Object this$sslXinOrderId = this.getSslXinOrderId();
        final Object other$sslXinOrderId = other.getSslXinOrderId();
        if (this$sslXinOrderId == null ? other$sslXinOrderId != null : !this$sslXinOrderId.equals(other$sslXinOrderId)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$chamberName = this.getChamberName();
        final Object other$chamberName = other.getChamberName();
        if (this$chamberName == null ? other$chamberName != null : !this$chamberName.equals(other$chamberName)) return false;
        final Object this$goodsName = this.getGoodsName();
        final Object other$goodsName = other.getGoodsName();
        if (this$goodsName == null ? other$goodsName != null : !this$goodsName.equals(other$goodsName)) return false;
        final Object this$activityTitle = this.getActivityTitle();
        final Object other$activityTitle = other.getActivityTitle();
        if (this$activityTitle == null ? other$activityTitle != null : !this$activityTitle.equals(other$activityTitle)) return false;
        final Object this$adminName = this.getAdminName();
        final Object other$adminName = other.getAdminName();
        if (this$adminName == null ? other$adminName != null : !this$adminName.equals(other$adminName)) return false;
        final Object this$adminMobile = this.getAdminMobile();
        final Object other$adminMobile = other.getAdminMobile();
        if (this$adminMobile == null ? other$adminMobile != null : !this$adminMobile.equals(other$adminMobile)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyChamberOrder;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $adminId = this.getAdminId();
        result = result * PRIME + ($adminId == null ? 43 : $adminId.hashCode());
        final Object $orderType = this.getOrderType();
        result = result * PRIME + ($orderType == null ? 43 : $orderType.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $payStatus = this.getPayStatus();
        result = result * PRIME + ($payStatus == null ? 43 : $payStatus.hashCode());
        final Object $refundStatus = this.getRefundStatus();
        result = result * PRIME + ($refundStatus == null ? 43 : $refundStatus.hashCode());
        final Object $payee = this.getPayee();
        result = result * PRIME + ($payee == null ? 43 : $payee.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $invoiceRecordId = this.getInvoiceRecordId();
        result = result * PRIME + ($invoiceRecordId == null ? 43 : $invoiceRecordId.hashCode());
        final Object $payType = this.getPayType();
        result = result * PRIME + ($payType == null ? 43 : $payType.hashCode());
        final Object $isDeal = this.getIsDeal();
        result = result * PRIME + ($isDeal == null ? 43 : $isDeal.hashCode());
        final Object $needInvoice = this.getNeedInvoice();
        result = result * PRIME + ($needInvoice == null ? 43 : $needInvoice.hashCode());
        final Object $purchaseType = this.getPurchaseType();
        result = result * PRIME + ($purchaseType == null ? 43 : $purchaseType.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $sslConfigStatus = this.getSslConfigStatus();
        result = result * PRIME + ($sslConfigStatus == null ? 43 : $sslConfigStatus.hashCode());
        final Object $totalFee = this.getTotalFee();
        result = result * PRIME + ($totalFee == null ? 43 : $totalFee.hashCode());
        final Object $orderSn = this.getOrderSn();
        result = result * PRIME + ($orderSn == null ? 43 : $orderSn.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $payNo = this.getPayNo();
        result = result * PRIME + ($payNo == null ? 43 : $payNo.hashCode());
        final Object $payTime = this.getPayTime();
        result = result * PRIME + ($payTime == null ? 43 : $payTime.hashCode());
        final Object $payTimeManual = this.getPayTimeManual();
        result = result * PRIME + ($payTimeManual == null ? 43 : $payTimeManual.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $proofUrl = this.getProofUrl();
        result = result * PRIME + ($proofUrl == null ? 43 : $proofUrl.hashCode());
        final Object $contractUrl = this.getContractUrl();
        result = result * PRIME + ($contractUrl == null ? 43 : $contractUrl.hashCode());
        final Object $sslXinOrderId = this.getSslXinOrderId();
        result = result * PRIME + ($sslXinOrderId == null ? 43 : $sslXinOrderId.hashCode());
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $chamberName = this.getChamberName();
        result = result * PRIME + ($chamberName == null ? 43 : $chamberName.hashCode());
        final Object $goodsName = this.getGoodsName();
        result = result * PRIME + ($goodsName == null ? 43 : $goodsName.hashCode());
        final Object $activityTitle = this.getActivityTitle();
        result = result * PRIME + ($activityTitle == null ? 43 : $activityTitle.hashCode());
        final Object $adminName = this.getAdminName();
        result = result * PRIME + ($adminName == null ? 43 : $adminName.hashCode());
        final Object $adminMobile = this.getAdminMobile();
        result = result * PRIME + ($adminMobile == null ? 43 : $adminMobile.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyChamberOrder(id=" + this.getId() + ", shId=" + this.getShId() + ", adminId=" + this.getAdminId() + ", totalFee=" + this.getTotalFee() + ", orderType=" + this.getOrderType() + ", orderSn=" + this.getOrderSn() + ", note=" + this.getNote() + ", subjectId=" + this.getSubjectId() + ", payNo=" + this.getPayNo() + ", payStatus=" + this.getPayStatus() + ", refundStatus=" + this.getRefundStatus() + ", payTime=" + this.getPayTime() + ", payTimeManual=" + this.getPayTimeManual() + ", payee=" + this.getPayee() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", invoiceRecordId=" + this.getInvoiceRecordId() + ", proofUrl=" + this.getProofUrl() + ", contractUrl=" + this.getContractUrl() + ", payType=" + this.getPayType() + ", isDeal=" + this.getIsDeal() + ", needInvoice=" + this.getNeedInvoice() + ", purchaseType=" + this.getPurchaseType() + ", status=" + this.getStatus() + ", sslConfigStatus=" + this.getSslConfigStatus() + ", sslXinOrderId=" + this.getSslXinOrderId() + ", certId=" + this.getCertId() + ", chamberName=" + this.getChamberName() + ", goodsName=" + this.getGoodsName() + ", activityTitle=" + this.getActivityTitle() + ", adminName=" + this.getAdminName() + ", adminMobile=" + this.getAdminMobile() + ")";
    }
}
