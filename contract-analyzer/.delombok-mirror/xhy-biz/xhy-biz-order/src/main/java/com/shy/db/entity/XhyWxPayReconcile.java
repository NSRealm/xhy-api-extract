package com.shy.db.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Table(name = "`xhy_wx_pay_reconcile`")
public class XhyWxPayReconcile implements Serializable {
    private static final long serialVersionUID = 1L;
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`bill_date`")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date billDate;
    @Column(name = "`import_time`")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date importTime;
    @Column(name = "`import_count`")
    private Integer importCount;
    @Column(name = "`wx_count`")
    private Integer wxCount;
    @Column(name = "`wx_income_amount`")
    private BigDecimal wxIncomeAmount;
    @Column(name = "`wx_refund_amount`")
    private BigDecimal wxRefundAmount;
    @Column(name = "`platform_count`")
    private Integer platformCount;
    @Column(name = "`platform_income_amount`")
    private BigDecimal platformIncomeAmount;
    @Column(name = "`platform_refund_amount`")
    private BigDecimal platformRefundAmount;
    @Column(name = "`abnormal_count`")
    private Integer abnormalCount;
    /**
     * 1 已对平，2 有差异。
     */
    @Column(name = "`status`")
    private Integer status;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Column(name = "`create_time`")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    @Column(name = "`update_time`")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    public XhyWxPayReconcile() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Date getBillDate() {
        return this.billDate;
    }

    public Date getImportTime() {
        return this.importTime;
    }

    public Integer getImportCount() {
        return this.importCount;
    }

    public Integer getWxCount() {
        return this.wxCount;
    }

    public BigDecimal getWxIncomeAmount() {
        return this.wxIncomeAmount;
    }

    public BigDecimal getWxRefundAmount() {
        return this.wxRefundAmount;
    }

    public Integer getPlatformCount() {
        return this.platformCount;
    }

    public BigDecimal getPlatformIncomeAmount() {
        return this.platformIncomeAmount;
    }

    public BigDecimal getPlatformRefundAmount() {
        return this.platformRefundAmount;
    }

    public Integer getAbnormalCount() {
        return this.abnormalCount;
    }

    /**
     * 1 已对平，2 有差异。
     */
    public Integer getStatus() {
        return this.status;
    }

    public Boolean getDeleted() {
        return this.deleted;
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

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    public void setBillDate(final Date billDate) {
        this.billDate = billDate;
    }

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    public void setImportTime(final Date importTime) {
        this.importTime = importTime;
    }

    public void setImportCount(final Integer importCount) {
        this.importCount = importCount;
    }

    public void setWxCount(final Integer wxCount) {
        this.wxCount = wxCount;
    }

    public void setWxIncomeAmount(final BigDecimal wxIncomeAmount) {
        this.wxIncomeAmount = wxIncomeAmount;
    }

    public void setWxRefundAmount(final BigDecimal wxRefundAmount) {
        this.wxRefundAmount = wxRefundAmount;
    }

    public void setPlatformCount(final Integer platformCount) {
        this.platformCount = platformCount;
    }

    public void setPlatformIncomeAmount(final BigDecimal platformIncomeAmount) {
        this.platformIncomeAmount = platformIncomeAmount;
    }

    public void setPlatformRefundAmount(final BigDecimal platformRefundAmount) {
        this.platformRefundAmount = platformRefundAmount;
    }

    public void setAbnormalCount(final Integer abnormalCount) {
        this.abnormalCount = abnormalCount;
    }

    /**
     * 1 已对平，2 有差异。
     */
    public void setStatus(final Integer status) {
        this.status = status;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyWxPayReconcile)) return false;
        final XhyWxPayReconcile other = (XhyWxPayReconcile) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$importCount = this.getImportCount();
        final Object other$importCount = other.getImportCount();
        if (this$importCount == null ? other$importCount != null : !this$importCount.equals(other$importCount)) return false;
        final Object this$wxCount = this.getWxCount();
        final Object other$wxCount = other.getWxCount();
        if (this$wxCount == null ? other$wxCount != null : !this$wxCount.equals(other$wxCount)) return false;
        final Object this$platformCount = this.getPlatformCount();
        final Object other$platformCount = other.getPlatformCount();
        if (this$platformCount == null ? other$platformCount != null : !this$platformCount.equals(other$platformCount)) return false;
        final Object this$abnormalCount = this.getAbnormalCount();
        final Object other$abnormalCount = other.getAbnormalCount();
        if (this$abnormalCount == null ? other$abnormalCount != null : !this$abnormalCount.equals(other$abnormalCount)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$billDate = this.getBillDate();
        final Object other$billDate = other.getBillDate();
        if (this$billDate == null ? other$billDate != null : !this$billDate.equals(other$billDate)) return false;
        final Object this$importTime = this.getImportTime();
        final Object other$importTime = other.getImportTime();
        if (this$importTime == null ? other$importTime != null : !this$importTime.equals(other$importTime)) return false;
        final Object this$wxIncomeAmount = this.getWxIncomeAmount();
        final Object other$wxIncomeAmount = other.getWxIncomeAmount();
        if (this$wxIncomeAmount == null ? other$wxIncomeAmount != null : !this$wxIncomeAmount.equals(other$wxIncomeAmount)) return false;
        final Object this$wxRefundAmount = this.getWxRefundAmount();
        final Object other$wxRefundAmount = other.getWxRefundAmount();
        if (this$wxRefundAmount == null ? other$wxRefundAmount != null : !this$wxRefundAmount.equals(other$wxRefundAmount)) return false;
        final Object this$platformIncomeAmount = this.getPlatformIncomeAmount();
        final Object other$platformIncomeAmount = other.getPlatformIncomeAmount();
        if (this$platformIncomeAmount == null ? other$platformIncomeAmount != null : !this$platformIncomeAmount.equals(other$platformIncomeAmount)) return false;
        final Object this$platformRefundAmount = this.getPlatformRefundAmount();
        final Object other$platformRefundAmount = other.getPlatformRefundAmount();
        if (this$platformRefundAmount == null ? other$platformRefundAmount != null : !this$platformRefundAmount.equals(other$platformRefundAmount)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyWxPayReconcile;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $importCount = this.getImportCount();
        result = result * PRIME + ($importCount == null ? 43 : $importCount.hashCode());
        final Object $wxCount = this.getWxCount();
        result = result * PRIME + ($wxCount == null ? 43 : $wxCount.hashCode());
        final Object $platformCount = this.getPlatformCount();
        result = result * PRIME + ($platformCount == null ? 43 : $platformCount.hashCode());
        final Object $abnormalCount = this.getAbnormalCount();
        result = result * PRIME + ($abnormalCount == null ? 43 : $abnormalCount.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $billDate = this.getBillDate();
        result = result * PRIME + ($billDate == null ? 43 : $billDate.hashCode());
        final Object $importTime = this.getImportTime();
        result = result * PRIME + ($importTime == null ? 43 : $importTime.hashCode());
        final Object $wxIncomeAmount = this.getWxIncomeAmount();
        result = result * PRIME + ($wxIncomeAmount == null ? 43 : $wxIncomeAmount.hashCode());
        final Object $wxRefundAmount = this.getWxRefundAmount();
        result = result * PRIME + ($wxRefundAmount == null ? 43 : $wxRefundAmount.hashCode());
        final Object $platformIncomeAmount = this.getPlatformIncomeAmount();
        result = result * PRIME + ($platformIncomeAmount == null ? 43 : $platformIncomeAmount.hashCode());
        final Object $platformRefundAmount = this.getPlatformRefundAmount();
        result = result * PRIME + ($platformRefundAmount == null ? 43 : $platformRefundAmount.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyWxPayReconcile(id=" + this.getId() + ", shId=" + this.getShId() + ", billDate=" + this.getBillDate() + ", importTime=" + this.getImportTime() + ", importCount=" + this.getImportCount() + ", wxCount=" + this.getWxCount() + ", wxIncomeAmount=" + this.getWxIncomeAmount() + ", wxRefundAmount=" + this.getWxRefundAmount() + ", platformCount=" + this.getPlatformCount() + ", platformIncomeAmount=" + this.getPlatformIncomeAmount() + ", platformRefundAmount=" + this.getPlatformRefundAmount() + ", abnormalCount=" + this.getAbnormalCount() + ", status=" + this.getStatus() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
