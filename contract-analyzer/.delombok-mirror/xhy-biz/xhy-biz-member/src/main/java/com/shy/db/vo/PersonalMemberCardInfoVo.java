package com.shy.db.vo;

public class PersonalMemberCardInfoVo extends MemberCardInfoVo {
    /**
     * 个人头像
     */
    private String ownAvatar;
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
     * 个人头像
     */
    public void setOwnAvatar(final String ownAvatar) {
        this.ownAvatar = ownAvatar;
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
     * 个人头像
     */
    public String getOwnAvatar() {
        return this.ownAvatar;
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
}
