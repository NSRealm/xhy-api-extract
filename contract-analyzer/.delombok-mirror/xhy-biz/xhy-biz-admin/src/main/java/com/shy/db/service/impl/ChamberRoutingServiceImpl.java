package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.ChamberBo;
import com.shy.common.event.ChamberInitEvent;
import com.shy.common.event.ChamberUpdateEvent;
import com.shy.common.util.AssertUtils;
import com.shy.db.dao.XhyMinaPageMapper;
import com.shy.db.dao.XhyRouteMapper;
import com.shy.db.dao.XhyRoutePackageMapper;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.db.service.support.AdminRoleRouteRuleSupport;
import com.shy.db.spi.member.MemberAdminResetSpi;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.AdminIdentityVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/6/28
 */
@Service
public class ChamberRoutingServiceImpl implements ChamberRoutingService {

    @Autowired
    private XhyRouteMapper routeMapper;
    @Autowired
    private ChamberService chamberService;
    @Autowired
    private AdminService adminService;
    @Autowired
    private AdminUserRoleService adminUserRoleService;
    @Autowired
    private XhyAdminRoleService adminRoleService;
    @Autowired
    private XhyRoutePackageMapper routePackageMapper;
    @Autowired
    private AdminRoleRouteService adminRoleRouteService;
    @Autowired
    private AdminRouteQueryService adminRouteQueryService;
    @Autowired
    private XhyMinaPageMapper minaPageMapper;
    @Autowired
    private ChamberMmsRouteService mmsRouteService;
    @Autowired
    private MemberAdminResetSpi memberAdminResetSpi;

    @Override
    public Map<String, Object> getRouterList(String name, Integer productId, Integer routeType, Integer page, Integer size) {
        List<XhyRoute> list = getXhyRoutesByProduct(name, productId, routeType);
        Map<String, Object> result = new HashMap<>();
        result.put("total", ((int) PageInfo.of(list).getTotal()));
        result.put("list", list);
        return result;
    }

    private List<XhyRoute> getXhyRoutesByProduct(String name, Integer productId, Integer routeType) {
        ZPExample example = new ZPExample(XhyRoute.class);
        Example.Criteria criteria = example.or()
                .andEqualTo("deleted", 0)
                .andEqualTo("routeType", routeType)
                .andLessThanOrEqualTo("menuLevel", productId);
        if (StringUtils.isNotBlank(name)) {
            criteria.andLike("pathName", "%" + name + "%");
        }
        example.setOrderByClause("id desc");
        return routeMapper.selectByExample(example).stream()
                .filter(route -> !Objects.equals(routeType, 1) || !AdminRoleRouteRuleSupport.isCommonRoute(route))
                .collect(Collectors.toList());
    }

    @Override
    public List<XhyRoute> getRoutesByShId(Integer shId) {
        return adminRouteQueryService.getRoutesByShId(shId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(XhyRoute routing) {
        if (routing.getRouteType() == null) {
            throw new ValidateException("路由类型不能为空！");
        }
        XhyRoute existing = routing.getId() == null ? null : routeMapper.selectByPrimaryKey(routing.getId());
        if (existing == null) {
            throw new ValidateException("数据异常, 请刷新列表!");
        }
        if (AdminRoleRouteRuleSupport.isCommonRoute(existing) || AdminRoleRouteRuleSupport.isCommonRoute(routing)) {
            throw new ValidateException("常用功能仅作为原菜单快捷入口，不支持修改独立路由节点");
        }
        // 先更新路由本体
        routing.setUpdateTime(new Date());
        routeMapper.updateByPrimaryKeySelective(routing);

        Integer routeType = routing.getRouteType();
        if (Objects.equals(routeType, 1)) {
            // 编辑删除console路由时 同时更修角色映射关系
            adminRoleRouteService.updateRoleRouting(routing);
        } else if (Objects.equals(routeType, 2)) {
            // 编辑删除路由时 同时更新每个客户协会配置的mms路由记录
            mmsRouteService.updateChamberMmsRoutes(routing);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(XhyRoute routing) {
        if (routing.getRouteType() == null) {
            throw new ValidateException("路由类型不能为空！");
        }
        if (AdminRoleRouteRuleSupport.isCommonRoute(routing)) {
            throw new ValidateException("常用功能仅作为原菜单快捷入口，不支持创建独立路由节点");
        }
        Date now = new Date();
        routing.setCreateTime(now);
        routing.setUpdateTime(now);
        // 先增加路由记录
        routeMapper.insertSelective(routing);

        if (Objects.equals(routing.getRouteType(), 1)) {
            List<Integer> shIdList = chamberService.getIdsByProductId(routing.getMenuLevel());
            // 超管新增路由 要往 admin_role_routing 中增加映射
            adminRoleRouteService.addAdminRoleRouters(routing.getId(), shIdList);
        } else if (Objects.equals(routing.getRouteType(), 2)) {
            // 给mms客户路由配置表中添加
            mmsRouteService.addChamberMmsRoutes(routing);
        }
    }

    @Override
    public List<XhyRoute> getAllRouters() {
        return routeMapper.selectAll().stream()
                .filter(route -> !Objects.equals(route.getRouteType(), 1) || !AdminRoleRouteRuleSupport.isCommonRoute(route))
                .collect(Collectors.toList());
    }

    /**
     * 根据路由类型活动该类型所有路由
     *
     * @param routeType 路由的类型 1：console路由 2：mms的路由
     * @return 某个类型的所有路由
     */
    @Override
    public List<XhyRoute> getAllRoutersByRouteType(Integer routeType) {
        // 实现已下沉到 AdminRouteQueryService（mapper-only），此处保留对外方法做转发（#4049 环8）
        return adminRouteQueryService.getAllRoutersByRouteType(routeType);
    }

    @Override
    public void createPackage(String pluginName, List<Integer> routeIds) {
        validatePackageRoutes(routeIds);
        XhyRoutePackage routePackage = new XhyRoutePackage();
        routePackage.setPluginName(pluginName);
        routePackage.setRouteIds(routeIds.stream().map(String::valueOf).collect(Collectors.joining(",")));
        routePackage.setCreateTime(new Date());
        routePackage.setUpdateTime(new Date());
        routePackageMapper.insertSelective(routePackage);
    }

    @Override
    public void updatePackage(Integer id, String pluginName, List<Integer> routeIds) {
        validatePackageRoutes(routeIds);
        XhyRoutePackage routePackage = new XhyRoutePackage();
        routePackage.setId(id);
        routePackage.setPluginName(pluginName);
        routePackage.setRouteIds(routeIds.stream().map(String::valueOf).collect(Collectors.joining(",")));
        routePackage.setUpdateTime(new Date());
        routePackageMapper.updateByPrimaryKeySelective(routePackage);
    }

    private void validatePackageRoutes(List<Integer> routeIds) {
        if (routeIds == null || routeIds.isEmpty()) {
            return;
        }
        // 包含已删除目录，避免通过历史常用 ID 绕过插件成员边界。
        ZPExample example = new ZPExample(XhyRoute.class);
        example.and().andIn("id", routeIds);
        if (routeMapper.selectByExample(example).stream().anyMatch(AdminRoleRouteRuleSupport::isCommonRoute)) {
            throw new ValidateException("常用功能节点不能加入插件包");
        }
    }

    @Override
    public void deletePackage(Integer id) {
        routePackageMapper.logicDeleteById(id);
    }

    @Override
    public List<XhyRoutePackage> getPackageList() {
        ZPExample example = new ZPExample(XhyRoutePackage.class);
        example.or().andEqualTo("deleted", 0);
        return routePackageMapper.selectByExample(example);
    }

    @Override
    public String getPackageNames(String packageIds) {
        if (StringUtils.isBlank(packageIds)) {
            return null;
        }
        List<Integer> list = Arrays.stream(packageIds.split(",")).map(Integer::parseInt).collect(Collectors.toList());
        ZPExample example = new ZPExample(XhyRoutePackage.class);
        example.or().andIn("id", list).andEqualTo("deleted", 0);
        return routePackageMapper.selectByExample(example).stream().map(XhyRoutePackage::getPluginName).collect(Collectors.joining(","));
    }

    @Override
    public List<XhyRoute> getRoutesByIds(List<Integer> routeIds) {
        return adminRouteQueryService.getRoutesByIds(routeIds);
    }

    @Override
    public List<XhyMinaPage> getMinaPages(String pageName) {
        ZPExample example = new ZPExample(XhyMinaPage.class);
        Example.Criteria criteria = example.or().andEqualTo("deleted", 0);
        if (StringUtils.isNotBlank(pageName)) {
            criteria.andLike("pageName", pageName);
        }
        return minaPageMapper.selectByExample(example);
    }

    @Override
    public void createMinaPage(XhyMinaPage minaPage) {
        minaPage.setCreateTime(new Date());
        minaPage.setUpdateTime(new Date());
        minaPageMapper.insertSelective(minaPage);
    }

    @Override
    public void updateMinaPage(XhyMinaPage minaPage) {
        minaPage.setUpdateTime(new Date());
        minaPageMapper.updateByPrimaryKeySelective(minaPage);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAdmin(XhyAdmin admin) {
        XhyAdmin old = adminService.getByUserIdWithDeleted(admin.getUserId());
        if (old == null) {
            addAdmin(admin);
            return;
        }
        // 路由层再校验一次归属：旧行（含软删除）必须与目标租户一致，避免控制器漏判后跨租户复活
        if (!Objects.equals(old.getShId(), admin.getShId())) {
            throw new ValidateException("无权限操作该管理员！");
        }
        admin.setId(old.getId());

        //取消管理员，删除菜单
        if (admin.getIsAdmin() != null && admin.getIsAdmin() == 0) {
            memberAdminResetSpi.resetAdminId(old.getShId(), admin.getUserId());
            admin.setDeleted(true);
        } else {
            List<AdminIdentityVo> identityList = normalizeIdentities(admin);
            admin.setDeleted(false);
            // 根据用户角色信息设置管理员等级
            adminUserRoleService.setAdminLevel(old.getShId(), admin);
            // 更新用户角色映射表的数据 用于设置用户角色
            adminUserRoleService.updateAdminUserRoleByIdentities(old.getShId(), admin.getUserId(), identityList);
        }
        adminService.updateById(admin);
    }

    private void addAdmin(XhyAdmin admin) {
        List<AdminIdentityVo> identityList = normalizeIdentities(admin);
        // 根据用户角色信息设置管理员等级
        adminUserRoleService.setAdminLevel(admin.getShId(), admin);
        //添加管理员
        adminService.addAdmin(admin);
        // 更新用户角色映射表的数据 用于设置用户角色
        adminUserRoleService.updateAdminUserRoleByIdentities(admin.getShId(), admin.getUserId(), identityList);
    }

    private List<AdminIdentityVo> normalizeIdentities(XhyAdmin admin) {
        List<AdminIdentityVo> identityList = admin.getIdentityList();
        if (identityList == null || identityList.isEmpty()) {
            List<Integer> branchIds = normalizeBranchIds(admin.getBranchIds(), admin.getAdminBranch());
            identityList = branchIds.stream().map(branchId -> {
                AdminIdentityVo identity = new AdminIdentityVo();
                identity.setBranchId(branchId);
                identity.setAdminRoleIds(admin.getAdminRoleIds());
                return identity;
            }).collect(Collectors.toList());
        }

        List<Integer> branchIds = new ArrayList<>();
        List<Integer> allRoleIds = new ArrayList<>();
        List<AdminIdentityVo> normalizedIdentities = new ArrayList<>();
        for (AdminIdentityVo identity : identityList) {
            if (identity == null) {
                continue;
            }
            Integer branchId = identity.getBranchId() == null ? 0 : identity.getBranchId();
            AssertUtils.error(branchIds.contains(branchId), "分支机构身份不能重复");
            AssertUtils.error(identity.getAdminRoleIds() == null || identity.getAdminRoleIds().isEmpty(), "每个身份至少包含一个管理角色");

            List<Integer> roleIds = identity.getAdminRoleIds().stream().distinct().collect(Collectors.toList());
            AdminIdentityVo normalizedIdentity = new AdminIdentityVo();
            normalizedIdentity.setBranchId(branchId);
            normalizedIdentity.setAdminRoleIds(roleIds);
            normalizedIdentities.add(normalizedIdentity);
            branchIds.add(branchId);
            allRoleIds.addAll(roleIds);
        }
        AssertUtils.error(normalizedIdentities.isEmpty(), "管理员至少包含一个管理身份");

        admin.setIdentityList(normalizedIdentities);
        admin.setBranchIds(branchIds);
        admin.setAdminRoleIds(allRoleIds.stream().distinct().collect(Collectors.toList()));
        admin.setAdminBranch(defaultBranchId(branchIds));
        return normalizedIdentities;
    }

    private List<Integer> normalizeBranchIds(List<Integer> branchIds, Integer fallbackBranchId) {
        if (branchIds == null || branchIds.isEmpty()) {
            return Collections.singletonList(fallbackBranchId == null ? 0 : fallbackBranchId);
        }
        return branchIds.stream().map(e -> e == null ? 0 : e).distinct().collect(Collectors.toList());
    }

    private Integer defaultBranchId(List<Integer> branchIds) {
        if (branchIds == null || branchIds.isEmpty()) {
            return 0;
        }
        return branchIds.contains(0) ? 0 : branchIds.get(0);
    }

    @EventListener(ChamberInitEvent.class)
    public void intiWebRouters(ChamberInitEvent event) {
        ChamberBo chamber = event.getChamberBo();
        //添加默认管理员角色
        adminRoleService.addDefaultRoles(chamber.getId());
        //当前产品等级可用的菜单 这里先处理console的路由 routeType 为 1
        List<XhyRoute> enableList = adminRouteQueryService.getRoutesByShId(chamber.getId());
        //给超级管理员/高级管理员添加可用菜单
        List<Integer> enableIds = enableList.stream().map(XhyRoute::getId).distinct().collect(Collectors.toList());
        // 初始化协会产品时，需要初始化角色映射路由表的信息
        adminRoleRouteService.initAdminRoleRoutes(chamber, enableIds);
    }

    @EventListener(ChamberUpdateEvent.class)
    public void updateWebRouters(ChamberUpdateEvent chamberUpdateEvent) {
        //当前产品等级可用的菜单 这里先处理console的路由 routeType 为 1
        List<XhyRoute> enableList = getRoutesByShId(chamberUpdateEvent.getShId());
        //给超级管理员/高级管理员添加可用菜单
        List<Integer> enableIds = enableList.stream().map(XhyRoute::getId).distinct().collect(Collectors.toList());
        // 初始化协会产品时，需要初始化角色映射路由表的信息
        adminRoleRouteService.updateAdminRoleRoutes(chamberUpdateEvent.getShId(), enableIds);
    }
}
