package com.shy.common.bo;

import org.apache.commons.lang3.StringUtils;
import java.io.Serializable;

public class ListColumnBo implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    /**
     * 商会id
     */
    private Integer shId;
    /**
     * 列表类型 1 活动报名列表 2 会员列表 3 用户列表
     */
    private Integer listType;
    /**
     * 列表子类型 对应活动类型或者会员类型
     */
    private Integer subType;
    private Long subjectId;
    /**
     * 表头字段id
     */
    private Long fieldId;
    /**
     * 列的prop
     */
    private String prop;
    /**
     * 列名
     */
    private String label;
    /**
     * 该列是否显示
     */
    private Boolean show;
    /**
     * 该列是否可排序
     */
    private Boolean sortable;
    /**
     * 列宽
     */
    private String width;
    /**
     * 列的排序号
     */
    private Integer sortOrder;
    private Integer key;
    private Integer contactField;
    private Integer subjectType;
    private String fieldType;

    public String uniqueKey() {
        return StringUtils.isNotBlank(prop) ? prop : label;
    }

    public ListColumnBo() {
    }

    public Long getId() {
        return this.id;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 列表类型 1 活动报名列表 2 会员列表 3 用户列表
     */
    public Integer getListType() {
        return this.listType;
    }

    /**
     * 列表子类型 对应活动类型或者会员类型
     */
    public Integer getSubType() {
        return this.subType;
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    /**
     * 表头字段id
     */
    public Long getFieldId() {
        return this.fieldId;
    }

    /**
     * 列的prop
     */
    public String getProp() {
        return this.prop;
    }

    /**
     * 列名
     */
    public String getLabel() {
        return this.label;
    }

    /**
     * 该列是否显示
     */
    public Boolean getShow() {
        return this.show;
    }

    /**
     * 该列是否可排序
     */
    public Boolean getSortable() {
        return this.sortable;
    }

    /**
     * 列宽
     */
    public String getWidth() {
        return this.width;
    }

    /**
     * 列的排序号
     */
    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Integer getKey() {
        return this.key;
    }

    public Integer getContactField() {
        return this.contactField;
    }

    public Integer getSubjectType() {
        return this.subjectType;
    }

    public String getFieldType() {
        return this.fieldType;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 列表类型 1 活动报名列表 2 会员列表 3 用户列表
     */
    public void setListType(final Integer listType) {
        this.listType = listType;
    }

    /**
     * 列表子类型 对应活动类型或者会员类型
     */
    public void setSubType(final Integer subType) {
        this.subType = subType;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    /**
     * 表头字段id
     */
    public void setFieldId(final Long fieldId) {
        this.fieldId = fieldId;
    }

    /**
     * 列的prop
     */
    public void setProp(final String prop) {
        this.prop = prop;
    }

    /**
     * 列名
     */
    public void setLabel(final String label) {
        this.label = label;
    }

    /**
     * 该列是否显示
     */
    public void setShow(final Boolean show) {
        this.show = show;
    }

    /**
     * 该列是否可排序
     */
    public void setSortable(final Boolean sortable) {
        this.sortable = sortable;
    }

    /**
     * 列宽
     */
    public void setWidth(final String width) {
        this.width = width;
    }

    /**
     * 列的排序号
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setKey(final Integer key) {
        this.key = key;
    }

    public void setContactField(final Integer contactField) {
        this.contactField = contactField;
    }

    public void setSubjectType(final Integer subjectType) {
        this.subjectType = subjectType;
    }

    public void setFieldType(final String fieldType) {
        this.fieldType = fieldType;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ListColumnBo)) return false;
        final ListColumnBo other = (ListColumnBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$listType = this.getListType();
        final Object other$listType = other.getListType();
        if (this$listType == null ? other$listType != null : !this$listType.equals(other$listType)) return false;
        final Object this$subType = this.getSubType();
        final Object other$subType = other.getSubType();
        if (this$subType == null ? other$subType != null : !this$subType.equals(other$subType)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$fieldId = this.getFieldId();
        final Object other$fieldId = other.getFieldId();
        if (this$fieldId == null ? other$fieldId != null : !this$fieldId.equals(other$fieldId)) return false;
        final Object this$show = this.getShow();
        final Object other$show = other.getShow();
        if (this$show == null ? other$show != null : !this$show.equals(other$show)) return false;
        final Object this$sortable = this.getSortable();
        final Object other$sortable = other.getSortable();
        if (this$sortable == null ? other$sortable != null : !this$sortable.equals(other$sortable)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$key = this.getKey();
        final Object other$key = other.getKey();
        if (this$key == null ? other$key != null : !this$key.equals(other$key)) return false;
        final Object this$contactField = this.getContactField();
        final Object other$contactField = other.getContactField();
        if (this$contactField == null ? other$contactField != null : !this$contactField.equals(other$contactField)) return false;
        final Object this$subjectType = this.getSubjectType();
        final Object other$subjectType = other.getSubjectType();
        if (this$subjectType == null ? other$subjectType != null : !this$subjectType.equals(other$subjectType)) return false;
        final Object this$prop = this.getProp();
        final Object other$prop = other.getProp();
        if (this$prop == null ? other$prop != null : !this$prop.equals(other$prop)) return false;
        final Object this$label = this.getLabel();
        final Object other$label = other.getLabel();
        if (this$label == null ? other$label != null : !this$label.equals(other$label)) return false;
        final Object this$width = this.getWidth();
        final Object other$width = other.getWidth();
        if (this$width == null ? other$width != null : !this$width.equals(other$width)) return false;
        final Object this$fieldType = this.getFieldType();
        final Object other$fieldType = other.getFieldType();
        if (this$fieldType == null ? other$fieldType != null : !this$fieldType.equals(other$fieldType)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ListColumnBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $listType = this.getListType();
        result = result * PRIME + ($listType == null ? 43 : $listType.hashCode());
        final Object $subType = this.getSubType();
        result = result * PRIME + ($subType == null ? 43 : $subType.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $fieldId = this.getFieldId();
        result = result * PRIME + ($fieldId == null ? 43 : $fieldId.hashCode());
        final Object $show = this.getShow();
        result = result * PRIME + ($show == null ? 43 : $show.hashCode());
        final Object $sortable = this.getSortable();
        result = result * PRIME + ($sortable == null ? 43 : $sortable.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $key = this.getKey();
        result = result * PRIME + ($key == null ? 43 : $key.hashCode());
        final Object $contactField = this.getContactField();
        result = result * PRIME + ($contactField == null ? 43 : $contactField.hashCode());
        final Object $subjectType = this.getSubjectType();
        result = result * PRIME + ($subjectType == null ? 43 : $subjectType.hashCode());
        final Object $prop = this.getProp();
        result = result * PRIME + ($prop == null ? 43 : $prop.hashCode());
        final Object $label = this.getLabel();
        result = result * PRIME + ($label == null ? 43 : $label.hashCode());
        final Object $width = this.getWidth();
        result = result * PRIME + ($width == null ? 43 : $width.hashCode());
        final Object $fieldType = this.getFieldType();
        result = result * PRIME + ($fieldType == null ? 43 : $fieldType.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ListColumnBo(id=" + this.getId() + ", shId=" + this.getShId() + ", listType=" + this.getListType() + ", subType=" + this.getSubType() + ", subjectId=" + this.getSubjectId() + ", fieldId=" + this.getFieldId() + ", prop=" + this.getProp() + ", label=" + this.getLabel() + ", show=" + this.getShow() + ", sortable=" + this.getSortable() + ", width=" + this.getWidth() + ", sortOrder=" + this.getSortOrder() + ", key=" + this.getKey() + ", contactField=" + this.getContactField() + ", subjectType=" + this.getSubjectType() + ", fieldType=" + this.getFieldType() + ")";
    }
}
