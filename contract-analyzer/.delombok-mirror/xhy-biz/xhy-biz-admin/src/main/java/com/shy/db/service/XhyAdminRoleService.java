package com.shy.db.service;

import com.alibaba.fastjson.JSONArray;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.XhyAdminRole;
import com.shy.db.entity.XhyRoute;
import com.shy.db.vo.AdminRouteVo;

import java.util.List;

public interface XhyAdminRoleService {
    List<AdminRouteVo> getAdminRoleRouteVos(Integer shId);

    List<AdminRouteVo.RoleRoute> getRoleRoutes(List<XhyRoute> adminRoleRoutes);

    List<XhyAdminRole> getAllAdminRole(Integer shId, Integer adminLevel);

    void addAdminRole(XhyAdminRole adminRole, List<Integer> routeIds);

    void removeAdminRole(XhyAdminRole adminRole);

    void updateAdminRole(XhyAdminRole adminRole, List<Integer> routes);

    void addDefaultRoles(Integer shId);

    List<String> getButtonPermission(Integer shId, Long userId);

    List<String> getButtonPermission(Integer shId, Long userId, Integer branchId);

    /**
     * 管理员在指定协会下的有效按钮权限：平台账号（shId=0）、超级管理员和技术支持全放行，
     * 其余按所属角色聚合。前端显隐（/chamber/detail）与后端接口校验共用此口径。
     */
    List<String> getEffectiveButtonPermission(Integer shId, XhyAdmin admin, Integer branchId);

    List<AdminRouteVo.RoleRoute> allRoutes(Integer shId);

    List<XhyAdminRole> getAdminRole(List<Integer> shIdList);

    boolean isRouteAvailableForRole(XhyAdminRole adminRole, XhyRoute route);

    List<Integer> filterAvailableRouteIds(XhyAdminRole adminRole, List<Integer> routeIds);
}
