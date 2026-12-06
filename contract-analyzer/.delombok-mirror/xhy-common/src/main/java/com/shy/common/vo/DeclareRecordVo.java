package com.shy.common.vo;

import com.shy.common.bo.FormPageBo;
import java.math.BigDecimal;
import java.util.List;

public class DeclareRecordVo {
    private Long recordId;
    private Long declarationId;
    private Integer payId;
    private Integer payStatus;
    private Long processId;
    private String title;
    private Long projectTypeId;
    private Integer declarationSubject;
    private String projectName;
    private String declarer;
    private List<FormPageBo> formPages;
    private Long auditCompany;

    public DeclareRecordVo() {
    }

    public Long getRecordId() {
        return this.recordId;
    }

    public Long getDeclarationId() {
        return this.declarationId;
    }

    public Integer getPayId() {
        return this.payId;
    }

    public Integer getPayStatus() {
        return this.payStatus;
    }

    public Long getProcessId() {
        return this.processId;
    }

    public String getTitle() {
        return this.title;
    }

    public Long getProjectTypeId() {
        return this.projectTypeId;
    }

    public Integer getDeclarationSubject() {
        return this.declarationSubject;
    }

    public String getProjectName() {
        return this.projectName;
    }

    public String getDeclarer() {
        return this.declarer;
    }

    public List<FormPageBo> getFormPages() {
        return this.formPages;
    }

    public Long getAuditCompany() {
        return this.auditCompany;
    }

    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    public void setDeclarationId(final Long declarationId) {
        this.declarationId = declarationId;
    }

    public void setPayId(final Integer payId) {
        this.payId = payId;
    }

    public void setPayStatus(final Integer payStatus) {
        this.payStatus = payStatus;
    }

    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setProjectTypeId(final Long projectTypeId) {
        this.projectTypeId = projectTypeId;
    }

    public void setDeclarationSubject(final Integer declarationSubject) {
        this.declarationSubject = declarationSubject;
    }

    public void setProjectName(final String projectName) {
        this.projectName = projectName;
    }

    public void setDeclarer(final String declarer) {
        this.declarer = declarer;
    }

    public void setFormPages(final List<FormPageBo> formPages) {
        this.formPages = formPages;
    }

    public void setAuditCompany(final Long auditCompany) {
        this.auditCompany = auditCompany;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DeclareRecordVo)) return false;
        final DeclareRecordVo other = (DeclareRecordVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$declarationId = this.getDeclarationId();
        final Object other$declarationId = other.getDeclarationId();
        if (this$declarationId == null ? other$declarationId != null : !this$declarationId.equals(other$declarationId)) return false;
        final Object this$payId = this.getPayId();
        final Object other$payId = other.getPayId();
        if (this$payId == null ? other$payId != null : !this$payId.equals(other$payId)) return false;
        final Object this$payStatus = this.getPayStatus();
        final Object other$payStatus = other.getPayStatus();
        if (this$payStatus == null ? other$payStatus != null : !this$payStatus.equals(other$payStatus)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$projectTypeId = this.getProjectTypeId();
        final Object other$projectTypeId = other.getProjectTypeId();
        if (this$projectTypeId == null ? other$projectTypeId != null : !this$projectTypeId.equals(other$projectTypeId)) return false;
        final Object this$declarationSubject = this.getDeclarationSubject();
        final Object other$declarationSubject = other.getDeclarationSubject();
        if (this$declarationSubject == null ? other$declarationSubject != null : !this$declarationSubject.equals(other$declarationSubject)) return false;
        final Object this$auditCompany = this.getAuditCompany();
        final Object other$auditCompany = other.getAuditCompany();
        if (this$auditCompany == null ? other$auditCompany != null : !this$auditCompany.equals(other$auditCompany)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$projectName = this.getProjectName();
        final Object other$projectName = other.getProjectName();
        if (this$projectName == null ? other$projectName != null : !this$projectName.equals(other$projectName)) return false;
        final Object this$declarer = this.getDeclarer();
        final Object other$declarer = other.getDeclarer();
        if (this$declarer == null ? other$declarer != null : !this$declarer.equals(other$declarer)) return false;
        final Object this$formPages = this.getFormPages();
        final Object other$formPages = other.getFormPages();
        if (this$formPages == null ? other$formPages != null : !this$formPages.equals(other$formPages)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DeclareRecordVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $declarationId = this.getDeclarationId();
        result = result * PRIME + ($declarationId == null ? 43 : $declarationId.hashCode());
        final Object $payId = this.getPayId();
        result = result * PRIME + ($payId == null ? 43 : $payId.hashCode());
        final Object $payStatus = this.getPayStatus();
        result = result * PRIME + ($payStatus == null ? 43 : $payStatus.hashCode());
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $projectTypeId = this.getProjectTypeId();
        result = result * PRIME + ($projectTypeId == null ? 43 : $projectTypeId.hashCode());
        final Object $declarationSubject = this.getDeclarationSubject();
        result = result * PRIME + ($declarationSubject == null ? 43 : $declarationSubject.hashCode());
        final Object $auditCompany = this.getAuditCompany();
        result = result * PRIME + ($auditCompany == null ? 43 : $auditCompany.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $projectName = this.getProjectName();
        result = result * PRIME + ($projectName == null ? 43 : $projectName.hashCode());
        final Object $declarer = this.getDeclarer();
        result = result * PRIME + ($declarer == null ? 43 : $declarer.hashCode());
        final Object $formPages = this.getFormPages();
        result = result * PRIME + ($formPages == null ? 43 : $formPages.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DeclareRecordVo(recordId=" + this.getRecordId() + ", declarationId=" + this.getDeclarationId() + ", payId=" + this.getPayId() + ", payStatus=" + this.getPayStatus() + ", processId=" + this.getProcessId() + ", title=" + this.getTitle() + ", projectTypeId=" + this.getProjectTypeId() + ", declarationSubject=" + this.getDeclarationSubject() + ", projectName=" + this.getProjectName() + ", declarer=" + this.getDeclarer() + ", formPages=" + this.getFormPages() + ", auditCompany=" + this.getAuditCompany() + ")";
    }
}
