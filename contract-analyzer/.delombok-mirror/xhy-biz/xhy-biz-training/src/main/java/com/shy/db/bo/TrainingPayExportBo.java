package com.shy.db.bo;

import com.alibaba.excel.annotation.ExcelProperty;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author lxl
 * @date 2022/3/24
 * @desc
 */
public class TrainingPayExportBo {

    @ExcelProperty("购买时间")
    private Date createTime;

    @ExcelProperty("名称")
    private String title;

    @ExcelProperty("会员等级")
    private String jobName;

    @ExcelProperty("单位名称")
    private String companyName;

    @ExcelProperty("购买人")
    private String username;

    @ExcelProperty("联系方式")
    private String mobile;

    @ExcelProperty("支付金额")
    private BigDecimal totalFee;
    /**
     * pay_type: 1-微信支付，2-支付宝支付，3-人工转账，4-后续拓展
     */
    @ExcelProperty("支付方式")
    private String payType;

    /**
     * 微信支付订单号
     */
    @ExcelProperty("微信支付订单号")
    private String transactionId;

//    @ExcelProperty("开票状态")
//    private String invoice;

    @ExcelProperty("备注")
    private String note;

    public String getJobName() {
        return jobName;
    }

    public void setJobName(String jobName) {
        this.jobName = jobName;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public BigDecimal getTotalFee() {
        return totalFee;
    }

    public void setTotalFee(BigDecimal totalFee) {
        this.totalFee = totalFee;
    }

    public String getPayType() {
        return payType;
    }

    public void setPayType(String payType) {
        this.payType = payType;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }


    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
