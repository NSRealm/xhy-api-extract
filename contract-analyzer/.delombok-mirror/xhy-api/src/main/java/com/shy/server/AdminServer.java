package com.shy.server;

import com.shy.common.bo.AdminBo;
import com.shy.common.util.SequenceUtils;
import com.shy.common.vo.ExpertReviewVo;
import com.shy.common.vo.ExpertSimpleInfo;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.db.vo.AdminRouteVo;
import org.apache.ibatis.annotations.Param;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/server/admin")
public class AdminServer {

    @Resource
    private AdminService adminService;
    @Resource
    private AdminRoleRouteService adminRoleRouteService;
    @Resource
    private XhyAdminRoleService adminRoleService;
    @Resource
    private SecretariatDeptService secretariatDeptService;

    @GetMapping("getByUserId")
    XhyAdmin getByUserId(@RequestParam Long userId){
        return adminService.getByUserId(userId);
    }

    /**
     * 内网接口：取管理员所在的秘书处部门 id（declare-service 项目申报列表按部门过滤用）。
     * <p>
     * shId/userId 由调用方显式传入；userId ≤ 0（登录态缺失）时 Service 直接返回空集合、不查库。
     */
    @GetMapping("listDeptIdsByUserId")
    public List<Long> listDeptIdsByUserId(@RequestParam Integer shId, @RequestParam Long userId) {
        return secretariatDeptService.getDeptIdsByUserId(shId, userId);
    }

    /**
     * 内网接口：取本协会全部未删除部门 id（declare-service 保存申报时校验管理部门归属用，
     * 与部门下拉 {@code /admin/secretariatDept/all} 同源数据）；shId ≤ 0 时返回空集合。
     */
    @GetMapping("listDeptIds")
    public List<Long> listDeptIds(@RequestParam Integer shId) {
        return secretariatDeptService.getDeptIds(shId);
    }

    /**
     * 与协会详情接口拼 rolePath 的规则相同：超管看协会全部菜单，其余按本人角色。
     */
    @GetMapping("hasMenu")
    public boolean hasMenu(@RequestParam Integer shId, @RequestParam Long userId,
                           @RequestParam(defaultValue = "0") Integer adminBranch,
                           @RequestParam String parentRouting, @RequestParam String routing) {
        if (shId == null || userId == null || parentRouting == null || routing == null) {
            return false;
        }
        XhyAdmin admin = adminService.getByUserId(userId);
        if (admin == null) {
            return false;
        }
        List<XhyRoute> routers = loadRouters(shId, userId, adminBranch, admin);
        List<AdminRouteVo.RoleRoute> roleRoutes = adminRoleService.getRoleRoutes(routers);
        for (AdminRouteVo.RoleRoute roleRoute : roleRoutes) {
            if (roleRoute.getParentMenu() == null || !parentRouting.equals(roleRoute.getParentMenu().getRouting())) {
                continue;
            }
            if (roleRoute.getSonMenu() == null) {
                continue;
            }
            for (XhyRoute son : roleRoute.getSonMenu()) {
                if (routing.equals(son.getRouting())) {
                    return true;
                }
            }
        }
        return false;
    }

    private List<XhyRoute> loadRouters(Integer shId, Long userId, Integer adminBranch, XhyAdmin admin) {
        boolean platformAdmin = admin.getShId() != null && admin.getShId() == 0;
        Integer isAdmin = admin.getIsAdmin() == null ? 0 : admin.getIsAdmin();
        if (platformAdmin || isAdmin == 3) {
            return adminRoleRouteService.getRoutersByUserId(shId, 0L);
        }
        Long routeUserId = isAdmin > 2 ? 0L : userId;
        return adminRoleRouteService.getRoutersByUserId(shId, routeUserId, adminBranch == null ? 0 : adminBranch);
    }

}
