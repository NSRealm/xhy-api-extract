package com.declare.entity.vo;

public class ProjectDeclarationCommitCountVo {
    private Long decId;
    private Integer number;

    public ProjectDeclarationCommitCountVo() {
    }

    public Long getDecId() {
        return this.decId;
    }

    public Integer getNumber() {
        return this.number;
    }

    public void setDecId(final Long decId) {
        this.decId = decId;
    }

    public void setNumber(final Integer number) {
        this.number = number;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProjectDeclarationCommitCountVo)) return false;
        final ProjectDeclarationCommitCountVo other = (ProjectDeclarationCommitCountVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$decId = this.getDecId();
        final Object other$decId = other.getDecId();
        if (this$decId == null ? other$decId != null : !this$decId.equals(other$decId)) return false;
        final Object this$number = this.getNumber();
        final Object other$number = other.getNumber();
        if (this$number == null ? other$number != null : !this$number.equals(other$number)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProjectDeclarationCommitCountVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $decId = this.getDecId();
        result = result * PRIME + ($decId == null ? 43 : $decId.hashCode());
        final Object $number = this.getNumber();
        result = result * PRIME + ($number == null ? 43 : $number.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProjectDeclarationCommitCountVo(decId=" + this.getDecId() + ", number=" + this.getNumber() + ")";
    }
}
