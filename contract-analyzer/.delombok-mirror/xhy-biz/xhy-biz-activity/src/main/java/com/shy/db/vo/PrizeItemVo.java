package com.shy.db.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/7/31
 */
public class PrizeItemVo {

    @ExcelProperty("奖项")
    private String prizeLevel;

    /**
     * 中奖人id
     */
    @ExcelIgnore
    private Long userId;

    @ExcelIgnore
    private Integer shId;

    /**
     * 中奖人名字
     */
    @ExcelProperty("中奖人")
    private String username;

    @ExcelProperty("会员身份")
    private String chamberJob;

    @ExcelProperty("单位名称")
    private String company;

    @ExcelProperty("单位职务")
    private String companyJob;

    @ExcelProperty("联系方式")
    private String mobile;

    @ExcelProperty("中奖时间")
    private Date createTime;

    /**
     * 领奖时间
     */
    @ExcelProperty("领奖时间")
    private Date receiveTime;

    public Integer getShId() {
        return shId;
    }

    public void setShId(Integer shId) {
        this.shId = shId;
    }

    public String getPrizeLevel() {
        return prizeLevel;
    }

    public void setPrizeLevel(String prizeLevel) {
        this.prizeLevel = prizeLevel;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getCompanyJob() {
        return companyJob;
    }

    public void setCompanyJob(String companyJob) {
        this.companyJob = companyJob;
    }

    public String getChamberJob() {
        return chamberJob;
    }

    public void setChamberJob(String chamberJob) {
        this.chamberJob = chamberJob;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public Date getReceiveTime() {
        return receiveTime;
    }

    public void setReceiveTime(Date receiveTime) {
        this.receiveTime = receiveTime;
    }
}
