package com.shy.db.vo;

import java.util.List;

/**
 * 新建/编辑发文时的初始化数据（接口 3）。
 */
public class DocumentInitVo {
    /**
     * 本协会全部可用模板（多条时不预选，由用户自己选）
     */
    private List<DocumentTemplateVo> templates;
    /**
     * 默认选中的模板ID：**仅当恰好 1 条模板时**有值。
     * 多条时给 null —— 多个模板的版式/号段不同，系统无法替用户决定。
     */
    private Long defaultTemplateId;
    /**
     * 建议文号：按所选模板的 no_prefix 分号段算出；模板为空或多条且未指定模板时为 null
     */
    private String suggestDocNo;
    /**
     * 首页卡片带过来的申请入口是否可用（false 时前端提示去「申请中心」配入口）
     */
    private Boolean applyTemplateUsable;

    public DocumentInitVo() {
    }

    /**
     * 本协会全部可用模板（多条时不预选，由用户自己选）
     */
    public List<DocumentTemplateVo> getTemplates() {
        return this.templates;
    }

    /**
     * 默认选中的模板ID：**仅当恰好 1 条模板时**有值。
     * 多条时给 null —— 多个模板的版式/号段不同，系统无法替用户决定。
     */
    public Long getDefaultTemplateId() {
        return this.defaultTemplateId;
    }

    /**
     * 建议文号：按所选模板的 no_prefix 分号段算出；模板为空或多条且未指定模板时为 null
     */
    public String getSuggestDocNo() {
        return this.suggestDocNo;
    }

    /**
     * 首页卡片带过来的申请入口是否可用（false 时前端提示去「申请中心」配入口）
     */
    public Boolean getApplyTemplateUsable() {
        return this.applyTemplateUsable;
    }

    /**
     * 本协会全部可用模板（多条时不预选，由用户自己选）
     */
    public void setTemplates(final List<DocumentTemplateVo> templates) {
        this.templates = templates;
    }

    /**
     * 默认选中的模板ID：**仅当恰好 1 条模板时**有值。
     * 多条时给 null —— 多个模板的版式/号段不同，系统无法替用户决定。
     */
    public void setDefaultTemplateId(final Long defaultTemplateId) {
        this.defaultTemplateId = defaultTemplateId;
    }

    /**
     * 建议文号：按所选模板的 no_prefix 分号段算出；模板为空或多条且未指定模板时为 null
     */
    public void setSuggestDocNo(final String suggestDocNo) {
        this.suggestDocNo = suggestDocNo;
    }

    /**
     * 首页卡片带过来的申请入口是否可用（false 时前端提示去「申请中心」配入口）
     */
    public void setApplyTemplateUsable(final Boolean applyTemplateUsable) {
        this.applyTemplateUsable = applyTemplateUsable;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DocumentInitVo)) return false;
        final DocumentInitVo other = (DocumentInitVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$defaultTemplateId = this.getDefaultTemplateId();
        final Object other$defaultTemplateId = other.getDefaultTemplateId();
        if (this$defaultTemplateId == null ? other$defaultTemplateId != null : !this$defaultTemplateId.equals(other$defaultTemplateId)) return false;
        final Object this$applyTemplateUsable = this.getApplyTemplateUsable();
        final Object other$applyTemplateUsable = other.getApplyTemplateUsable();
        if (this$applyTemplateUsable == null ? other$applyTemplateUsable != null : !this$applyTemplateUsable.equals(other$applyTemplateUsable)) return false;
        final Object this$templates = this.getTemplates();
        final Object other$templates = other.getTemplates();
        if (this$templates == null ? other$templates != null : !this$templates.equals(other$templates)) return false;
        final Object this$suggestDocNo = this.getSuggestDocNo();
        final Object other$suggestDocNo = other.getSuggestDocNo();
        if (this$suggestDocNo == null ? other$suggestDocNo != null : !this$suggestDocNo.equals(other$suggestDocNo)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DocumentInitVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $defaultTemplateId = this.getDefaultTemplateId();
        result = result * PRIME + ($defaultTemplateId == null ? 43 : $defaultTemplateId.hashCode());
        final Object $applyTemplateUsable = this.getApplyTemplateUsable();
        result = result * PRIME + ($applyTemplateUsable == null ? 43 : $applyTemplateUsable.hashCode());
        final Object $templates = this.getTemplates();
        result = result * PRIME + ($templates == null ? 43 : $templates.hashCode());
        final Object $suggestDocNo = this.getSuggestDocNo();
        result = result * PRIME + ($suggestDocNo == null ? 43 : $suggestDocNo.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DocumentInitVo(templates=" + this.getTemplates() + ", defaultTemplateId=" + this.getDefaultTemplateId() + ", suggestDocNo=" + this.getSuggestDocNo() + ", applyTemplateUsable=" + this.getApplyTemplateUsable() + ")";
    }
}
