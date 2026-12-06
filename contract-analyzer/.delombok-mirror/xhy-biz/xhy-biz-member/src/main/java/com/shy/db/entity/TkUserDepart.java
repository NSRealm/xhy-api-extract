package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 人员退会记录表
 */
@Table(name = "`zp_user_depart`")
public class TkUserDepart implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     */
    @Column(name = "`member_id`")
    private Long memberId;
    /**
     * 退会申请id，审批通过时写入 xhy_member_depart_apply.id
     */
    @Column(name = "`apply_id`")
    private Integer applyId;
    /**
     * 入会的时间
     */
    @Column(name = "`join_time`")
    private Date joinTime;
    /**
     * 离会时间
     */
    @Column(name = "`depart_time`")
    private Date departTime;
    /**
     * 退会原因备注
     */
    @Column(name = "`note`")
    private String note;
    /**
     * 退会附件
     */
    @Column(name = "`attachment`")
    private String attachment;
    /**
     * 1-删除，0-没有
     */
    @Column(name = "`deleted`")
    private Integer deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`user_ids`")
    private String userIds;
    /**
     * 退会时的会员等级
     */
    @Transient
    private String jobName;
    @Transient
    private Integer memberType;
    @Transient
    private String memberName;
    @Transient
    private Integer payId;
    @Transient
    private Date payTime;
    @Transient
    private Integer payStatus;
    @Transient
    private Integer refundStatus;
    @Transient
    private BigDecimal refundFee;
    @Transient
    private String payResult;
    @Transient
    private Boolean canRefund;
    @Transient
    private String disabledReason;
    private static final long serialVersionUID = 1L;

    public TkUserDepart() {
    }

    public Integer getId() {
        return this.id;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     */
    public Long getMemberId() {
        return this.memberId;
    }

    /**
     * 退会申请id，审批通过时写入 xhy_member_depart_apply.id
     */
    public Integer getApplyId() {
        return this.applyId;
    }

    /**
     * 入会的时间
     */
    public Date getJoinTime() {
        return this.joinTime;
    }

    /**
     * 离会时间
     */
    public Date getDepartTime() {
        return this.departTime;
    }

    /**
     * 退会原因备注
     */
    public String getNote() {
        return this.note;
    }

    /**
     * 退会附件
     */
    public String getAttachment() {
        return this.attachment;
    }

    /**
     * 1-删除，0-没有
     */
    public Integer getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public String getUserIds() {
        return this.userIds;
    }

    /**
     * 退会时的会员等级
     */
    public String getJobName() {
        return this.jobName;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public String getMemberName() {
        return this.memberName;
    }

    public Integer getPayId() {
        return this.payId;
    }

    public Date getPayTime() {
        return this.payTime;
    }

    public Integer getPayStatus() {
        return this.payStatus;
    }

    public Integer getRefundStatus() {
        return this.refundStatus;
    }

    public BigDecimal getRefundFee() {
        return this.refundFee;
    }

    public String getPayResult() {
        return this.payResult;
    }

    public Boolean getCanRefund() {
        return this.canRefund;
    }

    public String getDisabledReason() {
        return this.disabledReason;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     */
    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    /**
     * 退会申请id，审批通过时写入 xhy_member_depart_apply.id
     */
    public void setApplyId(final Integer applyId) {
        this.applyId = applyId;
    }

    /**
     * 入会的时间
     */
    public void setJoinTime(final Date joinTime) {
        this.joinTime = joinTime;
    }

    /**
     * 离会时间
     */
    public void setDepartTime(final Date departTime) {
        this.departTime = departTime;
    }

    /**
     * 退会原因备注
     */
    public void setNote(final String note) {
        this.note = note;
    }

    /**
     * 退会附件
     */
    public void setAttachment(final String attachment) {
        this.attachment = attachment;
    }

    /**
     * 1-删除，0-没有
     */
    public void setDeleted(final Integer deleted) {
        this.deleted = deleted;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setUserIds(final String userIds) {
        this.userIds = userIds;
    }

    /**
     * 退会时的会员等级
     */
    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setMemberName(final String memberName) {
        this.memberName = memberName;
    }

    public void setPayId(final Integer payId) {
        this.payId = payId;
    }

    public void setPayTime(final Date payTime) {
        this.payTime = payTime;
    }

    public void setPayStatus(final Integer payStatus) {
        this.payStatus = payStatus;
    }

    public void setRefundStatus(final Integer refundStatus) {
        this.refundStatus = refundStatus;
    }

    public void setRefundFee(final BigDecimal refundFee) {
        this.refundFee = refundFee;
    }

    public void setPayResult(final String payResult) {
        this.payResult = payResult;
    }

    public void setCanRefund(final Boolean canRefund) {
        this.canRefund = canRefund;
    }

    public void setDisabledReason(final String disabledReason) {
        this.disabledReason = disabledReason;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TkUserDepart)) return false;
        final TkUserDepart other = (TkUserDepart) o;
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
        final Object this$applyId = this.getApplyId();
        final Object other$applyId = other.getApplyId();
        if (this$applyId == null ? other$applyId != null : !this$applyId.equals(other$applyId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$payId = this.getPayId();
        final Object other$payId = other.getPayId();
        if (this$payId == null ? other$payId != null : !this$payId.equals(other$payId)) return false;
        final Object this$payStatus = this.getPayStatus();
        final Object other$payStatus = other.getPayStatus();
        if (this$payStatus == null ? other$payStatus != null : !this$payStatus.equals(other$payStatus)) return false;
        final Object this$refundStatus = this.getRefundStatus();
        final Object other$refundStatus = other.getRefundStatus();
        if (this$refundStatus == null ? other$refundStatus != null : !this$refundStatus.equals(other$refundStatus)) return false;
        final Object this$canRefund = this.getCanRefund();
        final Object other$canRefund = other.getCanRefund();
        if (this$canRefund == null ? other$canRefund != null : !this$canRefund.equals(other$canRefund)) return false;
        final Object this$joinTime = this.getJoinTime();
        final Object other$joinTime = other.getJoinTime();
        if (this$joinTime == null ? other$joinTime != null : !this$joinTime.equals(other$joinTime)) return false;
        final Object this$departTime = this.getDepartTime();
        final Object other$departTime = other.getDepartTime();
        if (this$departTime == null ? other$departTime != null : !this$departTime.equals(other$departTime)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$attachment = this.getAttachment();
        final Object other$attachment = other.getAttachment();
        if (this$attachment == null ? other$attachment != null : !this$attachment.equals(other$attachment)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$userIds = this.getUserIds();
        final Object other$userIds = other.getUserIds();
        if (this$userIds == null ? other$userIds != null : !this$userIds.equals(other$userIds)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$memberName = this.getMemberName();
        final Object other$memberName = other.getMemberName();
        if (this$memberName == null ? other$memberName != null : !this$memberName.equals(other$memberName)) return false;
        final Object this$payTime = this.getPayTime();
        final Object other$payTime = other.getPayTime();
        if (this$payTime == null ? other$payTime != null : !this$payTime.equals(other$payTime)) return false;
        final Object this$refundFee = this.getRefundFee();
        final Object other$refundFee = other.getRefundFee();
        if (this$refundFee == null ? other$refundFee != null : !this$refundFee.equals(other$refundFee)) return false;
        final Object this$payResult = this.getPayResult();
        final Object other$payResult = other.getPayResult();
        if (this$payResult == null ? other$payResult != null : !this$payResult.equals(other$payResult)) return false;
        final Object this$disabledReason = this.getDisabledReason();
        final Object other$disabledReason = other.getDisabledReason();
        if (this$disabledReason == null ? other$disabledReason != null : !this$disabledReason.equals(other$disabledReason)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof TkUserDepart;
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
        final Object $applyId = this.getApplyId();
        result = result * PRIME + ($applyId == null ? 43 : $applyId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $payId = this.getPayId();
        result = result * PRIME + ($payId == null ? 43 : $payId.hashCode());
        final Object $payStatus = this.getPayStatus();
        result = result * PRIME + ($payStatus == null ? 43 : $payStatus.hashCode());
        final Object $refundStatus = this.getRefundStatus();
        result = result * PRIME + ($refundStatus == null ? 43 : $refundStatus.hashCode());
        final Object $canRefund = this.getCanRefund();
        result = result * PRIME + ($canRefund == null ? 43 : $canRefund.hashCode());
        final Object $joinTime = this.getJoinTime();
        result = result * PRIME + ($joinTime == null ? 43 : $joinTime.hashCode());
        final Object $departTime = this.getDepartTime();
        result = result * PRIME + ($departTime == null ? 43 : $departTime.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $attachment = this.getAttachment();
        result = result * PRIME + ($attachment == null ? 43 : $attachment.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $userIds = this.getUserIds();
        result = result * PRIME + ($userIds == null ? 43 : $userIds.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $memberName = this.getMemberName();
        result = result * PRIME + ($memberName == null ? 43 : $memberName.hashCode());
        final Object $payTime = this.getPayTime();
        result = result * PRIME + ($payTime == null ? 43 : $payTime.hashCode());
        final Object $refundFee = this.getRefundFee();
        result = result * PRIME + ($refundFee == null ? 43 : $refundFee.hashCode());
        final Object $payResult = this.getPayResult();
        result = result * PRIME + ($payResult == null ? 43 : $payResult.hashCode());
        final Object $disabledReason = this.getDisabledReason();
        result = result * PRIME + ($disabledReason == null ? 43 : $disabledReason.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TkUserDepart(id=" + this.getId() + ", shId=" + this.getShId() + ", memberId=" + this.getMemberId() + ", applyId=" + this.getApplyId() + ", joinTime=" + this.getJoinTime() + ", departTime=" + this.getDepartTime() + ", note=" + this.getNote() + ", attachment=" + this.getAttachment() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", userIds=" + this.getUserIds() + ", jobName=" + this.getJobName() + ", memberType=" + this.getMemberType() + ", memberName=" + this.getMemberName() + ", payId=" + this.getPayId() + ", payTime=" + this.getPayTime() + ", payStatus=" + this.getPayStatus() + ", refundStatus=" + this.getRefundStatus() + ", refundFee=" + this.getRefundFee() + ", payResult=" + this.getPayResult() + ", canRefund=" + this.getCanRefund() + ", disabledReason=" + this.getDisabledReason() + ")";
    }
}
