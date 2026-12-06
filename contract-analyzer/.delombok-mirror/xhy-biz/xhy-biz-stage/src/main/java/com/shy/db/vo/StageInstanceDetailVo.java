package com.shy.db.vo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 通用阶段任务-实例详情 VO（GET /admin/stage/instance/detail 出参）：
 * 实例基础信息 + 阶段列表（每个阶段带必填完成度 requiredDone / requiredTotal）。
 */
public class StageInstanceDetailVo implements Serializable {
    /**
     * 实例信息
     */
    private Instance instance;
    /**
     * 阶段列表（按 sort 升序）
     */
    private List<StageNode> stages = new ArrayList<>();


    /**
     * 实例基础信息：通用侧零业务字段。
     */
    public static class Instance implements Serializable {
        private Long id;
        /**
         * 业务类型（StageBizTypeEnum）
         */
        private Integer bizType;
        /**
         * 数据归属分支：0=总会/不限，>0=具体分支机构
         */
        private Integer ownerBranchId;
        /**
         * 当前阶段（实例阶段id）
         */
        private Long currentStageId;
        /**
         * 当前阶段排序号
         */
        private Integer currentSort;
        /**
         * 实例状态（StageInstanceStateEnum）：1进行中 2已完成
         */
        private Integer state;
        private Date startTime;
        private Date endTime;
        private static final long serialVersionUID = 1L;

        public Instance() {
        }

        public Long getId() {
            return this.id;
        }

        /**
         * 业务类型（StageBizTypeEnum）
         */
        public Integer getBizType() {
            return this.bizType;
        }

        /**
         * 数据归属分支：0=总会/不限，>0=具体分支机构
         */
        public Integer getOwnerBranchId() {
            return this.ownerBranchId;
        }

        /**
         * 当前阶段（实例阶段id）
         */
        public Long getCurrentStageId() {
            return this.currentStageId;
        }

        /**
         * 当前阶段排序号
         */
        public Integer getCurrentSort() {
            return this.currentSort;
        }

        /**
         * 实例状态（StageInstanceStateEnum）：1进行中 2已完成
         */
        public Integer getState() {
            return this.state;
        }

        public Date getStartTime() {
            return this.startTime;
        }

        public Date getEndTime() {
            return this.endTime;
        }

        public void setId(final Long id) {
            this.id = id;
        }

        /**
         * 业务类型（StageBizTypeEnum）
         */
        public void setBizType(final Integer bizType) {
            this.bizType = bizType;
        }

        /**
         * 数据归属分支：0=总会/不限，>0=具体分支机构
         */
        public void setOwnerBranchId(final Integer ownerBranchId) {
            this.ownerBranchId = ownerBranchId;
        }

        /**
         * 当前阶段（实例阶段id）
         */
        public void setCurrentStageId(final Long currentStageId) {
            this.currentStageId = currentStageId;
        }

        /**
         * 当前阶段排序号
         */
        public void setCurrentSort(final Integer currentSort) {
            this.currentSort = currentSort;
        }

        /**
         * 实例状态（StageInstanceStateEnum）：1进行中 2已完成
         */
        public void setState(final Integer state) {
            this.state = state;
        }

        public void setStartTime(final Date startTime) {
            this.startTime = startTime;
        }

        public void setEndTime(final Date endTime) {
            this.endTime = endTime;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof StageInstanceDetailVo.Instance)) return false;
            final StageInstanceDetailVo.Instance other = (StageInstanceDetailVo.Instance) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$id = this.getId();
            final Object other$id = other.getId();
            if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
            final Object this$bizType = this.getBizType();
            final Object other$bizType = other.getBizType();
            if (this$bizType == null ? other$bizType != null : !this$bizType.equals(other$bizType)) return false;
            final Object this$ownerBranchId = this.getOwnerBranchId();
            final Object other$ownerBranchId = other.getOwnerBranchId();
            if (this$ownerBranchId == null ? other$ownerBranchId != null : !this$ownerBranchId.equals(other$ownerBranchId)) return false;
            final Object this$currentStageId = this.getCurrentStageId();
            final Object other$currentStageId = other.getCurrentStageId();
            if (this$currentStageId == null ? other$currentStageId != null : !this$currentStageId.equals(other$currentStageId)) return false;
            final Object this$currentSort = this.getCurrentSort();
            final Object other$currentSort = other.getCurrentSort();
            if (this$currentSort == null ? other$currentSort != null : !this$currentSort.equals(other$currentSort)) return false;
            final Object this$state = this.getState();
            final Object other$state = other.getState();
            if (this$state == null ? other$state != null : !this$state.equals(other$state)) return false;
            final Object this$startTime = this.getStartTime();
            final Object other$startTime = other.getStartTime();
            if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
            final Object this$endTime = this.getEndTime();
            final Object other$endTime = other.getEndTime();
            if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof StageInstanceDetailVo.Instance;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $id = this.getId();
            result = result * PRIME + ($id == null ? 43 : $id.hashCode());
            final Object $bizType = this.getBizType();
            result = result * PRIME + ($bizType == null ? 43 : $bizType.hashCode());
            final Object $ownerBranchId = this.getOwnerBranchId();
            result = result * PRIME + ($ownerBranchId == null ? 43 : $ownerBranchId.hashCode());
            final Object $currentStageId = this.getCurrentStageId();
            result = result * PRIME + ($currentStageId == null ? 43 : $currentStageId.hashCode());
            final Object $currentSort = this.getCurrentSort();
            result = result * PRIME + ($currentSort == null ? 43 : $currentSort.hashCode());
            final Object $state = this.getState();
            result = result * PRIME + ($state == null ? 43 : $state.hashCode());
            final Object $startTime = this.getStartTime();
            result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
            final Object $endTime = this.getEndTime();
            result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "StageInstanceDetailVo.Instance(id=" + this.getId() + ", bizType=" + this.getBizType() + ", ownerBranchId=" + this.getOwnerBranchId() + ", currentStageId=" + this.getCurrentStageId() + ", currentSort=" + this.getCurrentSort() + ", state=" + this.getState() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ")";
        }
    }


    /**
     * 实例阶段节点：必填 x/y 口径 = y 为该阶段"必填任务数"，x 为其中状态"已确认"的任务数。
     */
    public static class StageNode implements Serializable {
        /**
         * 实例阶段id（xhy_stage_instance_stage_snapshot.id）
         */
        private Long id;
        /**
         * 阶段名称快照
         */
        private String stageName;
        /**
         * 排序号快照
         */
        private Integer sort;
        /**
         * 阶段状态（StageStageStatusEnum）：0未开始 1进行中 2已完成
         */
        private Integer status;
        /**
         * 进入该阶段时间
         */
        private Date startTime;
        /**
         * 离开该阶段时间
         */
        private Date endTime;
        /**
         * 该阶段必填任务总数 y
         */
        private Integer requiredTotal = 0;
        /**
         * 该阶段已确认的必填任务数 x
         */
        private Integer requiredDone = 0;
        private static final long serialVersionUID = 1L;

        public StageNode() {
        }

        /**
         * 实例阶段id（xhy_stage_instance_stage_snapshot.id）
         */
        public Long getId() {
            return this.id;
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
         * 阶段状态（StageStageStatusEnum）：0未开始 1进行中 2已完成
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
         * 该阶段必填任务总数 y
         */
        public Integer getRequiredTotal() {
            return this.requiredTotal;
        }

        /**
         * 该阶段已确认的必填任务数 x
         */
        public Integer getRequiredDone() {
            return this.requiredDone;
        }

        /**
         * 实例阶段id（xhy_stage_instance_stage_snapshot.id）
         */
        public void setId(final Long id) {
            this.id = id;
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
         * 阶段状态（StageStageStatusEnum）：0未开始 1进行中 2已完成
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
         * 该阶段必填任务总数 y
         */
        public void setRequiredTotal(final Integer requiredTotal) {
            this.requiredTotal = requiredTotal;
        }

        /**
         * 该阶段已确认的必填任务数 x
         */
        public void setRequiredDone(final Integer requiredDone) {
            this.requiredDone = requiredDone;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof StageInstanceDetailVo.StageNode)) return false;
            final StageInstanceDetailVo.StageNode other = (StageInstanceDetailVo.StageNode) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$id = this.getId();
            final Object other$id = other.getId();
            if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
            final Object this$sort = this.getSort();
            final Object other$sort = other.getSort();
            if (this$sort == null ? other$sort != null : !this$sort.equals(other$sort)) return false;
            final Object this$status = this.getStatus();
            final Object other$status = other.getStatus();
            if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
            final Object this$requiredTotal = this.getRequiredTotal();
            final Object other$requiredTotal = other.getRequiredTotal();
            if (this$requiredTotal == null ? other$requiredTotal != null : !this$requiredTotal.equals(other$requiredTotal)) return false;
            final Object this$requiredDone = this.getRequiredDone();
            final Object other$requiredDone = other.getRequiredDone();
            if (this$requiredDone == null ? other$requiredDone != null : !this$requiredDone.equals(other$requiredDone)) return false;
            final Object this$stageName = this.getStageName();
            final Object other$stageName = other.getStageName();
            if (this$stageName == null ? other$stageName != null : !this$stageName.equals(other$stageName)) return false;
            final Object this$startTime = this.getStartTime();
            final Object other$startTime = other.getStartTime();
            if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
            final Object this$endTime = this.getEndTime();
            final Object other$endTime = other.getEndTime();
            if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof StageInstanceDetailVo.StageNode;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $id = this.getId();
            result = result * PRIME + ($id == null ? 43 : $id.hashCode());
            final Object $sort = this.getSort();
            result = result * PRIME + ($sort == null ? 43 : $sort.hashCode());
            final Object $status = this.getStatus();
            result = result * PRIME + ($status == null ? 43 : $status.hashCode());
            final Object $requiredTotal = this.getRequiredTotal();
            result = result * PRIME + ($requiredTotal == null ? 43 : $requiredTotal.hashCode());
            final Object $requiredDone = this.getRequiredDone();
            result = result * PRIME + ($requiredDone == null ? 43 : $requiredDone.hashCode());
            final Object $stageName = this.getStageName();
            result = result * PRIME + ($stageName == null ? 43 : $stageName.hashCode());
            final Object $startTime = this.getStartTime();
            result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
            final Object $endTime = this.getEndTime();
            result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "StageInstanceDetailVo.StageNode(id=" + this.getId() + ", stageName=" + this.getStageName() + ", sort=" + this.getSort() + ", status=" + this.getStatus() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", requiredTotal=" + this.getRequiredTotal() + ", requiredDone=" + this.getRequiredDone() + ")";
        }
    }

    private static final long serialVersionUID = 1L;

    public StageInstanceDetailVo() {
    }

    /**
     * 实例信息
     */
    public Instance getInstance() {
        return this.instance;
    }

    /**
     * 阶段列表（按 sort 升序）
     */
    public List<StageNode> getStages() {
        return this.stages;
    }

    /**
     * 实例信息
     */
    public void setInstance(final Instance instance) {
        this.instance = instance;
    }

    /**
     * 阶段列表（按 sort 升序）
     */
    public void setStages(final List<StageNode> stages) {
        this.stages = stages;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof StageInstanceDetailVo)) return false;
        final StageInstanceDetailVo other = (StageInstanceDetailVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$instance = this.getInstance();
        final Object other$instance = other.getInstance();
        if (this$instance == null ? other$instance != null : !this$instance.equals(other$instance)) return false;
        final Object this$stages = this.getStages();
        final Object other$stages = other.getStages();
        if (this$stages == null ? other$stages != null : !this$stages.equals(other$stages)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof StageInstanceDetailVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $instance = this.getInstance();
        result = result * PRIME + ($instance == null ? 43 : $instance.hashCode());
        final Object $stages = this.getStages();
        result = result * PRIME + ($stages == null ? 43 : $stages.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "StageInstanceDetailVo(instance=" + this.getInstance() + ", stages=" + this.getStages() + ")";
    }
}
