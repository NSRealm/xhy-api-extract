package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Table(name = "`xhy_pay_log`")
public class XhyPayLog implements Serializable {
    private static final long serialVersionUID = 1L;
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`pay_notify_id`")
    private Integer payNotifyId;
    /**
     * 交易金额
     */
    @Column(name = "`total_fee`")
    private BigDecimal totalFee;
    /**
     * 部分退款对象ID
     */
    @Column(name = "`part_subject_ids`")
    private String partSubjectIds;
    /**
     * 0 处理中 1 已完成 -1 处理失败
     */
    @Column(name = "`status`")
    private Integer status;
    /**
     * 1 收款 2 退款
     */
    @Column(name = "`type`")
    private Integer type;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;

    public XhyPayLog() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getPayNotifyId() {
        return this.payNotifyId;
    }

    /**
     * 交易金额
     */
    public BigDecimal getTotalFee() {
        return this.totalFee;
    }

    /**
     * 部分退款对象ID
     */
    public String getPartSubjectIds() {
        return this.partSubjectIds;
    }

    /**
     * 0 处理中 1 已完成 -1 处理失败
     */
    public Integer getStatus() {
        return this.status;
    }

    /**
     * 1 收款 2 退款
     */
    public Integer getType() {
        return this.type;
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

    public void setPayNotifyId(final Integer payNotifyId) {
        this.payNotifyId = payNotifyId;
    }

    /**
     * 交易金额
     */
    public void setTotalFee(final BigDecimal totalFee) {
        this.totalFee = totalFee;
    }

    /**
     * 部分退款对象ID
     */
    public void setPartSubjectIds(final String partSubjectIds) {
        this.partSubjectIds = partSubjectIds;
    }

    /**
     * 0 处理中 1 已完成 -1 处理失败
     */
    public void setStatus(final Integer status) {
        this.status = status;
    }

    /**
     * 1 收款 2 退款
     */
    public void setType(final Integer type) {
        this.type = type;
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
        if (!(o instanceof XhyPayLog)) return false;
        final XhyPayLog other = (XhyPayLog) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$payNotifyId = this.getPayNotifyId();
        final Object other$payNotifyId = other.getPayNotifyId();
        if (this$payNotifyId == null ? other$payNotifyId != null : !this$payNotifyId.equals(other$payNotifyId)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$totalFee = this.getTotalFee();
        final Object other$totalFee = other.getTotalFee();
        if (this$totalFee == null ? other$totalFee != null : !this$totalFee.equals(other$totalFee)) return false;
        final Object this$partSubjectIds = this.getPartSubjectIds();
        final Object other$partSubjectIds = other.getPartSubjectIds();
        if (this$partSubjectIds == null ? other$partSubjectIds != null : !this$partSubjectIds.equals(other$partSubjectIds)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyPayLog;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $payNotifyId = this.getPayNotifyId();
        result = result * PRIME + ($payNotifyId == null ? 43 : $payNotifyId.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $totalFee = this.getTotalFee();
        result = result * PRIME + ($totalFee == null ? 43 : $totalFee.hashCode());
        final Object $partSubjectIds = this.getPartSubjectIds();
        result = result * PRIME + ($partSubjectIds == null ? 43 : $partSubjectIds.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyPayLog(id=" + this.getId() + ", shId=" + this.getShId() + ", payNotifyId=" + this.getPayNotifyId() + ", totalFee=" + this.getTotalFee() + ", partSubjectIds=" + this.getPartSubjectIds() + ", status=" + this.getStatus() + ", type=" + this.getType() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
