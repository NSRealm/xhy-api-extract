package com.declare.entity.vo;

import java.util.Date;

/**
 * 秘书处查看的申报草稿列表行。
 * 只返回联系所需字段，避免把流程/表单等正式记录数据带进草稿弹窗。
 */
public class DeclareDraftRecordVo {
    private Long id;
    /**
     * 申报名称（记录上的项目名称）
     */
    private String projectName;
    /**
     * 申报类型
     */
    private String projectType;
    /**
     * 申报单位（表单单位名称，多份逗号拼接）
     */
    private String declareCompany;
    /**
     * 申报人员（表单申报人姓名，多份逗号拼接）
     */
    private String declareUsers;
    /**
     * 联系人
     */
    private String contactName;
    /**
     * 联系方式（手机号）
     */
    private String contactMobile;
    /**
     * 提交人
     */
    private String submitUsername;
    /**
     * 提交人手机号
     */
    private String submitMobile;
    /**
     * 草稿提交/最近保存时间（草稿无正式申报时间，取 updateTime）
     */
    private Date submitTime;

    public DeclareDraftRecordVo() {
    }

    public Long getId() {
        return this.id;
    }

    /**
     * 申报名称（记录上的项目名称）
     */
    public String getProjectName() {
        return this.projectName;
    }

    /**
     * 申报类型
     */
    public String getProjectType() {
        return this.projectType;
    }

    /**
     * 申报单位（表单单位名称，多份逗号拼接）
     */
    public String getDeclareCompany() {
        return this.declareCompany;
    }

    /**
     * 申报人员（表单申报人姓名，多份逗号拼接）
     */
    public String getDeclareUsers() {
        return this.declareUsers;
    }

    /**
     * 联系人
     */
    public String getContactName() {
        return this.contactName;
    }

    /**
     * 联系方式（手机号）
     */
    public String getContactMobile() {
        return this.contactMobile;
    }

    /**
     * 提交人
     */
    public String getSubmitUsername() {
        return this.submitUsername;
    }

    /**
     * 提交人手机号
     */
    public String getSubmitMobile() {
        return this.submitMobile;
    }

    /**
     * 草稿提交/最近保存时间（草稿无正式申报时间，取 updateTime）
     */
    public Date getSubmitTime() {
        return this.submitTime;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 申报名称（记录上的项目名称）
     */
    public void setProjectName(final String projectName) {
        this.projectName = projectName;
    }

    /**
     * 申报类型
     */
    public void setProjectType(final String projectType) {
        this.projectType = projectType;
    }

    /**
     * 申报单位（表单单位名称，多份逗号拼接）
     */
    public void setDeclareCompany(final String declareCompany) {
        this.declareCompany = declareCompany;
    }

    /**
     * 申报人员（表单申报人姓名，多份逗号拼接）
     */
    public void setDeclareUsers(final String declareUsers) {
        this.declareUsers = declareUsers;
    }

    /**
     * 联系人
     */
    public void setContactName(final String contactName) {
        this.contactName = contactName;
    }

    /**
     * 联系方式（手机号）
     */
    public void setContactMobile(final String contactMobile) {
        this.contactMobile = contactMobile;
    }

    /**
     * 提交人
     */
    public void setSubmitUsername(final String submitUsername) {
        this.submitUsername = submitUsername;
    }

    /**
     * 提交人手机号
     */
    public void setSubmitMobile(final String submitMobile) {
        this.submitMobile = submitMobile;
    }

    /**
     * 草稿提交/最近保存时间（草稿无正式申报时间，取 updateTime）
     */
    public void setSubmitTime(final Date submitTime) {
        this.submitTime = submitTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DeclareDraftRecordVo)) return false;
        final DeclareDraftRecordVo other = (DeclareDraftRecordVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$projectName = this.getProjectName();
        final Object other$projectName = other.getProjectName();
        if (this$projectName == null ? other$projectName != null : !this$projectName.equals(other$projectName)) return false;
        final Object this$projectType = this.getProjectType();
        final Object other$projectType = other.getProjectType();
        if (this$projectType == null ? other$projectType != null : !this$projectType.equals(other$projectType)) return false;
        final Object this$declareCompany = this.getDeclareCompany();
        final Object other$declareCompany = other.getDeclareCompany();
        if (this$declareCompany == null ? other$declareCompany != null : !this$declareCompany.equals(other$declareCompany)) return false;
        final Object this$declareUsers = this.getDeclareUsers();
        final Object other$declareUsers = other.getDeclareUsers();
        if (this$declareUsers == null ? other$declareUsers != null : !this$declareUsers.equals(other$declareUsers)) return false;
        final Object this$contactName = this.getContactName();
        final Object other$contactName = other.getContactName();
        if (this$contactName == null ? other$contactName != null : !this$contactName.equals(other$contactName)) return false;
        final Object this$contactMobile = this.getContactMobile();
        final Object other$contactMobile = other.getContactMobile();
        if (this$contactMobile == null ? other$contactMobile != null : !this$contactMobile.equals(other$contactMobile)) return false;
        final Object this$submitUsername = this.getSubmitUsername();
        final Object other$submitUsername = other.getSubmitUsername();
        if (this$submitUsername == null ? other$submitUsername != null : !this$submitUsername.equals(other$submitUsername)) return false;
        final Object this$submitMobile = this.getSubmitMobile();
        final Object other$submitMobile = other.getSubmitMobile();
        if (this$submitMobile == null ? other$submitMobile != null : !this$submitMobile.equals(other$submitMobile)) return false;
        final Object this$submitTime = this.getSubmitTime();
        final Object other$submitTime = other.getSubmitTime();
        if (this$submitTime == null ? other$submitTime != null : !this$submitTime.equals(other$submitTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DeclareDraftRecordVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $projectName = this.getProjectName();
        result = result * PRIME + ($projectName == null ? 43 : $projectName.hashCode());
        final Object $projectType = this.getProjectType();
        result = result * PRIME + ($projectType == null ? 43 : $projectType.hashCode());
        final Object $declareCompany = this.getDeclareCompany();
        result = result * PRIME + ($declareCompany == null ? 43 : $declareCompany.hashCode());
        final Object $declareUsers = this.getDeclareUsers();
        result = result * PRIME + ($declareUsers == null ? 43 : $declareUsers.hashCode());
        final Object $contactName = this.getContactName();
        result = result * PRIME + ($contactName == null ? 43 : $contactName.hashCode());
        final Object $contactMobile = this.getContactMobile();
        result = result * PRIME + ($contactMobile == null ? 43 : $contactMobile.hashCode());
        final Object $submitUsername = this.getSubmitUsername();
        result = result * PRIME + ($submitUsername == null ? 43 : $submitUsername.hashCode());
        final Object $submitMobile = this.getSubmitMobile();
        result = result * PRIME + ($submitMobile == null ? 43 : $submitMobile.hashCode());
        final Object $submitTime = this.getSubmitTime();
        result = result * PRIME + ($submitTime == null ? 43 : $submitTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DeclareDraftRecordVo(id=" + this.getId() + ", projectName=" + this.getProjectName() + ", projectType=" + this.getProjectType() + ", declareCompany=" + this.getDeclareCompany() + ", declareUsers=" + this.getDeclareUsers() + ", contactName=" + this.getContactName() + ", contactMobile=" + this.getContactMobile() + ", submitUsername=" + this.getSubmitUsername() + ", submitMobile=" + this.getSubmitMobile() + ", submitTime=" + this.getSubmitTime() + ")";
    }
}
