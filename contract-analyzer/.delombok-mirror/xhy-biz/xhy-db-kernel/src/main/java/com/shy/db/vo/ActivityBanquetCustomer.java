package com.shy.db.vo;

import com.shy.db.spi.activity.TagInfoInclude;

/**
 * 宴会排座vo类
 *
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/10/26
 */
public class ActivityBanquetCustomer implements TagInfoInclude {
    private Integer groupId;
    private Integer tableOrder;
    private String tableName;
    private String tagName;
    private Long id;
    /**
     * 姓名
     */
    private String username;
    /**
     * 公司名字
     */
    private String companyName;
    /**
     * 手机号
     */
    private String mobile;
    /**
     * 商会职务
     */
    private String jobName;
    /**
     * 公司职务
     */
    private String companyJob;
    private Boolean seated;
    private Integer registrationTrue;
    private Integer sortOrder;
    private Integer isMember;
    private Long memberId;
    private Boolean checkStatus;

    @Override
    public Long selfSignUserId() {
        return this.getId();
    }

    @Override
    public void putTagName(String tagName) {
        this.setTagName(tagName);
    }

    public ActivityBanquetCustomer() {
    }

    public Integer getGroupId() {
        return this.groupId;
    }

    public Integer getTableOrder() {
        return this.tableOrder;
    }

    public String getTableName() {
        return this.tableName;
    }

    public String getTagName() {
        return this.tagName;
    }

    public Long getId() {
        return this.id;
    }

    /**
     * 姓名
     */
    public String getUsername() {
        return this.username;
    }

    /**
     * 公司名字
     */
    public String getCompanyName() {
        return this.companyName;
    }

    /**
     * 手机号
     */
    public String getMobile() {
        return this.mobile;
    }

    /**
     * 商会职务
     */
    public String getJobName() {
        return this.jobName;
    }

    /**
     * 公司职务
     */
    public String getCompanyJob() {
        return this.companyJob;
    }

    public Boolean getSeated() {
        return this.seated;
    }

    public Integer getRegistrationTrue() {
        return this.registrationTrue;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Integer getIsMember() {
        return this.isMember;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Boolean getCheckStatus() {
        return this.checkStatus;
    }

    public void setGroupId(final Integer groupId) {
        this.groupId = groupId;
    }

    public void setTableOrder(final Integer tableOrder) {
        this.tableOrder = tableOrder;
    }

    public void setTableName(final String tableName) {
        this.tableName = tableName;
    }

    public void setTagName(final String tagName) {
        this.tagName = tagName;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 姓名
     */
    public void setUsername(final String username) {
        this.username = username;
    }

    /**
     * 公司名字
     */
    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    /**
     * 手机号
     */
    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    /**
     * 商会职务
     */
    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    /**
     * 公司职务
     */
    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setSeated(final Boolean seated) {
        this.seated = seated;
    }

    public void setRegistrationTrue(final Integer registrationTrue) {
        this.registrationTrue = registrationTrue;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setIsMember(final Integer isMember) {
        this.isMember = isMember;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setCheckStatus(final Boolean checkStatus) {
        this.checkStatus = checkStatus;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityBanquetCustomer)) return false;
        final ActivityBanquetCustomer other = (ActivityBanquetCustomer) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$groupId = this.getGroupId();
        final Object other$groupId = other.getGroupId();
        if (this$groupId == null ? other$groupId != null : !this$groupId.equals(other$groupId)) return false;
        final Object this$tableOrder = this.getTableOrder();
        final Object other$tableOrder = other.getTableOrder();
        if (this$tableOrder == null ? other$tableOrder != null : !this$tableOrder.equals(other$tableOrder)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$seated = this.getSeated();
        final Object other$seated = other.getSeated();
        if (this$seated == null ? other$seated != null : !this$seated.equals(other$seated)) return false;
        final Object this$registrationTrue = this.getRegistrationTrue();
        final Object other$registrationTrue = other.getRegistrationTrue();
        if (this$registrationTrue == null ? other$registrationTrue != null : !this$registrationTrue.equals(other$registrationTrue)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$isMember = this.getIsMember();
        final Object other$isMember = other.getIsMember();
        if (this$isMember == null ? other$isMember != null : !this$isMember.equals(other$isMember)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$checkStatus = this.getCheckStatus();
        final Object other$checkStatus = other.getCheckStatus();
        if (this$checkStatus == null ? other$checkStatus != null : !this$checkStatus.equals(other$checkStatus)) return false;
        final Object this$tableName = this.getTableName();
        final Object other$tableName = other.getTableName();
        if (this$tableName == null ? other$tableName != null : !this$tableName.equals(other$tableName)) return false;
        final Object this$tagName = this.getTagName();
        final Object other$tagName = other.getTagName();
        if (this$tagName == null ? other$tagName != null : !this$tagName.equals(other$tagName)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityBanquetCustomer;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $groupId = this.getGroupId();
        result = result * PRIME + ($groupId == null ? 43 : $groupId.hashCode());
        final Object $tableOrder = this.getTableOrder();
        result = result * PRIME + ($tableOrder == null ? 43 : $tableOrder.hashCode());
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $seated = this.getSeated();
        result = result * PRIME + ($seated == null ? 43 : $seated.hashCode());
        final Object $registrationTrue = this.getRegistrationTrue();
        result = result * PRIME + ($registrationTrue == null ? 43 : $registrationTrue.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $isMember = this.getIsMember();
        result = result * PRIME + ($isMember == null ? 43 : $isMember.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $checkStatus = this.getCheckStatus();
        result = result * PRIME + ($checkStatus == null ? 43 : $checkStatus.hashCode());
        final Object $tableName = this.getTableName();
        result = result * PRIME + ($tableName == null ? 43 : $tableName.hashCode());
        final Object $tagName = this.getTagName();
        result = result * PRIME + ($tagName == null ? 43 : $tagName.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityBanquetCustomer(groupId=" + this.getGroupId() + ", tableOrder=" + this.getTableOrder() + ", tableName=" + this.getTableName() + ", tagName=" + this.getTagName() + ", id=" + this.getId() + ", username=" + this.getUsername() + ", companyName=" + this.getCompanyName() + ", mobile=" + this.getMobile() + ", jobName=" + this.getJobName() + ", companyJob=" + this.getCompanyJob() + ", seated=" + this.getSeated() + ", registrationTrue=" + this.getRegistrationTrue() + ", sortOrder=" + this.getSortOrder() + ", isMember=" + this.getIsMember() + ", memberId=" + this.getMemberId() + ", checkStatus=" + this.getCheckStatus() + ")";
    }
}
