package com.shy.db.entity;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.itfc.FormAnswerTransfer;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Map;
import javax.persistence.*;

@Table(name = "`xhy_practitioner_registration`")
public class XhyPractitionerRegistration implements Serializable, FormAnswerTransfer {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 从业id
     */
    @Column(name = "`practitioner_id`")
    private Long practitionerId;
    /**
     * 执业机构
     */
    @Column(name = "`company_id`")
    private Long companyId;
    /**
     * 提交人userId
     */
    @Column(name = "`submitter`")
    private Long submitter;
    /**
     * 登记编号
     */
    @Column(name = "`registration_no`")
    private String registrationNo;
    /**
     * 登记时间
     */
    @Column(name = "`registration_time`")
    private Date registrationTime;
    /**
     * 登记类型
     */
    @Column(name = "`registration_type`")
    private Integer registrationType;
    /**
     * 登记状态  1 正常 0 注销
     */
    @Column(name = "`status`")
    private Boolean status;
    /**
     * 审核状态 1 通过 0 待审核 -1 拒绝
     */
    @Column(name = "`audit_status`")
    private Integer auditStatus;
    /**
     * 审核时间
     */
    @Column(name = "`audit_time`")
    private Date auditTime;
    /**
     * 拒绝原因
     */
    @Column(name = "`reason`")
    private String reason;
    /**
     * 注销时间
     */
    @Column(name = "`depart_time`")
    private Date departTime;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;
    @Transient
    private String companyName;
    @Transient
    private String username;
    @Transient
    private Map<String, String> fieldValue;
    /**
     * 3.1.1以后使用这个字段
     */
    @Transient
    private List<FormFieldBo> fieldAnswers;
    @Transient
    private String registrationTypeName;

    public Map<String, String> getFieldValue() {
        return fieldValue == null ? this.transferToExtValues() : fieldValue;
    }

    public XhyPractitionerRegistration() {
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

    /**
     * 执业机构
     */
    public Long getCompanyId() {
        return this.companyId;
    }

    /**
     * 提交人userId
     */
    public Long getSubmitter() {
        return this.submitter;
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

    /**
     * 登记状态  1 正常 0 注销
     */
    public Boolean getStatus() {
        return this.status;
    }

    /**
     * 审核状态 1 通过 0 待审核 -1 拒绝
     */
    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    /**
     * 审核时间
     */
    public Date getAuditTime() {
        return this.auditTime;
    }

    /**
     * 拒绝原因
     */
    public String getReason() {
        return this.reason;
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

    public String getCompanyName() {
        return this.companyName;
    }

    public String getUsername() {
        return this.username;
    }

    /**
     * 3.1.1以后使用这个字段
     */
    public List<FormFieldBo> getFieldAnswers() {
        return this.fieldAnswers;
    }

    public String getRegistrationTypeName() {
        return this.registrationTypeName;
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

    /**
     * 执业机构
     */
    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    /**
     * 提交人userId
     */
    public void setSubmitter(final Long submitter) {
        this.submitter = submitter;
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

    /**
     * 登记状态  1 正常 0 注销
     */
    public void setStatus(final Boolean status) {
        this.status = status;
    }

    /**
     * 审核状态 1 通过 0 待审核 -1 拒绝
     */
    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    /**
     * 审核时间
     */
    public void setAuditTime(final Date auditTime) {
        this.auditTime = auditTime;
    }

    /**
     * 拒绝原因
     */
    public void setReason(final String reason) {
        this.reason = reason;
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

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setUsername(final String username) {
        this.username = username;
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

    public void setRegistrationTypeName(final String registrationTypeName) {
        this.registrationTypeName = registrationTypeName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyPractitionerRegistration)) return false;
        final XhyPractitionerRegistration other = (XhyPractitionerRegistration) o;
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
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$submitter = this.getSubmitter();
        final Object other$submitter = other.getSubmitter();
        if (this$submitter == null ? other$submitter != null : !this$submitter.equals(other$submitter)) return false;
        final Object this$registrationType = this.getRegistrationType();
        final Object other$registrationType = other.getRegistrationType();
        if (this$registrationType == null ? other$registrationType != null : !this$registrationType.equals(other$registrationType)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$registrationNo = this.getRegistrationNo();
        final Object other$registrationNo = other.getRegistrationNo();
        if (this$registrationNo == null ? other$registrationNo != null : !this$registrationNo.equals(other$registrationNo)) return false;
        final Object this$registrationTime = this.getRegistrationTime();
        final Object other$registrationTime = other.getRegistrationTime();
        if (this$registrationTime == null ? other$registrationTime != null : !this$registrationTime.equals(other$registrationTime)) return false;
        final Object this$auditTime = this.getAuditTime();
        final Object other$auditTime = other.getAuditTime();
        if (this$auditTime == null ? other$auditTime != null : !this$auditTime.equals(other$auditTime)) return false;
        final Object this$reason = this.getReason();
        final Object other$reason = other.getReason();
        if (this$reason == null ? other$reason != null : !this$reason.equals(other$reason)) return false;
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
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$fieldValue = this.getFieldValue();
        final Object other$fieldValue = other.getFieldValue();
        if (this$fieldValue == null ? other$fieldValue != null : !this$fieldValue.equals(other$fieldValue)) return false;
        final Object this$fieldAnswers = this.getFieldAnswers();
        final Object other$fieldAnswers = other.getFieldAnswers();
        if (this$fieldAnswers == null ? other$fieldAnswers != null : !this$fieldAnswers.equals(other$fieldAnswers)) return false;
        final Object this$registrationTypeName = this.getRegistrationTypeName();
        final Object other$registrationTypeName = other.getRegistrationTypeName();
        if (this$registrationTypeName == null ? other$registrationTypeName != null : !this$registrationTypeName.equals(other$registrationTypeName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyPractitionerRegistration;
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
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $submitter = this.getSubmitter();
        result = result * PRIME + ($submitter == null ? 43 : $submitter.hashCode());
        final Object $registrationType = this.getRegistrationType();
        result = result * PRIME + ($registrationType == null ? 43 : $registrationType.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $registrationNo = this.getRegistrationNo();
        result = result * PRIME + ($registrationNo == null ? 43 : $registrationNo.hashCode());
        final Object $registrationTime = this.getRegistrationTime();
        result = result * PRIME + ($registrationTime == null ? 43 : $registrationTime.hashCode());
        final Object $auditTime = this.getAuditTime();
        result = result * PRIME + ($auditTime == null ? 43 : $auditTime.hashCode());
        final Object $reason = this.getReason();
        result = result * PRIME + ($reason == null ? 43 : $reason.hashCode());
        final Object $departTime = this.getDepartTime();
        result = result * PRIME + ($departTime == null ? 43 : $departTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $fieldValue = this.getFieldValue();
        result = result * PRIME + ($fieldValue == null ? 43 : $fieldValue.hashCode());
        final Object $fieldAnswers = this.getFieldAnswers();
        result = result * PRIME + ($fieldAnswers == null ? 43 : $fieldAnswers.hashCode());
        final Object $registrationTypeName = this.getRegistrationTypeName();
        result = result * PRIME + ($registrationTypeName == null ? 43 : $registrationTypeName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyPractitionerRegistration(id=" + this.getId() + ", shId=" + this.getShId() + ", practitionerId=" + this.getPractitionerId() + ", companyId=" + this.getCompanyId() + ", submitter=" + this.getSubmitter() + ", registrationNo=" + this.getRegistrationNo() + ", registrationTime=" + this.getRegistrationTime() + ", registrationType=" + this.getRegistrationType() + ", status=" + this.getStatus() + ", auditStatus=" + this.getAuditStatus() + ", auditTime=" + this.getAuditTime() + ", reason=" + this.getReason() + ", departTime=" + this.getDepartTime() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", companyName=" + this.getCompanyName() + ", username=" + this.getUsername() + ", fieldValue=" + this.getFieldValue() + ", fieldAnswers=" + this.getFieldAnswers() + ", registrationTypeName=" + this.getRegistrationTypeName() + ")";
    }
}
