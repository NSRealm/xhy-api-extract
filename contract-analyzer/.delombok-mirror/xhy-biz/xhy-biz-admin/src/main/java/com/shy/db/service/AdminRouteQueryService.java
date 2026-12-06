package com.shy.db.service;

import com.shy.db.entity.XhyRoute;

import java.util.List;

/**
 * 管理端路由只读查询（admin 域内，xhy_route / xhy_route_package）。
 */
public interface AdminRouteQueryService {

    List<XhyRoute> getRoutesByIds(List<Integer> routeIds);

    List<XhyRoute> getRoutesByShId(Integer shId);

    /**
     * 按路由类型取全部路由（原 ChamberRoutingService#getAllRoutersByRouteType 原样下沉）：
     * 供 ChamberMmsRouteService 直接使用，避免其反向依赖 ChamberRoutingService 成环（#4049 环8）
     */
    List<XhyRoute> getAllRoutersByRouteType(Integer routeType);
}
