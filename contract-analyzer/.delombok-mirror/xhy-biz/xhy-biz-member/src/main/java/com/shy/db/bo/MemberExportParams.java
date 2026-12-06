package com.shy.db.bo;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @author lxl
 * @date 2022/8/11
 * @desc
 */
public class MemberExportParams {

    @NotNull(message = "shId can't be null!")
    private Integer shId;

    @NotNull(message = "branchId can't be null!")
    private Integer branchId;

    private String keyword;

    @NotBlank(message = "field can't be null!")
    private String field;

    private Integer memberType;


    private Boolean login;

    private Integer jobId;

    private Integer industryId;

    private Boolean expired;

    private Integer regionCode;

    private Integer nativeCode;

    private Long adminId;

    private Date joinStartTime;

    private Date joinEndTime;

    /**
     * 入会时间排序
     */
    private Boolean joinTimeSort;

    private String gender;

    private String politicGroup;

    /**
     * 是否按会员编号排序
     */
    private Boolean sortByMemberNo;

    /**
     * 导出类型 default 和 fileExcel
     */
    private String exportType;

    @NotNull(message = "fields can't be null!")
    private List<String> fields;

    /**
     * 勾选的会员id
     */
    private List<Long> selectedMemberIds;

    public Boolean getSortByMemberNo() {
        return sortByMemberNo;
    }

    public void setSortByMemberNo(Boolean sortByMemberNo) {
        this.sortByMemberNo = sortByMemberNo;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getPoliticGroup() {
        return politicGroup;
    }

    public void setPoliticGroup(String politicGroup) {
        this.politicGroup = politicGroup;
    }

    public String getExportType() {
        return exportType;
    }

    public void setExportType(String exportType) {
        this.exportType = exportType;
    }

    public Integer getNativeCode() {
        return nativeCode;
    }

    public void setNativeCode(Integer nativeCode) {
        this.nativeCode = nativeCode;
    }

    public Integer getShId() {
        return shId;
    }

    public void setShId(Integer shId) {
        this.shId = shId;
    }

    public Integer getBranchId() {
        return branchId;
    }

    public void setBranchId(Integer branchId) {
        this.branchId = branchId;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public String getField() {
        return field;
    }

    public void setField(String field) {
        this.field = field;
    }

    public Integer getMemberType() {
        return memberType;
    }

    public void setMemberType(Integer memberType) {
        this.memberType = memberType;
    }

    public Boolean getLogin() {
        return login;
    }

    public void setLogin(Boolean login) {
        this.login = login;
    }

    public Integer getJobId() {
        return jobId;
    }

    public void setJobId(Integer jobId) {
        this.jobId = jobId;
    }

    public Integer getIndustryId() {
        return industryId;
    }

    public void setIndustryId(Integer industryId) {
        this.industryId = industryId;
    }

    public Boolean getExpired() {
        return expired;
    }

    public void setExpired(Boolean expired) {
        this.expired = expired;
    }

    public Integer getRegionCode() {
        return regionCode;
    }

    public void setRegionCode(Integer regionCode) {
        this.regionCode = regionCode;
    }

    public Long getAdminId() {
        return adminId;
    }

    public void setAdminId(Long adminId) {
        this.adminId = adminId;
    }

    public Date getJoinStartTime() {
        return joinStartTime;
    }

    public void setJoinStartTime(Date joinStartTime) {
        this.joinStartTime = joinStartTime;
    }

    public Date getJoinEndTime() {
        return joinEndTime;
    }

    public void setJoinEndTime(Date joinEndTime) {
        this.joinEndTime = joinEndTime;
    }

    public void setJoinTimeSort(Boolean joinTimeSort) {
        this.joinTimeSort = joinTimeSort;
    }

    public Boolean getJoinTimeSort() {
        return joinTimeSort;
    }

    public List<String> getFields() {
        return fields;
    }

    public void setFields(List<String> fields) {
        this.fields = fields;
    }

    public List<Long> getSelectedMemberIds() {
        return selectedMemberIds;
    }

    public void setSelectedMemberIds(List<Long> selectedMemberIds) {
        this.selectedMemberIds = selectedMemberIds;
    }
}
