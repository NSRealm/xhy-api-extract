package com.shy.db.vo;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * AI 智能体会员变更配置视图。
 * <p>
 * 单位名称变更、更换单位联络人共用 {@code xhy_global_process_config.member_change_apply} 流程模板；
 * 模板未配置时小程序提交会直接报“秘书处未设置会员变更申请流程”。
 * <p>
 * 联系人另有 {@code xhy_global_config.contact_editable} 开关：允许时会员可在「联系人信息」页直接增删改，
 * 不需要走审批；智能体要按上述配置选择目标页。
 * <p>
 * {@code hasCompany} 表示当前用户是否有可进入「单位基本信息」的单位：单位会员（代表人/联络人）
 * 或 {@code xhy_company.admin_id} 指向本人（含非会员单位）。没有关联单位时不能发单位基本信息卡。
 */
public class MemberChangeApplyConfigAgentVo {
    @Schema(description = "是否已配置单位变更申请流程模板；false 时不要给用户发变更单位名称/更换联络人审批卡")
    private Boolean memberChangeApplyEnabled;
    @Schema(description = "是否允许会员直接添加/编辑/删除联系人；true 时引导到「联系人信息」页，不走审批")
    private Boolean contactEditable;
    @Schema(description = "当前用户是否有可维护的单位（单位会员或单位管理员）；false 时不要发单位基本信息卡")
    private Boolean hasCompany;

    public MemberChangeApplyConfigAgentVo() {
    }

    public Boolean getMemberChangeApplyEnabled() {
        return this.memberChangeApplyEnabled;
    }

    public Boolean getContactEditable() {
        return this.contactEditable;
    }

    public Boolean getHasCompany() {
        return this.hasCompany;
    }

    public void setMemberChangeApplyEnabled(final Boolean memberChangeApplyEnabled) {
        this.memberChangeApplyEnabled = memberChangeApplyEnabled;
    }

    public void setContactEditable(final Boolean contactEditable) {
        this.contactEditable = contactEditable;
    }

    public void setHasCompany(final Boolean hasCompany) {
        this.hasCompany = hasCompany;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberChangeApplyConfigAgentVo)) return false;
        final MemberChangeApplyConfigAgentVo other = (MemberChangeApplyConfigAgentVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberChangeApplyEnabled = this.getMemberChangeApplyEnabled();
        final Object other$memberChangeApplyEnabled = other.getMemberChangeApplyEnabled();
        if (this$memberChangeApplyEnabled == null ? other$memberChangeApplyEnabled != null : !this$memberChangeApplyEnabled.equals(other$memberChangeApplyEnabled)) return false;
        final Object this$contactEditable = this.getContactEditable();
        final Object other$contactEditable = other.getContactEditable();
        if (this$contactEditable == null ? other$contactEditable != null : !this$contactEditable.equals(other$contactEditable)) return false;
        final Object this$hasCompany = this.getHasCompany();
        final Object other$hasCompany = other.getHasCompany();
        if (this$hasCompany == null ? other$hasCompany != null : !this$hasCompany.equals(other$hasCompany)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberChangeApplyConfigAgentVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberChangeApplyEnabled = this.getMemberChangeApplyEnabled();
        result = result * PRIME + ($memberChangeApplyEnabled == null ? 43 : $memberChangeApplyEnabled.hashCode());
        final Object $contactEditable = this.getContactEditable();
        result = result * PRIME + ($contactEditable == null ? 43 : $contactEditable.hashCode());
        final Object $hasCompany = this.getHasCompany();
        result = result * PRIME + ($hasCompany == null ? 43 : $hasCompany.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberChangeApplyConfigAgentVo(memberChangeApplyEnabled=" + this.getMemberChangeApplyEnabled() + ", contactEditable=" + this.getContactEditable() + ", hasCompany=" + this.getHasCompany() + ")";
    }
}
