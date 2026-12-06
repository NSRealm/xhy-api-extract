package com.shy.db.bo;

import com.alibaba.excel.annotation.ExcelProperty;
import java.math.BigDecimal;

/**
 * 劳务代开发放：导出 / 导入共用列（与 Excel 表头一致）
 */
public class LaborAgencyFeeExcelBo {
    @ExcelProperty("事项名称")
    private String matterName;
    @ExcelProperty("费用名称")
    private String feeName;
    @ExcelProperty("姓名")
    private String username;
    @ExcelProperty("手机号")
    private String mobile;
    @ExcelProperty("单位名称")
    private String companyName;
    @ExcelProperty("单位职务")
    private String companyJob;
    @ExcelProperty("身份证号")
    private String idCard;
    @ExcelProperty("开户行")
    private String bank;
    @ExcelProperty("银行卡号")
    private String bankNo;
    @ExcelProperty("开票金额(元)")
    private BigDecimal amount;
    @ExcelProperty("劳务合同")
    private String businessContract;
    @ExcelProperty("发票")
    private String invoiceImg;
    @ExcelProperty("开票状态")
    private String invoiceStatusText;

    public LaborAgencyFeeExcelBo() {
    }

    public String getMatterName() {
        return this.matterName;
    }

    public String getFeeName() {
        return this.feeName;
    }

    public String getUsername() {
        return this.username;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getIdCard() {
        return this.idCard;
    }

    public String getBank() {
        return this.bank;
    }

    public String getBankNo() {
        return this.bankNo;
    }

    public BigDecimal getAmount() {
        return this.amount;
    }

    public String getBusinessContract() {
        return this.businessContract;
    }

    public String getInvoiceImg() {
        return this.invoiceImg;
    }

    public String getInvoiceStatusText() {
        return this.invoiceStatusText;
    }

    public void setMatterName(final String matterName) {
        this.matterName = matterName;
    }

    public void setFeeName(final String feeName) {
        this.feeName = feeName;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setIdCard(final String idCard) {
        this.idCard = idCard;
    }

    public void setBank(final String bank) {
        this.bank = bank;
    }

    public void setBankNo(final String bankNo) {
        this.bankNo = bankNo;
    }

    public void setAmount(final BigDecimal amount) {
        this.amount = amount;
    }

    public void setBusinessContract(final String businessContract) {
        this.businessContract = businessContract;
    }

    public void setInvoiceImg(final String invoiceImg) {
        this.invoiceImg = invoiceImg;
    }

    public void setInvoiceStatusText(final String invoiceStatusText) {
        this.invoiceStatusText = invoiceStatusText;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof LaborAgencyFeeExcelBo)) return false;
        final LaborAgencyFeeExcelBo other = (LaborAgencyFeeExcelBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$matterName = this.getMatterName();
        final Object other$matterName = other.getMatterName();
        if (this$matterName == null ? other$matterName != null : !this$matterName.equals(other$matterName)) return false;
        final Object this$feeName = this.getFeeName();
        final Object other$feeName = other.getFeeName();
        if (this$feeName == null ? other$feeName != null : !this$feeName.equals(other$feeName)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$idCard = this.getIdCard();
        final Object other$idCard = other.getIdCard();
        if (this$idCard == null ? other$idCard != null : !this$idCard.equals(other$idCard)) return false;
        final Object this$bank = this.getBank();
        final Object other$bank = other.getBank();
        if (this$bank == null ? other$bank != null : !this$bank.equals(other$bank)) return false;
        final Object this$bankNo = this.getBankNo();
        final Object other$bankNo = other.getBankNo();
        if (this$bankNo == null ? other$bankNo != null : !this$bankNo.equals(other$bankNo)) return false;
        final Object this$amount = this.getAmount();
        final Object other$amount = other.getAmount();
        if (this$amount == null ? other$amount != null : !this$amount.equals(other$amount)) return false;
        final Object this$businessContract = this.getBusinessContract();
        final Object other$businessContract = other.getBusinessContract();
        if (this$businessContract == null ? other$businessContract != null : !this$businessContract.equals(other$businessContract)) return false;
        final Object this$invoiceImg = this.getInvoiceImg();
        final Object other$invoiceImg = other.getInvoiceImg();
        if (this$invoiceImg == null ? other$invoiceImg != null : !this$invoiceImg.equals(other$invoiceImg)) return false;
        final Object this$invoiceStatusText = this.getInvoiceStatusText();
        final Object other$invoiceStatusText = other.getInvoiceStatusText();
        if (this$invoiceStatusText == null ? other$invoiceStatusText != null : !this$invoiceStatusText.equals(other$invoiceStatusText)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof LaborAgencyFeeExcelBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $matterName = this.getMatterName();
        result = result * PRIME + ($matterName == null ? 43 : $matterName.hashCode());
        final Object $feeName = this.getFeeName();
        result = result * PRIME + ($feeName == null ? 43 : $feeName.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $idCard = this.getIdCard();
        result = result * PRIME + ($idCard == null ? 43 : $idCard.hashCode());
        final Object $bank = this.getBank();
        result = result * PRIME + ($bank == null ? 43 : $bank.hashCode());
        final Object $bankNo = this.getBankNo();
        result = result * PRIME + ($bankNo == null ? 43 : $bankNo.hashCode());
        final Object $amount = this.getAmount();
        result = result * PRIME + ($amount == null ? 43 : $amount.hashCode());
        final Object $businessContract = this.getBusinessContract();
        result = result * PRIME + ($businessContract == null ? 43 : $businessContract.hashCode());
        final Object $invoiceImg = this.getInvoiceImg();
        result = result * PRIME + ($invoiceImg == null ? 43 : $invoiceImg.hashCode());
        final Object $invoiceStatusText = this.getInvoiceStatusText();
        result = result * PRIME + ($invoiceStatusText == null ? 43 : $invoiceStatusText.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "LaborAgencyFeeExcelBo(matterName=" + this.getMatterName() + ", feeName=" + this.getFeeName() + ", username=" + this.getUsername() + ", mobile=" + this.getMobile() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", idCard=" + this.getIdCard() + ", bank=" + this.getBank() + ", bankNo=" + this.getBankNo() + ", amount=" + this.getAmount() + ", businessContract=" + this.getBusinessContract() + ", invoiceImg=" + this.getInvoiceImg() + ", invoiceStatusText=" + this.getInvoiceStatusText() + ")";
    }
}
