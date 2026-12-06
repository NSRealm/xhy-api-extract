package com.shy.db.service.impl;

import com.shy.db.dao.XhyRouteMapper;
import com.shy.db.dao.XhyRoutePackageMapper;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.XhyRoute;
import com.shy.db.entity.XhyRoutePackage;
import com.shy.db.service.AdminRouteQueryService;
import com.shy.db.service.ChamberService;
import com.shy.db.service.support.AdminRoleRouteRuleSupport;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class AdminRouteQueryServiceImpl implements AdminRouteQueryService {

    @Autowired
    private XhyRouteMapper routeMapper;
    @Autowired
    private XhyRoutePackageMapper routePackageMapper;
    @Autowired
    private ChamberService chamberService;

    @Override
    public List<XhyRoute> getRoutesByIds(List<Integer> routeIds) {
        if (routeIds == null || routeIds.isEmpty()) {
            return new ArrayList<>();
        }
        ZPExample example = new ZPExample(XhyRoute.class);
        example.and().andIn("id", routeIds).andEqualTo("deleted", 0);
        return routeMapper.selectByExample(example);
    }

    @Override
    public List<XhyRoute> getRoutesByShId(Integer shId) {
        return getAvailableRoutesByShId(shId).stream()
                .filter(route -> !AdminRoleRouteRuleSupport.isCommonRoute(route))
                .collect(Collectors.toList());
    }

    private List<XhyRoute> getAvailableRoutesByShId(Integer shId) {
        TkChamber chamber = chamberService.findById(shId);
        List<Integer> packageRouteIds = getRouteIdsByPackageIds(chamber.getPackageIds());
        List<XhyRoute> packageRoutes = getRoutesByIds(packageRouteIds);

        ZPExample example = new ZPExample(XhyRoute.class);
        example.or()
                .andEqualTo("deleted", 0)
                .andEqualTo("routeType", 1)
                .andLessThanOrEqualTo("menuLevel", chamber.getProductId());
        example.setOrderByClause("id desc");
        List<XhyRoute> routes = routeMapper.selectByExample(example);
        routes.addAll(packageRoutes);
        return routes.stream()
                .filter(route -> Objects.equals(route.getRouteType(), 1))
                .collect(Collectors.toList());
    }

    @Override
    public List<XhyRoute> getAllRoutersByRouteType(Integer routeType) {
        // Console 普通目录排除常用权限节点，MMS 保持既有按类型查询语义。
        List<XhyRoute> allRouters = routeMapper.selectAll();
        if (allRouters == null || allRouters.isEmpty()) {
            return new ArrayList<>();
        }
        return allRouters.stream()
                .filter(e -> Objects.equals(e.getRouteType(), routeType))
                .filter(e -> !Objects.equals(routeType, 1) || !AdminRoleRouteRuleSupport.isCommonRoute(e))
                .collect(Collectors.toList());
    }

    private List<Integer> getRouteIdsByPackageIds(String packageIds) {
        if (StringUtils.isBlank(packageIds)) {
            return new ArrayList<>(0);
        }
        List<Integer> ids = Arrays.stream(packageIds.split(",")).map(Integer::parseInt).collect(Collectors.toList());
        ZPExample example = new ZPExample(XhyRoutePackage.class);
        example.or().andIn("id", ids).andEqualTo("deleted", 0);
        List<XhyRoutePackage> routePackages = routePackageMapper.selectByExample(example);
        return routePackages.stream().flatMap(e -> Arrays.stream(e.getRouteIds().split(",")))
                .filter(StringUtils::isNotBlank)
                .map(Integer::parseInt)
                .distinct()
                .collect(Collectors.toList());
    }
}
