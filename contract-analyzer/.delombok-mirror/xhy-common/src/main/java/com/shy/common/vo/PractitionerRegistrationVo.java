package com.shy.common.vo;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.itfc.FormAnswerTransfer;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description
 * @createTime 2024年06月24日 09:57:00
 */
public class PractitionerRegistrationVo implements FormAnswerTransfer {
    private Long id;
    private Integer shId;
    /**
     * 从业id
     */
    private Long practitionerId;
    private Long practitionerType;
    /**
     * 执业机构
     */
    private String companyId;
    /**
     * 登记编号
     */
    private String registrationNo;
    /**
     * 登记时间
     */
    private Date registrationTime;
    /**
     * 登记类型
     */
    private Integer registrationType;
    private String registrationTypeName;
    /**
     * 登记状态  1 正常 0 注销
     */
    private Boolean status;
    /**
     * 登记状态  1 正常 0 注销
     */
    private Boolean registrationStatus;
    /**
     * 审核状态 1 通过 0 待审核 -1 拒绝
     */
    private Integer auditStatus;
    /**
     * 注销时间
     */
    private Date departTime;
    private Date createTime;
    private Date updateTime;
    private Boolean deleted;
    private Long userId;
    private Long registrationFormId;
    private String companyName;
    private String companyJob;
    private String education;
    private String username;
    private String mobile;
    private String gender;
    private String idCard;
    private String idPhoto;
    private String practitionerTypeName;
    private Map<String, String> fieldValue;
    /**
     * 3.1.1以后使用这个字段
     */
    private List<FormFieldBo> fieldAnswers;

    public Map<String, String> getFieldValue() {
        return fieldValue == null ? transferToExtValues() : fieldValue;
    }

    public PractitionerRegistrationVo() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 从业id
     */
    public Long getPractitionerId() {
        return this.practitionerId;
    }

    public Long getPractitionerType() {
        return this.practitionerType;
    }

    /**
     * 执业机构
     */
    public String getCompanyId() {
        return this.companyId;
    }

    /**
     * 登记编号
     */
    public String getRegistrationNo() {
        return this.registrationNo;
    }

    /**
     * 登记时间
     */
    public Date getRegistrationTime() {
        return this.registrationTime;
    }

    /**
     * 登记类型
     */
    public Integer getRegistrationType() {
        return this.registrationType;
    }

    public String getRegistrationTypeName() {
        return this.registrationTypeName;
    }

    /**
     * 登记状态  1 正常 0 注销
     */
    public Boolean getStatus() {
        return this.status;
    }

    /**
     * 登记状态  1 正常 0 注销
     */
    public Boolean getRegistrationStatus() {
        return this.registrationStatus;
    }

    /**
     * 审核状态 1 通过 0 待审核 -1 拒绝
     */
    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    /**
     * 注销时间
     */
    public Date getDepartTime() {
        return this.departTime;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getRegistrationFormId() {
        return this.registrationFormId;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getEducation() {
        return this.education;
    }

    public String getUsername() {
        return this.username;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getGender() {
        return this.gender;
    }

    public String getIdCard() {
        return this.idCard;
    }

    public String getIdPhoto() {
        return this.idPhoto;
    }

    public String getPractitionerTypeName() {
        return this.practitionerTypeName;
    }

    /**
     * 3.1.1以后使用这个字段
     */
    public List<FormFieldBo> getFieldAnswers() {
        return this.fieldAnswers;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 从业id
     */
    public void setPractitionerId(final Long practitionerId) {
        this.practitionerId = practitionerId;
    }

    public void setPractitionerType(final Long practitionerType) {
        this.practitionerType = practitionerType;
    }

    /**
     * 执业机构
     */
    public void setCompanyId(final String companyId) {
        this.companyId = companyId;
    }

    /**
     * 登记编号
     */
    public void setRegistrationNo(final String registrationNo) {
        this.registrationNo = registrationNo;
    }

    /**
     * 登记时间
     */
    public void setRegistrationTime(final Date registrationTime) {
        this.registrationTime = registrationTime;
    }

    /**
     * 登记类型
     */
    public void setRegistrationType(final Integer registrationType) {
        this.registrationType = registrationType;
    }

    public void setRegistrationTypeName(final String registrationTypeName) {
        this.registrationTypeName = registrationTypeName;
    }

    /**
     * 登记状态  1 正常 0 注销
     */
    public void setStatus(final Boolean status) {
        this.status = status;
    }

    /**
     * 登记状态  1 正常 0 注销
     */
    public void setRegistrationStatus(final Boolean registrationStatus) {
        this.registrationStatus = registrationStatus;
    }

    /**
     * 审核状态 1 通过 0 待审核 -1 拒绝
     */
    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    /**
     * 注销时间
     */
    public void setDepartTime(final Date departTime) {
        this.departTime = departTime;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setRegistrationFormId(final Long registrationFormId) {
        this.registrationFormId = registrationFormId;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setEducation(final String education) {
        this.education = education;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setGender(final String gender) {
        this.gender = gender;
    }

    public void setIdCard(final String idCard) {
        this.idCard = idCard;
    }

    public void setIdPhoto(final String idPhoto) {
        this.idPhoto = idPhoto;
    }

    public void setPractitionerTypeName(final String practitionerTypeName) {
        this.practitionerTypeName = practitionerTypeName;
    }

    public void setFieldValue(final Map<String, String> fieldValue) {
        this.fieldValue = fieldValue;
    }

    /**
     * 3.1.1以后使用这个字段
     */
    public void setFieldAnswers(final List<FormFieldBo> fieldAnswers) {
        this.fieldAnswers = fieldAnswers;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PractitionerRegistrationVo)) return false;
        final PractitionerRegistrationVo other = (PractitionerRegistrationVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$practitionerId = this.getPractitionerId();
        final Object other$practitionerId = other.getPractitionerId();
        if (this$practitionerId == null ? other$practitionerId != null : !this$practitionerId.equals(other$practitionerId)) return false;
        final Object this$practitionerType = this.getPractitionerType();
        final Object other$practitionerType = other.getPractitionerType();
        if (this$practitionerType == null ? other$practitionerType != null : !this$practitionerType.equals(other$practitionerType)) return false;
        final Object this$registrationType = this.getRegistrationType();
        final Object other$registrationType = other.getRegistrationType();
        if (this$registrationType == null ? other$registrationType != null : !this$registrationType.equals(other$registrationType)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$registrationStatus = this.getRegistrationStatus();
        final Object other$registrationStatus = other.getRegistrationStatus();
        if (this$registrationStatus == null ? other$registrationStatus != null : !this$registrationStatus.equals(other$registrationStatus)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$registrationFormId = this.getRegistrationFormId();
        final Object other$registrationFormId = other.getRegistrationFormId();
        if (this$registrationFormId == null ? other$registrationFormId != null : !this$registrationFormId.equals(other$registrationFormId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$registrationNo = this.getRegistrationNo();
        final Object other$registrationNo = other.getRegistrationNo();
        if (this$registrationNo == null ? other$registrationNo != null : !this$registrationNo.equals(other$registrationNo)) return false;
        final Object this$registrationTime = this.getRegistrationTime();
        final Object other$registrationTime = other.getRegistrationTime();
        if (this$registrationTime == null ? other$registrationTime != null : !this$registrationTime.equals(other$registrationTime)) return false;
        final Object this$registrationTypeName = this.getRegistrationTypeName();
        final Object other$registrationTypeName = other.getRegistrationTypeName();
        if (this$registrationTypeName == null ? other$registrationTypeName != null : !this$registrationTypeName.equals(other$registrationTypeName)) return false;
        final Object this$departTime = this.getDepartTime();
        final Object other$departTime = other.getDepartTime();
        if (this$departTime == null ? other$departTime != null : !this$departTime.equals(other$departTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$education = this.getEducation();
        final Object other$education = other.getEducation();
        if (this$education == null ? other$education != null : !this$education.equals(other$education)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$gender = this.getGender();
        final Object other$gender = other.getGender();
        if (this$gender == null ? other$gender != null : !this$gender.equals(other$gender)) return false;
        final Object this$idCard = this.getIdCard();
        final Object other$idCard = other.getIdCard();
        if (this$idCard == null ? other$idCard != null : !this$idCard.equals(other$idCard)) return false;
        final Object this$idPhoto = this.getIdPhoto();
        final Object other$idPhoto = other.getIdPhoto();
        if (this$idPhoto == null ? other$idPhoto != null : !this$idPhoto.equals(other$idPhoto)) return false;
        final Object this$practitionerTypeName = this.getPractitionerTypeName();
        final Object other$practitionerTypeName = other.getPractitionerTypeName();
        if (this$practitionerTypeName == null ? other$practitionerTypeName != null : !this$practitionerTypeName.equals(other$practitionerTypeName)) return false;
        final Object this$fieldValue = this.getFieldValue();
        final Object other$fieldValue = other.getFieldValue();
        if (this$fieldValue == null ? other$fieldValue != null : !this$fieldValue.equals(other$fieldValue)) return false;
        final Object this$fieldAnswers = this.getFieldAnswers();
        final Object other$fieldAnswers = other.getFieldAnswers();
        if (this$fieldAnswers == null ? other$fieldAnswers != null : !this$fieldAnswers.equals(other$fieldAnswers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PractitionerRegistrationVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $practitionerId = this.getPractitionerId();
        result = result * PRIME + ($practitionerId == null ? 43 : $practitionerId.hashCode());
        final Object $practitionerType = this.getPractitionerType();
        result = result * PRIME + ($practitionerType == null ? 43 : $practitionerType.hashCode());
        final Object $registrationType = this.getRegistrationType();
        result = result * PRIME + ($registrationType == null ? 43 : $registrationType.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $registrationStatus = this.getRegistrationStatus();
        result = result * PRIME + ($registrationStatus == null ? 43 : $registrationStatus.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $registrationFormId = this.getRegistrationFormId();
        result = result * PRIME + ($registrationFormId == null ? 43 : $registrationFormId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $registrationNo = this.getRegistrationNo();
        result = result * PRIME + ($registrationNo == null ? 43 : $registrationNo.hashCode());
        final Object $registrationTime = this.getRegistrationTime();
        result = result * PRIME + ($registrationTime == null ? 43 : $registrationTime.hashCode());
        final Object $registrationTypeName = this.getRegistrationTypeName();
        result = result * PRIME + ($registrationTypeName == null ? 43 : $registrationTypeName.hashCode());
        final Object $departTime = this.getDepartTime();
        result = result * PRIME + ($departTime == null ? 43 : $departTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $education = this.getEducation();
        result = result * PRIME + ($education == null ? 43 : $education.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $gender = this.getGender();
        result = result * PRIME + ($gender == null ? 43 : $gender.hashCode());
        final Object $idCard = this.getIdCard();
        result = result * PRIME + ($idCard == null ? 43 : $idCard.hashCode());
        final Object $idPhoto = this.getIdPhoto();
        result = result * PRIME + ($idPhoto == null ? 43 : $idPhoto.hashCode());
        final Object $practitionerTypeName = this.getPractitionerTypeName();
        result = result * PRIME + ($practitionerTypeName == null ? 43 : $practitionerTypeName.hashCode());
        final Object $fieldValue = this.getFieldValue();
        result = result * PRIME + ($fieldValue == null ? 43 : $fieldValue.hashCode());
        final Object $fieldAnswers = this.getFieldAnswers();
        result = result * PRIME + ($fieldAnswers == null ? 43 : $fieldAnswers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PractitionerRegistrationVo(id=" + this.getId() + ", shId=" + this.getShId() + ", practitionerId=" + this.getPractitionerId() + ", practitionerType=" + this.getPractitionerType() + ", companyId=" + this.getCompanyId() + ", registrationNo=" + this.getRegistrationNo() + ", registrationTime=" + this.getRegistrationTime() + ", registrationType=" + this.getRegistrationType() + ", registrationTypeName=" + this.getRegistrationTypeName() + ", status=" + this.getStatus() + ", registrationStatus=" + this.getRegistrationStatus() + ", auditStatus=" + this.getAuditStatus() + ", departTime=" + this.getDepartTime() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", userId=" + this.getUserId() + ", registrationFormId=" + this.getRegistrationFormId() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", education=" + this.getEducation() + ", username=" + this.getUsername() + ", mobile=" + this.getMobile() + ", gender=" + this.getGender() + ", idCard=" + this.getIdCard() + ", idPhoto=" + this.getIdPhoto() + ", practitionerTypeName=" + this.getPractitionerTypeName() + ", fieldValue=" + this.getFieldValue() + ", fieldAnswers=" + this.getFieldAnswers() + ")";
    }
}
