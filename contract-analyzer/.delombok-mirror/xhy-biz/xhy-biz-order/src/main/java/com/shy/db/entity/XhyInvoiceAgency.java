package com.shy.db.entity;

import cn.hutool.json.JSONObject;
import com.shy.common.util.Valid;
import tk.mybatis.mapper.annotation.ColumnType;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.List;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Table(name = "`xhy_invoice_agency`")
public class XhyInvoiceAgency implements Serializable {
    @Id
    @Column(name = "`id`")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 事项名称，例如活动名称
     */
    @Column(name = "`matter_name`")
    private String matterName;
    /**
     * 来源类型：1活动专家
     */
    @Column(name = "`source_type`")
    private Integer sourceType;
    /**
     * 来源业务ID，本期为活动ID
     */
    @Column(name = "`source_id`")
    private Long sourceId;
    /**
     * 活动专家记录ID，专家流程业务唯一
     */
    @Column(name = "`sign_up_expert_id`")
    private Long signUpExpertId;
    /**
     * 费用名称
     */
    @Column(name = "`fee_name`")
    @NotBlank(groups = {Valid.Create.class}, message = "费用名称不能为空")
    private String feeName;
    /**
     * 代开人userId
     */
    @Column(name = "`user_id`")
    private Long userId;
    /**
     * 银行卡号
     */
    @Column(name = "`bank_no`")
    private String bankNo;
    /**
     * 开户行
     */
    @Column(name = "`bank`")
    private String bank;
    /**
     * 业务合同
     */
    @Column(name = "`business_contract`")
    private String businessContract;
    /**
     * 开票金额
     */
    @Column(name = "`amount`")
    @NotNull(groups = {Valid.Create.class}, message = "amount can\'t be null!")
    private BigDecimal amount;
    /**
     * 税额
     */
    @Column(name = "`tax_fee`")
    private BigDecimal taxFee;
    /**
     * 开票状态 0未处理 1拟稿中 3待授权 4待审核 5审核不通过 6待缴款 7待开具
     * 8已开具 9已作废 10已冲红 11代理人导入中 12处理中 13提交失败 14审核同意 15需补正
     */
    @Column(name = "`invoice_status`")
    private Integer invoiceStatus;
    /**
     * 发票请求流水号，用于提交代开
     */
    @Column(name = "`request_id`")
    private String requestId;
    /**
     * 发票请求流水号，用于提交代开
     */
    @Column(name = "`proof_files`")
    private String proofFiles;
    /**
     * 税局请求流水号，用于发起支付
     */
    @Column(name = "`tax_request_id`")
    private String taxRequestId;
    /**
     * 电子税票号码，用于查询支付状态
     */
    @Column(name = "`e_tax_no`")
    private String eTaxNo;
    /**
     * 发票图片地址
     */
    @Column(name = "`invoice_img`")
    private String invoiceImg;
    /**
     * 税局登录时间
     */
    @Column(name = "`login_time`")
    private Date loginTime;
    /**
     * 申请代开的时间
     */
    @Column(name = "`apply_time`")
    private Date applyTime;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    @NotBlank(groups = {Valid.Create.class}, message = "username can\'t be null!")
    private String username;
    @Transient
    @NotBlank(groups = {Valid.Create.class}, message = "mobile can\'t be null!")
    private String mobile;
    @Transient
    @NotBlank(groups = {Valid.Create.class}, message = "idCard can\'t be null!")
    private String idCard;
    @Transient
    private String companyName;
    @Transient
    private String companyJob;
    @Transient
    private String idCardPicFront;
    @Transient
    private String idCardPicBack;
    @Transient
    private BigDecimal taxRate;
    @Transient
    private Boolean notifyUser;
    private static final long serialVersionUID = 1L;

    public BigDecimal getTaxAmount() {
        if (amount == null || taxRate == null) {
            return null;
        }
        //计算税额 税额 = 含税金额 * 税率 / (1 + 税率)
        BigDecimal numerator = amount.multiply(taxRate);
        BigDecimal denominator = taxRate.add(BigDecimal.valueOf(1));
        return numerator.divide(denominator, 2, RoundingMode.HALF_EVEN);
    }

    public XhyInvoiceAgency() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 事项名称，例如活动名称
     */
    public String getMatterName() {
        return this.matterName;
    }

    /**
     * 来源类型：1活动专家
     */
    public Integer getSourceType() {
        return this.sourceType;
    }

    /**
     * 来源业务ID，本期为活动ID
     */
    public Long getSourceId() {
        return this.sourceId;
    }

    /**
     * 活动专家记录ID，专家流程业务唯一
     */
    public Long getSignUpExpertId() {
        return this.signUpExpertId;
    }

    /**
     * 费用名称
     */
    public String getFeeName() {
        return this.feeName;
    }

    /**
     * 代开人userId
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 银行卡号
     */
    public String getBankNo() {
        return this.bankNo;
    }

    /**
     * 开户行
     */
    public String getBank() {
        return this.bank;
    }

    /**
     * 业务合同
     */
    public String getBusinessContract() {
        return this.businessContract;
    }

    /**
     * 开票金额
     */
    public BigDecimal getAmount() {
        return this.amount;
    }

    /**
     * 税额
     */
    public BigDecimal getTaxFee() {
        return this.taxFee;
    }

    /**
     * 开票状态 0未处理 1拟稿中 3待授权 4待审核 5审核不通过 6待缴款 7待开具
     * 8已开具 9已作废 10已冲红 11代理人导入中 12处理中 13提交失败 14审核同意 15需补正
     */
    public Integer getInvoiceStatus() {
        return this.invoiceStatus;
    }

    /**
     * 发票请求流水号，用于提交代开
     */
    public String getRequestId() {
        return this.requestId;
    }

    /**
     * 发票请求流水号，用于提交代开
     */
    public String getProofFiles() {
        return this.proofFiles;
    }

    /**
     * 税局请求流水号，用于发起支付
     */
    public String getTaxRequestId() {
        return this.taxRequestId;
    }

    /**
     * 电子税票号码，用于查询支付状态
     */
    public String getETaxNo() {
        return this.eTaxNo;
    }

    /**
     * 发票图片地址
     */
    public String getInvoiceImg() {
        return this.invoiceImg;
    }

    /**
     * 税局登录时间
     */
    public Date getLoginTime() {
        return this.loginTime;
    }

    /**
     * 申请代开的时间
     */
    public Date getApplyTime() {
        return this.applyTime;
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

    public String getUsername() {
        return this.username;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getIdCard() {
        return this.idCard;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getIdCardPicFront() {
        return this.idCardPicFront;
    }

    public String getIdCardPicBack() {
        return this.idCardPicBack;
    }

    public BigDecimal getTaxRate() {
        return this.taxRate;
    }

    public Boolean getNotifyUser() {
        return this.notifyUser;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 事项名称，例如活动名称
     */
    public void setMatterName(final String matterName) {
        this.matterName = matterName;
    }

    /**
     * 来源类型：1活动专家
     */
    public void setSourceType(final Integer sourceType) {
        this.sourceType = sourceType;
    }

    /**
     * 来源业务ID，本期为活动ID
     */
    public void setSourceId(final Long sourceId) {
        this.sourceId = sourceId;
    }

    /**
     * 活动专家记录ID，专家流程业务唯一
     */
    public void setSignUpExpertId(final Long signUpExpertId) {
        this.signUpExpertId = signUpExpertId;
    }

    /**
     * 费用名称
     */
    public void setFeeName(final String feeName) {
        this.feeName = feeName;
    }

    /**
     * 代开人userId
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 银行卡号
     */
    public void setBankNo(final String bankNo) {
        this.bankNo = bankNo;
    }

    /**
     * 开户行
     */
    public void setBank(final String bank) {
        this.bank = bank;
    }

    /**
     * 业务合同
     */
    public void setBusinessContract(final String businessContract) {
        this.businessContract = businessContract;
    }

    /**
     * 开票金额
     */
    public void setAmount(final BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * 税额
     */
    public void setTaxFee(final BigDecimal taxFee) {
        this.taxFee = taxFee;
    }

    /**
     * 开票状态 0未处理 1拟稿中 3待授权 4待审核 5审核不通过 6待缴款 7待开具
     * 8已开具 9已作废 10已冲红 11代理人导入中 12处理中 13提交失败 14审核同意 15需补正
     */
    public void setInvoiceStatus(final Integer invoiceStatus) {
        this.invoiceStatus = invoiceStatus;
    }

    /**
     * 发票请求流水号，用于提交代开
     */
    public void setRequestId(final String requestId) {
        this.requestId = requestId;
    }

    /**
     * 发票请求流水号，用于提交代开
     */
    public void setProofFiles(final String proofFiles) {
        this.proofFiles = proofFiles;
    }

    /**
     * 税局请求流水号，用于发起支付
     */
    public void setTaxRequestId(final String taxRequestId) {
        this.taxRequestId = taxRequestId;
    }

    /**
     * 电子税票号码，用于查询支付状态
     */
    public void setETaxNo(final String eTaxNo) {
        this.eTaxNo = eTaxNo;
    }

    /**
     * 发票图片地址
     */
    public void setInvoiceImg(final String invoiceImg) {
        this.invoiceImg = invoiceImg;
    }

    /**
     * 税局登录时间
     */
    public void setLoginTime(final Date loginTime) {
        this.loginTime = loginTime;
    }

    /**
     * 申请代开的时间
     */
    public void setApplyTime(final Date applyTime) {
        this.applyTime = applyTime;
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

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setIdCard(final String idCard) {
        this.idCard = idCard;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setIdCardPicFront(final String idCardPicFront) {
        this.idCardPicFront = idCardPicFront;
    }

    public void setIdCardPicBack(final String idCardPicBack) {
        this.idCardPicBack = idCardPicBack;
    }

    public void setTaxRate(final BigDecimal taxRate) {
        this.taxRate = taxRate;
    }

    public void setNotifyUser(final Boolean notifyUser) {
        this.notifyUser = notifyUser;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyInvoiceAgency)) return false;
        final XhyInvoiceAgency other = (XhyInvoiceAgency) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$sourceType = this.getSourceType();
        final Object other$sourceType = other.getSourceType();
        if (this$sourceType == null ? other$sourceType != null : !this$sourceType.equals(other$sourceType)) return false;
        final Object this$sourceId = this.getSourceId();
        final Object other$sourceId = other.getSourceId();
        if (this$sourceId == null ? other$sourceId != null : !this$sourceId.equals(other$sourceId)) return false;
        final Object this$signUpExpertId = this.getSignUpExpertId();
        final Object other$signUpExpertId = other.getSignUpExpertId();
        if (this$signUpExpertId == null ? other$signUpExpertId != null : !this$signUpExpertId.equals(other$signUpExpertId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$invoiceStatus = this.getInvoiceStatus();
        final Object other$invoiceStatus = other.getInvoiceStatus();
        if (this$invoiceStatus == null ? other$invoiceStatus != null : !this$invoiceStatus.equals(other$invoiceStatus)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$notifyUser = this.getNotifyUser();
        final Object other$notifyUser = other.getNotifyUser();
        if (this$notifyUser == null ? other$notifyUser != null : !this$notifyUser.equals(other$notifyUser)) return false;
        final Object this$matterName = this.getMatterName();
        final Object other$matterName = other.getMatterName();
        if (this$matterName == null ? other$matterName != null : !this$matterName.equals(other$matterName)) return false;
        final Object this$feeName = this.getFeeName();
        final Object other$feeName = other.getFeeName();
        if (this$feeName == null ? other$feeName != null : !this$feeName.equals(other$feeName)) return false;
        final Object this$bankNo = this.getBankNo();
        final Object other$bankNo = other.getBankNo();
        if (this$bankNo == null ? other$bankNo != null : !this$bankNo.equals(other$bankNo)) return false;
        final Object this$bank = this.getBank();
        final Object other$bank = other.getBank();
        if (this$bank == null ? other$bank != null : !this$bank.equals(other$bank)) return false;
        final Object this$businessContract = this.getBusinessContract();
        final Object other$businessContract = other.getBusinessContract();
        if (this$businessContract == null ? other$businessContract != null : !this$businessContract.equals(other$businessContract)) return false;
        final Object this$amount = this.getAmount();
        final Object other$amount = other.getAmount();
        if (this$amount == null ? other$amount != null : !this$amount.equals(other$amount)) return false;
        final Object this$taxFee = this.getTaxFee();
        final Object other$taxFee = other.getTaxFee();
        if (this$taxFee == null ? other$taxFee != null : !this$taxFee.equals(other$taxFee)) return false;
        final Object this$requestId = this.getRequestId();
        final Object other$requestId = other.getRequestId();
        if (this$requestId == null ? other$requestId != null : !this$requestId.equals(other$requestId)) return false;
        final Object this$proofFiles = this.getProofFiles();
        final Object other$proofFiles = other.getProofFiles();
        if (this$proofFiles == null ? other$proofFiles != null : !this$proofFiles.equals(other$proofFiles)) return false;
        final Object this$taxRequestId = this.getTaxRequestId();
        final Object other$taxRequestId = other.getTaxRequestId();
        if (this$taxRequestId == null ? other$taxRequestId != null : !this$taxRequestId.equals(other$taxRequestId)) return false;
        final Object this$eTaxNo = this.getETaxNo();
        final Object other$eTaxNo = other.getETaxNo();
        if (this$eTaxNo == null ? other$eTaxNo != null : !this$eTaxNo.equals(other$eTaxNo)) return false;
        final Object this$invoiceImg = this.getInvoiceImg();
        final Object other$invoiceImg = other.getInvoiceImg();
        if (this$invoiceImg == null ? other$invoiceImg != null : !this$invoiceImg.equals(other$invoiceImg)) return false;
        final Object this$loginTime = this.getLoginTime();
        final Object other$loginTime = other.getLoginTime();
        if (this$loginTime == null ? other$loginTime != null : !this$loginTime.equals(other$loginTime)) return false;
        final Object this$applyTime = this.getApplyTime();
        final Object other$applyTime = other.getApplyTime();
        if (this$applyTime == null ? other$applyTime != null : !this$applyTime.equals(other$applyTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$idCard = this.getIdCard();
        final Object other$idCard = other.getIdCard();
        if (this$idCard == null ? other$idCard != null : !this$idCard.equals(other$idCard)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$idCardPicFront = this.getIdCardPicFront();
        final Object other$idCardPicFront = other.getIdCardPicFront();
        if (this$idCardPicFront == null ? other$idCardPicFront != null : !this$idCardPicFront.equals(other$idCardPicFront)) return false;
        final Object this$idCardPicBack = this.getIdCardPicBack();
        final Object other$idCardPicBack = other.getIdCardPicBack();
        if (this$idCardPicBack == null ? other$idCardPicBack != null : !this$idCardPicBack.equals(other$idCardPicBack)) return false;
        final Object this$taxRate = this.getTaxRate();
        final Object other$taxRate = other.getTaxRate();
        if (this$taxRate == null ? other$taxRate != null : !this$taxRate.equals(other$taxRate)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyInvoiceAgency;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $sourceType = this.getSourceType();
        result = result * PRIME + ($sourceType == null ? 43 : $sourceType.hashCode());
        final Object $sourceId = this.getSourceId();
        result = result * PRIME + ($sourceId == null ? 43 : $sourceId.hashCode());
        final Object $signUpExpertId = this.getSignUpExpertId();
        result = result * PRIME + ($signUpExpertId == null ? 43 : $signUpExpertId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $invoiceStatus = this.getInvoiceStatus();
        result = result * PRIME + ($invoiceStatus == null ? 43 : $invoiceStatus.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $notifyUser = this.getNotifyUser();
        result = result * PRIME + ($notifyUser == null ? 43 : $notifyUser.hashCode());
        final Object $matterName = this.getMatterName();
        result = result * PRIME + ($matterName == null ? 43 : $matterName.hashCode());
        final Object $feeName = this.getFeeName();
        result = result * PRIME + ($feeName == null ? 43 : $feeName.hashCode());
        final Object $bankNo = this.getBankNo();
        result = result * PRIME + ($bankNo == null ? 43 : $bankNo.hashCode());
        final Object $bank = this.getBank();
        result = result * PRIME + ($bank == null ? 43 : $bank.hashCode());
        final Object $businessContract = this.getBusinessContract();
        result = result * PRIME + ($businessContract == null ? 43 : $businessContract.hashCode());
        final Object $amount = this.getAmount();
        result = result * PRIME + ($amount == null ? 43 : $amount.hashCode());
        final Object $taxFee = this.getTaxFee();
        result = result * PRIME + ($taxFee == null ? 43 : $taxFee.hashCode());
        final Object $requestId = this.getRequestId();
        result = result * PRIME + ($requestId == null ? 43 : $requestId.hashCode());
        final Object $proofFiles = this.getProofFiles();
        result = result * PRIME + ($proofFiles == null ? 43 : $proofFiles.hashCode());
        final Object $taxRequestId = this.getTaxRequestId();
        result = result * PRIME + ($taxRequestId == null ? 43 : $taxRequestId.hashCode());
        final Object $eTaxNo = this.getETaxNo();
        result = result * PRIME + ($eTaxNo == null ? 43 : $eTaxNo.hashCode());
        final Object $invoiceImg = this.getInvoiceImg();
        result = result * PRIME + ($invoiceImg == null ? 43 : $invoiceImg.hashCode());
        final Object $loginTime = this.getLoginTime();
        result = result * PRIME + ($loginTime == null ? 43 : $loginTime.hashCode());
        final Object $applyTime = this.getApplyTime();
        result = result * PRIME + ($applyTime == null ? 43 : $applyTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $idCard = this.getIdCard();
        result = result * PRIME + ($idCard == null ? 43 : $idCard.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $idCardPicFront = this.getIdCardPicFront();
        result = result * PRIME + ($idCardPicFront == null ? 43 : $idCardPicFront.hashCode());
        final Object $idCardPicBack = this.getIdCardPicBack();
        result = result * PRIME + ($idCardPicBack == null ? 43 : $idCardPicBack.hashCode());
        final Object $taxRate = this.getTaxRate();
        result = result * PRIME + ($taxRate == null ? 43 : $taxRate.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyInvoiceAgency(id=" + this.getId() + ", shId=" + this.getShId() + ", matterName=" + this.getMatterName() + ", sourceType=" + this.getSourceType() + ", sourceId=" + this.getSourceId() + ", signUpExpertId=" + this.getSignUpExpertId() + ", feeName=" + this.getFeeName() + ", userId=" + this.getUserId() + ", bankNo=" + this.getBankNo() + ", bank=" + this.getBank() + ", businessContract=" + this.getBusinessContract() + ", amount=" + this.getAmount() + ", taxFee=" + this.getTaxFee() + ", invoiceStatus=" + this.getInvoiceStatus() + ", requestId=" + this.getRequestId() + ", proofFiles=" + this.getProofFiles() + ", taxRequestId=" + this.getTaxRequestId() + ", eTaxNo=" + this.getETaxNo() + ", invoiceImg=" + this.getInvoiceImg() + ", loginTime=" + this.getLoginTime() + ", applyTime=" + this.getApplyTime() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", username=" + this.getUsername() + ", mobile=" + this.getMobile() + ", idCard=" + this.getIdCard() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", idCardPicFront=" + this.getIdCardPicFront() + ", idCardPicBack=" + this.getIdCardPicBack() + ", taxRate=" + this.getTaxRate() + ", notifyUser=" + this.getNotifyUser() + ")";
    }
}
