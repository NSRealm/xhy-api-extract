package com.shy.db.bo;

import com.alibaba.excel.annotation.ExcelProperty;

/**
 * @author lxl
 * @date 2022/3/24
 * @desc
 */
public class ActivityFeeExportBo {
    @ExcelProperty("所属分会")
    private String branchName;
    @ExcelProperty("单位名称")
    private String companyName;
    @ExcelProperty("姓名")
    private String username;
    @ExcelProperty("联系方式")
    private String mobile;
    @ExcelProperty("项目名称")
    private String title;
    @ExcelProperty("支付时间")
    private String createTime;
    @ExcelProperty("支付选项")
    private String feeName;
    @ExcelProperty("被支付对象")
    private String paySubject;
    @ExcelProperty("支付金额")
    private String totalFee;
    /**
     * pay_type: 1-微信支付，2-支付宝支付，3-人工转账，4-后续拓展
     */
    @ExcelProperty("支付方式")
    private String payType;
    @ExcelProperty("订单编号")
    private String outTradeNo;
    /**
     * 微信支付订单号
     */
    @ExcelProperty("微信支付订单号")
    private String transactionId;
    @ExcelProperty("支付结果")
    private String payResult;
    @ExcelProperty("备注")
    private String note;
    @ExcelProperty("开票状态")
    private String invoice;
    @ExcelProperty("开票类型")
    private String invoiceType;
    @ExcelProperty("发票抬头")
    private String invoiceHeader;
    @ExcelProperty("纳税人识别号")
    private String taxNumber;
    @ExcelProperty("邮箱")
    private String email;
    @ExcelProperty("注册地址")
    private String registerPlace;
    @ExcelProperty("单位电话")
    private String companyPhone;
    @ExcelProperty("开户银行")
    private String bank;
    @ExcelProperty("银行账户")
    private String bankAccount;
    @ExcelProperty("用户开票备注")
    private String invoiceNote;
    /**
     */
    @ExcelProperty("发票接收信息")
    private String invoiceContactInfo;
    @ExcelProperty("收件人")
    private String shipUser;
    @ExcelProperty("收件电话")
    private String shipMobile;
    @ExcelProperty("收件地址")
    private String address;
    @ExcelProperty("快递单号")
    private String expressNo;
    @ExcelProperty("发票号码")
    private String invoiceNum;
    @ExcelProperty("报名id")
    private String requestId;
    /**
     * 页面导出跟列表勾选走，全量导出不带这两列
     */
    @ExcelProperty("支付时间")
    private String payTime;
    @ExcelProperty("类别")
    private String orderType;

    public ActivityFeeExportBo() {
    }

    public String getBranchName() {
        return this.branchName;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getUsername() {
        return this.username;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getTitle() {
        return this.title;
    }

    public String getCreateTime() {
        return this.createTime;
    }

    public String getFeeName() {
        return this.feeName;
    }

    public String getPaySubject() {
        return this.paySubject;
    }

    public String getTotalFee() {
        return this.totalFee;
    }

    /**
     * pay_type: 1-微信支付，2-支付宝支付，3-人工转账，4-后续拓展
     */
    public String getPayType() {
        return this.payType;
    }

    public String getOutTradeNo() {
        return this.outTradeNo;
    }

    /**
     * 微信支付订单号
     */
    public String getTransactionId() {
        return this.transactionId;
    }

    public String getPayResult() {
        return this.payResult;
    }

    public String getNote() {
        return this.note;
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

    public String getEmail() {
        return this.email;
    }

    public String getRegisterPlace() {
        return this.registerPlace;
    }

    public String getCompanyPhone() {
        return this.companyPhone;
    }

    public String getBank() {
        return this.bank;
    }

    public String getBankAccount() {
        return this.bankAccount;
    }

    public String getInvoiceNote() {
        return this.invoiceNote;
    }

    /**
     */
    public String getInvoiceContactInfo() {
        return this.invoiceContactInfo;
    }

    public String getShipUser() {
        return this.shipUser;
    }

    public String getShipMobile() {
        return this.shipMobile;
    }

    public String getAddress() {
        return this.address;
    }

    public String getExpressNo() {
        return this.expressNo;
    }

    public String getInvoiceNum() {
        return this.invoiceNum;
    }

    public String getRequestId() {
        return this.requestId;
    }

    /**
     * 页面导出跟列表勾选走，全量导出不带这两列
     */
    public String getPayTime() {
        return this.payTime;
    }

    public String getOrderType() {
        return this.orderType;
    }

    public void setBranchName(final String branchName) {
        this.branchName = branchName;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setCreateTime(final String createTime) {
        this.createTime = createTime;
    }

    public void setFeeName(final String feeName) {
        this.feeName = feeName;
    }

    public void setPaySubject(final String paySubject) {
        this.paySubject = paySubject;
    }

    public void setTotalFee(final String totalFee) {
        this.totalFee = totalFee;
    }

    /**
     * pay_type: 1-微信支付，2-支付宝支付，3-人工转账，4-后续拓展
     */
    public void setPayType(final String payType) {
        this.payType = payType;
    }

    public void setOutTradeNo(final String outTradeNo) {
        this.outTradeNo = outTradeNo;
    }

    /**
     * 微信支付订单号
     */
    public void setTransactionId(final String transactionId) {
        this.transactionId = transactionId;
    }

    public void setPayResult(final String payResult) {
        this.payResult = payResult;
    }

    public void setNote(final String note) {
        this.note = note;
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

    public void setEmail(final String email) {
        this.email = email;
    }

    public void setRegisterPlace(final String registerPlace) {
        this.registerPlace = registerPlace;
    }

    public void setCompanyPhone(final String companyPhone) {
        this.companyPhone = companyPhone;
    }

    public void setBank(final String bank) {
        this.bank = bank;
    }

    public void setBankAccount(final String bankAccount) {
        this.bankAccount = bankAccount;
    }

    public void setInvoiceNote(final String invoiceNote) {
        this.invoiceNote = invoiceNote;
    }

    /**
     */
    public void setInvoiceContactInfo(final String invoiceContactInfo) {
        this.invoiceContactInfo = invoiceContactInfo;
    }

    public void setShipUser(final String shipUser) {
        this.shipUser = shipUser;
    }

    public void setShipMobile(final String shipMobile) {
        this.shipMobile = shipMobile;
    }

    public void setAddress(final String address) {
        this.address = address;
    }

    public void setExpressNo(final String expressNo) {
        this.expressNo = expressNo;
    }

    public void setInvoiceNum(final String invoiceNum) {
        this.invoiceNum = invoiceNum;
    }

    public void setRequestId(final String requestId) {
        this.requestId = requestId;
    }

    /**
     * 页面导出跟列表勾选走，全量导出不带这两列
     */
    public void setPayTime(final String payTime) {
        this.payTime = payTime;
    }

    public void setOrderType(final String orderType) {
        this.orderType = orderType;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityFeeExportBo)) return false;
        final ActivityFeeExportBo other = (ActivityFeeExportBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$branchName = this.getBranchName();
        final Object other$branchName = other.getBranchName();
        if (this$branchName == null ? other$branchName != null : !this$branchName.equals(other$branchName)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$feeName = this.getFeeName();
        final Object other$feeName = other.getFeeName();
        if (this$feeName == null ? other$feeName != null : !this$feeName.equals(other$feeName)) return false;
        final Object this$paySubject = this.getPaySubject();
        final Object other$paySubject = other.getPaySubject();
        if (this$paySubject == null ? other$paySubject != null : !this$paySubject.equals(other$paySubject)) return false;
        final Object this$totalFee = this.getTotalFee();
        final Object other$totalFee = other.getTotalFee();
        if (this$totalFee == null ? other$totalFee != null : !this$totalFee.equals(other$totalFee)) return false;
        final Object this$payType = this.getPayType();
        final Object other$payType = other.getPayType();
        if (this$payType == null ? other$payType != null : !this$payType.equals(other$payType)) return false;
        final Object this$outTradeNo = this.getOutTradeNo();
        final Object other$outTradeNo = other.getOutTradeNo();
        if (this$outTradeNo == null ? other$outTradeNo != null : !this$outTradeNo.equals(other$outTradeNo)) return false;
        final Object this$transactionId = this.getTransactionId();
        final Object other$transactionId = other.getTransactionId();
        if (this$transactionId == null ? other$transactionId != null : !this$transactionId.equals(other$transactionId)) return false;
        final Object this$payResult = this.getPayResult();
        final Object other$payResult = other.getPayResult();
        if (this$payResult == null ? other$payResult != null : !this$payResult.equals(other$payResult)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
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
        final Object this$email = this.getEmail();
        final Object other$email = other.getEmail();
        if (this$email == null ? other$email != null : !this$email.equals(other$email)) return false;
        final Object this$registerPlace = this.getRegisterPlace();
        final Object other$registerPlace = other.getRegisterPlace();
        if (this$registerPlace == null ? other$registerPlace != null : !this$registerPlace.equals(other$registerPlace)) return false;
        final Object this$companyPhone = this.getCompanyPhone();
        final Object other$companyPhone = other.getCompanyPhone();
        if (this$companyPhone == null ? other$companyPhone != null : !this$companyPhone.equals(other$companyPhone)) return false;
        final Object this$bank = this.getBank();
        final Object other$bank = other.getBank();
        if (this$bank == null ? other$bank != null : !this$bank.equals(other$bank)) return false;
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
        final Object this$address = this.getAddress();
        final Object other$address = other.getAddress();
        if (this$address == null ? other$address != null : !this$address.equals(other$address)) return false;
        final Object this$expressNo = this.getExpressNo();
        final Object other$expressNo = other.getExpressNo();
        if (this$expressNo == null ? other$expressNo != null : !this$expressNo.equals(other$expressNo)) return false;
        final Object this$invoiceNum = this.getInvoiceNum();
        final Object other$invoiceNum = other.getInvoiceNum();
        if (this$invoiceNum == null ? other$invoiceNum != null : !this$invoiceNum.equals(other$invoiceNum)) return false;
        final Object this$requestId = this.getRequestId();
        final Object other$requestId = other.getRequestId();
        if (this$requestId == null ? other$requestId != null : !this$requestId.equals(other$requestId)) return false;
        final Object this$payTime = this.getPayTime();
        final Object other$payTime = other.getPayTime();
        if (this$payTime == null ? other$payTime != null : !this$payTime.equals(other$payTime)) return false;
        final Object this$orderType = this.getOrderType();
        final Object other$orderType = other.getOrderType();
        if (this$orderType == null ? other$orderType != null : !this$orderType.equals(other$orderType)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityFeeExportBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $branchName = this.getBranchName();
        result = result * PRIME + ($branchName == null ? 43 : $branchName.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $feeName = this.getFeeName();
        result = result * PRIME + ($feeName == null ? 43 : $feeName.hashCode());
        final Object $paySubject = this.getPaySubject();
        result = result * PRIME + ($paySubject == null ? 43 : $paySubject.hashCode());
        final Object $totalFee = this.getTotalFee();
        result = result * PRIME + ($totalFee == null ? 43 : $totalFee.hashCode());
        final Object $payType = this.getPayType();
        result = result * PRIME + ($payType == null ? 43 : $payType.hashCode());
        final Object $outTradeNo = this.getOutTradeNo();
        result = result * PRIME + ($outTradeNo == null ? 43 : $outTradeNo.hashCode());
        final Object $transactionId = this.getTransactionId();
        result = result * PRIME + ($transactionId == null ? 43 : $transactionId.hashCode());
        final Object $payResult = this.getPayResult();
        result = result * PRIME + ($payResult == null ? 43 : $payResult.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $invoice = this.getInvoice();
        result = result * PRIME + ($invoice == null ? 43 : $invoice.hashCode());
        final Object $invoiceType = this.getInvoiceType();
        result = result * PRIME + ($invoiceType == null ? 43 : $invoiceType.hashCode());
        final Object $invoiceHeader = this.getInvoiceHeader();
        result = result * PRIME + ($invoiceHeader == null ? 43 : $invoiceHeader.hashCode());
        final Object $taxNumber = this.getTaxNumber();
        result = result * PRIME + ($taxNumber == null ? 43 : $taxNumber.hashCode());
        final Object $email = this.getEmail();
        result = result * PRIME + ($email == null ? 43 : $email.hashCode());
        final Object $registerPlace = this.getRegisterPlace();
        result = result * PRIME + ($registerPlace == null ? 43 : $registerPlace.hashCode());
        final Object $companyPhone = this.getCompanyPhone();
        result = result * PRIME + ($companyPhone == null ? 43 : $companyPhone.hashCode());
        final Object $bank = this.getBank();
        result = result * PRIME + ($bank == null ? 43 : $bank.hashCode());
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
        final Object $address = this.getAddress();
        result = result * PRIME + ($address == null ? 43 : $address.hashCode());
        final Object $expressNo = this.getExpressNo();
        result = result * PRIME + ($expressNo == null ? 43 : $expressNo.hashCode());
        final Object $invoiceNum = this.getInvoiceNum();
        result = result * PRIME + ($invoiceNum == null ? 43 : $invoiceNum.hashCode());
        final Object $requestId = this.getRequestId();
        result = result * PRIME + ($requestId == null ? 43 : $requestId.hashCode());
        final Object $payTime = this.getPayTime();
        result = result * PRIME + ($payTime == null ? 43 : $payTime.hashCode());
        final Object $orderType = this.getOrderType();
        result = result * PRIME + ($orderType == null ? 43 : $orderType.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityFeeExportBo(branchName=" + this.getBranchName() + ", companyName=" + this.getCompanyName() + ", username=" + this.getUsername() + ", mobile=" + this.getMobile() + ", title=" + this.getTitle() + ", createTime=" + this.getCreateTime() + ", feeName=" + this.getFeeName() + ", paySubject=" + this.getPaySubject() + ", totalFee=" + this.getTotalFee() + ", payType=" + this.getPayType() + ", outTradeNo=" + this.getOutTradeNo() + ", transactionId=" + this.getTransactionId() + ", payResult=" + this.getPayResult() + ", note=" + this.getNote() + ", invoice=" + this.getInvoice() + ", invoiceType=" + this.getInvoiceType() + ", invoiceHeader=" + this.getInvoiceHeader() + ", taxNumber=" + this.getTaxNumber() + ", email=" + this.getEmail() + ", registerPlace=" + this.getRegisterPlace() + ", companyPhone=" + this.getCompanyPhone() + ", bank=" + this.getBank() + ", bankAccount=" + this.getBankAccount() + ", invoiceNote=" + this.getInvoiceNote() + ", invoiceContactInfo=" + this.getInvoiceContactInfo() + ", shipUser=" + this.getShipUser() + ", shipMobile=" + this.getShipMobile() + ", address=" + this.getAddress() + ", expressNo=" + this.getExpressNo() + ", invoiceNum=" + this.getInvoiceNum() + ", requestId=" + this.getRequestId() + ", payTime=" + this.getPayTime() + ", orderType=" + this.getOrderType() + ")";
    }
}
