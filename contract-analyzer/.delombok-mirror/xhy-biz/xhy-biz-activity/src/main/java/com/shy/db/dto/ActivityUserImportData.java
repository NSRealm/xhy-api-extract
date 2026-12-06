package com.shy.db.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/10/23
 */
public class ActivityUserImportData {

    @ExcelIgnore
    private Integer rowIndex;

    @ExcelIgnore
    private Long userId;

    @ExcelIgnore
    private Long memberId;

    @ExcelIgnore
    private Long tagId;

    @ExcelIgnore
    private Long feedId;

    @ExcelIgnore
    private Integer isMember;

    @ExcelProperty("姓名")
    private String username;

    @ExcelProperty("活动标签")
    private String tagName;

    @ExcelProperty("票种")
    private String feeName;

    /**
     * 用户手机号码
     */
    @ExcelProperty("手机号")
    private String mobile;

    @ExcelProperty("手机区号")
    private String mobileAreaCode;

    /**
     * 企业名称
     */
    @ExcelProperty("单位名称")
    private String companyName;

    /**
     * 企业职务
     */
    @ExcelProperty("单位职务")
    private String companyJob;

    /**
     * 企业职务
     */
    @ExcelProperty("备注")
    private String note;

    public Long getMemberId() {
        return memberId;
    }

    public void setMemberId(Long memberId) {
        this.memberId = memberId;
    }

    public Long getFeedId() {
        return feedId;
    }

    public void setFeedId(Long feedId) {
        this.feedId = feedId;
    }

    public String getFeeName() {
        return feeName;
    }

    public void setFeeName(String feeName) {
        this.feeName = feeName;
    }

    public Long getTagId() {
        return tagId;
    }

    public void setTagId(Long tagId) {
        this.tagId = tagId;
    }

    public String getTagName() {
        return tagName;
    }

    public void setTagName(String tagName) {
        this.tagName = tagName;
    }

    public Integer getIsMember() {
        return isMember;
    }

    public void setIsMember(Integer isMember) {
        this.isMember = isMember;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public Integer getRowIndex() {
        return rowIndex;
    }

    public void setRowIndex(Integer rowIndex) {
        this.rowIndex = rowIndex;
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

    public String getMobileAreaCode() {
        return mobileAreaCode;
    }

    public void setMobileAreaCode(String mobileAreaCode) {
        this.mobileAreaCode = mobileAreaCode;
    }

    @Override
    public String toString() {
        return "ActivityUserImportData{" +
                "rowIndex=" + rowIndex +
                ", username='" + username + '\'' +
                ", mobile='" + mobile + '\'' +
                ", companyName='" + companyName + '\'' +
                ", companyJob='" + companyJob + '\'' +
                '}';
    }
}
