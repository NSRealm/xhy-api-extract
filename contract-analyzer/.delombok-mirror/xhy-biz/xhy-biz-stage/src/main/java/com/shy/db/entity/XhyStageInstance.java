package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * 通用阶段任务-阶段流实例（xhy_stage_instance）：一个业务对象一条，业务侧表持本表 id。
 * owner_branch_id 是数据归属维度（0=总会/不限），config_owner_id 是**配置归属**（建实例时用的那套配置），
 * 通用侧不感知任何业务字段。
 * <p>
 * 为什么实例要存配置归属：在途实例的「同步未走到阶段」要按它当初用的那套配置比对；
 * 只按 bizType 取配置会在"同一 bizType 多套配置"时取错，导致把 A 主题的在途实例按 B 主题的阶段对齐。
 */
@Table(name = "`xhy_stage_instance`")
public class XhyStageInstance implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /**
     * 协会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 业务类型（StageBizTypeEnum）：1 专委会活动
     */
    @Column(name = "`biz_type`")
    private Integer bizType;
    /**
     * 配置归属id（建实例时用的配置；专委会活动 = 申报主题 id；0 = 未分归属）
     */
    @Column(name = "`config_owner_id`")
    private Long configOwnerId;
    /**
     * 数据归属：>0 分支机构身份（取值同登录身份 adminBranch）；0 表示总会/不限
     */
    @Column(name = "`owner_branch_id`")
    private Integer ownerBranchId;
    /**
     * 实例创建人用户id
     */
    @Column(name = "`create_user_id`")
    private Long createUserId;
    /**
     * 当前阶段（xhy_stage_instance_stage_snapshot.id）
     */
    @Column(name = "`current_stage_id`")
    private Long currentStageId;
    /**
     * 当前阶段排序号（冗余，用于判断是否最后一个阶段）
     */
    @Column(name = "`current_sort`")
    private Integer currentSort;
    /**
     * 实例状态：1进行中 2已完成（StageInstanceStateEnum）
     */
    @Column(name = "`state`")
    private Integer state;
    /**
     * 开始时间
     */
    @Column(name = "`start_time`")
    private Date startTime;
    /**
     * 完成时间
     */
    @Column(name = "`end_time`")
    private Date endTime;
    /**
     * 逻辑删除
     */
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    private static final long serialVersionUID = 1L;

    public XhyStageInstance() {
    }

    public Long getId() {
        return this.id;
    }

    /**
     * 协会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 业务类型（StageBizTypeEnum）：1 专委会活动
     */
    public Integer getBizType() {
        return this.bizType;
    }

    /**
     * 配置归属id（建实例时用的配置；专委会活动 = 申报主题 id；0 = 未分归属）
     */
    public Long getConfigOwnerId() {
        return this.configOwnerId;
    }

    /**
     * 数据归属：>0 分支机构身份（取值同登录身份 adminBranch）；0 表示总会/不限
     */
    public Integer getOwnerBranchId() {
        return this.ownerBranchId;
    }

    /**
     * 实例创建人用户id
     */
    public Long getCreateUserId() {
        return this.createUserId;
    }

    /**
     * 当前阶段（xhy_stage_instance_stage_snapshot.id）
     */
    public Long getCurrentStageId() {
        return this.currentStageId;
    }

    /**
     * 当前阶段排序号（冗余，用于判断是否最后一个阶段）
     */
    public Integer getCurrentSort() {
        return this.currentSort;
    }

    /**
     * 实例状态：1进行中 2已完成（StageInstanceStateEnum）
     */
    public Integer getState() {
        return this.state;
    }

    /**
     * 开始时间
     */
    public Date getStartTime() {
        return this.startTime;
    }

    /**
     * 完成时间
     */
    public Date getEndTime() {
        return this.endTime;
    }

    /**
     * 逻辑删除
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 协会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 业务类型（StageBizTypeEnum）：1 专委会活动
     */
    public void setBizType(final Integer bizType) {
        this.bizType = bizType;
    }

    /**
     * 配置归属id（建实例时用的配置；专委会活动 = 申报主题 id；0 = 未分归属）
     */
    public void setConfigOwnerId(final Long configOwnerId) {
        this.configOwnerId = configOwnerId;
    }

    /**
     * 数据归属：>0 分支机构身份（取值同登录身份 adminBranch）；0 表示总会/不限
     */
    public void setOwnerBranchId(final Integer ownerBranchId) {
        this.ownerBranchId = ownerBranchId;
    }

    /**
     * 实例创建人用户id
     */
    public void setCreateUserId(final Long createUserId) {
        this.createUserId = createUserId;
    }

    /**
     * 当前阶段（xhy_stage_instance_stage_snapshot.id）
     */
    public void setCurrentStageId(final Long currentStageId) {
        this.currentStageId = currentStageId;
    }

    /**
     * 当前阶段排序号（冗余，用于判断是否最后一个阶段）
     */
    public void setCurrentSort(final Integer currentSort) {
        this.currentSort = currentSort;
    }

    /**
     * 实例状态：1进行中 2已完成（StageInstanceStateEnum）
     */
    public void setState(final Integer state) {
        this.state = state;
    }

    /**
     * 开始时间
     */
    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    /**
     * 完成时间
     */
    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    /**
     * 逻辑删除
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyStageInstance)) return false;
        final XhyStageInstance other = (XhyStageInstance) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$bizType = this.getBizType();
        final Object other$bizType = other.getBizType();
        if (this$bizType == null ? other$bizType != null : !this$bizType.equals(other$bizType)) return false;
        final Object this$configOwnerId = this.getConfigOwnerId();
        final Object other$configOwnerId = other.getConfigOwnerId();
        if (this$configOwnerId == null ? other$configOwnerId != null : !this$configOwnerId.equals(other$configOwnerId)) return false;
        final Object this$ownerBranchId = this.getOwnerBranchId();
        final Object other$ownerBranchId = other.getOwnerBranchId();
        if (this$ownerBranchId == null ? other$ownerBranchId != null : !this$ownerBranchId.equals(other$ownerBranchId)) return false;
        final Object this$createUserId = this.getCreateUserId();
        final Object other$createUserId = other.getCreateUserId();
        if (this$createUserId == null ? other$createUserId != null : !this$createUserId.equals(other$createUserId)) return false;
        final Object this$currentStageId = this.getCurrentStageId();
        final Object other$currentStageId = other.getCurrentStageId();
        if (this$currentStageId == null ? other$currentStageId != null : !this$currentStageId.equals(other$currentStageId)) return false;
        final Object this$currentSort = this.getCurrentSort();
        final Object other$currentSort = other.getCurrentSort();
        if (this$currentSort == null ? other$currentSort != null : !this$currentSort.equals(other$currentSort)) return false;
        final Object this$state = this.getState();
        final Object other$state = other.getState();
        if (this$state == null ? other$state != null : !this$state.equals(other$state)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyStageInstance;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $bizType = this.getBizType();
        result = result * PRIME + ($bizType == null ? 43 : $bizType.hashCode());
        final Object $configOwnerId = this.getConfigOwnerId();
        result = result * PRIME + ($configOwnerId == null ? 43 : $configOwnerId.hashCode());
        final Object $ownerBranchId = this.getOwnerBranchId();
        result = result * PRIME + ($ownerBranchId == null ? 43 : $ownerBranchId.hashCode());
        final Object $createUserId = this.getCreateUserId();
        result = result * PRIME + ($createUserId == null ? 43 : $createUserId.hashCode());
        final Object $currentStageId = this.getCurrentStageId();
        result = result * PRIME + ($currentStageId == null ? 43 : $currentStageId.hashCode());
        final Object $currentSort = this.getCurrentSort();
        result = result * PRIME + ($currentSort == null ? 43 : $currentSort.hashCode());
        final Object $state = this.getState();
        result = result * PRIME + ($state == null ? 43 : $state.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyStageInstance(id=" + this.getId() + ", shId=" + this.getShId() + ", bizType=" + this.getBizType() + ", configOwnerId=" + this.getConfigOwnerId() + ", ownerBranchId=" + this.getOwnerBranchId() + ", createUserId=" + this.getCreateUserId() + ", currentStageId=" + this.getCurrentStageId() + ", currentSort=" + this.getCurrentSort() + ", state=" + this.getState() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
