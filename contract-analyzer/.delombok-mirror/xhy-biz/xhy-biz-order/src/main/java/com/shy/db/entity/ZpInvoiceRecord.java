package com.shy.db.entity;

import com.shy.db.dto.InvoiceItemDetailDto;
import com.shy.db.eleInvoice.dto.InvoiceTypeEnum;
import com.shy.db.eleInvoice.dto.pst.ArInvoicePreReceiveDto;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Table(name = "`zp_invoice_record`")
public class ZpInvoiceRecord implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    @NotNull(message = "shId can\'t be null!")
    private Integer shId;
    @Column(name = "`goods_name`")
    private String goodsName;
    @Column(name = "`invoice_header`")
    private String invoiceHeader;
    @Column(name = "`tax_number`")
    private String taxNumber;
    @Column(name = "`express_no`")
    private String expressNo;
    @Column(name = "`register_place`")
    private String registerPlace;
    @Column(name = "`company_phone`")
    private String companyPhone;
    @Column(name = "payer_phone")
    private String payerPhone;
    @Column(name = "payer_id_card")
    private String payerIdCard;
    @Column(name = "`email`")
    private String email;
    @Column(name = "`bank`")
    private String bank;
    @Column(name = "`bank_account`")
    private String bankAccount;
    @Column(name = "`contact_user`")
    private String contactUser;
    @Column(name = "`contact_mobile`")
    private String contactMobile;
    @Column(name = "`type`")
    private Byte type;
    @Column(name = "`notified`")
    private Boolean notified;
    @Column(name = "`special_ticket`")
    private Boolean specialTicket;
    @Column(name = "`invoice_time`")
    private Date invoiceTime;
    @Column(name = "`invoice_value`")
    private BigDecimal invoiceValue;
    @Column(name = "`invoice_operator`")
    private String invoiceOperator;
    @Column(name = "`download_url`")
    private String downloadUrl;
    @Column(name = "`note`")
    private String note;
    @Column(name = "`auto_invoice_reason`")
    private String autoInvoiceReason;
    @Column(name = "`invoice_remark`")
    private String invoiceRemark;
    @Column(name = "`multi_invoice`")
    private Boolean multiInvoice;
    @Column(name = "`mail_address`")
    private String mailAddress;
    @Column(name = "invoicing_to")
    private Integer invoicingTo;
    /**
     * @see com.shy.db.enums.InvoiceStatusEnum
     */
    @Column(name = "status")
    private Integer status;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`invoice_num`")
    private String invoiceNum;
    /**
     * 红字发票号码：红冲成功后写入，不覆盖蓝票 invoice_num（税局核对/售后追溯都要用到蓝票号）
     */
    @Column(name = "`red_invoice_num`")
    private String redInvoiceNum;
    /**
     * 票税通红字确认单编号：一键红冲"已受理、转确认单"时写入，供回查与人工核实
     */
    @Column(name = "`red_req_bill_no`")
    private String redReqBillNo;
    /**
     * 红冲受理时间：回查任务的退避档位与 30 分钟超时判据
     */
    @Column(name = "`red_req_time`")
    private Date redReqTime;
    @Transient
    private String payTicket;
    @Transient
    private Integer notifyId;
    @Transient
    private List<InvoiceItemDetailDto> invoiceItemDetailList;
    @Transient
    private XhyFormAnswer invoiceHeaderAnswer;
    @Transient
    private XhyFormAnswer invoiceReceiverAnswer;
    @Transient
    private Integer orderId;
    private static final long serialVersionUID = 1L;

    public void buildAutoInvoiceInfo(ArInvoicePreReceiveDto arInvoicePreReceiveDto) {
        arInvoicePreReceiveDto.setInvoicingTo(getInvoicingTo());
        arInvoicePreReceiveDto.setBuyerAddrtel(getRegisterPlace());
        arInvoicePreReceiveDto.setBuyerEmail(getEmail());
        arInvoicePreReceiveDto.setBuyerPhone(getContactMobile());
        arInvoicePreReceiveDto.setBuyerBankno(getBank());
        arInvoicePreReceiveDto.setBuyerName(getInvoiceHeader());
        arInvoicePreReceiveDto.setBuyerTaxno(getTaxNumber());
        arInvoicePreReceiveDto.setInvoiceType(InvoiceTypeEnum.getInvoiceType(getSpecialTicket()));
        arInvoicePreReceiveDto.setInvoiceRemark(getInvoiceRemark());
        arInvoicePreReceiveDto.setInvoiceRecordId(getId());
    }

    public ZpInvoiceRecord() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getGoodsName() {
        return this.goodsName;
    }

    public String getInvoiceHeader() {
        return this.invoiceHeader;
    }

    public String getTaxNumber() {
        return this.taxNumber;
    }

    public String getExpressNo() {
        return this.expressNo;
    }

    public String getRegisterPlace() {
        return this.registerPlace;
    }

    public String getCompanyPhone() {
        return this.companyPhone;
    }

    public String getPayerPhone() {
        return this.payerPhone;
    }

    public String getPayerIdCard() {
        return this.payerIdCard;
    }

    public String getEmail() {
        return this.email;
    }

    public String getBank() {
        return this.bank;
    }

    public String getBankAccount() {
        return this.bankAccount;
    }

    public String getContactUser() {
        return this.contactUser;
    }

    public String getContactMobile() {
        return this.contactMobile;
    }

    public Byte getType() {
        return this.type;
    }

    public Boolean getNotified() {
        return this.notified;
    }

    public Boolean getSpecialTicket() {
        return this.specialTicket;
    }

    public Date getInvoiceTime() {
        return this.invoiceTime;
    }

    public BigDecimal getInvoiceValue() {
        return this.invoiceValue;
    }

    public String getInvoiceOperator() {
        return this.invoiceOperator;
    }

    public String getDownloadUrl() {
        return this.downloadUrl;
    }

    public String getNote() {
        return this.note;
    }

    public String getAutoInvoiceReason() {
        return this.autoInvoiceReason;
    }

    public String getInvoiceRemark() {
        return this.invoiceRemark;
    }

    public Boolean getMultiInvoice() {
        return this.multiInvoice;
    }

    public String getMailAddress() {
        return this.mailAddress;
    }

    public Integer getInvoicingTo() {
        return this.invoicingTo;
    }

    /**
     * @see com.shy.db.enums.InvoiceStatusEnum
     */
    public Integer getStatus() {
        return this.status;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public String getInvoiceNum() {
        return this.invoiceNum;
    }

    /**
     * 红字发票号码：红冲成功后写入，不覆盖蓝票 invoice_num（税局核对/售后追溯都要用到蓝票号）
     */
    public String getRedInvoiceNum() {
        return this.redInvoiceNum;
    }

    /**
     * 票税通红字确认单编号：一键红冲"已受理、转确认单"时写入，供回查与人工核实
     */
    public String getRedReqBillNo() {
        return this.redReqBillNo;
    }

    /**
     * 红冲受理时间：回查任务的退避档位与 30 分钟超时判据
     */
    public Date getRedReqTime() {
        return this.redReqTime;
    }

    public String getPayTicket() {
        return this.payTicket;
    }

    public Integer getNotifyId() {
        return this.notifyId;
    }

    public List<InvoiceItemDetailDto> getInvoiceItemDetailList() {
        return this.invoiceItemDetailList;
    }

    public XhyFormAnswer getInvoiceHeaderAnswer() {
        return this.invoiceHeaderAnswer;
    }

    public XhyFormAnswer getInvoiceReceiverAnswer() {
        return this.invoiceReceiverAnswer;
    }

    public Integer getOrderId() {
        return this.orderId;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setGoodsName(final String goodsName) {
        this.goodsName = goodsName;
    }

    public void setInvoiceHeader(final String invoiceHeader) {
        this.invoiceHeader = invoiceHeader;
    }

    public void setTaxNumber(final String taxNumber) {
        this.taxNumber = taxNumber;
    }

    public void setExpressNo(final String expressNo) {
        this.expressNo = expressNo;
    }

    public void setRegisterPlace(final String registerPlace) {
        this.registerPlace = registerPlace;
    }

    public void setCompanyPhone(final String companyPhone) {
        this.companyPhone = companyPhone;
    }

    public void setPayerPhone(final String payerPhone) {
        this.payerPhone = payerPhone;
    }

    public void setPayerIdCard(final String payerIdCard) {
        this.payerIdCard = payerIdCard;
    }

    public void setEmail(final String email) {
        this.email = email;
    }

    public void setBank(final String bank) {
        this.bank = bank;
    }

    public void setBankAccount(final String bankAccount) {
        this.bankAccount = bankAccount;
    }

    public void setContactUser(final String contactUser) {
        this.contactUser = contactUser;
    }

    public void setContactMobile(final String contactMobile) {
        this.contactMobile = contactMobile;
    }

    public void setType(final Byte type) {
        this.type = type;
    }

    public void setNotified(final Boolean notified) {
        this.notified = notified;
    }

    public void setSpecialTicket(final Boolean specialTicket) {
        this.specialTicket = specialTicket;
    }

    public void setInvoiceTime(final Date invoiceTime) {
        this.invoiceTime = invoiceTime;
    }

    public void setInvoiceValue(final BigDecimal invoiceValue) {
        this.invoiceValue = invoiceValue;
    }

    public void setInvoiceOperator(final String invoiceOperator) {
        this.invoiceOperator = invoiceOperator;
    }

    public void setDownloadUrl(final String downloadUrl) {
        this.downloadUrl = downloadUrl;
    }

    public void setNote(final String note) {
        this.note = note;
    }

    public void setAutoInvoiceReason(final String autoInvoiceReason) {
        this.autoInvoiceReason = autoInvoiceReason;
    }

    public void setInvoiceRemark(final String invoiceRemark) {
        this.invoiceRemark = invoiceRemark;
    }

    public void setMultiInvoice(final Boolean multiInvoice) {
        this.multiInvoice = multiInvoice;
    }

    public void setMailAddress(final String mailAddress) {
        this.mailAddress = mailAddress;
    }

    public void setInvoicingTo(final Integer invoicingTo) {
        this.invoicingTo = invoicingTo;
    }

    /**
     * @see com.shy.db.enums.InvoiceStatusEnum
     */
    public void setStatus(final Integer status) {
        this.status = status;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setInvoiceNum(final String invoiceNum) {
        this.invoiceNum = invoiceNum;
    }

    /**
     * 红字发票号码：红冲成功后写入，不覆盖蓝票 invoice_num（税局核对/售后追溯都要用到蓝票号）
     */
    public void setRedInvoiceNum(final String redInvoiceNum) {
        this.redInvoiceNum = redInvoiceNum;
    }

    /**
     * 票税通红字确认单编号：一键红冲"已受理、转确认单"时写入，供回查与人工核实
     */
    public void setRedReqBillNo(final String redReqBillNo) {
        this.redReqBillNo = redReqBillNo;
    }

    /**
     * 红冲受理时间：回查任务的退避档位与 30 分钟超时判据
     */
    public void setRedReqTime(final Date redReqTime) {
        this.redReqTime = redReqTime;
    }

    public void setPayTicket(final String payTicket) {
        this.payTicket = payTicket;
    }

    public void setNotifyId(final Integer notifyId) {
        this.notifyId = notifyId;
    }

    public void setInvoiceItemDetailList(final List<InvoiceItemDetailDto> invoiceItemDetailList) {
        this.invoiceItemDetailList = invoiceItemDetailList;
    }

    public void setInvoiceHeaderAnswer(final XhyFormAnswer invoiceHeaderAnswer) {
        this.invoiceHeaderAnswer = invoiceHeaderAnswer;
    }

    public void setInvoiceReceiverAnswer(final XhyFormAnswer invoiceReceiverAnswer) {
        this.invoiceReceiverAnswer = invoiceReceiverAnswer;
    }

    public void setOrderId(final Integer orderId) {
        this.orderId = orderId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpInvoiceRecord)) return false;
        final ZpInvoiceRecord other = (ZpInvoiceRecord) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$notified = this.getNotified();
        final Object other$notified = other.getNotified();
        if (this$notified == null ? other$notified != null : !this$notified.equals(other$notified)) return false;
        final Object this$specialTicket = this.getSpecialTicket();
        final Object other$specialTicket = other.getSpecialTicket();
        if (this$specialTicket == null ? other$specialTicket != null : !this$specialTicket.equals(other$specialTicket)) return false;
        final Object this$multiInvoice = this.getMultiInvoice();
        final Object other$multiInvoice = other.getMultiInvoice();
        if (this$multiInvoice == null ? other$multiInvoice != null : !this$multiInvoice.equals(other$multiInvoice)) return false;
        final Object this$invoicingTo = this.getInvoicingTo();
        final Object other$invoicingTo = other.getInvoicingTo();
        if (this$invoicingTo == null ? other$invoicingTo != null : !this$invoicingTo.equals(other$invoicingTo)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$notifyId = this.getNotifyId();
        final Object other$notifyId = other.getNotifyId();
        if (this$notifyId == null ? other$notifyId != null : !this$notifyId.equals(other$notifyId)) return false;
        final Object this$orderId = this.getOrderId();
        final Object other$orderId = other.getOrderId();
        if (this$orderId == null ? other$orderId != null : !this$orderId.equals(other$orderId)) return false;
        final Object this$goodsName = this.getGoodsName();
        final Object other$goodsName = other.getGoodsName();
        if (this$goodsName == null ? other$goodsName != null : !this$goodsName.equals(other$goodsName)) return false;
        final Object this$invoiceHeader = this.getInvoiceHeader();
        final Object other$invoiceHeader = other.getInvoiceHeader();
        if (this$invoiceHeader == null ? other$invoiceHeader != null : !this$invoiceHeader.equals(other$invoiceHeader)) return false;
        final Object this$taxNumber = this.getTaxNumber();
        final Object other$taxNumber = other.getTaxNumber();
        if (this$taxNumber == null ? other$taxNumber != null : !this$taxNumber.equals(other$taxNumber)) return false;
        final Object this$expressNo = this.getExpressNo();
        final Object other$expressNo = other.getExpressNo();
        if (this$expressNo == null ? other$expressNo != null : !this$expressNo.equals(other$expressNo)) return false;
        final Object this$registerPlace = this.getRegisterPlace();
        final Object other$registerPlace = other.getRegisterPlace();
        if (this$registerPlace == null ? other$registerPlace != null : !this$registerPlace.equals(other$registerPlace)) return false;
        final Object this$companyPhone = this.getCompanyPhone();
        final Object other$companyPhone = other.getCompanyPhone();
        if (this$companyPhone == null ? other$companyPhone != null : !this$companyPhone.equals(other$companyPhone)) return false;
        final Object this$payerPhone = this.getPayerPhone();
        final Object other$payerPhone = other.getPayerPhone();
        if (this$payerPhone == null ? other$payerPhone != null : !this$payerPhone.equals(other$payerPhone)) return false;
        final Object this$payerIdCard = this.getPayerIdCard();
        final Object other$payerIdCard = other.getPayerIdCard();
        if (this$payerIdCard == null ? other$payerIdCard != null : !this$payerIdCard.equals(other$payerIdCard)) return false;
        final Object this$email = this.getEmail();
        final Object other$email = other.getEmail();
        if (this$email == null ? other$email != null : !this$email.equals(other$email)) return false;
        final Object this$bank = this.getBank();
        final Object other$bank = other.getBank();
        if (this$bank == null ? other$bank != null : !this$bank.equals(other$bank)) return false;
        final Object this$bankAccount = this.getBankAccount();
        final Object other$bankAccount = other.getBankAccount();
        if (this$bankAccount == null ? other$bankAccount != null : !this$bankAccount.equals(other$bankAccount)) return false;
        final Object this$contactUser = this.getContactUser();
        final Object other$contactUser = other.getContactUser();
        if (this$contactUser == null ? other$contactUser != null : !this$contactUser.equals(other$contactUser)) return false;
        final Object this$contactMobile = this.getContactMobile();
        final Object other$contactMobile = other.getContactMobile();
        if (this$contactMobile == null ? other$contactMobile != null : !this$contactMobile.equals(other$contactMobile)) return false;
        final Object this$invoiceTime = this.getInvoiceTime();
        final Object other$invoiceTime = other.getInvoiceTime();
        if (this$invoiceTime == null ? other$invoiceTime != null : !this$invoiceTime.equals(other$invoiceTime)) return false;
        final Object this$invoiceValue = this.getInvoiceValue();
        final Object other$invoiceValue = other.getInvoiceValue();
        if (this$invoiceValue == null ? other$invoiceValue != null : !this$invoiceValue.equals(other$invoiceValue)) return false;
        final Object this$invoiceOperator = this.getInvoiceOperator();
        final Object other$invoiceOperator = other.getInvoiceOperator();
        if (this$invoiceOperator == null ? other$invoiceOperator != null : !this$invoiceOperator.equals(other$invoiceOperator)) return false;
        final Object this$downloadUrl = this.getDownloadUrl();
        final Object other$downloadUrl = other.getDownloadUrl();
        if (this$downloadUrl == null ? other$downloadUrl != null : !this$downloadUrl.equals(other$downloadUrl)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$autoInvoiceReason = this.getAutoInvoiceReason();
        final Object other$autoInvoiceReason = other.getAutoInvoiceReason();
        if (this$autoInvoiceReason == null ? other$autoInvoiceReason != null : !this$autoInvoiceReason.equals(other$autoInvoiceReason)) return false;
        final Object this$invoiceRemark = this.getInvoiceRemark();
        final Object other$invoiceRemark = other.getInvoiceRemark();
        if (this$invoiceRemark == null ? other$invoiceRemark != null : !this$invoiceRemark.equals(other$invoiceRemark)) return false;
        final Object this$mailAddress = this.getMailAddress();
        final Object other$mailAddress = other.getMailAddress();
        if (this$mailAddress == null ? other$mailAddress != null : !this$mailAddress.equals(other$mailAddress)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$invoiceNum = this.getInvoiceNum();
        final Object other$invoiceNum = other.getInvoiceNum();
        if (this$invoiceNum == null ? other$invoiceNum != null : !this$invoiceNum.equals(other$invoiceNum)) return false;
        final Object this$redInvoiceNum = this.getRedInvoiceNum();
        final Object other$redInvoiceNum = other.getRedInvoiceNum();
        if (this$redInvoiceNum == null ? other$redInvoiceNum != null : !this$redInvoiceNum.equals(other$redInvoiceNum)) return false;
        final Object this$redReqBillNo = this.getRedReqBillNo();
        final Object other$redReqBillNo = other.getRedReqBillNo();
        if (this$redReqBillNo == null ? other$redReqBillNo != null : !this$redReqBillNo.equals(other$redReqBillNo)) return false;
        final Object this$redReqTime = this.getRedReqTime();
        final Object other$redReqTime = other.getRedReqTime();
        if (this$redReqTime == null ? other$redReqTime != null : !this$redReqTime.equals(other$redReqTime)) return false;
        final Object this$payTicket = this.getPayTicket();
        final Object other$payTicket = other.getPayTicket();
        if (this$payTicket == null ? other$payTicket != null : !this$payTicket.equals(other$payTicket)) return false;
        final Object this$invoiceItemDetailList = this.getInvoiceItemDetailList();
        final Object other$invoiceItemDetailList = other.getInvoiceItemDetailList();
        if (this$invoiceItemDetailList == null ? other$invoiceItemDetailList != null : !this$invoiceItemDetailList.equals(other$invoiceItemDetailList)) return false;
        final Object this$invoiceHeaderAnswer = this.getInvoiceHeaderAnswer();
        final Object other$invoiceHeaderAnswer = other.getInvoiceHeaderAnswer();
        if (this$invoiceHeaderAnswer == null ? other$invoiceHeaderAnswer != null : !this$invoiceHeaderAnswer.equals(other$invoiceHeaderAnswer)) return false;
        final Object this$invoiceReceiverAnswer = this.getInvoiceReceiverAnswer();
        final Object other$invoiceReceiverAnswer = other.getInvoiceReceiverAnswer();
        if (this$invoiceReceiverAnswer == null ? other$invoiceReceiverAnswer != null : !this$invoiceReceiverAnswer.equals(other$invoiceReceiverAnswer)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpInvoiceRecord;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $notified = this.getNotified();
        result = result * PRIME + ($notified == null ? 43 : $notified.hashCode());
        final Object $specialTicket = this.getSpecialTicket();
        result = result * PRIME + ($specialTicket == null ? 43 : $specialTicket.hashCode());
        final Object $multiInvoice = this.getMultiInvoice();
        result = result * PRIME + ($multiInvoice == null ? 43 : $multiInvoice.hashCode());
        final Object $invoicingTo = this.getInvoicingTo();
        result = result * PRIME + ($invoicingTo == null ? 43 : $invoicingTo.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $notifyId = this.getNotifyId();
        result = result * PRIME + ($notifyId == null ? 43 : $notifyId.hashCode());
        final Object $orderId = this.getOrderId();
        result = result * PRIME + ($orderId == null ? 43 : $orderId.hashCode());
        final Object $goodsName = this.getGoodsName();
        result = result * PRIME + ($goodsName == null ? 43 : $goodsName.hashCode());
        final Object $invoiceHeader = this.getInvoiceHeader();
        result = result * PRIME + ($invoiceHeader == null ? 43 : $invoiceHeader.hashCode());
        final Object $taxNumber = this.getTaxNumber();
        result = result * PRIME + ($taxNumber == null ? 43 : $taxNumber.hashCode());
        final Object $expressNo = this.getExpressNo();
        result = result * PRIME + ($expressNo == null ? 43 : $expressNo.hashCode());
        final Object $registerPlace = this.getRegisterPlace();
        result = result * PRIME + ($registerPlace == null ? 43 : $registerPlace.hashCode());
        final Object $companyPhone = this.getCompanyPhone();
        result = result * PRIME + ($companyPhone == null ? 43 : $companyPhone.hashCode());
        final Object $payerPhone = this.getPayerPhone();
        result = result * PRIME + ($payerPhone == null ? 43 : $payerPhone.hashCode());
        final Object $payerIdCard = this.getPayerIdCard();
        result = result * PRIME + ($payerIdCard == null ? 43 : $payerIdCard.hashCode());
        final Object $email = this.getEmail();
        result = result * PRIME + ($email == null ? 43 : $email.hashCode());
        final Object $bank = this.getBank();
        result = result * PRIME + ($bank == null ? 43 : $bank.hashCode());
        final Object $bankAccount = this.getBankAccount();
        result = result * PRIME + ($bankAccount == null ? 43 : $bankAccount.hashCode());
        final Object $contactUser = this.getContactUser();
        result = result * PRIME + ($contactUser == null ? 43 : $contactUser.hashCode());
        final Object $contactMobile = this.getContactMobile();
        result = result * PRIME + ($contactMobile == null ? 43 : $contactMobile.hashCode());
        final Object $invoiceTime = this.getInvoiceTime();
        result = result * PRIME + ($invoiceTime == null ? 43 : $invoiceTime.hashCode());
        final Object $invoiceValue = this.getInvoiceValue();
        result = result * PRIME + ($invoiceValue == null ? 43 : $invoiceValue.hashCode());
        final Object $invoiceOperator = this.getInvoiceOperator();
        result = result * PRIME + ($invoiceOperator == null ? 43 : $invoiceOperator.hashCode());
        final Object $downloadUrl = this.getDownloadUrl();
        result = result * PRIME + ($downloadUrl == null ? 43 : $downloadUrl.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $autoInvoiceReason = this.getAutoInvoiceReason();
        result = result * PRIME + ($autoInvoiceReason == null ? 43 : $autoInvoiceReason.hashCode());
        final Object $invoiceRemark = this.getInvoiceRemark();
        result = result * PRIME + ($invoiceRemark == null ? 43 : $invoiceRemark.hashCode());
        final Object $mailAddress = this.getMailAddress();
        result = result * PRIME + ($mailAddress == null ? 43 : $mailAddress.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $invoiceNum = this.getInvoiceNum();
        result = result * PRIME + ($invoiceNum == null ? 43 : $invoiceNum.hashCode());
        final Object $redInvoiceNum = this.getRedInvoiceNum();
        result = result * PRIME + ($redInvoiceNum == null ? 43 : $redInvoiceNum.hashCode());
        final Object $redReqBillNo = this.getRedReqBillNo();
        result = result * PRIME + ($redReqBillNo == null ? 43 : $redReqBillNo.hashCode());
        final Object $redReqTime = this.getRedReqTime();
        result = result * PRIME + ($redReqTime == null ? 43 : $redReqTime.hashCode());
        final Object $payTicket = this.getPayTicket();
        result = result * PRIME + ($payTicket == null ? 43 : $payTicket.hashCode());
        final Object $invoiceItemDetailList = this.getInvoiceItemDetailList();
        result = result * PRIME + ($invoiceItemDetailList == null ? 43 : $invoiceItemDetailList.hashCode());
        final Object $invoiceHeaderAnswer = this.getInvoiceHeaderAnswer();
        result = result * PRIME + ($invoiceHeaderAnswer == null ? 43 : $invoiceHeaderAnswer.hashCode());
        final Object $invoiceReceiverAnswer = this.getInvoiceReceiverAnswer();
        result = result * PRIME + ($invoiceReceiverAnswer == null ? 43 : $invoiceReceiverAnswer.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpInvoiceRecord(id=" + this.getId() + ", shId=" + this.getShId() + ", goodsName=" + this.getGoodsName() + ", invoiceHeader=" + this.getInvoiceHeader() + ", taxNumber=" + this.getTaxNumber() + ", expressNo=" + this.getExpressNo() + ", registerPlace=" + this.getRegisterPlace() + ", companyPhone=" + this.getCompanyPhone() + ", payerPhone=" + this.getPayerPhone() + ", payerIdCard=" + this.getPayerIdCard() + ", email=" + this.getEmail() + ", bank=" + this.getBank() + ", bankAccount=" + this.getBankAccount() + ", contactUser=" + this.getContactUser() + ", contactMobile=" + this.getContactMobile() + ", type=" + this.getType() + ", notified=" + this.getNotified() + ", specialTicket=" + this.getSpecialTicket() + ", invoiceTime=" + this.getInvoiceTime() + ", invoiceValue=" + this.getInvoiceValue() + ", invoiceOperator=" + this.getInvoiceOperator() + ", downloadUrl=" + this.getDownloadUrl() + ", note=" + this.getNote() + ", autoInvoiceReason=" + this.getAutoInvoiceReason() + ", invoiceRemark=" + this.getInvoiceRemark() + ", multiInvoice=" + this.getMultiInvoice() + ", mailAddress=" + this.getMailAddress() + ", invoicingTo=" + this.getInvoicingTo() + ", status=" + this.getStatus() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", invoiceNum=" + this.getInvoiceNum() + ", redInvoiceNum=" + this.getRedInvoiceNum() + ", redReqBillNo=" + this.getRedReqBillNo() + ", redReqTime=" + this.getRedReqTime() + ", payTicket=" + this.getPayTicket() + ", notifyId=" + this.getNotifyId() + ", invoiceItemDetailList=" + this.getInvoiceItemDetailList() + ", invoiceHeaderAnswer=" + this.getInvoiceHeaderAnswer() + ", invoiceReceiverAnswer=" + this.getInvoiceReceiverAnswer() + ", orderId=" + this.getOrderId() + ")";
    }
}
