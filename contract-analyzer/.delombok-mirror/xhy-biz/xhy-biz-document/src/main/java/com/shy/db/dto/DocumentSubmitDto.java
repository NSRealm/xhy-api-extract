package com.shy.db.dto;

/**
 * 提交发文入参（接口 5）。首次提交与「驳回重填后重提」都走本 DTO，服务端按 processId 分两支。
 */
public class DocumentSubmitDto {
    private Long id;
    /**
     * 公文模板ID（提交时必填，首次提交可换模板，驳回重提不可换）
     */
    private Long templateId;
    /**
     * 申请入口ID（xhy_apply_template.id）：首页「我的申请」卡片点进来时带上，只在页面 query/内存里传递、不落库。
     * 为空时服务端按 process_type=16 反查兜底（0 条 / 多条分别报错，不猜）。
     */
    private Long applyTemplateId;

    public DocumentSubmitDto() {
    }

    public Long getId() {
        return this.id;
    }

    /**
     * 公文模板ID（提交时必填，首次提交可换模板，驳回重提不可换）
     */
    public Long getTemplateId() {
        return this.templateId;
    }

    /**
     * 申请入口ID（xhy_apply_template.id）：首页「我的申请」卡片点进来时带上，只在页面 query/内存里传递、不落库。
     * 为空时服务端按 process_type=16 反查兜底（0 条 / 多条分别报错，不猜）。
     */
    public Long getApplyTemplateId() {
        return this.applyTemplateId;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 公文模板ID（提交时必填，首次提交可换模板，驳回重提不可换）
     */
    public void setTemplateId(final Long templateId) {
        this.templateId = templateId;
    }

    /**
     * 申请入口ID（xhy_apply_template.id）：首页「我的申请」卡片点进来时带上，只在页面 query/内存里传递、不落库。
     * 为空时服务端按 process_type=16 反查兜底（0 条 / 多条分别报错，不猜）。
     */
    public void setApplyTemplateId(final Long applyTemplateId) {
        this.applyTemplateId = applyTemplateId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DocumentSubmitDto)) return false;
        final DocumentSubmitDto other = (DocumentSubmitDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$templateId = this.getTemplateId();
        final Object other$templateId = other.getTemplateId();
        if (this$templateId == null ? other$templateId != null : !this$templateId.equals(other$templateId)) return false;
        final Object this$applyTemplateId = this.getApplyTemplateId();
        final Object other$applyTemplateId = other.getApplyTemplateId();
        if (this$applyTemplateId == null ? other$applyTemplateId != null : !this$applyTemplateId.equals(other$applyTemplateId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DocumentSubmitDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $templateId = this.getTemplateId();
        result = result * PRIME + ($templateId == null ? 43 : $templateId.hashCode());
        final Object $applyTemplateId = this.getApplyTemplateId();
        result = result * PRIME + ($applyTemplateId == null ? 43 : $applyTemplateId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DocumentSubmitDto(id=" + this.getId() + ", templateId=" + this.getTemplateId() + ", applyTemplateId=" + this.getApplyTemplateId() + ")";
    }
}
