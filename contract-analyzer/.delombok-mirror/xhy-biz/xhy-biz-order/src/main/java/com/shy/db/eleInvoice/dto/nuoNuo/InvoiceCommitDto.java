package com.shy.db.eleInvoice.dto.nuoNuo;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.apache.commons.lang3.StringUtils;
import java.math.BigDecimal;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class InvoiceCommitDto {
    private String buyerAccount;
    private String buyerAddress;
    private String buyerName;
    private String buyerPhone;
    private String buyerTaxNum;
    private String buyerTel;
    private String checker;
    private String clerk;
    private String clerkId;
    private String departmentId;
    private String email;
    private String extensionNumber;
    private String invoiceCode;
    private String invoiceDate;
    private String invoiceLine;
    private String invoiceNum;
    private String invoiceType;
    private String listFlag;
    private String listName;
    private String machineCode;
    private String orderNo;
    private String payee;
    private String proxyInvoiceFlag;
    private String pushMode;
    private String remark;
    private String salerAccount;
    private String salerAddress;
    private String salerTaxNum;
    private String salerTel;
    private String terminalNumber;
    private List<InvoiceGoodsInfo> invoiceDetail;

    public void genPushMode(String buyerEmail, String buyerPhone) {
        if (StringUtils.isNotBlank(buyerEmail) && StringUtils.isNotBlank(buyerPhone)) {
            setPushMode("2");
        } else if (StringUtils.isNotBlank(buyerEmail)) {
            setPushMode("0");
        } else if (StringUtils.isNotBlank(buyerPhone)) {
            setPushMode("1");
        }
    }


    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class InvoiceGoodsInfo {
        private String favouredPolicyFlag;
        private String favouredPolicyName;
        private String goodsCode;
        private String goodsName;
        private String invoiceLineProperty;
        private Integer num;
        private BigDecimal price;
        private String specType;
        private String tax;
        private String taxExcludedAmount;
        private String taxIncludedAmount;
        private String taxRate;
        private String unit;
        private String withTaxFlag;
        private String zeroRateFlag;

        public InvoiceGoodsInfo() {
        }

        public String getFavouredPolicyFlag() {
            return this.favouredPolicyFlag;
        }

        public String getFavouredPolicyName() {
            return this.favouredPolicyName;
        }

        public String getGoodsCode() {
            return this.goodsCode;
        }

        public String getGoodsName() {
            return this.goodsName;
        }

        public String getInvoiceLineProperty() {
            return this.invoiceLineProperty;
        }

        public Integer getNum() {
            return this.num;
        }

        public BigDecimal getPrice() {
            return this.price;
        }

        public String getSpecType() {
            return this.specType;
        }

        public String getTax() {
            return this.tax;
        }

        public String getTaxExcludedAmount() {
            return this.taxExcludedAmount;
        }

        public String getTaxIncludedAmount() {
            return this.taxIncludedAmount;
        }

        public String getTaxRate() {
            return this.taxRate;
        }

        public String getUnit() {
            return this.unit;
        }

        public String getWithTaxFlag() {
            return this.withTaxFlag;
        }

        public String getZeroRateFlag() {
            return this.zeroRateFlag;
        }

        public void setFavouredPolicyFlag(final String favouredPolicyFlag) {
            this.favouredPolicyFlag = favouredPolicyFlag;
        }

        public void setFavouredPolicyName(final String favouredPolicyName) {
            this.favouredPolicyName = favouredPolicyName;
        }

        public void setGoodsCode(final String goodsCode) {
            this.goodsCode = goodsCode;
        }

        public void setGoodsName(final String goodsName) {
            this.goodsName = goodsName;
        }

        public void setInvoiceLineProperty(final String invoiceLineProperty) {
            this.invoiceLineProperty = invoiceLineProperty;
        }

        public void setNum(final Integer num) {
            this.num = num;
        }

        public void setPrice(final BigDecimal price) {
            this.price = price;
        }

        public void setSpecType(final String specType) {
            this.specType = specType;
        }

        public void setTax(final String tax) {
            this.tax = tax;
        }

        public void setTaxExcludedAmount(final String taxExcludedAmount) {
            this.taxExcludedAmount = taxExcludedAmount;
        }

        public void setTaxIncludedAmount(final String taxIncludedAmount) {
            this.taxIncludedAmount = taxIncludedAmount;
        }

        public void setTaxRate(final String taxRate) {
            this.taxRate = taxRate;
        }

        public void setUnit(final String unit) {
            this.unit = unit;
        }

        public void setWithTaxFlag(final String withTaxFlag) {
            this.withTaxFlag = withTaxFlag;
        }

        public void setZeroRateFlag(final String zeroRateFlag) {
            this.zeroRateFlag = zeroRateFlag;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof InvoiceCommitDto.InvoiceGoodsInfo)) return false;
            final InvoiceCommitDto.InvoiceGoodsInfo other = (InvoiceCommitDto.InvoiceGoodsInfo) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$num = this.getNum();
            final Object other$num = other.getNum();
            if (this$num == null ? other$num != null : !this$num.equals(other$num)) return false;
            final Object this$favouredPolicyFlag = this.getFavouredPolicyFlag();
            final Object other$favouredPolicyFlag = other.getFavouredPolicyFlag();
            if (this$favouredPolicyFlag == null ? other$favouredPolicyFlag != null : !this$favouredPolicyFlag.equals(other$favouredPolicyFlag)) return false;
            final Object this$favouredPolicyName = this.getFavouredPolicyName();
            final Object other$favouredPolicyName = other.getFavouredPolicyName();
            if (this$favouredPolicyName == null ? other$favouredPolicyName != null : !this$favouredPolicyName.equals(other$favouredPolicyName)) return false;
            final Object this$goodsCode = this.getGoodsCode();
            final Object other$goodsCode = other.getGoodsCode();
            if (this$goodsCode == null ? other$goodsCode != null : !this$goodsCode.equals(other$goodsCode)) return false;
            final Object this$goodsName = this.getGoodsName();
            final Object other$goodsName = other.getGoodsName();
            if (this$goodsName == null ? other$goodsName != null : !this$goodsName.equals(other$goodsName)) return false;
            final Object this$invoiceLineProperty = this.getInvoiceLineProperty();
            final Object other$invoiceLineProperty = other.getInvoiceLineProperty();
            if (this$invoiceLineProperty == null ? other$invoiceLineProperty != null : !this$invoiceLineProperty.equals(other$invoiceLineProperty)) return false;
            final Object this$price = this.getPrice();
            final Object other$price = other.getPrice();
            if (this$price == null ? other$price != null : !this$price.equals(other$price)) return false;
            final Object this$specType = this.getSpecType();
            final Object other$specType = other.getSpecType();
            if (this$specType == null ? other$specType != null : !this$specType.equals(other$specType)) return false;
            final Object this$tax = this.getTax();
            final Object other$tax = other.getTax();
            if (this$tax == null ? other$tax != null : !this$tax.equals(other$tax)) return false;
            final Object this$taxExcludedAmount = this.getTaxExcludedAmount();
            final Object other$taxExcludedAmount = other.getTaxExcludedAmount();
            if (this$taxExcludedAmount == null ? other$taxExcludedAmount != null : !this$taxExcludedAmount.equals(other$taxExcludedAmount)) return false;
            final Object this$taxIncludedAmount = this.getTaxIncludedAmount();
            final Object other$taxIncludedAmount = other.getTaxIncludedAmount();
            if (this$taxIncludedAmount == null ? other$taxIncludedAmount != null : !this$taxIncludedAmount.equals(other$taxIncludedAmount)) return false;
            final Object this$taxRate = this.getTaxRate();
            final Object other$taxRate = other.getTaxRate();
            if (this$taxRate == null ? other$taxRate != null : !this$taxRate.equals(other$taxRate)) return false;
            final Object this$unit = this.getUnit();
            final Object other$unit = other.getUnit();
            if (this$unit == null ? other$unit != null : !this$unit.equals(other$unit)) return false;
            final Object this$withTaxFlag = this.getWithTaxFlag();
            final Object other$withTaxFlag = other.getWithTaxFlag();
            if (this$withTaxFlag == null ? other$withTaxFlag != null : !this$withTaxFlag.equals(other$withTaxFlag)) return false;
            final Object this$zeroRateFlag = this.getZeroRateFlag();
            final Object other$zeroRateFlag = other.getZeroRateFlag();
            if (this$zeroRateFlag == null ? other$zeroRateFlag != null : !this$zeroRateFlag.equals(other$zeroRateFlag)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof InvoiceCommitDto.InvoiceGoodsInfo;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $num = this.getNum();
            result = result * PRIME + ($num == null ? 43 : $num.hashCode());
            final Object $favouredPolicyFlag = this.getFavouredPolicyFlag();
            result = result * PRIME + ($favouredPolicyFlag == null ? 43 : $favouredPolicyFlag.hashCode());
            final Object $favouredPolicyName = this.getFavouredPolicyName();
            result = result * PRIME + ($favouredPolicyName == null ? 43 : $favouredPolicyName.hashCode());
            final Object $goodsCode = this.getGoodsCode();
            result = result * PRIME + ($goodsCode == null ? 43 : $goodsCode.hashCode());
            final Object $goodsName = this.getGoodsName();
            result = result * PRIME + ($goodsName == null ? 43 : $goodsName.hashCode());
            final Object $invoiceLineProperty = this.getInvoiceLineProperty();
            result = result * PRIME + ($invoiceLineProperty == null ? 43 : $invoiceLineProperty.hashCode());
            final Object $price = this.getPrice();
            result = result * PRIME + ($price == null ? 43 : $price.hashCode());
            final Object $specType = this.getSpecType();
            result = result * PRIME + ($specType == null ? 43 : $specType.hashCode());
            final Object $tax = this.getTax();
            result = result * PRIME + ($tax == null ? 43 : $tax.hashCode());
            final Object $taxExcludedAmount = this.getTaxExcludedAmount();
            result = result * PRIME + ($taxExcludedAmount == null ? 43 : $taxExcludedAmount.hashCode());
            final Object $taxIncludedAmount = this.getTaxIncludedAmount();
            result = result * PRIME + ($taxIncludedAmount == null ? 43 : $taxIncludedAmount.hashCode());
            final Object $taxRate = this.getTaxRate();
            result = result * PRIME + ($taxRate == null ? 43 : $taxRate.hashCode());
            final Object $unit = this.getUnit();
            result = result * PRIME + ($unit == null ? 43 : $unit.hashCode());
            final Object $withTaxFlag = this.getWithTaxFlag();
            result = result * PRIME + ($withTaxFlag == null ? 43 : $withTaxFlag.hashCode());
            final Object $zeroRateFlag = this.getZeroRateFlag();
            result = result * PRIME + ($zeroRateFlag == null ? 43 : $zeroRateFlag.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "InvoiceCommitDto.InvoiceGoodsInfo(favouredPolicyFlag=" + this.getFavouredPolicyFlag() + ", favouredPolicyName=" + this.getFavouredPolicyName() + ", goodsCode=" + this.getGoodsCode() + ", goodsName=" + this.getGoodsName() + ", invoiceLineProperty=" + this.getInvoiceLineProperty() + ", num=" + this.getNum() + ", price=" + this.getPrice() + ", specType=" + this.getSpecType() + ", tax=" + this.getTax() + ", taxExcludedAmount=" + this.getTaxExcludedAmount() + ", taxIncludedAmount=" + this.getTaxIncludedAmount() + ", taxRate=" + this.getTaxRate() + ", unit=" + this.getUnit() + ", withTaxFlag=" + this.getWithTaxFlag() + ", zeroRateFlag=" + this.getZeroRateFlag() + ")";
        }
    }

    public InvoiceCommitDto() {
    }

    public String getBuyerAccount() {
        return this.buyerAccount;
    }

    public String getBuyerAddress() {
        return this.buyerAddress;
    }

    public String getBuyerName() {
        return this.buyerName;
    }

    public String getBuyerPhone() {
        return this.buyerPhone;
    }

    public String getBuyerTaxNum() {
        return this.buyerTaxNum;
    }

    public String getBuyerTel() {
        return this.buyerTel;
    }

    public String getChecker() {
        return this.checker;
    }

    public String getClerk() {
        return this.clerk;
    }

    public String getClerkId() {
        return this.clerkId;
    }

    public String getDepartmentId() {
        return this.departmentId;
    }

    public String getEmail() {
        return this.email;
    }

    public String getExtensionNumber() {
        return this.extensionNumber;
    }

    public String getInvoiceCode() {
        return this.invoiceCode;
    }

    public String getInvoiceDate() {
        return this.invoiceDate;
    }

    public String getInvoiceLine() {
        return this.invoiceLine;
    }

    public String getInvoiceNum() {
        return this.invoiceNum;
    }

    public String getInvoiceType() {
        return this.invoiceType;
    }

    public String getListFlag() {
        return this.listFlag;
    }

    public String getListName() {
        return this.listName;
    }

    public String getMachineCode() {
        return this.machineCode;
    }

    public String getOrderNo() {
        return this.orderNo;
    }

    public String getPayee() {
        return this.payee;
    }

    public String getProxyInvoiceFlag() {
        return this.proxyInvoiceFlag;
    }

    public String getPushMode() {
        return this.pushMode;
    }

    public String getRemark() {
        return this.remark;
    }

    public String getSalerAccount() {
        return this.salerAccount;
    }

    public String getSalerAddress() {
        return this.salerAddress;
    }

    public String getSalerTaxNum() {
        return this.salerTaxNum;
    }

    public String getSalerTel() {
        return this.salerTel;
    }

    public String getTerminalNumber() {
        return this.terminalNumber;
    }

    public List<InvoiceGoodsInfo> getInvoiceDetail() {
        return this.invoiceDetail;
    }

    public void setBuyerAccount(final String buyerAccount) {
        this.buyerAccount = buyerAccount;
    }

    public void setBuyerAddress(final String buyerAddress) {
        this.buyerAddress = buyerAddress;
    }

    public void setBuyerName(final String buyerName) {
        this.buyerName = buyerName;
    }

    public void setBuyerPhone(final String buyerPhone) {
        this.buyerPhone = buyerPhone;
    }

    public void setBuyerTaxNum(final String buyerTaxNum) {
        this.buyerTaxNum = buyerTaxNum;
    }

    public void setBuyerTel(final String buyerTel) {
        this.buyerTel = buyerTel;
    }

    public void setChecker(final String checker) {
        this.checker = checker;
    }

    public void setClerk(final String clerk) {
        this.clerk = clerk;
    }

    public void setClerkId(final String clerkId) {
        this.clerkId = clerkId;
    }

    public void setDepartmentId(final String departmentId) {
        this.departmentId = departmentId;
    }

    public void setEmail(final String email) {
        this.email = email;
    }

    public void setExtensionNumber(final String extensionNumber) {
        this.extensionNumber = extensionNumber;
    }

    public void setInvoiceCode(final String invoiceCode) {
        this.invoiceCode = invoiceCode;
    }

    public void setInvoiceDate(final String invoiceDate) {
        this.invoiceDate = invoiceDate;
    }

    public void setInvoiceLine(final String invoiceLine) {
        this.invoiceLine = invoiceLine;
    }

    public void setInvoiceNum(final String invoiceNum) {
        this.invoiceNum = invoiceNum;
    }

    public void setInvoiceType(final String invoiceType) {
        this.invoiceType = invoiceType;
    }

    public void setListFlag(final String listFlag) {
        this.listFlag = listFlag;
    }

    public void setListName(final String listName) {
        this.listName = listName;
    }

    public void setMachineCode(final String machineCode) {
        this.machineCode = machineCode;
    }

    public void setOrderNo(final String orderNo) {
        this.orderNo = orderNo;
    }

    public void setPayee(final String payee) {
        this.payee = payee;
    }

    public void setProxyInvoiceFlag(final String proxyInvoiceFlag) {
        this.proxyInvoiceFlag = proxyInvoiceFlag;
    }

    public void setPushMode(final String pushMode) {
        this.pushMode = pushMode;
    }

    public void setRemark(final String remark) {
        this.remark = remark;
    }

    public void setSalerAccount(final String salerAccount) {
        this.salerAccount = salerAccount;
    }

    public void setSalerAddress(final String salerAddress) {
        this.salerAddress = salerAddress;
    }

    public void setSalerTaxNum(final String salerTaxNum) {
        this.salerTaxNum = salerTaxNum;
    }

    public void setSalerTel(final String salerTel) {
        this.salerTel = salerTel;
    }

    public void setTerminalNumber(final String terminalNumber) {
        this.terminalNumber = terminalNumber;
    }

    public void setInvoiceDetail(final List<InvoiceGoodsInfo> invoiceDetail) {
        this.invoiceDetail = invoiceDetail;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof InvoiceCommitDto)) return false;
        final InvoiceCommitDto other = (InvoiceCommitDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$buyerAccount = this.getBuyerAccount();
        final Object other$buyerAccount = other.getBuyerAccount();
        if (this$buyerAccount == null ? other$buyerAccount != null : !this$buyerAccount.equals(other$buyerAccount)) return false;
        final Object this$buyerAddress = this.getBuyerAddress();
        final Object other$buyerAddress = other.getBuyerAddress();
        if (this$buyerAddress == null ? other$buyerAddress != null : !this$buyerAddress.equals(other$buyerAddress)) return false;
        final Object this$buyerName = this.getBuyerName();
        final Object other$buyerName = other.getBuyerName();
        if (this$buyerName == null ? other$buyerName != null : !this$buyerName.equals(other$buyerName)) return false;
        final Object this$buyerPhone = this.getBuyerPhone();
        final Object other$buyerPhone = other.getBuyerPhone();
        if (this$buyerPhone == null ? other$buyerPhone != null : !this$buyerPhone.equals(other$buyerPhone)) return false;
        final Object this$buyerTaxNum = this.getBuyerTaxNum();
        final Object other$buyerTaxNum = other.getBuyerTaxNum();
        if (this$buyerTaxNum == null ? other$buyerTaxNum != null : !this$buyerTaxNum.equals(other$buyerTaxNum)) return false;
        final Object this$buyerTel = this.getBuyerTel();
        final Object other$buyerTel = other.getBuyerTel();
        if (this$buyerTel == null ? other$buyerTel != null : !this$buyerTel.equals(other$buyerTel)) return false;
        final Object this$checker = this.getChecker();
        final Object other$checker = other.getChecker();
        if (this$checker == null ? other$checker != null : !this$checker.equals(other$checker)) return false;
        final Object this$clerk = this.getClerk();
        final Object other$clerk = other.getClerk();
        if (this$clerk == null ? other$clerk != null : !this$clerk.equals(other$clerk)) return false;
        final Object this$clerkId = this.getClerkId();
        final Object other$clerkId = other.getClerkId();
        if (this$clerkId == null ? other$clerkId != null : !this$clerkId.equals(other$clerkId)) return false;
        final Object this$departmentId = this.getDepartmentId();
        final Object other$departmentId = other.getDepartmentId();
        if (this$departmentId == null ? other$departmentId != null : !this$departmentId.equals(other$departmentId)) return false;
        final Object this$email = this.getEmail();
        final Object other$email = other.getEmail();
        if (this$email == null ? other$email != null : !this$email.equals(other$email)) return false;
        final Object this$extensionNumber = this.getExtensionNumber();
        final Object other$extensionNumber = other.getExtensionNumber();
        if (this$extensionNumber == null ? other$extensionNumber != null : !this$extensionNumber.equals(other$extensionNumber)) return false;
        final Object this$invoiceCode = this.getInvoiceCode();
        final Object other$invoiceCode = other.getInvoiceCode();
        if (this$invoiceCode == null ? other$invoiceCode != null : !this$invoiceCode.equals(other$invoiceCode)) return false;
        final Object this$invoiceDate = this.getInvoiceDate();
        final Object other$invoiceDate = other.getInvoiceDate();
        if (this$invoiceDate == null ? other$invoiceDate != null : !this$invoiceDate.equals(other$invoiceDate)) return false;
        final Object this$invoiceLine = this.getInvoiceLine();
        final Object other$invoiceLine = other.getInvoiceLine();
        if (this$invoiceLine == null ? other$invoiceLine != null : !this$invoiceLine.equals(other$invoiceLine)) return false;
        final Object this$invoiceNum = this.getInvoiceNum();
        final Object other$invoiceNum = other.getInvoiceNum();
        if (this$invoiceNum == null ? other$invoiceNum != null : !this$invoiceNum.equals(other$invoiceNum)) return false;
        final Object this$invoiceType = this.getInvoiceType();
        final Object other$invoiceType = other.getInvoiceType();
        if (this$invoiceType == null ? other$invoiceType != null : !this$invoiceType.equals(other$invoiceType)) return false;
        final Object this$listFlag = this.getListFlag();
        final Object other$listFlag = other.getListFlag();
        if (this$listFlag == null ? other$listFlag != null : !this$listFlag.equals(other$listFlag)) return false;
        final Object this$listName = this.getListName();
        final Object other$listName = other.getListName();
        if (this$listName == null ? other$listName != null : !this$listName.equals(other$listName)) return false;
        final Object this$machineCode = this.getMachineCode();
        final Object other$machineCode = other.getMachineCode();
        if (this$machineCode == null ? other$machineCode != null : !this$machineCode.equals(other$machineCode)) return false;
        final Object this$orderNo = this.getOrderNo();
        final Object other$orderNo = other.getOrderNo();
        if (this$orderNo == null ? other$orderNo != null : !this$orderNo.equals(other$orderNo)) return false;
        final Object this$payee = this.getPayee();
        final Object other$payee = other.getPayee();
        if (this$payee == null ? other$payee != null : !this$payee.equals(other$payee)) return false;
        final Object this$proxyInvoiceFlag = this.getProxyInvoiceFlag();
        final Object other$proxyInvoiceFlag = other.getProxyInvoiceFlag();
        if (this$proxyInvoiceFlag == null ? other$proxyInvoiceFlag != null : !this$proxyInvoiceFlag.equals(other$proxyInvoiceFlag)) return false;
        final Object this$pushMode = this.getPushMode();
        final Object other$pushMode = other.getPushMode();
        if (this$pushMode == null ? other$pushMode != null : !this$pushMode.equals(other$pushMode)) return false;
        final Object this$remark = this.getRemark();
        final Object other$remark = other.getRemark();
        if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
        final Object this$salerAccount = this.getSalerAccount();
        final Object other$salerAccount = other.getSalerAccount();
        if (this$salerAccount == null ? other$salerAccount != null : !this$salerAccount.equals(other$salerAccount)) return false;
        final Object this$salerAddress = this.getSalerAddress();
        final Object other$salerAddress = other.getSalerAddress();
        if (this$salerAddress == null ? other$salerAddress != null : !this$salerAddress.equals(other$salerAddress)) return false;
        final Object this$salerTaxNum = this.getSalerTaxNum();
        final Object other$salerTaxNum = other.getSalerTaxNum();
        if (this$salerTaxNum == null ? other$salerTaxNum != null : !this$salerTaxNum.equals(other$salerTaxNum)) return false;
        final Object this$salerTel = this.getSalerTel();
        final Object other$salerTel = other.getSalerTel();
        if (this$salerTel == null ? other$salerTel != null : !this$salerTel.equals(other$salerTel)) return false;
        final Object this$terminalNumber = this.getTerminalNumber();
        final Object other$terminalNumber = other.getTerminalNumber();
        if (this$terminalNumber == null ? other$terminalNumber != null : !this$terminalNumber.equals(other$terminalNumber)) return false;
        final Object this$invoiceDetail = this.getInvoiceDetail();
        final Object other$invoiceDetail = other.getInvoiceDetail();
        if (this$invoiceDetail == null ? other$invoiceDetail != null : !this$invoiceDetail.equals(other$invoiceDetail)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof InvoiceCommitDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $buyerAccount = this.getBuyerAccount();
        result = result * PRIME + ($buyerAccount == null ? 43 : $buyerAccount.hashCode());
        final Object $buyerAddress = this.getBuyerAddress();
        result = result * PRIME + ($buyerAddress == null ? 43 : $buyerAddress.hashCode());
        final Object $buyerName = this.getBuyerName();
        result = result * PRIME + ($buyerName == null ? 43 : $buyerName.hashCode());
        final Object $buyerPhone = this.getBuyerPhone();
        result = result * PRIME + ($buyerPhone == null ? 43 : $buyerPhone.hashCode());
        final Object $buyerTaxNum = this.getBuyerTaxNum();
        result = result * PRIME + ($buyerTaxNum == null ? 43 : $buyerTaxNum.hashCode());
        final Object $buyerTel = this.getBuyerTel();
        result = result * PRIME + ($buyerTel == null ? 43 : $buyerTel.hashCode());
        final Object $checker = this.getChecker();
        result = result * PRIME + ($checker == null ? 43 : $checker.hashCode());
        final Object $clerk = this.getClerk();
        result = result * PRIME + ($clerk == null ? 43 : $clerk.hashCode());
        final Object $clerkId = this.getClerkId();
        result = result * PRIME + ($clerkId == null ? 43 : $clerkId.hashCode());
        final Object $departmentId = this.getDepartmentId();
        result = result * PRIME + ($departmentId == null ? 43 : $departmentId.hashCode());
        final Object $email = this.getEmail();
        result = result * PRIME + ($email == null ? 43 : $email.hashCode());
        final Object $extensionNumber = this.getExtensionNumber();
        result = result * PRIME + ($extensionNumber == null ? 43 : $extensionNumber.hashCode());
        final Object $invoiceCode = this.getInvoiceCode();
        result = result * PRIME + ($invoiceCode == null ? 43 : $invoiceCode.hashCode());
        final Object $invoiceDate = this.getInvoiceDate();
        result = result * PRIME + ($invoiceDate == null ? 43 : $invoiceDate.hashCode());
        final Object $invoiceLine = this.getInvoiceLine();
        result = result * PRIME + ($invoiceLine == null ? 43 : $invoiceLine.hashCode());
        final Object $invoiceNum = this.getInvoiceNum();
        result = result * PRIME + ($invoiceNum == null ? 43 : $invoiceNum.hashCode());
        final Object $invoiceType = this.getInvoiceType();
        result = result * PRIME + ($invoiceType == null ? 43 : $invoiceType.hashCode());
        final Object $listFlag = this.getListFlag();
        result = result * PRIME + ($listFlag == null ? 43 : $listFlag.hashCode());
        final Object $listName = this.getListName();
        result = result * PRIME + ($listName == null ? 43 : $listName.hashCode());
        final Object $machineCode = this.getMachineCode();
        result = result * PRIME + ($machineCode == null ? 43 : $machineCode.hashCode());
        final Object $orderNo = this.getOrderNo();
        result = result * PRIME + ($orderNo == null ? 43 : $orderNo.hashCode());
        final Object $payee = this.getPayee();
        result = result * PRIME + ($payee == null ? 43 : $payee.hashCode());
        final Object $proxyInvoiceFlag = this.getProxyInvoiceFlag();
        result = result * PRIME + ($proxyInvoiceFlag == null ? 43 : $proxyInvoiceFlag.hashCode());
        final Object $pushMode = this.getPushMode();
        result = result * PRIME + ($pushMode == null ? 43 : $pushMode.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        final Object $salerAccount = this.getSalerAccount();
        result = result * PRIME + ($salerAccount == null ? 43 : $salerAccount.hashCode());
        final Object $salerAddress = this.getSalerAddress();
        result = result * PRIME + ($salerAddress == null ? 43 : $salerAddress.hashCode());
        final Object $salerTaxNum = this.getSalerTaxNum();
        result = result * PRIME + ($salerTaxNum == null ? 43 : $salerTaxNum.hashCode());
        final Object $salerTel = this.getSalerTel();
        result = result * PRIME + ($salerTel == null ? 43 : $salerTel.hashCode());
        final Object $terminalNumber = this.getTerminalNumber();
        result = result * PRIME + ($terminalNumber == null ? 43 : $terminalNumber.hashCode());
        final Object $invoiceDetail = this.getInvoiceDetail();
        result = result * PRIME + ($invoiceDetail == null ? 43 : $invoiceDetail.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "InvoiceCommitDto(buyerAccount=" + this.getBuyerAccount() + ", buyerAddress=" + this.getBuyerAddress() + ", buyerName=" + this.getBuyerName() + ", buyerPhone=" + this.getBuyerPhone() + ", buyerTaxNum=" + this.getBuyerTaxNum() + ", buyerTel=" + this.getBuyerTel() + ", checker=" + this.getChecker() + ", clerk=" + this.getClerk() + ", clerkId=" + this.getClerkId() + ", departmentId=" + this.getDepartmentId() + ", email=" + this.getEmail() + ", extensionNumber=" + this.getExtensionNumber() + ", invoiceCode=" + this.getInvoiceCode() + ", invoiceDate=" + this.getInvoiceDate() + ", invoiceLine=" + this.getInvoiceLine() + ", invoiceNum=" + this.getInvoiceNum() + ", invoiceType=" + this.getInvoiceType() + ", listFlag=" + this.getListFlag() + ", listName=" + this.getListName() + ", machineCode=" + this.getMachineCode() + ", orderNo=" + this.getOrderNo() + ", payee=" + this.getPayee() + ", proxyInvoiceFlag=" + this.getProxyInvoiceFlag() + ", pushMode=" + this.getPushMode() + ", remark=" + this.getRemark() + ", salerAccount=" + this.getSalerAccount() + ", salerAddress=" + this.getSalerAddress() + ", salerTaxNum=" + this.getSalerTaxNum() + ", salerTel=" + this.getSalerTel() + ", terminalNumber=" + this.getTerminalNumber() + ", invoiceDetail=" + this.getInvoiceDetail() + ")";
    }
}
