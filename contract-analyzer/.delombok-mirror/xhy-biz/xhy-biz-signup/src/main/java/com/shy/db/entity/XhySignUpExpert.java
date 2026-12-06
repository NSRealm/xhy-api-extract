package com.shy.db.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.*;

@Table(name = "`xhy_sign_up_expert`")
public class XhySignUpExpert implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`su_id`")
    private Long suId;
    @Column(name = "`expert_id`")
    private Long expertId;
    /**
     * 专家本次承担的任务
     */
    @Column(name = "`expert_task`")
    private String expertTask;
    /**
     * 劳务费用事项
     */
    @Column(name = "`labor_fee_item`")
    private String laborFeeItem;
    /**
     * 发放劳务费
     */
    @Column(name = "`labor_amount`")
    private BigDecimal laborAmount;
    /**
     * 实发金额
     */
    @Column(name = "`actual_amount`")
    private BigDecimal actualAmount;
    @Column(name = "`signature_url`")
    private String signatureUrl;
    @Column(name = "`contract_background_url`")
    private String contractBackgroundUrl;
    @Column(name = "`signed_contract_url`")
    private String signedContractUrl;
    @Column(name = "`signed_contract_hash`")
    private String signedContractHash;
    @Column(name = "`contract_content`")
    private String contractContent;
    @Column(name = "`contract_signed_time`")
    private Date contractSignedTime;
    @Column(name = "`invoice_agency_id`")
    private Long invoiceAgencyId;
    @Column(name = "`sign_status`")
    private Boolean signStatus;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public XhySignUpExpert() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getSuId() {
        return this.suId;
    }

    public Long getExpertId() {
        return this.expertId;
    }

    /**
     * 专家本次承担的任务
     */
    public String getExpertTask() {
        return this.expertTask;
    }

    /**
     * 劳务费用事项
     */
    public String getLaborFeeItem() {
        return this.laborFeeItem;
    }

    /**
     * 发放劳务费
     */
    public BigDecimal getLaborAmount() {
        return this.laborAmount;
    }

    /**
     * 实发金额
     */
    public BigDecimal getActualAmount() {
        return this.actualAmount;
    }

    public String getSignatureUrl() {
        return this.signatureUrl;
    }

    public String getContractBackgroundUrl() {
        return this.contractBackgroundUrl;
    }

    public String getSignedContractUrl() {
        return this.signedContractUrl;
    }

    public String getSignedContractHash() {
        return this.signedContractHash;
    }

    public String getContractContent() {
        return this.contractContent;
    }

    public Date getContractSignedTime() {
        return this.contractSignedTime;
    }

    public Long getInvoiceAgencyId() {
        return this.invoiceAgencyId;
    }

    public Boolean getSignStatus() {
        return this.signStatus;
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

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setSuId(final Long suId) {
        this.suId = suId;
    }

    public void setExpertId(final Long expertId) {
        this.expertId = expertId;
    }

    /**
     * 专家本次承担的任务
     */
    public void setExpertTask(final String expertTask) {
        this.expertTask = expertTask;
    }

    /**
     * 劳务费用事项
     */
    public void setLaborFeeItem(final String laborFeeItem) {
        this.laborFeeItem = laborFeeItem;
    }

    /**
     * 发放劳务费
     */
    public void setLaborAmount(final BigDecimal laborAmount) {
        this.laborAmount = laborAmount;
    }

    /**
     * 实发金额
     */
    public void setActualAmount(final BigDecimal actualAmount) {
        this.actualAmount = actualAmount;
    }

    public void setSignatureUrl(final String signatureUrl) {
        this.signatureUrl = signatureUrl;
    }

    public void setContractBackgroundUrl(final String contractBackgroundUrl) {
        this.contractBackgroundUrl = contractBackgroundUrl;
    }

    public void setSignedContractUrl(final String signedContractUrl) {
        this.signedContractUrl = signedContractUrl;
    }

    public void setSignedContractHash(final String signedContractHash) {
        this.signedContractHash = signedContractHash;
    }

    public void setContractContent(final String contractContent) {
        this.contractContent = contractContent;
    }

    public void setContractSignedTime(final Date contractSignedTime) {
        this.contractSignedTime = contractSignedTime;
    }

    public void setInvoiceAgencyId(final Long invoiceAgencyId) {
        this.invoiceAgencyId = invoiceAgencyId;
    }

    public void setSignStatus(final Boolean signStatus) {
        this.signStatus = signStatus;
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

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhySignUpExpert)) return false;
        final XhySignUpExpert other = (XhySignUpExpert) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$suId = this.getSuId();
        final Object other$suId = other.getSuId();
        if (this$suId == null ? other$suId != null : !this$suId.equals(other$suId)) return false;
        final Object this$expertId = this.getExpertId();
        final Object other$expertId = other.getExpertId();
        if (this$expertId == null ? other$expertId != null : !this$expertId.equals(other$expertId)) return false;
        final Object this$invoiceAgencyId = this.getInvoiceAgencyId();
        final Object other$invoiceAgencyId = other.getInvoiceAgencyId();
        if (this$invoiceAgencyId == null ? other$invoiceAgencyId != null : !this$invoiceAgencyId.equals(other$invoiceAgencyId)) return false;
        final Object this$signStatus = this.getSignStatus();
        final Object other$signStatus = other.getSignStatus();
        if (this$signStatus == null ? other$signStatus != null : !this$signStatus.equals(other$signStatus)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$expertTask = this.getExpertTask();
        final Object other$expertTask = other.getExpertTask();
        if (this$expertTask == null ? other$expertTask != null : !this$expertTask.equals(other$expertTask)) return false;
        final Object this$laborFeeItem = this.getLaborFeeItem();
        final Object other$laborFeeItem = other.getLaborFeeItem();
        if (this$laborFeeItem == null ? other$laborFeeItem != null : !this$laborFeeItem.equals(other$laborFeeItem)) return false;
        final Object this$laborAmount = this.getLaborAmount();
        final Object other$laborAmount = other.getLaborAmount();
        if (this$laborAmount == null ? other$laborAmount != null : !this$laborAmount.equals(other$laborAmount)) return false;
        final Object this$actualAmount = this.getActualAmount();
        final Object other$actualAmount = other.getActualAmount();
        if (this$actualAmount == null ? other$actualAmount != null : !this$actualAmount.equals(other$actualAmount)) return false;
        final Object this$signatureUrl = this.getSignatureUrl();
        final Object other$signatureUrl = other.getSignatureUrl();
        if (this$signatureUrl == null ? other$signatureUrl != null : !this$signatureUrl.equals(other$signatureUrl)) return false;
        final Object this$contractBackgroundUrl = this.getContractBackgroundUrl();
        final Object other$contractBackgroundUrl = other.getContractBackgroundUrl();
        if (this$contractBackgroundUrl == null ? other$contractBackgroundUrl != null : !this$contractBackgroundUrl.equals(other$contractBackgroundUrl)) return false;
        final Object this$signedContractUrl = this.getSignedContractUrl();
        final Object other$signedContractUrl = other.getSignedContractUrl();
        if (this$signedContractUrl == null ? other$signedContractUrl != null : !this$signedContractUrl.equals(other$signedContractUrl)) return false;
        final Object this$signedContractHash = this.getSignedContractHash();
        final Object other$signedContractHash = other.getSignedContractHash();
        if (this$signedContractHash == null ? other$signedContractHash != null : !this$signedContractHash.equals(other$signedContractHash)) return false;
        final Object this$contractContent = this.getContractContent();
        final Object other$contractContent = other.getContractContent();
        if (this$contractContent == null ? other$contractContent != null : !this$contractContent.equals(other$contractContent)) return false;
        final Object this$contractSignedTime = this.getContractSignedTime();
        final Object other$contractSignedTime = other.getContractSignedTime();
        if (this$contractSignedTime == null ? other$contractSignedTime != null : !this$contractSignedTime.equals(other$contractSignedTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhySignUpExpert;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $suId = this.getSuId();
        result = result * PRIME + ($suId == null ? 43 : $suId.hashCode());
        final Object $expertId = this.getExpertId();
        result = result * PRIME + ($expertId == null ? 43 : $expertId.hashCode());
        final Object $invoiceAgencyId = this.getInvoiceAgencyId();
        result = result * PRIME + ($invoiceAgencyId == null ? 43 : $invoiceAgencyId.hashCode());
        final Object $signStatus = this.getSignStatus();
        result = result * PRIME + ($signStatus == null ? 43 : $signStatus.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $expertTask = this.getExpertTask();
        result = result * PRIME + ($expertTask == null ? 43 : $expertTask.hashCode());
        final Object $laborFeeItem = this.getLaborFeeItem();
        result = result * PRIME + ($laborFeeItem == null ? 43 : $laborFeeItem.hashCode());
        final Object $laborAmount = this.getLaborAmount();
        result = result * PRIME + ($laborAmount == null ? 43 : $laborAmount.hashCode());
        final Object $actualAmount = this.getActualAmount();
        result = result * PRIME + ($actualAmount == null ? 43 : $actualAmount.hashCode());
        final Object $signatureUrl = this.getSignatureUrl();
        result = result * PRIME + ($signatureUrl == null ? 43 : $signatureUrl.hashCode());
        final Object $contractBackgroundUrl = this.getContractBackgroundUrl();
        result = result * PRIME + ($contractBackgroundUrl == null ? 43 : $contractBackgroundUrl.hashCode());
        final Object $signedContractUrl = this.getSignedContractUrl();
        result = result * PRIME + ($signedContractUrl == null ? 43 : $signedContractUrl.hashCode());
        final Object $signedContractHash = this.getSignedContractHash();
        result = result * PRIME + ($signedContractHash == null ? 43 : $signedContractHash.hashCode());
        final Object $contractContent = this.getContractContent();
        result = result * PRIME + ($contractContent == null ? 43 : $contractContent.hashCode());
        final Object $contractSignedTime = this.getContractSignedTime();
        result = result * PRIME + ($contractSignedTime == null ? 43 : $contractSignedTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhySignUpExpert(id=" + this.getId() + ", shId=" + this.getShId() + ", suId=" + this.getSuId() + ", expertId=" + this.getExpertId() + ", expertTask=" + this.getExpertTask() + ", laborFeeItem=" + this.getLaborFeeItem() + ", laborAmount=" + this.getLaborAmount() + ", actualAmount=" + this.getActualAmount() + ", signatureUrl=" + this.getSignatureUrl() + ", contractBackgroundUrl=" + this.getContractBackgroundUrl() + ", signedContractUrl=" + this.getSignedContractUrl() + ", signedContractHash=" + this.getSignedContractHash() + ", contractContent=" + this.getContractContent() + ", contractSignedTime=" + this.getContractSignedTime() + ", invoiceAgencyId=" + this.getInvoiceAgencyId() + ", signStatus=" + this.getSignStatus() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
