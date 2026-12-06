package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * 会员信息补录申请表
 */
@Table(name = "`xhy_member_supplement`")
public class XhyMemberSupplement implements Serializable {
    @Id
    @Column(name = "`id`")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 会员类型：1 个人会员，2 单位会员
     */
    @Column(name = "`member_type`")
    private Integer memberType;
    /**
     * 需要变更的会员 id
     */
    @Column(name = "`member_id`")
    private Long memberId;
    /**
     * 入会申请的表单id
     */
    @Column(name = "`apply_form_id`")
    private Long applyFormId;
    /**
     * 审核状态：0 待审核，1 已通过，2 已拒绝
     */
    @Column(name = "`audit_status`")
    private Integer auditStatus;
    /**
     * 审核时间
     */
    @Column(name = "`audit_time`")
    private Date auditTime;
    /**
     * 审核人
     */
    @Column(name = "`audit_user_id`")
    private Long auditUserId;
    /**
     * 申请人
     */
    @Column(name = "`apply_user`")
    private Long applyUser;
    /**
     * 拒绝理由
     */
    @Column(name = "`reason`")
    private String reason;
    /**
     * 申请表扫描件（非必填，多文件逗号分隔）
     */
    @Column(name = "`apply_scan_resource`")
    private String applyScanResource;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public XhyMemberSupplement() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 会员类型：1 个人会员，2 单位会员
     */
    public Integer getMemberType() {
        return this.memberType;
    }

    /**
     * 需要变更的会员 id
     */
    public Long getMemberId() {
        return this.memberId;
    }

    /**
     * 入会申请的表单id
     */
    public Long getApplyFormId() {
        return this.applyFormId;
    }

    /**
     * 审核状态：0 待审核，1 已通过，2 已拒绝
     */
    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    /**
     * 审核时间
     */
    public Date getAuditTime() {
        return this.auditTime;
    }

    /**
     * 审核人
     */
    public Long getAuditUserId() {
        return this.auditUserId;
    }

    /**
     * 申请人
     */
    public Long getApplyUser() {
        return this.applyUser;
    }

    /**
     * 拒绝理由
     */
    public String getReason() {
        return this.reason;
    }

    /**
     * 申请表扫描件（非必填，多文件逗号分隔）
     */
    public String getApplyScanResource() {
        return this.applyScanResource;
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

    /**
     * 会员类型：1 个人会员，2 单位会员
     */
    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    /**
     * 需要变更的会员 id
     */
    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    /**
     * 入会申请的表单id
     */
    public void setApplyFormId(final Long applyFormId) {
        this.applyFormId = applyFormId;
    }

    /**
     * 审核状态：0 待审核，1 已通过，2 已拒绝
     */
    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    /**
     * 审核时间
     */
    public void setAuditTime(final Date auditTime) {
        this.auditTime = auditTime;
    }

    /**
     * 审核人
     */
    public void setAuditUserId(final Long auditUserId) {
        this.auditUserId = auditUserId;
    }

    /**
     * 申请人
     */
    public void setApplyUser(final Long applyUser) {
        this.applyUser = applyUser;
    }

    /**
     * 拒绝理由
     */
    public void setReason(final String reason) {
        this.reason = reason;
    }

    /**
     * 申请表扫描件（非必填，多文件逗号分隔）
     */
    public void setApplyScanResource(final String applyScanResource) {
        this.applyScanResource = applyScanResource;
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
        if (!(o instanceof XhyMemberSupplement)) return false;
        final XhyMemberSupplement other = (XhyMemberSupplement) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$applyFormId = this.getApplyFormId();
        final Object other$applyFormId = other.getApplyFormId();
        if (this$applyFormId == null ? other$applyFormId != null : !this$applyFormId.equals(other$applyFormId)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$auditUserId = this.getAuditUserId();
        final Object other$auditUserId = other.getAuditUserId();
        if (this$auditUserId == null ? other$auditUserId != null : !this$auditUserId.equals(other$auditUserId)) return false;
        final Object this$applyUser = this.getApplyUser();
        final Object other$applyUser = other.getApplyUser();
        if (this$applyUser == null ? other$applyUser != null : !this$applyUser.equals(other$applyUser)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$auditTime = this.getAuditTime();
        final Object other$auditTime = other.getAuditTime();
        if (this$auditTime == null ? other$auditTime != null : !this$auditTime.equals(other$auditTime)) return false;
        final Object this$reason = this.getReason();
        final Object other$reason = other.getReason();
        if (this$reason == null ? other$reason != null : !this$reason.equals(other$reason)) return false;
        final Object this$applyScanResource = this.getApplyScanResource();
        final Object other$applyScanResource = other.getApplyScanResource();
        if (this$applyScanResource == null ? other$applyScanResource != null : !this$applyScanResource.equals(other$applyScanResource)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyMemberSupplement;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $applyFormId = this.getApplyFormId();
        result = result * PRIME + ($applyFormId == null ? 43 : $applyFormId.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $auditUserId = this.getAuditUserId();
        result = result * PRIME + ($auditUserId == null ? 43 : $auditUserId.hashCode());
        final Object $applyUser = this.getApplyUser();
        result = result * PRIME + ($applyUser == null ? 43 : $applyUser.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $auditTime = this.getAuditTime();
        result = result * PRIME + ($auditTime == null ? 43 : $auditTime.hashCode());
        final Object $reason = this.getReason();
        result = result * PRIME + ($reason == null ? 43 : $reason.hashCode());
        final Object $applyScanResource = this.getApplyScanResource();
        result = result * PRIME + ($applyScanResource == null ? 43 : $applyScanResource.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyMemberSupplement(id=" + this.getId() + ", shId=" + this.getShId() + ", memberType=" + this.getMemberType() + ", memberId=" + this.getMemberId() + ", applyFormId=" + this.getApplyFormId() + ", auditStatus=" + this.getAuditStatus() + ", auditTime=" + this.getAuditTime() + ", auditUserId=" + this.getAuditUserId() + ", applyUser=" + this.getApplyUser() + ", reason=" + this.getReason() + ", applyScanResource=" + this.getApplyScanResource() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
