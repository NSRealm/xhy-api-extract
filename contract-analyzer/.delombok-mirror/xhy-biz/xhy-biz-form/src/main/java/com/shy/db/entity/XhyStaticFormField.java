package com.shy.db.entity;

import com.shy.common.entity.FormOption;
import com.shy.common.entity.FormParamLimit;
import com.shy.common.mybatis.annotation.JavaType;
import com.shy.common.mybatis.typeHandler.EntityTypeHandler;
import com.shy.common.mybatis.typeHandler.ListTypeHandler;
import tk.mybatis.mapper.annotation.ColumnType;
import javax.persistence.*;
import java.io.Serializable;
import java.util.List;

@Table(name = "`xhy_static_form_field`")
public class XhyStaticFormField implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`field_name`")
    private String fieldName;
    @Column(name = "`field_property`")
    private String fieldProperty;
    @Column(name = "`reg_ex`")
    private String regEx;
    /**
     * @see com.shy.common.enums.FormFieldTypeEnum
     */
    @Column(name = "`param_type`")
    private String paramType;
    /**
     * @see com.shy.common.enums.SubjectEnum
     */
    @Column(name = "`subject_type`")
    private Integer subjectType;
    @Column(name = "`required`")
    private Boolean required;
    @Column(name = "`fixed`")
    private Boolean fixed;
    @Column(name = "`on_show`")
    private Integer onShow;
    @Column(name = "`apply_show`")
    private Integer applyShow;
    @Column(name = "`editable`")
    private Boolean editable;
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    @Column(name = "`options`")
    @ColumnType(typeHandler = ListTypeHandler.class)
    @JavaType(FormOption.class)
    private List<FormOption> option;
    @Column(name = "`param_limit`")
    @ColumnType(typeHandler = EntityTypeHandler.class)
    private FormParamLimit formParamLimit;
    @Column(name = "width")
    private Integer width;
    @Column(name = "tip_msg")
    private String tipMsg;
    private static final long serialVersionUID = 1L;

    public XhyStaticFormField() {
    }

    public Long getId() {
        return this.id;
    }

    public String getFieldName() {
        return this.fieldName;
    }

    public String getFieldProperty() {
        return this.fieldProperty;
    }

    public String getRegEx() {
        return this.regEx;
    }

    /**
     * @see com.shy.common.enums.FormFieldTypeEnum
     */
    public String getParamType() {
        return this.paramType;
    }

    /**
     * @see com.shy.common.enums.SubjectEnum
     */
    public Integer getSubjectType() {
        return this.subjectType;
    }

    public Boolean getRequired() {
        return this.required;
    }

    public Boolean getFixed() {
        return this.fixed;
    }

    public Integer getOnShow() {
        return this.onShow;
    }

    public Integer getApplyShow() {
        return this.applyShow;
    }

    public Boolean getEditable() {
        return this.editable;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public List<FormOption> getOption() {
        return this.option;
    }

    public FormParamLimit getFormParamLimit() {
        return this.formParamLimit;
    }

    public Integer getWidth() {
        return this.width;
    }

    public String getTipMsg() {
        return this.tipMsg;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setFieldName(final String fieldName) {
        this.fieldName = fieldName;
    }

    public void setFieldProperty(final String fieldProperty) {
        this.fieldProperty = fieldProperty;
    }

    public void setRegEx(final String regEx) {
        this.regEx = regEx;
    }

    /**
     * @see com.shy.common.enums.FormFieldTypeEnum
     */
    public void setParamType(final String paramType) {
        this.paramType = paramType;
    }

    /**
     * @see com.shy.common.enums.SubjectEnum
     */
    public void setSubjectType(final Integer subjectType) {
        this.subjectType = subjectType;
    }

    public void setRequired(final Boolean required) {
        this.required = required;
    }

    public void setFixed(final Boolean fixed) {
        this.fixed = fixed;
    }

    public void setOnShow(final Integer onShow) {
        this.onShow = onShow;
    }

    public void setApplyShow(final Integer applyShow) {
        this.applyShow = applyShow;
    }

    public void setEditable(final Boolean editable) {
        this.editable = editable;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setOption(final List<FormOption> option) {
        this.option = option;
    }

    public void setFormParamLimit(final FormParamLimit formParamLimit) {
        this.formParamLimit = formParamLimit;
    }

    public void setWidth(final Integer width) {
        this.width = width;
    }

    public void setTipMsg(final String tipMsg) {
        this.tipMsg = tipMsg;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyStaticFormField)) return false;
        final XhyStaticFormField other = (XhyStaticFormField) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$subjectType = this.getSubjectType();
        final Object other$subjectType = other.getSubjectType();
        if (this$subjectType == null ? other$subjectType != null : !this$subjectType.equals(other$subjectType)) return false;
        final Object this$required = this.getRequired();
        final Object other$required = other.getRequired();
        if (this$required == null ? other$required != null : !this$required.equals(other$required)) return false;
        final Object this$fixed = this.getFixed();
        final Object other$fixed = other.getFixed();
        if (this$fixed == null ? other$fixed != null : !this$fixed.equals(other$fixed)) return false;
        final Object this$onShow = this.getOnShow();
        final Object other$onShow = other.getOnShow();
        if (this$onShow == null ? other$onShow != null : !this$onShow.equals(other$onShow)) return false;
        final Object this$applyShow = this.getApplyShow();
        final Object other$applyShow = other.getApplyShow();
        if (this$applyShow == null ? other$applyShow != null : !this$applyShow.equals(other$applyShow)) return false;
        final Object this$editable = this.getEditable();
        final Object other$editable = other.getEditable();
        if (this$editable == null ? other$editable != null : !this$editable.equals(other$editable)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$width = this.getWidth();
        final Object other$width = other.getWidth();
        if (this$width == null ? other$width != null : !this$width.equals(other$width)) return false;
        final Object this$fieldName = this.getFieldName();
        final Object other$fieldName = other.getFieldName();
        if (this$fieldName == null ? other$fieldName != null : !this$fieldName.equals(other$fieldName)) return false;
        final Object this$fieldProperty = this.getFieldProperty();
        final Object other$fieldProperty = other.getFieldProperty();
        if (this$fieldProperty == null ? other$fieldProperty != null : !this$fieldProperty.equals(other$fieldProperty)) return false;
        final Object this$regEx = this.getRegEx();
        final Object other$regEx = other.getRegEx();
        if (this$regEx == null ? other$regEx != null : !this$regEx.equals(other$regEx)) return false;
        final Object this$paramType = this.getParamType();
        final Object other$paramType = other.getParamType();
        if (this$paramType == null ? other$paramType != null : !this$paramType.equals(other$paramType)) return false;
        final Object this$option = this.getOption();
        final Object other$option = other.getOption();
        if (this$option == null ? other$option != null : !this$option.equals(other$option)) return false;
        final Object this$formParamLimit = this.getFormParamLimit();
        final Object other$formParamLimit = other.getFormParamLimit();
        if (this$formParamLimit == null ? other$formParamLimit != null : !this$formParamLimit.equals(other$formParamLimit)) return false;
        final Object this$tipMsg = this.getTipMsg();
        final Object other$tipMsg = other.getTipMsg();
        if (this$tipMsg == null ? other$tipMsg != null : !this$tipMsg.equals(other$tipMsg)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyStaticFormField;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $subjectType = this.getSubjectType();
        result = result * PRIME + ($subjectType == null ? 43 : $subjectType.hashCode());
        final Object $required = this.getRequired();
        result = result * PRIME + ($required == null ? 43 : $required.hashCode());
        final Object $fixed = this.getFixed();
        result = result * PRIME + ($fixed == null ? 43 : $fixed.hashCode());
        final Object $onShow = this.getOnShow();
        result = result * PRIME + ($onShow == null ? 43 : $onShow.hashCode());
        final Object $applyShow = this.getApplyShow();
        result = result * PRIME + ($applyShow == null ? 43 : $applyShow.hashCode());
        final Object $editable = this.getEditable();
        result = result * PRIME + ($editable == null ? 43 : $editable.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $width = this.getWidth();
        result = result * PRIME + ($width == null ? 43 : $width.hashCode());
        final Object $fieldName = this.getFieldName();
        result = result * PRIME + ($fieldName == null ? 43 : $fieldName.hashCode());
        final Object $fieldProperty = this.getFieldProperty();
        result = result * PRIME + ($fieldProperty == null ? 43 : $fieldProperty.hashCode());
        final Object $regEx = this.getRegEx();
        result = result * PRIME + ($regEx == null ? 43 : $regEx.hashCode());
        final Object $paramType = this.getParamType();
        result = result * PRIME + ($paramType == null ? 43 : $paramType.hashCode());
        final Object $option = this.getOption();
        result = result * PRIME + ($option == null ? 43 : $option.hashCode());
        final Object $formParamLimit = this.getFormParamLimit();
        result = result * PRIME + ($formParamLimit == null ? 43 : $formParamLimit.hashCode());
        final Object $tipMsg = this.getTipMsg();
        result = result * PRIME + ($tipMsg == null ? 43 : $tipMsg.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyStaticFormField(id=" + this.getId() + ", fieldName=" + this.getFieldName() + ", fieldProperty=" + this.getFieldProperty() + ", regEx=" + this.getRegEx() + ", paramType=" + this.getParamType() + ", subjectType=" + this.getSubjectType() + ", required=" + this.getRequired() + ", fixed=" + this.getFixed() + ", onShow=" + this.getOnShow() + ", applyShow=" + this.getApplyShow() + ", editable=" + this.getEditable() + ", sortOrder=" + this.getSortOrder() + ", option=" + this.getOption() + ", formParamLimit=" + this.getFormParamLimit() + ", width=" + this.getWidth() + ", tipMsg=" + this.getTipMsg() + ")";
    }
}
