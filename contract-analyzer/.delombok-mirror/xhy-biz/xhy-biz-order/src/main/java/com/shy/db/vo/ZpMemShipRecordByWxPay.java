package com.shy.db.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import java.math.BigDecimal;
import java.util.Date;

public class ZpMemShipRecordByWxPay {
    @ExcelIgnore
    private Long id;
    @ExcelProperty("订单号")
    private String transactionId;
    @ExcelProperty("金额")
    private BigDecimal totalFee;
    @ExcelProperty("交易日期")
    private Date createTime;
    @ExcelProperty("姓名")
    private String username;
    @ExcelProperty("单位名称")
    private String companyName;
    @ExcelProperty("支付方式")
    private String payTypeShow;
    @ExcelProperty("手机号")
    private String mobile;
    @ExcelProperty("状态")
    private String status;
    @ExcelIgnore
    private Date refundTime;
    @ExcelIgnore
    private String companyJob;
    @ExcelIgnore
    private Long userId;
    @ExcelIgnore
    private Integer payType;

    public ZpMemShipRecordByWxPay() {
    }

    public Long getId() {
        return this.id;
    }

    public String getTransactionId() {
        return this.transactionId;
    }

    public BigDecimal getTotalFee() {
        return this.totalFee;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public String getUsername() {
        return this.username;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getPayTypeShow() {
        return this.payTypeShow;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getStatus() {
        return this.status;
    }

    public Date getRefundTime() {
        return this.refundTime;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Integer getPayType() {
        return this.payType;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setTransactionId(final String transactionId) {
        this.transactionId = transactionId;
    }

    public void setTotalFee(final BigDecimal totalFee) {
        this.totalFee = totalFee;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setPayTypeShow(final String payTypeShow) {
        this.payTypeShow = payTypeShow;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setStatus(final String status) {
        this.status = status;
    }

    public void setRefundTime(final Date refundTime) {
        this.refundTime = refundTime;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setPayType(final Integer payType) {
        this.payType = payType;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpMemShipRecordByWxPay)) return false;
        final ZpMemShipRecordByWxPay other = (ZpMemShipRecordByWxPay) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$payType = this.getPayType();
        final Object other$payType = other.getPayType();
        if (this$payType == null ? other$payType != null : !this$payType.equals(other$payType)) return false;
        final Object this$transactionId = this.getTransactionId();
        final Object other$transactionId = other.getTransactionId();
        if (this$transactionId == null ? other$transactionId != null : !this$transactionId.equals(other$transactionId)) return false;
        final Object this$totalFee = this.getTotalFee();
        final Object other$totalFee = other.getTotalFee();
        if (this$totalFee == null ? other$totalFee != null : !this$totalFee.equals(other$totalFee)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$payTypeShow = this.getPayTypeShow();
        final Object other$payTypeShow = other.getPayTypeShow();
        if (this$payTypeShow == null ? other$payTypeShow != null : !this$payTypeShow.equals(other$payTypeShow)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$refundTime = this.getRefundTime();
        final Object other$refundTime = other.getRefundTime();
        if (this$refundTime == null ? other$refundTime != null : !this$refundTime.equals(other$refundTime)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpMemShipRecordByWxPay;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $payType = this.getPayType();
        result = result * PRIME + ($payType == null ? 43 : $payType.hashCode());
        final Object $transactionId = this.getTransactionId();
        result = result * PRIME + ($transactionId == null ? 43 : $transactionId.hashCode());
        final Object $totalFee = this.getTotalFee();
        result = result * PRIME + ($totalFee == null ? 43 : $totalFee.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $payTypeShow = this.getPayTypeShow();
        result = result * PRIME + ($payTypeShow == null ? 43 : $payTypeShow.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $refundTime = this.getRefundTime();
        result = result * PRIME + ($refundTime == null ? 43 : $refundTime.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpMemShipRecordByWxPay(id=" + this.getId() + ", transactionId=" + this.getTransactionId() + ", totalFee=" + this.getTotalFee() + ", createTime=" + this.getCreateTime() + ", username=" + this.getUsername() + ", companyName=" + this.getCompanyName() + ", payTypeShow=" + this.getPayTypeShow() + ", mobile=" + this.getMobile() + ", status=" + this.getStatus() + ", refundTime=" + this.getRefundTime() + ", companyJob=" + this.getCompanyJob() + ", userId=" + this.getUserId() + ", payType=" + this.getPayType() + ")";
    }
}
