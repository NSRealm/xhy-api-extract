package com.shy.db.vo;

import java.util.Date;

/**
 * @author lxl
 * @date 2022/6/23
 * @desc
 */
public class CommitteeMemberDetailVo extends CommitteeMemberVo {

    private String workPlace;

    private String logoPic;

    private String ownAvatar;

    private Date joinTime;

    private Date expireTime;

    private String companyJob;

    private String industryTag;

    private String mobile;

    private String socialDuty;

    private String creditCode;

    public String getWorkPlace() {
        return workPlace;
    }

    public void setWorkPlace(String workPlace) {
        this.workPlace = workPlace;
    }

    public String getLogoPic() {
        return logoPic;
    }

    public void setLogoPic(String logoPic) {
        this.logoPic = logoPic;
    }

    public String getOwnAvatar() {
        return ownAvatar;
    }

    public void setOwnAvatar(String ownAvatar) {
        this.ownAvatar = ownAvatar;
    }

    public Date getJoinTime() {
        return joinTime;
    }

    public void setJoinTime(Date joinTime) {
        this.joinTime = joinTime;
    }

    public Date getExpireTime() {
        return expireTime;
    }

    public void setExpireTime(Date expireTime) {
        this.expireTime = expireTime;
    }

    public String getCompanyJob() {
        return companyJob;
    }

    public void setCompanyJob(String companyJob) {
        this.companyJob = companyJob;
    }

    public String getIndustryTag() {
        return industryTag;
    }

    public void setIndustryTag(String industryTag) {
        this.industryTag = industryTag;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getSocialDuty() {
        return socialDuty;
    }

    public void setSocialDuty(String socialDuty) {
        this.socialDuty = socialDuty;
    }

    public String getCreditCode() {
        return creditCode;
    }

    public void setCreditCode(String creditCode) {
        this.creditCode = creditCode;
    }
}
