package com.shy.common.dto;

import com.shy.common.entity.FormParamLimit;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author lxl
 * @Description 表单页信息
 * @createTime 2026年03月31日 18:14:00
 */
public class SimpleFieldInfo {
    @NotNull(message = "id can\'t be null")
    private Long id;
    /**
     * 字段名
     */
    @NotBlank(message = "fieldName can\'t be null")
    private String fieldName;
    /**
     * 字段类型
     */
    @NotBlank(message = "paramType can\'t be null")
    private String paramType;
    /**
     * 字段选项
     */
    private List<String> options;
    /**
     * 提示信息
     */
    private String tipMsg;
    /**
     * 详细说明
     */
    private String fullTips;
    /**
     * 子表单类型时需传入，修改单个字段时无需传入
     */
    private List<SimpleFieldInfo> nestedFields;
    /**
     * 业务类型：score-评审打分；auditResultType-评审结果；auditRemark-评审意见；auditCompany-审核单位；空-无
     */
    private String bzType;
    /**
     * 计分方式（bzType=score 时生效）：1-加分 2-减分（整题统一，加分从数值范围下限起算、减分从上限起算）
     */
    private Integer scoreCalcType;
    /**
     * 得分上限（selectMoreTile 平铺复选打分字段）
     */
    private Double scoreLimit;
    /**
     * 数值范围下限（打分字段），空则不限制
     */
    private Double scoreMin;
    /**
     * 数值范围上限（打分字段），空则不限制
     */
    private Double scoreMax;
    /**
     * 选项是否可输入数量（selectMoreTile 平铺复选打分字段，计分按「分/项」）
     */
    private Boolean selectWithNum;
    private Boolean required;
    /**
     * 选项分值：与 options 按索引一一对应（radio/select/selectMore/selectMoreTile 打分字段）；
     * 长度不足时对应选项不带分值；减分字段传入绝对值
     */
    private List<Double> optionScores;

    /**
     * 组装打分字段扩展参数（数值范围/选项可输入数量）；无打分扩展参数时返回 null
     */
    public FormParamLimit toFormParamLimit() {
        if (scoreMin == null && scoreMax == null && !Boolean.TRUE.equals(selectWithNum)) {
            return null;
        }
        FormParamLimit limit = new FormParamLimit();
        limit.setScoreMin(scoreMin);
        limit.setScoreMax(scoreMax);
        limit.setSelectWithNum(selectWithNum);
        return limit;
    }

    public SimpleFieldInfo() {
    }

    public Long getId() {
        return this.id;
    }

    /**
     * 字段名
     */
    public String getFieldName() {
        return this.fieldName;
    }

    /**
     * 字段类型
     */
    public String getParamType() {
        return this.paramType;
    }

    /**
     * 字段选项
     */
    public List<String> getOptions() {
        return this.options;
    }

    /**
     * 提示信息
     */
    public String getTipMsg() {
        return this.tipMsg;
    }

    /**
     * 详细说明
     */
    public String getFullTips() {
        return this.fullTips;
    }

    /**
     * 子表单类型时需传入，修改单个字段时无需传入
     */
    public List<SimpleFieldInfo> getNestedFields() {
        return this.nestedFields;
    }

    /**
     * 业务类型：score-评审打分；auditResultType-评审结果；auditRemark-评审意见；auditCompany-审核单位；空-无
     */
    public String getBzType() {
        return this.bzType;
    }

    /**
     * 计分方式（bzType=score 时生效）：1-加分 2-减分（整题统一，加分从数值范围下限起算、减分从上限起算）
     */
    public Integer getScoreCalcType() {
        return this.scoreCalcType;
    }

    /**
     * 得分上限（selectMoreTile 平铺复选打分字段）
     */
    public Double getScoreLimit() {
        return this.scoreLimit;
    }

    /**
     * 数值范围下限（打分字段），空则不限制
     */
    public Double getScoreMin() {
        return this.scoreMin;
    }

    /**
     * 数值范围上限（打分字段），空则不限制
     */
    public Double getScoreMax() {
        return this.scoreMax;
    }

    /**
     * 选项是否可输入数量（selectMoreTile 平铺复选打分字段，计分按「分/项」）
     */
    public Boolean getSelectWithNum() {
        return this.selectWithNum;
    }

    public Boolean getRequired() {
        return this.required;
    }

    /**
     * 选项分值：与 options 按索引一一对应（radio/select/selectMore/selectMoreTile 打分字段）；
     * 长度不足时对应选项不带分值；减分字段传入绝对值
     */
    public List<Double> getOptionScores() {
        return this.optionScores;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 字段名
     */
    public void setFieldName(final String fieldName) {
        this.fieldName = fieldName;
    }

    /**
     * 字段类型
     */
    public void setParamType(final String paramType) {
        this.paramType = paramType;
    }

    /**
     * 字段选项
     */
    public void setOptions(final List<String> options) {
        this.options = options;
    }

    /**
     * 提示信息
     */
    public void setTipMsg(final String tipMsg) {
        this.tipMsg = tipMsg;
    }

    /**
     * 详细说明
     */
    public void setFullTips(final String fullTips) {
        this.fullTips = fullTips;
    }

    /**
     * 子表单类型时需传入，修改单个字段时无需传入
     */
    public void setNestedFields(final List<SimpleFieldInfo> nestedFields) {
        this.nestedFields = nestedFields;
    }

    /**
     * 业务类型：score-评审打分；auditResultType-评审结果；auditRemark-评审意见；auditCompany-审核单位；空-无
     */
    public void setBzType(final String bzType) {
        this.bzType = bzType;
    }

    /**
     * 计分方式（bzType=score 时生效）：1-加分 2-减分（整题统一，加分从数值范围下限起算、减分从上限起算）
     */
    public void setScoreCalcType(final Integer scoreCalcType) {
        this.scoreCalcType = scoreCalcType;
    }

    /**
     * 得分上限（selectMoreTile 平铺复选打分字段）
     */
    public void setScoreLimit(final Double scoreLimit) {
        this.scoreLimit = scoreLimit;
    }

    /**
     * 数值范围下限（打分字段），空则不限制
     */
    public void setScoreMin(final Double scoreMin) {
        this.scoreMin = scoreMin;
    }

    /**
     * 数值范围上限（打分字段），空则不限制
     */
    public void setScoreMax(final Double scoreMax) {
        this.scoreMax = scoreMax;
    }

    /**
     * 选项是否可输入数量（selectMoreTile 平铺复选打分字段，计分按「分/项」）
     */
    public void setSelectWithNum(final Boolean selectWithNum) {
        this.selectWithNum = selectWithNum;
    }

    public void setRequired(final Boolean required) {
        this.required = required;
    }

    /**
     * 选项分值：与 options 按索引一一对应（radio/select/selectMore/selectMoreTile 打分字段）；
     * 长度不足时对应选项不带分值；减分字段传入绝对值
     */
    public void setOptionScores(final List<Double> optionScores) {
        this.optionScores = optionScores;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SimpleFieldInfo)) return false;
        final SimpleFieldInfo other = (SimpleFieldInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$scoreCalcType = this.getScoreCalcType();
        final Object other$scoreCalcType = other.getScoreCalcType();
        if (this$scoreCalcType == null ? other$scoreCalcType != null : !this$scoreCalcType.equals(other$scoreCalcType)) return false;
        final Object this$scoreLimit = this.getScoreLimit();
        final Object other$scoreLimit = other.getScoreLimit();
        if (this$scoreLimit == null ? other$scoreLimit != null : !this$scoreLimit.equals(other$scoreLimit)) return false;
        final Object this$scoreMin = this.getScoreMin();
        final Object other$scoreMin = other.getScoreMin();
        if (this$scoreMin == null ? other$scoreMin != null : !this$scoreMin.equals(other$scoreMin)) return false;
        final Object this$scoreMax = this.getScoreMax();
        final Object other$scoreMax = other.getScoreMax();
        if (this$scoreMax == null ? other$scoreMax != null : !this$scoreMax.equals(other$scoreMax)) return false;
        final Object this$selectWithNum = this.getSelectWithNum();
        final Object other$selectWithNum = other.getSelectWithNum();
        if (this$selectWithNum == null ? other$selectWithNum != null : !this$selectWithNum.equals(other$selectWithNum)) return false;
        final Object this$required = this.getRequired();
        final Object other$required = other.getRequired();
        if (this$required == null ? other$required != null : !this$required.equals(other$required)) return false;
        final Object this$fieldName = this.getFieldName();
        final Object other$fieldName = other.getFieldName();
        if (this$fieldName == null ? other$fieldName != null : !this$fieldName.equals(other$fieldName)) return false;
        final Object this$paramType = this.getParamType();
        final Object other$paramType = other.getParamType();
        if (this$paramType == null ? other$paramType != null : !this$paramType.equals(other$paramType)) return false;
        final Object this$options = this.getOptions();
        final Object other$options = other.getOptions();
        if (this$options == null ? other$options != null : !this$options.equals(other$options)) return false;
        final Object this$tipMsg = this.getTipMsg();
        final Object other$tipMsg = other.getTipMsg();
        if (this$tipMsg == null ? other$tipMsg != null : !this$tipMsg.equals(other$tipMsg)) return false;
        final Object this$fullTips = this.getFullTips();
        final Object other$fullTips = other.getFullTips();
        if (this$fullTips == null ? other$fullTips != null : !this$fullTips.equals(other$fullTips)) return false;
        final Object this$nestedFields = this.getNestedFields();
        final Object other$nestedFields = other.getNestedFields();
        if (this$nestedFields == null ? other$nestedFields != null : !this$nestedFields.equals(other$nestedFields)) return false;
        final Object this$bzType = this.getBzType();
        final Object other$bzType = other.getBzType();
        if (this$bzType == null ? other$bzType != null : !this$bzType.equals(other$bzType)) return false;
        final Object this$optionScores = this.getOptionScores();
        final Object other$optionScores = other.getOptionScores();
        if (this$optionScores == null ? other$optionScores != null : !this$optionScores.equals(other$optionScores)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SimpleFieldInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $scoreCalcType = this.getScoreCalcType();
        result = result * PRIME + ($scoreCalcType == null ? 43 : $scoreCalcType.hashCode());
        final Object $scoreLimit = this.getScoreLimit();
        result = result * PRIME + ($scoreLimit == null ? 43 : $scoreLimit.hashCode());
        final Object $scoreMin = this.getScoreMin();
        result = result * PRIME + ($scoreMin == null ? 43 : $scoreMin.hashCode());
        final Object $scoreMax = this.getScoreMax();
        result = result * PRIME + ($scoreMax == null ? 43 : $scoreMax.hashCode());
        final Object $selectWithNum = this.getSelectWithNum();
        result = result * PRIME + ($selectWithNum == null ? 43 : $selectWithNum.hashCode());
        final Object $required = this.getRequired();
        result = result * PRIME + ($required == null ? 43 : $required.hashCode());
        final Object $fieldName = this.getFieldName();
        result = result * PRIME + ($fieldName == null ? 43 : $fieldName.hashCode());
        final Object $paramType = this.getParamType();
        result = result * PRIME + ($paramType == null ? 43 : $paramType.hashCode());
        final Object $options = this.getOptions();
        result = result * PRIME + ($options == null ? 43 : $options.hashCode());
        final Object $tipMsg = this.getTipMsg();
        result = result * PRIME + ($tipMsg == null ? 43 : $tipMsg.hashCode());
        final Object $fullTips = this.getFullTips();
        result = result * PRIME + ($fullTips == null ? 43 : $fullTips.hashCode());
        final Object $nestedFields = this.getNestedFields();
        result = result * PRIME + ($nestedFields == null ? 43 : $nestedFields.hashCode());
        final Object $bzType = this.getBzType();
        result = result * PRIME + ($bzType == null ? 43 : $bzType.hashCode());
        final Object $optionScores = this.getOptionScores();
        result = result * PRIME + ($optionScores == null ? 43 : $optionScores.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SimpleFieldInfo(id=" + this.getId() + ", fieldName=" + this.getFieldName() + ", paramType=" + this.getParamType() + ", options=" + this.getOptions() + ", tipMsg=" + this.getTipMsg() + ", fullTips=" + this.getFullTips() + ", nestedFields=" + this.getNestedFields() + ", bzType=" + this.getBzType() + ", scoreCalcType=" + this.getScoreCalcType() + ", scoreLimit=" + this.getScoreLimit() + ", scoreMin=" + this.getScoreMin() + ", scoreMax=" + this.getScoreMax() + ", selectWithNum=" + this.getSelectWithNum() + ", required=" + this.getRequired() + ", optionScores=" + this.getOptionScores() + ")";
    }
}
