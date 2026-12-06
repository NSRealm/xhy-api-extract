package com.declare.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.declare.dao.XhyProjectDeclareAuditRoleDao;
import com.declare.entity.bo.XhyProjectDeclareAuditRoleBo;
import com.declare.entity.common.XhyBaseDaoImpl;
import com.declare.entity.po.XhyProjectDeclareAuditRole;
import com.declare.mapper.XhyProjectDeclareAuditRoleMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 项目申报评审角色权限 Dao 实现
 */
@Service
public class XhyProjectDeclareAuditRoleDaoImpl extends XhyBaseDaoImpl<XhyProjectDeclareAuditRoleMapper, XhyProjectDeclareAuditRole, XhyProjectDeclareAuditRoleBo>
        implements XhyProjectDeclareAuditRoleDao {

    @Override
    public List<XhyProjectDeclareAuditRoleBo> getByDeclarationId(Integer shId, Long declarationId) {
        LambdaQueryWrapper<XhyProjectDeclareAuditRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclareAuditRole::getShId, shId)
                .eq(XhyProjectDeclareAuditRole::getDeclarationId, declarationId)
                .orderByAsc(XhyProjectDeclareAuditRole::getRole);
        return this.selectList(wrapper);
    }
}

