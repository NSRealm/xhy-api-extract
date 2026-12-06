package com.shy.db.vo;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/9/18
 */
public class HonestyMember {

    /**
     * 用户id
     */
    private Long id;

    /**
     * 商会id
     */
    private Integer shId;

    /**
     * 用户名称
     */
    private String username;

    /**
     * 用户微信头像图片
     */
    private String wxAvatar;

    /**
     * 用户个人头像图片
     */
    private String ownAvatar;

    /**
     * 用户手机号码
     */
    private String mobile;

    private String jobName;

    private String companyName;

    private String companyJob;

    private Boolean partakeAssess;

    private Boolean assessed;

    public Boolean getAssessed() {
        return assessed;
    }

    public void setAssessed(Boolean assessed) {
        this.assessed = assessed;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getShId() {
        return shId;
    }

    public void setShId(Integer shId) {
        this.shId = shId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getWxAvatar() {
        return wxAvatar;
    }

    public void setWxAvatar(String wxAvatar) {
        this.wxAvatar = wxAvatar;
    }

    public String getOwnAvatar() {
        return ownAvatar;
    }

    public void setOwnAvatar(String ownAvatar) {
        this.ownAvatar = ownAvatar;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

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

    public String getCompanyJob() {
        return companyJob;
    }

    public void setCompanyJob(String companyJob) {
        this.companyJob = companyJob;
    }

    public Boolean getPartakeAssess() {
        return partakeAssess;
    }

    public void setPartakeAssess(Boolean partakeAssess) {
        this.partakeAssess = partakeAssess;
    }
}
