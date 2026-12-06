package com.shy.db.service.support;

import com.shy.common.process.ProcessUserBo;
import com.shy.common.util.AssertUtils;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.XhyRoute;
import com.shy.db.service.AdminRoleRouteService;
import com.shy.db.service.AdminService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * 公文权限口径（统一在这里，避免"列表一个口径、详情另一个口径"）。
 * <p>
 * 「秘书处管理员」= 当前协会下拥有 {@code /process/document} 路由授权，**不用 PermissionEnum**：
 * 一期使用者只有秘书处管理员，菜单级路由授权足够，按钮级权限一期不做。
 */
@Component
public class DocumentPermissionSupport {

    /** 公文管理菜单根路径：授权命中它就是秘书处管理员 */
    private static final String DOCUMENT_ROUTE_PREFIX = "/process/document";

    /** 平台超管级别（与 ProcessApplicationService.checkAudit 的免校验阈值一致） */
    private static final int SUPER_ADMIN_LEVEL = 3;

    @Resource
    private AdminRoleRouteService adminRoleRouteService;
    @Resource
    private AdminService adminService;

    /**
     * 是否秘书处管理员：该协会下拥有公文管理菜单授权。
     * <p>
     * **平台超管（isAdmin≥3）直接放行**：超管是平台账号，在目标协会下没有 {@code xhy_admin_user_role} 记录，
     * 走"角色 → 路由"必然查不到任何菜单，否则超管调任何按路由判权的接口都会「无权限」。
     * 这与 {@code ProcessApplicationService.checkAudit} 里「isAdmin≥3 免校验」是同一口径。
     * <p>
     * 注意：草稿"仅拟稿人可见"是 SQL 层硬约束，超管也不受影响（设计明确要求管理员也看不到别人的草稿）。
     */
    public boolean isSecretariatAdmin(Integer shId, Long userId) {
        if (shId == null || userId == null) {
            return false;
        }
        XhyAdmin admin = adminService.getByUserId(userId);
        if (admin != null && admin.getIsAdmin() != null && admin.getIsAdmin() >= SUPER_ADMIN_LEVEL) {
            return true;
        }
        return hasDocumentRoute(shId, userId);
    }

    /** 按「角色 → 路由」判断是否拥有公文管理菜单授权 */
    private boolean hasDocumentRoute(Integer shId, Long userId) {
        if (shId == null || userId == null) {
            return false;
        }
        List<XhyRoute> routers = adminRoleRouteService.getRoutersByUserId(shId, userId);
        if (routers == null || routers.isEmpty()) {
            return false;
        }
        for (XhyRoute route : routers) {
            // 只比前缀：配置了 /process/document/list 或 /process/document/config 都算有权
            if (route != null && route.getRouting() != null
                    && route.getRouting().startsWith(DOCUMENT_ROUTE_PREFIX)) {
                return true;
            }
        }
        return false;
    }

    /** 列表/配置/授权等"管理员才能做"的动作，不满足直接抛错（前端不会调到这里） */
    public void assertSecretariatAdmin(Integer shId, Long userId) {
        AssertUtils.error(!isSecretariatAdmin(shId, userId), "无权限");
    }

    /**
     * 详情/预览/下载的读权限：管理员 ∪ 拟稿人 ∪ 当前待办处理人。
     * <p>
     * 「待办人」一律用引擎算出的 {@code processUserBo.userIds}（已覆盖本人/用户组/部门/机构管理员/分会职务），
     * 不自己拼组合。草稿的"仅本人"已在 SQL 层挡掉，这里不再重复判。
     */
    public void assertDocumentReadable(Integer shId, Long userId, Long applyUser, ProcessUserBo processUserBo) {
        if (Objects.equals(applyUser, userId)) {
            return;
        }
        if (processUserBo != null && processUserBo.getUserIds() != null
                && processUserBo.getUserIds().contains(userId)) {
            return;
        }
        AssertUtils.error(!isSecretariatAdmin(shId, userId), "公文不存在");
    }
}
