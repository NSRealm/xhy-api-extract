package com.shy.db.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Schema(description = "协会缴费记录列表响应vo")
public class ChamberOrderRespVo implements Serializable {
    @Schema(description = "订单表id")
    private Integer id;
    @Schema(description = "商会id")
    private Integer shId;
    @Schema(description = "交易单号")
    private String payNo;
    @Schema(description = "商品id 610-产品缴费-普通版 620产品缴费-高级版 630-产品缴费-旗舰版")
    private String goodsId;
    @Schema(description = "订单金额")
    private BigDecimal totalFee;
    @Schema(description = "3-活动摄影服务 4-短信充值 5-SSL证书 6-产品缴费 7-功能插件 8-系统搭建费 9-网站数据库迁移 10-代操作费 11-其它 12-域名续费")
    private Integer orderType;
    @Schema(description = "订单备注")
    private String note;
    private String orderSn;
    @Schema(description = "支付状态 0表示没有支付，1表示支付成功")
    private Integer payStatus;
    @Schema(description = "退款状态 0 未退款 1 已退款")
    private Integer refundStatus;
    @Schema(description = "支付时间")
    private Date payTime;
    @Schema(description = "财务填报支付时间（对账用，与系统 payTime 区分）")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date payTimeManual;
    @Schema(description = "财务填报收款方 1上海公司网银 2武汉公司网银 3武汉支付宝 4成都公司网银 5北京公司网银 6广州公司网银")
    private Integer payee;
    @Schema(description = "购买数量（首条明细），产品缴费可为小数年数")
    private BigDecimal buyNum;
    @Schema(description = "付款凭证")
    private String proofUrl;
    @Schema(description = "续费合同")
    private String contractUrl;
    @Schema(description = "操作人userId")
    private Long adminId;
    @Schema(description = "操作人名称")
    private String optUserName;
    @Schema(description = "操作人联系方式")
    private String optUserMobile;
    @Schema(description = "支付类型 1-小程序支付，2-支付宝转账，3-对公转账，4-其他  5-微信转账")
    private Integer payType;
    @Schema(description = "`是否需要开票`")
    private Boolean needInvoice;
    @Schema(description = "商品名称")
    private String goodsName;
    @Schema(description = "协会名称")
    private String chamberName;
    @Schema(description = "合同到期时间")
    private Date contractExpireTime;
    @Schema(description = "发票记录id")
    private Long invoiceRecordId;
    @Schema(description = "发票状态 -1:无需开票 0:待开票 1:已开发票 2:补开发票")
    private Integer invoiceStatus;
    @Schema(description = "开票主体 0上海公司 -1武汉公司 -2成都公司")
    private Integer invoiceCompanyId;
    @Schema(description = "开票类型 是否为专票")
    private Boolean specialTicket;
    @Schema(description = "发票二维码地址")
    private String downloadUrl;
    @Schema(description = "发票号码（已开具才有值）")
    private String invoiceNum;
    @Schema(description = "税号")
    private String taxNumber;
    @Schema(description = "发票抬头")
    private String invoiceHeader;
    @Schema(description = "注册地址")
    private String registerPlace;
    @Schema(description = "邮寄地址")
    private String mailAddress;
    @Schema(description = "联系电话")
    private String contactMobile;
    @Schema(description = "开户行")
    private String bank;
    @Schema(description = "银行账号")
    private String bankAccount;
    @Schema(description = "个人身份证号")
    private String payerIdCard;
    @Schema(description = "公司电话")
    private String companyPhone;
    @Schema(description = "税收分类编码")
    private String taxCode;
    @Schema(description = "税收分类名称")
    private String taxCodeName;
    @Schema(description = "购买类型 1-新购 2-续费")
    private Integer purchaseType;
    @Schema(description = "订单状态 -1-已作废 0-正常")
    private Integer status;
    @Schema(description = "SSL配置状态 0未配置 1配置中 2域名解析 3证书签发 4订单驳回 5证书撤销 6已部署")
    private Integer sslConfigStatus;
    @Schema(description = "信查查证书订单ID")
    private String sslXinOrderId;
    @Schema(description = "信查查证书ID")
    private String certId;
    @Schema(description = "订单内容 商品名称*数量拼接，逗号隔开")
    private String orderContent;
    @Schema(description = "创建时间")
    private Date createTime;

    public ChamberOrderRespVo() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getPayNo() {
        return this.payNo;
    }

    public String getGoodsId() {
        return this.goodsId;
    }

    public BigDecimal getTotalFee() {
        return this.totalFee;
    }

    public Integer getOrderType() {
        return this.orderType;
    }

    public String getNote() {
        return this.note;
    }

    public String getOrderSn() {
        return this.orderSn;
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

    public Date getPayTimeManual() {
        return this.payTimeManual;
    }

    public Integer getPayee() {
        return this.payee;
    }

    public BigDecimal getBuyNum() {
        return this.buyNum;
    }

    public String getProofUrl() {
        return this.proofUrl;
    }

    public String getContractUrl() {
        return this.contractUrl;
    }

    public Long getAdminId() {
        return this.adminId;
    }

    public String getOptUserName() {
        return this.optUserName;
    }

    public String getOptUserMobile() {
        return this.optUserMobile;
    }

    public Integer getPayType() {
        return this.payType;
    }

    public Boolean getNeedInvoice() {
        return this.needInvoice;
    }

    public String getGoodsName() {
        return this.goodsName;
    }

    public String getChamberName() {
        return this.chamberName;
    }

    public Date getContractExpireTime() {
        return this.contractExpireTime;
    }

    public Long getInvoiceRecordId() {
        return this.invoiceRecordId;
    }

    public Integer getInvoiceStatus() {
        return this.invoiceStatus;
    }

    public Integer getInvoiceCompanyId() {
        return this.invoiceCompanyId;
    }

    public Boolean getSpecialTicket() {
        return this.specialTicket;
    }

    public String getDownloadUrl() {
        return this.downloadUrl;
    }

    public String getInvoiceNum() {
        return this.invoiceNum;
    }

    public String getTaxNumber() {
        return this.taxNumber;
    }

    public String getInvoiceHeader() {
        return this.invoiceHeader;
    }

    public String getRegisterPlace() {
        return this.registerPlace;
    }

    public String getMailAddress() {
        return this.mailAddress;
    }

    public String getContactMobile() {
        return this.contactMobile;
    }

    public String getBank() {
        return this.bank;
    }

    public String getBankAccount() {
        return this.bankAccount;
    }

    public String getPayerIdCard() {
        return this.payerIdCard;
    }

    public String getCompanyPhone() {
        return this.companyPhone;
    }

    public String getTaxCode() {
        return this.taxCode;
    }

    public String getTaxCodeName() {
        return this.taxCodeName;
    }

    public Integer getPurchaseType() {
        return this.purchaseType;
    }

    public Integer getStatus() {
        return this.status;
    }

    public Integer getSslConfigStatus() {
        return this.sslConfigStatus;
    }

    public String getSslXinOrderId() {
        return this.sslXinOrderId;
    }

    public String getCertId() {
        return this.certId;
    }

    public String getOrderContent() {
        return this.orderContent;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setPayNo(final String payNo) {
        this.payNo = payNo;
    }

    public void setGoodsId(final String goodsId) {
        this.goodsId = goodsId;
    }

    public void setTotalFee(final BigDecimal totalFee) {
        this.totalFee = totalFee;
    }

    public void setOrderType(final Integer orderType) {
        this.orderType = orderType;
    }

    public void setNote(final String note) {
        this.note = note;
    }

    public void setOrderSn(final String orderSn) {
        this.orderSn = orderSn;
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

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    public void setPayTimeManual(final Date payTimeManual) {
        this.payTimeManual = payTimeManual;
    }

    public void setPayee(final Integer payee) {
        this.payee = payee;
    }

    public void setBuyNum(final BigDecimal buyNum) {
        this.buyNum = buyNum;
    }

    public void setProofUrl(final String proofUrl) {
        this.proofUrl = proofUrl;
    }

    public void setContractUrl(final String contractUrl) {
        this.contractUrl = contractUrl;
    }

    public void setAdminId(final Long adminId) {
        this.adminId = adminId;
    }

    public void setOptUserName(final String optUserName) {
        this.optUserName = optUserName;
    }

    public void setOptUserMobile(final String optUserMobile) {
        this.optUserMobile = optUserMobile;
    }

    public void setPayType(final Integer payType) {
        this.payType = payType;
    }

    public void setNeedInvoice(final Boolean needInvoice) {
        this.needInvoice = needInvoice;
    }

    public void setGoodsName(final String goodsName) {
        this.goodsName = goodsName;
    }

    public void setChamberName(final String chamberName) {
        this.chamberName = chamberName;
    }

    public void setContractExpireTime(final Date contractExpireTime) {
        this.contractExpireTime = contractExpireTime;
    }

    public void setInvoiceRecordId(final Long invoiceRecordId) {
        this.invoiceRecordId = invoiceRecordId;
    }

    public void setInvoiceStatus(final Integer invoiceStatus) {
        this.invoiceStatus = invoiceStatus;
    }

    public void setInvoiceCompanyId(final Integer invoiceCompanyId) {
        this.invoiceCompanyId = invoiceCompanyId;
    }

    public void setSpecialTicket(final Boolean specialTicket) {
        this.specialTicket = specialTicket;
    }

    public void setDownloadUrl(final String downloadUrl) {
        this.downloadUrl = downloadUrl;
    }

    public void setInvoiceNum(final String invoiceNum) {
        this.invoiceNum = invoiceNum;
    }

    public void setTaxNumber(final String taxNumber) {
        this.taxNumber = taxNumber;
    }

    public void setInvoiceHeader(final String invoiceHeader) {
        this.invoiceHeader = invoiceHeader;
    }

    public void setRegisterPlace(final String registerPlace) {
        this.registerPlace = registerPlace;
    }

    public void setMailAddress(final String mailAddress) {
        this.mailAddress = mailAddress;
    }

    public void setContactMobile(final String contactMobile) {
        this.contactMobile = contactMobile;
    }

    public void setBank(final String bank) {
        this.bank = bank;
    }

    public void setBankAccount(final String bankAccount) {
        this.bankAccount = bankAccount;
    }

    public void setPayerIdCard(final String payerIdCard) {
        this.payerIdCard = payerIdCard;
    }

    public void setCompanyPhone(final String companyPhone) {
        this.companyPhone = companyPhone;
    }

    public void setTaxCode(final String taxCode) {
        this.taxCode = taxCode;
    }

    public void setTaxCodeName(final String taxCodeName) {
        this.taxCodeName = taxCodeName;
    }

    public void setPurchaseType(final Integer purchaseType) {
        this.purchaseType = purchaseType;
    }

    public void setStatus(final Integer status) {
        this.status = status;
    }

    public void setSslConfigStatus(final Integer sslConfigStatus) {
        this.sslConfigStatus = sslConfigStatus;
    }

    public void setSslXinOrderId(final String sslXinOrderId) {
        this.sslXinOrderId = sslXinOrderId;
    }

    public void setCertId(final String certId) {
        this.certId = certId;
    }

    public void setOrderContent(final String orderContent) {
        this.orderContent = orderContent;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ChamberOrderRespVo)) return false;
        final ChamberOrderRespVo other = (ChamberOrderRespVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$orderType = this.getOrderType();
        final Object other$orderType = other.getOrderType();
        if (this$orderType == null ? other$orderType != null : !this$orderType.equals(other$orderType)) return false;
        final Object this$payStatus = this.getPayStatus();
        final Object other$payStatus = other.getPayStatus();
        if (this$payStatus == null ? other$payStatus != null : !this$payStatus.equals(other$payStatus)) return false;
        final Object this$refundStatus = this.getRefundStatus();
        final Object other$refundStatus = other.getRefundStatus();
        if (this$refundStatus == null ? other$refundStatus != null : !this$refundStatus.equals(other$refundStatus)) return false;
        final Object this$payee = this.getPayee();
        final Object other$payee = other.getPayee();
        if (this$payee == null ? other$payee != null : !this$payee.equals(other$payee)) return false;
        final Object this$adminId = this.getAdminId();
        final Object other$adminId = other.getAdminId();
        if (this$adminId == null ? other$adminId != null : !this$adminId.equals(other$adminId)) return false;
        final Object this$payType = this.getPayType();
        final Object other$payType = other.getPayType();
        if (this$payType == null ? other$payType != null : !this$payType.equals(other$payType)) return false;
        final Object this$needInvoice = this.getNeedInvoice();
        final Object other$needInvoice = other.getNeedInvoice();
        if (this$needInvoice == null ? other$needInvoice != null : !this$needInvoice.equals(other$needInvoice)) return false;
        final Object this$invoiceRecordId = this.getInvoiceRecordId();
        final Object other$invoiceRecordId = other.getInvoiceRecordId();
        if (this$invoiceRecordId == null ? other$invoiceRecordId != null : !this$invoiceRecordId.equals(other$invoiceRecordId)) return false;
        final Object this$invoiceStatus = this.getInvoiceStatus();
        final Object other$invoiceStatus = other.getInvoiceStatus();
        if (this$invoiceStatus == null ? other$invoiceStatus != null : !this$invoiceStatus.equals(other$invoiceStatus)) return false;
        final Object this$invoiceCompanyId = this.getInvoiceCompanyId();
        final Object other$invoiceCompanyId = other.getInvoiceCompanyId();
        if (this$invoiceCompanyId == null ? other$invoiceCompanyId != null : !this$invoiceCompanyId.equals(other$invoiceCompanyId)) return false;
        final Object this$specialTicket = this.getSpecialTicket();
        final Object other$specialTicket = other.getSpecialTicket();
        if (this$specialTicket == null ? other$specialTicket != null : !this$specialTicket.equals(other$specialTicket)) return false;
        final Object this$purchaseType = this.getPurchaseType();
        final Object other$purchaseType = other.getPurchaseType();
        if (this$purchaseType == null ? other$purchaseType != null : !this$purchaseType.equals(other$purchaseType)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$sslConfigStatus = this.getSslConfigStatus();
        final Object other$sslConfigStatus = other.getSslConfigStatus();
        if (this$sslConfigStatus == null ? other$sslConfigStatus != null : !this$sslConfigStatus.equals(other$sslConfigStatus)) return false;
        final Object this$payNo = this.getPayNo();
        final Object other$payNo = other.getPayNo();
        if (this$payNo == null ? other$payNo != null : !this$payNo.equals(other$payNo)) return false;
        final Object this$goodsId = this.getGoodsId();
        final Object other$goodsId = other.getGoodsId();
        if (this$goodsId == null ? other$goodsId != null : !this$goodsId.equals(other$goodsId)) return false;
        final Object this$totalFee = this.getTotalFee();
        final Object other$totalFee = other.getTotalFee();
        if (this$totalFee == null ? other$totalFee != null : !this$totalFee.equals(other$totalFee)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$orderSn = this.getOrderSn();
        final Object other$orderSn = other.getOrderSn();
        if (this$orderSn == null ? other$orderSn != null : !this$orderSn.equals(other$orderSn)) return false;
        final Object this$payTime = this.getPayTime();
        final Object other$payTime = other.getPayTime();
        if (this$payTime == null ? other$payTime != null : !this$payTime.equals(other$payTime)) return false;
        final Object this$payTimeManual = this.getPayTimeManual();
        final Object other$payTimeManual = other.getPayTimeManual();
        if (this$payTimeManual == null ? other$payTimeManual != null : !this$payTimeManual.equals(other$payTimeManual)) return false;
        final Object this$buyNum = this.getBuyNum();
        final Object other$buyNum = other.getBuyNum();
        if (this$buyNum == null ? other$buyNum != null : !this$buyNum.equals(other$buyNum)) return false;
        final Object this$proofUrl = this.getProofUrl();
        final Object other$proofUrl = other.getProofUrl();
        if (this$proofUrl == null ? other$proofUrl != null : !this$proofUrl.equals(other$proofUrl)) return false;
        final Object this$contractUrl = this.getContractUrl();
        final Object other$contractUrl = other.getContractUrl();
        if (this$contractUrl == null ? other$contractUrl != null : !this$contractUrl.equals(other$contractUrl)) return false;
        final Object this$optUserName = this.getOptUserName();
        final Object other$optUserName = other.getOptUserName();
        if (this$optUserName == null ? other$optUserName != null : !this$optUserName.equals(other$optUserName)) return false;
        final Object this$optUserMobile = this.getOptUserMobile();
        final Object other$optUserMobile = other.getOptUserMobile();
        if (this$optUserMobile == null ? other$optUserMobile != null : !this$optUserMobile.equals(other$optUserMobile)) return false;
        final Object this$goodsName = this.getGoodsName();
        final Object other$goodsName = other.getGoodsName();
        if (this$goodsName == null ? other$goodsName != null : !this$goodsName.equals(other$goodsName)) return false;
        final Object this$chamberName = this.getChamberName();
        final Object other$chamberName = other.getChamberName();
        if (this$chamberName == null ? other$chamberName != null : !this$chamberName.equals(other$chamberName)) return false;
        final Object this$contractExpireTime = this.getContractExpireTime();
        final Object other$contractExpireTime = other.getContractExpireTime();
        if (this$contractExpireTime == null ? other$contractExpireTime != null : !this$contractExpireTime.equals(other$contractExpireTime)) return false;
        final Object this$downloadUrl = this.getDownloadUrl();
        final Object other$downloadUrl = other.getDownloadUrl();
        if (this$downloadUrl == null ? other$downloadUrl != null : !this$downloadUrl.equals(other$downloadUrl)) return false;
        final Object this$invoiceNum = this.getInvoiceNum();
        final Object other$invoiceNum = other.getInvoiceNum();
        if (this$invoiceNum == null ? other$invoiceNum != null : !this$invoiceNum.equals(other$invoiceNum)) return false;
        final Object this$taxNumber = this.getTaxNumber();
        final Object other$taxNumber = other.getTaxNumber();
        if (this$taxNumber == null ? other$taxNumber != null : !this$taxNumber.equals(other$taxNumber)) return false;
        final Object this$invoiceHeader = this.getInvoiceHeader();
        final Object other$invoiceHeader = other.getInvoiceHeader();
        if (this$invoiceHeader == null ? other$invoiceHeader != null : !this$invoiceHeader.equals(other$invoiceHeader)) return false;
        final Object this$registerPlace = this.getRegisterPlace();
        final Object other$registerPlace = other.getRegisterPlace();
        if (this$registerPlace == null ? other$registerPlace != null : !this$registerPlace.equals(other$registerPlace)) return false;
        final Object this$mailAddress = this.getMailAddress();
        final Object other$mailAddress = other.getMailAddress();
        if (this$mailAddress == null ? other$mailAddress != null : !this$mailAddress.equals(other$mailAddress)) return false;
        final Object this$contactMobile = this.getContactMobile();
        final Object other$contactMobile = other.getContactMobile();
        if (this$contactMobile == null ? other$contactMobile != null : !this$contactMobile.equals(other$contactMobile)) return false;
        final Object this$bank = this.getBank();
        final Object other$bank = other.getBank();
        if (this$bank == null ? other$bank != null : !this$bank.equals(other$bank)) return false;
        final Object this$bankAccount = this.getBankAccount();
        final Object other$bankAccount = other.getBankAccount();
        if (this$bankAccount == null ? other$bankAccount != null : !this$bankAccount.equals(other$bankAccount)) return false;
        final Object this$payerIdCard = this.getPayerIdCard();
        final Object other$payerIdCard = other.getPayerIdCard();
        if (this$payerIdCard == null ? other$payerIdCard != null : !this$payerIdCard.equals(other$payerIdCard)) return false;
        final Object this$companyPhone = this.getCompanyPhone();
        final Object other$companyPhone = other.getCompanyPhone();
        if (this$companyPhone == null ? other$companyPhone != null : !this$companyPhone.equals(other$companyPhone)) return false;
        final Object this$taxCode = this.getTaxCode();
        final Object other$taxCode = other.getTaxCode();
        if (this$taxCode == null ? other$taxCode != null : !this$taxCode.equals(other$taxCode)) return false;
        final Object this$taxCodeName = this.getTaxCodeName();
        final Object other$taxCodeName = other.getTaxCodeName();
        if (this$taxCodeName == null ? other$taxCodeName != null : !this$taxCodeName.equals(other$taxCodeName)) return false;
        final Object this$sslXinOrderId = this.getSslXinOrderId();
        final Object other$sslXinOrderId = other.getSslXinOrderId();
        if (this$sslXinOrderId == null ? other$sslXinOrderId != null : !this$sslXinOrderId.equals(other$sslXinOrderId)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$orderContent = this.getOrderContent();
        final Object other$orderContent = other.getOrderContent();
        if (this$orderContent == null ? other$orderContent != null : !this$orderContent.equals(other$orderContent)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ChamberOrderRespVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $orderType = this.getOrderType();
        result = result * PRIME + ($orderType == null ? 43 : $orderType.hashCode());
        final Object $payStatus = this.getPayStatus();
        result = result * PRIME + ($payStatus == null ? 43 : $payStatus.hashCode());
        final Object $refundStatus = this.getRefundStatus();
        result = result * PRIME + ($refundStatus == null ? 43 : $refundStatus.hashCode());
        final Object $payee = this.getPayee();
        result = result * PRIME + ($payee == null ? 43 : $payee.hashCode());
        final Object $adminId = this.getAdminId();
        result = result * PRIME + ($adminId == null ? 43 : $adminId.hashCode());
        final Object $payType = this.getPayType();
        result = result * PRIME + ($payType == null ? 43 : $payType.hashCode());
        final Object $needInvoice = this.getNeedInvoice();
        result = result * PRIME + ($needInvoice == null ? 43 : $needInvoice.hashCode());
        final Object $invoiceRecordId = this.getInvoiceRecordId();
        result = result * PRIME + ($invoiceRecordId == null ? 43 : $invoiceRecordId.hashCode());
        final Object $invoiceStatus = this.getInvoiceStatus();
        result = result * PRIME + ($invoiceStatus == null ? 43 : $invoiceStatus.hashCode());
        final Object $invoiceCompanyId = this.getInvoiceCompanyId();
        result = result * PRIME + ($invoiceCompanyId == null ? 43 : $invoiceCompanyId.hashCode());
        final Object $specialTicket = this.getSpecialTicket();
        result = result * PRIME + ($specialTicket == null ? 43 : $specialTicket.hashCode());
        final Object $purchaseType = this.getPurchaseType();
        result = result * PRIME + ($purchaseType == null ? 43 : $purchaseType.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $sslConfigStatus = this.getSslConfigStatus();
        result = result * PRIME + ($sslConfigStatus == null ? 43 : $sslConfigStatus.hashCode());
        final Object $payNo = this.getPayNo();
        result = result * PRIME + ($payNo == null ? 43 : $payNo.hashCode());
        final Object $goodsId = this.getGoodsId();
        result = result * PRIME + ($goodsId == null ? 43 : $goodsId.hashCode());
        final Object $totalFee = this.getTotalFee();
        result = result * PRIME + ($totalFee == null ? 43 : $totalFee.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $orderSn = this.getOrderSn();
        result = result * PRIME + ($orderSn == null ? 43 : $orderSn.hashCode());
        final Object $payTime = this.getPayTime();
        result = result * PRIME + ($payTime == null ? 43 : $payTime.hashCode());
        final Object $payTimeManual = this.getPayTimeManual();
        result = result * PRIME + ($payTimeManual == null ? 43 : $payTimeManual.hashCode());
        final Object $buyNum = this.getBuyNum();
        result = result * PRIME + ($buyNum == null ? 43 : $buyNum.hashCode());
        final Object $proofUrl = this.getProofUrl();
        result = result * PRIME + ($proofUrl == null ? 43 : $proofUrl.hashCode());
        final Object $contractUrl = this.getContractUrl();
        result = result * PRIME + ($contractUrl == null ? 43 : $contractUrl.hashCode());
        final Object $optUserName = this.getOptUserName();
        result = result * PRIME + ($optUserName == null ? 43 : $optUserName.hashCode());
        final Object $optUserMobile = this.getOptUserMobile();
        result = result * PRIME + ($optUserMobile == null ? 43 : $optUserMobile.hashCode());
        final Object $goodsName = this.getGoodsName();
        result = result * PRIME + ($goodsName == null ? 43 : $goodsName.hashCode());
        final Object $chamberName = this.getChamberName();
        result = result * PRIME + ($chamberName == null ? 43 : $chamberName.hashCode());
        final Object $contractExpireTime = this.getContractExpireTime();
        result = result * PRIME + ($contractExpireTime == null ? 43 : $contractExpireTime.hashCode());
        final Object $downloadUrl = this.getDownloadUrl();
        result = result * PRIME + ($downloadUrl == null ? 43 : $downloadUrl.hashCode());
        final Object $invoiceNum = this.getInvoiceNum();
        result = result * PRIME + ($invoiceNum == null ? 43 : $invoiceNum.hashCode());
        final Object $taxNumber = this.getTaxNumber();
        result = result * PRIME + ($taxNumber == null ? 43 : $taxNumber.hashCode());
        final Object $invoiceHeader = this.getInvoiceHeader();
        result = result * PRIME + ($invoiceHeader == null ? 43 : $invoiceHeader.hashCode());
        final Object $registerPlace = this.getRegisterPlace();
        result = result * PRIME + ($registerPlace == null ? 43 : $registerPlace.hashCode());
        final Object $mailAddress = this.getMailAddress();
        result = result * PRIME + ($mailAddress == null ? 43 : $mailAddress.hashCode());
        final Object $contactMobile = this.getContactMobile();
        result = result * PRIME + ($contactMobile == null ? 43 : $contactMobile.hashCode());
        final Object $bank = this.getBank();
        result = result * PRIME + ($bank == null ? 43 : $bank.hashCode());
        final Object $bankAccount = this.getBankAccount();
        result = result * PRIME + ($bankAccount == null ? 43 : $bankAccount.hashCode());
        final Object $payerIdCard = this.getPayerIdCard();
        result = result * PRIME + ($payerIdCard == null ? 43 : $payerIdCard.hashCode());
        final Object $companyPhone = this.getCompanyPhone();
        result = result * PRIME + ($companyPhone == null ? 43 : $companyPhone.hashCode());
        final Object $taxCode = this.getTaxCode();
        result = result * PRIME + ($taxCode == null ? 43 : $taxCode.hashCode());
        final Object $taxCodeName = this.getTaxCodeName();
        result = result * PRIME + ($taxCodeName == null ? 43 : $taxCodeName.hashCode());
        final Object $sslXinOrderId = this.getSslXinOrderId();
        result = result * PRIME + ($sslXinOrderId == null ? 43 : $sslXinOrderId.hashCode());
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $orderContent = this.getOrderContent();
        result = result * PRIME + ($orderContent == null ? 43 : $orderContent.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ChamberOrderRespVo(id=" + this.getId() + ", shId=" + this.getShId() + ", payNo=" + this.getPayNo() + ", goodsId=" + this.getGoodsId() + ", totalFee=" + this.getTotalFee() + ", orderType=" + this.getOrderType() + ", note=" + this.getNote() + ", orderSn=" + this.getOrderSn() + ", payStatus=" + this.getPayStatus() + ", refundStatus=" + this.getRefundStatus() + ", payTime=" + this.getPayTime() + ", payTimeManual=" + this.getPayTimeManual() + ", payee=" + this.getPayee() + ", buyNum=" + this.getBuyNum() + ", proofUrl=" + this.getProofUrl() + ", contractUrl=" + this.getContractUrl() + ", adminId=" + this.getAdminId() + ", optUserName=" + this.getOptUserName() + ", optUserMobile=" + this.getOptUserMobile() + ", payType=" + this.getPayType() + ", needInvoice=" + this.getNeedInvoice() + ", goodsName=" + this.getGoodsName() + ", chamberName=" + this.getChamberName() + ", contractExpireTime=" + this.getContractExpireTime() + ", invoiceRecordId=" + this.getInvoiceRecordId() + ", invoiceStatus=" + this.getInvoiceStatus() + ", invoiceCompanyId=" + this.getInvoiceCompanyId() + ", specialTicket=" + this.getSpecialTicket() + ", downloadUrl=" + this.getDownloadUrl() + ", invoiceNum=" + this.getInvoiceNum() + ", taxNumber=" + this.getTaxNumber() + ", invoiceHeader=" + this.getInvoiceHeader() + ", registerPlace=" + this.getRegisterPlace() + ", mailAddress=" + this.getMailAddress() + ", contactMobile=" + this.getContactMobile() + ", bank=" + this.getBank() + ", bankAccount=" + this.getBankAccount() + ", payerIdCard=" + this.getPayerIdCard() + ", companyPhone=" + this.getCompanyPhone() + ", taxCode=" + this.getTaxCode() + ", taxCodeName=" + this.getTaxCodeName() + ", purchaseType=" + this.getPurchaseType() + ", status=" + this.getStatus() + ", sslConfigStatus=" + this.getSslConfigStatus() + ", sslXinOrderId=" + this.getSslXinOrderId() + ", certId=" + this.getCertId() + ", orderContent=" + this.getOrderContent() + ", createTime=" + this.getCreateTime() + ")";
    }
}
