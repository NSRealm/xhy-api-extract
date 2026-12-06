package com.shy.db.service;

import com.shy.common.bo.ChamberBo;
import com.shy.db.entity.XhyAdminRoleRouting;
import com.shy.db.entity.XhyRoute;

import java.util.List;

public interface AdminRoleRouteService {
    List<XhyAdminRoleRouting> getAdminRoleRoutes(Integer shId, List<Integer> adminRoleIds);

    void insertAdminRoleRoutes(Integer shId, Integer adminRoleId, List<Integer> routeIds);

    void removeAdminRoleRoutes(Integer shId, Integer adminRoleId);

    List<XhyRoute> getRoutersByUserId(Integer shId, Long userId);

    List<XhyRoute> getRoutersByUserId(Integer shId, Long userId, Integer branchId);

    void addAdminRoleRouters(Integer routeId, List<Integer> shIdList);

    void initAdminRoleRoutes(ChamberBo chamber, List<Integer> enableIds);

    void updateRoleRouting(XhyRoute routing);

    void updateAdminRoleRoutes(Integer shId, List<Integer> enableIds);
}
