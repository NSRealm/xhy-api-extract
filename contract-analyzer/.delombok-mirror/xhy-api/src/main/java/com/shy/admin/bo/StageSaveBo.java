package com.shy.admin.bo;

import com.shy.db.bo.StageBo;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 阶段配置整单保存入参（POST /admin/stage/save，JSON body）：
 * bizType + 配置归属 + 阶段列表（id 为空 = 新增，非空 = 改名/排序）。
 * <p>
 * 为什么放在 xhy-api：该出参形态只服务本控制器（通用引擎模块只提供 id 维度的
 * {@code StageTemplateService.saveStages(shId, bizType, configOwnerId, stages)}），
 * 元素结构沿用通用模块的 {@link StageBo}（校验注解随之复用）。
 */
public class StageSaveBo implements Serializable {
    /**
     * 业务类型（StageBizTypeEnum）：1 专委会活动
     */
    @NotNull(message = "bizType不能为空！")
    private Integer bizType;
    /**
     * 配置归属id（通用引擎的中性维度；专委会活动 = 申报主题 id）。
     * 选填：不传按 0（未分归属）处理，兼容未分主题的历史调用。
     */
    private Long configOwnerId;
    /**
     * 整单阶段列表
     */
    @Valid
    @NotNull(message = "阶段配置不能为空！")
    private List<StageBo> stages;
    private static final long serialVersionUID = 1L;

    public StageSaveBo() {
    }

    /**
     * 业务类型（StageBizTypeEnum）：1 专委会活动
     */
    public Integer getBizType() {
        return this.bizType;
    }

    /**
     * 配置归属id（通用引擎的中性维度；专委会活动 = 申报主题 id）。
     * 选填：不传按 0（未分归属）处理，兼容未分主题的历史调用。
     */
    public Long getConfigOwnerId() {
        return this.configOwnerId;
    }

    /**
     * 整单阶段列表
     */
    public List<StageBo> getStages() {
        return this.stages;
    }

    /**
     * 业务类型（StageBizTypeEnum）：1 专委会活动
     */
    public void setBizType(final Integer bizType) {
        this.bizType = bizType;
    }

    /**
     * 配置归属id（通用引擎的中性维度；专委会活动 = 申报主题 id）。
     * 选填：不传按 0（未分归属）处理，兼容未分主题的历史调用。
     */
    public void setConfigOwnerId(final Long configOwnerId) {
        this.configOwnerId = configOwnerId;
    }

    /**
     * 整单阶段列表
     */
    public void setStages(final List<StageBo> stages) {
        this.stages = stages;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof StageSaveBo)) return false;
        final StageSaveBo other = (StageSaveBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$bizType = this.getBizType();
        final Object other$bizType = other.getBizType();
        if (this$bizType == null ? other$bizType != null : !this$bizType.equals(other$bizType)) return false;
        final Object this$configOwnerId = this.getConfigOwnerId();
        final Object other$configOwnerId = other.getConfigOwnerId();
        if (this$configOwnerId == null ? other$configOwnerId != null : !this$configOwnerId.equals(other$configOwnerId)) return false;
        final Object this$stages = this.getStages();
        final Object other$stages = other.getStages();
        if (this$stages == null ? other$stages != null : !this$stages.equals(other$stages)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof StageSaveBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $bizType = this.getBizType();
        result = result * PRIME + ($bizType == null ? 43 : $bizType.hashCode());
        final Object $configOwnerId = this.getConfigOwnerId();
        result = result * PRIME + ($configOwnerId == null ? 43 : $configOwnerId.hashCode());
        final Object $stages = this.getStages();
        result = result * PRIME + ($stages == null ? 43 : $stages.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "StageSaveBo(bizType=" + this.getBizType() + ", configOwnerId=" + this.getConfigOwnerId() + ", stages=" + this.getStages() + ")";
    }
}
