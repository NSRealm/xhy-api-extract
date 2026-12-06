package com.shy.db.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class LoginByEmailDto {
    /**
     * 商会id
     */
    @NotNull(message = "商会id不能为空！")
    private Integer shId;
    /**
     * 微信openId
     */
    @NotBlank(message = "微信openId不能为空！")
    private String wxOpenId;
    /**
     * 姓名
     */
    private String username;
    /**
     * 单位名称
     */
    private String companyName;
    /**
     * 单位职务
     */
    private String companyJob;
    /**
     * 邮箱
     */
    @NotBlank(message = "邮箱不能为空！")
    private String email;
    /**
     * 手机号码
     */
    private String mobile;
    /**
     * 手机区号
     */
    private String mobileAreaCode;
    /**
     * 邮箱验证码
     */
    @NotBlank(message = "验证码不能为空！")
    private String code;

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 微信openId
     */
    public void setWxOpenId(final String wxOpenId) {
        this.wxOpenId = wxOpenId;
    }

    /**
     * 姓名
     */
    public void setUsername(final String username) {
        this.username = username;
    }

    /**
     * 单位名称
     */
    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    /**
     * 单位职务
     */
    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    /**
     * 邮箱
     */
    public void setEmail(final String email) {
        this.email = email;
    }

    /**
     * 手机号码
     */
    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    /**
     * 手机区号
     */
    public void setMobileAreaCode(final String mobileAreaCode) {
        this.mobileAreaCode = mobileAreaCode;
    }

    /**
     * 邮箱验证码
     */
    public void setCode(final String code) {
        this.code = code;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 微信openId
     */
    public String getWxOpenId() {
        return this.wxOpenId;
    }

    /**
     * 姓名
     */
    public String getUsername() {
        return this.username;
    }

    /**
     * 单位名称
     */
    public String getCompanyName() {
        return this.companyName;
    }

    /**
     * 单位职务
     */
    public String getCompanyJob() {
        return this.companyJob;
    }

    /**
     * 邮箱
     */
    public String getEmail() {
        return this.email;
    }

    /**
     * 手机号码
     */
    public String getMobile() {
        return this.mobile;
    }

    /**
     * 手机区号
     */
    public String getMobileAreaCode() {
        return this.mobileAreaCode;
    }

    /**
     * 邮箱验证码
     */
    public String getCode() {
        return this.code;
    }
}
