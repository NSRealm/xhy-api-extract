package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.bo.ChamberBo;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyAdminRoleRoutingMapper;
import com.shy.db.dao.XhyRouteMapper;
import com.shy.db.entity.*;
import com.shy.db.service.AdminRoleQueryService;
import com.shy.db.service.AdminRoleRouteService;
import com.shy.db.service.AdminUserRoleService;
import com.shy.db.service.ChamberService;
import com.shy.db.service.support.AdminRoleRouteRuleSupport;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AdminRoleRouteServiceImpl implements AdminRoleRouteService {

    @Autowired
    private XhyAdminRoleRoutingMapper adminRoleRoutingMapper;
    @Autowired
    private AdminUserRoleService adminUserRoleService;
    @Autowired
    private XhyRouteMapper routeMapper;
    // 角色读查询走 AdminRoleQueryService（只依赖 mapper），路由规则走 AdminRoleRouteRuleSupport（零依赖）：
    // 原经 XhyAdminRoleService 调用会与其/AdminUserRoleService 互注成环（xhy Bean 循环依赖治理 #4049 环4）
    @Autowired
    private AdminRoleQueryService adminRoleQueryService;
    @Autowired
    private AdminRoleRouteRuleSupport adminRoleRouteRuleSupport;

    @Autowired
    private ChamberService chamberService;

    /**
     * 根据商会id 和 管理角色id 查询角色映射路由表的记录
     *
     * @param shId         商会id
     * @param adminRoleIds 管理角色id
     */
    @Override
    public List<XhyAdminRoleRouting> getAdminRoleRoutes(Integer shId, List<Integer> adminRoleIds) {
        if (adminRoleIds == null || adminRoleIds.isEmpty()) {
            return new ArrayList<>();
        }
        ZPExample example = new ZPExample(XhyAdminRoleRouting.class);
        example.and().andEqualTo("shId", shId).andIn("adminRoleId", adminRoleIds).andEqualTo("deleted", 0);
        return adminRoleRoutingMapper.selectByExample(example);
    }

    /**
     * 插入角色路由映射
     *
     * @param shId        商会id
     * @param adminRoleId 角色id
     * @param routeIds    路由id
     */
    @Override
    public void insertAdminRoleRoutes(Integer shId, Integer adminRoleId, List<Integer> routeIds) {
        if (routeIds == null || routeIds.isEmpty()) {
            return;
        }
        ArrayList<XhyAdminRoleRouting> newAdminRoleRoutes = new ArrayList<>();
        for (Integer routeId : routeIds) {
            XhyAdminRoleRouting adminRoleRouting = new XhyAdminRoleRouting();
            adminRoleRouting.setId(SequenceUtils.getLongSequence());
            adminRoleRouting.setShId(shId);
            adminRoleRouting.setAdminRoleId(adminRoleId);
            adminRoleRouting.setRouteId(routeId);
            newAdminRoleRoutes.add(adminRoleRouting);
        }
        adminRoleRoutingMapper.batchInsertSelectiveWithoutGeneratedKeys(newAdminRoleRoutes);
    }

    /**
     * 根据商会id 和 角色id 移除角色映射路由表的记录
     *
     * @param shId        商会id
     * @param adminRoleId 角色id
     */
    @Override
    public void removeAdminRoleRoutes(Integer shId, Integer adminRoleId) {
        // 先根据 商会id 和 角色 id 查询角色映射路由记录
        List<XhyAdminRoleRouting> adminRoleRoutes = getAdminRoleRoutes(shId, Collections.singletonList(adminRoleId));
        removeAdminRoleRoutes(adminRoleRoutes);
    }

    /**
     * 移除目标路由映射
     *
     * @param adminRoleRoutes 要移除的角色映射路由记录
     */
    public void removeAdminRoleRoutes(List<XhyAdminRoleRouting> adminRoleRoutes) {
        if (adminRoleRoutes.isEmpty()) {
            return;
        }
        for (XhyAdminRoleRouting eachOne : adminRoleRoutes) {
            eachOne.setDeleted(true);
        }
        adminRoleRoutingMapper.batchUpdateSelective(adminRoleRoutes);
    }


    /**
     * 根据 路由id 查询 该路由在角色映射路由表的映射记录
     *
     * @param routeId 路由id
     */
    private List<XhyAdminRoleRouting> getAdminRoleRoutesByRouteId(Integer routeId) {
        if (routeId == null) {
            return new ArrayList<>();
        }
        ZPExample example = new ZPExample(XhyAdminRoleRouting.class);
        example.and().andEqualTo("routeId", routeId).andEqualTo("deleted", 0);
        return adminRoleRoutingMapper.selectByExample(example);
    }

    /**
     * 根据 管理员用户id 查询其角色映射的路由
     *
     * @param shId    商会id
     * @param userId 管理员用户id 0L是超管
     */
    @Override
    public List<XhyRoute> getRoutersByUserId(Integer shId, Long userId) {
        return getRoutersByUserId(shId, userId, 0);
    }

    @Override
    public List<XhyRoute> getRoutersByUserId(Integer shId, Long userId, Integer branchId) {
        List<Integer> routeIds;

        if (userId == 0L) {
            // 超管获取当前协会所有路由
            routeIds = getAdminRoleRoutes(shId).stream().map(XhyAdminRoleRouting::getRouteId).distinct().collect(Collectors.toList());
        } else {
            // 获取这个用户的角色ids
            List<Integer> adminRoleIds = adminUserRoleService.getAdminUserRoles(shId, Collections.singletonList(userId), branchId == null ? 0 : branchId)
                    .stream().map(XhyAdminUserRole::getAdminRoleId).collect(Collectors.toList());
            if (adminRoleIds.isEmpty()) {
                return new ArrayList<>();
            }
            // 根据角色ids 查询 其对应的路由 ids
            routeIds = getAdminRoleRoutes(shId, adminRoleIds).stream().map(XhyAdminRoleRouting::getRouteId).distinct().collect(Collectors.toList());
        }
        return getRouterByIds(routeIds);
    }

    /**
     * 超管新增路由 给符合条件的协会增加 管理员的角色路由映射
     *
     * @param routeId  新增的路由id
     * @param shIdList 目标商会
     */
    @Override
    public void addAdminRoleRouters(Integer routeId, List<Integer> shIdList) {
        if (shIdList == null || shIdList.isEmpty()) {
            return;
        }
        XhyRoute route = routeMapper.selectByPrimaryKey(routeId);
        if (route == null || AdminRoleRouteRuleSupport.isCommonRoute(route)) {
            return;
        }
        List<XhyAdminRole> adminRole = adminRoleQueryService.getAdminRole(shIdList);
        List<XhyAdminRoleRouting> roleRouts = adminRole.stream()
                .filter(role -> adminRoleRouteRuleSupport.isRouteAvailableForRole(role, route))
                .map(e -> {
            XhyAdminRoleRouting roleRouting = new XhyAdminRoleRouting();
            roleRouting.setId(SequenceUtils.getLongSequence());
            roleRouting.setShId(e.getShId());
            roleRouting.setAdminRoleId(e.getId());
            roleRouting.setRouteId(routeId);
            return roleRouting;
        }).collect(Collectors.toList());
        if (!roleRouts.isEmpty()) {
            adminRoleRoutingMapper.batchInsertSelectiveWithoutGeneratedKeys(roleRouts);
        }
    }

    /**
     * 初始化协会产品时，根据当前协会的产品信息 初始化这个协会的可用路由
     *
     * @param chamber   协会信息
     * @param addIds 当前产品等级可用的菜单(包括插件)
     */
    @Override
    public void initAdminRoleRoutes(ChamberBo chamber, List<Integer> addIds) {
        // 管理员添加角色路由映射
        List<XhyAdminRole> adminRoles = adminRoleQueryService.getAllAdminRole(chamber.getId());
        // 快捷入口只复用原菜单权限，初始化也不再给角色分配旧常用节点。
        Map<Integer, XhyRoute> routeMap = getRouterByIds(addIds).stream()
                .filter(route -> !AdminRoleRouteRuleSupport.isCommonRoute(route))
                .collect(Collectors.toMap(XhyRoute::getId, route -> route, (first, second) -> first));

        Date now = new Date();
        List<XhyAdminRoleRouting> addRouters = adminRoles.stream().flatMap(role -> addIds.stream().distinct()
                .map(routeMap::get)
                .filter(Objects::nonNull)
                .filter(route -> adminRoleRouteRuleSupport.isRouteAvailableForRole(role, route))
                .map(route -> {
            XhyAdminRoleRouting adminRoleRoute = new XhyAdminRoleRouting();
            adminRoleRoute.setId(SequenceUtils.getLongSequence());
            adminRoleRoute.setShId(chamber.getId());
            adminRoleRoute.setRouteId(route.getId());
            adminRoleRoute.setAdminRoleId(role.getId());
            adminRoleRoute.setCreateTime(now);
            adminRoleRoute.setUpdateTime(now);
            return adminRoleRoute;
        })).collect(Collectors.toList());

        if (!addRouters.isEmpty()) {
            adminRoleRoutingMapper.batchInsertSelectiveWithoutGeneratedKeys(addRouters);
        }
    }

    /**
     * 根据商会id查询当前协会下所有角色的映射路由信息
     *
     * @param shId 商会id
     */
    public List<XhyAdminRoleRouting> getAdminRoleRoutes(Integer shId) {
        if (shId == null) {
            return new ArrayList<>();
        }
        ZPExample example = new ZPExample(XhyAdminRoleRouting.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        return adminRoleRoutingMapper.selectByExample(example);
    }

    /**
     * 根据 routeIds 查询路由信息
     *
     * @param routeIds xhyRoute表的id
     */
    private List<XhyRoute> getRouterByIds(List<Integer> routeIds) {
        return getRouterByIds(routeIds, false);
    }

    private List<XhyRoute> getRouterByIds(List<Integer> routeIds, boolean includeDeleted) {
        if (routeIds.isEmpty()) {
            return new ArrayList<>();
        }
        ZPExample example = new ZPExample(XhyRoute.class);
        Example.Criteria criteria = example.or().andIn("id", routeIds);
        if (!includeDeleted) {
            criteria.andEqualTo("deleted", 0);
        }
        return routeMapper.selectByExample(example);
    }

    /**
     * 根据新路由 修改路由映射关系
     *
     * @param newRoute 新的菜单路由信息
     */
    @Override
    public void updateRoleRouting(XhyRoute newRoute) {
        if (newRoute == null || newRoute.getId() == null) {
            return;
        }
        Integer routeId = newRoute.getId();
        XhyRoute oldRoute = routeMapper.selectByPrimaryKey(routeId);
        if (AdminRoleRouteRuleSupport.isCommonRoute(newRoute) || AdminRoleRouteRuleSupport.isCommonRoute(oldRoute)) {
            return;
        }

        if (newRoute.getDeleted() != null && newRoute.getDeleted()) {
            // 删除路由 则同样删除 路由映射关系
            removeAdminRoleRoutes(getAdminRoleRoutesByRouteId(routeId));
            return;
        }

        // 合法性检测
        if (oldRoute == null || oldRoute.getDeleted()) {
            throw new ValidateException("数据异常, 请刷新列表!");
        }

        Byte newMenuLevel = newRoute.getMenuLevel();
        Byte oldMenuLevel = oldRoute.getMenuLevel();

        if (newMenuLevel == null || oldMenuLevel.equals(newMenuLevel)) {
            // 没有修改菜单等级 映射关系不变化
            return;
        }

        // 查询这个路由所有的映射关系
        List<XhyAdminRoleRouting> roleRoutes = getAdminRoleRoutesByRouteId(routeId);

        if (newMenuLevel == 99) {
            // 从版本 改成 插件
            // 移除这个路由所有映射
            removeAdminRoleRoutes(roleRoutes);
            return;
        }

//        if (oldMenuLevel == 99) {
//            // 从插件 改成 版本
//            // 查询这个插件引用情况
//            List<Integer> routeIds = chamberRoutingService.getPackageList()
//                    .stream()
//                    .flatMap(rp -> Arrays.stream(rp.getRouteIds().split(",")).map(Integer::parseInt))
//                    .collect(Collectors.toList());
//            // 插件列表引用了 报错
//            if (routeIds.contains(routeId)) {
//                throw new ValidateException("该插件已经被引用, 不能修改版本可用!");
//            }
//            // 否则给可用的商会添加映射
//        }

        // 最后就是版本切换 移除所有旧映射 添加新映射
        removeAdminRoleRoutes(roleRoutes);
        List<Integer> shIdList = chamberService.getIdsByProductId(newRoute.getMenuLevel());
        addAdminRoleRouters(routeId, shIdList);
    }

    @Override
    public void updateAdminRoleRoutes(Integer shId, List<Integer> enableIds) {
        List<XhyAdminRoleRouting> adminRoleRoutes = getAdminRoleRoutes(shId);
        List<Integer> existRouteIds = adminRoleRoutes.stream().map(XhyAdminRoleRouting::getRouteId).collect(Collectors.toList());
        List<Integer> routeIds = new ArrayList<>(existRouteIds);
        routeIds.addAll(enableIds);
        // 含已删除记录查询，仅用于识别全部旧常用映射，使版本同步不删除任何常用映射；
        // 已删除节点的映射不会进入 /chamber/detail 的 path，对旧管理小程序兼容无实际作用。
        Map<Integer, XhyRoute> routeMap = getRouterByIds(routeIds.stream().distinct().collect(Collectors.toList()), true).stream()
                .collect(Collectors.toMap(XhyRoute::getId, route -> route, (first, second) -> first));
        List<Long> deleteIds = adminRoleRoutes.stream()
                .filter(e -> !enableIds.contains(e.getRouteId()))
                .filter(e -> !AdminRoleRouteRuleSupport.isCommonRoute(routeMap.get(e.getRouteId())))
                .map(XhyAdminRoleRouting::getId)
                .collect(Collectors.toList());
        List<Integer> addRouteIds = enableIds.stream().filter(e -> !existRouteIds.contains(e))
                .filter(id -> routeMap.containsKey(id) && !Boolean.TRUE.equals(routeMap.get(id).getDeleted()))
                .filter(id -> !AdminRoleRouteRuleSupport.isCommonRoute(routeMap.get(id)))
                .distinct()
                .collect(Collectors.toList());
        if (!deleteIds.isEmpty()) {
            deleteRoleRouteByIds(deleteIds);
        }
        if (!addRouteIds.isEmpty()) {
            List<XhyAdminRole> allAdminRole = adminRoleQueryService.getAllAdminRole(shId);
            List<XhyAdminRoleRouting> addRoleRouting = allAdminRole.stream().flatMap(role -> addRouteIds.stream()
                    .map(routeMap::get)
                    .filter(Objects::nonNull)
                    .filter(route -> adminRoleRouteRuleSupport.isRouteAvailableForRole(role, route))
                    .map(route -> {
                XhyAdminRoleRouting adminRoleRouting = new XhyAdminRoleRouting();
                adminRoleRouting.setAdminRoleId(role.getId());
                adminRoleRouting.setId(SequenceUtils.getLongSequence());
                adminRoleRouting.setRouteId(route.getId());
                adminRoleRouting.setShId(shId);
                return adminRoleRouting;
            })).collect(Collectors.toList());
            if (!addRoleRouting.isEmpty()) {
                adminRoleRoutingMapper.batchInsertSelectiveWithoutGeneratedKeys(addRoleRouting);
            }
        }
    }

    private void deleteRoleRouteByIds(List<Long> deleteIds) {
        ZPExample example = new ZPExample(XhyAdminRoleRouting.class);
        example.and().andIn("id", deleteIds);
        XhyAdminRoleRouting record = new XhyAdminRoleRouting();
        record.setDeleted(true);
        adminRoleRoutingMapper.updateByExampleSelective(record, example);
    }
}
