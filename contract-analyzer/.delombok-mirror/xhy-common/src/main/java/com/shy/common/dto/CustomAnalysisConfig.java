package com.shy.common.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * 可配置分析组件配置
 * 用于会员看板自定义分析图表
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CustomAnalysisConfig {
    /**
     * 会员类型：1 个人 2 单位
     */
    private Integer memberType;
    /**
     * 分析字段 ID
     */
    private Long fieldId;
    /**
     * 分支机构 ID，0 表示协会
     */
    private Integer branchId;
    /**
     * 展示方式：1 饼图(按比例) 2 柱状图 3 横向柱状图 4 折线图
     */
    private Integer chartDisplay;
    /**
     * 自定义标题
     */
    private String title;

    public CustomAnalysisConfig() {
    }

    /**
     * 会员类型：1 个人 2 单位
     */
    public Integer getMemberType() {
        return this.memberType;
    }

    /**
     * 分析字段 ID
     */
    public Long getFieldId() {
        return this.fieldId;
    }

    /**
     * 分支机构 ID，0 表示协会
     */
    public Integer getBranchId() {
        return this.branchId;
    }

    /**
     * 展示方式：1 饼图(按比例) 2 柱状图 3 横向柱状图 4 折线图
     */
    public Integer getChartDisplay() {
        return this.chartDisplay;
    }

    /**
     * 自定义标题
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 会员类型：1 个人 2 单位
     */
    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    /**
     * 分析字段 ID
     */
    public void setFieldId(final Long fieldId) {
        this.fieldId = fieldId;
    }

    /**
     * 分支机构 ID，0 表示协会
     */
    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    /**
     * 展示方式：1 饼图(按比例) 2 柱状图 3 横向柱状图 4 折线图
     */
    public void setChartDisplay(final Integer chartDisplay) {
        this.chartDisplay = chartDisplay;
    }

    /**
     * 自定义标题
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CustomAnalysisConfig)) return false;
        final CustomAnalysisConfig other = (CustomAnalysisConfig) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$fieldId = this.getFieldId();
        final Object other$fieldId = other.getFieldId();
        if (this$fieldId == null ? other$fieldId != null : !this$fieldId.equals(other$fieldId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$chartDisplay = this.getChartDisplay();
        final Object other$chartDisplay = other.getChartDisplay();
        if (this$chartDisplay == null ? other$chartDisplay != null : !this$chartDisplay.equals(other$chartDisplay)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CustomAnalysisConfig;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $fieldId = this.getFieldId();
        result = result * PRIME + ($fieldId == null ? 43 : $fieldId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $chartDisplay = this.getChartDisplay();
        result = result * PRIME + ($chartDisplay == null ? 43 : $chartDisplay.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CustomAnalysisConfig(memberType=" + this.getMemberType() + ", fieldId=" + this.getFieldId() + ", branchId=" + this.getBranchId() + ", chartDisplay=" + this.getChartDisplay() + ", title=" + this.getTitle() + ")";
    }
}
