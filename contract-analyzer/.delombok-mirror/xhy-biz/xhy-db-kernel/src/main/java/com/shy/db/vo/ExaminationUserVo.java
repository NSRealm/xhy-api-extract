package com.shy.db.vo;

import java.util.Date;

/**
 * @author lxl
 * @date 2022/8/1
 * @desc
 */
public class ExaminationUserVo {

    private Long id;

    private Boolean examinationPassed;

    private Date createTime;

    private Long userId;

    private Long memberId;

    private Long examinationId;

    private Long suId;

    private Integer shId;

    private Integer drawNo;

    private String username;

    private String companyName;

    private String companyJob;

    private String jobName;

    private String mobile;

    private Long mcId;

    public Long getMcId() {
        return mcId;
    }

    public void setMcId(Long mcId) {
        this.mcId = mcId;
    }

    public Integer getDrawNo() {
        return drawNo;
    }

    public void setDrawNo(Integer drawNo) {
        this.drawNo = drawNo;
    }

    public Long getMemberId() {
        return memberId;
    }

    public void setMemberId(Long memberId) {
        this.memberId = memberId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Boolean getExaminationPassed() {
        return examinationPassed;
    }

    public void setExaminationPassed(Boolean examinationPassed) {
        this.examinationPassed = examinationPassed;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getExaminationId() {
        return examinationId;
    }

    public void setExaminationId(Long examinationId) {
        this.examinationId = examinationId;
    }

    public Long getSuId() {
        return suId;
    }

    public void setSuId(Long suId) {
        this.suId = suId;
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
}
