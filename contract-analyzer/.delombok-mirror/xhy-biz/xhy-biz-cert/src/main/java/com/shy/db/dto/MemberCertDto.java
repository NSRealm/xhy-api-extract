package com.shy.db.dto;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.TenantShIdBody;
import com.shy.common.util.Valid;
import com.shy.db.bo.CertPermitBo;
import javax.validation.constraints.NotNull;
import java.util.List;

public class MemberCertDto implements TenantShIdBody {
    @NotNull(groups = Valid.Create.class, message = "shId can\'t be null!")
    private Integer shId;
    @NotNull(groups = Valid.Create.class, message = "certId can\'t be null!")
    private Integer certId;
    private Long companyId;
    @NotNull(groups = Valid.Update.class, message = "memberCertId can\'t be null!")
    private Long memberCertId;
    private List<CertPermitBo> results;
    private List<FormFieldBo> answers;
    private Long userId;
    private Long uploadUser;
    private boolean genCertNo;
    private boolean noticeReceiver;
    private Integer multPageIds;
    private Long signUserId;
    private Long memberId;
    private Long offerId;
    private Long expertId;
    private Long agendaUserId;
    /**
     * 项目申报记录 id，发证后回写 mcId
     */
    private Long declareRecordId;
    private String qrCode;
    private Integer applyStatus;
    private Integer awardStatus;
    private Long changeId;
    private boolean bindDefaultMemberCert;
    private List<FormFieldBo> formAnswers;
    /**
     * 学时累计证书申请时选中的学时记录 id 列表
     */
    private List<Long> classHourIds;

    public MemberCertDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getCertId() {
        return this.certId;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public Long getMemberCertId() {
        return this.memberCertId;
    }

    public List<CertPermitBo> getResults() {
        return this.results;
    }

    public List<FormFieldBo> getAnswers() {
        return this.answers;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getUploadUser() {
        return this.uploadUser;
    }

    public boolean isGenCertNo() {
        return this.genCertNo;
    }

    public boolean isNoticeReceiver() {
        return this.noticeReceiver;
    }

    public Integer getMultPageIds() {
        return this.multPageIds;
    }

    public Long getSignUserId() {
        return this.signUserId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getOfferId() {
        return this.offerId;
    }

    public Long getExpertId() {
        return this.expertId;
    }

    public Long getAgendaUserId() {
        return this.agendaUserId;
    }

    /**
     * 项目申报记录 id，发证后回写 mcId
     */
    public Long getDeclareRecordId() {
        return this.declareRecordId;
    }

    public String getQrCode() {
        return this.qrCode;
    }

    public Integer getApplyStatus() {
        return this.applyStatus;
    }

    public Integer getAwardStatus() {
        return this.awardStatus;
    }

    public Long getChangeId() {
        return this.changeId;
    }

    public boolean isBindDefaultMemberCert() {
        return this.bindDefaultMemberCert;
    }

    public List<FormFieldBo> getFormAnswers() {
        return this.formAnswers;
    }

    /**
     * 学时累计证书申请时选中的学时记录 id 列表
     */
    public List<Long> getClassHourIds() {
        return this.classHourIds;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setCertId(final Integer certId) {
        this.certId = certId;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setMemberCertId(final Long memberCertId) {
        this.memberCertId = memberCertId;
    }

    public void setResults(final List<CertPermitBo> results) {
        this.results = results;
    }

    public void setAnswers(final List<FormFieldBo> answers) {
        this.answers = answers;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setUploadUser(final Long uploadUser) {
        this.uploadUser = uploadUser;
    }

    public void setGenCertNo(final boolean genCertNo) {
        this.genCertNo = genCertNo;
    }

    public void setNoticeReceiver(final boolean noticeReceiver) {
        this.noticeReceiver = noticeReceiver;
    }

    public void setMultPageIds(final Integer multPageIds) {
        this.multPageIds = multPageIds;
    }

    public void setSignUserId(final Long signUserId) {
        this.signUserId = signUserId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setOfferId(final Long offerId) {
        this.offerId = offerId;
    }

    public void setExpertId(final Long expertId) {
        this.expertId = expertId;
    }

    public void setAgendaUserId(final Long agendaUserId) {
        this.agendaUserId = agendaUserId;
    }

    /**
     * 项目申报记录 id，发证后回写 mcId
     */
    public void setDeclareRecordId(final Long declareRecordId) {
        this.declareRecordId = declareRecordId;
    }

    public void setQrCode(final String qrCode) {
        this.qrCode = qrCode;
    }

    public void setApplyStatus(final Integer applyStatus) {
        this.applyStatus = applyStatus;
    }

    public void setAwardStatus(final Integer awardStatus) {
        this.awardStatus = awardStatus;
    }

    public void setChangeId(final Long changeId) {
        this.changeId = changeId;
    }

    public void setBindDefaultMemberCert(final boolean bindDefaultMemberCert) {
        this.bindDefaultMemberCert = bindDefaultMemberCert;
    }

    public void setFormAnswers(final List<FormFieldBo> formAnswers) {
        this.formAnswers = formAnswers;
    }

    /**
     * 学时累计证书申请时选中的学时记录 id 列表
     */
    public void setClassHourIds(final List<Long> classHourIds) {
        this.classHourIds = classHourIds;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberCertDto)) return false;
        final MemberCertDto other = (MemberCertDto) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.isGenCertNo() != other.isGenCertNo()) return false;
        if (this.isNoticeReceiver() != other.isNoticeReceiver()) return false;
        if (this.isBindDefaultMemberCert() != other.isBindDefaultMemberCert()) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$memberCertId = this.getMemberCertId();
        final Object other$memberCertId = other.getMemberCertId();
        if (this$memberCertId == null ? other$memberCertId != null : !this$memberCertId.equals(other$memberCertId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$uploadUser = this.getUploadUser();
        final Object other$uploadUser = other.getUploadUser();
        if (this$uploadUser == null ? other$uploadUser != null : !this$uploadUser.equals(other$uploadUser)) return false;
        final Object this$multPageIds = this.getMultPageIds();
        final Object other$multPageIds = other.getMultPageIds();
        if (this$multPageIds == null ? other$multPageIds != null : !this$multPageIds.equals(other$multPageIds)) return false;
        final Object this$signUserId = this.getSignUserId();
        final Object other$signUserId = other.getSignUserId();
        if (this$signUserId == null ? other$signUserId != null : !this$signUserId.equals(other$signUserId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$offerId = this.getOfferId();
        final Object other$offerId = other.getOfferId();
        if (this$offerId == null ? other$offerId != null : !this$offerId.equals(other$offerId)) return false;
        final Object this$expertId = this.getExpertId();
        final Object other$expertId = other.getExpertId();
        if (this$expertId == null ? other$expertId != null : !this$expertId.equals(other$expertId)) return false;
        final Object this$agendaUserId = this.getAgendaUserId();
        final Object other$agendaUserId = other.getAgendaUserId();
        if (this$agendaUserId == null ? other$agendaUserId != null : !this$agendaUserId.equals(other$agendaUserId)) return false;
        final Object this$declareRecordId = this.getDeclareRecordId();
        final Object other$declareRecordId = other.getDeclareRecordId();
        if (this$declareRecordId == null ? other$declareRecordId != null : !this$declareRecordId.equals(other$declareRecordId)) return false;
        final Object this$applyStatus = this.getApplyStatus();
        final Object other$applyStatus = other.getApplyStatus();
        if (this$applyStatus == null ? other$applyStatus != null : !this$applyStatus.equals(other$applyStatus)) return false;
        final Object this$awardStatus = this.getAwardStatus();
        final Object other$awardStatus = other.getAwardStatus();
        if (this$awardStatus == null ? other$awardStatus != null : !this$awardStatus.equals(other$awardStatus)) return false;
        final Object this$changeId = this.getChangeId();
        final Object other$changeId = other.getChangeId();
        if (this$changeId == null ? other$changeId != null : !this$changeId.equals(other$changeId)) return false;
        final Object this$results = this.getResults();
        final Object other$results = other.getResults();
        if (this$results == null ? other$results != null : !this$results.equals(other$results)) return false;
        final Object this$answers = this.getAnswers();
        final Object other$answers = other.getAnswers();
        if (this$answers == null ? other$answers != null : !this$answers.equals(other$answers)) return false;
        final Object this$qrCode = this.getQrCode();
        final Object other$qrCode = other.getQrCode();
        if (this$qrCode == null ? other$qrCode != null : !this$qrCode.equals(other$qrCode)) return false;
        final Object this$formAnswers = this.getFormAnswers();
        final Object other$formAnswers = other.getFormAnswers();
        if (this$formAnswers == null ? other$formAnswers != null : !this$formAnswers.equals(other$formAnswers)) return false;
        final Object this$classHourIds = this.getClassHourIds();
        final Object other$classHourIds = other.getClassHourIds();
        if (this$classHourIds == null ? other$classHourIds != null : !this$classHourIds.equals(other$classHourIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberCertDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + (this.isGenCertNo() ? 79 : 97);
        result = result * PRIME + (this.isNoticeReceiver() ? 79 : 97);
        result = result * PRIME + (this.isBindDefaultMemberCert() ? 79 : 97);
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $memberCertId = this.getMemberCertId();
        result = result * PRIME + ($memberCertId == null ? 43 : $memberCertId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $uploadUser = this.getUploadUser();
        result = result * PRIME + ($uploadUser == null ? 43 : $uploadUser.hashCode());
        final Object $multPageIds = this.getMultPageIds();
        result = result * PRIME + ($multPageIds == null ? 43 : $multPageIds.hashCode());
        final Object $signUserId = this.getSignUserId();
        result = result * PRIME + ($signUserId == null ? 43 : $signUserId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $offerId = this.getOfferId();
        result = result * PRIME + ($offerId == null ? 43 : $offerId.hashCode());
        final Object $expertId = this.getExpertId();
        result = result * PRIME + ($expertId == null ? 43 : $expertId.hashCode());
        final Object $agendaUserId = this.getAgendaUserId();
        result = result * PRIME + ($agendaUserId == null ? 43 : $agendaUserId.hashCode());
        final Object $declareRecordId = this.getDeclareRecordId();
        result = result * PRIME + ($declareRecordId == null ? 43 : $declareRecordId.hashCode());
        final Object $applyStatus = this.getApplyStatus();
        result = result * PRIME + ($applyStatus == null ? 43 : $applyStatus.hashCode());
        final Object $awardStatus = this.getAwardStatus();
        result = result * PRIME + ($awardStatus == null ? 43 : $awardStatus.hashCode());
        final Object $changeId = this.getChangeId();
        result = result * PRIME + ($changeId == null ? 43 : $changeId.hashCode());
        final Object $results = this.getResults();
        result = result * PRIME + ($results == null ? 43 : $results.hashCode());
        final Object $answers = this.getAnswers();
        result = result * PRIME + ($answers == null ? 43 : $answers.hashCode());
        final Object $qrCode = this.getQrCode();
        result = result * PRIME + ($qrCode == null ? 43 : $qrCode.hashCode());
        final Object $formAnswers = this.getFormAnswers();
        result = result * PRIME + ($formAnswers == null ? 43 : $formAnswers.hashCode());
        final Object $classHourIds = this.getClassHourIds();
        result = result * PRIME + ($classHourIds == null ? 43 : $classHourIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberCertDto(shId=" + this.getShId() + ", certId=" + this.getCertId() + ", companyId=" + this.getCompanyId() + ", memberCertId=" + this.getMemberCertId() + ", results=" + this.getResults() + ", answers=" + this.getAnswers() + ", userId=" + this.getUserId() + ", uploadUser=" + this.getUploadUser() + ", genCertNo=" + this.isGenCertNo() + ", noticeReceiver=" + this.isNoticeReceiver() + ", multPageIds=" + this.getMultPageIds() + ", signUserId=" + this.getSignUserId() + ", memberId=" + this.getMemberId() + ", offerId=" + this.getOfferId() + ", expertId=" + this.getExpertId() + ", agendaUserId=" + this.getAgendaUserId() + ", declareRecordId=" + this.getDeclareRecordId() + ", qrCode=" + this.getQrCode() + ", applyStatus=" + this.getApplyStatus() + ", awardStatus=" + this.getAwardStatus() + ", changeId=" + this.getChangeId() + ", bindDefaultMemberCert=" + this.isBindDefaultMemberCert() + ", formAnswers=" + this.getFormAnswers() + ", classHourIds=" + this.getClassHourIds() + ")";
    }
}
