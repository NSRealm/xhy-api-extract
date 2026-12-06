package com.declare.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.declare.dao.XhyProjectDeclareAuditRoleDao;
import com.declare.entity.bo.XhyProjectDeclareAuditRoleBo;
import com.declare.enums.DeclareAuditRoleEnum;
import com.declare.service.ProjectDeclareAuditRoleService;
import com.shy.common.util.AssertUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 项目申报评审角色权限服务实现
 */
@Service
public class ProjectDeclareAuditRoleServiceImpl implements ProjectDeclareAuditRoleService {

    @Resource
    private XhyProjectDeclareAuditRoleDao projectDeclareAuditRoleDao;

    @Override
    public List<XhyProjectDeclareAuditRoleBo> listByDeclarationId(Integer shId, Long declarationId) {
        List<XhyProjectDeclareAuditRoleBo> list = projectDeclareAuditRoleDao.getByDeclarationId(shId, declarationId);
        if (CollUtil.isEmpty(list)) {
            initDefaultRolePermission(shId, declarationId);
            list = projectDeclareAuditRoleDao.getByDeclarationId(shId, declarationId);
        }
        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveRolePermissions(Integer shId, Long declarationId, List<XhyProjectDeclareAuditRoleBo> rolePermissions) {
        AssertUtils.error(shId == null, "商会id不能为空");
        AssertUtils.error(declarationId == null, "项目申报id不能为空");
        AssertUtils.error(CollUtil.isEmpty(rolePermissions), "评审角色权限不能为空");

        initDefaultRolePermission(shId, declarationId);

        List<XhyProjectDeclareAuditRoleBo> dbList = projectDeclareAuditRoleDao.getByDeclarationId(shId, declarationId);
        Map<Integer, XhyProjectDeclareAuditRoleBo> dbMap = dbList.stream()
                .collect(Collectors.toMap(XhyProjectDeclareAuditRoleBo::getRole, e -> e, (a, b) -> a));

        List<XhyProjectDeclareAuditRoleBo> updates = new ArrayList<>();
        List<XhyProjectDeclareAuditRoleBo> saves = new ArrayList<>();
        for (XhyProjectDeclareAuditRoleBo item : rolePermissions) {
            DeclareAuditRoleEnum roleEnum = DeclareAuditRoleEnum.of(item.getRole());
            AssertUtils.error(roleEnum == null, "角色权限不合法");

            XhyProjectDeclareAuditRoleBo db = dbMap.get(item.getRole());
            if (db == null) {
                XhyProjectDeclareAuditRoleBo save = new XhyProjectDeclareAuditRoleBo();
                save.setShId(shId);
                save.setDeclarationId(declarationId);
                save.setRole(item.getRole());
                save.setRemark(Boolean.TRUE.equals(item.getRemark()));
                save.setResult(Boolean.TRUE.equals(item.getResult()));
                save.setScore(Boolean.TRUE.equals(item.getScore()));
                save.setReviewHistory(Boolean.TRUE.equals(item.getReviewHistory()));
                save.setReviewGroup(Boolean.TRUE.equals(item.getReviewGroup()));
                save.create();
                saves.add(save);
            } else {
                db.setRemark(Boolean.TRUE.equals(item.getRemark()));
                db.setResult(Boolean.TRUE.equals(item.getResult()));
                db.setScore(Boolean.TRUE.equals(item.getScore()));
                db.setReviewHistory(Boolean.TRUE.equals(item.getReviewHistory()));
                db.setReviewGroup(Boolean.TRUE.equals(item.getReviewGroup()));
                db.update();
                updates.add(db);
            }
        }

        projectDeclareAuditRoleDao.batchUpdate(updates);
        projectDeclareAuditRoleDao.batchInsert(saves);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void initDefaultRolePermission(Integer shId, Long declarationId) {
        AssertUtils.error(shId == null, "商会id不能为空");
        AssertUtils.error(declarationId == null, "项目申报id不能为空");

        List<XhyProjectDeclareAuditRoleBo> list = projectDeclareAuditRoleDao.getByDeclarationId(shId, declarationId);
        if (CollUtil.isNotEmpty(list)) {
            return;
        }

        List<XhyProjectDeclareAuditRoleBo> saves = Arrays.stream(DeclareAuditRoleEnum.values())
                .map(roleEnum -> {
                    XhyProjectDeclareAuditRoleBo bo = new XhyProjectDeclareAuditRoleBo();
                    bo.setShId(shId);
                    bo.setDeclarationId(declarationId);
                    bo.setRole(roleEnum.getKey());
                    bo.setRemark(roleEnum.isRemark());
                    bo.setResult(roleEnum.isResult());
                    bo.setScore(roleEnum.isScore());
                    bo.setReviewHistory(roleEnum.isReviewHistory());
                    bo.setReviewGroup(roleEnum.isReviewGroup());
                    bo.create();
                    return bo;
                })
                .collect(Collectors.toList());
        projectDeclareAuditRoleDao.batchInsert(saves);
    }
}

