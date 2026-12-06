package com.shy.db.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import java.math.BigDecimal;
import java.util.Date;

@ColumnWidth(25)
public class ZpMemShipNotifyListForExport {
    // 此实体类仅仅作为会员列表使用
    @ExcelIgnore
    private Integer payId;
    @ExcelIgnore
    private Integer membershipId;
    @ExcelIgnore
    private Date createTime;
    @ExcelProperty("缴费日期")
    private String payTime;
    @ExcelProperty("姓名")
    private String username;
    @ExcelProperty("会员编号")
    private String memberNo;
    @ExcelProperty("单位名称")
    private String companyName;
    @ExcelProperty("单位职务")
    private String companyJob;
    @ExcelProperty("手机号")
    private String mobile;
    @ExcelProperty("会员等级")
    private String jobName;
    @ExcelProperty("会费标准")
    private BigDecimal exportMembershipFees;
    //    @ExcelProperty("会费标准")
    @ExcelIgnore
    private BigDecimal membershipFees;
    @ExcelProperty("实缴会费")
    private BigDecimal totalFee;
    @ExcelIgnore
    private Date endTime;
    @ExcelProperty("已缴费至")
    private String endDay;
    @ExcelIgnore
    private Integer payType;
    @ExcelProperty("支付方式")
    private String payTypeStr;
    @ExcelProperty("开票状态")
    private String invoiceStatus;
    @ExcelProperty("开票类型")
    private String invoiceType;
    @ExcelProperty("开票备注")
    private String invoiceNote;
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
    @ExcelProperty("任职专委会")
    private String committeeNames;
    @ExcelProperty("所属机构")
    private String branchName;

    public ZpMemShipNotifyListForExport() {
    }

    public Integer getPayId() {
        return this.payId;
    }

    public Integer getMembershipId() {
        return this.membershipId;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public String getPayTime() {
        return this.payTime;
    }

    public String getUsername() {
        return this.username;
    }

    public String getMemberNo() {
        return this.memberNo;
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

    public String getJobName() {
        return this.jobName;
    }

    public BigDecimal getExportMembershipFees() {
        return this.exportMembershipFees;
    }

    public BigDecimal getMembershipFees() {
        return this.membershipFees;
    }

    public BigDecimal getTotalFee() {
        return this.totalFee;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    public String getEndDay() {
        return this.endDay;
    }

    public Integer getPayType() {
        return this.payType;
    }

    public String getPayTypeStr() {
        return this.payTypeStr;
    }

    public String getInvoiceStatus() {
        return this.invoiceStatus;
    }

    public String getInvoiceType() {
        return this.invoiceType;
    }

    public String getInvoiceNote() {
        return this.invoiceNote;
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

    public String getCommitteeNames() {
        return this.committeeNames;
    }

    public String getBranchName() {
        return this.branchName;
    }

    public void setPayId(final Integer payId) {
        this.payId = payId;
    }

    public void setMembershipId(final Integer membershipId) {
        this.membershipId = membershipId;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setPayTime(final String payTime) {
        this.payTime = payTime;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setMemberNo(final String memberNo) {
        this.memberNo = memberNo;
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

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setExportMembershipFees(final BigDecimal exportMembershipFees) {
        this.exportMembershipFees = exportMembershipFees;
    }

    public void setMembershipFees(final BigDecimal membershipFees) {
        this.membershipFees = membershipFees;
    }

    public void setTotalFee(final BigDecimal totalFee) {
        this.totalFee = totalFee;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    public void setEndDay(final String endDay) {
        this.endDay = endDay;
    }

    public void setPayType(final Integer payType) {
        this.payType = payType;
    }

    public void setPayTypeStr(final String payTypeStr) {
        this.payTypeStr = payTypeStr;
    }

    public void setInvoiceStatus(final String invoiceStatus) {
        this.invoiceStatus = invoiceStatus;
    }

    public void setInvoiceType(final String invoiceType) {
        this.invoiceType = invoiceType;
    }

    public void setInvoiceNote(final String invoiceNote) {
        this.invoiceNote = invoiceNote;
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

    public void setCommitteeNames(final String committeeNames) {
        this.committeeNames = committeeNames;
    }

    public void setBranchName(final String branchName) {
        this.branchName = branchName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpMemShipNotifyListForExport)) return false;
        final ZpMemShipNotifyListForExport other = (ZpMemShipNotifyListForExport) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$payId = this.getPayId();
        final Object other$payId = other.getPayId();
        if (this$payId == null ? other$payId != null : !this$payId.equals(other$payId)) return false;
        final Object this$membershipId = this.getMembershipId();
        final Object other$membershipId = other.getMembershipId();
        if (this$membershipId == null ? other$membershipId != null : !this$membershipId.equals(other$membershipId)) return false;
        final Object this$payType = this.getPayType();
        final Object other$payType = other.getPayType();
        if (this$payType == null ? other$payType != null : !this$payType.equals(other$payType)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$payTime = this.getPayTime();
        final Object other$payTime = other.getPayTime();
        if (this$payTime == null ? other$payTime != null : !this$payTime.equals(other$payTime)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$memberNo = this.getMemberNo();
        final Object other$memberNo = other.getMemberNo();
        if (this$memberNo == null ? other$memberNo != null : !this$memberNo.equals(other$memberNo)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$exportMembershipFees = this.getExportMembershipFees();
        final Object other$exportMembershipFees = other.getExportMembershipFees();
        if (this$exportMembershipFees == null ? other$exportMembershipFees != null : !this$exportMembershipFees.equals(other$exportMembershipFees)) return false;
        final Object this$membershipFees = this.getMembershipFees();
        final Object other$membershipFees = other.getMembershipFees();
        if (this$membershipFees == null ? other$membershipFees != null : !this$membershipFees.equals(other$membershipFees)) return false;
        final Object this$totalFee = this.getTotalFee();
        final Object other$totalFee = other.getTotalFee();
        if (this$totalFee == null ? other$totalFee != null : !this$totalFee.equals(other$totalFee)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$endDay = this.getEndDay();
        final Object other$endDay = other.getEndDay();
        if (this$endDay == null ? other$endDay != null : !this$endDay.equals(other$endDay)) return false;
        final Object this$payTypeStr = this.getPayTypeStr();
        final Object other$payTypeStr = other.getPayTypeStr();
        if (this$payTypeStr == null ? other$payTypeStr != null : !this$payTypeStr.equals(other$payTypeStr)) return false;
        final Object this$invoiceStatus = this.getInvoiceStatus();
        final Object other$invoiceStatus = other.getInvoiceStatus();
        if (this$invoiceStatus == null ? other$invoiceStatus != null : !this$invoiceStatus.equals(other$invoiceStatus)) return false;
        final Object this$invoiceType = this.getInvoiceType();
        final Object other$invoiceType = other.getInvoiceType();
        if (this$invoiceType == null ? other$invoiceType != null : !this$invoiceType.equals(other$invoiceType)) return false;
        final Object this$invoiceNote = this.getInvoiceNote();
        final Object other$invoiceNote = other.getInvoiceNote();
        if (this$invoiceNote == null ? other$invoiceNote != null : !this$invoiceNote.equals(other$invoiceNote)) return false;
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
        final Object this$committeeNames = this.getCommitteeNames();
        final Object other$committeeNames = other.getCommitteeNames();
        if (this$committeeNames == null ? other$committeeNames != null : !this$committeeNames.equals(other$committeeNames)) return false;
        final Object this$branchName = this.getBranchName();
        final Object other$branchName = other.getBranchName();
        if (this$branchName == null ? other$branchName != null : !this$branchName.equals(other$branchName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpMemShipNotifyListForExport;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $payId = this.getPayId();
        result = result * PRIME + ($payId == null ? 43 : $payId.hashCode());
        final Object $membershipId = this.getMembershipId();
        result = result * PRIME + ($membershipId == null ? 43 : $membershipId.hashCode());
        final Object $payType = this.getPayType();
        result = result * PRIME + ($payType == null ? 43 : $payType.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $payTime = this.getPayTime();
        result = result * PRIME + ($payTime == null ? 43 : $payTime.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $memberNo = this.getMemberNo();
        result = result * PRIME + ($memberNo == null ? 43 : $memberNo.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $exportMembershipFees = this.getExportMembershipFees();
        result = result * PRIME + ($exportMembershipFees == null ? 43 : $exportMembershipFees.hashCode());
        final Object $membershipFees = this.getMembershipFees();
        result = result * PRIME + ($membershipFees == null ? 43 : $membershipFees.hashCode());
        final Object $totalFee = this.getTotalFee();
        result = result * PRIME + ($totalFee == null ? 43 : $totalFee.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $endDay = this.getEndDay();
        result = result * PRIME + ($endDay == null ? 43 : $endDay.hashCode());
        final Object $payTypeStr = this.getPayTypeStr();
        result = result * PRIME + ($payTypeStr == null ? 43 : $payTypeStr.hashCode());
        final Object $invoiceStatus = this.getInvoiceStatus();
        result = result * PRIME + ($invoiceStatus == null ? 43 : $invoiceStatus.hashCode());
        final Object $invoiceType = this.getInvoiceType();
        result = result * PRIME + ($invoiceType == null ? 43 : $invoiceType.hashCode());
        final Object $invoiceNote = this.getInvoiceNote();
        result = result * PRIME + ($invoiceNote == null ? 43 : $invoiceNote.hashCode());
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
        final Object $committeeNames = this.getCommitteeNames();
        result = result * PRIME + ($committeeNames == null ? 43 : $committeeNames.hashCode());
        final Object $branchName = this.getBranchName();
        result = result * PRIME + ($branchName == null ? 43 : $branchName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpMemShipNotifyListForExport(payId=" + this.getPayId() + ", membershipId=" + this.getMembershipId() + ", createTime=" + this.getCreateTime() + ", payTime=" + this.getPayTime() + ", username=" + this.getUsername() + ", memberNo=" + this.getMemberNo() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", mobile=" + this.getMobile() + ", jobName=" + this.getJobName() + ", exportMembershipFees=" + this.getExportMembershipFees() + ", membershipFees=" + this.getMembershipFees() + ", totalFee=" + this.getTotalFee() + ", endTime=" + this.getEndTime() + ", endDay=" + this.getEndDay() + ", payType=" + this.getPayType() + ", payTypeStr=" + this.getPayTypeStr() + ", invoiceStatus=" + this.getInvoiceStatus() + ", invoiceType=" + this.getInvoiceType() + ", invoiceNote=" + this.getInvoiceNote() + ", invoiceHeader=" + this.getInvoiceHeader() + ", taxNumber=" + this.getTaxNumber() + ", email=" + this.getEmail() + ", registerPlace=" + this.getRegisterPlace() + ", companyPhone=" + this.getCompanyPhone() + ", bank=" + this.getBank() + ", bankAccount=" + this.getBankAccount() + ", committeeNames=" + this.getCommitteeNames() + ", branchName=" + this.getBranchName() + ")";
    }
}
