package com.shy.db.service.support;

import com.shy.db.entity.XhyAdminRole;
import com.shy.db.entity.XhyRoute;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 常用节点分类与分会管理员路由可见性规则（admin 域，零依赖纯规则）。
 * <p>
 * 由 {@code XhyAdminRoleServiceImpl} 的分会规则迁出，并集中维护常用节点识别，
 * 供 {@code XhyAdminRoleServiceImpl}（对外方法转发，保持接口签名不变）与 {@code AdminRoleRouteServiceImpl}
 * （原先经 XhyAdminRoleService 调用）共用，避免规则重复实现。
 * 迁出后 AdminRoleRouteServiceImpl 不再注入 XhyAdminRoleService，断开
 * {@code AdminRoleRouteServiceImpl ⇄ XhyAdminRoleServiceImpl ⇄ AdminUserRoleServiceImpl} 的循环依赖
 * （xhy Bean 循环依赖治理 #4049 环4）。
 * <p>
 * 约束：本类不依赖任何 Service/Mapper，仅承载纯规则。
 */
@Component
public class AdminRoleRouteRuleSupport {

    public static final String COMMON_PARENT_PATH = "/commfunc";

    /** 旧常用节点仍用于兼容历史客户端，但不再作为可配置或授权的原菜单。 */
    public static boolean isCommonRoute(XhyRoute route) {
        if (route == null) {
            return false;
        }
        String routing = route.getRouting();
        return COMMON_PARENT_PATH.equals(routing)
                || (routing != null && routing.startsWith(COMMON_PARENT_PATH + "/"));
    }

    /** 分会管理员角色名（原 XhyAdminRoleServiceImpl 常量原样迁移） */
    public static final String BRANCH_ADMIN_ROLE_NAME = "分会管理员";

    /** 分会管理员受限路由前缀（原 XhyAdminRoleServiceImpl 常量原样迁移） */
    public static final Set<String> BRANCH_ADMIN_RESTRICTED_ROUTES = new HashSet<>(Arrays.asList(
            "/finance", "/set", "/process", "/stat"
    ));

    /**
     * 非分会管理员不受限；分会管理员排除常用节点，再按既有受限路由前缀判断。
     */
    public boolean isRouteAvailableForRole(XhyAdminRole adminRole, XhyRoute route) {
        if (adminRole == null || route == null || !BRANCH_ADMIN_ROLE_NAME.equals(adminRole.getRoleName())) {
            return true;
        }
        if (isCommonRoute(route)) {
            return false;
        }
        String routing = route.getRouting();
        if (routing == null) {
            return false;
        }
        return BRANCH_ADMIN_RESTRICTED_ROUTES.stream()
                .noneMatch(parentRouting -> routing.equals(parentRouting) || routing.startsWith(parentRouting + "/"));
    }
}
