package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * 通用阶段任务-实例阶段快照（xhy_stage_instance_stage_snapshot）：创建实例时从阶段定义 xhy_stage 复制
 * （**快照**：活动发起那一刻从阶段定义复制，配置后续改动不影响在途活动，除非显式「同步未走到阶段」）。
 * <p>
 * ref_stage_id 是同步动作的唯一对齐依据（不做名字匹配）：未来阶段（sort &gt; 实例当前阶段 sort）的
 * 改名/排序与新增/删除，都按它对当前配置比对后落地；已过阶段与当前阶段绝不动。
 */
@Table(name = "`xhy_stage_instance_stage_snapshot`")
public class XhyStageInstanceStageSnapshot implements Serializable {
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
     * 阶段流实例id（xhy_stage_instance.id）
     */
    @Column(name = "`instance_id`")
    private Long instanceId;
    /**
     * 溯源：对应的阶段定义id（xhy_stage.id）；"同步未走到阶段"按它对配置，不做名字匹配
     */
    @Column(name = "`ref_stage_id`")
    private Long refStageId;
    /**
     * 阶段名称快照
     */
    @Column(name = "`stage_name`")
    private String stageName;
    /**
     * 排序号快照
     */
    @Column(name = "`sort`")
    private Integer sort;
    /**
     * 阶段状态：0未开始 1进行中 2已完成（StageStageStatusEnum）
     */
    @Column(name = "`status`")
    private Integer status;
    /**
     * 进入该阶段时间
     */
    @Column(name = "`start_time`")
    private Date startTime;
    /**
     * 离开该阶段时间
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

    public XhyStageInstanceStageSnapshot() {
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
     * 阶段流实例id（xhy_stage_instance.id）
     */
    public Long getInstanceId() {
        return this.instanceId;
    }

    /**
     * 溯源：对应的阶段定义id（xhy_stage.id）；"同步未走到阶段"按它对配置，不做名字匹配
     */
    public Long getRefStageId() {
        return this.refStageId;
    }

    /**
     * 阶段名称快照
     */
    public String getStageName() {
        return this.stageName;
    }

    /**
     * 排序号快照
     */
    public Integer getSort() {
        return this.sort;
    }

    /**
     * 阶段状态：0未开始 1进行中 2已完成（StageStageStatusEnum）
     */
    public Integer getStatus() {
        return this.status;
    }

    /**
     * 进入该阶段时间
     */
    public Date getStartTime() {
        return this.startTime;
    }

    /**
     * 离开该阶段时间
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
     * 阶段流实例id（xhy_stage_instance.id）
     */
    public void setInstanceId(final Long instanceId) {
        this.instanceId = instanceId;
    }

    /**
     * 溯源：对应的阶段定义id（xhy_stage.id）；"同步未走到阶段"按它对配置，不做名字匹配
     */
    public void setRefStageId(final Long refStageId) {
        this.refStageId = refStageId;
    }

    /**
     * 阶段名称快照
     */
    public void setStageName(final String stageName) {
        this.stageName = stageName;
    }

    /**
     * 排序号快照
     */
    public void setSort(final Integer sort) {
        this.sort = sort;
    }

    /**
     * 阶段状态：0未开始 1进行中 2已完成（StageStageStatusEnum）
     */
    public void setStatus(final Integer status) {
        this.status = status;
    }

    /**
     * 进入该阶段时间
     */
    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    /**
     * 离开该阶段时间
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
        if (!(o instanceof XhyStageInstanceStageSnapshot)) return false;
        final XhyStageInstanceStageSnapshot other = (XhyStageInstanceStageSnapshot) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$instanceId = this.getInstanceId();
        final Object other$instanceId = other.getInstanceId();
        if (this$instanceId == null ? other$instanceId != null : !this$instanceId.equals(other$instanceId)) return false;
        final Object this$refStageId = this.getRefStageId();
        final Object other$refStageId = other.getRefStageId();
        if (this$refStageId == null ? other$refStageId != null : !this$refStageId.equals(other$refStageId)) return false;
        final Object this$sort = this.getSort();
        final Object other$sort = other.getSort();
        if (this$sort == null ? other$sort != null : !this$sort.equals(other$sort)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$stageName = this.getStageName();
        final Object other$stageName = other.getStageName();
        if (this$stageName == null ? other$stageName != null : !this$stageName.equals(other$stageName)) return false;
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
        return other instanceof XhyStageInstanceStageSnapshot;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $instanceId = this.getInstanceId();
        result = result * PRIME + ($instanceId == null ? 43 : $instanceId.hashCode());
        final Object $refStageId = this.getRefStageId();
        result = result * PRIME + ($refStageId == null ? 43 : $refStageId.hashCode());
        final Object $sort = this.getSort();
        result = result * PRIME + ($sort == null ? 43 : $sort.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $stageName = this.getStageName();
        result = result * PRIME + ($stageName == null ? 43 : $stageName.hashCode());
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
        return "XhyStageInstanceStageSnapshot(id=" + this.getId() + ", shId=" + this.getShId() + ", instanceId=" + this.getInstanceId() + ", refStageId=" + this.getRefStageId() + ", stageName=" + this.getStageName() + ", sort=" + this.getSort() + ", status=" + this.getStatus() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
