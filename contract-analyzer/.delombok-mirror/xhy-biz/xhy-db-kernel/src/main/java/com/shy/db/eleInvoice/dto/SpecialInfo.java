package com.shy.db.eleInvoice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * @author lxl
 * @Description 自动开票不同平台特殊配置信息
 * @createTime 2024年10月22日 10:55:00
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class SpecialInfo {
    private String deviceId;
    /**
     * 税收优惠策略
     * 优惠政策标识 (0-否 ; 1-是)
     */
    private String preferPolicySign;
    /**
     * 税收优惠策略
     */
    private String preferPolicyName;
    /**
     * 开户银行
     */
    private String sellerBank;
    /**
     * 银行账户
     */
    private String sellerBankNo;
    /**
     * 销方地址
     */
    private String sellerAddr;
    /**
     * 销方电话
     */
    private String sellerPhone;
    /**
     * 开票人（数电电票时若有值，会显示在生
     * 成的PDF/OFD备注栏中）
     */
    private String maker;
    /**
     * 复核人（数电电票时若有值，会显示在生
     * 成的PDF/OFD备注栏中）
     */
    private String reviewer;
    /**
     * 收款人（数电电票时若有值，会显示在生
     * 成的PDF/OFD备注栏中）
     */
    private String payee;
    /**
     * 税收编码
     */
    private String taxCode;
    /**
     * 税收编码名称
     */
    private String taxCodeName;
    /**
     * 税率，注：1、纸票清单红票存在为null的
     * 情况；2、二手车发票税率为null或者0
     */
    private BigDecimal taxRate;
    /**
     * 开票固定备注
     */
    private String fixedNotes;
    /**
     * 开票项目单位
     */
    private String goodsUnit;
    /**
     * 动态备注字段
     */
    private List<String> noteFields;

    public String getSellerBank() {
        return sellerBank == null ? "" : sellerBank;
    }

    public String getSellerBankNo() {
        return sellerBankNo == null ? "" : sellerBankNo;
    }

    public String getPreferPolicySign() {
        return preferPolicySign == null ? "0" : preferPolicySign;
    }

    public String getPreferPolicyName() {
        return preferPolicyName == null ? "" : preferPolicyName;
    }

    public String getSellerAddr() {
        return sellerAddr == null ? "" : sellerAddr;
    }

    public String getSellerPhone() {
        return sellerPhone == null ? "" : sellerPhone;
    }

    public String getMaker() {
        return maker == null ? "" : maker;
    }

    public String getReviewer() {
        return reviewer == null ? "" : reviewer;
    }

    public String getPayee() {
        return payee == null ? "" : payee;
    }

    public AppIdVo clerk(List<AppIdVo> clerk) {
        if (clerk == null || clerk.isEmpty()) {
            return null;
        }
        AppIdVo appIdVo = clerk.stream().filter(e -> Objects.equals(e.getJAppId(), deviceId)).findAny().orElse(null);
        if (appIdVo == null) {
            return clerk.get(0);
        }
        return appIdVo;
    }

    public SpecialInfo() {
    }

    public String getDeviceId() {
        return this.deviceId;
    }

    /**
     * 税收编码
     */
    public String getTaxCode() {
        return this.taxCode;
    }

    /**
     * 税收编码名称
     */
    public String getTaxCodeName() {
        return this.taxCodeName;
    }

    /**
     * 税率，注：1、纸票清单红票存在为null的
     * 情况；2、二手车发票税率为null或者0
     */
    public BigDecimal getTaxRate() {
        return this.taxRate;
    }

    /**
     * 开票固定备注
     */
    public String getFixedNotes() {
        return this.fixedNotes;
    }

    /**
     * 开票项目单位
     */
    public String getGoodsUnit() {
        return this.goodsUnit;
    }

    /**
     * 动态备注字段
     */
    public List<String> getNoteFields() {
        return this.noteFields;
    }

    public void setDeviceId(final String deviceId) {
        this.deviceId = deviceId;
    }

    /**
     * 税收优惠策略
     * 优惠政策标识 (0-否 ; 1-是)
     */
    public void setPreferPolicySign(final String preferPolicySign) {
        this.preferPolicySign = preferPolicySign;
    }

    /**
     * 税收优惠策略
     */
    public void setPreferPolicyName(final String preferPolicyName) {
        this.preferPolicyName = preferPolicyName;
    }

    /**
     * 开户银行
     */
    public void setSellerBank(final String sellerBank) {
        this.sellerBank = sellerBank;
    }

    /**
     * 银行账户
     */
    public void setSellerBankNo(final String sellerBankNo) {
        this.sellerBankNo = sellerBankNo;
    }

    /**
     * 销方地址
     */
    public void setSellerAddr(final String sellerAddr) {
        this.sellerAddr = sellerAddr;
    }

    /**
     * 销方电话
     */
    public void setSellerPhone(final String sellerPhone) {
        this.sellerPhone = sellerPhone;
    }

    /**
     * 开票人（数电电票时若有值，会显示在生
     * 成的PDF/OFD备注栏中）
     */
    public void setMaker(final String maker) {
        this.maker = maker;
    }

    /**
     * 复核人（数电电票时若有值，会显示在生
     * 成的PDF/OFD备注栏中）
     */
    public void setReviewer(final String reviewer) {
        this.reviewer = reviewer;
    }

    /**
     * 收款人（数电电票时若有值，会显示在生
     * 成的PDF/OFD备注栏中）
     */
    public void setPayee(final String payee) {
        this.payee = payee;
    }

    /**
     * 税收编码
     */
    public void setTaxCode(final String taxCode) {
        this.taxCode = taxCode;
    }

    /**
     * 税收编码名称
     */
    public void setTaxCodeName(final String taxCodeName) {
        this.taxCodeName = taxCodeName;
    }

    /**
     * 税率，注：1、纸票清单红票存在为null的
     * 情况；2、二手车发票税率为null或者0
     */
    public void setTaxRate(final BigDecimal taxRate) {
        this.taxRate = taxRate;
    }

    /**
     * 开票固定备注
     */
    public void setFixedNotes(final String fixedNotes) {
        this.fixedNotes = fixedNotes;
    }

    /**
     * 开票项目单位
     */
    public void setGoodsUnit(final String goodsUnit) {
        this.goodsUnit = goodsUnit;
    }

    /**
     * 动态备注字段
     */
    public void setNoteFields(final List<String> noteFields) {
        this.noteFields = noteFields;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SpecialInfo)) return false;
        final SpecialInfo other = (SpecialInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$deviceId = this.getDeviceId();
        final Object other$deviceId = other.getDeviceId();
        if (this$deviceId == null ? other$deviceId != null : !this$deviceId.equals(other$deviceId)) return false;
        final Object this$preferPolicySign = this.getPreferPolicySign();
        final Object other$preferPolicySign = other.getPreferPolicySign();
        if (this$preferPolicySign == null ? other$preferPolicySign != null : !this$preferPolicySign.equals(other$preferPolicySign)) return false;
        final Object this$preferPolicyName = this.getPreferPolicyName();
        final Object other$preferPolicyName = other.getPreferPolicyName();
        if (this$preferPolicyName == null ? other$preferPolicyName != null : !this$preferPolicyName.equals(other$preferPolicyName)) return false;
        final Object this$sellerBank = this.getSellerBank();
        final Object other$sellerBank = other.getSellerBank();
        if (this$sellerBank == null ? other$sellerBank != null : !this$sellerBank.equals(other$sellerBank)) return false;
        final Object this$sellerBankNo = this.getSellerBankNo();
        final Object other$sellerBankNo = other.getSellerBankNo();
        if (this$sellerBankNo == null ? other$sellerBankNo != null : !this$sellerBankNo.equals(other$sellerBankNo)) return false;
        final Object this$sellerAddr = this.getSellerAddr();
        final Object other$sellerAddr = other.getSellerAddr();
        if (this$sellerAddr == null ? other$sellerAddr != null : !this$sellerAddr.equals(other$sellerAddr)) return false;
        final Object this$sellerPhone = this.getSellerPhone();
        final Object other$sellerPhone = other.getSellerPhone();
        if (this$sellerPhone == null ? other$sellerPhone != null : !this$sellerPhone.equals(other$sellerPhone)) return false;
        final Object this$maker = this.getMaker();
        final Object other$maker = other.getMaker();
        if (this$maker == null ? other$maker != null : !this$maker.equals(other$maker)) return false;
        final Object this$reviewer = this.getReviewer();
        final Object other$reviewer = other.getReviewer();
        if (this$reviewer == null ? other$reviewer != null : !this$reviewer.equals(other$reviewer)) return false;
        final Object this$payee = this.getPayee();
        final Object other$payee = other.getPayee();
        if (this$payee == null ? other$payee != null : !this$payee.equals(other$payee)) return false;
        final Object this$taxCode = this.getTaxCode();
        final Object other$taxCode = other.getTaxCode();
        if (this$taxCode == null ? other$taxCode != null : !this$taxCode.equals(other$taxCode)) return false;
        final Object this$taxCodeName = this.getTaxCodeName();
        final Object other$taxCodeName = other.getTaxCodeName();
        if (this$taxCodeName == null ? other$taxCodeName != null : !this$taxCodeName.equals(other$taxCodeName)) return false;
        final Object this$taxRate = this.getTaxRate();
        final Object other$taxRate = other.getTaxRate();
        if (this$taxRate == null ? other$taxRate != null : !this$taxRate.equals(other$taxRate)) return false;
        final Object this$fixedNotes = this.getFixedNotes();
        final Object other$fixedNotes = other.getFixedNotes();
        if (this$fixedNotes == null ? other$fixedNotes != null : !this$fixedNotes.equals(other$fixedNotes)) return false;
        final Object this$goodsUnit = this.getGoodsUnit();
        final Object other$goodsUnit = other.getGoodsUnit();
        if (this$goodsUnit == null ? other$goodsUnit != null : !this$goodsUnit.equals(other$goodsUnit)) return false;
        final Object this$noteFields = this.getNoteFields();
        final Object other$noteFields = other.getNoteFields();
        if (this$noteFields == null ? other$noteFields != null : !this$noteFields.equals(other$noteFields)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SpecialInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $deviceId = this.getDeviceId();
        result = result * PRIME + ($deviceId == null ? 43 : $deviceId.hashCode());
        final Object $preferPolicySign = this.getPreferPolicySign();
        result = result * PRIME + ($preferPolicySign == null ? 43 : $preferPolicySign.hashCode());
        final Object $preferPolicyName = this.getPreferPolicyName();
        result = result * PRIME + ($preferPolicyName == null ? 43 : $preferPolicyName.hashCode());
        final Object $sellerBank = this.getSellerBank();
        result = result * PRIME + ($sellerBank == null ? 43 : $sellerBank.hashCode());
        final Object $sellerBankNo = this.getSellerBankNo();
        result = result * PRIME + ($sellerBankNo == null ? 43 : $sellerBankNo.hashCode());
        final Object $sellerAddr = this.getSellerAddr();
        result = result * PRIME + ($sellerAddr == null ? 43 : $sellerAddr.hashCode());
        final Object $sellerPhone = this.getSellerPhone();
        result = result * PRIME + ($sellerPhone == null ? 43 : $sellerPhone.hashCode());
        final Object $maker = this.getMaker();
        result = result * PRIME + ($maker == null ? 43 : $maker.hashCode());
        final Object $reviewer = this.getReviewer();
        result = result * PRIME + ($reviewer == null ? 43 : $reviewer.hashCode());
        final Object $payee = this.getPayee();
        result = result * PRIME + ($payee == null ? 43 : $payee.hashCode());
        final Object $taxCode = this.getTaxCode();
        result = result * PRIME + ($taxCode == null ? 43 : $taxCode.hashCode());
        final Object $taxCodeName = this.getTaxCodeName();
        result = result * PRIME + ($taxCodeName == null ? 43 : $taxCodeName.hashCode());
        final Object $taxRate = this.getTaxRate();
        result = result * PRIME + ($taxRate == null ? 43 : $taxRate.hashCode());
        final Object $fixedNotes = this.getFixedNotes();
        result = result * PRIME + ($fixedNotes == null ? 43 : $fixedNotes.hashCode());
        final Object $goodsUnit = this.getGoodsUnit();
        result = result * PRIME + ($goodsUnit == null ? 43 : $goodsUnit.hashCode());
        final Object $noteFields = this.getNoteFields();
        result = result * PRIME + ($noteFields == null ? 43 : $noteFields.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SpecialInfo(deviceId=" + this.getDeviceId() + ", preferPolicySign=" + this.getPreferPolicySign() + ", preferPolicyName=" + this.getPreferPolicyName() + ", sellerBank=" + this.getSellerBank() + ", sellerBankNo=" + this.getSellerBankNo() + ", sellerAddr=" + this.getSellerAddr() + ", sellerPhone=" + this.getSellerPhone() + ", maker=" + this.getMaker() + ", reviewer=" + this.getReviewer() + ", payee=" + this.getPayee() + ", taxCode=" + this.getTaxCode() + ", taxCodeName=" + this.getTaxCodeName() + ", taxRate=" + this.getTaxRate() + ", fixedNotes=" + this.getFixedNotes() + ", goodsUnit=" + this.getGoodsUnit() + ", noteFields=" + this.getNoteFields() + ")";
    }
}
