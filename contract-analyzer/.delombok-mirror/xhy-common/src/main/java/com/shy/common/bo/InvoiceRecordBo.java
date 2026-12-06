package com.shy.common.bo;

import java.math.BigDecimal;

/**
 * 发票记录 BO —— 跨模块传递发票信息。字段名对齐 {@code ZpInvoiceRecord} 持久化字段，
 * 通过 BeanUtils.copyProperties 与 entity 互转。
 */
public class InvoiceRecordBo {
    /**
     * 发票抬头
     */
    private String invoiceHeader;
    /**
     * 税号
     */
    private String taxNumber;
    /**
     * 注册地址
     */
    private String registerPlace;
    /**
     * 公司电话
     */
    private String companyPhone;
    /**
     * 付款人手机
     */
    private String payerPhone;
    /**
     * 付款人身份证
     */
    private String payerIdCard;
    /**
     * 邮箱
     */
    private String email;
    /**
     * 开户银行
     */
    private String bank;
    /**
     * 银行账号
     */
    private String bankAccount;
    /**
     * 收件人
     */
    private String contactUser;
    /**
     * 收件人电话
     */
    private String contactMobile;
    /**
     * 发票类型
     */
    private Byte type;
    /**
     * 是否专票
     */
    private Boolean specialTicket;
    /**
     * 开票对象 1-个人 2-单位
     */
    private Integer invoicingTo;
    /**
     * 商品名称
     */
    private String goodsName;
    /**
     * 备注
     */
    private String invoiceRemark;
    /**
     * 邮寄地址
     */
    private String mailAddress;
    /**
     * 发票金额
     */
    private BigDecimal invoiceValue;
    /**
     * 发票抬头动态表单答案
     */
    private InvoiceFormAnswerBo invoiceHeaderAnswer;
    /**
     * 发票接收动态表单答案
     */
    private InvoiceFormAnswerBo invoiceReceiverAnswer;

    public InvoiceRecordBo() {
    }

    /**
     * 发票抬头
     */
    public String getInvoiceHeader() {
        return this.invoiceHeader;
    }

    /**
     * 税号
     */
    public String getTaxNumber() {
        return this.taxNumber;
    }

    /**
     * 注册地址
     */
    public String getRegisterPlace() {
        return this.registerPlace;
    }

    /**
     * 公司电话
     */
    public String getCompanyPhone() {
        return this.companyPhone;
    }

    /**
     * 付款人手机
     */
    public String getPayerPhone() {
        return this.payerPhone;
    }

    /**
     * 付款人身份证
     */
    public String getPayerIdCard() {
        return this.payerIdCard;
    }

    /**
     * 邮箱
     */
    public String getEmail() {
        return this.email;
    }

    /**
     * 开户银行
     */
    public String getBank() {
        return this.bank;
    }

    /**
     * 银行账号
     */
    public String getBankAccount() {
        return this.bankAccount;
    }

    /**
     * 收件人
     */
    public String getContactUser() {
        return this.contactUser;
    }

    /**
     * 收件人电话
     */
    public String getContactMobile() {
        return this.contactMobile;
    }

    /**
     * 发票类型
     */
    public Byte getType() {
        return this.type;
    }

    /**
     * 是否专票
     */
    public Boolean getSpecialTicket() {
        return this.specialTicket;
    }

    /**
     * 开票对象 1-个人 2-单位
     */
    public Integer getInvoicingTo() {
        return this.invoicingTo;
    }

    /**
     * 商品名称
     */
    public String getGoodsName() {
        return this.goodsName;
    }

    /**
     * 备注
     */
    public String getInvoiceRemark() {
        return this.invoiceRemark;
    }

    /**
     * 邮寄地址
     */
    public String getMailAddress() {
        return this.mailAddress;
    }

    /**
     * 发票金额
     */
    public BigDecimal getInvoiceValue() {
        return this.invoiceValue;
    }

    /**
     * 发票抬头动态表单答案
     */
    public InvoiceFormAnswerBo getInvoiceHeaderAnswer() {
        return this.invoiceHeaderAnswer;
    }

    /**
     * 发票接收动态表单答案
     */
    public InvoiceFormAnswerBo getInvoiceReceiverAnswer() {
        return this.invoiceReceiverAnswer;
    }

    /**
     * 发票抬头
     */
    public void setInvoiceHeader(final String invoiceHeader) {
        this.invoiceHeader = invoiceHeader;
    }

    /**
     * 税号
     */
    public void setTaxNumber(final String taxNumber) {
        this.taxNumber = taxNumber;
    }

    /**
     * 注册地址
     */
    public void setRegisterPlace(final String registerPlace) {
        this.registerPlace = registerPlace;
    }

    /**
     * 公司电话
     */
    public void setCompanyPhone(final String companyPhone) {
        this.companyPhone = companyPhone;
    }

    /**
     * 付款人手机
     */
    public void setPayerPhone(final String payerPhone) {
        this.payerPhone = payerPhone;
    }

    /**
     * 付款人身份证
     */
    public void setPayerIdCard(final String payerIdCard) {
        this.payerIdCard = payerIdCard;
    }

    /**
     * 邮箱
     */
    public void setEmail(final String email) {
        this.email = email;
    }

    /**
     * 开户银行
     */
    public void setBank(final String bank) {
        this.bank = bank;
    }

    /**
     * 银行账号
     */
    public void setBankAccount(final String bankAccount) {
        this.bankAccount = bankAccount;
    }

    /**
     * 收件人
     */
    public void setContactUser(final String contactUser) {
        this.contactUser = contactUser;
    }

    /**
     * 收件人电话
     */
    public void setContactMobile(final String contactMobile) {
        this.contactMobile = contactMobile;
    }

    /**
     * 发票类型
     */
    public void setType(final Byte type) {
        this.type = type;
    }

    /**
     * 是否专票
     */
    public void setSpecialTicket(final Boolean specialTicket) {
        this.specialTicket = specialTicket;
    }

    /**
     * 开票对象 1-个人 2-单位
     */
    public void setInvoicingTo(final Integer invoicingTo) {
        this.invoicingTo = invoicingTo;
    }

    /**
     * 商品名称
     */
    public void setGoodsName(final String goodsName) {
        this.goodsName = goodsName;
    }

    /**
     * 备注
     */
    public void setInvoiceRemark(final String invoiceRemark) {
        this.invoiceRemark = invoiceRemark;
    }

    /**
     * 邮寄地址
     */
    public void setMailAddress(final String mailAddress) {
        this.mailAddress = mailAddress;
    }

    /**
     * 发票金额
     */
    public void setInvoiceValue(final BigDecimal invoiceValue) {
        this.invoiceValue = invoiceValue;
    }

    /**
     * 发票抬头动态表单答案
     */
    public void setInvoiceHeaderAnswer(final InvoiceFormAnswerBo invoiceHeaderAnswer) {
        this.invoiceHeaderAnswer = invoiceHeaderAnswer;
    }

    /**
     * 发票接收动态表单答案
     */
    public void setInvoiceReceiverAnswer(final InvoiceFormAnswerBo invoiceReceiverAnswer) {
        this.invoiceReceiverAnswer = invoiceReceiverAnswer;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof InvoiceRecordBo)) return false;
        final InvoiceRecordBo other = (InvoiceRecordBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$specialTicket = this.getSpecialTicket();
        final Object other$specialTicket = other.getSpecialTicket();
        if (this$specialTicket == null ? other$specialTicket != null : !this$specialTicket.equals(other$specialTicket)) return false;
        final Object this$invoicingTo = this.getInvoicingTo();
        final Object other$invoicingTo = other.getInvoicingTo();
        if (this$invoicingTo == null ? other$invoicingTo != null : !this$invoicingTo.equals(other$invoicingTo)) return false;
        final Object this$invoiceHeader = this.getInvoiceHeader();
        final Object other$invoiceHeader = other.getInvoiceHeader();
        if (this$invoiceHeader == null ? other$invoiceHeader != null : !this$invoiceHeader.equals(other$invoiceHeader)) return false;
        final Object this$taxNumber = this.getTaxNumber();
        final Object other$taxNumber = other.getTaxNumber();
        if (this$taxNumber == null ? other$taxNumber != null : !this$taxNumber.equals(other$taxNumber)) return false;
        final Object this$registerPlace = this.getRegisterPlace();
        final Object other$registerPlace = other.getRegisterPlace();
        if (this$registerPlace == null ? other$registerPlace != null : !this$registerPlace.equals(other$registerPlace)) return false;
        final Object this$companyPhone = this.getCompanyPhone();
        final Object other$companyPhone = other.getCompanyPhone();
        if (this$companyPhone == null ? other$companyPhone != null : !this$companyPhone.equals(other$companyPhone)) return false;
        final Object this$payerPhone = this.getPayerPhone();
        final Object other$payerPhone = other.getPayerPhone();
        if (this$payerPhone == null ? other$payerPhone != null : !this$payerPhone.equals(other$payerPhone)) return false;
        final Object this$payerIdCard = this.getPayerIdCard();
        final Object other$payerIdCard = other.getPayerIdCard();
        if (this$payerIdCard == null ? other$payerIdCard != null : !this$payerIdCard.equals(other$payerIdCard)) return false;
        final Object this$email = this.getEmail();
        final Object other$email = other.getEmail();
        if (this$email == null ? other$email != null : !this$email.equals(other$email)) return false;
        final Object this$bank = this.getBank();
        final Object other$bank = other.getBank();
        if (this$bank == null ? other$bank != null : !this$bank.equals(other$bank)) return false;
        final Object this$bankAccount = this.getBankAccount();
        final Object other$bankAccount = other.getBankAccount();
        if (this$bankAccount == null ? other$bankAccount != null : !this$bankAccount.equals(other$bankAccount)) return false;
        final Object this$contactUser = this.getContactUser();
        final Object other$contactUser = other.getContactUser();
        if (this$contactUser == null ? other$contactUser != null : !this$contactUser.equals(other$contactUser)) return false;
        final Object this$contactMobile = this.getContactMobile();
        final Object other$contactMobile = other.getContactMobile();
        if (this$contactMobile == null ? other$contactMobile != null : !this$contactMobile.equals(other$contactMobile)) return false;
        final Object this$goodsName = this.getGoodsName();
        final Object other$goodsName = other.getGoodsName();
        if (this$goodsName == null ? other$goodsName != null : !this$goodsName.equals(other$goodsName)) return false;
        final Object this$invoiceRemark = this.getInvoiceRemark();
        final Object other$invoiceRemark = other.getInvoiceRemark();
        if (this$invoiceRemark == null ? other$invoiceRemark != null : !this$invoiceRemark.equals(other$invoiceRemark)) return false;
        final Object this$mailAddress = this.getMailAddress();
        final Object other$mailAddress = other.getMailAddress();
        if (this$mailAddress == null ? other$mailAddress != null : !this$mailAddress.equals(other$mailAddress)) return false;
        final Object this$invoiceValue = this.getInvoiceValue();
        final Object other$invoiceValue = other.getInvoiceValue();
        if (this$invoiceValue == null ? other$invoiceValue != null : !this$invoiceValue.equals(other$invoiceValue)) return false;
        final Object this$invoiceHeaderAnswer = this.getInvoiceHeaderAnswer();
        final Object other$invoiceHeaderAnswer = other.getInvoiceHeaderAnswer();
        if (this$invoiceHeaderAnswer == null ? other$invoiceHeaderAnswer != null : !this$invoiceHeaderAnswer.equals(other$invoiceHeaderAnswer)) return false;
        final Object this$invoiceReceiverAnswer = this.getInvoiceReceiverAnswer();
        final Object other$invoiceReceiverAnswer = other.getInvoiceReceiverAnswer();
        if (this$invoiceReceiverAnswer == null ? other$invoiceReceiverAnswer != null : !this$invoiceReceiverAnswer.equals(other$invoiceReceiverAnswer)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof InvoiceRecordBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $specialTicket = this.getSpecialTicket();
        result = result * PRIME + ($specialTicket == null ? 43 : $specialTicket.hashCode());
        final Object $invoicingTo = this.getInvoicingTo();
        result = result * PRIME + ($invoicingTo == null ? 43 : $invoicingTo.hashCode());
        final Object $invoiceHeader = this.getInvoiceHeader();
        result = result * PRIME + ($invoiceHeader == null ? 43 : $invoiceHeader.hashCode());
        final Object $taxNumber = this.getTaxNumber();
        result = result * PRIME + ($taxNumber == null ? 43 : $taxNumber.hashCode());
        final Object $registerPlace = this.getRegisterPlace();
        result = result * PRIME + ($registerPlace == null ? 43 : $registerPlace.hashCode());
        final Object $companyPhone = this.getCompanyPhone();
        result = result * PRIME + ($companyPhone == null ? 43 : $companyPhone.hashCode());
        final Object $payerPhone = this.getPayerPhone();
        result = result * PRIME + ($payerPhone == null ? 43 : $payerPhone.hashCode());
        final Object $payerIdCard = this.getPayerIdCard();
        result = result * PRIME + ($payerIdCard == null ? 43 : $payerIdCard.hashCode());
        final Object $email = this.getEmail();
        result = result * PRIME + ($email == null ? 43 : $email.hashCode());
        final Object $bank = this.getBank();
        result = result * PRIME + ($bank == null ? 43 : $bank.hashCode());
        final Object $bankAccount = this.getBankAccount();
        result = result * PRIME + ($bankAccount == null ? 43 : $bankAccount.hashCode());
        final Object $contactUser = this.getContactUser();
        result = result * PRIME + ($contactUser == null ? 43 : $contactUser.hashCode());
        final Object $contactMobile = this.getContactMobile();
        result = result * PRIME + ($contactMobile == null ? 43 : $contactMobile.hashCode());
        final Object $goodsName = this.getGoodsName();
        result = result * PRIME + ($goodsName == null ? 43 : $goodsName.hashCode());
        final Object $invoiceRemark = this.getInvoiceRemark();
        result = result * PRIME + ($invoiceRemark == null ? 43 : $invoiceRemark.hashCode());
        final Object $mailAddress = this.getMailAddress();
        result = result * PRIME + ($mailAddress == null ? 43 : $mailAddress.hashCode());
        final Object $invoiceValue = this.getInvoiceValue();
        result = result * PRIME + ($invoiceValue == null ? 43 : $invoiceValue.hashCode());
        final Object $invoiceHeaderAnswer = this.getInvoiceHeaderAnswer();
        result = result * PRIME + ($invoiceHeaderAnswer == null ? 43 : $invoiceHeaderAnswer.hashCode());
        final Object $invoiceReceiverAnswer = this.getInvoiceReceiverAnswer();
        result = result * PRIME + ($invoiceReceiverAnswer == null ? 43 : $invoiceReceiverAnswer.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "InvoiceRecordBo(invoiceHeader=" + this.getInvoiceHeader() + ", taxNumber=" + this.getTaxNumber() + ", registerPlace=" + this.getRegisterPlace() + ", companyPhone=" + this.getCompanyPhone() + ", payerPhone=" + this.getPayerPhone() + ", payerIdCard=" + this.getPayerIdCard() + ", email=" + this.getEmail() + ", bank=" + this.getBank() + ", bankAccount=" + this.getBankAccount() + ", contactUser=" + this.getContactUser() + ", contactMobile=" + this.getContactMobile() + ", type=" + this.getType() + ", specialTicket=" + this.getSpecialTicket() + ", invoicingTo=" + this.getInvoicingTo() + ", goodsName=" + this.getGoodsName() + ", invoiceRemark=" + this.getInvoiceRemark() + ", mailAddress=" + this.getMailAddress() + ", invoiceValue=" + this.getInvoiceValue() + ", invoiceHeaderAnswer=" + this.getInvoiceHeaderAnswer() + ", invoiceReceiverAnswer=" + this.getInvoiceReceiverAnswer() + ")";
    }
}
