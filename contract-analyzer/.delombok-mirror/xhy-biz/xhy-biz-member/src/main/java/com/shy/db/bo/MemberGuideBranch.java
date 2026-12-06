package com.shy.db.bo;

import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/6/4
 */
public class MemberGuideBranch {

    private String jobName;

    private String jobId;

    private List<String> branchName;

    public String getJobName() {
        return jobName;
    }

    public void setJobName(String jobName) {
        this.jobName = jobName;
    }

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public List<String> getBranchName() {
        return branchName;
    }

    public void setBranchName(List<String> branchName) {
        this.branchName = branchName;
    }
}
