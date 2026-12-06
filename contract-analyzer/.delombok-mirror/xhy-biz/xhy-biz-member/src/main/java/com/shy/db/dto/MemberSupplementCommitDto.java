package com.shy.db.dto;

import com.shy.common.bo.FormFieldBo;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 会员信息补录提交参数
 */
public class MemberSupplementCommitDto {
    @NotNull(message = "shId不能为空")
    private Integer shId;
    private Long memberId;
    /**
     * 与 {@link com.shy.db.entity.XhyGlobalFormConfig#getCompanyMemberForm()} 一致，用于落库与校验
     */
    @NotNull(message = "applyFormId不能为空")
    private Long applyFormId;
    @NotEmpty(message = "formAnswers不能为空")
    private List<FormFieldBo> formAnswers;
    /**
     * 申请表扫描件（非必填，多文件逗号分隔）。下载申请表时可不传。
     */
    private String applyScanResource;

    public MemberSupplementCommitDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    /**
     * 与 {@link com.shy.db.entity.XhyGlobalFormConfig#getCompanyMemberForm()} 一致，用于落库与校验
     */
    public Long getApplyFormId() {
        return this.applyFormId;
    }

    public List<FormFieldBo> getFormAnswers() {
        return this.formAnswers;
    }

    /**
     * 申请表扫描件（非必填，多文件逗号分隔）。下载申请表时可不传。
     */
    public String getApplyScanResource() {
        return this.applyScanResource;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    /**
     * 与 {@link com.shy.db.entity.XhyGlobalFormConfig#getCompanyMemberForm()} 一致，用于落库与校验
     */
    public void setApplyFormId(final Long applyFormId) {
        this.applyFormId = applyFormId;
    }

    public void setFormAnswers(final List<FormFieldBo> formAnswers) {
        this.formAnswers = formAnswers;
    }

    /**
     * 申请表扫描件（非必填，多文件逗号分隔）。下载申请表时可不传。
     */
    public void setApplyScanResource(final String applyScanResource) {
        this.applyScanResource = applyScanResource;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberSupplementCommitDto)) return false;
        final MemberSupplementCommitDto other = (MemberSupplementCommitDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$applyFormId = this.getApplyFormId();
        final Object other$applyFormId = other.getApplyFormId();
        if (this$applyFormId == null ? other$applyFormId != null : !this$applyFormId.equals(other$applyFormId)) return false;
        final Object this$formAnswers = this.getFormAnswers();
        final Object other$formAnswers = other.getFormAnswers();
        if (this$formAnswers == null ? other$formAnswers != null : !this$formAnswers.equals(other$formAnswers)) return false;
        final Object this$applyScanResource = this.getApplyScanResource();
        final Object other$applyScanResource = other.getApplyScanResource();
        if (this$applyScanResource == null ? other$applyScanResource != null : !this$applyScanResource.equals(other$applyScanResource)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberSupplementCommitDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $applyFormId = this.getApplyFormId();
        result = result * PRIME + ($applyFormId == null ? 43 : $applyFormId.hashCode());
        final Object $formAnswers = this.getFormAnswers();
        result = result * PRIME + ($formAnswers == null ? 43 : $formAnswers.hashCode());
        final Object $applyScanResource = this.getApplyScanResource();
        result = result * PRIME + ($applyScanResource == null ? 43 : $applyScanResource.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberSupplementCommitDto(shId=" + this.getShId() + ", memberId=" + this.getMemberId() + ", applyFormId=" + this.getApplyFormId() + ", formAnswers=" + this.getFormAnswers() + ", applyScanResource=" + this.getApplyScanResource() + ")";
    }
}
