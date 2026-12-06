package com.shy.db.entity;

import com.shy.common.bo.FormFieldBo;
import org.apache.commons.lang3.StringUtils;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_list_column_config`")
public class XhyListColumnConfig implements Serializable {
    /**
     * 主键
     */
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 列表类型 1 活动报名列表 2 会员列表 3 用户列表  ListColumnTypeEnum
     */
    @Column(name = "`list_type`")
    private Integer listType;
    /**
     * 列表子类型 对应活动类型或者会员类型
     */
    @Column(name = "`sub_type`")
    private Integer subType;
    @Column(name = "`subject_id`")
    private Long subjectId;
    /**
     * 表头字段id
     */
    @Column(name = "`field_id`")
    private Long fieldId;
    /**
     * 列的prop
     */
    @Column(name = "`prop`")
    private String prop;
    /**
     * 列名
     */
    @Column(name = "`label`")
    private String label;
    /**
     * 该列是否显示
     */
    @Column(name = "`show`")
    private Boolean show;
    /**
     * 该列是否可排序
     */
    @Column(name = "`sortable`")
    private Boolean sortable;
    /**
     * 列宽
     */
    @Column(name = "`width`")
    private String width;
    /**
     * 列的排序号
     */
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    /**
     * 创建时间
     */
    @Column(name = "`create_time`")
    private Date createTime;
    /**
     * 更新时间
     */
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * 逻辑删除
     */
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private Integer key;
    @Transient
    private boolean Fixed;
    @Transient
    private Long formId;
    @Transient
    private Long pageId;
    @Transient
    private String fieldType;
    /**
     * 专家是否可见。专家评审列表用来丢掉 expertShow=false 的申报表字段。
     */
    @Transient
    private Boolean expertShow;
    /**
     * 子表单引用的表单id
     */
    @Transient
    private Long refForm;
    private static final long serialVersionUID = 1L;

    public FormFieldBo trans2Field() {
        FormFieldBo formFieldBo = new FormFieldBo();
        formFieldBo.setId(fieldId);
        formFieldBo.setFieldProperty(prop);
        formFieldBo.setFieldName(label);
        formFieldBo.setParamType(fieldType);
        formFieldBo.setRefForm(refForm);
        formFieldBo.setShId(shId);
        return formFieldBo;
    }

    public String uniqueKey() {
        return StringUtils.isNotBlank(prop) ? prop : label;
    }

    public void fillFieldInfo(FormFieldBo field) {
        setFieldId(field.getId());
        setLabel(field.getFieldName());
        setFormId(field.getFormId());
        setPageId(field.getPageId());
        setRefForm(field.getRefForm());
        setShId(field.getShId());
        setProp(field.getFieldProperty());
        setFieldType(field.getParamType());
        setExpertShow(field.getExpertShow());
        setDeleted(field.getDeleted());
        if (StringUtils.isBlank(width)) {
            int charCount = StringUtils.isNotBlank(label) ? label.codePointCount(0, label.length()) : 3;
            setWidth(charCount <= 2 ? "80" : "130");
        }
    }

    public XhyListColumnConfig() {
    }

    /**
     * 主键
     */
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
     * 列表类型 1 活动报名列表 2 会员列表 3 用户列表  ListColumnTypeEnum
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

    /**
     * 创建时间
     */
    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 更新时间
     */
    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 逻辑删除
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    public Integer getKey() {
        return this.key;
    }

    public boolean isFixed() {
        return this.Fixed;
    }

    public Long getFormId() {
        return this.formId;
    }

    public Long getPageId() {
        return this.pageId;
    }

    public String getFieldType() {
        return this.fieldType;
    }

    /**
     * 专家是否可见。专家评审列表用来丢掉 expertShow=false 的申报表字段。
     */
    public Boolean getExpertShow() {
        return this.expertShow;
    }

    /**
     * 子表单引用的表单id
     */
    public Long getRefForm() {
        return this.refForm;
    }

    /**
     * 主键
     */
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
     * 列表类型 1 活动报名列表 2 会员列表 3 用户列表  ListColumnTypeEnum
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

    /**
     * 创建时间
     */
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 更新时间
     */
    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 逻辑删除
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setKey(final Integer key) {
        this.key = key;
    }

    public void setFixed(final boolean Fixed) {
        this.Fixed = Fixed;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setPageId(final Long pageId) {
        this.pageId = pageId;
    }

    public void setFieldType(final String fieldType) {
        this.fieldType = fieldType;
    }

    /**
     * 专家是否可见。专家评审列表用来丢掉 expertShow=false 的申报表字段。
     */
    public void setExpertShow(final Boolean expertShow) {
        this.expertShow = expertShow;
    }

    /**
     * 子表单引用的表单id
     */
    public void setRefForm(final Long refForm) {
        this.refForm = refForm;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyListColumnConfig)) return false;
        final XhyListColumnConfig other = (XhyListColumnConfig) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.isFixed() != other.isFixed()) return false;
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
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$key = this.getKey();
        final Object other$key = other.getKey();
        if (this$key == null ? other$key != null : !this$key.equals(other$key)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$pageId = this.getPageId();
        final Object other$pageId = other.getPageId();
        if (this$pageId == null ? other$pageId != null : !this$pageId.equals(other$pageId)) return false;
        final Object this$expertShow = this.getExpertShow();
        final Object other$expertShow = other.getExpertShow();
        if (this$expertShow == null ? other$expertShow != null : !this$expertShow.equals(other$expertShow)) return false;
        final Object this$refForm = this.getRefForm();
        final Object other$refForm = other.getRefForm();
        if (this$refForm == null ? other$refForm != null : !this$refForm.equals(other$refForm)) return false;
        final Object this$prop = this.getProp();
        final Object other$prop = other.getProp();
        if (this$prop == null ? other$prop != null : !this$prop.equals(other$prop)) return false;
        final Object this$label = this.getLabel();
        final Object other$label = other.getLabel();
        if (this$label == null ? other$label != null : !this$label.equals(other$label)) return false;
        final Object this$width = this.getWidth();
        final Object other$width = other.getWidth();
        if (this$width == null ? other$width != null : !this$width.equals(other$width)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$fieldType = this.getFieldType();
        final Object other$fieldType = other.getFieldType();
        if (this$fieldType == null ? other$fieldType != null : !this$fieldType.equals(other$fieldType)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyListColumnConfig;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + (this.isFixed() ? 79 : 97);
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
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $key = this.getKey();
        result = result * PRIME + ($key == null ? 43 : $key.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $pageId = this.getPageId();
        result = result * PRIME + ($pageId == null ? 43 : $pageId.hashCode());
        final Object $expertShow = this.getExpertShow();
        result = result * PRIME + ($expertShow == null ? 43 : $expertShow.hashCode());
        final Object $refForm = this.getRefForm();
        result = result * PRIME + ($refForm == null ? 43 : $refForm.hashCode());
        final Object $prop = this.getProp();
        result = result * PRIME + ($prop == null ? 43 : $prop.hashCode());
        final Object $label = this.getLabel();
        result = result * PRIME + ($label == null ? 43 : $label.hashCode());
        final Object $width = this.getWidth();
        result = result * PRIME + ($width == null ? 43 : $width.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $fieldType = this.getFieldType();
        result = result * PRIME + ($fieldType == null ? 43 : $fieldType.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyListColumnConfig(id=" + this.getId() + ", shId=" + this.getShId() + ", listType=" + this.getListType() + ", subType=" + this.getSubType() + ", subjectId=" + this.getSubjectId() + ", fieldId=" + this.getFieldId() + ", prop=" + this.getProp() + ", label=" + this.getLabel() + ", show=" + this.getShow() + ", sortable=" + this.getSortable() + ", width=" + this.getWidth() + ", sortOrder=" + this.getSortOrder() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", key=" + this.getKey() + ", Fixed=" + this.isFixed() + ", formId=" + this.getFormId() + ", pageId=" + this.getPageId() + ", fieldType=" + this.getFieldType() + ", expertShow=" + this.getExpertShow() + ", refForm=" + this.getRefForm() + ")";
    }
}
