package com.shy.db.vo;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/9/26
 */
public class DataSpaceVo {

    private Integer memberNum;

    private Integer supplyNum;

    private Integer activityNum;

    private Integer newsNum;

    private Integer companyServiceNum;

    private List<Map<String, Integer>> industrySort;

    private List<Map<String, Integer>> branchMemberNums;

    private List<String> hotBranches;

    private List<String> increaseBranches;

    public Integer getMemberNum() {
        return memberNum;
    }

    public void setMemberNum(Integer memberNum) {
        this.memberNum = memberNum;
    }

    public Integer getSupplyNum() {
        return supplyNum;
    }

    public void setSupplyNum(Integer supplyNum) {
        this.supplyNum = supplyNum;
    }

    public Integer getActivityNum() {
        return activityNum;
    }

    public void setActivityNum(Integer activityNum) {
        this.activityNum = activityNum;
    }

    public Integer getNewsNum() {
        return newsNum;
    }

    public void setNewsNum(Integer newsNum) {
        this.newsNum = newsNum;
    }

    public Integer getCompanyServiceNum() {
        return companyServiceNum;
    }

    public void setCompanyServiceNum(Integer companyServiceNum) {
        this.companyServiceNum = companyServiceNum;
    }

    public List<Map<String, Integer>> getIndustrySort() {
        return industrySort;
    }

    public void setIndustrySort(List<Map<String, Integer>> industrySort) {
        this.industrySort = industrySort;
    }

    public List<Map<String, Integer>> getBranchMemberNums() {
        return branchMemberNums;
    }

    public void setBranchMemberNums(List<Map<String, Integer>> branchMemberNums) {
        this.branchMemberNums = branchMemberNums;
    }

    public List<String> getHotBranches() {
        return hotBranches;
    }

    public void setHotBranches(List<String> hotBranches) {
        this.hotBranches = hotBranches;
    }

    public List<String> getIncreaseBranches() {
        return increaseBranches;
    }

    public void setIncreaseBranches(List<String> increaseBranches) {
        this.increaseBranches = increaseBranches;
    }

}
