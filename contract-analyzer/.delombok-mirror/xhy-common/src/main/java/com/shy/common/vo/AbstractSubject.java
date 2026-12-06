package com.shy.common.vo;

import com.shy.common.entity.FormOption;

public class AbstractSubject {
    private Long subjectId;
    private String subjectName;
    private Long memberId;

    public FormOption toFormOption() {
        FormOption option = new FormOption();
        option.setT(subjectName);
        option.setId(subjectId.intValue());
        return option;
    }

    public AbstractSubject() {
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    public String getSubjectName() {
        return this.subjectName;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    public void setSubjectName(final String subjectName) {
        this.subjectName = subjectName;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AbstractSubject)) return false;
        final AbstractSubject other = (AbstractSubject) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$subjectName = this.getSubjectName();
        final Object other$subjectName = other.getSubjectName();
        if (this$subjectName == null ? other$subjectName != null : !this$subjectName.equals(other$subjectName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AbstractSubject;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $subjectName = this.getSubjectName();
        result = result * PRIME + ($subjectName == null ? 43 : $subjectName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AbstractSubject(subjectId=" + this.getSubjectId() + ", subjectName=" + this.getSubjectName() + ", memberId=" + this.getMemberId() + ")";
    }
}
