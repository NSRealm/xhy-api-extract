package com.shy.db.vo;

import java.io.Serializable;

/**
 * 活动详情出参（GET /admin/committeeActivity/detail）：
 * activity = 业务字段；stageInstance = 通用实例详情（与 /admin/stage/instance/detail 出参同构：实例 + 阶段条）。
 */
public class CommitteeActivityDetailVo implements Serializable {
    /**
     * 业务字段（活动台账主体）
     */
    private CommitteeActivityVo activity;
    /**
     * 通用阶段流实例详情（通用引擎 StageInstanceService.detail 出参）
     */
    private StageInstanceDetailVo stageInstance;
    private static final long serialVersionUID = 1L;

    public CommitteeActivityDetailVo() {
    }

    /**
     * 业务字段（活动台账主体）
     */
    public CommitteeActivityVo getActivity() {
        return this.activity;
    }

    /**
     * 通用阶段流实例详情（通用引擎 StageInstanceService.detail 出参）
     */
    public StageInstanceDetailVo getStageInstance() {
        return this.stageInstance;
    }

    /**
     * 业务字段（活动台账主体）
     */
    public void setActivity(final CommitteeActivityVo activity) {
        this.activity = activity;
    }

    /**
     * 通用阶段流实例详情（通用引擎 StageInstanceService.detail 出参）
     */
    public void setStageInstance(final StageInstanceDetailVo stageInstance) {
        this.stageInstance = stageInstance;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CommitteeActivityDetailVo)) return false;
        final CommitteeActivityDetailVo other = (CommitteeActivityDetailVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$activity = this.getActivity();
        final Object other$activity = other.getActivity();
        if (this$activity == null ? other$activity != null : !this$activity.equals(other$activity)) return false;
        final Object this$stageInstance = this.getStageInstance();
        final Object other$stageInstance = other.getStageInstance();
        if (this$stageInstance == null ? other$stageInstance != null : !this$stageInstance.equals(other$stageInstance)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CommitteeActivityDetailVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $activity = this.getActivity();
        result = result * PRIME + ($activity == null ? 43 : $activity.hashCode());
        final Object $stageInstance = this.getStageInstance();
        result = result * PRIME + ($stageInstance == null ? 43 : $stageInstance.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CommitteeActivityDetailVo(activity=" + this.getActivity() + ", stageInstance=" + this.getStageInstance() + ")";
    }
}
