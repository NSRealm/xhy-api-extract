package com.shy.db.vo;

import java.io.Serializable;

/**
 * 阶段分布统计 VO：某业务类型下，按实例"当前阶段"分组的数量（供阶段节点条展示）。
 * count 通过 resultMap 映射 SQL 的 count(*) 别名。
 */
public class StageCountVo implements Serializable {
    /**
     * 实例阶段id（xhy_stage_instance_stage_snapshot.id）
     */
    private Long stageId;
    /**
     * 阶段名称快照
     */
    private String stageName;
    /**
     * 阶段排序号
     */
    private Integer sort;
    /**
     * 该阶段下的实例数量
     */
    private Integer count;
    private static final long serialVersionUID = 1L;

    public StageCountVo() {
    }

    /**
     * 实例阶段id（xhy_stage_instance_stage_snapshot.id）
     */
    public Long getStageId() {
        return this.stageId;
    }

    /**
     * 阶段名称快照
     */
    public String getStageName() {
        return this.stageName;
    }

    /**
     * 阶段排序号
     */
    public Integer getSort() {
        return this.sort;
    }

    /**
     * 该阶段下的实例数量
     */
    public Integer getCount() {
        return this.count;
    }

    /**
     * 实例阶段id（xhy_stage_instance_stage_snapshot.id）
     */
    public void setStageId(final Long stageId) {
        this.stageId = stageId;
    }

    /**
     * 阶段名称快照
     */
    public void setStageName(final String stageName) {
        this.stageName = stageName;
    }

    /**
     * 阶段排序号
     */
    public void setSort(final Integer sort) {
        this.sort = sort;
    }

    /**
     * 该阶段下的实例数量
     */
    public void setCount(final Integer count) {
        this.count = count;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof StageCountVo)) return false;
        final StageCountVo other = (StageCountVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$stageId = this.getStageId();
        final Object other$stageId = other.getStageId();
        if (this$stageId == null ? other$stageId != null : !this$stageId.equals(other$stageId)) return false;
        final Object this$sort = this.getSort();
        final Object other$sort = other.getSort();
        if (this$sort == null ? other$sort != null : !this$sort.equals(other$sort)) return false;
        final Object this$count = this.getCount();
        final Object other$count = other.getCount();
        if (this$count == null ? other$count != null : !this$count.equals(other$count)) return false;
        final Object this$stageName = this.getStageName();
        final Object other$stageName = other.getStageName();
        if (this$stageName == null ? other$stageName != null : !this$stageName.equals(other$stageName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof StageCountVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $stageId = this.getStageId();
        result = result * PRIME + ($stageId == null ? 43 : $stageId.hashCode());
        final Object $sort = this.getSort();
        result = result * PRIME + ($sort == null ? 43 : $sort.hashCode());
        final Object $count = this.getCount();
        result = result * PRIME + ($count == null ? 43 : $count.hashCode());
        final Object $stageName = this.getStageName();
        result = result * PRIME + ($stageName == null ? 43 : $stageName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "StageCountVo(stageId=" + this.getStageId() + ", stageName=" + this.getStageName() + ", sort=" + this.getSort() + ", count=" + this.getCount() + ")";
    }
}
