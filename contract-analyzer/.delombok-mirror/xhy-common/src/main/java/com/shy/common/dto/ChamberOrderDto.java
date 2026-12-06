package com.shy.common.dto;

import com.shy.common.annotation.RequestUser;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.web.bind.annotation.RequestParam;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author lxl
 * @Description
 * @createTime 2025年11月13日 11:53:00
 */
public class ChamberOrderDto {
    @NotNull(message = "shId can\'t be null")
    private Integer shId;
    @NotEmpty(message = "goodsId can\'t be null")
    private List<Integer> goodsId;
    private Long activityId;
    private String note;
    private boolean needInvoice;
    @Schema(description = "发票抬头")
    private String invoiceHeader;
    @Schema(description = "税号")
    private String taxNumber;
    @Schema(description = "邮箱地址")
    private String mailAddress;
    @Schema(description = "开票备注")
    private String invoiceRemark;
    @Schema(description = "购买类型 1-新购 2-续费")
    private Integer purchaseType;

    public ChamberOrderDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public List<Integer> getGoodsId() {
        return this.goodsId;
    }

    public Long getActivityId() {
        return this.activityId;
    }

    public String getNote() {
        return this.note;
    }

    public boolean isNeedInvoice() {
        return this.needInvoice;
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

    public String getInvoiceRemark() {
        return this.invoiceRemark;
    }

    public Integer getPurchaseType() {
        return this.purchaseType;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setGoodsId(final List<Integer> goodsId) {
        this.goodsId = goodsId;
    }

    public void setActivityId(final Long activityId) {
        this.activityId = activityId;
    }

    public void setNote(final String note) {
        this.note = note;
    }

    public void setNeedInvoice(final boolean needInvoice) {
        this.needInvoice = needInvoice;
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

    public void setInvoiceRemark(final String invoiceRemark) {
        this.invoiceRemark = invoiceRemark;
    }

    public void setPurchaseType(final Integer purchaseType) {
        this.purchaseType = purchaseType;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ChamberOrderDto)) return false;
        final ChamberOrderDto other = (ChamberOrderDto) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.isNeedInvoice() != other.isNeedInvoice()) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$activityId = this.getActivityId();
        final Object other$activityId = other.getActivityId();
        if (this$activityId == null ? other$activityId != null : !this$activityId.equals(other$activityId)) return false;
        final Object this$purchaseType = this.getPurchaseType();
        final Object other$purchaseType = other.getPurchaseType();
        if (this$purchaseType == null ? other$purchaseType != null : !this$purchaseType.equals(other$purchaseType)) return false;
        final Object this$goodsId = this.getGoodsId();
        final Object other$goodsId = other.getGoodsId();
        if (this$goodsId == null ? other$goodsId != null : !this$goodsId.equals(other$goodsId)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$invoiceHeader = this.getInvoiceHeader();
        final Object other$invoiceHeader = other.getInvoiceHeader();
        if (this$invoiceHeader == null ? other$invoiceHeader != null : !this$invoiceHeader.equals(other$invoiceHeader)) return false;
        final Object this$taxNumber = this.getTaxNumber();
        final Object other$taxNumber = other.getTaxNumber();
        if (this$taxNumber == null ? other$taxNumber != null : !this$taxNumber.equals(other$taxNumber)) return false;
        final Object this$mailAddress = this.getMailAddress();
        final Object other$mailAddress = other.getMailAddress();
        if (this$mailAddress == null ? other$mailAddress != null : !this$mailAddress.equals(other$mailAddress)) return false;
        final Object this$invoiceRemark = this.getInvoiceRemark();
        final Object other$invoiceRemark = other.getInvoiceRemark();
        if (this$invoiceRemark == null ? other$invoiceRemark != null : !this$invoiceRemark.equals(other$invoiceRemark)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ChamberOrderDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + (this.isNeedInvoice() ? 79 : 97);
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $activityId = this.getActivityId();
        result = result * PRIME + ($activityId == null ? 43 : $activityId.hashCode());
        final Object $purchaseType = this.getPurchaseType();
        result = result * PRIME + ($purchaseType == null ? 43 : $purchaseType.hashCode());
        final Object $goodsId = this.getGoodsId();
        result = result * PRIME + ($goodsId == null ? 43 : $goodsId.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $invoiceHeader = this.getInvoiceHeader();
        result = result * PRIME + ($invoiceHeader == null ? 43 : $invoiceHeader.hashCode());
        final Object $taxNumber = this.getTaxNumber();
        result = result * PRIME + ($taxNumber == null ? 43 : $taxNumber.hashCode());
        final Object $mailAddress = this.getMailAddress();
        result = result * PRIME + ($mailAddress == null ? 43 : $mailAddress.hashCode());
        final Object $invoiceRemark = this.getInvoiceRemark();
        result = result * PRIME + ($invoiceRemark == null ? 43 : $invoiceRemark.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ChamberOrderDto(shId=" + this.getShId() + ", goodsId=" + this.getGoodsId() + ", activityId=" + this.getActivityId() + ", note=" + this.getNote() + ", needInvoice=" + this.isNeedInvoice() + ", invoiceHeader=" + this.getInvoiceHeader() + ", taxNumber=" + this.getTaxNumber() + ", mailAddress=" + this.getMailAddress() + ", invoiceRemark=" + this.getInvoiceRemark() + ", purchaseType=" + this.getPurchaseType() + ")";
    }
}
