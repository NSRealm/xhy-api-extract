package com.shy.common.dto;

/**
 * 项目申报发证预填信息（供证书 permitList 组装）
 */
public class DeclareCertFillDto {
    private Long recordId;
    private Integer shId;
    /**
     * 申报主体：1集体 2人才 3项目
     */
    private Integer declarationSubject;
    private String projectName;
    private String declarer;
    private String finishCompany;
    private String finishUsers;
    private String declareResult;
    /**
     * 项目编号（申报记录 recordNo）
     */
    private String recordNo;
    private Long userId;
    private Long memberId;
    private Long companyId;
    private String companyName;
    private String submitUsername;
    private String submitMobile;

    public DeclareCertFillDto() {
    }

    public Long getRecordId() {
        return this.recordId;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 申报主体：1集体 2人才 3项目
     */
    public Integer getDeclarationSubject() {
        return this.declarationSubject;
    }

    public String getProjectName() {
        return this.projectName;
    }

    public String getDeclarer() {
        return this.declarer;
    }

    public String getFinishCompany() {
        return this.finishCompany;
    }

    public String getFinishUsers() {
        return this.finishUsers;
    }

    public String getDeclareResult() {
        return this.declareResult;
    }

    /**
     * 项目编号（申报记录 recordNo）
     */
    public String getRecordNo() {
        return this.recordNo;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getSubmitUsername() {
        return this.submitUsername;
    }

    public String getSubmitMobile() {
        return this.submitMobile;
    }

    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 申报主体：1集体 2人才 3项目
     */
    public void setDeclarationSubject(final Integer declarationSubject) {
        this.declarationSubject = declarationSubject;
    }

    public void setProjectName(final String projectName) {
        this.projectName = projectName;
    }

    public void setDeclarer(final String declarer) {
        this.declarer = declarer;
    }

    public void setFinishCompany(final String finishCompany) {
        this.finishCompany = finishCompany;
    }

    public void setFinishUsers(final String finishUsers) {
        this.finishUsers = finishUsers;
    }

    public void setDeclareResult(final String declareResult) {
        this.declareResult = declareResult;
    }

    /**
     * 项目编号（申报记录 recordNo）
     */
    public void setRecordNo(final String recordNo) {
        this.recordNo = recordNo;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setSubmitUsername(final String submitUsername) {
        this.submitUsername = submitUsername;
    }

    public void setSubmitMobile(final String submitMobile) {
        this.submitMobile = submitMobile;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DeclareCertFillDto)) return false;
        final DeclareCertFillDto other = (DeclareCertFillDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$declarationSubject = this.getDeclarationSubject();
        final Object other$declarationSubject = other.getDeclarationSubject();
        if (this$declarationSubject == null ? other$declarationSubject != null : !this$declarationSubject.equals(other$declarationSubject)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$projectName = this.getProjectName();
        final Object other$projectName = other.getProjectName();
        if (this$projectName == null ? other$projectName != null : !this$projectName.equals(other$projectName)) return false;
        final Object this$declarer = this.getDeclarer();
        final Object other$declarer = other.getDeclarer();
        if (this$declarer == null ? other$declarer != null : !this$declarer.equals(other$declarer)) return false;
        final Object this$finishCompany = this.getFinishCompany();
        final Object other$finishCompany = other.getFinishCompany();
        if (this$finishCompany == null ? other$finishCompany != null : !this$finishCompany.equals(other$finishCompany)) return false;
        final Object this$finishUsers = this.getFinishUsers();
        final Object other$finishUsers = other.getFinishUsers();
        if (this$finishUsers == null ? other$finishUsers != null : !this$finishUsers.equals(other$finishUsers)) return false;
        final Object this$declareResult = this.getDeclareResult();
        final Object other$declareResult = other.getDeclareResult();
        if (this$declareResult == null ? other$declareResult != null : !this$declareResult.equals(other$declareResult)) return false;
        final Object this$recordNo = this.getRecordNo();
        final Object other$recordNo = other.getRecordNo();
        if (this$recordNo == null ? other$recordNo != null : !this$recordNo.equals(other$recordNo)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$submitUsername = this.getSubmitUsername();
        final Object other$submitUsername = other.getSubmitUsername();
        if (this$submitUsername == null ? other$submitUsername != null : !this$submitUsername.equals(other$submitUsername)) return false;
        final Object this$submitMobile = this.getSubmitMobile();
        final Object other$submitMobile = other.getSubmitMobile();
        if (this$submitMobile == null ? other$submitMobile != null : !this$submitMobile.equals(other$submitMobile)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DeclareCertFillDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $declarationSubject = this.getDeclarationSubject();
        result = result * PRIME + ($declarationSubject == null ? 43 : $declarationSubject.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $projectName = this.getProjectName();
        result = result * PRIME + ($projectName == null ? 43 : $projectName.hashCode());
        final Object $declarer = this.getDeclarer();
        result = result * PRIME + ($declarer == null ? 43 : $declarer.hashCode());
        final Object $finishCompany = this.getFinishCompany();
        result = result * PRIME + ($finishCompany == null ? 43 : $finishCompany.hashCode());
        final Object $finishUsers = this.getFinishUsers();
        result = result * PRIME + ($finishUsers == null ? 43 : $finishUsers.hashCode());
        final Object $declareResult = this.getDeclareResult();
        result = result * PRIME + ($declareResult == null ? 43 : $declareResult.hashCode());
        final Object $recordNo = this.getRecordNo();
        result = result * PRIME + ($recordNo == null ? 43 : $recordNo.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $submitUsername = this.getSubmitUsername();
        result = result * PRIME + ($submitUsername == null ? 43 : $submitUsername.hashCode());
        final Object $submitMobile = this.getSubmitMobile();
        result = result * PRIME + ($submitMobile == null ? 43 : $submitMobile.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DeclareCertFillDto(recordId=" + this.getRecordId() + ", shId=" + this.getShId() + ", declarationSubject=" + this.getDeclarationSubject() + ", projectName=" + this.getProjectName() + ", declarer=" + this.getDeclarer() + ", finishCompany=" + this.getFinishCompany() + ", finishUsers=" + this.getFinishUsers() + ", declareResult=" + this.getDeclareResult() + ", recordNo=" + this.getRecordNo() + ", userId=" + this.getUserId() + ", memberId=" + this.getMemberId() + ", companyId=" + this.getCompanyId() + ", companyName=" + this.getCompanyName() + ", submitUsername=" + this.getSubmitUsername() + ", submitMobile=" + this.getSubmitMobile() + ")";
    }
}
