package com.shy.db.vo;

import cn.hutool.core.date.DateUtil;
import com.shy.common.annotation.Desensitization;
import com.shy.common.enums.DesensitizationTypeEnum;
import java.math.BigDecimal;
import java.util.Date;

public class ZpMemShipNotifyList {
    private Integer membershipId;
    private Integer payId;
    private String username;
    private String jobName;
    /**
     * 缴费模式 1按年 2按届 3终身
     */
    private Integer feeType;
    /**
     * 多年缴费模式的缴费年限
     */
    private Integer payYear;
    /**
     * 通用角色码
     */
    private Integer roleCode;
    /**
     * 缴费模式
     */
    private Integer memberModel;
    private Date createTime;
    private BigDecimal totalFee;
    /**
     * 明细原始实缴，编辑回显不能使用按年度筛选折算的展示金额。
     */
    private BigDecimal originalPayment;
    /**
     * 是否补缴会费：1 是（如会员等级变更补差价），0 否
     */
    private Integer supplementFee;
    private String memberFeeTermType;
    private String memberFeeOptionKey;
    private Integer memberFeePayYear;
    private Integer payYears;
    private BigDecimal membershipFees;
    private String companyName;
    private String companyJob;
    @Desensitization(DesensitizationTypeEnum.MOBILE_PHONE)
    private String mobile;
    private Integer payType;
    private String transactionId;
    private Integer refundStatus;
    private Integer payStatus;
    private Long userId;
    private Long invoiceId;
    private Long memberId;
    private Integer noticeTimes;
    private Date startTime;
    private Date endTime;
    /**
     * 会员当前有效期至
     */
    private Date payedTo;
    /**
     * 有效期至（更新会员到期时间）
     */
    private Date effectiveTime;
    private Date expireTime;
    private String paymentYear;
    private Integer invoice;
    private Integer jobId;
    private String note;
    private String customFee;
    private String memberNo;
    private BigDecimal exportMembershipFees;
    private Integer auditStatus;
    private Integer branchId;
    /**
     * 会员类型 1个人会员 2企业会员 3团体会员
     */
    private Integer memberType;
    /**
     * 所属专委会名称 用,隔开
     */
    private String committeeNames;
    /**
     * 所属分支机构名称
     */
    private String branchName;

    public Integer getStartYear() {
        return DateUtil.year(this.startTime);
    }

    public Integer getEndYear() {
        return DateUtil.year(this.endTime);
    }

    public ZpMemShipNotifyList() {
    }

    public Integer getMembershipId() {
        return this.membershipId;
    }

    public Integer getPayId() {
        return this.payId;
    }

    public String getUsername() {
        return this.username;
    }

    public String getJobName() {
        return this.jobName;
    }

    /**
     * 缴费模式 1按年 2按届 3终身
     */
    public Integer getFeeType() {
        return this.feeType;
    }

    /**
     * 多年缴费模式的缴费年限
     */
    public Integer getPayYear() {
        return this.payYear;
    }

    /**
     * 通用角色码
     */
    public Integer getRoleCode() {
        return this.roleCode;
    }

    /**
     * 缴费模式
     */
    public Integer getMemberModel() {
        return this.memberModel;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public BigDecimal getTotalFee() {
        return this.totalFee;
    }

    /**
     * 明细原始实缴，编辑回显不能使用按年度筛选折算的展示金额。
     */
    public BigDecimal getOriginalPayment() {
        return this.originalPayment;
    }

    /**
     * 是否补缴会费：1 是（如会员等级变更补差价），0 否
     */
    public Integer getSupplementFee() {
        return this.supplementFee;
    }

    public String getMemberFeeTermType() {
        return this.memberFeeTermType;
    }

    public String getMemberFeeOptionKey() {
        return this.memberFeeOptionKey;
    }

    public Integer getMemberFeePayYear() {
        return this.memberFeePayYear;
    }

    public Integer getPayYears() {
        return this.payYears;
    }

    public BigDecimal getMembershipFees() {
        return this.membershipFees;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getMobile() {
        return this.mobile;
    }

    public Integer getPayType() {
        return this.payType;
    }

    public String getTransactionId() {
        return this.transactionId;
    }

    public Integer getRefundStatus() {
        return this.refundStatus;
    }

    public Integer getPayStatus() {
        return this.payStatus;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getInvoiceId() {
        return this.invoiceId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Integer getNoticeTimes() {
        return this.noticeTimes;
    }

    public Date getStartTime() {
        return this.startTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    /**
     * 会员当前有效期至
     */
    public Date getPayedTo() {
        return this.payedTo;
    }

    /**
     * 有效期至（更新会员到期时间）
     */
    public Date getEffectiveTime() {
        return this.effectiveTime;
    }

    public Date getExpireTime() {
        return this.expireTime;
    }

    public String getPaymentYear() {
        return this.paymentYear;
    }

    public Integer getInvoice() {
        return this.invoice;
    }

    public Integer getJobId() {
        return this.jobId;
    }

    public String getNote() {
        return this.note;
    }

    public String getCustomFee() {
        return this.customFee;
    }

    public String getMemberNo() {
        return this.memberNo;
    }

    public BigDecimal getExportMembershipFees() {
        return this.exportMembershipFees;
    }

    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    /**
     * 会员类型 1个人会员 2企业会员 3团体会员
     */
    public Integer getMemberType() {
        return this.memberType;
    }

    /**
     * 所属专委会名称 用,隔开
     */
    public String getCommitteeNames() {
        return this.committeeNames;
    }

    /**
     * 所属分支机构名称
     */
    public String getBranchName() {
        return this.branchName;
    }

    public void setMembershipId(final Integer membershipId) {
        this.membershipId = membershipId;
    }

    public void setPayId(final Integer payId) {
        this.payId = payId;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    /**
     * 缴费模式 1按年 2按届 3终身
     */
    public void setFeeType(final Integer feeType) {
        this.feeType = feeType;
    }

    /**
     * 多年缴费模式的缴费年限
     */
    public void setPayYear(final Integer payYear) {
        this.payYear = payYear;
    }

    /**
     * 通用角色码
     */
    public void setRoleCode(final Integer roleCode) {
        this.roleCode = roleCode;
    }

    /**
     * 缴费模式
     */
    public void setMemberModel(final Integer memberModel) {
        this.memberModel = memberModel;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setTotalFee(final BigDecimal totalFee) {
        this.totalFee = totalFee;
    }

    /**
     * 明细原始实缴，编辑回显不能使用按年度筛选折算的展示金额。
     */
    public void setOriginalPayment(final BigDecimal originalPayment) {
        this.originalPayment = originalPayment;
    }

    /**
     * 是否补缴会费：1 是（如会员等级变更补差价），0 否
     */
    public void setSupplementFee(final Integer supplementFee) {
        this.supplementFee = supplementFee;
    }

    public void setMemberFeeTermType(final String memberFeeTermType) {
        this.memberFeeTermType = memberFeeTermType;
    }

    public void setMemberFeeOptionKey(final String memberFeeOptionKey) {
        this.memberFeeOptionKey = memberFeeOptionKey;
    }

    public void setMemberFeePayYear(final Integer memberFeePayYear) {
        this.memberFeePayYear = memberFeePayYear;
    }

    public void setPayYears(final Integer payYears) {
        this.payYears = payYears;
    }

    public void setMembershipFees(final BigDecimal membershipFees) {
        this.membershipFees = membershipFees;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setPayType(final Integer payType) {
        this.payType = payType;
    }

    public void setTransactionId(final String transactionId) {
        this.transactionId = transactionId;
    }

    public void setRefundStatus(final Integer refundStatus) {
        this.refundStatus = refundStatus;
    }

    public void setPayStatus(final Integer payStatus) {
        this.payStatus = payStatus;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setInvoiceId(final Long invoiceId) {
        this.invoiceId = invoiceId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setNoticeTimes(final Integer noticeTimes) {
        this.noticeTimes = noticeTimes;
    }

    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    /**
     * 会员当前有效期至
     */
    public void setPayedTo(final Date payedTo) {
        this.payedTo = payedTo;
    }

    /**
     * 有效期至（更新会员到期时间）
     */
    public void setEffectiveTime(final Date effectiveTime) {
        this.effectiveTime = effectiveTime;
    }

    public void setExpireTime(final Date expireTime) {
        this.expireTime = expireTime;
    }

    public void setPaymentYear(final String paymentYear) {
        this.paymentYear = paymentYear;
    }

    public void setInvoice(final Integer invoice) {
        this.invoice = invoice;
    }

    public void setJobId(final Integer jobId) {
        this.jobId = jobId;
    }

    public void setNote(final String note) {
        this.note = note;
    }

    public void setCustomFee(final String customFee) {
        this.customFee = customFee;
    }

    public void setMemberNo(final String memberNo) {
        this.memberNo = memberNo;
    }

    public void setExportMembershipFees(final BigDecimal exportMembershipFees) {
        this.exportMembershipFees = exportMembershipFees;
    }

    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    /**
     * 会员类型 1个人会员 2企业会员 3团体会员
     */
    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    /**
     * 所属专委会名称 用,隔开
     */
    public void setCommitteeNames(final String committeeNames) {
        this.committeeNames = committeeNames;
    }

    /**
     * 所属分支机构名称
     */
    public void setBranchName(final String branchName) {
        this.branchName = branchName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpMemShipNotifyList)) return false;
        final ZpMemShipNotifyList other = (ZpMemShipNotifyList) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$membershipId = this.getMembershipId();
        final Object other$membershipId = other.getMembershipId();
        if (this$membershipId == null ? other$membershipId != null : !this$membershipId.equals(other$membershipId)) return false;
        final Object this$payId = this.getPayId();
        final Object other$payId = other.getPayId();
        if (this$payId == null ? other$payId != null : !this$payId.equals(other$payId)) return false;
        final Object this$feeType = this.getFeeType();
        final Object other$feeType = other.getFeeType();
        if (this$feeType == null ? other$feeType != null : !this$feeType.equals(other$feeType)) return false;
        final Object this$payYear = this.getPayYear();
        final Object other$payYear = other.getPayYear();
        if (this$payYear == null ? other$payYear != null : !this$payYear.equals(other$payYear)) return false;
        final Object this$roleCode = this.getRoleCode();
        final Object other$roleCode = other.getRoleCode();
        if (this$roleCode == null ? other$roleCode != null : !this$roleCode.equals(other$roleCode)) return false;
        final Object this$memberModel = this.getMemberModel();
        final Object other$memberModel = other.getMemberModel();
        if (this$memberModel == null ? other$memberModel != null : !this$memberModel.equals(other$memberModel)) return false;
        final Object this$supplementFee = this.getSupplementFee();
        final Object other$supplementFee = other.getSupplementFee();
        if (this$supplementFee == null ? other$supplementFee != null : !this$supplementFee.equals(other$supplementFee)) return false;
        final Object this$memberFeePayYear = this.getMemberFeePayYear();
        final Object other$memberFeePayYear = other.getMemberFeePayYear();
        if (this$memberFeePayYear == null ? other$memberFeePayYear != null : !this$memberFeePayYear.equals(other$memberFeePayYear)) return false;
        final Object this$payYears = this.getPayYears();
        final Object other$payYears = other.getPayYears();
        if (this$payYears == null ? other$payYears != null : !this$payYears.equals(other$payYears)) return false;
        final Object this$payType = this.getPayType();
        final Object other$payType = other.getPayType();
        if (this$payType == null ? other$payType != null : !this$payType.equals(other$payType)) return false;
        final Object this$refundStatus = this.getRefundStatus();
        final Object other$refundStatus = other.getRefundStatus();
        if (this$refundStatus == null ? other$refundStatus != null : !this$refundStatus.equals(other$refundStatus)) return false;
        final Object this$payStatus = this.getPayStatus();
        final Object other$payStatus = other.getPayStatus();
        if (this$payStatus == null ? other$payStatus != null : !this$payStatus.equals(other$payStatus)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$invoiceId = this.getInvoiceId();
        final Object other$invoiceId = other.getInvoiceId();
        if (this$invoiceId == null ? other$invoiceId != null : !this$invoiceId.equals(other$invoiceId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$noticeTimes = this.getNoticeTimes();
        final Object other$noticeTimes = other.getNoticeTimes();
        if (this$noticeTimes == null ? other$noticeTimes != null : !this$noticeTimes.equals(other$noticeTimes)) return false;
        final Object this$invoice = this.getInvoice();
        final Object other$invoice = other.getInvoice();
        if (this$invoice == null ? other$invoice != null : !this$invoice.equals(other$invoice)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$totalFee = this.getTotalFee();
        final Object other$totalFee = other.getTotalFee();
        if (this$totalFee == null ? other$totalFee != null : !this$totalFee.equals(other$totalFee)) return false;
        final Object this$originalPayment = this.getOriginalPayment();
        final Object other$originalPayment = other.getOriginalPayment();
        if (this$originalPayment == null ? other$originalPayment != null : !this$originalPayment.equals(other$originalPayment)) return false;
        final Object this$memberFeeTermType = this.getMemberFeeTermType();
        final Object other$memberFeeTermType = other.getMemberFeeTermType();
        if (this$memberFeeTermType == null ? other$memberFeeTermType != null : !this$memberFeeTermType.equals(other$memberFeeTermType)) return false;
        final Object this$memberFeeOptionKey = this.getMemberFeeOptionKey();
        final Object other$memberFeeOptionKey = other.getMemberFeeOptionKey();
        if (this$memberFeeOptionKey == null ? other$memberFeeOptionKey != null : !this$memberFeeOptionKey.equals(other$memberFeeOptionKey)) return false;
        final Object this$membershipFees = this.getMembershipFees();
        final Object other$membershipFees = other.getMembershipFees();
        if (this$membershipFees == null ? other$membershipFees != null : !this$membershipFees.equals(other$membershipFees)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$transactionId = this.getTransactionId();
        final Object other$transactionId = other.getTransactionId();
        if (this$transactionId == null ? other$transactionId != null : !this$transactionId.equals(other$transactionId)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$payedTo = this.getPayedTo();
        final Object other$payedTo = other.getPayedTo();
        if (this$payedTo == null ? other$payedTo != null : !this$payedTo.equals(other$payedTo)) return false;
        final Object this$effectiveTime = this.getEffectiveTime();
        final Object other$effectiveTime = other.getEffectiveTime();
        if (this$effectiveTime == null ? other$effectiveTime != null : !this$effectiveTime.equals(other$effectiveTime)) return false;
        final Object this$expireTime = this.getExpireTime();
        final Object other$expireTime = other.getExpireTime();
        if (this$expireTime == null ? other$expireTime != null : !this$expireTime.equals(other$expireTime)) return false;
        final Object this$paymentYear = this.getPaymentYear();
        final Object other$paymentYear = other.getPaymentYear();
        if (this$paymentYear == null ? other$paymentYear != null : !this$paymentYear.equals(other$paymentYear)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$customFee = this.getCustomFee();
        final Object other$customFee = other.getCustomFee();
        if (this$customFee == null ? other$customFee != null : !this$customFee.equals(other$customFee)) return false;
        final Object this$memberNo = this.getMemberNo();
        final Object other$memberNo = other.getMemberNo();
        if (this$memberNo == null ? other$memberNo != null : !this$memberNo.equals(other$memberNo)) return false;
        final Object this$exportMembershipFees = this.getExportMembershipFees();
        final Object other$exportMembershipFees = other.getExportMembershipFees();
        if (this$exportMembershipFees == null ? other$exportMembershipFees != null : !this$exportMembershipFees.equals(other$exportMembershipFees)) return false;
        final Object this$committeeNames = this.getCommitteeNames();
        final Object other$committeeNames = other.getCommitteeNames();
        if (this$committeeNames == null ? other$committeeNames != null : !this$committeeNames.equals(other$committeeNames)) return false;
        final Object this$branchName = this.getBranchName();
        final Object other$branchName = other.getBranchName();
        if (this$branchName == null ? other$branchName != null : !this$branchName.equals(other$branchName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpMemShipNotifyList;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $membershipId = this.getMembershipId();
        result = result * PRIME + ($membershipId == null ? 43 : $membershipId.hashCode());
        final Object $payId = this.getPayId();
        result = result * PRIME + ($payId == null ? 43 : $payId.hashCode());
        final Object $feeType = this.getFeeType();
        result = result * PRIME + ($feeType == null ? 43 : $feeType.hashCode());
        final Object $payYear = this.getPayYear();
        result = result * PRIME + ($payYear == null ? 43 : $payYear.hashCode());
        final Object $roleCode = this.getRoleCode();
        result = result * PRIME + ($roleCode == null ? 43 : $roleCode.hashCode());
        final Object $memberModel = this.getMemberModel();
        result = result * PRIME + ($memberModel == null ? 43 : $memberModel.hashCode());
        final Object $supplementFee = this.getSupplementFee();
        result = result * PRIME + ($supplementFee == null ? 43 : $supplementFee.hashCode());
        final Object $memberFeePayYear = this.getMemberFeePayYear();
        result = result * PRIME + ($memberFeePayYear == null ? 43 : $memberFeePayYear.hashCode());
        final Object $payYears = this.getPayYears();
        result = result * PRIME + ($payYears == null ? 43 : $payYears.hashCode());
        final Object $payType = this.getPayType();
        result = result * PRIME + ($payType == null ? 43 : $payType.hashCode());
        final Object $refundStatus = this.getRefundStatus();
        result = result * PRIME + ($refundStatus == null ? 43 : $refundStatus.hashCode());
        final Object $payStatus = this.getPayStatus();
        result = result * PRIME + ($payStatus == null ? 43 : $payStatus.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $invoiceId = this.getInvoiceId();
        result = result * PRIME + ($invoiceId == null ? 43 : $invoiceId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $noticeTimes = this.getNoticeTimes();
        result = result * PRIME + ($noticeTimes == null ? 43 : $noticeTimes.hashCode());
        final Object $invoice = this.getInvoice();
        result = result * PRIME + ($invoice == null ? 43 : $invoice.hashCode());
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $totalFee = this.getTotalFee();
        result = result * PRIME + ($totalFee == null ? 43 : $totalFee.hashCode());
        final Object $originalPayment = this.getOriginalPayment();
        result = result * PRIME + ($originalPayment == null ? 43 : $originalPayment.hashCode());
        final Object $memberFeeTermType = this.getMemberFeeTermType();
        result = result * PRIME + ($memberFeeTermType == null ? 43 : $memberFeeTermType.hashCode());
        final Object $memberFeeOptionKey = this.getMemberFeeOptionKey();
        result = result * PRIME + ($memberFeeOptionKey == null ? 43 : $memberFeeOptionKey.hashCode());
        final Object $membershipFees = this.getMembershipFees();
        result = result * PRIME + ($membershipFees == null ? 43 : $membershipFees.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $transactionId = this.getTransactionId();
        result = result * PRIME + ($transactionId == null ? 43 : $transactionId.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $payedTo = this.getPayedTo();
        result = result * PRIME + ($payedTo == null ? 43 : $payedTo.hashCode());
        final Object $effectiveTime = this.getEffectiveTime();
        result = result * PRIME + ($effectiveTime == null ? 43 : $effectiveTime.hashCode());
        final Object $expireTime = this.getExpireTime();
        result = result * PRIME + ($expireTime == null ? 43 : $expireTime.hashCode());
        final Object $paymentYear = this.getPaymentYear();
        result = result * PRIME + ($paymentYear == null ? 43 : $paymentYear.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $customFee = this.getCustomFee();
        result = result * PRIME + ($customFee == null ? 43 : $customFee.hashCode());
        final Object $memberNo = this.getMemberNo();
        result = result * PRIME + ($memberNo == null ? 43 : $memberNo.hashCode());
        final Object $exportMembershipFees = this.getExportMembershipFees();
        result = result * PRIME + ($exportMembershipFees == null ? 43 : $exportMembershipFees.hashCode());
        final Object $committeeNames = this.getCommitteeNames();
        result = result * PRIME + ($committeeNames == null ? 43 : $committeeNames.hashCode());
        final Object $branchName = this.getBranchName();
        result = result * PRIME + ($branchName == null ? 43 : $branchName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpMemShipNotifyList(membershipId=" + this.getMembershipId() + ", payId=" + this.getPayId() + ", username=" + this.getUsername() + ", jobName=" + this.getJobName() + ", feeType=" + this.getFeeType() + ", payYear=" + this.getPayYear() + ", roleCode=" + this.getRoleCode() + ", memberModel=" + this.getMemberModel() + ", createTime=" + this.getCreateTime() + ", totalFee=" + this.getTotalFee() + ", originalPayment=" + this.getOriginalPayment() + ", supplementFee=" + this.getSupplementFee() + ", memberFeeTermType=" + this.getMemberFeeTermType() + ", memberFeeOptionKey=" + this.getMemberFeeOptionKey() + ", memberFeePayYear=" + this.getMemberFeePayYear() + ", payYears=" + this.getPayYears() + ", membershipFees=" + this.getMembershipFees() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", mobile=" + this.getMobile() + ", payType=" + this.getPayType() + ", transactionId=" + this.getTransactionId() + ", refundStatus=" + this.getRefundStatus() + ", payStatus=" + this.getPayStatus() + ", userId=" + this.getUserId() + ", invoiceId=" + this.getInvoiceId() + ", memberId=" + this.getMemberId() + ", noticeTimes=" + this.getNoticeTimes() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", payedTo=" + this.getPayedTo() + ", effectiveTime=" + this.getEffectiveTime() + ", expireTime=" + this.getExpireTime() + ", paymentYear=" + this.getPaymentYear() + ", invoice=" + this.getInvoice() + ", jobId=" + this.getJobId() + ", note=" + this.getNote() + ", customFee=" + this.getCustomFee() + ", memberNo=" + this.getMemberNo() + ", exportMembershipFees=" + this.getExportMembershipFees() + ", auditStatus=" + this.getAuditStatus() + ", branchId=" + this.getBranchId() + ", memberType=" + this.getMemberType() + ", committeeNames=" + this.getCommitteeNames() + ", branchName=" + this.getBranchName() + ")";
    }
}
