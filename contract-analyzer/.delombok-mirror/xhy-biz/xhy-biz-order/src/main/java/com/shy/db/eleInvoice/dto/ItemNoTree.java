package com.shy.db.eleInvoice.dto;

import java.util.List;

public class ItemNoTree {
    private List<ItemNoTree> children;
    private Boolean hasChildren;
    /**
     * 编码id
     */
    private Long id;
    /**
     * 简称
     */
    private String jc;
    /**
     * 名称
     */
    private String mc;
    private String jcAndMc;
    /**
     * 父级id
     */
    private Long parentId;

    public ItemNoTree() {
    }

    public List<ItemNoTree> getChildren() {
        return this.children;
    }

    public Boolean getHasChildren() {
        return this.hasChildren;
    }

    /**
     * 编码id
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 简称
     */
    public String getJc() {
        return this.jc;
    }

    /**
     * 名称
     */
    public String getMc() {
        return this.mc;
    }

    public String getJcAndMc() {
        return this.jcAndMc;
    }

    /**
     * 父级id
     */
    public Long getParentId() {
        return this.parentId;
    }

    public void setChildren(final List<ItemNoTree> children) {
        this.children = children;
    }

    public void setHasChildren(final Boolean hasChildren) {
        this.hasChildren = hasChildren;
    }

    /**
     * 编码id
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 简称
     */
    public void setJc(final String jc) {
        this.jc = jc;
    }

    /**
     * 名称
     */
    public void setMc(final String mc) {
        this.mc = mc;
    }

    public void setJcAndMc(final String jcAndMc) {
        this.jcAndMc = jcAndMc;
    }

    /**
     * 父级id
     */
    public void setParentId(final Long parentId) {
        this.parentId = parentId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ItemNoTree)) return false;
        final ItemNoTree other = (ItemNoTree) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$hasChildren = this.getHasChildren();
        final Object other$hasChildren = other.getHasChildren();
        if (this$hasChildren == null ? other$hasChildren != null : !this$hasChildren.equals(other$hasChildren)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$parentId = this.getParentId();
        final Object other$parentId = other.getParentId();
        if (this$parentId == null ? other$parentId != null : !this$parentId.equals(other$parentId)) return false;
        final Object this$children = this.getChildren();
        final Object other$children = other.getChildren();
        if (this$children == null ? other$children != null : !this$children.equals(other$children)) return false;
        final Object this$jc = this.getJc();
        final Object other$jc = other.getJc();
        if (this$jc == null ? other$jc != null : !this$jc.equals(other$jc)) return false;
        final Object this$mc = this.getMc();
        final Object other$mc = other.getMc();
        if (this$mc == null ? other$mc != null : !this$mc.equals(other$mc)) return false;
        final Object this$jcAndMc = this.getJcAndMc();
        final Object other$jcAndMc = other.getJcAndMc();
        if (this$jcAndMc == null ? other$jcAndMc != null : !this$jcAndMc.equals(other$jcAndMc)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ItemNoTree;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $hasChildren = this.getHasChildren();
        result = result * PRIME + ($hasChildren == null ? 43 : $hasChildren.hashCode());
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $parentId = this.getParentId();
        result = result * PRIME + ($parentId == null ? 43 : $parentId.hashCode());
        final Object $children = this.getChildren();
        result = result * PRIME + ($children == null ? 43 : $children.hashCode());
        final Object $jc = this.getJc();
        result = result * PRIME + ($jc == null ? 43 : $jc.hashCode());
        final Object $mc = this.getMc();
        result = result * PRIME + ($mc == null ? 43 : $mc.hashCode());
        final Object $jcAndMc = this.getJcAndMc();
        result = result * PRIME + ($jcAndMc == null ? 43 : $jcAndMc.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ItemNoTree(children=" + this.getChildren() + ", hasChildren=" + this.getHasChildren() + ", id=" + this.getId() + ", jc=" + this.getJc() + ", mc=" + this.getMc() + ", jcAndMc=" + this.getJcAndMc() + ", parentId=" + this.getParentId() + ")";
    }
}
