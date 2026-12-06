package com.shy.db.entity;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.mybatis.annotation.JavaType;
import com.shy.common.mybatis.typeHandler.EntityTypeHandler;
import com.shy.common.mybatis.typeHandler.ListTypeHandler;
import com.shy.common.vo.FormStatResultVo;
import com.shy.common.vo.SearchFieldVo;
import com.shy.common.vo.SortVo;
import com.shy.db.bo.ChartBo;
import tk.mybatis.mapper.annotation.ColumnType;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Table(name = "`xhy_form_stat`")
public class XhyFormStat implements Serializable {
    private static final long serialVersionUID = 1L;
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`form_id`")
    private Long formId;
    /**
     * 统计名称
     */
    @Column(name = "`stat_name`")
    private String statName;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * 筛选条件
     */
    @Column(name = "`search_Fields`")
    @ColumnType(typeHandler = ListTypeHandler.class)
    @JavaType(SearchFieldVo.class)
    private List<SearchFieldVo> searchFields;
    /**
     * 分组字段
     */
    @Column(name = "`group_Fields`")
    @ColumnType(typeHandler = ListTypeHandler.class)
    @JavaType(String.class)
    private List<String> groupFields;
    /**
     * 统计结果字段配置 求和  求平均
     */
    @Column(name = "`result_field_config`")
    @ColumnType(typeHandler = ListTypeHandler.class)
    @JavaType(FormStatResultVo.class)
    private List<FormStatResultVo> resultFieldConfig;
    /**
     * 二次统计字段配置  同比 环比
     */
    @Column(name = "`second_stat_config`")
    @ColumnType(typeHandler = ListTypeHandler.class)
    @JavaType(FormStatResultVo.class)
    private List<FormStatResultVo> secondStatConfig;
    /**
     * 联合统计字段配置  联合平均 联合求和 联合计数
     * <p>对多个数值字段的原始数据做整体（加权）聚合，执行独立 SQL，按分组字段 merge 到主结果
     */
    @Column(name = "`union_stat_config`")
    @ColumnType(typeHandler = ListTypeHandler.class)
    @JavaType(FormStatResultVo.class)
    private List<FormStatResultVo> unionStatConfig;
    /**
     * 排序字段配置
     */
    @Column(name = "`sort_config`")
    @ColumnType(typeHandler = ListTypeHandler.class)
    @JavaType(SortVo.class)
    private List<SortVo> sortConfig;
    @Column(name = "`chart_config`")
    @ColumnType(typeHandler = EntityTypeHandler.class)
    @JavaType(ChartBo.class)
    private ChartBo chartConfig;
    @Transient
    private List<String> statFields;

    public List<String> getStatFields() {
        return CollUtil.isNotEmpty(resultFieldConfig) ? resultFieldConfig.stream().map(FormStatResultVo::getFieldId).distinct().collect(Collectors.toList()) : null;
    }

    public XhyFormStat() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getFormId() {
        return this.formId;
    }

    /**
     * 统计名称
     */
    public String getStatName() {
        return this.statName;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 筛选条件
     */
    public List<SearchFieldVo> getSearchFields() {
        return this.searchFields;
    }

    /**
     * 分组字段
     */
    public List<String> getGroupFields() {
        return this.groupFields;
    }

    /**
     * 统计结果字段配置 求和  求平均
     */
    public List<FormStatResultVo> getResultFieldConfig() {
        return this.resultFieldConfig;
    }

    /**
     * 二次统计字段配置  同比 环比
     */
    public List<FormStatResultVo> getSecondStatConfig() {
        return this.secondStatConfig;
    }

    /**
     * 联合统计字段配置  联合平均 联合求和 联合计数
     * <p>对多个数值字段的原始数据做整体（加权）聚合，执行独立 SQL，按分组字段 merge 到主结果
     */
    public List<FormStatResultVo> getUnionStatConfig() {
        return this.unionStatConfig;
    }

    /**
     * 排序字段配置
     */
    public List<SortVo> getSortConfig() {
        return this.sortConfig;
    }

    public ChartBo getChartConfig() {
        return this.chartConfig;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 统计名称
     */
    public void setStatName(final String statName) {
        this.statName = statName;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 筛选条件
     */
    public void setSearchFields(final List<SearchFieldVo> searchFields) {
        this.searchFields = searchFields;
    }

    /**
     * 分组字段
     */
    public void setGroupFields(final List<String> groupFields) {
        this.groupFields = groupFields;
    }

    /**
     * 统计结果字段配置 求和  求平均
     */
    public void setResultFieldConfig(final List<FormStatResultVo> resultFieldConfig) {
        this.resultFieldConfig = resultFieldConfig;
    }

    /**
     * 二次统计字段配置  同比 环比
     */
    public void setSecondStatConfig(final List<FormStatResultVo> secondStatConfig) {
        this.secondStatConfig = secondStatConfig;
    }

    /**
     * 联合统计字段配置  联合平均 联合求和 联合计数
     * <p>对多个数值字段的原始数据做整体（加权）聚合，执行独立 SQL，按分组字段 merge 到主结果
     */
    public void setUnionStatConfig(final List<FormStatResultVo> unionStatConfig) {
        this.unionStatConfig = unionStatConfig;
    }

    /**
     * 排序字段配置
     */
    public void setSortConfig(final List<SortVo> sortConfig) {
        this.sortConfig = sortConfig;
    }

    public void setChartConfig(final ChartBo chartConfig) {
        this.chartConfig = chartConfig;
    }

    public void setStatFields(final List<String> statFields) {
        this.statFields = statFields;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyFormStat)) return false;
        final XhyFormStat other = (XhyFormStat) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$statName = this.getStatName();
        final Object other$statName = other.getStatName();
        if (this$statName == null ? other$statName != null : !this$statName.equals(other$statName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$searchFields = this.getSearchFields();
        final Object other$searchFields = other.getSearchFields();
        if (this$searchFields == null ? other$searchFields != null : !this$searchFields.equals(other$searchFields)) return false;
        final Object this$groupFields = this.getGroupFields();
        final Object other$groupFields = other.getGroupFields();
        if (this$groupFields == null ? other$groupFields != null : !this$groupFields.equals(other$groupFields)) return false;
        final Object this$resultFieldConfig = this.getResultFieldConfig();
        final Object other$resultFieldConfig = other.getResultFieldConfig();
        if (this$resultFieldConfig == null ? other$resultFieldConfig != null : !this$resultFieldConfig.equals(other$resultFieldConfig)) return false;
        final Object this$secondStatConfig = this.getSecondStatConfig();
        final Object other$secondStatConfig = other.getSecondStatConfig();
        if (this$secondStatConfig == null ? other$secondStatConfig != null : !this$secondStatConfig.equals(other$secondStatConfig)) return false;
        final Object this$unionStatConfig = this.getUnionStatConfig();
        final Object other$unionStatConfig = other.getUnionStatConfig();
        if (this$unionStatConfig == null ? other$unionStatConfig != null : !this$unionStatConfig.equals(other$unionStatConfig)) return false;
        final Object this$sortConfig = this.getSortConfig();
        final Object other$sortConfig = other.getSortConfig();
        if (this$sortConfig == null ? other$sortConfig != null : !this$sortConfig.equals(other$sortConfig)) return false;
        final Object this$chartConfig = this.getChartConfig();
        final Object other$chartConfig = other.getChartConfig();
        if (this$chartConfig == null ? other$chartConfig != null : !this$chartConfig.equals(other$chartConfig)) return false;
        final Object this$statFields = this.getStatFields();
        final Object other$statFields = other.getStatFields();
        if (this$statFields == null ? other$statFields != null : !this$statFields.equals(other$statFields)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyFormStat;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $statName = this.getStatName();
        result = result * PRIME + ($statName == null ? 43 : $statName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $searchFields = this.getSearchFields();
        result = result * PRIME + ($searchFields == null ? 43 : $searchFields.hashCode());
        final Object $groupFields = this.getGroupFields();
        result = result * PRIME + ($groupFields == null ? 43 : $groupFields.hashCode());
        final Object $resultFieldConfig = this.getResultFieldConfig();
        result = result * PRIME + ($resultFieldConfig == null ? 43 : $resultFieldConfig.hashCode());
        final Object $secondStatConfig = this.getSecondStatConfig();
        result = result * PRIME + ($secondStatConfig == null ? 43 : $secondStatConfig.hashCode());
        final Object $unionStatConfig = this.getUnionStatConfig();
        result = result * PRIME + ($unionStatConfig == null ? 43 : $unionStatConfig.hashCode());
        final Object $sortConfig = this.getSortConfig();
        result = result * PRIME + ($sortConfig == null ? 43 : $sortConfig.hashCode());
        final Object $chartConfig = this.getChartConfig();
        result = result * PRIME + ($chartConfig == null ? 43 : $chartConfig.hashCode());
        final Object $statFields = this.getStatFields();
        result = result * PRIME + ($statFields == null ? 43 : $statFields.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyFormStat(id=" + this.getId() + ", shId=" + this.getShId() + ", formId=" + this.getFormId() + ", statName=" + this.getStatName() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", searchFields=" + this.getSearchFields() + ", groupFields=" + this.getGroupFields() + ", resultFieldConfig=" + this.getResultFieldConfig() + ", secondStatConfig=" + this.getSecondStatConfig() + ", unionStatConfig=" + this.getUnionStatConfig() + ", sortConfig=" + this.getSortConfig() + ", chartConfig=" + this.getChartConfig() + ", statFields=" + this.getStatFields() + ")";
    }
}
