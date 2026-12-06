package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_sign_up_request_pre`")
public class XhySignUpRequestPre implements Serializable {
    @Id
    @Column(name = "`id`")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`su_id`")
    private Long suId;
    @Column(name = "`user_id`")
    private Long userId;
    @Column(name = "`company_id`")
    private Long companyId;
    @Column(name = "`member_id`")
    private Long memberId;
    @Column(name = "`sign_user_id`")
    private Long signUserId;
    /**
     * 0待单位审 1单位拒绝 2已纳入批次 3用户取消
     */
    @Column(name = "`status`")
    private Integer status;
    /**
     * 0员工预报名 1单位管理员代加
     */
    @Column(name = "`source`")
    private Integer source;
    @Column(name = "`reject_reason`")
    private String rejectReason;
    @Column(name = "`reject_user_id`")
    private Long rejectUserId;
    @Column(name = "`reject_time`")
    private Date rejectTime;
    @Column(name = "`batch_request_id`")
    private Long batchRequestId;
    @Column(name = "`note`")
    private String note;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public XhySignUpRequestPre() {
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

    public Long getUserId() {
        return this.userId;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getSignUserId() {
        return this.signUserId;
    }

    /**
     * 0待单位审 1单位拒绝 2已纳入批次 3用户取消
     */
    public Integer getStatus() {
        return this.status;
    }

    /**
     * 0员工预报名 1单位管理员代加
     */
    public Integer getSource() {
        return this.source;
    }

    public String getRejectReason() {
        return this.rejectReason;
    }

    public Long getRejectUserId() {
        return this.rejectUserId;
    }

    public Date getRejectTime() {
        return this.rejectTime;
    }

    public Long getBatchRequestId() {
        return this.batchRequestId;
    }

    public String getNote() {
        return this.note;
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

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setSignUserId(final Long signUserId) {
        this.signUserId = signUserId;
    }

    /**
     * 0待单位审 1单位拒绝 2已纳入批次 3用户取消
     */
    public void setStatus(final Integer status) {
        this.status = status;
    }

    /**
     * 0员工预报名 1单位管理员代加
     */
    public void setSource(final Integer source) {
        this.source = source;
    }

    public void setRejectReason(final String rejectReason) {
        this.rejectReason = rejectReason;
    }

    public void setRejectUserId(final Long rejectUserId) {
        this.rejectUserId = rejectUserId;
    }

    public void setRejectTime(final Date rejectTime) {
        this.rejectTime = rejectTime;
    }

    public void setBatchRequestId(final Long batchRequestId) {
        this.batchRequestId = batchRequestId;
    }

    public void setNote(final String note) {
        this.note = note;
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
        if (!(o instanceof XhySignUpRequestPre)) return false;
        final XhySignUpRequestPre other = (XhySignUpRequestPre) o;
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
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$signUserId = this.getSignUserId();
        final Object other$signUserId = other.getSignUserId();
        if (this$signUserId == null ? other$signUserId != null : !this$signUserId.equals(other$signUserId)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$source = this.getSource();
        final Object other$source = other.getSource();
        if (this$source == null ? other$source != null : !this$source.equals(other$source)) return false;
        final Object this$rejectUserId = this.getRejectUserId();
        final Object other$rejectUserId = other.getRejectUserId();
        if (this$rejectUserId == null ? other$rejectUserId != null : !this$rejectUserId.equals(other$rejectUserId)) return false;
        final Object this$batchRequestId = this.getBatchRequestId();
        final Object other$batchRequestId = other.getBatchRequestId();
        if (this$batchRequestId == null ? other$batchRequestId != null : !this$batchRequestId.equals(other$batchRequestId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$rejectReason = this.getRejectReason();
        final Object other$rejectReason = other.getRejectReason();
        if (this$rejectReason == null ? other$rejectReason != null : !this$rejectReason.equals(other$rejectReason)) return false;
        final Object this$rejectTime = this.getRejectTime();
        final Object other$rejectTime = other.getRejectTime();
        if (this$rejectTime == null ? other$rejectTime != null : !this$rejectTime.equals(other$rejectTime)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhySignUpRequestPre;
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
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $signUserId = this.getSignUserId();
        result = result * PRIME + ($signUserId == null ? 43 : $signUserId.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $source = this.getSource();
        result = result * PRIME + ($source == null ? 43 : $source.hashCode());
        final Object $rejectUserId = this.getRejectUserId();
        result = result * PRIME + ($rejectUserId == null ? 43 : $rejectUserId.hashCode());
        final Object $batchRequestId = this.getBatchRequestId();
        result = result * PRIME + ($batchRequestId == null ? 43 : $batchRequestId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $rejectReason = this.getRejectReason();
        result = result * PRIME + ($rejectReason == null ? 43 : $rejectReason.hashCode());
        final Object $rejectTime = this.getRejectTime();
        result = result * PRIME + ($rejectTime == null ? 43 : $rejectTime.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhySignUpRequestPre(id=" + this.getId() + ", shId=" + this.getShId() + ", suId=" + this.getSuId() + ", userId=" + this.getUserId() + ", companyId=" + this.getCompanyId() + ", memberId=" + this.getMemberId() + ", signUserId=" + this.getSignUserId() + ", status=" + this.getStatus() + ", source=" + this.getSource() + ", rejectReason=" + this.getRejectReason() + ", rejectUserId=" + this.getRejectUserId() + ", rejectTime=" + this.getRejectTime() + ", batchRequestId=" + this.getBatchRequestId() + ", note=" + this.getNote() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
