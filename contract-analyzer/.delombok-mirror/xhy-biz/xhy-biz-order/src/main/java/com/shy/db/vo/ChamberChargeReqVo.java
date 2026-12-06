package com.shy.db.vo;

import cn.hutool.core.collection.CollUtil;
import com.shy.db.dto.OrderItemDto;
import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 协会缴费 请求vo
 * @author ：ZhaoYuhao
 * @date   ：2025/6/25 11:16
 */
@Schema(description = "协会缴费 请求vo")
public class ChamberChargeReqVo implements Serializable {
    /**
     * 订单信息
     */
    @Schema(description = "协会id")
    private Integer shId;
    @NotEmpty(message = "productItems 不能为空，请至少添加一项购买商品！")
    @Schema(description = "购买明细列表，必填")
    private List<OrderItemDto> productItems;
    @Schema(description = "备注")
    private String remark;
    @Schema(description = "支付凭证")
    private String proofUrl;
    @Schema(description = "续费合同")
    private String contractUrl;
    @Schema(description = "订单状态 0-未支付 1-已支付")
    @NotNull(message = "订单状态不能为空！")
    private Integer payStatus;
    @Schema(description = "购买类型 1-新购 2-续费")
    private Integer purchaseType;
    @Schema(description = "购买业务id")
    private Long subjectId;
    /**
     * 开票信息
     */
    @Schema(description = "是否需要开票")
    private Boolean needInvoice = true;
    @Schema(description = "开票主体 0上海公司 -1武汉公司 -2成都公司")
    @NotNull(message = "开票主体不能为空！")
    private Integer invoiceCompanyId;
    @Schema(description = "开票类型 是否为专票")
    @NotNull(message = "开票类型不能为空！")
    private Boolean specialTicket;
    @Schema(description = "发票抬头")
    @NotNull(message = "发票抬头不能为空！")
    private String invoiceHeader;
    @Schema(description = "税号")
    @NotNull(message = "税号不能为空！")
    private String taxNumber;
    @Schema(description = "邮箱地址")
    @NotNull(message = "邮箱地址不能为空！")
    private String mailAddress;
    /**
     * 专票附加字段
     */
    @Schema(description = "银行账户")
    private String bankAccount;
    @Schema(description = "开户银行")
    private String bank;
    @Schema(description = "注册地址")
    private String registerPlace;
    @Schema(description = "单位电话")
    private String companyPhone;

    /**
     * 获取所有项目总金额
     */
    public BigDecimal getTotalAmount() {
        if (CollUtil.isEmpty(productItems)) {
            return BigDecimal.ZERO;
        }
        return productItems.stream().map(OrderItemDto::getChargeAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 订单信息
     */
    public Integer getShId() {
        return this.shId;
    }

    public List<OrderItemDto> getProductItems() {
        return this.productItems;
    }

    public String getRemark() {
        return this.remark;
    }

    public String getProofUrl() {
        return this.proofUrl;
    }

    public String getContractUrl() {
        return this.contractUrl;
    }

    public Integer getPayStatus() {
        return this.payStatus;
    }

    public Integer getPurchaseType() {
        return this.purchaseType;
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    /**
     * 开票信息
     */
    public Boolean getNeedInvoice() {
        return this.needInvoice;
    }

    public Integer getInvoiceCompanyId() {
        return this.invoiceCompanyId;
    }

    public Boolean getSpecialTicket() {
        return this.specialTicket;
    }

    public String getInvoiceHeader() {
        return this.invoiceHeader;
    }

    public String getTaxNumber() {
        return this.taxNumber;
    }

    public String getMailAddress() {
        return this.mailAddress;
    }

    /**
     * 专票附加字段
     */
    public String getBankAccount() {
        return this.bankAccount;
    }

    public String getBank() {
        return this.bank;
    }

    public String getRegisterPlace() {
        return this.registerPlace;
    }

    public String getCompanyPhone() {
        return this.companyPhone;
    }

    /**
     * 订单信息
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setProductItems(final List<OrderItemDto> productItems) {
        this.productItems = productItems;
    }

    public void setRemark(final String remark) {
        this.remark = remark;
    }

    public void setProofUrl(final String proofUrl) {
        this.proofUrl = proofUrl;
    }

    public void setContractUrl(final String contractUrl) {
        this.contractUrl = contractUrl;
    }

    public void setPayStatus(final Integer payStatus) {
        this.payStatus = payStatus;
    }

    public void setPurchaseType(final Integer purchaseType) {
        this.purchaseType = purchaseType;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    /**
     * 开票信息
     */
    public void setNeedInvoice(final Boolean needInvoice) {
        this.needInvoice = needInvoice;
    }

    public void setInvoiceCompanyId(final Integer invoiceCompanyId) {
        this.invoiceCompanyId = invoiceCompanyId;
    }

    public void setSpecialTicket(final Boolean specialTicket) {
        this.specialTicket = specialTicket;
    }

    public void setInvoiceHeader(final String invoiceHeader) {
        this.invoiceHeader = invoiceHeader;
    }

    public void setTaxNumber(final String taxNumber) {
        this.taxNumber = taxNumber;
    }

    public void setMailAddress(final String mailAddress) {
        this.mailAddress = mailAddress;
    }

    /**
     * 专票附加字段
     */
    public void setBankAccount(final String bankAccount) {
        this.bankAccount = bankAccount;
    }

    public void setBank(final String bank) {
        this.bank = bank;
    }

    public void setRegisterPlace(final String registerPlace) {
        this.registerPlace = registerPlace;
    }

    public void setCompanyPhone(final String companyPhone) {
        this.companyPhone = companyPhone;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ChamberChargeReqVo)) return false;
        final ChamberChargeReqVo other = (ChamberChargeReqVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$payStatus = this.getPayStatus();
        final Object other$payStatus = other.getPayStatus();
        if (this$payStatus == null ? other$payStatus != null : !this$payStatus.equals(other$payStatus)) return false;
        final Object this$purchaseType = this.getPurchaseType();
        final Object other$purchaseType = other.getPurchaseType();
        if (this$purchaseType == null ? other$purchaseType != null : !this$purchaseType.equals(other$purchaseType)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$needInvoice = this.getNeedInvoice();
        final Object other$needInvoice = other.getNeedInvoice();
        if (this$needInvoice == null ? other$needInvoice != null : !this$needInvoice.equals(other$needInvoice)) return false;
        final Object this$invoiceCompanyId = this.getInvoiceCompanyId();
        final Object other$invoiceCompanyId = other.getInvoiceCompanyId();
        if (this$invoiceCompanyId == null ? other$invoiceCompanyId != null : !this$invoiceCompanyId.equals(other$invoiceCompanyId)) return false;
        final Object this$specialTicket = this.getSpecialTicket();
        final Object other$specialTicket = other.getSpecialTicket();
        if (this$specialTicket == null ? other$specialTicket != null : !this$specialTicket.equals(other$specialTicket)) return false;
        final Object this$productItems = this.getProductItems();
        final Object other$productItems = other.getProductItems();
        if (this$productItems == null ? other$productItems != null : !this$productItems.equals(other$productItems)) return false;
        final Object this$remark = this.getRemark();
        final Object other$remark = other.getRemark();
        if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
        final Object this$proofUrl = this.getProofUrl();
        final Object other$proofUrl = other.getProofUrl();
        if (this$proofUrl == null ? other$proofUrl != null : !this$proofUrl.equals(other$proofUrl)) return false;
        final Object this$contractUrl = this.getContractUrl();
        final Object other$contractUrl = other.getContractUrl();
        if (this$contractUrl == null ? other$contractUrl != null : !this$contractUrl.equals(other$contractUrl)) return false;
        final Object this$invoiceHeader = this.getInvoiceHeader();
        final Object other$invoiceHeader = other.getInvoiceHeader();
        if (this$invoiceHeader == null ? other$invoiceHeader != null : !this$invoiceHeader.equals(other$invoiceHeader)) return false;
        final Object this$taxNumber = this.getTaxNumber();
        final Object other$taxNumber = other.getTaxNumber();
        if (this$taxNumber == null ? other$taxNumber != null : !this$taxNumber.equals(other$taxNumber)) return false;
        final Object this$mailAddress = this.getMailAddress();
        final Object other$mailAddress = other.getMailAddress();
        if (this$mailAddress == null ? other$mailAddress != null : !this$mailAddress.equals(other$mailAddress)) return false;
        final Object this$bankAccount = this.getBankAccount();
        final Object other$bankAccount = other.getBankAccount();
        if (this$bankAccount == null ? other$bankAccount != null : !this$bankAccount.equals(other$bankAccount)) return false;
        final Object this$bank = this.getBank();
        final Object other$bank = other.getBank();
        if (this$bank == null ? other$bank != null : !this$bank.equals(other$bank)) return false;
        final Object this$registerPlace = this.getRegisterPlace();
        final Object other$registerPlace = other.getRegisterPlace();
        if (this$registerPlace == null ? other$registerPlace != null : !this$registerPlace.equals(other$registerPlace)) return false;
        final Object this$companyPhone = this.getCompanyPhone();
        final Object other$companyPhone = other.getCompanyPhone();
        if (this$companyPhone == null ? other$companyPhone != null : !this$companyPhone.equals(other$companyPhone)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ChamberChargeReqVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $payStatus = this.getPayStatus();
        result = result * PRIME + ($payStatus == null ? 43 : $payStatus.hashCode());
        final Object $purchaseType = this.getPurchaseType();
        result = result * PRIME + ($purchaseType == null ? 43 : $purchaseType.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $needInvoice = this.getNeedInvoice();
        result = result * PRIME + ($needInvoice == null ? 43 : $needInvoice.hashCode());
        final Object $invoiceCompanyId = this.getInvoiceCompanyId();
        result = result * PRIME + ($invoiceCompanyId == null ? 43 : $invoiceCompanyId.hashCode());
        final Object $specialTicket = this.getSpecialTicket();
        result = result * PRIME + ($specialTicket == null ? 43 : $specialTicket.hashCode());
        final Object $productItems = this.getProductItems();
        result = result * PRIME + ($productItems == null ? 43 : $productItems.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        final Object $proofUrl = this.getProofUrl();
        result = result * PRIME + ($proofUrl == null ? 43 : $proofUrl.hashCode());
        final Object $contractUrl = this.getContractUrl();
        result = result * PRIME + ($contractUrl == null ? 43 : $contractUrl.hashCode());
        final Object $invoiceHeader = this.getInvoiceHeader();
        result = result * PRIME + ($invoiceHeader == null ? 43 : $invoiceHeader.hashCode());
        final Object $taxNumber = this.getTaxNumber();
        result = result * PRIME + ($taxNumber == null ? 43 : $taxNumber.hashCode());
        final Object $mailAddress = this.getMailAddress();
        result = result * PRIME + ($mailAddress == null ? 43 : $mailAddress.hashCode());
        final Object $bankAccount = this.getBankAccount();
        result = result * PRIME + ($bankAccount == null ? 43 : $bankAccount.hashCode());
        final Object $bank = this.getBank();
        result = result * PRIME + ($bank == null ? 43 : $bank.hashCode());
        final Object $registerPlace = this.getRegisterPlace();
        result = result * PRIME + ($registerPlace == null ? 43 : $registerPlace.hashCode());
        final Object $companyPhone = this.getCompanyPhone();
        result = result * PRIME + ($companyPhone == null ? 43 : $companyPhone.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ChamberChargeReqVo(shId=" + this.getShId() + ", productItems=" + this.getProductItems() + ", remark=" + this.getRemark() + ", proofUrl=" + this.getProofUrl() + ", contractUrl=" + this.getContractUrl() + ", payStatus=" + this.getPayStatus() + ", purchaseType=" + this.getPurchaseType() + ", subjectId=" + this.getSubjectId() + ", needInvoice=" + this.getNeedInvoice() + ", invoiceCompanyId=" + this.getInvoiceCompanyId() + ", specialTicket=" + this.getSpecialTicket() + ", invoiceHeader=" + this.getInvoiceHeader() + ", taxNumber=" + this.getTaxNumber() + ", mailAddress=" + this.getMailAddress() + ", bankAccount=" + this.getBankAccount() + ", bank=" + this.getBank() + ", registerPlace=" + this.getRegisterPlace() + ", companyPhone=" + this.getCompanyPhone() + ")";
    }

    public ChamberChargeReqVo() {
    }
}
