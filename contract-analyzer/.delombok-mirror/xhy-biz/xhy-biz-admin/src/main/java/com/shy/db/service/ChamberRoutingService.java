package com.shy.db.service;

import com.shy.db.entity.*;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/6/28
 */
public interface ChamberRoutingService {

    Map<String, Object> getRouterList(String name, Integer productId, Integer routeType, Integer page, Integer size);

    List<XhyRoute> getRoutesByShId(Integer shId);

    void update(XhyRoute routing);

    void create(XhyRoute routing);

    List<XhyRoute> getAllRouters();

    List<XhyRoute> getAllRoutersByRouteType(Integer routeType);

    void createPackage(String pluginName, List<Integer> routeIds);

    void updatePackage(Integer id, String pluginName, List<Integer> routeIds);

    void deletePackage(Integer id);

    List<XhyRoutePackage> getPackageList();

    String getPackageNames(String packageIds);

    List<XhyRoute> getRoutesByIds(List<Integer> routeIds);

    List<XhyMinaPage> getMinaPages(String pageName);

    void createMinaPage(XhyMinaPage minaPage);

    void updateMinaPage(XhyMinaPage minaPage);

    void updateAdmin(XhyAdmin admin);

}
