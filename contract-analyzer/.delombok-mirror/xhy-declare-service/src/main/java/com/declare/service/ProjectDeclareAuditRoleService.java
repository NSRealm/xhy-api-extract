package com.declare.service;

import com.declare.entity.bo.XhyProjectDeclareAuditRoleBo;

import java.util.List;

/**
 * 项目申报评审角色权限服务
 */
public interface ProjectDeclareAuditRoleService {

    /**
     * 获取申报下的评审角色权限
     */
    List<XhyProjectDeclareAuditRoleBo> listByDeclarationId(Integer shId, Long declarationId);

    /**
     * 保存评审角色权限
     */
    void saveRolePermissions(Integer shId, Long declarationId, List<XhyProjectDeclareAuditRoleBo> rolePermissions);

    /**
     * 初始化默认评审角色权限（已存在则不处理）
     */
    void initDefaultRolePermission(Integer shId, Long declarationId);
}

