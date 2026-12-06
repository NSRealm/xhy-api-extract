package com.shy.db.entity;

import com.shy.common.bo.FieldSearchConditionBo;
import com.shy.common.dto.TenantShIdBody;
import com.shy.common.entity.FormParamLimit;
import com.shy.common.entity.SearchFieldOption;
import com.shy.common.enums.FormFieldTypeEnum;
import org.springframework.beans.BeanUtils;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Table(name = "`xhy_field_search_condition`")
public class XhyFieldSearchCondition implements Serializable, TenantShIdBody {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 证书id/信息查询id
     */
    @Column(name = "`subject_id`")
    @NotNull(message = "subjectId can\'t be null!")
    private Long subjectId;
    /**
     * @see com.shy.common.enums.SubjectEnum
     */
    @Column(name = "`subject_type`")
    @NotNull(message = "subjectType can\'t be null!")
    private Integer subjectType;
    /**
     * 检索字段的id
     */
    @Column(name = "`field_id`")
    @NotNull(message = "fieldId can\'t be null!")
    private Long fieldId;
    /**
     * 检索方式 0 模糊 1 精准
     */
    @Column(name = "`search_type`")
    @NotNull(message = "searchType can\'t be null!")
    private Byte searchType;
    /**
     * 是否必填
     */
    @Column(name = "`required`")
    @NotNull(message = "unionType can\'t be null!")
    private Boolean required;
    @Column(name = "`sort_order`")
    @NotNull(message = "sortOrder can\'t be null!")
    private Integer sortOrder;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private String fieldName;
    @Transient
    private String fieldProperty;
    @Transient
    private String paramType;
    @Transient
    private List<SearchFieldOption> options;
    @Transient
    private FormParamLimit formParamLimit;
    private static final long serialVersionUID = 1L;

    public Integer getFieldType() {
        return FormFieldTypeEnum.getCertFieldType(paramType);
    }

    public FieldSearchConditionBo toBo() {
        FieldSearchConditionBo bo = new FieldSearchConditionBo();
        BeanUtils.copyProperties(this, bo);
        return bo;
    }

    public XhyFieldSearchCondition() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 证书id/信息查询id
     */
    public Long getSubjectId() {
        return this.subjectId;
    }

    /**
     * @see com.shy.common.enums.SubjectEnum
     */
    public Integer getSubjectType() {
        return this.subjectType;
    }

    /**
     * 检索字段的id
     */
    public Long getFieldId() {
        return this.fieldId;
    }

    /**
     * 检索方式 0 模糊 1 精准
     */
    public Byte getSearchType() {
        return this.searchType;
    }

    /**
     * 是否必填
     */
    public Boolean getRequired() {
        return this.required;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public String getFieldName() {
        return this.fieldName;
    }

    public String getFieldProperty() {
        return this.fieldProperty;
    }

    public String getParamType() {
        return this.paramType;
    }

    public List<SearchFieldOption> getOptions() {
        return this.options;
    }

    public FormParamLimit getFormParamLimit() {
        return this.formParamLimit;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 证书id/信息查询id
     */
    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    /**
     * @see com.shy.common.enums.SubjectEnum
     */
    public void setSubjectType(final Integer subjectType) {
        this.subjectType = subjectType;
    }

    /**
     * 检索字段的id
     */
    public void setFieldId(final Long fieldId) {
        this.fieldId = fieldId;
    }

    /**
     * 检索方式 0 模糊 1 精准
     */
    public void setSearchType(final Byte searchType) {
        this.searchType = searchType;
    }

    /**
     * 是否必填
     */
    public void setRequired(final Boolean required) {
        this.required = required;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setFieldName(final String fieldName) {
        this.fieldName = fieldName;
    }

    public void setFieldProperty(final String fieldProperty) {
        this.fieldProperty = fieldProperty;
    }

    public void setParamType(final String paramType) {
        this.paramType = paramType;
    }

    public void setOptions(final List<SearchFieldOption> options) {
        this.options = options;
    }

    public void setFormParamLimit(final FormParamLimit formParamLimit) {
        this.formParamLimit = formParamLimit;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyFieldSearchCondition)) return false;
        final XhyFieldSearchCondition other = (XhyFieldSearchCondition) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$subjectType = this.getSubjectType();
        final Object other$subjectType = other.getSubjectType();
        if (this$subjectType == null ? other$subjectType != null : !this$subjectType.equals(other$subjectType)) return false;
        final Object this$fieldId = this.getFieldId();
        final Object other$fieldId = other.getFieldId();
        if (this$fieldId == null ? other$fieldId != null : !this$fieldId.equals(other$fieldId)) return false;
        final Object this$searchType = this.getSearchType();
        final Object other$searchType = other.getSearchType();
        if (this$searchType == null ? other$searchType != null : !this$searchType.equals(other$searchType)) return false;
        final Object this$required = this.getRequired();
        final Object other$required = other.getRequired();
        if (this$required == null ? other$required != null : !this$required.equals(other$required)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$fieldName = this.getFieldName();
        final Object other$fieldName = other.getFieldName();
        if (this$fieldName == null ? other$fieldName != null : !this$fieldName.equals(other$fieldName)) return false;
        final Object this$fieldProperty = this.getFieldProperty();
        final Object other$fieldProperty = other.getFieldProperty();
        if (this$fieldProperty == null ? other$fieldProperty != null : !this$fieldProperty.equals(other$fieldProperty)) return false;
        final Object this$paramType = this.getParamType();
        final Object other$paramType = other.getParamType();
        if (this$paramType == null ? other$paramType != null : !this$paramType.equals(other$paramType)) return false;
        final Object this$options = this.getOptions();
        final Object other$options = other.getOptions();
        if (this$options == null ? other$options != null : !this$options.equals(other$options)) return false;
        final Object this$formParamLimit = this.getFormParamLimit();
        final Object other$formParamLimit = other.getFormParamLimit();
        if (this$formParamLimit == null ? other$formParamLimit != null : !this$formParamLimit.equals(other$formParamLimit)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyFieldSearchCondition;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $subjectType = this.getSubjectType();
        result = result * PRIME + ($subjectType == null ? 43 : $subjectType.hashCode());
        final Object $fieldId = this.getFieldId();
        result = result * PRIME + ($fieldId == null ? 43 : $fieldId.hashCode());
        final Object $searchType = this.getSearchType();
        result = result * PRIME + ($searchType == null ? 43 : $searchType.hashCode());
        final Object $required = this.getRequired();
        result = result * PRIME + ($required == null ? 43 : $required.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $fieldName = this.getFieldName();
        result = result * PRIME + ($fieldName == null ? 43 : $fieldName.hashCode());
        final Object $fieldProperty = this.getFieldProperty();
        result = result * PRIME + ($fieldProperty == null ? 43 : $fieldProperty.hashCode());
        final Object $paramType = this.getParamType();
        result = result * PRIME + ($paramType == null ? 43 : $paramType.hashCode());
        final Object $options = this.getOptions();
        result = result * PRIME + ($options == null ? 43 : $options.hashCode());
        final Object $formParamLimit = this.getFormParamLimit();
        result = result * PRIME + ($formParamLimit == null ? 43 : $formParamLimit.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyFieldSearchCondition(id=" + this.getId() + ", shId=" + this.getShId() + ", subjectId=" + this.getSubjectId() + ", subjectType=" + this.getSubjectType() + ", fieldId=" + this.getFieldId() + ", searchType=" + this.getSearchType() + ", required=" + this.getRequired() + ", sortOrder=" + this.getSortOrder() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", fieldName=" + this.getFieldName() + ", fieldProperty=" + this.getFieldProperty() + ", paramType=" + this.getParamType() + ", options=" + this.getOptions() + ", formParamLimit=" + this.getFormParamLimit() + ")";
    }
}
