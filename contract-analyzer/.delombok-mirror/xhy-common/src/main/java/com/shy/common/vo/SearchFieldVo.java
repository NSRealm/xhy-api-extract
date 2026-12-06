package com.shy.common.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.entity.FormOption;
import com.shy.common.entity.FormParamLimit;
import com.shy.common.enums.FormFieldTypeEnum;
import java.util.List;

/**
 * @author lxl
 * @Description
 * @createTime 2023年09月25日 11:57:00
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class SearchFieldVo {
    /**
     * 默认字段的常量id
     */
    private Long staticFieldId;
    private Long fieldId;
    @JsonIgnore
    private Long formId;
    private String fieldName;
    private String fieldProperty;
    /**
     * 是否支持模糊查询
     */
    private Boolean canVague;
    /**
     * 是否是下拉选择
     */
    private boolean select;
    /**
     * 是否是区域选择
     */
    private boolean region;
    /**
     * 是否是业务字段
     */
    private boolean isBiz;
    /**
     * 输入的关键字
     */
    private String keyword;
    /**
     * 选项id
     */
    private String optionId;
    /**
     * 多选条件的选项id列表；同一字段内按任一选项命中
     */
    private List<String> optionIds;
    /**
     * 字段类型
     * @see FormFieldTypeEnum
     */
    private String paramType;
    private Integer sortOrder;
    private String idxName;
    /**
     * 日期类型的字段选择的时区间
     */
    private String startTime;
    private String endTime;
    private FormParamLimit formParamLimit;
    private List<FormOption> options;
    private String bzType;

    public String getIdxName() {
        return sortOrder == null ? null : "k" + sortOrder;
    }

    public void fromField(FormFieldBo formField) {
        this.setFieldName(formField.getFieldName());
        this.setParamType(formField.getParamType());
        this.setFieldProperty(formField.getFieldProperty());
        this.setFieldId(formField.getId());
        this.setFormId(formField.getFormId());
        this.setOptions(formField.getOption());
        this.setFormParamLimit(formField.getFormParamLimit());
        this.setBzType(formField.getBzType());
        this.setCanVague(FormFieldTypeEnum.canVague(formField.getParamType()));
        if (formField.getRefId() != null && formField.getRefId() > 0) {
            this.setFieldId(formField.getRefId());
        }
    }

    public boolean isCanVague() {
        return canVague != null && canVague;
    }

    @JsonIgnore
    public boolean hasSearchValue() {
        if (keyword != null && !keyword.trim().isEmpty()) {
            return true;
        }
        if (optionId != null && !optionId.trim().isEmpty()) {
            return true;
        }
        return optionIds != null && optionIds.stream().anyMatch(id -> id != null && !id.trim().isEmpty());
    }

    public SearchFieldVo() {
    }

    /**
     * 默认字段的常量id
     */
    public Long getStaticFieldId() {
        return this.staticFieldId;
    }

    public Long getFieldId() {
        return this.fieldId;
    }

    public Long getFormId() {
        return this.formId;
    }

    public String getFieldName() {
        return this.fieldName;
    }

    public String getFieldProperty() {
        return this.fieldProperty;
    }

    /**
     * 是否支持模糊查询
     */
    public Boolean getCanVague() {
        return this.canVague;
    }

    /**
     * 是否是下拉选择
     */
    public boolean isSelect() {
        return this.select;
    }

    /**
     * 是否是区域选择
     */
    public boolean isRegion() {
        return this.region;
    }

    /**
     * 是否是业务字段
     */
    public boolean isBiz() {
        return this.isBiz;
    }

    /**
     * 输入的关键字
     */
    public String getKeyword() {
        return this.keyword;
    }

    /**
     * 选项id
     */
    public String getOptionId() {
        return this.optionId;
    }

    /**
     * 多选条件的选项id列表；同一字段内按任一选项命中
     */
    public List<String> getOptionIds() {
        return this.optionIds;
    }

    /**
     * 字段类型
     * @see FormFieldTypeEnum
     */
    public String getParamType() {
        return this.paramType;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    /**
     * 日期类型的字段选择的时区间
     */
    public String getStartTime() {
        return this.startTime;
    }

    public String getEndTime() {
        return this.endTime;
    }

    public FormParamLimit getFormParamLimit() {
        return this.formParamLimit;
    }

    public List<FormOption> getOptions() {
        return this.options;
    }

    public String getBzType() {
        return this.bzType;
    }

    /**
     * 默认字段的常量id
     */
    public void setStaticFieldId(final Long staticFieldId) {
        this.staticFieldId = staticFieldId;
    }

    public void setFieldId(final Long fieldId) {
        this.fieldId = fieldId;
    }

    @JsonIgnore
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setFieldName(final String fieldName) {
        this.fieldName = fieldName;
    }

    public void setFieldProperty(final String fieldProperty) {
        this.fieldProperty = fieldProperty;
    }

    /**
     * 是否支持模糊查询
     */
    public void setCanVague(final Boolean canVague) {
        this.canVague = canVague;
    }

    /**
     * 是否是下拉选择
     */
    public void setSelect(final boolean select) {
        this.select = select;
    }

    /**
     * 是否是区域选择
     */
    public void setRegion(final boolean region) {
        this.region = region;
    }

    /**
     * 是否是业务字段
     */
    public void setBiz(final boolean isBiz) {
        this.isBiz = isBiz;
    }

    /**
     * 输入的关键字
     */
    public void setKeyword(final String keyword) {
        this.keyword = keyword;
    }

    /**
     * 选项id
     */
    public void setOptionId(final String optionId) {
        this.optionId = optionId;
    }

    /**
     * 多选条件的选项id列表；同一字段内按任一选项命中
     */
    public void setOptionIds(final List<String> optionIds) {
        this.optionIds = optionIds;
    }

    /**
     * 字段类型
     * @see FormFieldTypeEnum
     */
    public void setParamType(final String paramType) {
        this.paramType = paramType;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setIdxName(final String idxName) {
        this.idxName = idxName;
    }

    /**
     * 日期类型的字段选择的时区间
     */
    public void setStartTime(final String startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final String endTime) {
        this.endTime = endTime;
    }

    public void setFormParamLimit(final FormParamLimit formParamLimit) {
        this.formParamLimit = formParamLimit;
    }

    public void setOptions(final List<FormOption> options) {
        this.options = options;
    }

    public void setBzType(final String bzType) {
        this.bzType = bzType;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SearchFieldVo)) return false;
        final SearchFieldVo other = (SearchFieldVo) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.isSelect() != other.isSelect()) return false;
        if (this.isRegion() != other.isRegion()) return false;
        if (this.isBiz() != other.isBiz()) return false;
        final Object this$staticFieldId = this.getStaticFieldId();
        final Object other$staticFieldId = other.getStaticFieldId();
        if (this$staticFieldId == null ? other$staticFieldId != null : !this$staticFieldId.equals(other$staticFieldId)) return false;
        final Object this$fieldId = this.getFieldId();
        final Object other$fieldId = other.getFieldId();
        if (this$fieldId == null ? other$fieldId != null : !this$fieldId.equals(other$fieldId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$canVague = this.getCanVague();
        final Object other$canVague = other.getCanVague();
        if (this$canVague == null ? other$canVague != null : !this$canVague.equals(other$canVague)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$fieldName = this.getFieldName();
        final Object other$fieldName = other.getFieldName();
        if (this$fieldName == null ? other$fieldName != null : !this$fieldName.equals(other$fieldName)) return false;
        final Object this$fieldProperty = this.getFieldProperty();
        final Object other$fieldProperty = other.getFieldProperty();
        if (this$fieldProperty == null ? other$fieldProperty != null : !this$fieldProperty.equals(other$fieldProperty)) return false;
        final Object this$keyword = this.getKeyword();
        final Object other$keyword = other.getKeyword();
        if (this$keyword == null ? other$keyword != null : !this$keyword.equals(other$keyword)) return false;
        final Object this$optionId = this.getOptionId();
        final Object other$optionId = other.getOptionId();
        if (this$optionId == null ? other$optionId != null : !this$optionId.equals(other$optionId)) return false;
        final Object this$optionIds = this.getOptionIds();
        final Object other$optionIds = other.getOptionIds();
        if (this$optionIds == null ? other$optionIds != null : !this$optionIds.equals(other$optionIds)) return false;
        final Object this$paramType = this.getParamType();
        final Object other$paramType = other.getParamType();
        if (this$paramType == null ? other$paramType != null : !this$paramType.equals(other$paramType)) return false;
        final Object this$idxName = this.getIdxName();
        final Object other$idxName = other.getIdxName();
        if (this$idxName == null ? other$idxName != null : !this$idxName.equals(other$idxName)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$formParamLimit = this.getFormParamLimit();
        final Object other$formParamLimit = other.getFormParamLimit();
        if (this$formParamLimit == null ? other$formParamLimit != null : !this$formParamLimit.equals(other$formParamLimit)) return false;
        final Object this$options = this.getOptions();
        final Object other$options = other.getOptions();
        if (this$options == null ? other$options != null : !this$options.equals(other$options)) return false;
        final Object this$bzType = this.getBzType();
        final Object other$bzType = other.getBzType();
        if (this$bzType == null ? other$bzType != null : !this$bzType.equals(other$bzType)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SearchFieldVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + (this.isSelect() ? 79 : 97);
        result = result * PRIME + (this.isRegion() ? 79 : 97);
        result = result * PRIME + (this.isBiz() ? 79 : 97);
        final Object $staticFieldId = this.getStaticFieldId();
        result = result * PRIME + ($staticFieldId == null ? 43 : $staticFieldId.hashCode());
        final Object $fieldId = this.getFieldId();
        result = result * PRIME + ($fieldId == null ? 43 : $fieldId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $canVague = this.getCanVague();
        result = result * PRIME + ($canVague == null ? 43 : $canVague.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $fieldName = this.getFieldName();
        result = result * PRIME + ($fieldName == null ? 43 : $fieldName.hashCode());
        final Object $fieldProperty = this.getFieldProperty();
        result = result * PRIME + ($fieldProperty == null ? 43 : $fieldProperty.hashCode());
        final Object $keyword = this.getKeyword();
        result = result * PRIME + ($keyword == null ? 43 : $keyword.hashCode());
        final Object $optionId = this.getOptionId();
        result = result * PRIME + ($optionId == null ? 43 : $optionId.hashCode());
        final Object $optionIds = this.getOptionIds();
        result = result * PRIME + ($optionIds == null ? 43 : $optionIds.hashCode());
        final Object $paramType = this.getParamType();
        result = result * PRIME + ($paramType == null ? 43 : $paramType.hashCode());
        final Object $idxName = this.getIdxName();
        result = result * PRIME + ($idxName == null ? 43 : $idxName.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $formParamLimit = this.getFormParamLimit();
        result = result * PRIME + ($formParamLimit == null ? 43 : $formParamLimit.hashCode());
        final Object $options = this.getOptions();
        result = result * PRIME + ($options == null ? 43 : $options.hashCode());
        final Object $bzType = this.getBzType();
        result = result * PRIME + ($bzType == null ? 43 : $bzType.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SearchFieldVo(staticFieldId=" + this.getStaticFieldId() + ", fieldId=" + this.getFieldId() + ", formId=" + this.getFormId() + ", fieldName=" + this.getFieldName() + ", fieldProperty=" + this.getFieldProperty() + ", canVague=" + this.getCanVague() + ", select=" + this.isSelect() + ", region=" + this.isRegion() + ", isBiz=" + this.isBiz() + ", keyword=" + this.getKeyword() + ", optionId=" + this.getOptionId() + ", optionIds=" + this.getOptionIds() + ", paramType=" + this.getParamType() + ", sortOrder=" + this.getSortOrder() + ", idxName=" + this.getIdxName() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", formParamLimit=" + this.getFormParamLimit() + ", options=" + this.getOptions() + ", bzType=" + this.getBzType() + ")";
    }
}
