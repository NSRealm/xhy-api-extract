package com.shy.common.dto.bizForm;

import com.shy.common.annotation.BizField;
import com.shy.common.annotation.Ignore;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.itfc.BizFormDtoToFieldAnswer;
import com.shy.common.itfc.JobNameExternalDisplay;
import java.util.Date;
import java.util.List;

/**
 * @author lxl
 * @Description 表单-专家默认字段映射对象
 * @createTime 2024年06月21日 14:07:00
 */
public class MemberFormDto implements BizFormDtoToFieldAnswer, JobNameExternalDisplay {
    @Ignore
    private Long memberId;
    @Ignore
    private Integer memberType;
    @Ignore
    private Long mcId;
    @Ignore
    private Integer showType;
    @BizField(BizField.BizType.BRANCH)
    private Integer branchId;
    @BizField(BizField.BizType.JOB)
    private List<Integer> jobId;
    @BizField(BizField.BizType.JOB)
    private String applyJob;
    @BizField(BizField.BizType.BRANCH)
    private List<Integer> committees;
    @BizField(BizField.BizType.REGION)
    private String memberRegionCode;
    private Integer shId;
    private String memberNo;
    private Date joinTime;
    private Date expireTime;
    private String referenceName;
    private String referenceMobile;
    private String applyScanResource;
    private String attachment;
    private String note;
    private String memberIntroduction;
    private Date payedTo;
    private Long userId;
    @Ignore
    private List<FormFieldBo> formAnswers;

    @Override
    public Boolean needAssemblePropertyAnswerMap() {
        return true;
    }

    @Override
    public void setJobName(String jobName) {
    }

    public MemberFormDto() {
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public Long getMcId() {
        return this.mcId;
    }

    public Integer getShowType() {
        return this.showType;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public List<Integer> getJobId() {
        return this.jobId;
    }

    public String getApplyJob() {
        return this.applyJob;
    }

    public List<Integer> getCommittees() {
        return this.committees;
    }

    public String getMemberRegionCode() {
        return this.memberRegionCode;
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getMemberNo() {
        return this.memberNo;
    }

    public Date getJoinTime() {
        return this.joinTime;
    }

    public Date getExpireTime() {
        return this.expireTime;
    }

    public String getReferenceName() {
        return this.referenceName;
    }

    public String getReferenceMobile() {
        return this.referenceMobile;
    }

    public String getApplyScanResource() {
        return this.applyScanResource;
    }

    public String getAttachment() {
        return this.attachment;
    }

    public String getNote() {
        return this.note;
    }

    public String getMemberIntroduction() {
        return this.memberIntroduction;
    }

    public Date getPayedTo() {
        return this.payedTo;
    }

    public Long getUserId() {
        return this.userId;
    }

    public List<FormFieldBo> getFormAnswers() {
        return this.formAnswers;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setMcId(final Long mcId) {
        this.mcId = mcId;
    }

    public void setShowType(final Integer showType) {
        this.showType = showType;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setJobId(final List<Integer> jobId) {
        this.jobId = jobId;
    }

    public void setApplyJob(final String applyJob) {
        this.applyJob = applyJob;
    }

    public void setCommittees(final List<Integer> committees) {
        this.committees = committees;
    }

    public void setMemberRegionCode(final String memberRegionCode) {
        this.memberRegionCode = memberRegionCode;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setMemberNo(final String memberNo) {
        this.memberNo = memberNo;
    }

    public void setJoinTime(final Date joinTime) {
        this.joinTime = joinTime;
    }

    public void setExpireTime(final Date expireTime) {
        this.expireTime = expireTime;
    }

    public void setReferenceName(final String referenceName) {
        this.referenceName = referenceName;
    }

    public void setReferenceMobile(final String referenceMobile) {
        this.referenceMobile = referenceMobile;
    }

    public void setApplyScanResource(final String applyScanResource) {
        this.applyScanResource = applyScanResource;
    }

    public void setAttachment(final String attachment) {
        this.attachment = attachment;
    }

    public void setNote(final String note) {
        this.note = note;
    }

    public void setMemberIntroduction(final String memberIntroduction) {
        this.memberIntroduction = memberIntroduction;
    }

    public void setPayedTo(final Date payedTo) {
        this.payedTo = payedTo;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setFormAnswers(final List<FormFieldBo> formAnswers) {
        this.formAnswers = formAnswers;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberFormDto)) return false;
        final MemberFormDto other = (MemberFormDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$mcId = this.getMcId();
        final Object other$mcId = other.getMcId();
        if (this$mcId == null ? other$mcId != null : !this$mcId.equals(other$mcId)) return false;
        final Object this$showType = this.getShowType();
        final Object other$showType = other.getShowType();
        if (this$showType == null ? other$showType != null : !this$showType.equals(other$showType)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        final Object this$applyJob = this.getApplyJob();
        final Object other$applyJob = other.getApplyJob();
        if (this$applyJob == null ? other$applyJob != null : !this$applyJob.equals(other$applyJob)) return false;
        final Object this$committees = this.getCommittees();
        final Object other$committees = other.getCommittees();
        if (this$committees == null ? other$committees != null : !this$committees.equals(other$committees)) return false;
        final Object this$memberRegionCode = this.getMemberRegionCode();
        final Object other$memberRegionCode = other.getMemberRegionCode();
        if (this$memberRegionCode == null ? other$memberRegionCode != null : !this$memberRegionCode.equals(other$memberRegionCode)) return false;
        final Object this$memberNo = this.getMemberNo();
        final Object other$memberNo = other.getMemberNo();
        if (this$memberNo == null ? other$memberNo != null : !this$memberNo.equals(other$memberNo)) return false;
        final Object this$joinTime = this.getJoinTime();
        final Object other$joinTime = other.getJoinTime();
        if (this$joinTime == null ? other$joinTime != null : !this$joinTime.equals(other$joinTime)) return false;
        final Object this$expireTime = this.getExpireTime();
        final Object other$expireTime = other.getExpireTime();
        if (this$expireTime == null ? other$expireTime != null : !this$expireTime.equals(other$expireTime)) return false;
        final Object this$referenceName = this.getReferenceName();
        final Object other$referenceName = other.getReferenceName();
        if (this$referenceName == null ? other$referenceName != null : !this$referenceName.equals(other$referenceName)) return false;
        final Object this$referenceMobile = this.getReferenceMobile();
        final Object other$referenceMobile = other.getReferenceMobile();
        if (this$referenceMobile == null ? other$referenceMobile != null : !this$referenceMobile.equals(other$referenceMobile)) return false;
        final Object this$applyScanResource = this.getApplyScanResource();
        final Object other$applyScanResource = other.getApplyScanResource();
        if (this$applyScanResource == null ? other$applyScanResource != null : !this$applyScanResource.equals(other$applyScanResource)) return false;
        final Object this$attachment = this.getAttachment();
        final Object other$attachment = other.getAttachment();
        if (this$attachment == null ? other$attachment != null : !this$attachment.equals(other$attachment)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$memberIntroduction = this.getMemberIntroduction();
        final Object other$memberIntroduction = other.getMemberIntroduction();
        if (this$memberIntroduction == null ? other$memberIntroduction != null : !this$memberIntroduction.equals(other$memberIntroduction)) return false;
        final Object this$payedTo = this.getPayedTo();
        final Object other$payedTo = other.getPayedTo();
        if (this$payedTo == null ? other$payedTo != null : !this$payedTo.equals(other$payedTo)) return false;
        final Object this$formAnswers = this.getFormAnswers();
        final Object other$formAnswers = other.getFormAnswers();
        if (this$formAnswers == null ? other$formAnswers != null : !this$formAnswers.equals(other$formAnswers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberFormDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $mcId = this.getMcId();
        result = result * PRIME + ($mcId == null ? 43 : $mcId.hashCode());
        final Object $showType = this.getShowType();
        result = result * PRIME + ($showType == null ? 43 : $showType.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        final Object $applyJob = this.getApplyJob();
        result = result * PRIME + ($applyJob == null ? 43 : $applyJob.hashCode());
        final Object $committees = this.getCommittees();
        result = result * PRIME + ($committees == null ? 43 : $committees.hashCode());
        final Object $memberRegionCode = this.getMemberRegionCode();
        result = result * PRIME + ($memberRegionCode == null ? 43 : $memberRegionCode.hashCode());
        final Object $memberNo = this.getMemberNo();
        result = result * PRIME + ($memberNo == null ? 43 : $memberNo.hashCode());
        final Object $joinTime = this.getJoinTime();
        result = result * PRIME + ($joinTime == null ? 43 : $joinTime.hashCode());
        final Object $expireTime = this.getExpireTime();
        result = result * PRIME + ($expireTime == null ? 43 : $expireTime.hashCode());
        final Object $referenceName = this.getReferenceName();
        result = result * PRIME + ($referenceName == null ? 43 : $referenceName.hashCode());
        final Object $referenceMobile = this.getReferenceMobile();
        result = result * PRIME + ($referenceMobile == null ? 43 : $referenceMobile.hashCode());
        final Object $applyScanResource = this.getApplyScanResource();
        result = result * PRIME + ($applyScanResource == null ? 43 : $applyScanResource.hashCode());
        final Object $attachment = this.getAttachment();
        result = result * PRIME + ($attachment == null ? 43 : $attachment.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $memberIntroduction = this.getMemberIntroduction();
        result = result * PRIME + ($memberIntroduction == null ? 43 : $memberIntroduction.hashCode());
        final Object $payedTo = this.getPayedTo();
        result = result * PRIME + ($payedTo == null ? 43 : $payedTo.hashCode());
        final Object $formAnswers = this.getFormAnswers();
        result = result * PRIME + ($formAnswers == null ? 43 : $formAnswers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberFormDto(memberId=" + this.getMemberId() + ", memberType=" + this.getMemberType() + ", mcId=" + this.getMcId() + ", showType=" + this.getShowType() + ", branchId=" + this.getBranchId() + ", jobId=" + this.getJobId() + ", applyJob=" + this.getApplyJob() + ", committees=" + this.getCommittees() + ", memberRegionCode=" + this.getMemberRegionCode() + ", shId=" + this.getShId() + ", memberNo=" + this.getMemberNo() + ", joinTime=" + this.getJoinTime() + ", expireTime=" + this.getExpireTime() + ", referenceName=" + this.getReferenceName() + ", referenceMobile=" + this.getReferenceMobile() + ", applyScanResource=" + this.getApplyScanResource() + ", attachment=" + this.getAttachment() + ", note=" + this.getNote() + ", memberIntroduction=" + this.getMemberIntroduction() + ", payedTo=" + this.getPayedTo() + ", userId=" + this.getUserId() + ", formAnswers=" + this.getFormAnswers() + ")";
    }
}
