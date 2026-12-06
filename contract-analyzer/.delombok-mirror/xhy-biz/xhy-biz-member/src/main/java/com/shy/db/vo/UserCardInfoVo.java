package com.shy.db.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.shy.common.enums.GenderEnum;
import com.shy.common.util.CommonUtil;

public class UserCardInfoVo {
    private Long userId;
    private Long memberId;
    private String username;
    private String companyName;
    private String companyJob;
    private String ownAvatar;
    private String jobName;
    private String mobile;
    private String gender;
    private String genderShow;
    private String nation;
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private java.sql.Date birthday;
    private String nativeCode;
    private String nativeCodeShow;
    private String education;
    private String positionalTitles;
    private String bankCardNo;
    private String bank;

    public String getGenderShow() {
        return CommonUtil.isNotBlank(gender) ? GenderEnum.getByGender(gender) : null;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setOwnAvatar(final String ownAvatar) {
        this.ownAvatar = ownAvatar;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setGender(final String gender) {
        this.gender = gender;
    }

    public void setGenderShow(final String genderShow) {
        this.genderShow = genderShow;
    }

    public void setNation(final String nation) {
        this.nation = nation;
    }

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    public void setBirthday(final java.sql.Date birthday) {
        this.birthday = birthday;
    }

    public void setNativeCode(final String nativeCode) {
        this.nativeCode = nativeCode;
    }

    public void setNativeCodeShow(final String nativeCodeShow) {
        this.nativeCodeShow = nativeCodeShow;
    }

    public void setEducation(final String education) {
        this.education = education;
    }

    public void setPositionalTitles(final String positionalTitles) {
        this.positionalTitles = positionalTitles;
    }

    public void setBankCardNo(final String bankCardNo) {
        this.bankCardNo = bankCardNo;
    }

    public void setBank(final String bank) {
        this.bank = bank;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public String getUsername() {
        return this.username;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getOwnAvatar() {
        return this.ownAvatar;
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getGender() {
        return this.gender;
    }

    public String getNation() {
        return this.nation;
    }

    public java.sql.Date getBirthday() {
        return this.birthday;
    }

    public String getNativeCode() {
        return this.nativeCode;
    }

    public String getNativeCodeShow() {
        return this.nativeCodeShow;
    }

    public String getEducation() {
        return this.education;
    }

    public String getPositionalTitles() {
        return this.positionalTitles;
    }

    public String getBankCardNo() {
        return this.bankCardNo;
    }

    public String getBank() {
        return this.bank;
    }
}
