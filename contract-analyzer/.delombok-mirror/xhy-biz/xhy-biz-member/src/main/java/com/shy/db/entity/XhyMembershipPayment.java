package com.shy.db.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.*;

@Table(name = "`xhy_membership_payment`")
public class XhyMembershipPayment implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`member_id`")
    private Long memberId;
    @Column(name = "`job_id`")
    private Integer jobId;
    @Column(name = "`pay_id`")
    private Integer payId;
    @Column(name = "`payment`")
    private BigDecimal payment;
    @Column(name = "`start_time`")
    private Date startTime;
    @Column(name = "`end_time`")
    private Date endTime;
    /**
     * 有效期至：更新会员 expire_time
     */
    @Column(name = "`effective_time`")
    private Date effectiveTime;
    @Column(name = "`effective`")
    private Boolean effective;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 是否补缴会费（如会员等级变更补差价）：1 是，0 否
     */
    @Column(name = "`supplement_fee`")
    private Integer supplementFee;
    @Column(name = "`member_fee_term_type`")
    private String memberFeeTermType;
    @Column(name = "`member_fee_option_key`")
    private String memberFeeOptionKey;
    /**
     * v2 年度套餐选择年数；不能复用由日期计算的虚拟列 pay_years
     */
    @Column(name = "`member_fee_pay_year`")
    private Integer memberFeePayYear;
    /**
     * 本条缴费覆盖的年数（按年缴费可大于 1）；按届/多年等模式库内可能为空，业务上按职务 fee_type 再解释
     */
    @Column(name = "`pay_years`", insertable = false, updatable = false)
    private Integer payYears;
    /**
     * 催缴分支机构
     */
    @Column(name = "`urge_branch_id`")
    private Integer urgeBranchId;
    @Transient
    private Integer payType;
    @Transient
    private String note;
    @Transient
    private Long userId;
    @Transient
    private Integer branchId;
    private static final long serialVersionUID = 1L;

    public XhyMembershipPayment() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Integer getJobId() {
        return this.jobId;
    }

    public Integer getPayId() {
        return this.payId;
    }

    public BigDecimal getPayment() {
        return this.payment;
    }

    public Date getStartTime() {
        return this.startTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    /**
     * 有效期至：更新会员 expire_time
     */
    public Date getEffectiveTime() {
        return this.effectiveTime;
    }

    public Boolean getEffective() {
        return this.effective;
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
     * 是否补缴会费（如会员等级变更补差价）：1 是，0 否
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

    /**
     * v2 年度套餐选择年数；不能复用由日期计算的虚拟列 pay_years
     */
    public Integer getMemberFeePayYear() {
        return this.memberFeePayYear;
    }

    /**
     * 本条缴费覆盖的年数（按年缴费可大于 1）；按届/多年等模式库内可能为空，业务上按职务 fee_type 再解释
     */
    public Integer getPayYears() {
        return this.payYears;
    }

    /**
     * 催缴分支机构
     */
    public Integer getUrgeBranchId() {
        return this.urgeBranchId;
    }

    public Integer getPayType() {
        return this.payType;
    }

    public String getNote() {
        return this.note;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setJobId(final Integer jobId) {
        this.jobId = jobId;
    }

    public void setPayId(final Integer payId) {
        this.payId = payId;
    }

    public void setPayment(final BigDecimal payment) {
        this.payment = payment;
    }

    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    /**
     * 有效期至：更新会员 expire_time
     */
    public void setEffectiveTime(final Date effectiveTime) {
        this.effectiveTime = effectiveTime;
    }

    public void setEffective(final Boolean effective) {
        this.effective = effective;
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
     * 是否补缴会费（如会员等级变更补差价）：1 是，0 否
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

    /**
     * v2 年度套餐选择年数；不能复用由日期计算的虚拟列 pay_years
     */
    public void setMemberFeePayYear(final Integer memberFeePayYear) {
        this.memberFeePayYear = memberFeePayYear;
    }

    /**
     * 本条缴费覆盖的年数（按年缴费可大于 1）；按届/多年等模式库内可能为空，业务上按职务 fee_type 再解释
     */
    public void setPayYears(final Integer payYears) {
        this.payYears = payYears;
    }

    /**
     * 催缴分支机构
     */
    public void setUrgeBranchId(final Integer urgeBranchId) {
        this.urgeBranchId = urgeBranchId;
    }

    public void setPayType(final Integer payType) {
        this.payType = payType;
    }

    public void setNote(final String note) {
        this.note = note;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyMembershipPayment)) return false;
        final XhyMembershipPayment other = (XhyMembershipPayment) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        final Object this$payId = this.getPayId();
        final Object other$payId = other.getPayId();
        if (this$payId == null ? other$payId != null : !this$payId.equals(other$payId)) return false;
        final Object this$effective = this.getEffective();
        final Object other$effective = other.getEffective();
        if (this$effective == null ? other$effective != null : !this$effective.equals(other$effective)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$supplementFee = this.getSupplementFee();
        final Object other$supplementFee = other.getSupplementFee();
        if (this$supplementFee == null ? other$supplementFee != null : !this$supplementFee.equals(other$supplementFee)) return false;
        final Object this$memberFeePayYear = this.getMemberFeePayYear();
        final Object other$memberFeePayYear = other.getMemberFeePayYear();
        if (this$memberFeePayYear == null ? other$memberFeePayYear != null : !this$memberFeePayYear.equals(other$memberFeePayYear)) return false;
        final Object this$payYears = this.getPayYears();
        final Object other$payYears = other.getPayYears();
        if (this$payYears == null ? other$payYears != null : !this$payYears.equals(other$payYears)) return false;
        final Object this$urgeBranchId = this.getUrgeBranchId();
        final Object other$urgeBranchId = other.getUrgeBranchId();
        if (this$urgeBranchId == null ? other$urgeBranchId != null : !this$urgeBranchId.equals(other$urgeBranchId)) return false;
        final Object this$payType = this.getPayType();
        final Object other$payType = other.getPayType();
        if (this$payType == null ? other$payType != null : !this$payType.equals(other$payType)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$payment = this.getPayment();
        final Object other$payment = other.getPayment();
        if (this$payment == null ? other$payment != null : !this$payment.equals(other$payment)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$effectiveTime = this.getEffectiveTime();
        final Object other$effectiveTime = other.getEffectiveTime();
        if (this$effectiveTime == null ? other$effectiveTime != null : !this$effectiveTime.equals(other$effectiveTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$memberFeeTermType = this.getMemberFeeTermType();
        final Object other$memberFeeTermType = other.getMemberFeeTermType();
        if (this$memberFeeTermType == null ? other$memberFeeTermType != null : !this$memberFeeTermType.equals(other$memberFeeTermType)) return false;
        final Object this$memberFeeOptionKey = this.getMemberFeeOptionKey();
        final Object other$memberFeeOptionKey = other.getMemberFeeOptionKey();
        if (this$memberFeeOptionKey == null ? other$memberFeeOptionKey != null : !this$memberFeeOptionKey.equals(other$memberFeeOptionKey)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyMembershipPayment;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        final Object $payId = this.getPayId();
        result = result * PRIME + ($payId == null ? 43 : $payId.hashCode());
        final Object $effective = this.getEffective();
        result = result * PRIME + ($effective == null ? 43 : $effective.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $supplementFee = this.getSupplementFee();
        result = result * PRIME + ($supplementFee == null ? 43 : $supplementFee.hashCode());
        final Object $memberFeePayYear = this.getMemberFeePayYear();
        result = result * PRIME + ($memberFeePayYear == null ? 43 : $memberFeePayYear.hashCode());
        final Object $payYears = this.getPayYears();
        result = result * PRIME + ($payYears == null ? 43 : $payYears.hashCode());
        final Object $urgeBranchId = this.getUrgeBranchId();
        result = result * PRIME + ($urgeBranchId == null ? 43 : $urgeBranchId.hashCode());
        final Object $payType = this.getPayType();
        result = result * PRIME + ($payType == null ? 43 : $payType.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $payment = this.getPayment();
        result = result * PRIME + ($payment == null ? 43 : $payment.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $effectiveTime = this.getEffectiveTime();
        result = result * PRIME + ($effectiveTime == null ? 43 : $effectiveTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $memberFeeTermType = this.getMemberFeeTermType();
        result = result * PRIME + ($memberFeeTermType == null ? 43 : $memberFeeTermType.hashCode());
        final Object $memberFeeOptionKey = this.getMemberFeeOptionKey();
        result = result * PRIME + ($memberFeeOptionKey == null ? 43 : $memberFeeOptionKey.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyMembershipPayment(id=" + this.getId() + ", shId=" + this.getShId() + ", memberId=" + this.getMemberId() + ", jobId=" + this.getJobId() + ", payId=" + this.getPayId() + ", payment=" + this.getPayment() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", effectiveTime=" + this.getEffectiveTime() + ", effective=" + this.getEffective() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", supplementFee=" + this.getSupplementFee() + ", memberFeeTermType=" + this.getMemberFeeTermType() + ", memberFeeOptionKey=" + this.getMemberFeeOptionKey() + ", memberFeePayYear=" + this.getMemberFeePayYear() + ", payYears=" + this.getPayYears() + ", urgeBranchId=" + this.getUrgeBranchId() + ", payType=" + this.getPayType() + ", note=" + this.getNote() + ", userId=" + this.getUserId() + ", branchId=" + this.getBranchId() + ")";
    }
}
