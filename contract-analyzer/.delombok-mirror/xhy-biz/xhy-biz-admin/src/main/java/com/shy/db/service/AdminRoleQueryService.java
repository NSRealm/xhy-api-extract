package com.shy.db.service;

import com.shy.db.entity.XhyAdminRole;

import java.util.List;

/**
 * 管理端角色只读查询（admin 域内，xhy_admin_role）。
 * <p>
 * 原先 XhyAdminRoleService、AdminRoleRouteService、AdminUserRoleService 三方互相注入取角色，
 * 形成 Bean 循环依赖；把角色读查询集中到本接口后，写侧服务不再需要互注
 * （xhy Bean 循环依赖治理 #4049 环4）。
 */
public interface AdminRoleQueryService {

    /**
     * 查协会下的管理员角色；adminLevel 非空时只返回 roleLevel 小于它的角色（供新增/编辑角色时限制可选上级）
     */
    List<XhyAdminRole> getAllAdminRole(Integer shId, Integer adminLevel);

    /**
     * 查协会下的全部管理员角色
     */
    List<XhyAdminRole> getAllAdminRole(Integer shId);

    /**
     * 按协会 id 集合批量查管理员角色（跨协会场景，一次 IN 查询）
     */
    List<XhyAdminRole> getAdminRole(List<Integer> shIdList);
}
