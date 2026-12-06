package com.shy.db.bo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/12/13
 */
@ColumnWidth(20)
public class ActivityDonateExport {

    @ExcelProperty("姓名")
    private String username;

    @ExcelProperty("会员等级")
    private String jobName;

    @ExcelProperty("手机号码")
    private String mobile;

    @ExcelProperty("单位名称")
    private String companyName;

    @ExcelProperty("单位职务")
    private String companyJob;

    @ExcelProperty("捐款时间")
    private String createTime;

    @ExcelProperty("总价值")
    private String totalValue;

    @ExcelProperty("捐款方式")
    private String payType;

    @ExcelProperty("状态")
    private String confirmStatus;

    @ExcelProperty("备注")
    private String note;


    public String getTotalValue() {
        return totalValue;
    }

    public void setTotalValue(String totalValue) {
        this.totalValue = totalValue;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getJobName() {
        return jobName;
    }

    public void setJobName(String jobName) {
        this.jobName = jobName;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getCompanyJob() {
        return companyJob;
    }

    public void setCompanyJob(String companyJob) {
        this.companyJob = companyJob;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getPayType() {
        return payType;
    }

    public void setPayType(String payType) {
        this.payType = payType;
    }

    public String getConfirmStatus() {
        return confirmStatus;
    }

    public void setConfirmStatus(String confirmStatus) {
        this.confirmStatus = confirmStatus;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
