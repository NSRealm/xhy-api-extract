package com.shy.db.entity;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Table(name = "`zp_pay_invoice_setting`")
public class ZpPayInvoiceSetting implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 配置主体id，后续扩展用 0-协会通用
     */
    @Column(name = "`subject_id`")
    @NotNull(message = "subjectId can\'t be null!")
    private Long subjectId;
    /**
     * 支付账户id,payMch表主键id
     */
    @Column(name = "`pay_account_id`")
    private Integer payAccountId;
    /**
     * 对公账户的id, 默认 0 显示全部 corporate_account表的id
     */
    @Column(name = "`offline_account_id`")
    private Integer offlineAccountId;
    /**
     * 缴费是否可以开发票 0全部不可开发票 1仅对公转账开票 2全部可开票 3仅限单位开票
     */
    @Column(name = "`can_invoice`")
    private Integer canInvoice;
    /**
     * 支付设置主体类型 与订单类型一致
     */
    @Column(name = "`type`")
    @NotNull(message = "type can\'t be null!")
    private Integer type;
    /**
     * 是否可开专票
     */
    @Column(name = "`enable_special_ticket`")
    private Boolean enableSpecialTicket;
    /**
     * 个人缴费是否仅限申请个人发票
     */
    @Column(name = "`p2p_only`")
    private Boolean p2pOnly;
    /**
     * 发票必填 默认 0 开启后小程序申请发票必填，不能取消
     */
    @Column(name = "`ticket_must`")
    private Boolean ticketMust;
    /**
     * 是否开启对公转账
     */
    @Column(name = "`offline_pay`")
    private Boolean offlinePay;
    /**
     * 单位会员缴纳会费是否仅限对公转账
     */
    @Column(name = "`b2b_pay_only`")
    private Boolean b2bPayOnly;
    /**
     * 是否开启现场缴费
     */
    @Column(name = "`live_pay`")
    private Boolean livePay;
    /**
     * 支付说明
     */
    @Column(name = "`pay_instruction`")
    private String payInstruction;
    /**
     * 支付完成弹出提示
     */
    @Column(name = "`pay_finished_popup_tip`")
    private String payFinishedPopupTip;
    /**
     * 支付凭证是否必填
     */
    @Column(name = "`pay_ticket_must`")
    private Boolean payTicketMust;
    /**
     * 是否默认申请发票
     */
    @Column(name = "`apply_for_invoice`")
    private Boolean applyForInvoice;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 是否显示为票据
     */
    @Column(name = "`displayed_as_ticket`")
    private Boolean displayedAsTicket;
    /**
     * 单独设置的开票名称，多个用英文逗号分隔
     */
    @Column(name = "`invoice_name`")
    private String invoiceName;
    /**
     * 开票项目名称选项（由 invoice_name 拆分），仅 C 端返回，不落库
     */
    @Transient
    private List<String> invoiceNameList;
    /**
     * 单位优惠金额(元)，null表示关闭，>=0表示开启
     */
    @Column(name = "`company_discount`")
    private BigDecimal companyDiscount;
    /**
     * 参与优惠的单位清单，逗号或换行分隔
     */
    @Column(name = "`company_discount_companies`")
    private String companyDiscountCompanies;
    /**
     * 是否允许暂不缴费：false否 true是，默认关闭。
     * 开启后小程序本人报名可先提交后支付
     */
    @Column(name = "`allow_defer_pay`")
    private Boolean allowDeferPay;
    private static final long serialVersionUID = 1L;

    public ZpPayInvoiceSetting() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 配置主体id，后续扩展用 0-协会通用
     */
    public Long getSubjectId() {
        return this.subjectId;
    }

    /**
     * 支付账户id,payMch表主键id
     */
    public Integer getPayAccountId() {
        return this.payAccountId;
    }

    /**
     * 对公账户的id, 默认 0 显示全部 corporate_account表的id
     */
    public Integer getOfflineAccountId() {
        return this.offlineAccountId;
    }

    /**
     * 缴费是否可以开发票 0全部不可开发票 1仅对公转账开票 2全部可开票 3仅限单位开票
     */
    public Integer getCanInvoice() {
        return this.canInvoice;
    }

    /**
     * 支付设置主体类型 与订单类型一致
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 是否可开专票
     */
    public Boolean getEnableSpecialTicket() {
        return this.enableSpecialTicket;
    }

    /**
     * 个人缴费是否仅限申请个人发票
     */
    public Boolean getP2pOnly() {
        return this.p2pOnly;
    }

    /**
     * 发票必填 默认 0 开启后小程序申请发票必填，不能取消
     */
    public Boolean getTicketMust() {
        return this.ticketMust;
    }

    /**
     * 是否开启对公转账
     */
    public Boolean getOfflinePay() {
        return this.offlinePay;
    }

    /**
     * 单位会员缴纳会费是否仅限对公转账
     */
    public Boolean getB2bPayOnly() {
        return this.b2bPayOnly;
    }

    /**
     * 是否开启现场缴费
     */
    public Boolean getLivePay() {
        return this.livePay;
    }

    /**
     * 支付说明
     */
    public String getPayInstruction() {
        return this.payInstruction;
    }

    /**
     * 支付完成弹出提示
     */
    public String getPayFinishedPopupTip() {
        return this.payFinishedPopupTip;
    }

    /**
     * 支付凭证是否必填
     */
    public Boolean getPayTicketMust() {
        return this.payTicketMust;
    }

    /**
     * 是否默认申请发票
     */
    public Boolean getApplyForInvoice() {
        return this.applyForInvoice;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * 是否显示为票据
     */
    public Boolean getDisplayedAsTicket() {
        return this.displayedAsTicket;
    }

    /**
     * 单独设置的开票名称，多个用英文逗号分隔
     */
    public String getInvoiceName() {
        return this.invoiceName;
    }

    /**
     * 开票项目名称选项（由 invoice_name 拆分），仅 C 端返回，不落库
     */
    public List<String> getInvoiceNameList() {
        return this.invoiceNameList;
    }

    /**
     * 单位优惠金额(元)，null表示关闭，>=0表示开启
     */
    public BigDecimal getCompanyDiscount() {
        return this.companyDiscount;
    }

    /**
     * 参与优惠的单位清单，逗号或换行分隔
     */
    public String getCompanyDiscountCompanies() {
        return this.companyDiscountCompanies;
    }

    /**
     * 是否允许暂不缴费：false否 true是，默认关闭。
     * 开启后小程序本人报名可先提交后支付
     */
    public Boolean getAllowDeferPay() {
        return this.allowDeferPay;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 配置主体id，后续扩展用 0-协会通用
     */
    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    /**
     * 支付账户id,payMch表主键id
     */
    public void setPayAccountId(final Integer payAccountId) {
        this.payAccountId = payAccountId;
    }

    /**
     * 对公账户的id, 默认 0 显示全部 corporate_account表的id
     */
    public void setOfflineAccountId(final Integer offlineAccountId) {
        this.offlineAccountId = offlineAccountId;
    }

    /**
     * 缴费是否可以开发票 0全部不可开发票 1仅对公转账开票 2全部可开票 3仅限单位开票
     */
    public void setCanInvoice(final Integer canInvoice) {
        this.canInvoice = canInvoice;
    }

    /**
     * 支付设置主体类型 与订单类型一致
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 是否可开专票
     */
    public void setEnableSpecialTicket(final Boolean enableSpecialTicket) {
        this.enableSpecialTicket = enableSpecialTicket;
    }

    /**
     * 个人缴费是否仅限申请个人发票
     */
    public void setP2pOnly(final Boolean p2pOnly) {
        this.p2pOnly = p2pOnly;
    }

    /**
     * 发票必填 默认 0 开启后小程序申请发票必填，不能取消
     */
    public void setTicketMust(final Boolean ticketMust) {
        this.ticketMust = ticketMust;
    }

    /**
     * 是否开启对公转账
     */
    public void setOfflinePay(final Boolean offlinePay) {
        this.offlinePay = offlinePay;
    }

    /**
     * 单位会员缴纳会费是否仅限对公转账
     */
    public void setB2bPayOnly(final Boolean b2bPayOnly) {
        this.b2bPayOnly = b2bPayOnly;
    }

    /**
     * 是否开启现场缴费
     */
    public void setLivePay(final Boolean livePay) {
        this.livePay = livePay;
    }

    /**
     * 支付说明
     */
    public void setPayInstruction(final String payInstruction) {
        this.payInstruction = payInstruction;
    }

    /**
     * 支付完成弹出提示
     */
    public void setPayFinishedPopupTip(final String payFinishedPopupTip) {
        this.payFinishedPopupTip = payFinishedPopupTip;
    }

    /**
     * 支付凭证是否必填
     */
    public void setPayTicketMust(final Boolean payTicketMust) {
        this.payTicketMust = payTicketMust;
    }

    /**
     * 是否默认申请发票
     */
    public void setApplyForInvoice(final Boolean applyForInvoice) {
        this.applyForInvoice = applyForInvoice;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    /**
     * 是否显示为票据
     */
    public void setDisplayedAsTicket(final Boolean displayedAsTicket) {
        this.displayedAsTicket = displayedAsTicket;
    }

    /**
     * 单独设置的开票名称，多个用英文逗号分隔
     */
    public void setInvoiceName(final String invoiceName) {
        this.invoiceName = invoiceName;
    }

    /**
     * 开票项目名称选项（由 invoice_name 拆分），仅 C 端返回，不落库
     */
    public void setInvoiceNameList(final List<String> invoiceNameList) {
        this.invoiceNameList = invoiceNameList;
    }

    /**
     * 单位优惠金额(元)，null表示关闭，>=0表示开启
     */
    public void setCompanyDiscount(final BigDecimal companyDiscount) {
        this.companyDiscount = companyDiscount;
    }

    /**
     * 参与优惠的单位清单，逗号或换行分隔
     */
    public void setCompanyDiscountCompanies(final String companyDiscountCompanies) {
        this.companyDiscountCompanies = companyDiscountCompanies;
    }

    /**
     * 是否允许暂不缴费：false否 true是，默认关闭。
     * 开启后小程序本人报名可先提交后支付
     */
    public void setAllowDeferPay(final Boolean allowDeferPay) {
        this.allowDeferPay = allowDeferPay;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpPayInvoiceSetting)) return false;
        final ZpPayInvoiceSetting other = (ZpPayInvoiceSetting) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$payAccountId = this.getPayAccountId();
        final Object other$payAccountId = other.getPayAccountId();
        if (this$payAccountId == null ? other$payAccountId != null : !this$payAccountId.equals(other$payAccountId)) return false;
        final Object this$offlineAccountId = this.getOfflineAccountId();
        final Object other$offlineAccountId = other.getOfflineAccountId();
        if (this$offlineAccountId == null ? other$offlineAccountId != null : !this$offlineAccountId.equals(other$offlineAccountId)) return false;
        final Object this$canInvoice = this.getCanInvoice();
        final Object other$canInvoice = other.getCanInvoice();
        if (this$canInvoice == null ? other$canInvoice != null : !this$canInvoice.equals(other$canInvoice)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$enableSpecialTicket = this.getEnableSpecialTicket();
        final Object other$enableSpecialTicket = other.getEnableSpecialTicket();
        if (this$enableSpecialTicket == null ? other$enableSpecialTicket != null : !this$enableSpecialTicket.equals(other$enableSpecialTicket)) return false;
        final Object this$p2pOnly = this.getP2pOnly();
        final Object other$p2pOnly = other.getP2pOnly();
        if (this$p2pOnly == null ? other$p2pOnly != null : !this$p2pOnly.equals(other$p2pOnly)) return false;
        final Object this$ticketMust = this.getTicketMust();
        final Object other$ticketMust = other.getTicketMust();
        if (this$ticketMust == null ? other$ticketMust != null : !this$ticketMust.equals(other$ticketMust)) return false;
        final Object this$offlinePay = this.getOfflinePay();
        final Object other$offlinePay = other.getOfflinePay();
        if (this$offlinePay == null ? other$offlinePay != null : !this$offlinePay.equals(other$offlinePay)) return false;
        final Object this$b2bPayOnly = this.getB2bPayOnly();
        final Object other$b2bPayOnly = other.getB2bPayOnly();
        if (this$b2bPayOnly == null ? other$b2bPayOnly != null : !this$b2bPayOnly.equals(other$b2bPayOnly)) return false;
        final Object this$livePay = this.getLivePay();
        final Object other$livePay = other.getLivePay();
        if (this$livePay == null ? other$livePay != null : !this$livePay.equals(other$livePay)) return false;
        final Object this$payTicketMust = this.getPayTicketMust();
        final Object other$payTicketMust = other.getPayTicketMust();
        if (this$payTicketMust == null ? other$payTicketMust != null : !this$payTicketMust.equals(other$payTicketMust)) return false;
        final Object this$applyForInvoice = this.getApplyForInvoice();
        final Object other$applyForInvoice = other.getApplyForInvoice();
        if (this$applyForInvoice == null ? other$applyForInvoice != null : !this$applyForInvoice.equals(other$applyForInvoice)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$displayedAsTicket = this.getDisplayedAsTicket();
        final Object other$displayedAsTicket = other.getDisplayedAsTicket();
        if (this$displayedAsTicket == null ? other$displayedAsTicket != null : !this$displayedAsTicket.equals(other$displayedAsTicket)) return false;
        final Object this$allowDeferPay = this.getAllowDeferPay();
        final Object other$allowDeferPay = other.getAllowDeferPay();
        if (this$allowDeferPay == null ? other$allowDeferPay != null : !this$allowDeferPay.equals(other$allowDeferPay)) return false;
        final Object this$payInstruction = this.getPayInstruction();
        final Object other$payInstruction = other.getPayInstruction();
        if (this$payInstruction == null ? other$payInstruction != null : !this$payInstruction.equals(other$payInstruction)) return false;
        final Object this$payFinishedPopupTip = this.getPayFinishedPopupTip();
        final Object other$payFinishedPopupTip = other.getPayFinishedPopupTip();
        if (this$payFinishedPopupTip == null ? other$payFinishedPopupTip != null : !this$payFinishedPopupTip.equals(other$payFinishedPopupTip)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$invoiceName = this.getInvoiceName();
        final Object other$invoiceName = other.getInvoiceName();
        if (this$invoiceName == null ? other$invoiceName != null : !this$invoiceName.equals(other$invoiceName)) return false;
        final Object this$invoiceNameList = this.getInvoiceNameList();
        final Object other$invoiceNameList = other.getInvoiceNameList();
        if (this$invoiceNameList == null ? other$invoiceNameList != null : !this$invoiceNameList.equals(other$invoiceNameList)) return false;
        final Object this$companyDiscount = this.getCompanyDiscount();
        final Object other$companyDiscount = other.getCompanyDiscount();
        if (this$companyDiscount == null ? other$companyDiscount != null : !this$companyDiscount.equals(other$companyDiscount)) return false;
        final Object this$companyDiscountCompanies = this.getCompanyDiscountCompanies();
        final Object other$companyDiscountCompanies = other.getCompanyDiscountCompanies();
        if (this$companyDiscountCompanies == null ? other$companyDiscountCompanies != null : !this$companyDiscountCompanies.equals(other$companyDiscountCompanies)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpPayInvoiceSetting;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $payAccountId = this.getPayAccountId();
        result = result * PRIME + ($payAccountId == null ? 43 : $payAccountId.hashCode());
        final Object $offlineAccountId = this.getOfflineAccountId();
        result = result * PRIME + ($offlineAccountId == null ? 43 : $offlineAccountId.hashCode());
        final Object $canInvoice = this.getCanInvoice();
        result = result * PRIME + ($canInvoice == null ? 43 : $canInvoice.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $enableSpecialTicket = this.getEnableSpecialTicket();
        result = result * PRIME + ($enableSpecialTicket == null ? 43 : $enableSpecialTicket.hashCode());
        final Object $p2pOnly = this.getP2pOnly();
        result = result * PRIME + ($p2pOnly == null ? 43 : $p2pOnly.hashCode());
        final Object $ticketMust = this.getTicketMust();
        result = result * PRIME + ($ticketMust == null ? 43 : $ticketMust.hashCode());
        final Object $offlinePay = this.getOfflinePay();
        result = result * PRIME + ($offlinePay == null ? 43 : $offlinePay.hashCode());
        final Object $b2bPayOnly = this.getB2bPayOnly();
        result = result * PRIME + ($b2bPayOnly == null ? 43 : $b2bPayOnly.hashCode());
        final Object $livePay = this.getLivePay();
        result = result * PRIME + ($livePay == null ? 43 : $livePay.hashCode());
        final Object $payTicketMust = this.getPayTicketMust();
        result = result * PRIME + ($payTicketMust == null ? 43 : $payTicketMust.hashCode());
        final Object $applyForInvoice = this.getApplyForInvoice();
        result = result * PRIME + ($applyForInvoice == null ? 43 : $applyForInvoice.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $displayedAsTicket = this.getDisplayedAsTicket();
        result = result * PRIME + ($displayedAsTicket == null ? 43 : $displayedAsTicket.hashCode());
        final Object $allowDeferPay = this.getAllowDeferPay();
        result = result * PRIME + ($allowDeferPay == null ? 43 : $allowDeferPay.hashCode());
        final Object $payInstruction = this.getPayInstruction();
        result = result * PRIME + ($payInstruction == null ? 43 : $payInstruction.hashCode());
        final Object $payFinishedPopupTip = this.getPayFinishedPopupTip();
        result = result * PRIME + ($payFinishedPopupTip == null ? 43 : $payFinishedPopupTip.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $invoiceName = this.getInvoiceName();
        result = result * PRIME + ($invoiceName == null ? 43 : $invoiceName.hashCode());
        final Object $invoiceNameList = this.getInvoiceNameList();
        result = result * PRIME + ($invoiceNameList == null ? 43 : $invoiceNameList.hashCode());
        final Object $companyDiscount = this.getCompanyDiscount();
        result = result * PRIME + ($companyDiscount == null ? 43 : $companyDiscount.hashCode());
        final Object $companyDiscountCompanies = this.getCompanyDiscountCompanies();
        result = result * PRIME + ($companyDiscountCompanies == null ? 43 : $companyDiscountCompanies.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpPayInvoiceSetting(id=" + this.getId() + ", shId=" + this.getShId() + ", subjectId=" + this.getSubjectId() + ", payAccountId=" + this.getPayAccountId() + ", offlineAccountId=" + this.getOfflineAccountId() + ", canInvoice=" + this.getCanInvoice() + ", type=" + this.getType() + ", enableSpecialTicket=" + this.getEnableSpecialTicket() + ", p2pOnly=" + this.getP2pOnly() + ", ticketMust=" + this.getTicketMust() + ", offlinePay=" + this.getOfflinePay() + ", b2bPayOnly=" + this.getB2bPayOnly() + ", livePay=" + this.getLivePay() + ", payInstruction=" + this.getPayInstruction() + ", payFinishedPopupTip=" + this.getPayFinishedPopupTip() + ", payTicketMust=" + this.getPayTicketMust() + ", applyForInvoice=" + this.getApplyForInvoice() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", displayedAsTicket=" + this.getDisplayedAsTicket() + ", invoiceName=" + this.getInvoiceName() + ", invoiceNameList=" + this.getInvoiceNameList() + ", companyDiscount=" + this.getCompanyDiscount() + ", companyDiscountCompanies=" + this.getCompanyDiscountCompanies() + ", allowDeferPay=" + this.getAllowDeferPay() + ")";
    }
}
