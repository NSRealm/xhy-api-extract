package com.shy.db.vo;

import java.io.Serializable;
import java.util.List;

/**
 * 通用阶段任务-配置页阶段 VO（GET /admin/stage/list 的 stages 元素）：
 * 阶段基础信息 + 该阶段的任务清单（含"申请表单"标识）。
 */
public class StageTemplateVo implements Serializable {
    /**
     * 阶段定义id（xhy_stage.id）
     */
    private Long id;
    /**
     * 阶段名称
     */
    private String stageName;
    /**
     * 排序号，越小越靠前
     */
    private Integer sort;
    /**
     * 是否为"申请表单"所在阶段：第一个阶段（sort 最小）为 true。
     * 前端据此在该阶段行做「发起活动用」提示。
     */
    private Boolean applyStage = false;
    /**
     * 该阶段下的任务清单（按 sort 升序）
     */
    private List<StageTaskVo> tasks;
    private static final long serialVersionUID = 1L;

    public StageTemplateVo() {
    }

    /**
     * 阶段定义id（xhy_stage.id）
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 阶段名称
     */
    public String getStageName() {
        return this.stageName;
    }

    /**
     * 排序号，越小越靠前
     */
    public Integer getSort() {
        return this.sort;
    }

    /**
     * 是否为"申请表单"所在阶段：第一个阶段（sort 最小）为 true。
     * 前端据此在该阶段行做「发起活动用」提示。
     */
    public Boolean getApplyStage() {
        return this.applyStage;
    }

    /**
     * 该阶段下的任务清单（按 sort 升序）
     */
    public List<StageTaskVo> getTasks() {
        return this.tasks;
    }

    /**
     * 阶段定义id（xhy_stage.id）
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 阶段名称
     */
    public void setStageName(final String stageName) {
        this.stageName = stageName;
    }

    /**
     * 排序号，越小越靠前
     */
    public void setSort(final Integer sort) {
        this.sort = sort;
    }

    /**
     * 是否为"申请表单"所在阶段：第一个阶段（sort 最小）为 true。
     * 前端据此在该阶段行做「发起活动用」提示。
     */
    public void setApplyStage(final Boolean applyStage) {
        this.applyStage = applyStage;
    }

    /**
     * 该阶段下的任务清单（按 sort 升序）
     */
    public void setTasks(final List<StageTaskVo> tasks) {
        this.tasks = tasks;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof StageTemplateVo)) return false;
        final StageTemplateVo other = (StageTemplateVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$sort = this.getSort();
        final Object other$sort = other.getSort();
        if (this$sort == null ? other$sort != null : !this$sort.equals(other$sort)) return false;
        final Object this$applyStage = this.getApplyStage();
        final Object other$applyStage = other.getApplyStage();
        if (this$applyStage == null ? other$applyStage != null : !this$applyStage.equals(other$applyStage)) return false;
        final Object this$stageName = this.getStageName();
        final Object other$stageName = other.getStageName();
        if (this$stageName == null ? other$stageName != null : !this$stageName.equals(other$stageName)) return false;
        final Object this$tasks = this.getTasks();
        final Object other$tasks = other.getTasks();
        if (this$tasks == null ? other$tasks != null : !this$tasks.equals(other$tasks)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof StageTemplateVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $sort = this.getSort();
        result = result * PRIME + ($sort == null ? 43 : $sort.hashCode());
        final Object $applyStage = this.getApplyStage();
        result = result * PRIME + ($applyStage == null ? 43 : $applyStage.hashCode());
        final Object $stageName = this.getStageName();
        result = result * PRIME + ($stageName == null ? 43 : $stageName.hashCode());
        final Object $tasks = this.getTasks();
        result = result * PRIME + ($tasks == null ? 43 : $tasks.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "StageTemplateVo(id=" + this.getId() + ", stageName=" + this.getStageName() + ", sort=" + this.getSort() + ", applyStage=" + this.getApplyStage() + ", tasks=" + this.getTasks() + ")";
    }
}
