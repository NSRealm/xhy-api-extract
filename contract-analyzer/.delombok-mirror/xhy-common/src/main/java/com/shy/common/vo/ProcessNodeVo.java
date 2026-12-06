package com.shy.common.vo;

public class ProcessNodeVo {
    private String groupName;
    private String formName;

    public ProcessNodeVo() {
    }

    public String getGroupName() {
        return this.groupName;
    }

    public String getFormName() {
        return this.formName;
    }

    public void setGroupName(final String groupName) {
        this.groupName = groupName;
    }

    public void setFormName(final String formName) {
        this.formName = formName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProcessNodeVo)) return false;
        final ProcessNodeVo other = (ProcessNodeVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$groupName = this.getGroupName();
        final Object other$groupName = other.getGroupName();
        if (this$groupName == null ? other$groupName != null : !this$groupName.equals(other$groupName)) return false;
        final Object this$formName = this.getFormName();
        final Object other$formName = other.getFormName();
        if (this$formName == null ? other$formName != null : !this$formName.equals(other$formName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProcessNodeVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $groupName = this.getGroupName();
        result = result * PRIME + ($groupName == null ? 43 : $groupName.hashCode());
        final Object $formName = this.getFormName();
        result = result * PRIME + ($formName == null ? 43 : $formName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProcessNodeVo(groupName=" + this.getGroupName() + ", formName=" + this.getFormName() + ")";
    }
}
