package com.shy.db.vo;

import com.shy.db.entity.TKJob;

import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/7/19
 */
public class OrgJobs {

    private String orgName;

    private Integer orgId;

    private List<TKJob> jobs;

    public String getOrgName() {
        return orgName;
    }

    public void setOrgName(String orgName) {
        this.orgName = orgName;
    }

    public Integer getOrgId() {
        return orgId;
    }

    public void setOrgId(Integer orgId) {
        this.orgId = orgId;
    }

    public List<TKJob> getJobs() {
        return jobs;
    }

    public void setJobs(List<TKJob> jobs) {
        this.jobs = jobs;
    }
}
