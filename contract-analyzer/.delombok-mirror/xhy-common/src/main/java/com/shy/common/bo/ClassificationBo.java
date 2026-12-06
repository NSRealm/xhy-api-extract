package com.shy.common.bo;

import java.io.Serializable;
import java.util.Date;

public class ClassificationBo implements Serializable {
    private Integer id;
    private Integer parentId;
    /**
     * 商会id
     */
    private Integer shId;
    /**
     * 迁移使用
     */
    private Integer supplyId;
    /**
     * 标签类型 ClassificationTypeEnum
     */
    private Integer type;
    /**
     * 标签
     */
    private String tagName;
    /**
     * 控制该标签及使用该标签的数据是否显示
     */
    private Boolean isShow;
    private Long formId;
    /**
     * 排序号
     */
    private Integer sortOrder;
    /**
     * 1-删除，0-不删除
     */
    private Integer deleted;
    private Date createTime;
    private Date updateTime;

    public ClassificationBo() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getParentId() {
        return this.parentId;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 迁移使用
     */
    public Integer getSupplyId() {
        return this.supplyId;
    }

    /**
     * 标签类型 ClassificationTypeEnum
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 标签
     */
    public String getTagName() {
        return this.tagName;
    }

    /**
     * 控制该标签及使用该标签的数据是否显示
     */
    public Boolean getIsShow() {
        return this.isShow;
    }

    public Long getFormId() {
        return this.formId;
    }

    /**
     * 排序号
     */
    public Integer getSortOrder() {
        return this.sortOrder;
    }

    /**
     * 1-删除，0-不删除
     */
    public Integer getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setParentId(final Integer parentId) {
        this.parentId = parentId;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 迁移使用
     */
    public void setSupplyId(final Integer supplyId) {
        this.supplyId = supplyId;
    }

    /**
     * 标签类型 ClassificationTypeEnum
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 标签
     */
    public void setTagName(final String tagName) {
        this.tagName = tagName;
    }

    /**
     * 控制该标签及使用该标签的数据是否显示
     */
    public void setIsShow(final Boolean isShow) {
        this.isShow = isShow;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 排序号
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 1-删除，0-不删除
     */
    public void setDeleted(final Integer deleted) {
        this.deleted = deleted;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ClassificationBo)) return false;
        final ClassificationBo other = (ClassificationBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$parentId = this.getParentId();
        final Object other$parentId = other.getParentId();
        if (this$parentId == null ? other$parentId != null : !this$parentId.equals(other$parentId)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$supplyId = this.getSupplyId();
        final Object other$supplyId = other.getSupplyId();
        if (this$supplyId == null ? other$supplyId != null : !this$supplyId.equals(other$supplyId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$isShow = this.getIsShow();
        final Object other$isShow = other.getIsShow();
        if (this$isShow == null ? other$isShow != null : !this$isShow.equals(other$isShow)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$tagName = this.getTagName();
        final Object other$tagName = other.getTagName();
        if (this$tagName == null ? other$tagName != null : !this$tagName.equals(other$tagName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ClassificationBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $parentId = this.getParentId();
        result = result * PRIME + ($parentId == null ? 43 : $parentId.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $supplyId = this.getSupplyId();
        result = result * PRIME + ($supplyId == null ? 43 : $supplyId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $isShow = this.getIsShow();
        result = result * PRIME + ($isShow == null ? 43 : $isShow.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $tagName = this.getTagName();
        result = result * PRIME + ($tagName == null ? 43 : $tagName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ClassificationBo(id=" + this.getId() + ", parentId=" + this.getParentId() + ", shId=" + this.getShId() + ", supplyId=" + this.getSupplyId() + ", type=" + this.getType() + ", tagName=" + this.getTagName() + ", isShow=" + this.getIsShow() + ", formId=" + this.getFormId() + ", sortOrder=" + this.getSortOrder() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
