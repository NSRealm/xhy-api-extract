package com.shy.db.entity;

import com.shy.common.dto.TenantShIdBody;
import com.shy.common.entity.NoRuleOptionValue;
import com.shy.common.itfc.HasSort;
import com.shy.common.mybatis.annotation.JavaType;
import com.shy.common.mybatis.typeHandler.ListTypeHandler;
import tk.mybatis.mapper.annotation.ColumnType;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Table(name = "`xhy_no_rule`")
public class XhyNoRule implements Serializable, HasSort<Integer>, TenantShIdBody {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`subject_id`")
    private Long subjectId;
    /**
     * @see com.shy.common.enums.NoTypeEnum
     */
    @Column(name = "`no_rule_type`")
    private Integer noRuleType;
    /**
     * @see com.shy.common.enums.XhyNoEnum
     */
    @Column(name = "`type`")
    private Integer type;
    /**
     * 片段名称
     */
    @Column(name = "`frag_name`")
    private String fragName;
    /**
     * 长度
     */
    @Column(name = "`length`")
    private Integer length;
    /**
     * 默认值
     */
    @Column(name = "`default_value`")
    private String defaultValue;
    /**
     * 起始值
     */
    @Column(name = "`start_value`")
    private Integer startValue;
    @Column(name = "option_values")
    @ColumnType(typeHandler = ListTypeHandler.class)
    @JavaType(NoRuleOptionValue.class)
    private List<NoRuleOptionValue> optionValues;
    /**
     * 当前值
     */
    @Column(name = "`current_value`")
    private Integer currentValue;
    /**
     * 变量名
     */
    @Column(name = "`variable`")
    private String variable;
    /**
     * 排序号，编号按照排序号的顺序累加
     */
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    /**
     * 是否启用（预留）
     */
    @Column(name = "`open`")
    private Boolean open;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 会员编号规则的职务规则列表 （变量-会员职务时候 需要这个列表 给每个等级依次设置其实质）
     */
    @Transient
    private List<XhyNoJobLevelConfig> noJobLevelConfigList;
    private static final long serialVersionUID = 1L;

    public XhyNoRule() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    /**
     * @see com.shy.common.enums.NoTypeEnum
     */
    public Integer getNoRuleType() {
        return this.noRuleType;
    }

    /**
     * @see com.shy.common.enums.XhyNoEnum
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 片段名称
     */
    public String getFragName() {
        return this.fragName;
    }

    /**
     * 长度
     */
    public Integer getLength() {
        return this.length;
    }

    /**
     * 默认值
     */
    public String getDefaultValue() {
        return this.defaultValue;
    }

    /**
     * 起始值
     */
    public Integer getStartValue() {
        return this.startValue;
    }

    public List<NoRuleOptionValue> getOptionValues() {
        return this.optionValues;
    }

    /**
     * 当前值
     */
    public Integer getCurrentValue() {
        return this.currentValue;
    }

    /**
     * 变量名
     */
    public String getVariable() {
        return this.variable;
    }

    /**
     * 排序号，编号按照排序号的顺序累加
     */
    public Integer getSortOrder() {
        return this.sortOrder;
    }

    /**
     * 是否启用（预留）
     */
    public Boolean getOpen() {
        return this.open;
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

    /**
     * 会员编号规则的职务规则列表 （变量-会员职务时候 需要这个列表 给每个等级依次设置其实质）
     */
    public List<XhyNoJobLevelConfig> getNoJobLevelConfigList() {
        return this.noJobLevelConfigList;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    /**
     * @see com.shy.common.enums.NoTypeEnum
     */
    public void setNoRuleType(final Integer noRuleType) {
        this.noRuleType = noRuleType;
    }

    /**
     * @see com.shy.common.enums.XhyNoEnum
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 片段名称
     */
    public void setFragName(final String fragName) {
        this.fragName = fragName;
    }

    /**
     * 长度
     */
    public void setLength(final Integer length) {
        this.length = length;
    }

    /**
     * 默认值
     */
    public void setDefaultValue(final String defaultValue) {
        this.defaultValue = defaultValue;
    }

    /**
     * 起始值
     */
    public void setStartValue(final Integer startValue) {
        this.startValue = startValue;
    }

    public void setOptionValues(final List<NoRuleOptionValue> optionValues) {
        this.optionValues = optionValues;
    }

    /**
     * 当前值
     */
    public void setCurrentValue(final Integer currentValue) {
        this.currentValue = currentValue;
    }

    /**
     * 变量名
     */
    public void setVariable(final String variable) {
        this.variable = variable;
    }

    /**
     * 排序号，编号按照排序号的顺序累加
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 是否启用（预留）
     */
    public void setOpen(final Boolean open) {
        this.open = open;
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

    /**
     * 会员编号规则的职务规则列表 （变量-会员职务时候 需要这个列表 给每个等级依次设置其实质）
     */
    public void setNoJobLevelConfigList(final List<XhyNoJobLevelConfig> noJobLevelConfigList) {
        this.noJobLevelConfigList = noJobLevelConfigList;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyNoRule)) return false;
        final XhyNoRule other = (XhyNoRule) o;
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
        final Object this$noRuleType = this.getNoRuleType();
        final Object other$noRuleType = other.getNoRuleType();
        if (this$noRuleType == null ? other$noRuleType != null : !this$noRuleType.equals(other$noRuleType)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$length = this.getLength();
        final Object other$length = other.getLength();
        if (this$length == null ? other$length != null : !this$length.equals(other$length)) return false;
        final Object this$startValue = this.getStartValue();
        final Object other$startValue = other.getStartValue();
        if (this$startValue == null ? other$startValue != null : !this$startValue.equals(other$startValue)) return false;
        final Object this$currentValue = this.getCurrentValue();
        final Object other$currentValue = other.getCurrentValue();
        if (this$currentValue == null ? other$currentValue != null : !this$currentValue.equals(other$currentValue)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$open = this.getOpen();
        final Object other$open = other.getOpen();
        if (this$open == null ? other$open != null : !this$open.equals(other$open)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$fragName = this.getFragName();
        final Object other$fragName = other.getFragName();
        if (this$fragName == null ? other$fragName != null : !this$fragName.equals(other$fragName)) return false;
        final Object this$defaultValue = this.getDefaultValue();
        final Object other$defaultValue = other.getDefaultValue();
        if (this$defaultValue == null ? other$defaultValue != null : !this$defaultValue.equals(other$defaultValue)) return false;
        final Object this$optionValues = this.getOptionValues();
        final Object other$optionValues = other.getOptionValues();
        if (this$optionValues == null ? other$optionValues != null : !this$optionValues.equals(other$optionValues)) return false;
        final Object this$variable = this.getVariable();
        final Object other$variable = other.getVariable();
        if (this$variable == null ? other$variable != null : !this$variable.equals(other$variable)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$noJobLevelConfigList = this.getNoJobLevelConfigList();
        final Object other$noJobLevelConfigList = other.getNoJobLevelConfigList();
        if (this$noJobLevelConfigList == null ? other$noJobLevelConfigList != null : !this$noJobLevelConfigList.equals(other$noJobLevelConfigList)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyNoRule;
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
        final Object $noRuleType = this.getNoRuleType();
        result = result * PRIME + ($noRuleType == null ? 43 : $noRuleType.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $length = this.getLength();
        result = result * PRIME + ($length == null ? 43 : $length.hashCode());
        final Object $startValue = this.getStartValue();
        result = result * PRIME + ($startValue == null ? 43 : $startValue.hashCode());
        final Object $currentValue = this.getCurrentValue();
        result = result * PRIME + ($currentValue == null ? 43 : $currentValue.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $open = this.getOpen();
        result = result * PRIME + ($open == null ? 43 : $open.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $fragName = this.getFragName();
        result = result * PRIME + ($fragName == null ? 43 : $fragName.hashCode());
        final Object $defaultValue = this.getDefaultValue();
        result = result * PRIME + ($defaultValue == null ? 43 : $defaultValue.hashCode());
        final Object $optionValues = this.getOptionValues();
        result = result * PRIME + ($optionValues == null ? 43 : $optionValues.hashCode());
        final Object $variable = this.getVariable();
        result = result * PRIME + ($variable == null ? 43 : $variable.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $noJobLevelConfigList = this.getNoJobLevelConfigList();
        result = result * PRIME + ($noJobLevelConfigList == null ? 43 : $noJobLevelConfigList.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyNoRule(id=" + this.getId() + ", shId=" + this.getShId() + ", subjectId=" + this.getSubjectId() + ", noRuleType=" + this.getNoRuleType() + ", type=" + this.getType() + ", fragName=" + this.getFragName() + ", length=" + this.getLength() + ", defaultValue=" + this.getDefaultValue() + ", startValue=" + this.getStartValue() + ", optionValues=" + this.getOptionValues() + ", currentValue=" + this.getCurrentValue() + ", variable=" + this.getVariable() + ", sortOrder=" + this.getSortOrder() + ", open=" + this.getOpen() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", noJobLevelConfigList=" + this.getNoJobLevelConfigList() + ")";
    }
}
