package com.shy.db.vo;

import com.shy.common.annotation.Desensitization;
import com.shy.common.enums.DesensitizationTypeEnum;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 活动报名关联专家（xhy_sign_up_expert）列表展示
 */
public class SignUpExpertVo {
    private Long id;
    /**
     * zp_expert_info.id
     */
    private Long expertId;
    private Long userId;
    private String username;
    private String companyName;
    /**
     * 用户档案单位职务（与报名列表口径一致）
     */
    private String companyJob;
    @Desensitization(DesensitizationTypeEnum.MOBILE_PHONE)
    private String mobile;
    private String tagNames;
    /**
     * 专家头像（小程序展示，与 ExpertSimpleInfo 一致）
     */
    private String idPhoto;
    private String expertTask;
    private String laborFeeItem;
    private BigDecimal laborAmount;
    private BigDecimal actualAmount;
    /**
     * 是否已确认（已提交专家表单并确认）
     */
    private Boolean signStatus;
    /**
     * 专家提交表单最近保存时间（有表单答卷时取自答案 update/create 时间最大值）
     */
    private Date submitTime;

    public SignUpExpertVo() {
    }

    public Long getId() {
        return this.id;
    }

    /**
     * zp_expert_info.id
     */
    public Long getExpertId() {
        return this.expertId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public String getUsername() {
        return this.username;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    /**
     * 用户档案单位职务（与报名列表口径一致）
     */
    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getTagNames() {
        return this.tagNames;
    }

    /**
     * 专家头像（小程序展示，与 ExpertSimpleInfo 一致）
     */
    public String getIdPhoto() {
        return this.idPhoto;
    }

    public String getExpertTask() {
        return this.expertTask;
    }

    public String getLaborFeeItem() {
        return this.laborFeeItem;
    }

    public BigDecimal getLaborAmount() {
        return this.laborAmount;
    }

    public BigDecimal getActualAmount() {
        return this.actualAmount;
    }

    /**
     * 是否已确认（已提交专家表单并确认）
     */
    public Boolean getSignStatus() {
        return this.signStatus;
    }

    /**
     * 专家提交表单最近保存时间（有表单答卷时取自答案 update/create 时间最大值）
     */
    public Date getSubmitTime() {
        return this.submitTime;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * zp_expert_info.id
     */
    public void setExpertId(final Long expertId) {
        this.expertId = expertId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    /**
     * 用户档案单位职务（与报名列表口径一致）
     */
    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setTagNames(final String tagNames) {
        this.tagNames = tagNames;
    }

    /**
     * 专家头像（小程序展示，与 ExpertSimpleInfo 一致）
     */
    public void setIdPhoto(final String idPhoto) {
        this.idPhoto = idPhoto;
    }

    public void setExpertTask(final String expertTask) {
        this.expertTask = expertTask;
    }

    public void setLaborFeeItem(final String laborFeeItem) {
        this.laborFeeItem = laborFeeItem;
    }

    public void setLaborAmount(final BigDecimal laborAmount) {
        this.laborAmount = laborAmount;
    }

    public void setActualAmount(final BigDecimal actualAmount) {
        this.actualAmount = actualAmount;
    }

    /**
     * 是否已确认（已提交专家表单并确认）
     */
    public void setSignStatus(final Boolean signStatus) {
        this.signStatus = signStatus;
    }

    /**
     * 专家提交表单最近保存时间（有表单答卷时取自答案 update/create 时间最大值）
     */
    public void setSubmitTime(final Date submitTime) {
        this.submitTime = submitTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SignUpExpertVo)) return false;
        final SignUpExpertVo other = (SignUpExpertVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$expertId = this.getExpertId();
        final Object other$expertId = other.getExpertId();
        if (this$expertId == null ? other$expertId != null : !this$expertId.equals(other$expertId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$signStatus = this.getSignStatus();
        final Object other$signStatus = other.getSignStatus();
        if (this$signStatus == null ? other$signStatus != null : !this$signStatus.equals(other$signStatus)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$tagNames = this.getTagNames();
        final Object other$tagNames = other.getTagNames();
        if (this$tagNames == null ? other$tagNames != null : !this$tagNames.equals(other$tagNames)) return false;
        final Object this$idPhoto = this.getIdPhoto();
        final Object other$idPhoto = other.getIdPhoto();
        if (this$idPhoto == null ? other$idPhoto != null : !this$idPhoto.equals(other$idPhoto)) return false;
        final Object this$expertTask = this.getExpertTask();
        final Object other$expertTask = other.getExpertTask();
        if (this$expertTask == null ? other$expertTask != null : !this$expertTask.equals(other$expertTask)) return false;
        final Object this$laborFeeItem = this.getLaborFeeItem();
        final Object other$laborFeeItem = other.getLaborFeeItem();
        if (this$laborFeeItem == null ? other$laborFeeItem != null : !this$laborFeeItem.equals(other$laborFeeItem)) return false;
        final Object this$laborAmount = this.getLaborAmount();
        final Object other$laborAmount = other.getLaborAmount();
        if (this$laborAmount == null ? other$laborAmount != null : !this$laborAmount.equals(other$laborAmount)) return false;
        final Object this$actualAmount = this.getActualAmount();
        final Object other$actualAmount = other.getActualAmount();
        if (this$actualAmount == null ? other$actualAmount != null : !this$actualAmount.equals(other$actualAmount)) return false;
        final Object this$submitTime = this.getSubmitTime();
        final Object other$submitTime = other.getSubmitTime();
        if (this$submitTime == null ? other$submitTime != null : !this$submitTime.equals(other$submitTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SignUpExpertVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $expertId = this.getExpertId();
        result = result * PRIME + ($expertId == null ? 43 : $expertId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $signStatus = this.getSignStatus();
        result = result * PRIME + ($signStatus == null ? 43 : $signStatus.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $tagNames = this.getTagNames();
        result = result * PRIME + ($tagNames == null ? 43 : $tagNames.hashCode());
        final Object $idPhoto = this.getIdPhoto();
        result = result * PRIME + ($idPhoto == null ? 43 : $idPhoto.hashCode());
        final Object $expertTask = this.getExpertTask();
        result = result * PRIME + ($expertTask == null ? 43 : $expertTask.hashCode());
        final Object $laborFeeItem = this.getLaborFeeItem();
        result = result * PRIME + ($laborFeeItem == null ? 43 : $laborFeeItem.hashCode());
        final Object $laborAmount = this.getLaborAmount();
        result = result * PRIME + ($laborAmount == null ? 43 : $laborAmount.hashCode());
        final Object $actualAmount = this.getActualAmount();
        result = result * PRIME + ($actualAmount == null ? 43 : $actualAmount.hashCode());
        final Object $submitTime = this.getSubmitTime();
        result = result * PRIME + ($submitTime == null ? 43 : $submitTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SignUpExpertVo(id=" + this.getId() + ", expertId=" + this.getExpertId() + ", userId=" + this.getUserId() + ", username=" + this.getUsername() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", mobile=" + this.getMobile() + ", tagNames=" + this.getTagNames() + ", idPhoto=" + this.getIdPhoto() + ", expertTask=" + this.getExpertTask() + ", laborFeeItem=" + this.getLaborFeeItem() + ", laborAmount=" + this.getLaborAmount() + ", actualAmount=" + this.getActualAmount() + ", signStatus=" + this.getSignStatus() + ", submitTime=" + this.getSubmitTime() + ")";
    }
}
