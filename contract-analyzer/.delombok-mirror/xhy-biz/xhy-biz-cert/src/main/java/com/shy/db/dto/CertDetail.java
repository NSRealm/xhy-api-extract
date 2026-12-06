package com.shy.db.dto;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.process.ProcessUserBo;
import com.shy.db.entity.XhyCertAudit;
import com.shy.db.entity.ZpCertPage;
import com.shy.db.spi.cert.CertClassHourRecordBo;
import java.util.List;

/**
 * @author lxl
 * @date 2022/1/10
 * @desc
 */
public class CertDetail {
    private Integer shId;
    private Integer certId;
    private Long formId;
    private String certName;
    private List<FormFieldBo> formAnswers;
    private Long userId;
    private Long uploadUser;
    private Boolean uploadEnable;
    private Long memberId;
    private Long companyId;
    private String templateUrl;
    private Integer templateId;
    private Integer applyStatus;
    private Integer auditStatus;
    private String qrCode;
    private Integer certType;
    private Boolean isOnlyOne;
    private List<ZpCertPage> pages;
    private Integer awardStatus;
    private Boolean newCanEdit;
    /**
     * 证书所属
     */
    private String certOwn;
    private Boolean multiTemplate;
    private Integer multiType;
    private Integer multPageIds;
    /**
     * 拒绝理由
     */
    private String rejectReason;
    /**
     * 证书变更记录ID（用于驳回重提）
     */
    private Long changeId;
    private ProcessUserBo processUserBo;
    private XhyCertAudit certAudit;
    /**
     * 学时累计证书关联的学时明细
     */
    private List<CertClassHourRecordBo> classHourRecords;

    public Boolean getAllowAutoGenerate() {
        return templateId != null && templateId != 0 && templateId != 3;
    }

    public CertDetail() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getCertId() {
        return this.certId;
    }

    public Long getFormId() {
        return this.formId;
    }

    public String getCertName() {
        return this.certName;
    }

    public List<FormFieldBo> getFormAnswers() {
        return this.formAnswers;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getUploadUser() {
        return this.uploadUser;
    }

    public Boolean getUploadEnable() {
        return this.uploadEnable;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public String getTemplateUrl() {
        return this.templateUrl;
    }

    public Integer getTemplateId() {
        return this.templateId;
    }

    public Integer getApplyStatus() {
        return this.applyStatus;
    }

    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    public String getQrCode() {
        return this.qrCode;
    }

    public Integer getCertType() {
        return this.certType;
    }

    public Boolean getIsOnlyOne() {
        return this.isOnlyOne;
    }

    public List<ZpCertPage> getPages() {
        return this.pages;
    }

    public Integer getAwardStatus() {
        return this.awardStatus;
    }

    public Boolean getNewCanEdit() {
        return this.newCanEdit;
    }

    /**
     * 证书所属
     */
    public String getCertOwn() {
        return this.certOwn;
    }

    public Boolean getMultiTemplate() {
        return this.multiTemplate;
    }

    public Integer getMultiType() {
        return this.multiType;
    }

    public Integer getMultPageIds() {
        return this.multPageIds;
    }

    /**
     * 拒绝理由
     */
    public String getRejectReason() {
        return this.rejectReason;
    }

    /**
     * 证书变更记录ID（用于驳回重提）
     */
    public Long getChangeId() {
        return this.changeId;
    }

    public ProcessUserBo getProcessUserBo() {
        return this.processUserBo;
    }

    public XhyCertAudit getCertAudit() {
        return this.certAudit;
    }

    /**
     * 学时累计证书关联的学时明细
     */
    public List<CertClassHourRecordBo> getClassHourRecords() {
        return this.classHourRecords;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setCertId(final Integer certId) {
        this.certId = certId;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setCertName(final String certName) {
        this.certName = certName;
    }

    public void setFormAnswers(final List<FormFieldBo> formAnswers) {
        this.formAnswers = formAnswers;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setUploadUser(final Long uploadUser) {
        this.uploadUser = uploadUser;
    }

    public void setUploadEnable(final Boolean uploadEnable) {
        this.uploadEnable = uploadEnable;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setTemplateUrl(final String templateUrl) {
        this.templateUrl = templateUrl;
    }

    public void setTemplateId(final Integer templateId) {
        this.templateId = templateId;
    }

    public void setApplyStatus(final Integer applyStatus) {
        this.applyStatus = applyStatus;
    }

    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public void setQrCode(final String qrCode) {
        this.qrCode = qrCode;
    }

    public void setCertType(final Integer certType) {
        this.certType = certType;
    }

    public void setIsOnlyOne(final Boolean isOnlyOne) {
        this.isOnlyOne = isOnlyOne;
    }

    public void setPages(final List<ZpCertPage> pages) {
        this.pages = pages;
    }

    public void setAwardStatus(final Integer awardStatus) {
        this.awardStatus = awardStatus;
    }

    public void setNewCanEdit(final Boolean newCanEdit) {
        this.newCanEdit = newCanEdit;
    }

    /**
     * 证书所属
     */
    public void setCertOwn(final String certOwn) {
        this.certOwn = certOwn;
    }

    public void setMultiTemplate(final Boolean multiTemplate) {
        this.multiTemplate = multiTemplate;
    }

    public void setMultiType(final Integer multiType) {
        this.multiType = multiType;
    }

    public void setMultPageIds(final Integer multPageIds) {
        this.multPageIds = multPageIds;
    }

    /**
     * 拒绝理由
     */
    public void setRejectReason(final String rejectReason) {
        this.rejectReason = rejectReason;
    }

    /**
     * 证书变更记录ID（用于驳回重提）
     */
    public void setChangeId(final Long changeId) {
        this.changeId = changeId;
    }

    public void setProcessUserBo(final ProcessUserBo processUserBo) {
        this.processUserBo = processUserBo;
    }

    public void setCertAudit(final XhyCertAudit certAudit) {
        this.certAudit = certAudit;
    }

    /**
     * 学时累计证书关联的学时明细
     */
    public void setClassHourRecords(final List<CertClassHourRecordBo> classHourRecords) {
        this.classHourRecords = classHourRecords;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CertDetail)) return false;
        final CertDetail other = (CertDetail) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$uploadUser = this.getUploadUser();
        final Object other$uploadUser = other.getUploadUser();
        if (this$uploadUser == null ? other$uploadUser != null : !this$uploadUser.equals(other$uploadUser)) return false;
        final Object this$uploadEnable = this.getUploadEnable();
        final Object other$uploadEnable = other.getUploadEnable();
        if (this$uploadEnable == null ? other$uploadEnable != null : !this$uploadEnable.equals(other$uploadEnable)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$templateId = this.getTemplateId();
        final Object other$templateId = other.getTemplateId();
        if (this$templateId == null ? other$templateId != null : !this$templateId.equals(other$templateId)) return false;
        final Object this$applyStatus = this.getApplyStatus();
        final Object other$applyStatus = other.getApplyStatus();
        if (this$applyStatus == null ? other$applyStatus != null : !this$applyStatus.equals(other$applyStatus)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$certType = this.getCertType();
        final Object other$certType = other.getCertType();
        if (this$certType == null ? other$certType != null : !this$certType.equals(other$certType)) return false;
        final Object this$isOnlyOne = this.getIsOnlyOne();
        final Object other$isOnlyOne = other.getIsOnlyOne();
        if (this$isOnlyOne == null ? other$isOnlyOne != null : !this$isOnlyOne.equals(other$isOnlyOne)) return false;
        final Object this$awardStatus = this.getAwardStatus();
        final Object other$awardStatus = other.getAwardStatus();
        if (this$awardStatus == null ? other$awardStatus != null : !this$awardStatus.equals(other$awardStatus)) return false;
        final Object this$newCanEdit = this.getNewCanEdit();
        final Object other$newCanEdit = other.getNewCanEdit();
        if (this$newCanEdit == null ? other$newCanEdit != null : !this$newCanEdit.equals(other$newCanEdit)) return false;
        final Object this$multiTemplate = this.getMultiTemplate();
        final Object other$multiTemplate = other.getMultiTemplate();
        if (this$multiTemplate == null ? other$multiTemplate != null : !this$multiTemplate.equals(other$multiTemplate)) return false;
        final Object this$multiType = this.getMultiType();
        final Object other$multiType = other.getMultiType();
        if (this$multiType == null ? other$multiType != null : !this$multiType.equals(other$multiType)) return false;
        final Object this$multPageIds = this.getMultPageIds();
        final Object other$multPageIds = other.getMultPageIds();
        if (this$multPageIds == null ? other$multPageIds != null : !this$multPageIds.equals(other$multPageIds)) return false;
        final Object this$changeId = this.getChangeId();
        final Object other$changeId = other.getChangeId();
        if (this$changeId == null ? other$changeId != null : !this$changeId.equals(other$changeId)) return false;
        final Object this$certName = this.getCertName();
        final Object other$certName = other.getCertName();
        if (this$certName == null ? other$certName != null : !this$certName.equals(other$certName)) return false;
        final Object this$formAnswers = this.getFormAnswers();
        final Object other$formAnswers = other.getFormAnswers();
        if (this$formAnswers == null ? other$formAnswers != null : !this$formAnswers.equals(other$formAnswers)) return false;
        final Object this$templateUrl = this.getTemplateUrl();
        final Object other$templateUrl = other.getTemplateUrl();
        if (this$templateUrl == null ? other$templateUrl != null : !this$templateUrl.equals(other$templateUrl)) return false;
        final Object this$qrCode = this.getQrCode();
        final Object other$qrCode = other.getQrCode();
        if (this$qrCode == null ? other$qrCode != null : !this$qrCode.equals(other$qrCode)) return false;
        final Object this$pages = this.getPages();
        final Object other$pages = other.getPages();
        if (this$pages == null ? other$pages != null : !this$pages.equals(other$pages)) return false;
        final Object this$certOwn = this.getCertOwn();
        final Object other$certOwn = other.getCertOwn();
        if (this$certOwn == null ? other$certOwn != null : !this$certOwn.equals(other$certOwn)) return false;
        final Object this$rejectReason = this.getRejectReason();
        final Object other$rejectReason = other.getRejectReason();
        if (this$rejectReason == null ? other$rejectReason != null : !this$rejectReason.equals(other$rejectReason)) return false;
        final Object this$processUserBo = this.getProcessUserBo();
        final Object other$processUserBo = other.getProcessUserBo();
        if (this$processUserBo == null ? other$processUserBo != null : !this$processUserBo.equals(other$processUserBo)) return false;
        final Object this$certAudit = this.getCertAudit();
        final Object other$certAudit = other.getCertAudit();
        if (this$certAudit == null ? other$certAudit != null : !this$certAudit.equals(other$certAudit)) return false;
        final Object this$classHourRecords = this.getClassHourRecords();
        final Object other$classHourRecords = other.getClassHourRecords();
        if (this$classHourRecords == null ? other$classHourRecords != null : !this$classHourRecords.equals(other$classHourRecords)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CertDetail;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $uploadUser = this.getUploadUser();
        result = result * PRIME + ($uploadUser == null ? 43 : $uploadUser.hashCode());
        final Object $uploadEnable = this.getUploadEnable();
        result = result * PRIME + ($uploadEnable == null ? 43 : $uploadEnable.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $templateId = this.getTemplateId();
        result = result * PRIME + ($templateId == null ? 43 : $templateId.hashCode());
        final Object $applyStatus = this.getApplyStatus();
        result = result * PRIME + ($applyStatus == null ? 43 : $applyStatus.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $certType = this.getCertType();
        result = result * PRIME + ($certType == null ? 43 : $certType.hashCode());
        final Object $isOnlyOne = this.getIsOnlyOne();
        result = result * PRIME + ($isOnlyOne == null ? 43 : $isOnlyOne.hashCode());
        final Object $awardStatus = this.getAwardStatus();
        result = result * PRIME + ($awardStatus == null ? 43 : $awardStatus.hashCode());
        final Object $newCanEdit = this.getNewCanEdit();
        result = result * PRIME + ($newCanEdit == null ? 43 : $newCanEdit.hashCode());
        final Object $multiTemplate = this.getMultiTemplate();
        result = result * PRIME + ($multiTemplate == null ? 43 : $multiTemplate.hashCode());
        final Object $multiType = this.getMultiType();
        result = result * PRIME + ($multiType == null ? 43 : $multiType.hashCode());
        final Object $multPageIds = this.getMultPageIds();
        result = result * PRIME + ($multPageIds == null ? 43 : $multPageIds.hashCode());
        final Object $changeId = this.getChangeId();
        result = result * PRIME + ($changeId == null ? 43 : $changeId.hashCode());
        final Object $certName = this.getCertName();
        result = result * PRIME + ($certName == null ? 43 : $certName.hashCode());
        final Object $formAnswers = this.getFormAnswers();
        result = result * PRIME + ($formAnswers == null ? 43 : $formAnswers.hashCode());
        final Object $templateUrl = this.getTemplateUrl();
        result = result * PRIME + ($templateUrl == null ? 43 : $templateUrl.hashCode());
        final Object $qrCode = this.getQrCode();
        result = result * PRIME + ($qrCode == null ? 43 : $qrCode.hashCode());
        final Object $pages = this.getPages();
        result = result * PRIME + ($pages == null ? 43 : $pages.hashCode());
        final Object $certOwn = this.getCertOwn();
        result = result * PRIME + ($certOwn == null ? 43 : $certOwn.hashCode());
        final Object $rejectReason = this.getRejectReason();
        result = result * PRIME + ($rejectReason == null ? 43 : $rejectReason.hashCode());
        final Object $processUserBo = this.getProcessUserBo();
        result = result * PRIME + ($processUserBo == null ? 43 : $processUserBo.hashCode());
        final Object $certAudit = this.getCertAudit();
        result = result * PRIME + ($certAudit == null ? 43 : $certAudit.hashCode());
        final Object $classHourRecords = this.getClassHourRecords();
        result = result * PRIME + ($classHourRecords == null ? 43 : $classHourRecords.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CertDetail(shId=" + this.getShId() + ", certId=" + this.getCertId() + ", formId=" + this.getFormId() + ", certName=" + this.getCertName() + ", formAnswers=" + this.getFormAnswers() + ", userId=" + this.getUserId() + ", uploadUser=" + this.getUploadUser() + ", uploadEnable=" + this.getUploadEnable() + ", memberId=" + this.getMemberId() + ", companyId=" + this.getCompanyId() + ", templateUrl=" + this.getTemplateUrl() + ", templateId=" + this.getTemplateId() + ", applyStatus=" + this.getApplyStatus() + ", auditStatus=" + this.getAuditStatus() + ", qrCode=" + this.getQrCode() + ", certType=" + this.getCertType() + ", isOnlyOne=" + this.getIsOnlyOne() + ", pages=" + this.getPages() + ", awardStatus=" + this.getAwardStatus() + ", newCanEdit=" + this.getNewCanEdit() + ", certOwn=" + this.getCertOwn() + ", multiTemplate=" + this.getMultiTemplate() + ", multiType=" + this.getMultiType() + ", multPageIds=" + this.getMultPageIds() + ", rejectReason=" + this.getRejectReason() + ", changeId=" + this.getChangeId() + ", processUserBo=" + this.getProcessUserBo() + ", certAudit=" + this.getCertAudit() + ", classHourRecords=" + this.getClassHourRecords() + ")";
    }
}
