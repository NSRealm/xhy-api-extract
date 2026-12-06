package com.declare.entity.vo;

import com.declare.entity.bo.XhyProjectDeclarationBo;
import java.util.List;

/**
 * @author lxl
 * @Description 项目申报专家组组长评审管理面板数据
 * @createTime 2025年09月23日 11:47:00
 */
public class ProjectExpertGroupData {
    private Integer projectCount;
    private Integer assignedCount;
    private Integer unassignedCount;
    private List<XhyProjectDeclarationBo> declarations;

    public ProjectExpertGroupData() {
    }

    public Integer getProjectCount() {
        return this.projectCount;
    }

    public Integer getAssignedCount() {
        return this.assignedCount;
    }

    public Integer getUnassignedCount() {
        return this.unassignedCount;
    }

    public List<XhyProjectDeclarationBo> getDeclarations() {
        return this.declarations;
    }

    public void setProjectCount(final Integer projectCount) {
        this.projectCount = projectCount;
    }

    public void setAssignedCount(final Integer assignedCount) {
        this.assignedCount = assignedCount;
    }

    public void setUnassignedCount(final Integer unassignedCount) {
        this.unassignedCount = unassignedCount;
    }

    public void setDeclarations(final List<XhyProjectDeclarationBo> declarations) {
        this.declarations = declarations;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProjectExpertGroupData)) return false;
        final ProjectExpertGroupData other = (ProjectExpertGroupData) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$projectCount = this.getProjectCount();
        final Object other$projectCount = other.getProjectCount();
        if (this$projectCount == null ? other$projectCount != null : !this$projectCount.equals(other$projectCount)) return false;
        final Object this$assignedCount = this.getAssignedCount();
        final Object other$assignedCount = other.getAssignedCount();
        if (this$assignedCount == null ? other$assignedCount != null : !this$assignedCount.equals(other$assignedCount)) return false;
        final Object this$unassignedCount = this.getUnassignedCount();
        final Object other$unassignedCount = other.getUnassignedCount();
        if (this$unassignedCount == null ? other$unassignedCount != null : !this$unassignedCount.equals(other$unassignedCount)) return false;
        final Object this$declarations = this.getDeclarations();
        final Object other$declarations = other.getDeclarations();
        if (this$declarations == null ? other$declarations != null : !this$declarations.equals(other$declarations)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProjectExpertGroupData;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $projectCount = this.getProjectCount();
        result = result * PRIME + ($projectCount == null ? 43 : $projectCount.hashCode());
        final Object $assignedCount = this.getAssignedCount();
        result = result * PRIME + ($assignedCount == null ? 43 : $assignedCount.hashCode());
        final Object $unassignedCount = this.getUnassignedCount();
        result = result * PRIME + ($unassignedCount == null ? 43 : $unassignedCount.hashCode());
        final Object $declarations = this.getDeclarations();
        result = result * PRIME + ($declarations == null ? 43 : $declarations.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProjectExpertGroupData(projectCount=" + this.getProjectCount() + ", assignedCount=" + this.getAssignedCount() + ", unassignedCount=" + this.getUnassignedCount() + ", declarations=" + this.getDeclarations() + ")";
    }
}
