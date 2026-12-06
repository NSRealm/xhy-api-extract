package com.shy.db.bo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;

import java.math.BigDecimal;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/10/28
 */
@ColumnWidth(25)
public class ExpiredMemberExportBo {

    @ExcelIgnore
    private Long id;

    @ExcelIgnore
    private Integer sortOrder;

    @ExcelProperty("姓名")
    private String username;

    @ExcelProperty("会员编号")
    private String memberNo;

    @ExcelProperty("会员等级")
    private String jobName;

    @ExcelProperty("单位名称")
    private String companyName;

    @ExcelProperty("单位职务")
    private String companyJob;

    @ExcelProperty("手机号")
    private String mobile;

    @ExcelProperty("联系人姓名")
    private String contactName;

    @ExcelProperty("联系人手机号")
    private String contactMobile;

    @ExcelProperty("已缴费至")
    private String payedTo;

    @ExcelProperty("待缴费用")
    private BigDecimal membershipFees;

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMemberNo() {
        return memberNo;
    }

    public void setMemberNo(String memberNo) {
        this.memberNo = memberNo;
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

    public String getPayedTo() {
        return payedTo;
    }

    public void setPayedTo(String payedTo) {
        this.payedTo = payedTo;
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

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getContactName() {
        return contactName;
    }

    public void setContactName(String contactName) {
        this.contactName = contactName;
    }

    public String getContactMobile() {
        return contactMobile;
    }

    public void setContactMobile(String contactMobile) {
        this.contactMobile = contactMobile;
    }

    public BigDecimal getMembershipFees() {
        return membershipFees;
    }

    public void setMembershipFees(BigDecimal membershipFees) {
        this.membershipFees = membershipFees;
    }
}
