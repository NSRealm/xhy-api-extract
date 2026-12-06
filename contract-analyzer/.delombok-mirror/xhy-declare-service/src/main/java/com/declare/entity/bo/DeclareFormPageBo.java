package com.declare.entity.bo;

import com.shy.common.bo.FormPageBo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;

/**
 * 项目申报 携带答案的表单页bo
 * @author ：ZhaoYuhao
 * @date   ：2025/11/18 17:19
 */
public class DeclareFormPageBo extends FormPageBo implements Serializable {
    @Schema(description = "不同申报类型的表单结构及答案")
    private List<DeclareFormPageBo> subPageFieldAnswers;
    @Schema(description = "申报类型id")
    private Long projectType;
    @Schema(description = "申报类型名称")
    private String projectTypeName;
    @Schema(description = "项目申报id")
    private Long declareId;

    public DeclareFormPageBo() {
    }

    public List<DeclareFormPageBo> getSubPageFieldAnswers() {
        return this.subPageFieldAnswers;
    }

    public Long getProjectType() {
        return this.projectType;
    }

    public String getProjectTypeName() {
        return this.projectTypeName;
    }

    public Long getDeclareId() {
        return this.declareId;
    }

    public void setSubPageFieldAnswers(final List<DeclareFormPageBo> subPageFieldAnswers) {
        this.subPageFieldAnswers = subPageFieldAnswers;
    }

    public void setProjectType(final Long projectType) {
        this.projectType = projectType;
    }

    public void setProjectTypeName(final String projectTypeName) {
        this.projectTypeName = projectTypeName;
    }

    public void setDeclareId(final Long declareId) {
        this.declareId = declareId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DeclareFormPageBo)) return false;
        final DeclareFormPageBo other = (DeclareFormPageBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$projectType = this.getProjectType();
        final Object other$projectType = other.getProjectType();
        if (this$projectType == null ? other$projectType != null : !this$projectType.equals(other$projectType)) return false;
        final Object this$declareId = this.getDeclareId();
        final Object other$declareId = other.getDeclareId();
        if (this$declareId == null ? other$declareId != null : !this$declareId.equals(other$declareId)) return false;
        final Object this$subPageFieldAnswers = this.getSubPageFieldAnswers();
        final Object other$subPageFieldAnswers = other.getSubPageFieldAnswers();
        if (this$subPageFieldAnswers == null ? other$subPageFieldAnswers != null : !this$subPageFieldAnswers.equals(other$subPageFieldAnswers)) return false;
        final Object this$projectTypeName = this.getProjectTypeName();
        final Object other$projectTypeName = other.getProjectTypeName();
        if (this$projectTypeName == null ? other$projectTypeName != null : !this$projectTypeName.equals(other$projectTypeName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DeclareFormPageBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $projectType = this.getProjectType();
        result = result * PRIME + ($projectType == null ? 43 : $projectType.hashCode());
        final Object $declareId = this.getDeclareId();
        result = result * PRIME + ($declareId == null ? 43 : $declareId.hashCode());
        final Object $subPageFieldAnswers = this.getSubPageFieldAnswers();
        result = result * PRIME + ($subPageFieldAnswers == null ? 43 : $subPageFieldAnswers.hashCode());
        final Object $projectTypeName = this.getProjectTypeName();
        result = result * PRIME + ($projectTypeName == null ? 43 : $projectTypeName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DeclareFormPageBo(subPageFieldAnswers=" + this.getSubPageFieldAnswers() + ", projectType=" + this.getProjectType() + ", projectTypeName=" + this.getProjectTypeName() + ", declareId=" + this.getDeclareId() + ")";
    }
}
