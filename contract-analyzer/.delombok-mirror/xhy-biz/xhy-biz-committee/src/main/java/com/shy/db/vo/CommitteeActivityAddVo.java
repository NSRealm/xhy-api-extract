package com.shy.db.vo;

import java.io.Serializable;

/**
 * 发起活动出参（POST /admin/committeeActivity/add）：业务主体 + 通用阶段流实例 + 申请表单首条提交记录。
 * 三者由同一事务写入，前端据此跳转台账/详情。
 */
public class CommitteeActivityAddVo implements Serializable {
    /**
     * 活动id（xhy_committee_activity.id）
     */
    private Long activityId;
    /**
     * 通用阶段流实例id（xhy_stage_instance.id）
     */
    private Long stageInstanceId;
    /**
     * 申请表单首条提交记录id（xhy_stage_task_submit.id，也是表单答案的 recordId）
     */
    private Long recordId;
    private static final long serialVersionUID = 1L;

    public CommitteeActivityAddVo() {
    }

    /**
     * 活动id（xhy_committee_activity.id）
     */
    public Long getActivityId() {
        return this.activityId;
    }

    /**
     * 通用阶段流实例id（xhy_stage_instance.id）
     */
    public Long getStageInstanceId() {
        return this.stageInstanceId;
    }

    /**
     * 申请表单首条提交记录id（xhy_stage_task_submit.id，也是表单答案的 recordId）
     */
    public Long getRecordId() {
        return this.recordId;
    }

    /**
     * 活动id（xhy_committee_activity.id）
     */
    public void setActivityId(final Long activityId) {
        this.activityId = activityId;
    }

    /**
     * 通用阶段流实例id（xhy_stage_instance.id）
     */
    public void setStageInstanceId(final Long stageInstanceId) {
        this.stageInstanceId = stageInstanceId;
    }

    /**
     * 申请表单首条提交记录id（xhy_stage_task_submit.id，也是表单答案的 recordId）
     */
    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CommitteeActivityAddVo)) return false;
        final CommitteeActivityAddVo other = (CommitteeActivityAddVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$activityId = this.getActivityId();
        final Object other$activityId = other.getActivityId();
        if (this$activityId == null ? other$activityId != null : !this$activityId.equals(other$activityId)) return false;
        final Object this$stageInstanceId = this.getStageInstanceId();
        final Object other$stageInstanceId = other.getStageInstanceId();
        if (this$stageInstanceId == null ? other$stageInstanceId != null : !this$stageInstanceId.equals(other$stageInstanceId)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CommitteeActivityAddVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $activityId = this.getActivityId();
        result = result * PRIME + ($activityId == null ? 43 : $activityId.hashCode());
        final Object $stageInstanceId = this.getStageInstanceId();
        result = result * PRIME + ($stageInstanceId == null ? 43 : $stageInstanceId.hashCode());
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CommitteeActivityAddVo(activityId=" + this.getActivityId() + ", stageInstanceId=" + this.getStageInstanceId() + ", recordId=" + this.getRecordId() + ")";
    }
}
