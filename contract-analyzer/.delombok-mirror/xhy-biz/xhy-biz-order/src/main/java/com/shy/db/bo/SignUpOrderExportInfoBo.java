package com.shy.db.bo;

/**
 * 参会者导出挂载的订单/支付/开票展示字段
 */
public class SignUpOrderExportInfoBo {
    private String payTime;
    private String outTradeNo;
    /**
     * 订单金额（支付单 totalFee）
     */
    private String orderAmount;
    private String payType;
    private String payResult;
    private String invoice;
    private String invoiceType;
    private String invoiceHeader;
    private String taxNumber;
    /**
     * 开票邮箱（避免与表单静态字段 email 撞名）
     */
    private String invoiceEmail;
    private String registerPlace;
    /**
     * 开票单位电话（避免与表单静态字段 companyPhone 撞名）
     */
    private String invoiceCompanyPhone;
    /**
     * 开票开户银行（避免与表单静态字段 bank 撞名）
     */
    private String invoiceBank;
    private String bankAccount;
    private String invoiceNote;
    private String invoiceContactInfo;
    private String shipUser;
    private String shipMobile;
    /**
     * 收件地址（避免与表单静态字段 address 撞名）
     */
    private String shipAddress;
    private String expressNo;
    private String invoiceNum;

    public SignUpOrderExportInfoBo() {
    }

    public String getPayTime() {
        return this.payTime;
    }

    public String getOutTradeNo() {
        return this.outTradeNo;
    }

    /**
     * 订单金额（支付单 totalFee）
     */
    public String getOrderAmount() {
        return this.orderAmount;
    }

    public String getPayType() {
        return this.payType;
    }

    public String getPayResult() {
        return this.payResult;
    }

    public String getInvoice() {
        return this.invoice;
    }

    public String getInvoiceType() {
        return this.invoiceType;
    }

    public String getInvoiceHeader() {
        return this.invoiceHeader;
    }

    public String getTaxNumber() {
        return this.taxNumber;
    }

    /**
     * 开票邮箱（避免与表单静态字段 email 撞名）
     */
    public String getInvoiceEmail() {
        return this.invoiceEmail;
    }

    public String getRegisterPlace() {
        return this.registerPlace;
    }

    /**
     * 开票单位电话（避免与表单静态字段 companyPhone 撞名）
     */
    public String getInvoiceCompanyPhone() {
        return this.invoiceCompanyPhone;
    }

    /**
     * 开票开户银行（避免与表单静态字段 bank 撞名）
     */
    public String getInvoiceBank() {
        return this.invoiceBank;
    }

    public String getBankAccount() {
        return this.bankAccount;
    }

    public String getInvoiceNote() {
        return this.invoiceNote;
    }

    public String getInvoiceContactInfo() {
        return this.invoiceContactInfo;
    }

    public String getShipUser() {
        return this.shipUser;
    }

    public String getShipMobile() {
        return this.shipMobile;
    }

    /**
     * 收件地址（避免与表单静态字段 address 撞名）
     */
    public String getShipAddress() {
        return this.shipAddress;
    }

    public String getExpressNo() {
        return this.expressNo;
    }

    public String getInvoiceNum() {
        return this.invoiceNum;
    }

    public void setPayTime(final String payTime) {
        this.payTime = payTime;
    }

    public void setOutTradeNo(final String outTradeNo) {
        this.outTradeNo = outTradeNo;
    }

    /**
     * 订单金额（支付单 totalFee）
     */
    public void setOrderAmount(final String orderAmount) {
        this.orderAmount = orderAmount;
    }

    public void setPayType(final String payType) {
        this.payType = payType;
    }

    public void setPayResult(final String payResult) {
        this.payResult = payResult;
    }

    public void setInvoice(final String invoice) {
        this.invoice = invoice;
    }

    public void setInvoiceType(final String invoiceType) {
        this.invoiceType = invoiceType;
    }

    public void setInvoiceHeader(final String invoiceHeader) {
        this.invoiceHeader = invoiceHeader;
    }

    public void setTaxNumber(final String taxNumber) {
        this.taxNumber = taxNumber;
    }

    /**
     * 开票邮箱（避免与表单静态字段 email 撞名）
     */
    public void setInvoiceEmail(final String invoiceEmail) {
        this.invoiceEmail = invoiceEmail;
    }

    public void setRegisterPlace(final String registerPlace) {
        this.registerPlace = registerPlace;
    }

    /**
     * 开票单位电话（避免与表单静态字段 companyPhone 撞名）
     */
    public void setInvoiceCompanyPhone(final String invoiceCompanyPhone) {
        this.invoiceCompanyPhone = invoiceCompanyPhone;
    }

    /**
     * 开票开户银行（避免与表单静态字段 bank 撞名）
     */
    public void setInvoiceBank(final String invoiceBank) {
        this.invoiceBank = invoiceBank;
    }

    public void setBankAccount(final String bankAccount) {
        this.bankAccount = bankAccount;
    }

    public void setInvoiceNote(final String invoiceNote) {
        this.invoiceNote = invoiceNote;
    }

    public void setInvoiceContactInfo(final String invoiceContactInfo) {
        this.invoiceContactInfo = invoiceContactInfo;
    }

    public void setShipUser(final String shipUser) {
        this.shipUser = shipUser;
    }

    public void setShipMobile(final String shipMobile) {
        this.shipMobile = shipMobile;
    }

    /**
     * 收件地址（避免与表单静态字段 address 撞名）
     */
    public void setShipAddress(final String shipAddress) {
        this.shipAddress = shipAddress;
    }

    public void setExpressNo(final String expressNo) {
        this.expressNo = expressNo;
    }

    public void setInvoiceNum(final String invoiceNum) {
        this.invoiceNum = invoiceNum;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SignUpOrderExportInfoBo)) return false;
        final SignUpOrderExportInfoBo other = (SignUpOrderExportInfoBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$payTime = this.getPayTime();
        final Object other$payTime = other.getPayTime();
        if (this$payTime == null ? other$payTime != null : !this$payTime.equals(other$payTime)) return false;
        final Object this$outTradeNo = this.getOutTradeNo();
        final Object other$outTradeNo = other.getOutTradeNo();
        if (this$outTradeNo == null ? other$outTradeNo != null : !this$outTradeNo.equals(other$outTradeNo)) return false;
        final Object this$orderAmount = this.getOrderAmount();
        final Object other$orderAmount = other.getOrderAmount();
        if (this$orderAmount == null ? other$orderAmount != null : !this$orderAmount.equals(other$orderAmount)) return false;
        final Object this$payType = this.getPayType();
        final Object other$payType = other.getPayType();
        if (this$payType == null ? other$payType != null : !this$payType.equals(other$payType)) return false;
        final Object this$payResult = this.getPayResult();
        final Object other$payResult = other.getPayResult();
        if (this$payResult == null ? other$payResult != null : !this$payResult.equals(other$payResult)) return false;
        final Object this$invoice = this.getInvoice();
        final Object other$invoice = other.getInvoice();
        if (this$invoice == null ? other$invoice != null : !this$invoice.equals(other$invoice)) return false;
        final Object this$invoiceType = this.getInvoiceType();
        final Object other$invoiceType = other.getInvoiceType();
        if (this$invoiceType == null ? other$invoiceType != null : !this$invoiceType.equals(other$invoiceType)) return false;
        final Object this$invoiceHeader = this.getInvoiceHeader();
        final Object other$invoiceHeader = other.getInvoiceHeader();
        if (this$invoiceHeader == null ? other$invoiceHeader != null : !this$invoiceHeader.equals(other$invoiceHeader)) return false;
        final Object this$taxNumber = this.getTaxNumber();
        final Object other$taxNumber = other.getTaxNumber();
        if (this$taxNumber == null ? other$taxNumber != null : !this$taxNumber.equals(other$taxNumber)) return false;
        final Object this$invoiceEmail = this.getInvoiceEmail();
        final Object other$invoiceEmail = other.getInvoiceEmail();
        if (this$invoiceEmail == null ? other$invoiceEmail != null : !this$invoiceEmail.equals(other$invoiceEmail)) return false;
        final Object this$registerPlace = this.getRegisterPlace();
        final Object other$registerPlace = other.getRegisterPlace();
        if (this$registerPlace == null ? other$registerPlace != null : !this$registerPlace.equals(other$registerPlace)) return false;
        final Object this$invoiceCompanyPhone = this.getInvoiceCompanyPhone();
        final Object other$invoiceCompanyPhone = other.getInvoiceCompanyPhone();
        if (this$invoiceCompanyPhone == null ? other$invoiceCompanyPhone != null : !this$invoiceCompanyPhone.equals(other$invoiceCompanyPhone)) return false;
        final Object this$invoiceBank = this.getInvoiceBank();
        final Object other$invoiceBank = other.getInvoiceBank();
        if (this$invoiceBank == null ? other$invoiceBank != null : !this$invoiceBank.equals(other$invoiceBank)) return false;
        final Object this$bankAccount = this.getBankAccount();
        final Object other$bankAccount = other.getBankAccount();
        if (this$bankAccount == null ? other$bankAccount != null : !this$bankAccount.equals(other$bankAccount)) return false;
        final Object this$invoiceNote = this.getInvoiceNote();
        final Object other$invoiceNote = other.getInvoiceNote();
        if (this$invoiceNote == null ? other$invoiceNote != null : !this$invoiceNote.equals(other$invoiceNote)) return false;
        final Object this$invoiceContactInfo = this.getInvoiceContactInfo();
        final Object other$invoiceContactInfo = other.getInvoiceContactInfo();
        if (this$invoiceContactInfo == null ? other$invoiceContactInfo != null : !this$invoiceContactInfo.equals(other$invoiceContactInfo)) return false;
        final Object this$shipUser = this.getShipUser();
        final Object other$shipUser = other.getShipUser();
        if (this$shipUser == null ? other$shipUser != null : !this$shipUser.equals(other$shipUser)) return false;
        final Object this$shipMobile = this.getShipMobile();
        final Object other$shipMobile = other.getShipMobile();
        if (this$shipMobile == null ? other$shipMobile != null : !this$shipMobile.equals(other$shipMobile)) return false;
        final Object this$shipAddress = this.getShipAddress();
        final Object other$shipAddress = other.getShipAddress();
        if (this$shipAddress == null ? other$shipAddress != null : !this$shipAddress.equals(other$shipAddress)) return false;
        final Object this$expressNo = this.getExpressNo();
        final Object other$expressNo = other.getExpressNo();
        if (this$expressNo == null ? other$expressNo != null : !this$expressNo.equals(other$expressNo)) return false;
        final Object this$invoiceNum = this.getInvoiceNum();
        final Object other$invoiceNum = other.getInvoiceNum();
        if (this$invoiceNum == null ? other$invoiceNum != null : !this$invoiceNum.equals(other$invoiceNum)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SignUpOrderExportInfoBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $payTime = this.getPayTime();
        result = result * PRIME + ($payTime == null ? 43 : $payTime.hashCode());
        final Object $outTradeNo = this.getOutTradeNo();
        result = result * PRIME + ($outTradeNo == null ? 43 : $outTradeNo.hashCode());
        final Object $orderAmount = this.getOrderAmount();
        result = result * PRIME + ($orderAmount == null ? 43 : $orderAmount.hashCode());
        final Object $payType = this.getPayType();
        result = result * PRIME + ($payType == null ? 43 : $payType.hashCode());
        final Object $payResult = this.getPayResult();
        result = result * PRIME + ($payResult == null ? 43 : $payResult.hashCode());
        final Object $invoice = this.getInvoice();
        result = result * PRIME + ($invoice == null ? 43 : $invoice.hashCode());
        final Object $invoiceType = this.getInvoiceType();
        result = result * PRIME + ($invoiceType == null ? 43 : $invoiceType.hashCode());
        final Object $invoiceHeader = this.getInvoiceHeader();
        result = result * PRIME + ($invoiceHeader == null ? 43 : $invoiceHeader.hashCode());
        final Object $taxNumber = this.getTaxNumber();
        result = result * PRIME + ($taxNumber == null ? 43 : $taxNumber.hashCode());
        final Object $invoiceEmail = this.getInvoiceEmail();
        result = result * PRIME + ($invoiceEmail == null ? 43 : $invoiceEmail.hashCode());
        final Object $registerPlace = this.getRegisterPlace();
        result = result * PRIME + ($registerPlace == null ? 43 : $registerPlace.hashCode());
        final Object $invoiceCompanyPhone = this.getInvoiceCompanyPhone();
        result = result * PRIME + ($invoiceCompanyPhone == null ? 43 : $invoiceCompanyPhone.hashCode());
        final Object $invoiceBank = this.getInvoiceBank();
        result = result * PRIME + ($invoiceBank == null ? 43 : $invoiceBank.hashCode());
        final Object $bankAccount = this.getBankAccount();
        result = result * PRIME + ($bankAccount == null ? 43 : $bankAccount.hashCode());
        final Object $invoiceNote = this.getInvoiceNote();
        result = result * PRIME + ($invoiceNote == null ? 43 : $invoiceNote.hashCode());
        final Object $invoiceContactInfo = this.getInvoiceContactInfo();
        result = result * PRIME + ($invoiceContactInfo == null ? 43 : $invoiceContactInfo.hashCode());
        final Object $shipUser = this.getShipUser();
        result = result * PRIME + ($shipUser == null ? 43 : $shipUser.hashCode());
        final Object $shipMobile = this.getShipMobile();
        result = result * PRIME + ($shipMobile == null ? 43 : $shipMobile.hashCode());
        final Object $shipAddress = this.getShipAddress();
        result = result * PRIME + ($shipAddress == null ? 43 : $shipAddress.hashCode());
        final Object $expressNo = this.getExpressNo();
        result = result * PRIME + ($expressNo == null ? 43 : $expressNo.hashCode());
        final Object $invoiceNum = this.getInvoiceNum();
        result = result * PRIME + ($invoiceNum == null ? 43 : $invoiceNum.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SignUpOrderExportInfoBo(payTime=" + this.getPayTime() + ", outTradeNo=" + this.getOutTradeNo() + ", orderAmount=" + this.getOrderAmount() + ", payType=" + this.getPayType() + ", payResult=" + this.getPayResult() + ", invoice=" + this.getInvoice() + ", invoiceType=" + this.getInvoiceType() + ", invoiceHeader=" + this.getInvoiceHeader() + ", taxNumber=" + this.getTaxNumber() + ", invoiceEmail=" + this.getInvoiceEmail() + ", registerPlace=" + this.getRegisterPlace() + ", invoiceCompanyPhone=" + this.getInvoiceCompanyPhone() + ", invoiceBank=" + this.getInvoiceBank() + ", bankAccount=" + this.getBankAccount() + ", invoiceNote=" + this.getInvoiceNote() + ", invoiceContactInfo=" + this.getInvoiceContactInfo() + ", shipUser=" + this.getShipUser() + ", shipMobile=" + this.getShipMobile() + ", shipAddress=" + this.getShipAddress() + ", expressNo=" + this.getExpressNo() + ", invoiceNum=" + this.getInvoiceNum() + ")";
    }
}
