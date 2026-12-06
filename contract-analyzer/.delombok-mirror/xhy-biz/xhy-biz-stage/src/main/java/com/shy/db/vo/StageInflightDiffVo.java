package com.shy.db.vo;

import java.io.Serializable;

/**
 * 通用阶段任务-在途活动未同步数量 VO（GET /admin/stage/inflightDiff 出参）：
 * 供阶段任务配置页保存后提示"当前有 N 个在途活动仍按旧配置推进（可进入活动详情同步）"。
 */
public class StageInflightDiffVo implements Serializable {
    /**
     * 在途（state=1 进行中）实例总数（本租户 + 该业务类型 + 未删除）
     */
    private Integer inflightCount = 0;
    /**
     * 其中"未来阶段/任务与当前配置不一致"的实例数（> 0 时前端才提示）
     */
    private Integer inconsistentCount = 0;
    private static final long serialVersionUID = 1L;

    public StageInflightDiffVo() {
    }

    /**
     * 在途（state=1 进行中）实例总数（本租户 + 该业务类型 + 未删除）
     */
    public Integer getInflightCount() {
        return this.inflightCount;
    }

    /**
     * 其中"未来阶段/任务与当前配置不一致"的实例数（> 0 时前端才提示）
     */
    public Integer getInconsistentCount() {
        return this.inconsistentCount;
    }

    /**
     * 在途（state=1 进行中）实例总数（本租户 + 该业务类型 + 未删除）
     */
    public void setInflightCount(final Integer inflightCount) {
        this.inflightCount = inflightCount;
    }

    /**
     * 其中"未来阶段/任务与当前配置不一致"的实例数（> 0 时前端才提示）
     */
    public void setInconsistentCount(final Integer inconsistentCount) {
        this.inconsistentCount = inconsistentCount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof StageInflightDiffVo)) return false;
        final StageInflightDiffVo other = (StageInflightDiffVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$inflightCount = this.getInflightCount();
        final Object other$inflightCount = other.getInflightCount();
        if (this$inflightCount == null ? other$inflightCount != null : !this$inflightCount.equals(other$inflightCount)) return false;
        final Object this$inconsistentCount = this.getInconsistentCount();
        final Object other$inconsistentCount = other.getInconsistentCount();
        if (this$inconsistentCount == null ? other$inconsistentCount != null : !this$inconsistentCount.equals(other$inconsistentCount)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof StageInflightDiffVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $inflightCount = this.getInflightCount();
        result = result * PRIME + ($inflightCount == null ? 43 : $inflightCount.hashCode());
        final Object $inconsistentCount = this.getInconsistentCount();
        result = result * PRIME + ($inconsistentCount == null ? 43 : $inconsistentCount.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "StageInflightDiffVo(inflightCount=" + this.getInflightCount() + ", inconsistentCount=" + this.getInconsistentCount() + ")";
    }
}
