package com.declare.entity.dto;

import com.declare.entity.bo.XhyProjectDeclareAuditRoleBo;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

/**
 * 评审角色权限保存参数
 */
public class DeclareAuditRoleSaveDto {
    @NotNull(message = "商会id不能为空")
    private Integer shId;
    @NotNull(message = "项目申报id不能为空")
    private Long declarationId;
    @Valid
    private List<XhyProjectDeclareAuditRoleBo> rolePermissions = new ArrayList<>();

    public DeclareAuditRoleSaveDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getDeclarationId() {
        return this.declarationId;
    }

    public List<XhyProjectDeclareAuditRoleBo> getRolePermissions() {
        return this.rolePermissions;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setDeclarationId(final Long declarationId) {
        this.declarationId = declarationId;
    }

    public void setRolePermissions(final List<XhyProjectDeclareAuditRoleBo> rolePermissions) {
        this.rolePermissions = rolePermissions;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DeclareAuditRoleSaveDto)) return false;
        final DeclareAuditRoleSaveDto other = (DeclareAuditRoleSaveDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$declarationId = this.getDeclarationId();
        final Object other$declarationId = other.getDeclarationId();
        if (this$declarationId == null ? other$declarationId != null : !this$declarationId.equals(other$declarationId)) return false;
        final Object this$rolePermissions = this.getRolePermissions();
        final Object other$rolePermissions = other.getRolePermissions();
        if (this$rolePermissions == null ? other$rolePermissions != null : !this$rolePermissions.equals(other$rolePermissions)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DeclareAuditRoleSaveDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $declarationId = this.getDeclarationId();
        result = result * PRIME + ($declarationId == null ? 43 : $declarationId.hashCode());
        final Object $rolePermissions = this.getRolePermissions();
        result = result * PRIME + ($rolePermissions == null ? 43 : $rolePermissions.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DeclareAuditRoleSaveDto(shId=" + this.getShId() + ", declarationId=" + this.getDeclarationId() + ", rolePermissions=" + this.getRolePermissions() + ")";
    }
}
