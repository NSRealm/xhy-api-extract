package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * 退会申请记录。
 */
@Table(name = "`xhy_member_depart_apply`")
public class XhyMemberDepartApply implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`member_id`")
    private Long memberId;
    @Column(name = "`apply_user_id`")
    private Long applyUserId;
    @Column(name = "`apply_template_id`")
    private Long applyTemplateId;
    /**
     * 当次退会申请使用的表单 id，历史数据为空。
     */
    @Column(name = "`form_id`")
    private Long formId;
    @Column(name = "`depart_time`")
    private Date departTime;
    @Column(name = "`note`")
    private String note;
    /**
     * 英文逗号拼接的附件 URL，最多 10 个。
     */
    @Column(name = "`attachments`")
    private String attachments;
    /**
     * 审核状态：0 待审核 1 审核通过 -1 驳回 -2 用户主动取消。
     */
    @Column(name = "`audit_status`")
    private Integer auditStatus;
    @Column(name = "`audit_remark`")
    private String auditRemark;
    @Column(name = "`process_id`")
    private Long processId;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    private static final long serialVersionUID = 1L;

    public XhyMemberDepartApply() {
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

    /**
     * 当次退会申请使用的表单 id，历史数据为空。
     */
    public Long getFormId() {
        return this.formId;
    }

    public Date getDepartTime() {
        return this.departTime;
    }

    public String getNote() {
        return this.note;
    }

    /**
     * 英文逗号拼接的附件 URL，最多 10 个。
     */
    public String getAttachments() {
        return this.attachments;
    }

    /**
     * 审核状态：0 待审核 1 审核通过 -1 驳回 -2 用户主动取消。
     */
    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    public String getAuditRemark() {
        return this.auditRemark;
    }

    public Long getProcessId() {
        return this.processId;
    }

    public Boolean getDeleted() {
        return this.deleted;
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

    /**
     * 当次退会申请使用的表单 id，历史数据为空。
     */
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setDepartTime(final Date departTime) {
        this.departTime = departTime;
    }

    public void setNote(final String note) {
        this.note = note;
    }

    /**
     * 英文逗号拼接的附件 URL，最多 10 个。
     */
    public void setAttachments(final String attachments) {
        this.attachments = attachments;
    }

    /**
     * 审核状态：0 待审核 1 审核通过 -1 驳回 -2 用户主动取消。
     */
    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public void setAuditRemark(final String auditRemark) {
        this.auditRemark = auditRemark;
    }

    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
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
        if (!(o instanceof XhyMemberDepartApply)) return false;
        final XhyMemberDepartApply other = (XhyMemberDepartApply) o;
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
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$departTime = this.getDepartTime();
        final Object other$departTime = other.getDepartTime();
        if (this$departTime == null ? other$departTime != null : !this$departTime.equals(other$departTime)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$attachments = this.getAttachments();
        final Object other$attachments = other.getAttachments();
        if (this$attachments == null ? other$attachments != null : !this$attachments.equals(other$attachments)) return false;
        final Object this$auditRemark = this.getAuditRemark();
        final Object other$auditRemark = other.getAuditRemark();
        if (this$auditRemark == null ? other$auditRemark != null : !this$auditRemark.equals(other$auditRemark)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyMemberDepartApply;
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
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $departTime = this.getDepartTime();
        result = result * PRIME + ($departTime == null ? 43 : $departTime.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $attachments = this.getAttachments();
        result = result * PRIME + ($attachments == null ? 43 : $attachments.hashCode());
        final Object $auditRemark = this.getAuditRemark();
        result = result * PRIME + ($auditRemark == null ? 43 : $auditRemark.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyMemberDepartApply(id=" + this.getId() + ", shId=" + this.getShId() + ", memberId=" + this.getMemberId() + ", applyUserId=" + this.getApplyUserId() + ", applyTemplateId=" + this.getApplyTemplateId() + ", formId=" + this.getFormId() + ", departTime=" + this.getDepartTime() + ", note=" + this.getNote() + ", attachments=" + this.getAttachments() + ", auditStatus=" + this.getAuditStatus() + ", auditRemark=" + this.getAuditRemark() + ", processId=" + this.getProcessId() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
