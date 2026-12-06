package com.shy.db.vo;

import com.shy.common.bo.FormPageBo;
import com.shy.common.process.ProcessUserBo;
import java.util.Date;
import java.util.List;

/**
 * 退会申请展示对象。
 */
public class MemberDepartApplyVo {
    private Integer id;
    private Integer shId;
    private Long memberId;
    private Long applyUserId;
    private Long applyTemplateId;
    private Long formId;
    private Integer memberType;
    private Boolean hasDocTemplate;
    private List<FormPageBo> formPages;
    private Date departTime;
    private String note;
    private String attachments;
    private List<String> attachmentList;
    private Integer auditStatus;
    private String auditRemark;
    private Long processId;
    private ProcessUserBo processUserBo;
    private String applyUserName;
    private String applyMobile;
    private String memberName;
    private Date createTime;
    private Date updateTime;

    public MemberDepartApplyVo() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getApplyUserId() {
        return this.applyUserId;
    }

    public Long getApplyTemplateId() {
        return this.applyTemplateId;
    }

    public Long getFormId() {
        return this.formId;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public Boolean getHasDocTemplate() {
        return this.hasDocTemplate;
    }

    public List<FormPageBo> getFormPages() {
        return this.formPages;
    }

    public Date getDepartTime() {
        return this.departTime;
    }

    public String getNote() {
        return this.note;
    }

    public String getAttachments() {
        return this.attachments;
    }

    public List<String> getAttachmentList() {
        return this.attachmentList;
    }

    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    public String getAuditRemark() {
        return this.auditRemark;
    }

    public Long getProcessId() {
        return this.processId;
    }

    public ProcessUserBo getProcessUserBo() {
        return this.processUserBo;
    }

    public String getApplyUserName() {
        return this.applyUserName;
    }

    public String getApplyMobile() {
        return this.applyMobile;
    }

    public String getMemberName() {
        return this.memberName;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setApplyUserId(final Long applyUserId) {
        this.applyUserId = applyUserId;
    }

    public void setApplyTemplateId(final Long applyTemplateId) {
        this.applyTemplateId = applyTemplateId;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setHasDocTemplate(final Boolean hasDocTemplate) {
        this.hasDocTemplate = hasDocTemplate;
    }

    public void setFormPages(final List<FormPageBo> formPages) {
        this.formPages = formPages;
    }

    public void setDepartTime(final Date departTime) {
        this.departTime = departTime;
    }

    public void setNote(final String note) {
        this.note = note;
    }

    public void setAttachments(final String attachments) {
        this.attachments = attachments;
    }

    public void setAttachmentList(final List<String> attachmentList) {
        this.attachmentList = attachmentList;
    }

    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public void setAuditRemark(final String auditRemark) {
        this.auditRemark = auditRemark;
    }

    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    public void setProcessUserBo(final ProcessUserBo processUserBo) {
        this.processUserBo = processUserBo;
    }

    public void setApplyUserName(final String applyUserName) {
        this.applyUserName = applyUserName;
    }

    public void setApplyMobile(final String applyMobile) {
        this.applyMobile = applyMobile;
    }

    public void setMemberName(final String memberName) {
        this.memberName = memberName;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberDepartApplyVo)) return false;
        final MemberDepartApplyVo other = (MemberDepartApplyVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$applyUserId = this.getApplyUserId();
        final Object other$applyUserId = other.getApplyUserId();
        if (this$applyUserId == null ? other$applyUserId != null : !this$applyUserId.equals(other$applyUserId)) return false;
        final Object this$applyTemplateId = this.getApplyTemplateId();
        final Object other$applyTemplateId = other.getApplyTemplateId();
        if (this$applyTemplateId == null ? other$applyTemplateId != null : !this$applyTemplateId.equals(other$applyTemplateId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$hasDocTemplate = this.getHasDocTemplate();
        final Object other$hasDocTemplate = other.getHasDocTemplate();
        if (this$hasDocTemplate == null ? other$hasDocTemplate != null : !this$hasDocTemplate.equals(other$hasDocTemplate)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$formPages = this.getFormPages();
        final Object other$formPages = other.getFormPages();
        if (this$formPages == null ? other$formPages != null : !this$formPages.equals(other$formPages)) return false;
        final Object this$departTime = this.getDepartTime();
        final Object other$departTime = other.getDepartTime();
        if (this$departTime == null ? other$departTime != null : !this$departTime.equals(other$departTime)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$attachments = this.getAttachments();
        final Object other$attachments = other.getAttachments();
        if (this$attachments == null ? other$attachments != null : !this$attachments.equals(other$attachments)) return false;
        final Object this$attachmentList = this.getAttachmentList();
        final Object other$attachmentList = other.getAttachmentList();
        if (this$attachmentList == null ? other$attachmentList != null : !this$attachmentList.equals(other$attachmentList)) return false;
        final Object this$auditRemark = this.getAuditRemark();
        final Object other$auditRemark = other.getAuditRemark();
        if (this$auditRemark == null ? other$auditRemark != null : !this$auditRemark.equals(other$auditRemark)) return false;
        final Object this$processUserBo = this.getProcessUserBo();
        final Object other$processUserBo = other.getProcessUserBo();
        if (this$processUserBo == null ? other$processUserBo != null : !this$processUserBo.equals(other$processUserBo)) return false;
        final Object this$applyUserName = this.getApplyUserName();
        final Object other$applyUserName = other.getApplyUserName();
        if (this$applyUserName == null ? other$applyUserName != null : !this$applyUserName.equals(other$applyUserName)) return false;
        final Object this$applyMobile = this.getApplyMobile();
        final Object other$applyMobile = other.getApplyMobile();
        if (this$applyMobile == null ? other$applyMobile != null : !this$applyMobile.equals(other$applyMobile)) return false;
        final Object this$memberName = this.getMemberName();
        final Object other$memberName = other.getMemberName();
        if (this$memberName == null ? other$memberName != null : !this$memberName.equals(other$memberName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberDepartApplyVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $applyUserId = this.getApplyUserId();
        result = result * PRIME + ($applyUserId == null ? 43 : $applyUserId.hashCode());
        final Object $applyTemplateId = this.getApplyTemplateId();
        result = result * PRIME + ($applyTemplateId == null ? 43 : $applyTemplateId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $hasDocTemplate = this.getHasDocTemplate();
        result = result * PRIME + ($hasDocTemplate == null ? 43 : $hasDocTemplate.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $formPages = this.getFormPages();
        result = result * PRIME + ($formPages == null ? 43 : $formPages.hashCode());
        final Object $departTime = this.getDepartTime();
        result = result * PRIME + ($departTime == null ? 43 : $departTime.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $attachments = this.getAttachments();
        result = result * PRIME + ($attachments == null ? 43 : $attachments.hashCode());
        final Object $attachmentList = this.getAttachmentList();
        result = result * PRIME + ($attachmentList == null ? 43 : $attachmentList.hashCode());
        final Object $auditRemark = this.getAuditRemark();
        result = result * PRIME + ($auditRemark == null ? 43 : $auditRemark.hashCode());
        final Object $processUserBo = this.getProcessUserBo();
        result = result * PRIME + ($processUserBo == null ? 43 : $processUserBo.hashCode());
        final Object $applyUserName = this.getApplyUserName();
        result = result * PRIME + ($applyUserName == null ? 43 : $applyUserName.hashCode());
        final Object $applyMobile = this.getApplyMobile();
        result = result * PRIME + ($applyMobile == null ? 43 : $applyMobile.hashCode());
        final Object $memberName = this.getMemberName();
        result = result * PRIME + ($memberName == null ? 43 : $memberName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberDepartApplyVo(id=" + this.getId() + ", shId=" + this.getShId() + ", memberId=" + this.getMemberId() + ", applyUserId=" + this.getApplyUserId() + ", applyTemplateId=" + this.getApplyTemplateId() + ", formId=" + this.getFormId() + ", memberType=" + this.getMemberType() + ", hasDocTemplate=" + this.getHasDocTemplate() + ", formPages=" + this.getFormPages() + ", departTime=" + this.getDepartTime() + ", note=" + this.getNote() + ", attachments=" + this.getAttachments() + ", attachmentList=" + this.getAttachmentList() + ", auditStatus=" + this.getAuditStatus() + ", auditRemark=" + this.getAuditRemark() + ", processId=" + this.getProcessId() + ", processUserBo=" + this.getProcessUserBo() + ", applyUserName=" + this.getApplyUserName() + ", applyMobile=" + this.getApplyMobile() + ", memberName=" + this.getMemberName() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
