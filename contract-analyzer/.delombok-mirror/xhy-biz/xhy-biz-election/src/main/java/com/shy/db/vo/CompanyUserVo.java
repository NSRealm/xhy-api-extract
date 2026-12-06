package com.shy.db.vo;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhaoli
 * @date 2022/12/7
 * @desc
 */
public class CompanyUserVo {

    private Long memberId;

    private String companyName;

    private String jobName;

    private Integer memberType;

    private List<UserSimpleVo> memberUsers = new ArrayList<>();

    public List<UserSimpleVo> getMemberUsers() {
        return memberUsers;
    }

    public void setMemberUsers(List<UserSimpleVo> memberUsers) {
        this.memberUsers = memberUsers;
    }

    public Long getMemberId() {
        return memberId;
    }

    public void setMemberId(Long memberId) {
        this.memberId = memberId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getJobName() {
        return jobName;
    }

    public void setJobName(String jobName) {
        this.jobName = jobName;
    }

    public Integer getMemberType() {
        return memberType;
    }

    public void setMemberType(Integer memberType) {
        this.memberType = memberType;
    }
}
