package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_member_cert_change`")
public class XhyMemberCertChange implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * member_cert表主键
     */
    @Column(name = "`mc_id`")
    private Long mcId;
    /**
     * 原证书字段结果集
     */
    @Column(name = "`origin_result_id`")
    private Long originResultId;
    /**
     * 待审核证书结果集
     */
    @Column(name = "`audit_result_id`")
    private Long auditResultId;
    @Column(name = "`process_id`")
    private Long processId;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public Integer getOperateType() {
        return getOriginResultId() == null || getOriginResultId() == 0 ? 1 : 2;
    }

    public XhyMemberCertChange() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * member_cert表主键
     */
    public Long getMcId() {
        return this.mcId;
    }

    /**
     * 原证书字段结果集
     */
    public Long getOriginResultId() {
        return this.originResultId;
    }

    /**
     * 待审核证书结果集
     */
    public Long getAuditResultId() {
        return this.auditResultId;
    }

    public Long getProcessId() {
        return this.processId;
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
     * member_cert表主键
     */
    public void setMcId(final Long mcId) {
        this.mcId = mcId;
    }

    /**
     * 原证书字段结果集
     */
    public void setOriginResultId(final Long originResultId) {
        this.originResultId = originResultId;
    }

    /**
     * 待审核证书结果集
     */
    public void setAuditResultId(final Long auditResultId) {
        this.auditResultId = auditResultId;
    }

    public void setProcessId(final Long processId) {
        this.processId = processId;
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
        if (!(o instanceof XhyMemberCertChange)) return false;
        final XhyMemberCertChange other = (XhyMemberCertChange) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$mcId = this.getMcId();
        final Object other$mcId = other.getMcId();
        if (this$mcId == null ? other$mcId != null : !this$mcId.equals(other$mcId)) return false;
        final Object this$originResultId = this.getOriginResultId();
        final Object other$originResultId = other.getOriginResultId();
        if (this$originResultId == null ? other$originResultId != null : !this$originResultId.equals(other$originResultId)) return false;
        final Object this$auditResultId = this.getAuditResultId();
        final Object other$auditResultId = other.getAuditResultId();
        if (this$auditResultId == null ? other$auditResultId != null : !this$auditResultId.equals(other$auditResultId)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyMemberCertChange;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $mcId = this.getMcId();
        result = result * PRIME + ($mcId == null ? 43 : $mcId.hashCode());
        final Object $originResultId = this.getOriginResultId();
        result = result * PRIME + ($originResultId == null ? 43 : $originResultId.hashCode());
        final Object $auditResultId = this.getAuditResultId();
        result = result * PRIME + ($auditResultId == null ? 43 : $auditResultId.hashCode());
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyMemberCertChange(id=" + this.getId() + ", shId=" + this.getShId() + ", mcId=" + this.getMcId() + ", originResultId=" + this.getOriginResultId() + ", auditResultId=" + this.getAuditResultId() + ", processId=" + this.getProcessId() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
