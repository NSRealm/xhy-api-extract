package com.shy.db.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.common.annotation.Desensitization;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.enums.DesensitizationTypeEnum;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.itfc.ListColumnItem;
import com.shy.common.dto.UserIdentityDto;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class UserManageVo implements ListColumnItem {
    @ExcelIgnore
    private Integer shId;
    @ExcelIgnore
    private Long companyId;
    @ExcelIgnore
    private Long userId;
    @ExcelIgnore
    private String ownAvatar;
    @ExcelIgnore
    private String email;
    @ExcelIgnore
    private String politicGroup;
    @ExcelIgnore
    private Long memberId;
    @ExcelProperty("姓名")
    private String username;
    @ExcelIgnore
    private String adminName;
    @ExcelProperty("单位名称")
    private String companyName;
    @ExcelProperty("单位职务")
    private String companyJob;
    @ExcelIgnore
    private String workPlace;
    @ExcelProperty("手机号")
    @Desensitization(DesensitizationTypeEnum.MOBILE_PHONE)
    private String mobile;
    @ExcelIgnore
    private List<UserIdentityDto> identityList = new ArrayList<>(0);
    @JsonIgnore
    @ExcelIgnore
    private Long expertId;
    @JsonIgnore
    @ExcelIgnore
    private Integer userType;
    @JsonIgnore
    @ExcelIgnore
    private Integer sortOrder;
    @JsonIgnore
    @ExcelIgnore
    private Integer jobSort;
    @JsonIgnore
    @ExcelIgnore
    private Integer branchId;
    @ExcelIgnore
    private Boolean authStatus;
    @ExcelIgnore
    private Boolean reception;
    /**
     * 该单位下未认证的员工数量
     */
    @ExcelIgnore
    private Integer uncertifiedCount;
    /**
     * 身份，用','隔开
     */
    @JsonIgnore
    @ExcelProperty("身份")
    private String identity;
    @ExcelProperty("登录时间")
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private Date loginTime;
    @JsonIgnore
    @ExcelIgnore
    private String jobName;
    @ExcelIgnore
    private Date createTime;
    @ExcelIgnore
    private Map<Long, List<FormAnswerItem>> fieldAnswers;
    /**
     * 该单位的接待人id
     */
    @ExcelIgnore
    private Long receptionUserId;
    /**
     * 该单位的接待人名称
     */
    @ExcelIgnore
    private String receptionUserName;

    @Override
    public Long getId() {
        return userId;
    }

    @Override
    public Boolean hasRefSubjectFields() {
        return true;
    }

    @Override
    public SubjectEnum formSubject() {
        return SubjectEnum.PERSON_FIELD_FORM;
    }

    @Override
    public Long getSubjectId() {
        return userId;
    }

    public UserManageVo() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public String getOwnAvatar() {
        return this.ownAvatar;
    }

    public String getEmail() {
        return this.email;
    }

    public String getPoliticGroup() {
        return this.politicGroup;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public String getUsername() {
        return this.username;
    }

    public String getAdminName() {
        return this.adminName;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getWorkPlace() {
        return this.workPlace;
    }

    public String getMobile() {
        return this.mobile;
    }

    public List<UserIdentityDto> getIdentityList() {
        return this.identityList;
    }

    public Long getExpertId() {
        return this.expertId;
    }

    public Integer getUserType() {
        return this.userType;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Integer getJobSort() {
        return this.jobSort;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public Boolean getAuthStatus() {
        return this.authStatus;
    }

    public Boolean getReception() {
        return this.reception;
    }

    /**
     * 该单位下未认证的员工数量
     */
    public Integer getUncertifiedCount() {
        return this.uncertifiedCount;
    }

    /**
     * 身份，用','隔开
     */
    public String getIdentity() {
        return this.identity;
    }

    public Date getLoginTime() {
        return this.loginTime;
    }

    public String getJobName() {
        return this.jobName;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Map<Long, List<FormAnswerItem>> getFieldAnswers() {
        return this.fieldAnswers;
    }

    /**
     * 该单位的接待人id
     */
    public Long getReceptionUserId() {
        return this.receptionUserId;
    }

    /**
     * 该单位的接待人名称
     */
    public String getReceptionUserName() {
        return this.receptionUserName;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setOwnAvatar(final String ownAvatar) {
        this.ownAvatar = ownAvatar;
    }

    public void setEmail(final String email) {
        this.email = email;
    }

    public void setPoliticGroup(final String politicGroup) {
        this.politicGroup = politicGroup;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setAdminName(final String adminName) {
        this.adminName = adminName;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setWorkPlace(final String workPlace) {
        this.workPlace = workPlace;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setIdentityList(final List<UserIdentityDto> identityList) {
        this.identityList = identityList;
    }

    @JsonIgnore
    public void setExpertId(final Long expertId) {
        this.expertId = expertId;
    }

    @JsonIgnore
    public void setUserType(final Integer userType) {
        this.userType = userType;
    }

    @JsonIgnore
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    @JsonIgnore
    public void setJobSort(final Integer jobSort) {
        this.jobSort = jobSort;
    }

    @JsonIgnore
    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setAuthStatus(final Boolean authStatus) {
        this.authStatus = authStatus;
    }

    public void setReception(final Boolean reception) {
        this.reception = reception;
    }

    /**
     * 该单位下未认证的员工数量
     */
    public void setUncertifiedCount(final Integer uncertifiedCount) {
        this.uncertifiedCount = uncertifiedCount;
    }

    /**
     * 身份，用','隔开
     */
    @JsonIgnore
    public void setIdentity(final String identity) {
        this.identity = identity;
    }

    public void setLoginTime(final Date loginTime) {
        this.loginTime = loginTime;
    }

    @JsonIgnore
    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setFieldAnswers(final Map<Long, List<FormAnswerItem>> fieldAnswers) {
        this.fieldAnswers = fieldAnswers;
    }

    /**
     * 该单位的接待人id
     */
    public void setReceptionUserId(final Long receptionUserId) {
        this.receptionUserId = receptionUserId;
    }

    /**
     * 该单位的接待人名称
     */
    public void setReceptionUserName(final String receptionUserName) {
        this.receptionUserName = receptionUserName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof UserManageVo)) return false;
        final UserManageVo other = (UserManageVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$expertId = this.getExpertId();
        final Object other$expertId = other.getExpertId();
        if (this$expertId == null ? other$expertId != null : !this$expertId.equals(other$expertId)) return false;
        final Object this$userType = this.getUserType();
        final Object other$userType = other.getUserType();
        if (this$userType == null ? other$userType != null : !this$userType.equals(other$userType)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$jobSort = this.getJobSort();
        final Object other$jobSort = other.getJobSort();
        if (this$jobSort == null ? other$jobSort != null : !this$jobSort.equals(other$jobSort)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$authStatus = this.getAuthStatus();
        final Object other$authStatus = other.getAuthStatus();
        if (this$authStatus == null ? other$authStatus != null : !this$authStatus.equals(other$authStatus)) return false;
        final Object this$reception = this.getReception();
        final Object other$reception = other.getReception();
        if (this$reception == null ? other$reception != null : !this$reception.equals(other$reception)) return false;
        final Object this$uncertifiedCount = this.getUncertifiedCount();
        final Object other$uncertifiedCount = other.getUncertifiedCount();
        if (this$uncertifiedCount == null ? other$uncertifiedCount != null : !this$uncertifiedCount.equals(other$uncertifiedCount)) return false;
        final Object this$receptionUserId = this.getReceptionUserId();
        final Object other$receptionUserId = other.getReceptionUserId();
        if (this$receptionUserId == null ? other$receptionUserId != null : !this$receptionUserId.equals(other$receptionUserId)) return false;
        final Object this$ownAvatar = this.getOwnAvatar();
        final Object other$ownAvatar = other.getOwnAvatar();
        if (this$ownAvatar == null ? other$ownAvatar != null : !this$ownAvatar.equals(other$ownAvatar)) return false;
        final Object this$email = this.getEmail();
        final Object other$email = other.getEmail();
        if (this$email == null ? other$email != null : !this$email.equals(other$email)) return false;
        final Object this$politicGroup = this.getPoliticGroup();
        final Object other$politicGroup = other.getPoliticGroup();
        if (this$politicGroup == null ? other$politicGroup != null : !this$politicGroup.equals(other$politicGroup)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$adminName = this.getAdminName();
        final Object other$adminName = other.getAdminName();
        if (this$adminName == null ? other$adminName != null : !this$adminName.equals(other$adminName)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$workPlace = this.getWorkPlace();
        final Object other$workPlace = other.getWorkPlace();
        if (this$workPlace == null ? other$workPlace != null : !this$workPlace.equals(other$workPlace)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$identityList = this.getIdentityList();
        final Object other$identityList = other.getIdentityList();
        if (this$identityList == null ? other$identityList != null : !this$identityList.equals(other$identityList)) return false;
        final Object this$identity = this.getIdentity();
        final Object other$identity = other.getIdentity();
        if (this$identity == null ? other$identity != null : !this$identity.equals(other$identity)) return false;
        final Object this$loginTime = this.getLoginTime();
        final Object other$loginTime = other.getLoginTime();
        if (this$loginTime == null ? other$loginTime != null : !this$loginTime.equals(other$loginTime)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$fieldAnswers = this.getFieldAnswers();
        final Object other$fieldAnswers = other.getFieldAnswers();
        if (this$fieldAnswers == null ? other$fieldAnswers != null : !this$fieldAnswers.equals(other$fieldAnswers)) return false;
        final Object this$receptionUserName = this.getReceptionUserName();
        final Object other$receptionUserName = other.getReceptionUserName();
        if (this$receptionUserName == null ? other$receptionUserName != null : !this$receptionUserName.equals(other$receptionUserName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof UserManageVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $expertId = this.getExpertId();
        result = result * PRIME + ($expertId == null ? 43 : $expertId.hashCode());
        final Object $userType = this.getUserType();
        result = result * PRIME + ($userType == null ? 43 : $userType.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $jobSort = this.getJobSort();
        result = result * PRIME + ($jobSort == null ? 43 : $jobSort.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $authStatus = this.getAuthStatus();
        result = result * PRIME + ($authStatus == null ? 43 : $authStatus.hashCode());
        final Object $reception = this.getReception();
        result = result * PRIME + ($reception == null ? 43 : $reception.hashCode());
        final Object $uncertifiedCount = this.getUncertifiedCount();
        result = result * PRIME + ($uncertifiedCount == null ? 43 : $uncertifiedCount.hashCode());
        final Object $receptionUserId = this.getReceptionUserId();
        result = result * PRIME + ($receptionUserId == null ? 43 : $receptionUserId.hashCode());
        final Object $ownAvatar = this.getOwnAvatar();
        result = result * PRIME + ($ownAvatar == null ? 43 : $ownAvatar.hashCode());
        final Object $email = this.getEmail();
        result = result * PRIME + ($email == null ? 43 : $email.hashCode());
        final Object $politicGroup = this.getPoliticGroup();
        result = result * PRIME + ($politicGroup == null ? 43 : $politicGroup.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $adminName = this.getAdminName();
        result = result * PRIME + ($adminName == null ? 43 : $adminName.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $workPlace = this.getWorkPlace();
        result = result * PRIME + ($workPlace == null ? 43 : $workPlace.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $identityList = this.getIdentityList();
        result = result * PRIME + ($identityList == null ? 43 : $identityList.hashCode());
        final Object $identity = this.getIdentity();
        result = result * PRIME + ($identity == null ? 43 : $identity.hashCode());
        final Object $loginTime = this.getLoginTime();
        result = result * PRIME + ($loginTime == null ? 43 : $loginTime.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $fieldAnswers = this.getFieldAnswers();
        result = result * PRIME + ($fieldAnswers == null ? 43 : $fieldAnswers.hashCode());
        final Object $receptionUserName = this.getReceptionUserName();
        result = result * PRIME + ($receptionUserName == null ? 43 : $receptionUserName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "UserManageVo(shId=" + this.getShId() + ", companyId=" + this.getCompanyId() + ", userId=" + this.getUserId() + ", ownAvatar=" + this.getOwnAvatar() + ", email=" + this.getEmail() + ", politicGroup=" + this.getPoliticGroup() + ", memberId=" + this.getMemberId() + ", username=" + this.getUsername() + ", adminName=" + this.getAdminName() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", workPlace=" + this.getWorkPlace() + ", mobile=" + this.getMobile() + ", identityList=" + this.getIdentityList() + ", expertId=" + this.getExpertId() + ", userType=" + this.getUserType() + ", sortOrder=" + this.getSortOrder() + ", jobSort=" + this.getJobSort() + ", branchId=" + this.getBranchId() + ", authStatus=" + this.getAuthStatus() + ", reception=" + this.getReception() + ", uncertifiedCount=" + this.getUncertifiedCount() + ", identity=" + this.getIdentity() + ", loginTime=" + this.getLoginTime() + ", jobName=" + this.getJobName() + ", createTime=" + this.getCreateTime() + ", fieldAnswers=" + this.getFieldAnswers() + ", receptionUserId=" + this.getReceptionUserId() + ", receptionUserName=" + this.getReceptionUserName() + ")";
    }
}
