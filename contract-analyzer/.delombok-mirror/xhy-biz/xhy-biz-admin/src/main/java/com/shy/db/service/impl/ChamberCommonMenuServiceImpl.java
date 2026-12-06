package com.shy.db.service.impl;

import com.shy.common.exception.BizException;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.JsonUtils;
import com.shy.db.dao.XhyGlobalConfigMapper;
import com.shy.db.dao.XhyRouteMapper;
import com.shy.db.entity.XhyGlobalConfig;
import com.shy.db.entity.XhyRoute;
import com.shy.db.service.AdminRouteQueryService;
import com.shy.db.service.ChamberCommonMenuService;
import com.shy.db.service.support.AdminRoleRouteRuleSupport;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.CommonMenuConfigVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ChamberCommonMenuServiceImpl implements ChamberCommonMenuService {
    @Autowired
    private XhyGlobalConfigMapper globalConfigMapper;
    @Autowired
    private XhyRouteMapper routeMapper;
    @Autowired
    private AdminRouteQueryService routeQueryService;

    @Override
    public CommonMenuConfigVo getConfig(Integer shId) {
        List<Integer> selected = selectedIds(shId);
        SourceCatalog catalog = sourceCatalog(shId);
        Map<Integer, XhyRoute> sources = catalog.sources;
        CommonMenuConfigVo result = new CommonMenuConfigVo();
        result.setConfigured(true);
        result.setSelectedRouteIds(selected);
        for (XhyRoute source : sources.values()) {
            CommonMenuConfigVo.Menu item = menu(source);
            item.setParentTitle(catalog.parents.get(source.getParentId()).getPathName());
            result.getCandidates().add(item);
        }
        Set<Integer> candidateIds = result.getCandidates().stream().map(CommonMenuConfigVo.Menu::getSourceRouteId)
                .collect(Collectors.toSet());
        List<Integer> unavailableIds = selected.stream().filter(id -> !candidateIds.contains(id)).collect(Collectors.toList());
        if (!unavailableIds.isEmpty()) {
            // 已删除的源也要保留标题，设置页允许移除失效选择，不用同名菜单替换它。
            ZPExample example = new ZPExample(XhyRoute.class);
            example.and().andIn("id", unavailableIds);
            Map<Integer, XhyRoute> oldSources = routeMapper.selectByExample(example).stream()
                    .collect(Collectors.toMap(XhyRoute::getId, route -> route));
            for (Integer id : unavailableIds) {
                XhyRoute source = oldSources.get(id);
                CommonMenuConfigVo.Menu item = new CommonMenuConfigVo.Menu();
                item.setSourceRouteId(id);
                item.setTitle(source == null ? "菜单 " + id : source.getPathName());
                item.setUnavailableReason("已不可用");
                result.getUnavailableSelections().add(item);
            }
        }
        return result;
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    @Transactional(rollbackFor = Exception.class)
    public CommonMenuConfigVo saveConfig(Integer shId, List<Integer> routeIds) {
        if (shId == null || shId <= 0 || routeIds == null) {
            throw new BizException(443, "参数不对");
        }
        if (routeIds.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new BizException(445, "菜单已不可用，请重新选择");
        }
        List<Integer> selected = new ArrayList<>(new LinkedHashSet<>(routeIds));
        List<Integer> previous = selectedIds(shId);
        Map<Integer, XhyRoute> sources = sourceCatalog(shId).sources;
        for (Integer id : selected) {
            if (!sources.containsKey(id) && !previous.contains(id)) {
                throw new BizException(445, "菜单已不可用，请重新选择");
            }
        }

        // 清单只保存原菜单ID，不创建独立权限节点，也不修改角色授权。
        globalConfigMapper.updateCommonMenuRouteIds(shId, JsonUtils.objectToJson(selected));
        CommonMenuConfigVo result = new CommonMenuConfigVo();
        result.setConfigured(true);
        result.setSelectedRouteIds(selected);
        return result;
    }

    @Override
    public List<CommonMenuConfigVo.Menu> getEffectiveMenus(Integer shId, List<XhyRoute> authorizedRoutes, Integer branchId) {
        if (branchId != null && branchId != 0) {
            return new ArrayList<>();
        }
        Set<Integer> authorizedIds = authorizedRoutes.stream()
                .filter(route -> !AdminRoleRouteRuleSupport.isCommonRoute(route))
                .map(XhyRoute::getId).collect(Collectors.toSet());
        List<Integer> selected = selectedIds(shId);
        Map<Integer, XhyRoute> sources = sourceCatalog(shId).sources;
        // 快捷入口复用原菜单授权；历史常用节点授权不能替代原菜单授权。
        return selected.stream().distinct().filter(authorizedIds::contains)
                .filter(sources::containsKey).map(id -> menu(sources.get(id))).collect(Collectors.toList());
    }

    private List<Integer> selectedIds(Integer shId) {
        XhyGlobalConfig config = globalConfigMapper.selectByPrimaryKey(shId);
        if (config == null || config.getCommonMenuRouteIds() == null) {
            throw new BizException(445, "常用菜单配置异常，请联系管理员核对");
        }
        return new ArrayList<>(config.getCommonMenuRouteIds());
    }

    private SourceCatalog sourceCatalog(Integer shId) {
        List<XhyRoute> routes = routeQueryService.getRoutesByShId(shId);
        List<Integer> requestedParentIds = routes.stream().map(XhyRoute::getParentId)
                .filter(id -> id != null && id > 0).distinct().collect(Collectors.toList());
        Map<Integer, XhyRoute> parents = routeQueryService.getRoutesByIds(requestedParentIds).stream()
                .filter(route -> Objects.equals(route.getParentId(), 0))
                .filter(route -> Objects.equals(route.getRouteType(), 1) && !Boolean.TRUE.equals(route.getDeleted()))
                .filter(route -> !AdminRoleRouteRuleSupport.isCommonRoute(route))
                .collect(Collectors.toMap(XhyRoute::getId, route -> route));
        SourceCatalog catalog = new SourceCatalog(parents);
        for (XhyRoute route : routes) {
            if (Objects.equals(route.getRouteType(), 1) && !Boolean.TRUE.equals(route.getDeleted())
                    && !AdminRoleRouteRuleSupport.isCommonRoute(route) && parents.containsKey(route.getParentId())) {
                catalog.sources.putIfAbsent(route.getId(), route);
            }
        }
        return catalog;
    }

    private static class SourceCatalog {
        private final Map<Integer, XhyRoute> sources = new LinkedHashMap<>();
        private final Map<Integer, XhyRoute> parents;

        private SourceCatalog(Map<Integer, XhyRoute> parents) {
            this.parents = parents;
        }
    }

    private CommonMenuConfigVo.Menu menu(XhyRoute source) {
        CommonMenuConfigVo.Menu item = new CommonMenuConfigVo.Menu();
        item.setRouteId(source.getId());
        item.setSourceRouteId(source.getId());
        item.setTitle(source.getPathName());
        item.setTargetPath(source.getRouting());
        return item;
    }
}
