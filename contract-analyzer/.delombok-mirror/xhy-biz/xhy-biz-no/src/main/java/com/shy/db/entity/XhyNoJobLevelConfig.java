package com.shy.db.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;

@Table(name = "`xhy_no_job_level_config`")
public class XhyNoJobLevelConfig implements Serializable {
    /**
     * 主键自增
     */
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 编号分类ID
     */
    @Column(name = "`tag_id`")
    private Long tagId;
    /**
     * 分支机构id（0=总会）。仅"递增-按分支机构"分段的分支计数行会写非 0 值，
     * 其它维度（会员职级/编号分类）的行保持默认 0。
     */
    @Column(name = "`branch_id`")
    private Integer branchId;
    /**
     * 编号规则的id
     */
    @Column(name = "`no_id`")
    private Integer noId;
    /**
     * 会员等级id
     */
    @Column(name = "`job_level_id`")
    private Integer jobLevelId;
    /**
     * 编号规则中的该职务的默认值
     */
    @Column(name = "`default_value`")
    private String defaultValue;
    /**
     * 编号规则中的该职务的起始值
     */
    @Column(name = "`start_value`")
    private Integer startValue;
    /**
     * 编号规则中的该职务的最大值
     */
    @Column(name = "`max_value`")
    private Integer maxValue;
    /**
     * 编号规则中的该职务的当前值
     */
    @Column(name = "`current_value`")
    private Integer currentValue;
    /**
     * 创建时间
     */
    @Column(name = "`create_time`")
    private Date createTime;
    /**
     * 修改时间
     */
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * 逻辑删除
     */
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 角色等级id 使用role表中的roleCode当做等级，使用roleName和该字段关联
     */
    @Transient
    private String jobLevelName;
    @Transient
    private String tagName;
    private static final long serialVersionUID = 1L;

    public XhyNoJobLevelConfig() {
    }

    /**
     * 主键自增
     */
    public Integer getId() {
        return this.id;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 编号分类ID
     */
    public Long getTagId() {
        return this.tagId;
    }

    /**
     * 分支机构id（0=总会）。仅"递增-按分支机构"分段的分支计数行会写非 0 值，
     * 其它维度（会员职级/编号分类）的行保持默认 0。
     */
    public Integer getBranchId() {
        return this.branchId;
    }

    /**
     * 编号规则的id
     */
    public Integer getNoId() {
        return this.noId;
    }

    /**
     * 会员等级id
     */
    public Integer getJobLevelId() {
        return this.jobLevelId;
    }

    /**
     * 编号规则中的该职务的默认值
     */
    public String getDefaultValue() {
        return this.defaultValue;
    }

    /**
     * 编号规则中的该职务的起始值
     */
    public Integer getStartValue() {
        return this.startValue;
    }

    /**
     * 编号规则中的该职务的最大值
     */
    public Integer getMaxValue() {
        return this.maxValue;
    }

    /**
     * 编号规则中的该职务的当前值
     */
    public Integer getCurrentValue() {
        return this.currentValue;
    }

    /**
     * 创建时间
     */
    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 修改时间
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

    /**
     * 角色等级id 使用role表中的roleCode当做等级，使用roleName和该字段关联
     */
    public String getJobLevelName() {
        return this.jobLevelName;
    }

    public String getTagName() {
        return this.tagName;
    }

    /**
     * 主键自增
     */
    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 编号分类ID
     */
    public void setTagId(final Long tagId) {
        this.tagId = tagId;
    }

    /**
     * 分支机构id（0=总会）。仅"递增-按分支机构"分段的分支计数行会写非 0 值，
     * 其它维度（会员职级/编号分类）的行保持默认 0。
     */
    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    /**
     * 编号规则的id
     */
    public void setNoId(final Integer noId) {
        this.noId = noId;
    }

    /**
     * 会员等级id
     */
    public void setJobLevelId(final Integer jobLevelId) {
        this.jobLevelId = jobLevelId;
    }

    /**
     * 编号规则中的该职务的默认值
     */
    public void setDefaultValue(final String defaultValue) {
        this.defaultValue = defaultValue;
    }

    /**
     * 编号规则中的该职务的起始值
     */
    public void setStartValue(final Integer startValue) {
        this.startValue = startValue;
    }

    /**
     * 编号规则中的该职务的最大值
     */
    public void setMaxValue(final Integer maxValue) {
        this.maxValue = maxValue;
    }

    /**
     * 编号规则中的该职务的当前值
     */
    public void setCurrentValue(final Integer currentValue) {
        this.currentValue = currentValue;
    }

    /**
     * 创建时间
     */
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 修改时间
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

    /**
     * 角色等级id 使用role表中的roleCode当做等级，使用roleName和该字段关联
     */
    public void setJobLevelName(final String jobLevelName) {
        this.jobLevelName = jobLevelName;
    }

    public void setTagName(final String tagName) {
        this.tagName = tagName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyNoJobLevelConfig)) return false;
        final XhyNoJobLevelConfig other = (XhyNoJobLevelConfig) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$tagId = this.getTagId();
        final Object other$tagId = other.getTagId();
        if (this$tagId == null ? other$tagId != null : !this$tagId.equals(other$tagId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$noId = this.getNoId();
        final Object other$noId = other.getNoId();
        if (this$noId == null ? other$noId != null : !this$noId.equals(other$noId)) return false;
        final Object this$jobLevelId = this.getJobLevelId();
        final Object other$jobLevelId = other.getJobLevelId();
        if (this$jobLevelId == null ? other$jobLevelId != null : !this$jobLevelId.equals(other$jobLevelId)) return false;
        final Object this$startValue = this.getStartValue();
        final Object other$startValue = other.getStartValue();
        if (this$startValue == null ? other$startValue != null : !this$startValue.equals(other$startValue)) return false;
        final Object this$maxValue = this.getMaxValue();
        final Object other$maxValue = other.getMaxValue();
        if (this$maxValue == null ? other$maxValue != null : !this$maxValue.equals(other$maxValue)) return false;
        final Object this$currentValue = this.getCurrentValue();
        final Object other$currentValue = other.getCurrentValue();
        if (this$currentValue == null ? other$currentValue != null : !this$currentValue.equals(other$currentValue)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$defaultValue = this.getDefaultValue();
        final Object other$defaultValue = other.getDefaultValue();
        if (this$defaultValue == null ? other$defaultValue != null : !this$defaultValue.equals(other$defaultValue)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$jobLevelName = this.getJobLevelName();
        final Object other$jobLevelName = other.getJobLevelName();
        if (this$jobLevelName == null ? other$jobLevelName != null : !this$jobLevelName.equals(other$jobLevelName)) return false;
        final Object this$tagName = this.getTagName();
        final Object other$tagName = other.getTagName();
        if (this$tagName == null ? other$tagName != null : !this$tagName.equals(other$tagName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyNoJobLevelConfig;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $tagId = this.getTagId();
        result = result * PRIME + ($tagId == null ? 43 : $tagId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $noId = this.getNoId();
        result = result * PRIME + ($noId == null ? 43 : $noId.hashCode());
        final Object $jobLevelId = this.getJobLevelId();
        result = result * PRIME + ($jobLevelId == null ? 43 : $jobLevelId.hashCode());
        final Object $startValue = this.getStartValue();
        result = result * PRIME + ($startValue == null ? 43 : $startValue.hashCode());
        final Object $maxValue = this.getMaxValue();
        result = result * PRIME + ($maxValue == null ? 43 : $maxValue.hashCode());
        final Object $currentValue = this.getCurrentValue();
        result = result * PRIME + ($currentValue == null ? 43 : $currentValue.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $defaultValue = this.getDefaultValue();
        result = result * PRIME + ($defaultValue == null ? 43 : $defaultValue.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $jobLevelName = this.getJobLevelName();
        result = result * PRIME + ($jobLevelName == null ? 43 : $jobLevelName.hashCode());
        final Object $tagName = this.getTagName();
        result = result * PRIME + ($tagName == null ? 43 : $tagName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyNoJobLevelConfig(id=" + this.getId() + ", shId=" + this.getShId() + ", tagId=" + this.getTagId() + ", branchId=" + this.getBranchId() + ", noId=" + this.getNoId() + ", jobLevelId=" + this.getJobLevelId() + ", defaultValue=" + this.getDefaultValue() + ", startValue=" + this.getStartValue() + ", maxValue=" + this.getMaxValue() + ", currentValue=" + this.getCurrentValue() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", jobLevelName=" + this.getJobLevelName() + ", tagName=" + this.getTagName() + ")";
    }
}
