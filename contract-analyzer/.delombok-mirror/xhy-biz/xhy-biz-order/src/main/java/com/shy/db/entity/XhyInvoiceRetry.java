package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * 全自动开票失败重试任务。
 * <p>
 * 只存"待重试"的发票记录：成功、人工已处理、达到上限或分类为不可重试后即删除，不做软删。
 * 一张发票记录只允许一行（唯一键 invoice_record_id），重复失败只刷新原因与排期，不重置已重试次数。
 */
@Table(name = "`xhy_invoice_retry`")
public class XhyInvoiceRetry implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY, generator = "SELECT LAST_INSERT_ID()")
    private Long id;
    /**
     * 协会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 发票记录id（zp_invoice_record.id）
     */
    @Column(name = "`invoice_record_id`")
    private Long invoiceRecordId;
    /**
     * 支付订单id（zp_pay_notify.id），重试时重新提交待开要用
     */
    @Column(name = "`notify_id`")
    private Integer notifyId;
    /**
     * 失败类型：1需重新授权 2临时异常
     */
    @Column(name = "`fail_type`")
    private Integer failType;
    /**
     * 已自动重试次数（需授权类探不到登录态时按探测轮次计，用于慢速兜底上限）
     */
    @Column(name = "`retry_count`")
    private Integer retryCount;
    /**
     * 下次允许执行时间
     */
    @Column(name = "`next_retry_time`")
    private Date nextRetryTime;
    /**
     * 停止自动重试时间：仅需授权类使用（创建后 7 天），到期即放弃
     */
    @Column(name = "`expire_time`")
    private Date expireTime;
    /**
     * 最近一次失败原因（排查用，不在页面展示）
     */
    @Column(name = "`last_reason`")
    private String lastReason;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    private static final long serialVersionUID = 1L;

    public XhyInvoiceRetry() {
    }

    public Long getId() {
        return this.id;
    }

    /**
     * 协会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 发票记录id（zp_invoice_record.id）
     */
    public Long getInvoiceRecordId() {
        return this.invoiceRecordId;
    }

    /**
     * 支付订单id（zp_pay_notify.id），重试时重新提交待开要用
     */
    public Integer getNotifyId() {
        return this.notifyId;
    }

    /**
     * 失败类型：1需重新授权 2临时异常
     */
    public Integer getFailType() {
        return this.failType;
    }

    /**
     * 已自动重试次数（需授权类探不到登录态时按探测轮次计，用于慢速兜底上限）
     */
    public Integer getRetryCount() {
        return this.retryCount;
    }

    /**
     * 下次允许执行时间
     */
    public Date getNextRetryTime() {
        return this.nextRetryTime;
    }

    /**
     * 停止自动重试时间：仅需授权类使用（创建后 7 天），到期即放弃
     */
    public Date getExpireTime() {
        return this.expireTime;
    }

    /**
     * 最近一次失败原因（排查用，不在页面展示）
     */
    public String getLastReason() {
        return this.lastReason;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 协会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 发票记录id（zp_invoice_record.id）
     */
    public void setInvoiceRecordId(final Long invoiceRecordId) {
        this.invoiceRecordId = invoiceRecordId;
    }

    /**
     * 支付订单id（zp_pay_notify.id），重试时重新提交待开要用
     */
    public void setNotifyId(final Integer notifyId) {
        this.notifyId = notifyId;
    }

    /**
     * 失败类型：1需重新授权 2临时异常
     */
    public void setFailType(final Integer failType) {
        this.failType = failType;
    }

    /**
     * 已自动重试次数（需授权类探不到登录态时按探测轮次计，用于慢速兜底上限）
     */
    public void setRetryCount(final Integer retryCount) {
        this.retryCount = retryCount;
    }

    /**
     * 下次允许执行时间
     */
    public void setNextRetryTime(final Date nextRetryTime) {
        this.nextRetryTime = nextRetryTime;
    }

    /**
     * 停止自动重试时间：仅需授权类使用（创建后 7 天），到期即放弃
     */
    public void setExpireTime(final Date expireTime) {
        this.expireTime = expireTime;
    }

    /**
     * 最近一次失败原因（排查用，不在页面展示）
     */
    public void setLastReason(final String lastReason) {
        this.lastReason = lastReason;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyInvoiceRetry)) return false;
        final XhyInvoiceRetry other = (XhyInvoiceRetry) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$invoiceRecordId = this.getInvoiceRecordId();
        final Object other$invoiceRecordId = other.getInvoiceRecordId();
        if (this$invoiceRecordId == null ? other$invoiceRecordId != null : !this$invoiceRecordId.equals(other$invoiceRecordId)) return false;
        final Object this$notifyId = this.getNotifyId();
        final Object other$notifyId = other.getNotifyId();
        if (this$notifyId == null ? other$notifyId != null : !this$notifyId.equals(other$notifyId)) return false;
        final Object this$failType = this.getFailType();
        final Object other$failType = other.getFailType();
        if (this$failType == null ? other$failType != null : !this$failType.equals(other$failType)) return false;
        final Object this$retryCount = this.getRetryCount();
        final Object other$retryCount = other.getRetryCount();
        if (this$retryCount == null ? other$retryCount != null : !this$retryCount.equals(other$retryCount)) return false;
        final Object this$nextRetryTime = this.getNextRetryTime();
        final Object other$nextRetryTime = other.getNextRetryTime();
        if (this$nextRetryTime == null ? other$nextRetryTime != null : !this$nextRetryTime.equals(other$nextRetryTime)) return false;
        final Object this$expireTime = this.getExpireTime();
        final Object other$expireTime = other.getExpireTime();
        if (this$expireTime == null ? other$expireTime != null : !this$expireTime.equals(other$expireTime)) return false;
        final Object this$lastReason = this.getLastReason();
        final Object other$lastReason = other.getLastReason();
        if (this$lastReason == null ? other$lastReason != null : !this$lastReason.equals(other$lastReason)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyInvoiceRetry;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $invoiceRecordId = this.getInvoiceRecordId();
        result = result * PRIME + ($invoiceRecordId == null ? 43 : $invoiceRecordId.hashCode());
        final Object $notifyId = this.getNotifyId();
        result = result * PRIME + ($notifyId == null ? 43 : $notifyId.hashCode());
        final Object $failType = this.getFailType();
        result = result * PRIME + ($failType == null ? 43 : $failType.hashCode());
        final Object $retryCount = this.getRetryCount();
        result = result * PRIME + ($retryCount == null ? 43 : $retryCount.hashCode());
        final Object $nextRetryTime = this.getNextRetryTime();
        result = result * PRIME + ($nextRetryTime == null ? 43 : $nextRetryTime.hashCode());
        final Object $expireTime = this.getExpireTime();
        result = result * PRIME + ($expireTime == null ? 43 : $expireTime.hashCode());
        final Object $lastReason = this.getLastReason();
        result = result * PRIME + ($lastReason == null ? 43 : $lastReason.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyInvoiceRetry(id=" + this.getId() + ", shId=" + this.getShId() + ", invoiceRecordId=" + this.getInvoiceRecordId() + ", notifyId=" + this.getNotifyId() + ", failType=" + this.getFailType() + ", retryCount=" + this.getRetryCount() + ", nextRetryTime=" + this.getNextRetryTime() + ", expireTime=" + this.getExpireTime() + ", lastReason=" + this.getLastReason() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
