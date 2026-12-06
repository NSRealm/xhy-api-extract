package com.declare.entity.vo;

/**
 * 当前节点审核页面可使用的表单能力。
 */
public class NodeFormContextVo {
    private boolean enabled;
    private boolean hasTemplate;
    private Long formId;

    public NodeFormContextVo() {
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public boolean isHasTemplate() {
        return this.hasTemplate;
    }

    public Long getFormId() {
        return this.formId;
    }

    public void setEnabled(final boolean enabled) {
        this.enabled = enabled;
    }

    public void setHasTemplate(final boolean hasTemplate) {
        this.hasTemplate = hasTemplate;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof NodeFormContextVo)) return false;
        final NodeFormContextVo other = (NodeFormContextVo) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.isEnabled() != other.isEnabled()) return false;
        if (this.isHasTemplate() != other.isHasTemplate()) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof NodeFormContextVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + (this.isEnabled() ? 79 : 97);
        result = result * PRIME + (this.isHasTemplate() ? 79 : 97);
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "NodeFormContextVo(enabled=" + this.isEnabled() + ", hasTemplate=" + this.isHasTemplate() + ", formId=" + this.getFormId() + ")";
    }
}
