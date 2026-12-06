package com.shy.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 短信充值记录dto
 * @author ：ZhaoYuhao
 * @date   ：2025/3/4 17:18
 */
public class SmsRechargeInfo implements Serializable {
    /**
     * 短信充值记录id
     */
    private Integer smsRechargeId;
    /**
     * 商会id
     */
    private Integer shId;
    /**
     * 金额
     */
    private Integer money;
    /**
     * 短信条数
     */
    private Integer number;
    /**
     * 是否软删除1表示删除
     */
    private Integer deleted;
    private Date createTime;
    private Date updateTime;
    private String createUser;
    /**
     * 操作人
     */
    private String updateUser;
    /**
     * 操作人联系方式
     */
    private String updaterContact;
    /**
     * 商会名称
     */
    private String shName;
    /**
     * 订单信息
     */
    @Schema(description = "订单id")
    private Long orderId;
    @Schema(description = "订单商品id")
    private String goodsId;
    @Schema(description = "交易单号")
    private String payNo;
    @Schema(description = "支付状态 0表示没有支付，1表示支付成功")
    private Integer payStatus;
    @Schema(description = "订单金额")
    private BigDecimal totalFee;
    @Schema(description = "订单备注")
    private String note;
    @Schema(description = "`是否需要开票`")
    private Boolean needInvoice;
    @Schema(description = "支付类型 1-小程序支付，2-支付宝转账，3-对公转账，4-其他  5-微信转账")
    private Integer payType;
    /**
     * 发票信息
     */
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

    public SmsRechargeInfo() {
    }

    /**
     * 短信充值记录id
     */
    public Integer getSmsRechargeId() {
        return this.smsRechargeId;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 金额
     */
    public Integer getMoney() {
        return this.money;
    }

    /**
     * 短信条数
     */
    public Integer getNumber() {
        return this.number;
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

    public String getCreateUser() {
        return this.createUser;
    }

    /**
     * 操作人
     */
    public String getUpdateUser() {
        return this.updateUser;
    }

    /**
     * 操作人联系方式
     */
    public String getUpdaterContact() {
        return this.updaterContact;
    }

    /**
     * 商会名称
     */
    public String getShName() {
        return this.shName;
    }

    /**
     * 订单信息
     */
    public Long getOrderId() {
        return this.orderId;
    }

    public String getGoodsId() {
        return this.goodsId;
    }

    public String getPayNo() {
        return this.payNo;
    }

    public Integer getPayStatus() {
        return this.payStatus;
    }

    public BigDecimal getTotalFee() {
        return this.totalFee;
    }

    public String getNote() {
        return this.note;
    }

    public Boolean getNeedInvoice() {
        return this.needInvoice;
    }

    public Integer getPayType() {
        return this.payType;
    }

    /**
     * 发票信息
     */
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

    /**
     * 短信充值记录id
     */
    public void setSmsRechargeId(final Integer smsRechargeId) {
        this.smsRechargeId = smsRechargeId;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 金额
     */
    public void setMoney(final Integer money) {
        this.money = money;
    }

    /**
     * 短信条数
     */
    public void setNumber(final Integer number) {
        this.number = number;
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

    public void setCreateUser(final String createUser) {
        this.createUser = createUser;
    }

    /**
     * 操作人
     */
    public void setUpdateUser(final String updateUser) {
        this.updateUser = updateUser;
    }

    /**
     * 操作人联系方式
     */
    public void setUpdaterContact(final String updaterContact) {
        this.updaterContact = updaterContact;
    }

    /**
     * 商会名称
     */
    public void setShName(final String shName) {
        this.shName = shName;
    }

    /**
     * 订单信息
     */
    public void setOrderId(final Long orderId) {
        this.orderId = orderId;
    }

    public void setGoodsId(final String goodsId) {
        this.goodsId = goodsId;
    }

    public void setPayNo(final String payNo) {
        this.payNo = payNo;
    }

    public void setPayStatus(final Integer payStatus) {
        this.payStatus = payStatus;
    }

    public void setTotalFee(final BigDecimal totalFee) {
        this.totalFee = totalFee;
    }

    public void setNote(final String note) {
        this.note = note;
    }

    public void setNeedInvoice(final Boolean needInvoice) {
        this.needInvoice = needInvoice;
    }

    public void setPayType(final Integer payType) {
        this.payType = payType;
    }

    /**
     * 发票信息
     */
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

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SmsRechargeInfo)) return false;
        final SmsRechargeInfo other = (SmsRechargeInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$smsRechargeId = this.getSmsRechargeId();
        final Object other$smsRechargeId = other.getSmsRechargeId();
        if (this$smsRechargeId == null ? other$smsRechargeId != null : !this$smsRechargeId.equals(other$smsRechargeId)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$money = this.getMoney();
        final Object other$money = other.getMoney();
        if (this$money == null ? other$money != null : !this$money.equals(other$money)) return false;
        final Object this$number = this.getNumber();
        final Object other$number = other.getNumber();
        if (this$number == null ? other$number != null : !this$number.equals(other$number)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$orderId = this.getOrderId();
        final Object other$orderId = other.getOrderId();
        if (this$orderId == null ? other$orderId != null : !this$orderId.equals(other$orderId)) return false;
        final Object this$payStatus = this.getPayStatus();
        final Object other$payStatus = other.getPayStatus();
        if (this$payStatus == null ? other$payStatus != null : !this$payStatus.equals(other$payStatus)) return false;
        final Object this$needInvoice = this.getNeedInvoice();
        final Object other$needInvoice = other.getNeedInvoice();
        if (this$needInvoice == null ? other$needInvoice != null : !this$needInvoice.equals(other$needInvoice)) return false;
        final Object this$payType = this.getPayType();
        final Object other$payType = other.getPayType();
        if (this$payType == null ? other$payType != null : !this$payType.equals(other$payType)) return false;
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
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$createUser = this.getCreateUser();
        final Object other$createUser = other.getCreateUser();
        if (this$createUser == null ? other$createUser != null : !this$createUser.equals(other$createUser)) return false;
        final Object this$updateUser = this.getUpdateUser();
        final Object other$updateUser = other.getUpdateUser();
        if (this$updateUser == null ? other$updateUser != null : !this$updateUser.equals(other$updateUser)) return false;
        final Object this$updaterContact = this.getUpdaterContact();
        final Object other$updaterContact = other.getUpdaterContact();
        if (this$updaterContact == null ? other$updaterContact != null : !this$updaterContact.equals(other$updaterContact)) return false;
        final Object this$shName = this.getShName();
        final Object other$shName = other.getShName();
        if (this$shName == null ? other$shName != null : !this$shName.equals(other$shName)) return false;
        final Object this$goodsId = this.getGoodsId();
        final Object other$goodsId = other.getGoodsId();
        if (this$goodsId == null ? other$goodsId != null : !this$goodsId.equals(other$goodsId)) return false;
        final Object this$payNo = this.getPayNo();
        final Object other$payNo = other.getPayNo();
        if (this$payNo == null ? other$payNo != null : !this$payNo.equals(other$payNo)) return false;
        final Object this$totalFee = this.getTotalFee();
        final Object other$totalFee = other.getTotalFee();
        if (this$totalFee == null ? other$totalFee != null : !this$totalFee.equals(other$totalFee)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$downloadUrl = this.getDownloadUrl();
        final Object other$downloadUrl = other.getDownloadUrl();
        if (this$downloadUrl == null ? other$downloadUrl != null : !this$downloadUrl.equals(other$downloadUrl)) return false;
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
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SmsRechargeInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $smsRechargeId = this.getSmsRechargeId();
        result = result * PRIME + ($smsRechargeId == null ? 43 : $smsRechargeId.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $money = this.getMoney();
        result = result * PRIME + ($money == null ? 43 : $money.hashCode());
        final Object $number = this.getNumber();
        result = result * PRIME + ($number == null ? 43 : $number.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $orderId = this.getOrderId();
        result = result * PRIME + ($orderId == null ? 43 : $orderId.hashCode());
        final Object $payStatus = this.getPayStatus();
        result = result * PRIME + ($payStatus == null ? 43 : $payStatus.hashCode());
        final Object $needInvoice = this.getNeedInvoice();
        result = result * PRIME + ($needInvoice == null ? 43 : $needInvoice.hashCode());
        final Object $payType = this.getPayType();
        result = result * PRIME + ($payType == null ? 43 : $payType.hashCode());
        final Object $invoiceRecordId = this.getInvoiceRecordId();
        result = result * PRIME + ($invoiceRecordId == null ? 43 : $invoiceRecordId.hashCode());
        final Object $invoiceStatus = this.getInvoiceStatus();
        result = result * PRIME + ($invoiceStatus == null ? 43 : $invoiceStatus.hashCode());
        final Object $invoiceCompanyId = this.getInvoiceCompanyId();
        result = result * PRIME + ($invoiceCompanyId == null ? 43 : $invoiceCompanyId.hashCode());
        final Object $specialTicket = this.getSpecialTicket();
        result = result * PRIME + ($specialTicket == null ? 43 : $specialTicket.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $createUser = this.getCreateUser();
        result = result * PRIME + ($createUser == null ? 43 : $createUser.hashCode());
        final Object $updateUser = this.getUpdateUser();
        result = result * PRIME + ($updateUser == null ? 43 : $updateUser.hashCode());
        final Object $updaterContact = this.getUpdaterContact();
        result = result * PRIME + ($updaterContact == null ? 43 : $updaterContact.hashCode());
        final Object $shName = this.getShName();
        result = result * PRIME + ($shName == null ? 43 : $shName.hashCode());
        final Object $goodsId = this.getGoodsId();
        result = result * PRIME + ($goodsId == null ? 43 : $goodsId.hashCode());
        final Object $payNo = this.getPayNo();
        result = result * PRIME + ($payNo == null ? 43 : $payNo.hashCode());
        final Object $totalFee = this.getTotalFee();
        result = result * PRIME + ($totalFee == null ? 43 : $totalFee.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $downloadUrl = this.getDownloadUrl();
        result = result * PRIME + ($downloadUrl == null ? 43 : $downloadUrl.hashCode());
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
        return result;
    }

    @Override
    public String toString() {
        return "SmsRechargeInfo(smsRechargeId=" + this.getSmsRechargeId() + ", shId=" + this.getShId() + ", money=" + this.getMoney() + ", number=" + this.getNumber() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", createUser=" + this.getCreateUser() + ", updateUser=" + this.getUpdateUser() + ", updaterContact=" + this.getUpdaterContact() + ", shName=" + this.getShName() + ", orderId=" + this.getOrderId() + ", goodsId=" + this.getGoodsId() + ", payNo=" + this.getPayNo() + ", payStatus=" + this.getPayStatus() + ", totalFee=" + this.getTotalFee() + ", note=" + this.getNote() + ", needInvoice=" + this.getNeedInvoice() + ", payType=" + this.getPayType() + ", invoiceRecordId=" + this.getInvoiceRecordId() + ", invoiceStatus=" + this.getInvoiceStatus() + ", invoiceCompanyId=" + this.getInvoiceCompanyId() + ", specialTicket=" + this.getSpecialTicket() + ", downloadUrl=" + this.getDownloadUrl() + ", taxNumber=" + this.getTaxNumber() + ", invoiceHeader=" + this.getInvoiceHeader() + ", registerPlace=" + this.getRegisterPlace() + ", mailAddress=" + this.getMailAddress() + ", contactMobile=" + this.getContactMobile() + ", bank=" + this.getBank() + ", bankAccount=" + this.getBankAccount() + ", payerIdCard=" + this.getPayerIdCard() + ", companyPhone=" + this.getCompanyPhone() + ", taxCode=" + this.getTaxCode() + ", taxCodeName=" + this.getTaxCodeName() + ")";
    }
}
