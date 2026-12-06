package com.shy.db.dto;

import com.shy.common.bo.FormPageBo;
import java.util.List;

/**
 * 单位会员信息补录：仅使用全局配置中的单位会员表单（{@code company_member_form}），多页通过 flag 区分。
 */
public class CompanySupplementApplyFieldsDto {
    private Long memberApplyTypeId;
    private Long formId;
    private List<FormPageBo> pages;

    public CompanySupplementApplyFieldsDto() {
    }

    public Long getMemberApplyTypeId() {
        return this.memberApplyTypeId;
    }

    public Long getFormId() {
        return this.formId;
    }

    public List<FormPageBo> getPages() {
        return this.pages;
    }

    public void setMemberApplyTypeId(final Long memberApplyTypeId) {
        this.memberApplyTypeId = memberApplyTypeId;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setPages(final List<FormPageBo> pages) {
        this.pages = pages;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CompanySupplementApplyFieldsDto)) return false;
        final CompanySupplementApplyFieldsDto other = (CompanySupplementApplyFieldsDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberApplyTypeId = this.getMemberApplyTypeId();
        final Object other$memberApplyTypeId = other.getMemberApplyTypeId();
        if (this$memberApplyTypeId == null ? other$memberApplyTypeId != null : !this$memberApplyTypeId.equals(other$memberApplyTypeId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$pages = this.getPages();
        final Object other$pages = other.getPages();
        if (this$pages == null ? other$pages != null : !this$pages.equals(other$pages)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CompanySupplementApplyFieldsDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberApplyTypeId = this.getMemberApplyTypeId();
        result = result * PRIME + ($memberApplyTypeId == null ? 43 : $memberApplyTypeId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $pages = this.getPages();
        result = result * PRIME + ($pages == null ? 43 : $pages.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CompanySupplementApplyFieldsDto(memberApplyTypeId=" + this.getMemberApplyTypeId() + ", formId=" + this.getFormId() + ", pages=" + this.getPages() + ")";
    }
}
