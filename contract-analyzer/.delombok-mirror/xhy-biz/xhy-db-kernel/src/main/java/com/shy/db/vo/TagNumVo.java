package com.shy.db.vo;

public class TagNumVo {
    private Integer parentId;
    private Integer childNum;

    public TagNumVo() {
    }

    public Integer getParentId() {
        return this.parentId;
    }

    public Integer getChildNum() {
        return this.childNum;
    }

    public void setParentId(final Integer parentId) {
        this.parentId = parentId;
    }

    public void setChildNum(final Integer childNum) {
        this.childNum = childNum;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TagNumVo)) return false;
        final TagNumVo other = (TagNumVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$parentId = this.getParentId();
        final Object other$parentId = other.getParentId();
        if (this$parentId == null ? other$parentId != null : !this$parentId.equals(other$parentId)) return false;
        final Object this$childNum = this.getChildNum();
        final Object other$childNum = other.getChildNum();
        if (this$childNum == null ? other$childNum != null : !this$childNum.equals(other$childNum)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof TagNumVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $parentId = this.getParentId();
        result = result * PRIME + ($parentId == null ? 43 : $parentId.hashCode());
        final Object $childNum = this.getChildNum();
        result = result * PRIME + ($childNum == null ? 43 : $childNum.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TagNumVo(parentId=" + this.getParentId() + ", childNum=" + this.getChildNum() + ")";
    }
}
