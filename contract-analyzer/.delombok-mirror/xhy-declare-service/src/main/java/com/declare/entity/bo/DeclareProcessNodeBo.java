package com.declare.entity.bo;

import com.shy.common.process.ProcessNodeBo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;

/**
 * 申报用流程节点对象 增强原接口
 * @author ：ZhaoYuhao
 * @date   ：2025/11/14 16:19
 */
public class DeclareProcessNodeBo extends ProcessNodeBo implements Serializable {
    @Schema(description = "流程关联的项目申报id")
    private Long declareId;
    @Schema(description = "节点关联的模板信息")
    private DeclareProcessTemplateBo declareTemplateBo;

    public DeclareProcessNodeBo() {
    }

    public Long getDeclareId() {
        return this.declareId;
    }

    public DeclareProcessTemplateBo getDeclareTemplateBo() {
        return this.declareTemplateBo;
    }

    public void setDeclareId(final Long declareId) {
        this.declareId = declareId;
    }

    public void setDeclareTemplateBo(final DeclareProcessTemplateBo declareTemplateBo) {
        this.declareTemplateBo = declareTemplateBo;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DeclareProcessNodeBo)) return false;
        final DeclareProcessNodeBo other = (DeclareProcessNodeBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$declareId = this.getDeclareId();
        final Object other$declareId = other.getDeclareId();
        if (this$declareId == null ? other$declareId != null : !this$declareId.equals(other$declareId)) return false;
        final Object this$declareTemplateBo = this.getDeclareTemplateBo();
        final Object other$declareTemplateBo = other.getDeclareTemplateBo();
        if (this$declareTemplateBo == null ? other$declareTemplateBo != null : !this$declareTemplateBo.equals(other$declareTemplateBo)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DeclareProcessNodeBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $declareId = this.getDeclareId();
        result = result * PRIME + ($declareId == null ? 43 : $declareId.hashCode());
        final Object $declareTemplateBo = this.getDeclareTemplateBo();
        result = result * PRIME + ($declareTemplateBo == null ? 43 : $declareTemplateBo.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DeclareProcessNodeBo(declareId=" + this.getDeclareId() + ", declareTemplateBo=" + this.getDeclareTemplateBo() + ")";
    }
}
