package com.shy.db.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.itfc.ListColumnItem;
import com.shy.common.util.CommonUtil;
import com.shy.db.entity.XhyPractitionerEvaluationLevel;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description
 * @createTime 2023年11月30日 17:35:00
 */
public class PractitionerItem implements ListColumnItem {
    @ExcelIgnore
    private Long id;
    @ExcelIgnore
    private Long subjectId;
    @ExcelIgnore
    private Long memberId;
    @ExcelIgnore
    private Long typeId;
    @ExcelIgnore
    private Integer certId;
    @ExcelIgnore
    private Boolean hasQualificationCert;
    @ExcelIgnore
    private Long registrationId;
    @ExcelIgnore
    private Integer type;
    @ExcelIgnore
    private Integer registrationYear;
    @ExcelIgnore
    private String companyId;
    @ExcelIgnore
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date registrationTime;
    @ExcelIgnore
    private Integer registrationAuditStatus;
    @ExcelIgnore
    private Integer registrationStatus;
    @ExcelProperty(value = "类型", order = 1)
    private String typeName;
    @ExcelProperty(value = "姓名", order = 2)
    private String username;
    @ExcelIgnore
    private String adminName;
    @ExcelProperty(value = "评价单位", order = 4)
    private String companyName;
    @ExcelIgnore
    private String workPlace;
    @ExcelIgnore
    private String companyJob;
    @ExcelIgnore
    private String mobile;
    @ExcelIgnore
    private Integer auditStatus;
    /**
     * 从业详情页小程序码（xhy_practitioner.qr_code）
     */
    @ExcelIgnore
    private String qrCode;
    @ExcelIgnore
    private Map<Long, List<FormAnswerItem>> fieldAnswers;
    @ExcelProperty(value = "评价等级", order = 6)
    private String levelShow;
    @ExcelProperty(value = "身份证号码", order = 3)
    private String idCard;
    @ExcelProperty(value = "评分", order = 5)
    private Integer point;
    @ExcelProperty(value = "评价时间", order = 7)
    private Date evaluationTime;

    public void setLevelShow(List<XhyPractitionerEvaluationLevel> levelList) {
        if (CommonUtil.collectionIsNotNull(levelList) && point != null) {
            for (XhyPractitionerEvaluationLevel item : levelList) {
                if (point >= item.getMinPoint() && point <= item.getMaxPoint()) {
                    this.levelShow = item.getLevelName();
                    return;
                }
            }
        }
    }

    @Override
    public Boolean hasRefSubjectFields() {
        return true;
    }

    @Override
    public SubjectEnum formSubject() {
        return type == 1 ? SubjectEnum.PERSON_FIELD_FORM : SubjectEnum.COMPANY_FIELD_FORM;
    }

    public PractitionerItem() {
    }

    public Long getId() {
        return this.id;
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getTypeId() {
        return this.typeId;
    }

    public Integer getCertId() {
        return this.certId;
    }

    public Boolean getHasQualificationCert() {
        return this.hasQualificationCert;
    }

    public Long getRegistrationId() {
        return this.registrationId;
    }

    public Integer getType() {
        return this.type;
    }

    public Integer getRegistrationYear() {
        return this.registrationYear;
    }

    public String getCompanyId() {
        return this.companyId;
    }

    public Date getRegistrationTime() {
        return this.registrationTime;
    }

    public Integer getRegistrationAuditStatus() {
        return this.registrationAuditStatus;
    }

    public Integer getRegistrationStatus() {
        return this.registrationStatus;
    }

    public String getTypeName() {
        return this.typeName;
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

    public String getWorkPlace() {
        return this.workPlace;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getMobile() {
        return this.mobile;
    }

    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    /**
     * 从业详情页小程序码（xhy_practitioner.qr_code）
     */
    public String getQrCode() {
        return this.qrCode;
    }

    public Map<Long, List<FormAnswerItem>> getFieldAnswers() {
        return this.fieldAnswers;
    }

    public String getLevelShow() {
        return this.levelShow;
    }

    public String getIdCard() {
        return this.idCard;
    }

    public Integer getPoint() {
        return this.point;
    }

    public Date getEvaluationTime() {
        return this.evaluationTime;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setTypeId(final Long typeId) {
        this.typeId = typeId;
    }

    public void setCertId(final Integer certId) {
        this.certId = certId;
    }

    public void setHasQualificationCert(final Boolean hasQualificationCert) {
        this.hasQualificationCert = hasQualificationCert;
    }

    public void setRegistrationId(final Long registrationId) {
        this.registrationId = registrationId;
    }

    public void setType(final Integer type) {
        this.type = type;
    }

    public void setRegistrationYear(final Integer registrationYear) {
        this.registrationYear = registrationYear;
    }

    public void setCompanyId(final String companyId) {
        this.companyId = companyId;
    }

    @JsonFormat(pattern = "yyyy-MM-dd")
    public void setRegistrationTime(final Date registrationTime) {
        this.registrationTime = registrationTime;
    }

    public void setRegistrationAuditStatus(final Integer registrationAuditStatus) {
        this.registrationAuditStatus = registrationAuditStatus;
    }

    public void setRegistrationStatus(final Integer registrationStatus) {
        this.registrationStatus = registrationStatus;
    }

    public void setTypeName(final String typeName) {
        this.typeName = typeName;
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

    public void setWorkPlace(final String workPlace) {
        this.workPlace = workPlace;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    /**
     * 从业详情页小程序码（xhy_practitioner.qr_code）
     */
    public void setQrCode(final String qrCode) {
        this.qrCode = qrCode;
    }

    public void setFieldAnswers(final Map<Long, List<FormAnswerItem>> fieldAnswers) {
        this.fieldAnswers = fieldAnswers;
    }

    public void setIdCard(final String idCard) {
        this.idCard = idCard;
    }

    public void setPoint(final Integer point) {
        this.point = point;
    }

    public void setEvaluationTime(final Date evaluationTime) {
        this.evaluationTime = evaluationTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PractitionerItem)) return false;
        final PractitionerItem other = (PractitionerItem) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$typeId = this.getTypeId();
        final Object other$typeId = other.getTypeId();
        if (this$typeId == null ? other$typeId != null : !this$typeId.equals(other$typeId)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$hasQualificationCert = this.getHasQualificationCert();
        final Object other$hasQualificationCert = other.getHasQualificationCert();
        if (this$hasQualificationCert == null ? other$hasQualificationCert != null : !this$hasQualificationCert.equals(other$hasQualificationCert)) return false;
        final Object this$registrationId = this.getRegistrationId();
        final Object other$registrationId = other.getRegistrationId();
        if (this$registrationId == null ? other$registrationId != null : !this$registrationId.equals(other$registrationId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$registrationYear = this.getRegistrationYear();
        final Object other$registrationYear = other.getRegistrationYear();
        if (this$registrationYear == null ? other$registrationYear != null : !this$registrationYear.equals(other$registrationYear)) return false;
        final Object this$registrationAuditStatus = this.getRegistrationAuditStatus();
        final Object other$registrationAuditStatus = other.getRegistrationAuditStatus();
        if (this$registrationAuditStatus == null ? other$registrationAuditStatus != null : !this$registrationAuditStatus.equals(other$registrationAuditStatus)) return false;
        final Object this$registrationStatus = this.getRegistrationStatus();
        final Object other$registrationStatus = other.getRegistrationStatus();
        if (this$registrationStatus == null ? other$registrationStatus != null : !this$registrationStatus.equals(other$registrationStatus)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$point = this.getPoint();
        final Object other$point = other.getPoint();
        if (this$point == null ? other$point != null : !this$point.equals(other$point)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$registrationTime = this.getRegistrationTime();
        final Object other$registrationTime = other.getRegistrationTime();
        if (this$registrationTime == null ? other$registrationTime != null : !this$registrationTime.equals(other$registrationTime)) return false;
        final Object this$typeName = this.getTypeName();
        final Object other$typeName = other.getTypeName();
        if (this$typeName == null ? other$typeName != null : !this$typeName.equals(other$typeName)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$adminName = this.getAdminName();
        final Object other$adminName = other.getAdminName();
        if (this$adminName == null ? other$adminName != null : !this$adminName.equals(other$adminName)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$workPlace = this.getWorkPlace();
        final Object other$workPlace = other.getWorkPlace();
        if (this$workPlace == null ? other$workPlace != null : !this$workPlace.equals(other$workPlace)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$qrCode = this.getQrCode();
        final Object other$qrCode = other.getQrCode();
        if (this$qrCode == null ? other$qrCode != null : !this$qrCode.equals(other$qrCode)) return false;
        final Object this$fieldAnswers = this.getFieldAnswers();
        final Object other$fieldAnswers = other.getFieldAnswers();
        if (this$fieldAnswers == null ? other$fieldAnswers != null : !this$fieldAnswers.equals(other$fieldAnswers)) return false;
        final Object this$levelShow = this.getLevelShow();
        final Object other$levelShow = other.getLevelShow();
        if (this$levelShow == null ? other$levelShow != null : !this$levelShow.equals(other$levelShow)) return false;
        final Object this$idCard = this.getIdCard();
        final Object other$idCard = other.getIdCard();
        if (this$idCard == null ? other$idCard != null : !this$idCard.equals(other$idCard)) return false;
        final Object this$evaluationTime = this.getEvaluationTime();
        final Object other$evaluationTime = other.getEvaluationTime();
        if (this$evaluationTime == null ? other$evaluationTime != null : !this$evaluationTime.equals(other$evaluationTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PractitionerItem;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $typeId = this.getTypeId();
        result = result * PRIME + ($typeId == null ? 43 : $typeId.hashCode());
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $hasQualificationCert = this.getHasQualificationCert();
        result = result * PRIME + ($hasQualificationCert == null ? 43 : $hasQualificationCert.hashCode());
        final Object $registrationId = this.getRegistrationId();
        result = result * PRIME + ($registrationId == null ? 43 : $registrationId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $registrationYear = this.getRegistrationYear();
        result = result * PRIME + ($registrationYear == null ? 43 : $registrationYear.hashCode());
        final Object $registrationAuditStatus = this.getRegistrationAuditStatus();
        result = result * PRIME + ($registrationAuditStatus == null ? 43 : $registrationAuditStatus.hashCode());
        final Object $registrationStatus = this.getRegistrationStatus();
        result = result * PRIME + ($registrationStatus == null ? 43 : $registrationStatus.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $point = this.getPoint();
        result = result * PRIME + ($point == null ? 43 : $point.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $registrationTime = this.getRegistrationTime();
        result = result * PRIME + ($registrationTime == null ? 43 : $registrationTime.hashCode());
        final Object $typeName = this.getTypeName();
        result = result * PRIME + ($typeName == null ? 43 : $typeName.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $adminName = this.getAdminName();
        result = result * PRIME + ($adminName == null ? 43 : $adminName.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $workPlace = this.getWorkPlace();
        result = result * PRIME + ($workPlace == null ? 43 : $workPlace.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $qrCode = this.getQrCode();
        result = result * PRIME + ($qrCode == null ? 43 : $qrCode.hashCode());
        final Object $fieldAnswers = this.getFieldAnswers();
        result = result * PRIME + ($fieldAnswers == null ? 43 : $fieldAnswers.hashCode());
        final Object $levelShow = this.getLevelShow();
        result = result * PRIME + ($levelShow == null ? 43 : $levelShow.hashCode());
        final Object $idCard = this.getIdCard();
        result = result * PRIME + ($idCard == null ? 43 : $idCard.hashCode());
        final Object $evaluationTime = this.getEvaluationTime();
        result = result * PRIME + ($evaluationTime == null ? 43 : $evaluationTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PractitionerItem(id=" + this.getId() + ", subjectId=" + this.getSubjectId() + ", memberId=" + this.getMemberId() + ", typeId=" + this.getTypeId() + ", certId=" + this.getCertId() + ", hasQualificationCert=" + this.getHasQualificationCert() + ", registrationId=" + this.getRegistrationId() + ", type=" + this.getType() + ", registrationYear=" + this.getRegistrationYear() + ", companyId=" + this.getCompanyId() + ", registrationTime=" + this.getRegistrationTime() + ", registrationAuditStatus=" + this.getRegistrationAuditStatus() + ", registrationStatus=" + this.getRegistrationStatus() + ", typeName=" + this.getTypeName() + ", username=" + this.getUsername() + ", adminName=" + this.getAdminName() + ", companyName=" + this.getCompanyName() + ", workPlace=" + this.getWorkPlace() + ", companyJob=" + this.getCompanyJob() + ", mobile=" + this.getMobile() + ", auditStatus=" + this.getAuditStatus() + ", qrCode=" + this.getQrCode() + ", fieldAnswers=" + this.getFieldAnswers() + ", levelShow=" + this.getLevelShow() + ", idCard=" + this.getIdCard() + ", point=" + this.getPoint() + ", evaluationTime=" + this.getEvaluationTime() + ")";
    }
}
