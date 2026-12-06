package com.shy.db.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.shy.common.bo.TkPayNotifyBo;
import com.shy.db.entity.TkPayNotify;
import com.shy.db.entity.XhyMembershipPayment;
import java.math.BigDecimal;
import java.util.Date;

public class PayNotifyImportDto {
    @ExcelIgnore
    private Long userId;
    @ExcelIgnore
    private Long memberId;
    @ExcelIgnore
    private Integer jobId;
    @ExcelIgnore
    private Integer payType;
    @ExcelProperty("缴费时间")
    private Date time;
    @ExcelProperty("缴费主体")
    private String subjectName;
    @ExcelProperty("缴费职务")
    private String payDuty;
    @ExcelProperty("缴费金额")
    private String totalFee;
    @ExcelProperty("缴费起始日")
    private Date startTime;
    @ExcelProperty("缴费至")
    private Date endTime;
    @ExcelProperty("支付方式")
    private String payTypeStr;
    @ExcelIgnore
    private Integer paymentId;
    @ExcelIgnore
    private Integer rowIdx;
    @ExcelIgnore
    private Integer branchId;

    public XhyMembershipPayment trans2Payment(Integer shId) {
        XhyMembershipPayment payment = new XhyMembershipPayment();
        payment.setShId(shId);
        payment.setId(this.getPaymentId());
        payment.setBranchId(this.getBranchId());
        payment.setMemberId(this.getMemberId());
        payment.setJobId(this.getJobId());
        payment.setPayment(new BigDecimal(this.getTotalFee()));
        payment.setStartTime(this.getStartTime());
        payment.setEndTime(this.getEndTime());
        payment.setEffectiveTime(this.getEndTime());
        payment.setCreateTime(this.getTime());
        return payment;
    }

    public TkPayNotify trans2Order(Integer shId) {
        TkPayNotify notify = new TkPayNotify();
        notify.setShId(shId);
        notify.setBranchId(this.getBranchId());
        notify.setUserId(this.getUserId());
        notify.setMemberId(this.getMemberId());
        notify.setOrderType(1);
        notify.setOrderSn(this.getJobId().toString());
        notify.setTotalFee(new BigDecimal(this.getTotalFee()));
        notify.setPayType(this.getPayType());
        notify.setCreateTime(new Date());
        notify.setUpdateTime(new Date());
        notify.setPayStatus(1);
        notify.setPayTime(new Date());
        return notify;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Integer getJobId() {
        return this.jobId;
    }

    public Integer getPayType() {
        return this.payType;
    }

    public Date getTime() {
        return this.time;
    }

    public String getSubjectName() {
        return this.subjectName;
    }

    public String getPayDuty() {
        return this.payDuty;
    }

    public String getTotalFee() {
        return this.totalFee;
    }

    public Date getStartTime() {
        return this.startTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    public String getPayTypeStr() {
        return this.payTypeStr;
    }

    public Integer getPaymentId() {
        return this.paymentId;
    }

    public Integer getRowIdx() {
        return this.rowIdx;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setJobId(final Integer jobId) {
        this.jobId = jobId;
    }

    public void setPayType(final Integer payType) {
        this.payType = payType;
    }

    public void setTime(final Date time) {
        this.time = time;
    }

    public void setSubjectName(final String subjectName) {
        this.subjectName = subjectName;
    }

    public void setPayDuty(final String payDuty) {
        this.payDuty = payDuty;
    }

    public void setTotalFee(final String totalFee) {
        this.totalFee = totalFee;
    }

    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    public void setPayTypeStr(final String payTypeStr) {
        this.payTypeStr = payTypeStr;
    }

    public void setPaymentId(final Integer paymentId) {
        this.paymentId = paymentId;
    }

    public void setRowIdx(final Integer rowIdx) {
        this.rowIdx = rowIdx;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }
}
