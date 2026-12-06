package com.declare.dao;

import com.declare.entity.bo.XhyProjectDeclareAuditRoleBo;
import com.declare.entity.common.XhyBaseDao;
import com.declare.entity.po.XhyProjectDeclareAuditRole;

import java.util.List;

/**
 * 项目申报评审角色权限 Dao
 */
public interface XhyProjectDeclareAuditRoleDao extends XhyBaseDao<XhyProjectDeclareAuditRole, XhyProjectDeclareAuditRoleBo> {

    /**
     * 根据申报id获取角色权限列表
     */
    List<XhyProjectDeclareAuditRoleBo> getByDeclarationId(Integer shId, Long declarationId);
}

