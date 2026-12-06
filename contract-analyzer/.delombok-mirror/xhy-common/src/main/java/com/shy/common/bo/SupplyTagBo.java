package com.shy.common.bo;

import java.io.Serializable;

public class SupplyTagBo implements Serializable {
    private Integer id;
    /**
     * 商会id
     */
    private Integer shId;
    private Integer parentId;
    /**
     * 供给分类标签
     */
    private String tagName;
    /**
     * 供给分类标签
     */
    private String tagImg;
    /**
     * 排序号
     */
    private Integer sortOrder;
    /**
     * 标签类型  0供需 1项目(工商联) 2协会标签
     */
    private Integer type;
    /**
     * 供求底部按钮文字 最长20字符
     */
    private String btnText;
    /**
     * 供求展开全文提示语自定义文字
     */
    private String unfoldText;
    private Long formId;

    public SupplyTagBo() {
    }

    public Integer getId() {
        return this.id;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    public Integer getParentId() {
        return this.parentId;
    }

    /**
     * 供给分类标签
     */
    public String getTagName() {
        return this.tagName;
    }

    /**
     * 供给分类标签
     */
    public String getTagImg() {
        return this.tagImg;
    }

    /**
     * 排序号
     */
    public Integer getSortOrder() {
        return this.sortOrder;
    }

    /**
     * 标签类型  0供需 1项目(工商联) 2协会标签
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 供求底部按钮文字 最长20字符
     */
    public String getBtnText() {
        return this.btnText;
    }

    /**
     * 供求展开全文提示语自定义文字
     */
    public String getUnfoldText() {
        return this.unfoldText;
    }

    public Long getFormId() {
        return this.formId;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setParentId(final Integer parentId) {
        this.parentId = parentId;
    }

    /**
     * 供给分类标签
     */
    public void setTagName(final String tagName) {
        this.tagName = tagName;
    }

    /**
     * 供给分类标签
     */
    public void setTagImg(final String tagImg) {
        this.tagImg = tagImg;
    }

    /**
     * 排序号
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 标签类型  0供需 1项目(工商联) 2协会标签
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 供求底部按钮文字 最长20字符
     */
    public void setBtnText(final String btnText) {
        this.btnText = btnText;
    }

    /**
     * 供求展开全文提示语自定义文字
     */
    public void setUnfoldText(final String unfoldText) {
        this.unfoldText = unfoldText;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SupplyTagBo)) return false;
        final SupplyTagBo other = (SupplyTagBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$parentId = this.getParentId();
        final Object other$parentId = other.getParentId();
        if (this$parentId == null ? other$parentId != null : !this$parentId.equals(other$parentId)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$tagName = this.getTagName();
        final Object other$tagName = other.getTagName();
        if (this$tagName == null ? other$tagName != null : !this$tagName.equals(other$tagName)) return false;
        final Object this$tagImg = this.getTagImg();
        final Object other$tagImg = other.getTagImg();
        if (this$tagImg == null ? other$tagImg != null : !this$tagImg.equals(other$tagImg)) return false;
        final Object this$btnText = this.getBtnText();
        final Object other$btnText = other.getBtnText();
        if (this$btnText == null ? other$btnText != null : !this$btnText.equals(other$btnText)) return false;
        final Object this$unfoldText = this.getUnfoldText();
        final Object other$unfoldText = other.getUnfoldText();
        if (this$unfoldText == null ? other$unfoldText != null : !this$unfoldText.equals(other$unfoldText)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SupplyTagBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $parentId = this.getParentId();
        result = result * PRIME + ($parentId == null ? 43 : $parentId.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $tagName = this.getTagName();
        result = result * PRIME + ($tagName == null ? 43 : $tagName.hashCode());
        final Object $tagImg = this.getTagImg();
        result = result * PRIME + ($tagImg == null ? 43 : $tagImg.hashCode());
        final Object $btnText = this.getBtnText();
        result = result * PRIME + ($btnText == null ? 43 : $btnText.hashCode());
        final Object $unfoldText = this.getUnfoldText();
        result = result * PRIME + ($unfoldText == null ? 43 : $unfoldText.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SupplyTagBo(id=" + this.getId() + ", shId=" + this.getShId() + ", parentId=" + this.getParentId() + ", tagName=" + this.getTagName() + ", tagImg=" + this.getTagImg() + ", sortOrder=" + this.getSortOrder() + ", type=" + this.getType() + ", btnText=" + this.getBtnText() + ", unfoldText=" + this.getUnfoldText() + ", formId=" + this.getFormId() + ")";
    }
}
