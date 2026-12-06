package com.shy.db.dto;

import com.shy.common.bo.FormFieldBo;
import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Date;
import java.util.List;

/**
 * 退会申请提交参数。
 */
public class MemberDepartApplySubmitDto {
    @Schema(description = "退回重填时的原申请id")
    private Integer applyId;
    @NotNull(message = "协会id不能为空")
    @Schema(description = "协会id")
    private Integer shId;
    @NotNull(message = "会员id不能为空")
    @Schema(description = "会员id")
    private Long memberId;
    @Schema(description = "申请中心模板id")
    private Long applyTemplateId;
    @Schema(description = "退会时间，不传默认审批通过时当前时间")
    private Date departTime;
    @Schema(description = "退会原因")
    private String note;
    @Size(max = 10, message = "附件最多上传10个")
    @Schema(description = "附件 URL 列表，最多10个")
    private List<String> attachments;
    @Schema(description = "可配置表单答案，配置了退会表单后必传")
    private List<FormFieldBo> formAnswers;

    public MemberDepartApplySubmitDto() {
    }

    public Integer getApplyId() {
        return this.applyId;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getApplyTemplateId() {
        return this.applyTemplateId;
    }

    public Date getDepartTime() {
        return this.departTime;
    }

    public String getNote() {
        return this.note;
    }

    public List<String> getAttachments() {
        return this.attachments;
    }

    public List<FormFieldBo> getFormAnswers() {
        return this.formAnswers;
    }

    public void setApplyId(final Integer applyId) {
        this.applyId = applyId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setApplyTemplateId(final Long applyTemplateId) {
        this.applyTemplateId = applyTemplateId;
    }

    public void setDepartTime(final Date departTime) {
        this.departTime = departTime;
    }

    public void setNote(final String note) {
        this.note = note;
    }

    public void setAttachments(final List<String> attachments) {
        this.attachments = attachments;
    }

    public void setFormAnswers(final List<FormFieldBo> formAnswers) {
        this.formAnswers = formAnswers;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberDepartApplySubmitDto)) return false;
        final MemberDepartApplySubmitDto other = (MemberDepartApplySubmitDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$applyId = this.getApplyId();
        final Object other$applyId = other.getApplyId();
        if (this$applyId == null ? other$applyId != null : !this$applyId.equals(other$applyId)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$applyTemplateId = this.getApplyTemplateId();
        final Object other$applyTemplateId = other.getApplyTemplateId();
        if (this$applyTemplateId == null ? other$applyTemplateId != null : !this$applyTemplateId.equals(other$applyTemplateId)) return false;
        final Object this$departTime = this.getDepartTime();
        final Object other$departTime = other.getDepartTime();
        if (this$departTime == null ? other$departTime != null : !this$departTime.equals(other$departTime)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$attachments = this.getAttachments();
        final Object other$attachments = other.getAttachments();
        if (this$attachments == null ? other$attachments != null : !this$attachments.equals(other$attachments)) return false;
        final Object this$formAnswers = this.getFormAnswers();
        final Object other$formAnswers = other.getFormAnswers();
        if (this$formAnswers == null ? other$formAnswers != null : !this$formAnswers.equals(other$formAnswers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberDepartApplySubmitDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $applyId = this.getApplyId();
        result = result * PRIME + ($applyId == null ? 43 : $applyId.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $applyTemplateId = this.getApplyTemplateId();
        result = result * PRIME + ($applyTemplateId == null ? 43 : $applyTemplateId.hashCode());
        final Object $departTime = this.getDepartTime();
        result = result * PRIME + ($departTime == null ? 43 : $departTime.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $attachments = this.getAttachments();
        result = result * PRIME + ($attachments == null ? 43 : $attachments.hashCode());
        final Object $formAnswers = this.getFormAnswers();
        result = result * PRIME + ($formAnswers == null ? 43 : $formAnswers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberDepartApplySubmitDto(applyId=" + this.getApplyId() + ", shId=" + this.getShId() + ", memberId=" + this.getMemberId() + ", applyTemplateId=" + this.getApplyTemplateId() + ", departTime=" + this.getDepartTime() + ", note=" + this.getNote() + ", attachments=" + this.getAttachments() + ", formAnswers=" + this.getFormAnswers() + ")";
    }
}
