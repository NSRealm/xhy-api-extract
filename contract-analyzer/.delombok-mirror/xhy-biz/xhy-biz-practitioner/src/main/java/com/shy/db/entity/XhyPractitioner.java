package com.shy.db.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;

@Table(name = "`xhy_practitioner`")
public class XhyPractitioner implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /*
     * 类型（原 type 列）与主体（原 subject_id 列）**不再存在本实体上** 
     * 类型归属的唯一真相是 xhy_actor_type_ref（xhy-biz-actor），关联行与本表共享 id。
     * 需要 type / subjectId 的地方用 PractitionerQueryService#getActorTypeRef(Id)（单条）
     * 或 #getActorTypeRefMap(ids)（批量，避免循环查库）。
     */
    /**
     * 从业小程序码
     */
    @Column(name = "`qr_code`")
    private String qrCode;
    /**
     * 审核状态
     */
    @Column(name = "`audit_status`")
    private Integer auditStatus;
    /**
     * 审核时间
     */
    @Column(name = "`audit_time`")
    private Date auditTime;
    /**
     * 拒绝原因
     */
    @Column(name = "`reason`")
    private String reason;
    /**
     * 从业证书id
     */
    @Column(name = "`mc_id`")
    private Long mcId;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public XhyPractitioner() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 从业小程序码
     */
    public String getQrCode() {
        return this.qrCode;
    }

    /**
     * 审核状态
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
     * 拒绝原因
     */
    public String getReason() {
        return this.reason;
    }

    /**
     * 从业证书id
     */
    public Long getMcId() {
        return this.mcId;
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
     * 从业小程序码
     */
    public void setQrCode(final String qrCode) {
        this.qrCode = qrCode;
    }

    /**
     * 审核状态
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
     * 拒绝原因
     */
    public void setReason(final String reason) {
        this.reason = reason;
    }

    /**
     * 从业证书id
     */
    public void setMcId(final Long mcId) {
        this.mcId = mcId;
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
        if (!(o instanceof XhyPractitioner)) return false;
        final XhyPractitioner other = (XhyPractitioner) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$mcId = this.getMcId();
        final Object other$mcId = other.getMcId();
        if (this$mcId == null ? other$mcId != null : !this$mcId.equals(other$mcId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$qrCode = this.getQrCode();
        final Object other$qrCode = other.getQrCode();
        if (this$qrCode == null ? other$qrCode != null : !this$qrCode.equals(other$qrCode)) return false;
        final Object this$auditTime = this.getAuditTime();
        final Object other$auditTime = other.getAuditTime();
        if (this$auditTime == null ? other$auditTime != null : !this$auditTime.equals(other$auditTime)) return false;
        final Object this$reason = this.getReason();
        final Object other$reason = other.getReason();
        if (this$reason == null ? other$reason != null : !this$reason.equals(other$reason)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyPractitioner;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $mcId = this.getMcId();
        result = result * PRIME + ($mcId == null ? 43 : $mcId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $qrCode = this.getQrCode();
        result = result * PRIME + ($qrCode == null ? 43 : $qrCode.hashCode());
        final Object $auditTime = this.getAuditTime();
        result = result * PRIME + ($auditTime == null ? 43 : $auditTime.hashCode());
        final Object $reason = this.getReason();
        result = result * PRIME + ($reason == null ? 43 : $reason.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyPractitioner(id=" + this.getId() + ", shId=" + this.getShId() + ", qrCode=" + this.getQrCode() + ", auditStatus=" + this.getAuditStatus() + ", auditTime=" + this.getAuditTime() + ", reason=" + this.getReason() + ", mcId=" + this.getMcId() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
