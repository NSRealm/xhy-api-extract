package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.exception.BizException;
import com.shy.common.enums.AdminTypeEnum;
import com.shy.common.util.CommonUtil;
import com.shy.db.dao.XhyAdminRoleMapper;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.XhyAdminRole;
import com.shy.db.entity.XhyAdminRoleRouting;
import com.shy.db.entity.XhyAdminUserRole;
import com.shy.db.entity.XhyRoute;
import com.shy.db.enums.PermissionEnum;
import com.shy.db.service.AdminRoleQueryService;
import com.shy.db.service.AdminRoleRouteService;
import com.shy.db.service.AdminRouteQueryService;
import com.shy.db.service.AdminUserRoleService;
import com.shy.db.service.XhyAdminRoleService;
import com.shy.db.service.support.AdminRoleRouteRuleSupport;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.AdminRouteVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class XhyAdminRoleServiceImpl implements XhyAdminRoleService {

    // 分会管理员路由规则（角色名 + 受限路由前缀）已迁至 AdminRoleRouteRuleSupport，供本类与 AdminRoleRouteServiceImpl 共用：
    // 两侧原先经 XhyAdminRoleService 互调形成循环依赖（xhy Bean 循环依赖治理 #4049 环4）
    @Autowired
    private AdminRoleRouteRuleSupport adminRoleRouteRuleSupport;

    @Autowired
    private AdminRoleRouteService adminRoleRouteService;

    @Autowired
    private AdminUserRoleService adminUserRoleService;

    @Autowired
    private XhyAdminRoleMapper adminRoleMapper;

    // 角色读查询集中到 AdminRoleQueryService（只依赖 mapper），本类与 AdminRoleRouteService/
    // AdminUserRoleService 共用同一份实现，避免各自复制条件（xhy Bean 循环依赖治理 #4049 环4）
    @Autowired
    private AdminRoleQueryService adminRoleQueryService;

    @Autowired
    private AdminRouteQueryService adminRouteQueryService;

    /**
     * 获取一个商会下的所有管理角色以及其可访问的路由
     */
    @Override
    public List<AdminRouteVo> getAdminRoleRouteVos(Integer shId) {
        List<AdminRouteVo> results = new ArrayList<>();

        // 获取某个协会所有的管理员角色
        List<XhyAdminRole> adminRoles = getAllAdminRole(shId, null);
        if (adminRoles.isEmpty()) {
            return new ArrayList<>();
        }
        // 根据管理员角色的id 在角色映射路由表中 获取所有的映射关系
        List<Integer> adminRoleIds = adminRoles.stream().map(XhyAdminRole::getId).collect(Collectors.toList());
        List<XhyAdminRoleRouting> adminRoleRoutes = adminRoleRouteService.getAdminRoleRoutes(shId, adminRoleIds);
        // 根据管理角色id分组路由
        Map<Integer, List<XhyAdminRoleRouting>> roleIdMapRouteIds = adminRoleRoutes.stream().collect(Collectors.groupingBy(XhyAdminRoleRouting::getAdminRoleId));

        // 根据映射关系中所有的路由id查询路由表记录
        List<Integer> routeIds = adminRoleRoutes.stream().map(XhyAdminRoleRouting::getRouteId).distinct().collect(Collectors.toList());
        List<XhyRoute> routeList = adminRouteQueryService.getRoutesByIds(routeIds);

        for (XhyAdminRole adminRole : adminRoles) {
            AdminRouteVo adminRouteVo = new AdminRouteVo();

            // 角色id
            Integer roleId = adminRole.getId();
            // 根据角色id 获取该角色的所有路由id
            List<Integer> theAdminRoleRouteIds = roleIdMapRouteIds.getOrDefault(roleId, new ArrayList<>()).stream().map(XhyAdminRoleRouting::getRouteId).collect(Collectors.toList());
            // 从所有路由中过滤出符合该角色的路由
            // 常用入口跟随原菜单，不再作为独立权限参与勾选回显。
            List<XhyRoute> theAdminRoleRoutes = routeList.stream()
                    .filter(e -> theAdminRoleRouteIds.contains(e.getId()))
                    .filter(e -> !AdminRoleRouteRuleSupport.isCommonRoute(e))
                    .collect(Collectors.toList());
            // 并将这些路由处理成一级和二级数据结构
            List<AdminRouteVo.RoleRoute> roleRoutes = getRoleRoutes(theAdminRoleRoutes);

            adminRouteVo.setAdminRole(adminRole);
            adminRouteVo.setRoleRoutes(roleRoutes);
            results.add(adminRouteVo);
        }

        return results;
    }

    /**
     * 根据某个角色的所有路由生成一级二级路由数据格式
     *
     * @param adminRoleRoutes 某个角色的路由
     */
    @Override
    public List<AdminRouteVo.RoleRoute> getRoleRoutes(List<XhyRoute> adminRoleRoutes) {
        ArrayList<AdminRouteVo.RoleRoute> roleRoutes = new ArrayList<>();

        // 判空
        if (adminRoleRoutes == null || adminRoleRoutes.isEmpty()) {
            return roleRoutes;
        }

        // 过滤出所有一级菜单
        // List<XhyRoute> parentMenuRoutes = adminRoleRoutes.stream().filter(e -> e.getParentId() == 0).collect(Collectors.toList());

        // 过滤出所有的二级菜单的父级菜单 并入到 parentMenuRoutes 中 因为有的路由只有二级映射 那这个时候需要用二级生成一级
        List<Integer> parentIds = adminRoleRoutes.stream().map(XhyRoute::getParentId).filter(parentId -> parentId != 0).distinct().collect(Collectors.toList());
        List<XhyRoute> parentMenuRoutes = adminRouteQueryService.getRoutesByIds(parentIds);

        // 根据一级菜单分组其二级菜单
        Map<Integer, List<XhyRoute>> parentIdMapSonMenuRoute = adminRoleRoutes.stream().filter(e -> e.getParentId() != 0).collect(Collectors.groupingBy(XhyRoute::getParentId));
        for (XhyRoute parentMenuRoute : parentMenuRoutes) {
            AdminRouteVo.RoleRoute roleRoute = new AdminRouteVo.RoleRoute();
            List<XhyRoute> sonMenuRoutes = parentIdMapSonMenuRoute.getOrDefault(parentMenuRoute.getId(), new ArrayList<>());

            roleRoute.setParentMenu(parentMenuRoute);
            roleRoute.setSonMenu(sonMenuRoutes);
            roleRoutes.add(roleRoute);
        }

        return roleRoutes;
    }

    /**
     * 查询某个商会所有的 adminRole
     *
     * @param shId       商会id
     * @param adminLevel 管理员等级 超管3 高管2 普管1
     */
    @Override
    public List<XhyAdminRole> getAllAdminRole(Integer shId, Integer adminLevel) {
        // 实现已迁至 AdminRoleQueryService，此处保留对外方法做转发（#4049 环4）
        return adminRoleQueryService.getAllAdminRole(shId, adminLevel);
    }

    /**
     * 新增角色及其路由
     *
     * @param adminRole 角色
     * @param routeIds  路由
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addAdminRole(XhyAdminRole adminRole, List<Integer> routeIds) {
        if (adminRole == null || adminRole.getShId() == null || CommonUtil.isBlank(adminRole.getRoleName())) {
            throw new ValidateException("参数出错啦!");
        }

        Integer shId = adminRole.getShId();
        String roleName = adminRole.getRoleName();
        List<String> buttonPermission = adminRole.getButtonPermission();

        // 合法性校验
        XhyAdminRole oldAdminRole = getAdminRoleByName(shId, roleName);
        if (oldAdminRole != null) {
            throw new ValidateException("该角色名称已存在!");
        }

        List<Integer> savedRouteIds = filterAvailableRouteIds(adminRole, routeIds);
        // 角色和全部映射共同提交，校验失败不能留下无权限的新角色。
        Integer adminRoleId = insertAdminRole(shId, roleName, buttonPermission);

        // 插入其路由映射关系
        insertAdminRoleRoutes(shId, adminRoleId, savedRouteIds);
    }

    /**
     * 初始化协会默认角色 高级管理员、普通管理员和分会管理员
     *
     * @param shId 协会id
     */
    @Override
    public void addDefaultRoles(Integer shId) {
        ArrayList<XhyAdminRole> defaultRoles = new ArrayList<>();
        Date time = new Date();
        defaultRoles.add(getOneAdminRole(shId, "高级管理员", 2, true, time, PermissionEnum.getSeniorSpecificPermissions()));
        defaultRoles.add(getOneAdminRole(shId, "普通管理员", 1, true, time, PermissionEnum.getNormalSpecificPermissions()));
        defaultRoles.add(getOneAdminRole(shId, AdminRoleRouteRuleSupport.BRANCH_ADMIN_ROLE_NAME, 1, true, time, PermissionEnum.getNormalSpecificPermissions()));
        adminRoleMapper.batchInsertSelective(defaultRoles);
    }

    /**
     * 根据userId查询角色
     *
     * @param shId
     * @param userId
     * @return
     */
    @Override
    public List<String> getButtonPermission(Integer shId, Long userId) {
        return getButtonPermission(shId, userId, 0);
    }

    @Override
    public List<String> getButtonPermission(Integer shId, Long userId, Integer branchId) {
        List<XhyAdminUserRole> userRoles = adminUserRoleService.getAdminUserRoles(shId, Collections.singletonList(userId), branchId == null ? 0 : branchId);
        List<Integer> roleIds = userRoles.stream().map(XhyAdminUserRole::getAdminRoleId).collect(Collectors.toList());
        if (roleIds.isEmpty()) {
            return new ArrayList<>();
        }
        ZPExample example = new ZPExample(XhyAdminRole.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0)
                .andIn("id", roleIds);
        List<XhyAdminRole> adminRoles = adminRoleMapper.selectByExample(example);
        return adminRoles.stream().flatMap(e -> e.getButtonPermission().stream()).collect(Collectors.toList());
    }

    @Override
    public List<String> getEffectiveButtonPermission(Integer shId, XhyAdmin admin, Integer branchId) {
        if (admin == null) {
            return new ArrayList<>();
        }
        // 平台账号与超级管理员、技术支持不受角色限制，与菜单权限的放行口径一致
        if (admin.getShId() == 0 || AdminTypeEnum.isSuper(admin.getIsAdmin())) {
            return new ArrayList<>(PermissionEnum.getAllPermissions().toJavaList(String.class));
        }
        return getButtonPermission(shId, admin.getUserId(), branchId);
    }

    @Override
    public List<AdminRouteVo.RoleRoute> allRoutes(Integer shId) {
        List<XhyRoute> routerList = adminRouteQueryService.getRoutesByShId(shId).stream()
                .filter(route -> !AdminRoleRouteRuleSupport.isCommonRoute(route))
                .collect(Collectors.toList());
        return getRoleRoutes(routerList);
    }

    @Override
    public List<XhyAdminRole> getAdminRole(List<Integer> shIdList) {
        // 实现已迁至 AdminRoleQueryService，此处保留对外方法做转发（#4049 环4）
        return adminRoleQueryService.getAdminRole(shIdList);
    }

    @Override
    public boolean isRouteAvailableForRole(XhyAdminRole adminRole, XhyRoute route) {
        // 规则实现已迁至 AdminRoleRouteRuleSupport（零依赖），此处保留对外方法做转发（#4049 环4）
        return adminRoleRouteRuleSupport.isRouteAvailableForRole(adminRole, route);
    }

    @Override
    public List<Integer> filterAvailableRouteIds(XhyAdminRole adminRole, List<Integer> routeIds) {
        if (routeIds == null || routeIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<Integer> normalizedRouteIds = routeIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        // 旧客户端即使回传常用节点，也不能再建立独立常用授权或转换为原菜单授权。
        return adminRouteQueryService.getRoutesByIds(normalizedRouteIds).stream()
                .filter(route -> !AdminRoleRouteRuleSupport.isCommonRoute(route))
                .filter(route -> isRouteAvailableForRole(adminRole, route))
                .map(XhyRoute::getId)
                .collect(Collectors.toList());
    }

    /**
     * 获取一个adminRole对象
     *
     * @param shId             商会id
     * @param roleName         角色名
     * @param roleLevel        角色等级
     * @param defaulted        是否默认
     * @param buttonPermission 按钮权限
     */
    private XhyAdminRole getOneAdminRole(Integer shId, String roleName, Integer roleLevel, Boolean defaulted, Date time, List<String> buttonPermission) {
        XhyAdminRole newAdminRole = new XhyAdminRole();
        newAdminRole.setShId(shId);
        newAdminRole.setRoleName(roleName);
        newAdminRole.setRoleLevel(roleLevel);
        newAdminRole.setDefaulted(defaulted);
        newAdminRole.setCreateTime(time);
        newAdminRole.setUpdateTime(time);
        newAdminRole.setDeleted(false);
        newAdminRole.setButtonPermission(buttonPermission);
        return newAdminRole;
    }


    /**
     * 插入角色路由映射关系
     *
     * @param shId        商会id
     * @param adminRoleId 角色id
     * @param routeIds    路由id
     */
    private void insertAdminRoleRoutes(Integer shId, Integer adminRoleId, List<Integer> routeIds) {
        if (routeIds == null || routeIds.isEmpty()) {
            return;
        }
        // 获取路由信息
        List<XhyRoute> routes = adminRouteQueryService.getRoutesByIds(routeIds);
        // 获取其父级路由id
        routeIds.addAll(routes.stream().map(XhyRoute::getParentId).filter(e -> e != 0).collect(Collectors.toList()));
        // 插入其角色路由关系映射
        adminRoleRouteService.insertAdminRoleRoutes(shId, adminRoleId, routeIds.stream().distinct().collect(Collectors.toList()));
    }

    /**
     * 插入一个角色
     *
     * @param shId             商会id
     * @param roleName         角色名
     * @param buttonPermission 按钮权限
     * @return 插入记录的主键
     */
    private Integer insertAdminRole(Integer shId, String roleName, List<String> buttonPermission) {
        Date time = new Date();
        XhyAdminRole newAdminRole = getOneAdminRole(shId, roleName, 1, false, time, buttonPermission);
        adminRoleMapper.insertUseGeneratedKeys(newAdminRole);
        return newAdminRole.getId();
    }

    /**
     * 根据商会id和角色名获取某个协会的角色
     *
     * @param shId     商会id
     * @param roleName 角色名
     */
    private XhyAdminRole getAdminRoleByName(Integer shId, String roleName) {
        ZPExample example = new ZPExample(XhyAdminRole.class);
        example.and().andEqualTo("shId", shId).andEqualTo("roleName", roleName).andEqualTo("deleted", 0);
        return adminRoleMapper.selectByExampleLimitOne(example);
    }

    /**
     * 移除管理角色及其路由映射
     *
     * @param adminRole 管理角色
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeAdminRole(XhyAdminRole adminRole) {
        if (adminRole == null || adminRole.getId() == null || adminRole.getShId() == null) {
            throw new ValidateException("参数错误!");
        }

        Integer adminRoleId = adminRole.getId();
        Integer shId = adminRole.getShId();

        // 角色校验
        XhyAdminRole oldAdminRole = checkAdminRoleExist(adminRoleId, shId);
        if (Boolean.TRUE.equals(oldAdminRole.getDefaulted())) {
            throw new ValidateException("默认管理员角色无法删除!");
        }

        // 查询该角色在用户映射角色表中是否有记录
        List<XhyAdminUserRole> adminUserRoles = adminUserRoleService.getAdminUserRoles(shId, adminRoleId);
        if (!adminUserRoles.isEmpty()) {
            // 该角色已经被绑定了
            throw new ValidateException("该角色已经绑定了用户, 无法删除!");
        }

        // 移除adminRole的记录
        XhyAdminRole theAdminRole = new XhyAdminRole();
        theAdminRole.setId(adminRole.getId());
        theAdminRole.setDeleted(true);
        adminRoleMapper.updateByPrimaryKeySelective(theAdminRole);

        // 移除映射表的相关记录
        adminRoleRouteService.removeAdminRoleRoutes(shId, adminRoleId);
    }

    /**
     * 更新管理角色及其路由
     *
     * @param adminRole 管理角色
     * @param routes    管理角色的路由
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAdminRole(XhyAdminRole adminRole, List<Integer> routes) {
        if (adminRole == null || adminRole.getId() == null || adminRole.getShId() == null) {
            throw new ValidateException("参数错误!");
        }

        Integer adminRoleId = adminRole.getId();
        Integer shId = adminRole.getShId();

        // 角色校验
        XhyAdminRole oldAdminRole = checkAdminRoleExist(adminRoleId, shId);
        if (Boolean.TRUE.equals(oldAdminRole.getDefaulted()) && adminRole.getRoleName() != null
                && !Objects.equals(oldAdminRole.getRoleName(), adminRole.getRoleName())) {
            throw new ValidateException("默认管理员角色无法更名!");
        }
        if (Boolean.TRUE.equals(oldAdminRole.getDefaulted())) {
            adminRole.setRoleName(oldAdminRole.getRoleName());
        }
        adminRole.setDefaulted(oldAdminRole.getDefaulted());
        adminRole.setRoleLevel(oldAdminRole.getRoleLevel());

        List<Integer> savedRouteIds = filterAvailableRouteIds(adminRole, routes);
        // 旧管理小程序把空 path 当成不限权，保留本角色已有的旧常用映射用于兼容。
        // 这些映射不回显、不接受新增，也不参与 Console 快捷入口的原菜单权限判断。
        List<Integer> previousRouteIds = adminRoleRouteService
                .getAdminRoleRoutes(shId, Collections.singletonList(adminRoleId)).stream()
                .map(XhyAdminRoleRouting::getRouteId).distinct().collect(Collectors.toList());
        adminRouteQueryService.getRoutesByIds(previousRouteIds).stream()
                .filter(AdminRoleRouteRuleSupport::isCommonRoute)
                .map(XhyRoute::getId).forEach(savedRouteIds::add);

        // 移除映射表的相关记录
        adminRoleRouteService.removeAdminRoleRoutes(shId, adminRoleId);

        // 更新管理角色和路由映射
        adminRoleMapper.updateByPrimaryKeySelective(adminRole);
        insertAdminRoleRoutes(shId, adminRoleId, savedRouteIds);
    }

    /**
     * 检测管理角色是否存在 不存在则异常
     *
     * @param adminRoleId 管理角色的id
     */
    private XhyAdminRole checkAdminRoleExist(Integer adminRoleId, Integer shId) {
        // 查询要操作的目标
        XhyAdminRole oldAdminRole = adminRoleMapper.selectByPrimaryKey(adminRoleId);
        if (oldAdminRole == null || Boolean.TRUE.equals(oldAdminRole.getDeleted())
                || !Objects.equals(shId, oldAdminRole.getShId())) {
            throw new BizException(426, "无访问权限！");
        }
        return oldAdminRole;
    }

}
