package com.shy.db.entity;

import com.shy.common.bo.FormFieldBo;
import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Table(name = "`xhy_practitioner_apply`")
public class XhyPractitionerApply implements Serializable {
    @Id
    @Column(name = "`id`")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`user_id`")
    private Long userId;
    @Column(name = "`practitioner_type_id`")
    private Long practitionerTypeId;
    @Column(name = "`practitioner_id`")
    private Long practitionerId;
    /**
     * 1注册 2离职 3变更执业机构
     */
    @Column(name = "`apply_type`")
    private Integer applyType;
    @Column(name = "`process_id`")
    private Long processId;
    @Column(name = "`process_template_id`")
    private Integer processTemplateId;
    /**
     * 0待处理 1通过 -1拒绝 -2取消
     */
    @Column(name = "`apply_status`")
    private Integer applyStatus;
    @Column(name = "`old_registration_id`")
    private Long oldRegistrationId;
    @Column(name = "`old_company_id`")
    private Long oldCompanyId;
    @Column(name = "`target_company_id`")
    private Long targetCompanyId;
    /**
     * 离职申请中的离职时间；变更机构场景下不再承载注销语义。
     */
    @Column(name = "`depart_time`")
    private Date departTime;
    @Column(name = "`reason`")
    private String reason;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private String practitionerTypeName;
    @Transient
    private String username;
    @Transient
    private String oldCompanyName;
    @Transient
    private String targetCompanyName;
    @Transient
    private String processNodeName;
    @Transient
    private Integer processStatus;
    @Transient
    private String currentNodeName;
    @Transient
    private String currentNodeType;
    @Transient
    private List<FormFieldBo> practitionerFormAnswerList;
    @Transient
    private List<FormFieldBo> registrationFormAnswerList;
    private static final long serialVersionUID = 1L;

    public XhyPractitionerApply() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getPractitionerTypeId() {
        return this.practitionerTypeId;
    }

    public Long getPractitionerId() {
        return this.practitionerId;
    }

    /**
     * 1注册 2离职 3变更执业机构
     */
    public Integer getApplyType() {
        return this.applyType;
    }

    public Long getProcessId() {
        return this.processId;
    }

    public Integer getProcessTemplateId() {
        return this.processTemplateId;
    }

    /**
     * 0待处理 1通过 -1拒绝 -2取消
     */
    public Integer getApplyStatus() {
        return this.applyStatus;
    }

    public Long getOldRegistrationId() {
        return this.oldRegistrationId;
    }

    public Long getOldCompanyId() {
        return this.oldCompanyId;
    }

    public Long getTargetCompanyId() {
        return this.targetCompanyId;
    }

    /**
     * 离职申请中的离职时间；变更机构场景下不再承载注销语义。
     */
    public Date getDepartTime() {
        return this.departTime;
    }

    public String getReason() {
        return this.reason;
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

    public String getPractitionerTypeName() {
        return this.practitionerTypeName;
    }

    public String getUsername() {
        return this.username;
    }

    public String getOldCompanyName() {
        return this.oldCompanyName;
    }

    public String getTargetCompanyName() {
        return this.targetCompanyName;
    }

    public String getProcessNodeName() {
        return this.processNodeName;
    }

    public Integer getProcessStatus() {
        return this.processStatus;
    }

    public String getCurrentNodeName() {
        return this.currentNodeName;
    }

    public String getCurrentNodeType() {
        return this.currentNodeType;
    }

    public List<FormFieldBo> getPractitionerFormAnswerList() {
        return this.practitionerFormAnswerList;
    }

    public List<FormFieldBo> getRegistrationFormAnswerList() {
        return this.registrationFormAnswerList;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setPractitionerTypeId(final Long practitionerTypeId) {
        this.practitionerTypeId = practitionerTypeId;
    }

    public void setPractitionerId(final Long practitionerId) {
        this.practitionerId = practitionerId;
    }

    /**
     * 1注册 2离职 3变更执业机构
     */
    public void setApplyType(final Integer applyType) {
        this.applyType = applyType;
    }

    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    public void setProcessTemplateId(final Integer processTemplateId) {
        this.processTemplateId = processTemplateId;
    }

    /**
     * 0待处理 1通过 -1拒绝 -2取消
     */
    public void setApplyStatus(final Integer applyStatus) {
        this.applyStatus = applyStatus;
    }

    public void setOldRegistrationId(final Long oldRegistrationId) {
        this.oldRegistrationId = oldRegistrationId;
    }

    public void setOldCompanyId(final Long oldCompanyId) {
        this.oldCompanyId = oldCompanyId;
    }

    public void setTargetCompanyId(final Long targetCompanyId) {
        this.targetCompanyId = targetCompanyId;
    }

    /**
     * 离职申请中的离职时间；变更机构场景下不再承载注销语义。
     */
    public void setDepartTime(final Date departTime) {
        this.departTime = departTime;
    }

    public void setReason(final String reason) {
        this.reason = reason;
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

    public void setPractitionerTypeName(final String practitionerTypeName) {
        this.practitionerTypeName = practitionerTypeName;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setOldCompanyName(final String oldCompanyName) {
        this.oldCompanyName = oldCompanyName;
    }

    public void setTargetCompanyName(final String targetCompanyName) {
        this.targetCompanyName = targetCompanyName;
    }

    public void setProcessNodeName(final String processNodeName) {
        this.processNodeName = processNodeName;
    }

    public void setProcessStatus(final Integer processStatus) {
        this.processStatus = processStatus;
    }

    public void setCurrentNodeName(final String currentNodeName) {
        this.currentNodeName = currentNodeName;
    }

    public void setCurrentNodeType(final String currentNodeType) {
        this.currentNodeType = currentNodeType;
    }

    public void setPractitionerFormAnswerList(final List<FormFieldBo> practitionerFormAnswerList) {
        this.practitionerFormAnswerList = practitionerFormAnswerList;
    }

    public void setRegistrationFormAnswerList(final List<FormFieldBo> registrationFormAnswerList) {
        this.registrationFormAnswerList = registrationFormAnswerList;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyPractitionerApply)) return false;
        final XhyPractitionerApply other = (XhyPractitionerApply) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$practitionerTypeId = this.getPractitionerTypeId();
        final Object other$practitionerTypeId = other.getPractitionerTypeId();
        if (this$practitionerTypeId == null ? other$practitionerTypeId != null : !this$practitionerTypeId.equals(other$practitionerTypeId)) return false;
        final Object this$practitionerId = this.getPractitionerId();
        final Object other$practitionerId = other.getPractitionerId();
        if (this$practitionerId == null ? other$practitionerId != null : !this$practitionerId.equals(other$practitionerId)) return false;
        final Object this$applyType = this.getApplyType();
        final Object other$applyType = other.getApplyType();
        if (this$applyType == null ? other$applyType != null : !this$applyType.equals(other$applyType)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$processTemplateId = this.getProcessTemplateId();
        final Object other$processTemplateId = other.getProcessTemplateId();
        if (this$processTemplateId == null ? other$processTemplateId != null : !this$processTemplateId.equals(other$processTemplateId)) return false;
        final Object this$applyStatus = this.getApplyStatus();
        final Object other$applyStatus = other.getApplyStatus();
        if (this$applyStatus == null ? other$applyStatus != null : !this$applyStatus.equals(other$applyStatus)) return false;
        final Object this$oldRegistrationId = this.getOldRegistrationId();
        final Object other$oldRegistrationId = other.getOldRegistrationId();
        if (this$oldRegistrationId == null ? other$oldRegistrationId != null : !this$oldRegistrationId.equals(other$oldRegistrationId)) return false;
        final Object this$oldCompanyId = this.getOldCompanyId();
        final Object other$oldCompanyId = other.getOldCompanyId();
        if (this$oldCompanyId == null ? other$oldCompanyId != null : !this$oldCompanyId.equals(other$oldCompanyId)) return false;
        final Object this$targetCompanyId = this.getTargetCompanyId();
        final Object other$targetCompanyId = other.getTargetCompanyId();
        if (this$targetCompanyId == null ? other$targetCompanyId != null : !this$targetCompanyId.equals(other$targetCompanyId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$processStatus = this.getProcessStatus();
        final Object other$processStatus = other.getProcessStatus();
        if (this$processStatus == null ? other$processStatus != null : !this$processStatus.equals(other$processStatus)) return false;
        final Object this$departTime = this.getDepartTime();
        final Object other$departTime = other.getDepartTime();
        if (this$departTime == null ? other$departTime != null : !this$departTime.equals(other$departTime)) return false;
        final Object this$reason = this.getReason();
        final Object other$reason = other.getReason();
        if (this$reason == null ? other$reason != null : !this$reason.equals(other$reason)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$practitionerTypeName = this.getPractitionerTypeName();
        final Object other$practitionerTypeName = other.getPractitionerTypeName();
        if (this$practitionerTypeName == null ? other$practitionerTypeName != null : !this$practitionerTypeName.equals(other$practitionerTypeName)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$oldCompanyName = this.getOldCompanyName();
        final Object other$oldCompanyName = other.getOldCompanyName();
        if (this$oldCompanyName == null ? other$oldCompanyName != null : !this$oldCompanyName.equals(other$oldCompanyName)) return false;
        final Object this$targetCompanyName = this.getTargetCompanyName();
        final Object other$targetCompanyName = other.getTargetCompanyName();
        if (this$targetCompanyName == null ? other$targetCompanyName != null : !this$targetCompanyName.equals(other$targetCompanyName)) return false;
        final Object this$processNodeName = this.getProcessNodeName();
        final Object other$processNodeName = other.getProcessNodeName();
        if (this$processNodeName == null ? other$processNodeName != null : !this$processNodeName.equals(other$processNodeName)) return false;
        final Object this$currentNodeName = this.getCurrentNodeName();
        final Object other$currentNodeName = other.getCurrentNodeName();
        if (this$currentNodeName == null ? other$currentNodeName != null : !this$currentNodeName.equals(other$currentNodeName)) return false;
        final Object this$currentNodeType = this.getCurrentNodeType();
        final Object other$currentNodeType = other.getCurrentNodeType();
        if (this$currentNodeType == null ? other$currentNodeType != null : !this$currentNodeType.equals(other$currentNodeType)) return false;
        final Object this$practitionerFormAnswerList = this.getPractitionerFormAnswerList();
        final Object other$practitionerFormAnswerList = other.getPractitionerFormAnswerList();
        if (this$practitionerFormAnswerList == null ? other$practitionerFormAnswerList != null : !this$practitionerFormAnswerList.equals(other$practitionerFormAnswerList)) return false;
        final Object this$registrationFormAnswerList = this.getRegistrationFormAnswerList();
        final Object other$registrationFormAnswerList = other.getRegistrationFormAnswerList();
        if (this$registrationFormAnswerList == null ? other$registrationFormAnswerList != null : !this$registrationFormAnswerList.equals(other$registrationFormAnswerList)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyPractitionerApply;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $practitionerTypeId = this.getPractitionerTypeId();
        result = result * PRIME + ($practitionerTypeId == null ? 43 : $practitionerTypeId.hashCode());
        final Object $practitionerId = this.getPractitionerId();
        result = result * PRIME + ($practitionerId == null ? 43 : $practitionerId.hashCode());
        final Object $applyType = this.getApplyType();
        result = result * PRIME + ($applyType == null ? 43 : $applyType.hashCode());
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $processTemplateId = this.getProcessTemplateId();
        result = result * PRIME + ($processTemplateId == null ? 43 : $processTemplateId.hashCode());
        final Object $applyStatus = this.getApplyStatus();
        result = result * PRIME + ($applyStatus == null ? 43 : $applyStatus.hashCode());
        final Object $oldRegistrationId = this.getOldRegistrationId();
        result = result * PRIME + ($oldRegistrationId == null ? 43 : $oldRegistrationId.hashCode());
        final Object $oldCompanyId = this.getOldCompanyId();
        result = result * PRIME + ($oldCompanyId == null ? 43 : $oldCompanyId.hashCode());
        final Object $targetCompanyId = this.getTargetCompanyId();
        result = result * PRIME + ($targetCompanyId == null ? 43 : $targetCompanyId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $processStatus = this.getProcessStatus();
        result = result * PRIME + ($processStatus == null ? 43 : $processStatus.hashCode());
        final Object $departTime = this.getDepartTime();
        result = result * PRIME + ($departTime == null ? 43 : $departTime.hashCode());
        final Object $reason = this.getReason();
        result = result * PRIME + ($reason == null ? 43 : $reason.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $practitionerTypeName = this.getPractitionerTypeName();
        result = result * PRIME + ($practitionerTypeName == null ? 43 : $practitionerTypeName.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $oldCompanyName = this.getOldCompanyName();
        result = result * PRIME + ($oldCompanyName == null ? 43 : $oldCompanyName.hashCode());
        final Object $targetCompanyName = this.getTargetCompanyName();
        result = result * PRIME + ($targetCompanyName == null ? 43 : $targetCompanyName.hashCode());
        final Object $processNodeName = this.getProcessNodeName();
        result = result * PRIME + ($processNodeName == null ? 43 : $processNodeName.hashCode());
        final Object $currentNodeName = this.getCurrentNodeName();
        result = result * PRIME + ($currentNodeName == null ? 43 : $currentNodeName.hashCode());
        final Object $currentNodeType = this.getCurrentNodeType();
        result = result * PRIME + ($currentNodeType == null ? 43 : $currentNodeType.hashCode());
        final Object $practitionerFormAnswerList = this.getPractitionerFormAnswerList();
        result = result * PRIME + ($practitionerFormAnswerList == null ? 43 : $practitionerFormAnswerList.hashCode());
        final Object $registrationFormAnswerList = this.getRegistrationFormAnswerList();
        result = result * PRIME + ($registrationFormAnswerList == null ? 43 : $registrationFormAnswerList.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyPractitionerApply(id=" + this.getId() + ", shId=" + this.getShId() + ", userId=" + this.getUserId() + ", practitionerTypeId=" + this.getPractitionerTypeId() + ", practitionerId=" + this.getPractitionerId() + ", applyType=" + this.getApplyType() + ", processId=" + this.getProcessId() + ", processTemplateId=" + this.getProcessTemplateId() + ", applyStatus=" + this.getApplyStatus() + ", oldRegistrationId=" + this.getOldRegistrationId() + ", oldCompanyId=" + this.getOldCompanyId() + ", targetCompanyId=" + this.getTargetCompanyId() + ", departTime=" + this.getDepartTime() + ", reason=" + this.getReason() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", practitionerTypeName=" + this.getPractitionerTypeName() + ", username=" + this.getUsername() + ", oldCompanyName=" + this.getOldCompanyName() + ", targetCompanyName=" + this.getTargetCompanyName() + ", processNodeName=" + this.getProcessNodeName() + ", processStatus=" + this.getProcessStatus() + ", currentNodeName=" + this.getCurrentNodeName() + ", currentNodeType=" + this.getCurrentNodeType() + ", practitionerFormAnswerList=" + this.getPractitionerFormAnswerList() + ", registrationFormAnswerList=" + this.getRegistrationFormAnswerList() + ")";
    }
}
