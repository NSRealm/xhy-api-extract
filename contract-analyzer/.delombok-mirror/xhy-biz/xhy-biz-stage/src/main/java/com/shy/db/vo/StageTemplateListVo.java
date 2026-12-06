package com.shy.db.vo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 阶段与任务配置查询出参 VO（GET /admin/stage/list 的 data 形状）：{@code {initialized, stages}}。
 * <p>
 * 由通用 Service 直接产出成品（含"是否已初始化"判定），Controller 只做透传，不再拼装 Map。
 */
public class StageTemplateListVo implements Serializable {
    /**
     * 该 shId + bizType 是否已有阶段配置：false 时前端展示"一键生成默认阶段与任务"空态
     */
    private boolean initialized = false;
    /**
     * 阶段与任务配置（按 sort 升序；未初始化时为空列表）
     */
    private List<StageTemplateVo> stages = new ArrayList<>();
    private static final long serialVersionUID = 1L;

    public StageTemplateListVo() {
    }

    /**
     * 该 shId + bizType 是否已有阶段配置：false 时前端展示"一键生成默认阶段与任务"空态
     */
    public boolean isInitialized() {
        return this.initialized;
    }

    /**
     * 阶段与任务配置（按 sort 升序；未初始化时为空列表）
     */
    public List<StageTemplateVo> getStages() {
        return this.stages;
    }

    /**
     * 该 shId + bizType 是否已有阶段配置：false 时前端展示"一键生成默认阶段与任务"空态
     */
    public void setInitialized(final boolean initialized) {
        this.initialized = initialized;
    }

    /**
     * 阶段与任务配置（按 sort 升序；未初始化时为空列表）
     */
    public void setStages(final List<StageTemplateVo> stages) {
        this.stages = stages;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof StageTemplateListVo)) return false;
        final StageTemplateListVo other = (StageTemplateListVo) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.isInitialized() != other.isInitialized()) return false;
        final Object this$stages = this.getStages();
        final Object other$stages = other.getStages();
        if (this$stages == null ? other$stages != null : !this$stages.equals(other$stages)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof StageTemplateListVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + (this.isInitialized() ? 79 : 97);
        final Object $stages = this.getStages();
        result = result * PRIME + ($stages == null ? 43 : $stages.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "StageTemplateListVo(initialized=" + this.isInitialized() + ", stages=" + this.getStages() + ")";
    }
}
