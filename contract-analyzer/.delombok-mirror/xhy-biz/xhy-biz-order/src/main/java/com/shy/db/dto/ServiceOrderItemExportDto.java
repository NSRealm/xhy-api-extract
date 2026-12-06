package com.shy.db.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 服务订单按购买项导出 DTO
 * 一条订单多个购买项时，每个购买项导出为一行
 *
 * @author system
 */
public class ServiceOrderItemExportDto implements Serializable {
    @ExcelProperty("创建时间")
    private Date createTime;
    @ExcelProperty("协会名称")
    private String chamberName;
    /**
     * 协会 zp_chamber.sale_id 对应销售（xhy_user）名称
     */
    @ExcelProperty("分配销售")
    private String assignedSaleName;
    @ExcelProperty("购买类型")
    private String purchaseTypeText;
    @ExcelProperty("支付单号")
    private String payNo;
    @ExcelProperty("购买项目")
    private String goodsName;
    @ExcelProperty("数量")
    private BigDecimal buyNum;
    /**
     * 数量与单位成对导出，月单不能显示兼容年数。
     */
    @ExcelProperty("单位")
    private String buyUnit;
    @ExcelProperty("单价(元)")
    private BigDecimal goodsPrice;
    @ExcelProperty("金额(元)")
    private BigDecimal totalFee;
    @ExcelProperty("提交人")
    private String optUser;
    @ExcelProperty("开票主体")
    private String invoiceCompanyText;
    @ExcelProperty("开票类型")
    private String specialTicketText;
    @ExcelProperty("支付状态")
    private String payStatusText;
    /**
     * 财务填报支付时间 yyyy-MM-dd，未填报为空
     */
    @ExcelProperty("支付时间")
    private String payTimeManualText;
    /**
     * 财务填报收款方文案，未填报为 "-"
     */
    @ExcelProperty("收款方")
    private String payeeText;
    @ExcelProperty("发票状态")
    private String invoiceStatusText;
    @ExcelProperty("备注")
    private String note;
    private static final long serialVersionUID = 1L;

    public ServiceOrderItemExportDto() {
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public String getChamberName() {
        return this.chamberName;
    }

    /**
     * 协会 zp_chamber.sale_id 对应销售（xhy_user）名称
     */
    public String getAssignedSaleName() {
        return this.assignedSaleName;
    }

    public String getPurchaseTypeText() {
        return this.purchaseTypeText;
    }

    public String getPayNo() {
        return this.payNo;
    }

    public String getGoodsName() {
        return this.goodsName;
    }

    public BigDecimal getBuyNum() {
        return this.buyNum;
    }

    /**
     * 数量与单位成对导出，月单不能显示兼容年数。
     */
    public String getBuyUnit() {
        return this.buyUnit;
    }

    public BigDecimal getGoodsPrice() {
        return this.goodsPrice;
    }

    public BigDecimal getTotalFee() {
        return this.totalFee;
    }

    public String getOptUser() {
        return this.optUser;
    }

    public String getInvoiceCompanyText() {
        return this.invoiceCompanyText;
    }

    public String getSpecialTicketText() {
        return this.specialTicketText;
    }

    public String getPayStatusText() {
        return this.payStatusText;
    }

    /**
     * 财务填报支付时间 yyyy-MM-dd，未填报为空
     */
    public String getPayTimeManualText() {
        return this.payTimeManualText;
    }

    /**
     * 财务填报收款方文案，未填报为 "-"
     */
    public String getPayeeText() {
        return this.payeeText;
    }

    public String getInvoiceStatusText() {
        return this.invoiceStatusText;
    }

    public String getNote() {
        return this.note;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setChamberName(final String chamberName) {
        this.chamberName = chamberName;
    }

    /**
     * 协会 zp_chamber.sale_id 对应销售（xhy_user）名称
     */
    public void setAssignedSaleName(final String assignedSaleName) {
        this.assignedSaleName = assignedSaleName;
    }

    public void setPurchaseTypeText(final String purchaseTypeText) {
        this.purchaseTypeText = purchaseTypeText;
    }

    public void setPayNo(final String payNo) {
        this.payNo = payNo;
    }

    public void setGoodsName(final String goodsName) {
        this.goodsName = goodsName;
    }

    public void setBuyNum(final BigDecimal buyNum) {
        this.buyNum = buyNum;
    }

    /**
     * 数量与单位成对导出，月单不能显示兼容年数。
     */
    public void setBuyUnit(final String buyUnit) {
        this.buyUnit = buyUnit;
    }

    public void setGoodsPrice(final BigDecimal goodsPrice) {
        this.goodsPrice = goodsPrice;
    }

    public void setTotalFee(final BigDecimal totalFee) {
        this.totalFee = totalFee;
    }

    public void setOptUser(final String optUser) {
        this.optUser = optUser;
    }

    public void setInvoiceCompanyText(final String invoiceCompanyText) {
        this.invoiceCompanyText = invoiceCompanyText;
    }

    public void setSpecialTicketText(final String specialTicketText) {
        this.specialTicketText = specialTicketText;
    }

    public void setPayStatusText(final String payStatusText) {
        this.payStatusText = payStatusText;
    }

    /**
     * 财务填报支付时间 yyyy-MM-dd，未填报为空
     */
    public void setPayTimeManualText(final String payTimeManualText) {
        this.payTimeManualText = payTimeManualText;
    }

    /**
     * 财务填报收款方文案，未填报为 "-"
     */
    public void setPayeeText(final String payeeText) {
        this.payeeText = payeeText;
    }

    public void setInvoiceStatusText(final String invoiceStatusText) {
        this.invoiceStatusText = invoiceStatusText;
    }

    public void setNote(final String note) {
        this.note = note;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ServiceOrderItemExportDto)) return false;
        final ServiceOrderItemExportDto other = (ServiceOrderItemExportDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$chamberName = this.getChamberName();
        final Object other$chamberName = other.getChamberName();
        if (this$chamberName == null ? other$chamberName != null : !this$chamberName.equals(other$chamberName)) return false;
        final Object this$assignedSaleName = this.getAssignedSaleName();
        final Object other$assignedSaleName = other.getAssignedSaleName();
        if (this$assignedSaleName == null ? other$assignedSaleName != null : !this$assignedSaleName.equals(other$assignedSaleName)) return false;
        final Object this$purchaseTypeText = this.getPurchaseTypeText();
        final Object other$purchaseTypeText = other.getPurchaseTypeText();
        if (this$purchaseTypeText == null ? other$purchaseTypeText != null : !this$purchaseTypeText.equals(other$purchaseTypeText)) return false;
        final Object this$payNo = this.getPayNo();
        final Object other$payNo = other.getPayNo();
        if (this$payNo == null ? other$payNo != null : !this$payNo.equals(other$payNo)) return false;
        final Object this$goodsName = this.getGoodsName();
        final Object other$goodsName = other.getGoodsName();
        if (this$goodsName == null ? other$goodsName != null : !this$goodsName.equals(other$goodsName)) return false;
        final Object this$buyNum = this.getBuyNum();
        final Object other$buyNum = other.getBuyNum();
        if (this$buyNum == null ? other$buyNum != null : !this$buyNum.equals(other$buyNum)) return false;
        final Object this$buyUnit = this.getBuyUnit();
        final Object other$buyUnit = other.getBuyUnit();
        if (this$buyUnit == null ? other$buyUnit != null : !this$buyUnit.equals(other$buyUnit)) return false;
        final Object this$goodsPrice = this.getGoodsPrice();
        final Object other$goodsPrice = other.getGoodsPrice();
        if (this$goodsPrice == null ? other$goodsPrice != null : !this$goodsPrice.equals(other$goodsPrice)) return false;
        final Object this$totalFee = this.getTotalFee();
        final Object other$totalFee = other.getTotalFee();
        if (this$totalFee == null ? other$totalFee != null : !this$totalFee.equals(other$totalFee)) return false;
        final Object this$optUser = this.getOptUser();
        final Object other$optUser = other.getOptUser();
        if (this$optUser == null ? other$optUser != null : !this$optUser.equals(other$optUser)) return false;
        final Object this$invoiceCompanyText = this.getInvoiceCompanyText();
        final Object other$invoiceCompanyText = other.getInvoiceCompanyText();
        if (this$invoiceCompanyText == null ? other$invoiceCompanyText != null : !this$invoiceCompanyText.equals(other$invoiceCompanyText)) return false;
        final Object this$specialTicketText = this.getSpecialTicketText();
        final Object other$specialTicketText = other.getSpecialTicketText();
        if (this$specialTicketText == null ? other$specialTicketText != null : !this$specialTicketText.equals(other$specialTicketText)) return false;
        final Object this$payStatusText = this.getPayStatusText();
        final Object other$payStatusText = other.getPayStatusText();
        if (this$payStatusText == null ? other$payStatusText != null : !this$payStatusText.equals(other$payStatusText)) return false;
        final Object this$payTimeManualText = this.getPayTimeManualText();
        final Object other$payTimeManualText = other.getPayTimeManualText();
        if (this$payTimeManualText == null ? other$payTimeManualText != null : !this$payTimeManualText.equals(other$payTimeManualText)) return false;
        final Object this$payeeText = this.getPayeeText();
        final Object other$payeeText = other.getPayeeText();
        if (this$payeeText == null ? other$payeeText != null : !this$payeeText.equals(other$payeeText)) return false;
        final Object this$invoiceStatusText = this.getInvoiceStatusText();
        final Object other$invoiceStatusText = other.getInvoiceStatusText();
        if (this$invoiceStatusText == null ? other$invoiceStatusText != null : !this$invoiceStatusText.equals(other$invoiceStatusText)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ServiceOrderItemExportDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $chamberName = this.getChamberName();
        result = result * PRIME + ($chamberName == null ? 43 : $chamberName.hashCode());
        final Object $assignedSaleName = this.getAssignedSaleName();
        result = result * PRIME + ($assignedSaleName == null ? 43 : $assignedSaleName.hashCode());
        final Object $purchaseTypeText = this.getPurchaseTypeText();
        result = result * PRIME + ($purchaseTypeText == null ? 43 : $purchaseTypeText.hashCode());
        final Object $payNo = this.getPayNo();
        result = result * PRIME + ($payNo == null ? 43 : $payNo.hashCode());
        final Object $goodsName = this.getGoodsName();
        result = result * PRIME + ($goodsName == null ? 43 : $goodsName.hashCode());
        final Object $buyNum = this.getBuyNum();
        result = result * PRIME + ($buyNum == null ? 43 : $buyNum.hashCode());
        final Object $buyUnit = this.getBuyUnit();
        result = result * PRIME + ($buyUnit == null ? 43 : $buyUnit.hashCode());
        final Object $goodsPrice = this.getGoodsPrice();
        result = result * PRIME + ($goodsPrice == null ? 43 : $goodsPrice.hashCode());
        final Object $totalFee = this.getTotalFee();
        result = result * PRIME + ($totalFee == null ? 43 : $totalFee.hashCode());
        final Object $optUser = this.getOptUser();
        result = result * PRIME + ($optUser == null ? 43 : $optUser.hashCode());
        final Object $invoiceCompanyText = this.getInvoiceCompanyText();
        result = result * PRIME + ($invoiceCompanyText == null ? 43 : $invoiceCompanyText.hashCode());
        final Object $specialTicketText = this.getSpecialTicketText();
        result = result * PRIME + ($specialTicketText == null ? 43 : $specialTicketText.hashCode());
        final Object $payStatusText = this.getPayStatusText();
        result = result * PRIME + ($payStatusText == null ? 43 : $payStatusText.hashCode());
        final Object $payTimeManualText = this.getPayTimeManualText();
        result = result * PRIME + ($payTimeManualText == null ? 43 : $payTimeManualText.hashCode());
        final Object $payeeText = this.getPayeeText();
        result = result * PRIME + ($payeeText == null ? 43 : $payeeText.hashCode());
        final Object $invoiceStatusText = this.getInvoiceStatusText();
        result = result * PRIME + ($invoiceStatusText == null ? 43 : $invoiceStatusText.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ServiceOrderItemExportDto(createTime=" + this.getCreateTime() + ", chamberName=" + this.getChamberName() + ", assignedSaleName=" + this.getAssignedSaleName() + ", purchaseTypeText=" + this.getPurchaseTypeText() + ", payNo=" + this.getPayNo() + ", goodsName=" + this.getGoodsName() + ", buyNum=" + this.getBuyNum() + ", buyUnit=" + this.getBuyUnit() + ", goodsPrice=" + this.getGoodsPrice() + ", totalFee=" + this.getTotalFee() + ", optUser=" + this.getOptUser() + ", invoiceCompanyText=" + this.getInvoiceCompanyText() + ", specialTicketText=" + this.getSpecialTicketText() + ", payStatusText=" + this.getPayStatusText() + ", payTimeManualText=" + this.getPayTimeManualText() + ", payeeText=" + this.getPayeeText() + ", invoiceStatusText=" + this.getInvoiceStatusText() + ", note=" + this.getNote() + ")";
    }
}
