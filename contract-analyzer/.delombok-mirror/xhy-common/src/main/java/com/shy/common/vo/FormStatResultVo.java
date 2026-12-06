package com.shy.common.vo;

import com.shy.common.util.CommonUtil;
import java.util.List;

/**
 * @Description 统计类型
 */
public class FormStatResultVo {
    /**
     * 单字段统计时使用的字段 ID
     * <p>联合统计（union_avg / union_sum / union_count）场景下为空，改用 fieldIds
     */
    private String fieldId;
    /**
     * 联合统计使用的多个字段 ID
     * <p>仅在联合统计场景（union_avg / union_sum / union_count）下使用
     */
    private List<String> fieldIds;
    /**
     * 统计类型
     * <p>sum-求和 avg-求平均 count-计数 qoq-环比 incr-增量 max-最大值 min-最小值
     * <p>union_avg-联合平均 union_sum-联合求和 union_count-联合计数
     */
    private String statType;
    /**
     * 结果列名
     * <p>单字段统计由 getResultField() 自动拼接 fieldId_statType
     * <p>联合统计由前端直接传入唯一列名
     */
    private String resultField;
    /**
     * 结果列展示名（联合统计场景下用于前端表头显示）
     * <p>单字段统计无需使用，表头由字段名 + 统计类型拼接
     */
    private String alias;

    public String getResultField() {
        if (CommonUtil.isNotBlank(fieldId)) {
            return fieldId + (CommonUtil.isNotBlank(statType) ? "_" + statType : "");
        } else {
            return resultField;
        }
    }

    public FormStatResultVo() {
    }

    /**
     * 单字段统计时使用的字段 ID
     * <p>联合统计（union_avg / union_sum / union_count）场景下为空，改用 fieldIds
     */
    public String getFieldId() {
        return this.fieldId;
    }

    /**
     * 联合统计使用的多个字段 ID
     * <p>仅在联合统计场景（union_avg / union_sum / union_count）下使用
     */
    public List<String> getFieldIds() {
        return this.fieldIds;
    }

    /**
     * 统计类型
     * <p>sum-求和 avg-求平均 count-计数 qoq-环比 incr-增量 max-最大值 min-最小值
     * <p>union_avg-联合平均 union_sum-联合求和 union_count-联合计数
     */
    public String getStatType() {
        return this.statType;
    }

    /**
     * 结果列展示名（联合统计场景下用于前端表头显示）
     * <p>单字段统计无需使用，表头由字段名 + 统计类型拼接
     */
    public String getAlias() {
        return this.alias;
    }

    /**
     * 单字段统计时使用的字段 ID
     * <p>联合统计（union_avg / union_sum / union_count）场景下为空，改用 fieldIds
     */
    public void setFieldId(final String fieldId) {
        this.fieldId = fieldId;
    }

    /**
     * 联合统计使用的多个字段 ID
     * <p>仅在联合统计场景（union_avg / union_sum / union_count）下使用
     */
    public void setFieldIds(final List<String> fieldIds) {
        this.fieldIds = fieldIds;
    }

    /**
     * 统计类型
     * <p>sum-求和 avg-求平均 count-计数 qoq-环比 incr-增量 max-最大值 min-最小值
     * <p>union_avg-联合平均 union_sum-联合求和 union_count-联合计数
     */
    public void setStatType(final String statType) {
        this.statType = statType;
    }

    /**
     * 结果列名
     * <p>单字段统计由 getResultField() 自动拼接 fieldId_statType
     * <p>联合统计由前端直接传入唯一列名
     */
    public void setResultField(final String resultField) {
        this.resultField = resultField;
    }

    /**
     * 结果列展示名（联合统计场景下用于前端表头显示）
     * <p>单字段统计无需使用，表头由字段名 + 统计类型拼接
     */
    public void setAlias(final String alias) {
        this.alias = alias;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FormStatResultVo)) return false;
        final FormStatResultVo other = (FormStatResultVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$fieldId = this.getFieldId();
        final Object other$fieldId = other.getFieldId();
        if (this$fieldId == null ? other$fieldId != null : !this$fieldId.equals(other$fieldId)) return false;
        final Object this$fieldIds = this.getFieldIds();
        final Object other$fieldIds = other.getFieldIds();
        if (this$fieldIds == null ? other$fieldIds != null : !this$fieldIds.equals(other$fieldIds)) return false;
        final Object this$statType = this.getStatType();
        final Object other$statType = other.getStatType();
        if (this$statType == null ? other$statType != null : !this$statType.equals(other$statType)) return false;
        final Object this$resultField = this.getResultField();
        final Object other$resultField = other.getResultField();
        if (this$resultField == null ? other$resultField != null : !this$resultField.equals(other$resultField)) return false;
        final Object this$alias = this.getAlias();
        final Object other$alias = other.getAlias();
        if (this$alias == null ? other$alias != null : !this$alias.equals(other$alias)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FormStatResultVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $fieldId = this.getFieldId();
        result = result * PRIME + ($fieldId == null ? 43 : $fieldId.hashCode());
        final Object $fieldIds = this.getFieldIds();
        result = result * PRIME + ($fieldIds == null ? 43 : $fieldIds.hashCode());
        final Object $statType = this.getStatType();
        result = result * PRIME + ($statType == null ? 43 : $statType.hashCode());
        final Object $resultField = this.getResultField();
        result = result * PRIME + ($resultField == null ? 43 : $resultField.hashCode());
        final Object $alias = this.getAlias();
        result = result * PRIME + ($alias == null ? 43 : $alias.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FormStatResultVo(fieldId=" + this.getFieldId() + ", fieldIds=" + this.getFieldIds() + ", statType=" + this.getStatType() + ", resultField=" + this.getResultField() + ", alias=" + this.getAlias() + ")";
    }
}
