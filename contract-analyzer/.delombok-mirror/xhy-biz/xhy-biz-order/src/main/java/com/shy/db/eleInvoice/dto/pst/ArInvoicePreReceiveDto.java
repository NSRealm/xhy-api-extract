package com.shy.db.eleInvoice.dto.pst;

import cn.hutool.core.date.DateUtil;
import com.shy.common.enums.Constants;
import com.shy.db.eleInvoice.dto.InvoiceTypeEnum;
import com.shy.db.eleInvoice.dto.nuoNuo.InvoiceCommitDto;
import com.shy.db.eleInvoice.util.InvoiceTextUtils;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class ArInvoicePreReceiveDto {
    @NotNull(message = "arInvoiceDetails can\'t be null!")
    private List<InvoiceGoodsInfo> arInvoiceDetails;
    @NotNull(message = "billNumber can\'t be null!")
    private String billNumber;
    private String buyerAddrtel;
    private String buyerBankno;
    private String buyerEmail;
    @NotNull(message = "buyerName can\'t be null!")
    private String buyerName;
    private String buyerPhone;
    @NotNull(message = "buyerTaxno can\'t be null!")
    private String buyerTaxno;
    private String invoiceRemark;
    private String invoiceSpecial;
    @NotNull(message = "invoiceType can\'t be null!")
    private String invoiceType;
    @NotNull(message = "maker can\'t be null!")
    private String maker;
    private String payee;
    private String reviewer;
    @NotNull(message = "sellerName can\'t be null!")
    private String sellerName;
    @NotNull(message = "sellerTaxno can\'t be null!")
    private String sellerTaxno;
    @NotNull(message = "taxNo can\'t be null!")
    private String taxNo;
    private String appid;
    private String taxdiscCode;
    private String xhdwdh;
    private String xhdwdz;
    private String xhdwyh;
    private String xhdwzh;
    private Integer invoicingTo;
    private Integer isCheck;
    private Long invoiceRecordId;

    /**
     * 提交第三方前清洗开票文本字段。
     * <p>
     * 票面单行文本（抬头、税号、地址、电话、开户行及账号、邮箱、销方信息、开票人/收款人/复核人、
     * 商品明细名称/规格/单位）里的换行会被税局接口整张驳回，且换行在页面上不可见（用户粘贴发票信息时
     * 带进来的），提交前统一去掉；
     * 备注是多行文本，业务上要求按配置分行展示，只去首尾空白、保留中间换行。
     */
    public void stripLineBreaks() {
        this.buyerName = InvoiceTextUtils.stripLineBreak(buyerName);
        this.buyerTaxno = InvoiceTextUtils.stripLineBreak(buyerTaxno);
        this.buyerAddrtel = InvoiceTextUtils.stripLineBreak(buyerAddrtel);
        this.buyerBankno = InvoiceTextUtils.stripLineBreak(buyerBankno);
        this.buyerPhone = InvoiceTextUtils.stripLineBreak(buyerPhone);
        this.buyerEmail = InvoiceTextUtils.stripLineBreak(buyerEmail);
        this.sellerName = InvoiceTextUtils.stripLineBreak(sellerName);
        this.sellerTaxno = InvoiceTextUtils.stripLineBreak(sellerTaxno);
        this.taxNo = InvoiceTextUtils.stripLineBreak(taxNo);
        this.maker = InvoiceTextUtils.stripLineBreak(maker);
        this.payee = InvoiceTextUtils.stripLineBreak(payee);
        this.reviewer = InvoiceTextUtils.stripLineBreak(reviewer);
        this.xhdwdz = InvoiceTextUtils.stripLineBreak(xhdwdz);
        this.xhdwdh = InvoiceTextUtils.stripLineBreak(xhdwdh);
        this.xhdwyh = InvoiceTextUtils.stripLineBreak(xhdwyh);
        this.xhdwzh = InvoiceTextUtils.stripLineBreak(xhdwzh);
        // 备注保留换行，只清掉拼接时留下的首尾空白/空行；同时把 Windows 换行统一成 \n，避免不可见的 \r 带到票面
        this.invoiceRemark = invoiceRemark == null ? null : invoiceRemark.replace("\r\n", "\n").replace('\r', '\n').trim();
        if (arInvoiceDetails != null) {
            arInvoiceDetails.forEach(InvoiceGoodsInfo::stripLineBreaks);
        }
    }

    public InvoiceCommitDto trans2InvoiceCommitDto() {
        InvoiceCommitDto invoiceCommit = new InvoiceCommitDto();
        invoiceCommit.setBuyerAccount(buyerBankno);
        invoiceCommit.setBuyerName(buyerName);
        invoiceCommit.setBuyerAddress(buyerAddrtel);
        invoiceCommit.setBuyerPhone(buyerPhone);
        invoiceCommit.setBuyerTaxNum(buyerTaxno);
        invoiceCommit.setEmail(buyerEmail);
        invoiceCommit.genPushMode(buyerEmail, buyerPhone);
        invoiceCommit.setSalerTaxNum(sellerTaxno);
        invoiceCommit.setSalerAccount(xhdwyh + xhdwzh);
        invoiceCommit.setSalerAddress(xhdwdz);
        invoiceCommit.setSalerTel(xhdwdh);
        invoiceCommit.setOrderNo(billNumber);
        invoiceCommit.setClerk(maker);
        invoiceCommit.setChecker(reviewer);
        invoiceCommit.setPayee(payee);
        invoiceCommit.setRemark(invoiceRemark);
        invoiceCommit.setInvoiceLine(InvoiceTypeEnum.getNNType(invoiceType));
        invoiceCommit.setInvoiceDate(DateUtil.format(new Date(), Constants.STANDARD_DATE_TIME_FORMAT));
        invoiceCommit.setInvoiceType("1");
        List<InvoiceCommitDto.InvoiceGoodsInfo> goodsInfoList = arInvoiceDetails.stream().map(InvoiceGoodsInfo::trans2InvoiceGoodsInfo).collect(Collectors.toList());
        invoiceCommit.setInvoiceDetail(goodsInfoList);
        return invoiceCommit;
    }

    public ArInvoicePreReceiveDto() {
    }

    public List<InvoiceGoodsInfo> getArInvoiceDetails() {
        return this.arInvoiceDetails;
    }

    public String getBillNumber() {
        return this.billNumber;
    }

    public String getBuyerAddrtel() {
        return this.buyerAddrtel;
    }

    public String getBuyerBankno() {
        return this.buyerBankno;
    }

    public String getBuyerEmail() {
        return this.buyerEmail;
    }

    public String getBuyerName() {
        return this.buyerName;
    }

    public String getBuyerPhone() {
        return this.buyerPhone;
    }

    public String getBuyerTaxno() {
        return this.buyerTaxno;
    }

    public String getInvoiceRemark() {
        return this.invoiceRemark;
    }

    public String getInvoiceSpecial() {
        return this.invoiceSpecial;
    }

    public String getInvoiceType() {
        return this.invoiceType;
    }

    public String getMaker() {
        return this.maker;
    }

    public String getPayee() {
        return this.payee;
    }

    public String getReviewer() {
        return this.reviewer;
    }

    public String getSellerName() {
        return this.sellerName;
    }

    public String getSellerTaxno() {
        return this.sellerTaxno;
    }

    public String getTaxNo() {
        return this.taxNo;
    }

    public String getAppid() {
        return this.appid;
    }

    public String getTaxdiscCode() {
        return this.taxdiscCode;
    }

    public String getXhdwdh() {
        return this.xhdwdh;
    }

    public String getXhdwdz() {
        return this.xhdwdz;
    }

    public String getXhdwyh() {
        return this.xhdwyh;
    }

    public String getXhdwzh() {
        return this.xhdwzh;
    }

    public Integer getInvoicingTo() {
        return this.invoicingTo;
    }

    public Integer getIsCheck() {
        return this.isCheck;
    }

    public Long getInvoiceRecordId() {
        return this.invoiceRecordId;
    }

    public void setArInvoiceDetails(final List<InvoiceGoodsInfo> arInvoiceDetails) {
        this.arInvoiceDetails = arInvoiceDetails;
    }

    public void setBillNumber(final String billNumber) {
        this.billNumber = billNumber;
    }

    public void setBuyerAddrtel(final String buyerAddrtel) {
        this.buyerAddrtel = buyerAddrtel;
    }

    public void setBuyerBankno(final String buyerBankno) {
        this.buyerBankno = buyerBankno;
    }

    public void setBuyerEmail(final String buyerEmail) {
        this.buyerEmail = buyerEmail;
    }

    public void setBuyerName(final String buyerName) {
        this.buyerName = buyerName;
    }

    public void setBuyerPhone(final String buyerPhone) {
        this.buyerPhone = buyerPhone;
    }

    public void setBuyerTaxno(final String buyerTaxno) {
        this.buyerTaxno = buyerTaxno;
    }

    public void setInvoiceRemark(final String invoiceRemark) {
        this.invoiceRemark = invoiceRemark;
    }

    public void setInvoiceSpecial(final String invoiceSpecial) {
        this.invoiceSpecial = invoiceSpecial;
    }

    public void setInvoiceType(final String invoiceType) {
        this.invoiceType = invoiceType;
    }

    public void setMaker(final String maker) {
        this.maker = maker;
    }

    public void setPayee(final String payee) {
        this.payee = payee;
    }

    public void setReviewer(final String reviewer) {
        this.reviewer = reviewer;
    }

    public void setSellerName(final String sellerName) {
        this.sellerName = sellerName;
    }

    public void setSellerTaxno(final String sellerTaxno) {
        this.sellerTaxno = sellerTaxno;
    }

    public void setTaxNo(final String taxNo) {
        this.taxNo = taxNo;
    }

    public void setAppid(final String appid) {
        this.appid = appid;
    }

    public void setTaxdiscCode(final String taxdiscCode) {
        this.taxdiscCode = taxdiscCode;
    }

    public void setXhdwdh(final String xhdwdh) {
        this.xhdwdh = xhdwdh;
    }

    public void setXhdwdz(final String xhdwdz) {
        this.xhdwdz = xhdwdz;
    }

    public void setXhdwyh(final String xhdwyh) {
        this.xhdwyh = xhdwyh;
    }

    public void setXhdwzh(final String xhdwzh) {
        this.xhdwzh = xhdwzh;
    }

    public void setInvoicingTo(final Integer invoicingTo) {
        this.invoicingTo = invoicingTo;
    }

    public void setIsCheck(final Integer isCheck) {
        this.isCheck = isCheck;
    }

    public void setInvoiceRecordId(final Long invoiceRecordId) {
        this.invoiceRecordId = invoiceRecordId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ArInvoicePreReceiveDto)) return false;
        final ArInvoicePreReceiveDto other = (ArInvoicePreReceiveDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$invoicingTo = this.getInvoicingTo();
        final Object other$invoicingTo = other.getInvoicingTo();
        if (this$invoicingTo == null ? other$invoicingTo != null : !this$invoicingTo.equals(other$invoicingTo)) return false;
        final Object this$isCheck = this.getIsCheck();
        final Object other$isCheck = other.getIsCheck();
        if (this$isCheck == null ? other$isCheck != null : !this$isCheck.equals(other$isCheck)) return false;
        final Object this$invoiceRecordId = this.getInvoiceRecordId();
        final Object other$invoiceRecordId = other.getInvoiceRecordId();
        if (this$invoiceRecordId == null ? other$invoiceRecordId != null : !this$invoiceRecordId.equals(other$invoiceRecordId)) return false;
        final Object this$arInvoiceDetails = this.getArInvoiceDetails();
        final Object other$arInvoiceDetails = other.getArInvoiceDetails();
        if (this$arInvoiceDetails == null ? other$arInvoiceDetails != null : !this$arInvoiceDetails.equals(other$arInvoiceDetails)) return false;
        final Object this$billNumber = this.getBillNumber();
        final Object other$billNumber = other.getBillNumber();
        if (this$billNumber == null ? other$billNumber != null : !this$billNumber.equals(other$billNumber)) return false;
        final Object this$buyerAddrtel = this.getBuyerAddrtel();
        final Object other$buyerAddrtel = other.getBuyerAddrtel();
        if (this$buyerAddrtel == null ? other$buyerAddrtel != null : !this$buyerAddrtel.equals(other$buyerAddrtel)) return false;
        final Object this$buyerBankno = this.getBuyerBankno();
        final Object other$buyerBankno = other.getBuyerBankno();
        if (this$buyerBankno == null ? other$buyerBankno != null : !this$buyerBankno.equals(other$buyerBankno)) return false;
        final Object this$buyerEmail = this.getBuyerEmail();
        final Object other$buyerEmail = other.getBuyerEmail();
        if (this$buyerEmail == null ? other$buyerEmail != null : !this$buyerEmail.equals(other$buyerEmail)) return false;
        final Object this$buyerName = this.getBuyerName();
        final Object other$buyerName = other.getBuyerName();
        if (this$buyerName == null ? other$buyerName != null : !this$buyerName.equals(other$buyerName)) return false;
        final Object this$buyerPhone = this.getBuyerPhone();
        final Object other$buyerPhone = other.getBuyerPhone();
        if (this$buyerPhone == null ? other$buyerPhone != null : !this$buyerPhone.equals(other$buyerPhone)) return false;
        final Object this$buyerTaxno = this.getBuyerTaxno();
        final Object other$buyerTaxno = other.getBuyerTaxno();
        if (this$buyerTaxno == null ? other$buyerTaxno != null : !this$buyerTaxno.equals(other$buyerTaxno)) return false;
        final Object this$invoiceRemark = this.getInvoiceRemark();
        final Object other$invoiceRemark = other.getInvoiceRemark();
        if (this$invoiceRemark == null ? other$invoiceRemark != null : !this$invoiceRemark.equals(other$invoiceRemark)) return false;
        final Object this$invoiceSpecial = this.getInvoiceSpecial();
        final Object other$invoiceSpecial = other.getInvoiceSpecial();
        if (this$invoiceSpecial == null ? other$invoiceSpecial != null : !this$invoiceSpecial.equals(other$invoiceSpecial)) return false;
        final Object this$invoiceType = this.getInvoiceType();
        final Object other$invoiceType = other.getInvoiceType();
        if (this$invoiceType == null ? other$invoiceType != null : !this$invoiceType.equals(other$invoiceType)) return false;
        final Object this$maker = this.getMaker();
        final Object other$maker = other.getMaker();
        if (this$maker == null ? other$maker != null : !this$maker.equals(other$maker)) return false;
        final Object this$payee = this.getPayee();
        final Object other$payee = other.getPayee();
        if (this$payee == null ? other$payee != null : !this$payee.equals(other$payee)) return false;
        final Object this$reviewer = this.getReviewer();
        final Object other$reviewer = other.getReviewer();
        if (this$reviewer == null ? other$reviewer != null : !this$reviewer.equals(other$reviewer)) return false;
        final Object this$sellerName = this.getSellerName();
        final Object other$sellerName = other.getSellerName();
        if (this$sellerName == null ? other$sellerName != null : !this$sellerName.equals(other$sellerName)) return false;
        final Object this$sellerTaxno = this.getSellerTaxno();
        final Object other$sellerTaxno = other.getSellerTaxno();
        if (this$sellerTaxno == null ? other$sellerTaxno != null : !this$sellerTaxno.equals(other$sellerTaxno)) return false;
        final Object this$taxNo = this.getTaxNo();
        final Object other$taxNo = other.getTaxNo();
        if (this$taxNo == null ? other$taxNo != null : !this$taxNo.equals(other$taxNo)) return false;
        final Object this$appid = this.getAppid();
        final Object other$appid = other.getAppid();
        if (this$appid == null ? other$appid != null : !this$appid.equals(other$appid)) return false;
        final Object this$taxdiscCode = this.getTaxdiscCode();
        final Object other$taxdiscCode = other.getTaxdiscCode();
        if (this$taxdiscCode == null ? other$taxdiscCode != null : !this$taxdiscCode.equals(other$taxdiscCode)) return false;
        final Object this$xhdwdh = this.getXhdwdh();
        final Object other$xhdwdh = other.getXhdwdh();
        if (this$xhdwdh == null ? other$xhdwdh != null : !this$xhdwdh.equals(other$xhdwdh)) return false;
        final Object this$xhdwdz = this.getXhdwdz();
        final Object other$xhdwdz = other.getXhdwdz();
        if (this$xhdwdz == null ? other$xhdwdz != null : !this$xhdwdz.equals(other$xhdwdz)) return false;
        final Object this$xhdwyh = this.getXhdwyh();
        final Object other$xhdwyh = other.getXhdwyh();
        if (this$xhdwyh == null ? other$xhdwyh != null : !this$xhdwyh.equals(other$xhdwyh)) return false;
        final Object this$xhdwzh = this.getXhdwzh();
        final Object other$xhdwzh = other.getXhdwzh();
        if (this$xhdwzh == null ? other$xhdwzh != null : !this$xhdwzh.equals(other$xhdwzh)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ArInvoicePreReceiveDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $invoicingTo = this.getInvoicingTo();
        result = result * PRIME + ($invoicingTo == null ? 43 : $invoicingTo.hashCode());
        final Object $isCheck = this.getIsCheck();
        result = result * PRIME + ($isCheck == null ? 43 : $isCheck.hashCode());
        final Object $invoiceRecordId = this.getInvoiceRecordId();
        result = result * PRIME + ($invoiceRecordId == null ? 43 : $invoiceRecordId.hashCode());
        final Object $arInvoiceDetails = this.getArInvoiceDetails();
        result = result * PRIME + ($arInvoiceDetails == null ? 43 : $arInvoiceDetails.hashCode());
        final Object $billNumber = this.getBillNumber();
        result = result * PRIME + ($billNumber == null ? 43 : $billNumber.hashCode());
        final Object $buyerAddrtel = this.getBuyerAddrtel();
        result = result * PRIME + ($buyerAddrtel == null ? 43 : $buyerAddrtel.hashCode());
        final Object $buyerBankno = this.getBuyerBankno();
        result = result * PRIME + ($buyerBankno == null ? 43 : $buyerBankno.hashCode());
        final Object $buyerEmail = this.getBuyerEmail();
        result = result * PRIME + ($buyerEmail == null ? 43 : $buyerEmail.hashCode());
        final Object $buyerName = this.getBuyerName();
        result = result * PRIME + ($buyerName == null ? 43 : $buyerName.hashCode());
        final Object $buyerPhone = this.getBuyerPhone();
        result = result * PRIME + ($buyerPhone == null ? 43 : $buyerPhone.hashCode());
        final Object $buyerTaxno = this.getBuyerTaxno();
        result = result * PRIME + ($buyerTaxno == null ? 43 : $buyerTaxno.hashCode());
        final Object $invoiceRemark = this.getInvoiceRemark();
        result = result * PRIME + ($invoiceRemark == null ? 43 : $invoiceRemark.hashCode());
        final Object $invoiceSpecial = this.getInvoiceSpecial();
        result = result * PRIME + ($invoiceSpecial == null ? 43 : $invoiceSpecial.hashCode());
        final Object $invoiceType = this.getInvoiceType();
        result = result * PRIME + ($invoiceType == null ? 43 : $invoiceType.hashCode());
        final Object $maker = this.getMaker();
        result = result * PRIME + ($maker == null ? 43 : $maker.hashCode());
        final Object $payee = this.getPayee();
        result = result * PRIME + ($payee == null ? 43 : $payee.hashCode());
        final Object $reviewer = this.getReviewer();
        result = result * PRIME + ($reviewer == null ? 43 : $reviewer.hashCode());
        final Object $sellerName = this.getSellerName();
        result = result * PRIME + ($sellerName == null ? 43 : $sellerName.hashCode());
        final Object $sellerTaxno = this.getSellerTaxno();
        result = result * PRIME + ($sellerTaxno == null ? 43 : $sellerTaxno.hashCode());
        final Object $taxNo = this.getTaxNo();
        result = result * PRIME + ($taxNo == null ? 43 : $taxNo.hashCode());
        final Object $appid = this.getAppid();
        result = result * PRIME + ($appid == null ? 43 : $appid.hashCode());
        final Object $taxdiscCode = this.getTaxdiscCode();
        result = result * PRIME + ($taxdiscCode == null ? 43 : $taxdiscCode.hashCode());
        final Object $xhdwdh = this.getXhdwdh();
        result = result * PRIME + ($xhdwdh == null ? 43 : $xhdwdh.hashCode());
        final Object $xhdwdz = this.getXhdwdz();
        result = result * PRIME + ($xhdwdz == null ? 43 : $xhdwdz.hashCode());
        final Object $xhdwyh = this.getXhdwyh();
        result = result * PRIME + ($xhdwyh == null ? 43 : $xhdwyh.hashCode());
        final Object $xhdwzh = this.getXhdwzh();
        result = result * PRIME + ($xhdwzh == null ? 43 : $xhdwzh.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ArInvoicePreReceiveDto(arInvoiceDetails=" + this.getArInvoiceDetails() + ", billNumber=" + this.getBillNumber() + ", buyerAddrtel=" + this.getBuyerAddrtel() + ", buyerBankno=" + this.getBuyerBankno() + ", buyerEmail=" + this.getBuyerEmail() + ", buyerName=" + this.getBuyerName() + ", buyerPhone=" + this.getBuyerPhone() + ", buyerTaxno=" + this.getBuyerTaxno() + ", invoiceRemark=" + this.getInvoiceRemark() + ", invoiceSpecial=" + this.getInvoiceSpecial() + ", invoiceType=" + this.getInvoiceType() + ", maker=" + this.getMaker() + ", payee=" + this.getPayee() + ", reviewer=" + this.getReviewer() + ", sellerName=" + this.getSellerName() + ", sellerTaxno=" + this.getSellerTaxno() + ", taxNo=" + this.getTaxNo() + ", appid=" + this.getAppid() + ", taxdiscCode=" + this.getTaxdiscCode() + ", xhdwdh=" + this.getXhdwdh() + ", xhdwdz=" + this.getXhdwdz() + ", xhdwyh=" + this.getXhdwyh() + ", xhdwzh=" + this.getXhdwzh() + ", invoicingTo=" + this.getInvoicingTo() + ", isCheck=" + this.getIsCheck() + ", invoiceRecordId=" + this.getInvoiceRecordId() + ")";
    }
}
