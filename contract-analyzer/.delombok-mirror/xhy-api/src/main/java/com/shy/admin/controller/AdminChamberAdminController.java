package com.shy.admin.controller;

import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.OperateLogParam;
import com.shy.common.annotation.RequestShId;
import com.shy.common.annotation.RequestUser;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.*;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.login.service.AdminLoginService;
import com.shy.login.service.AdminLoginService.AdminChannel;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

/**
 * @author XQKJ_006
 */
@RestController
@RequestMapping("/admin/chamber_admin")
public class AdminChamberAdminController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AdminChamberAdminController.class);
    @Resource
    private ChamberAdminService chamberAdminService;
    @Autowired
    private TokenUtils tokenUtils;
    @Autowired
    private AdminOpLogService adminOpLogService;
    @Autowired
    private AdminService adminService;
    @Autowired
    private AdminUserRoleService adminUserRoleService;
    @Resource
    private CacheService cacheService;
    @Resource
    private AdminLoginService adminLoginService;

    /**
     * 后端缓存
     */
    @PostMapping("saveCache")
    public Object saveCache(@RequestShId Integer shId, @Validated(Valid.Create.class) @RequestBody XhyCache cache) {
        cache.setShId(shId);
        cacheService.saveCache(cache);
        return ResponseUtil.ok();
    }

    @GetMapping("searchCache")
    public Object searchCache(@RequestShId Integer shId, @RequestParam String key) {
        return ResponseUtil.ok(cacheService.searchCache(shId, key));
    }

    @PostMapping("removeCache")
    public Object removeCache(@RequestShId Integer shId, @RequestParam String key) {
        cacheService.removeCache(shId, key);
        return ResponseUtil.ok();
    }

    /**
     * 验证码登录校验手机号
     *
     * @param mobile
     * @param chamberName
     * @return
     */
    @PostMapping("checkMobile")
    public Object checkMobile(@RequestParam String mobile, @RequestParam String chamberName) {
        adminLoginService.checkMobile(mobile, chamberName);
        return ResponseUtil.ok();
    }

    @PostMapping("logout")
    public Object logout(HttpServletRequest request) {
        tokenUtils.removeToken(request);
        return ResponseUtil.ok();
    }

    @PostMapping("loginByVerifyCode")
    public Object loginByVerifyCode(@RequestParam String mobile, @RequestParam String verifyCode, @RequestParam String chamberName) {
        return ResponseUtil.ok(adminLoginService.loginByVerifyCode(AdminChannel.CONSOLE, mobile, verifyCode, chamberName));
    }

    @PostMapping("/login")
    public Object getLogin(@RequestParam String mobile, @OperateLogParam @RequestParam String username, @RequestParam String password) throws NoSuchAlgorithmException {
        return ResponseUtil.ok(adminLoginService.loginByPassword(mobile, username, password));
    }

    @GetMapping("opLogs")
    public Object opLogs(@RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer page, Integer type, @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> opLogs = adminOpLogService.getOpLogs(shId, type, page, size);
        return ResponseUtil.ok(opLogs);
    }

    @GetMapping("getAdminByUserId")
    @Operation(summary = "获取当前人员的管理员信息")
    public Object getMemberUserById(@RequestShId Integer shId, @RequestParam Long userId, @RequestUser Long currentUserId) {
        return ResponseUtil.ok(chamberAdminService.getMemberUserById(shId, userId, currentUserId));
    }

    @PostMapping("switchIdentity")
    public Object switchIdentity(@RequestShId Integer shId, @RequestParam Integer branchId, @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(adminLoginService.switchIdentity(AdminChannel.CONSOLE, shId, branchId, principal.getUserId(), principal.getShId()));
    }

    @GetMapping("adminList")
    public Object adminList(@RequestShId Integer shId, @LoginInfo XhyPrincipal principal) {
        List<XhyAdmin> adminList = adminService.getAdminList(shId, 1);
        // 导出任务数只对超管/技术支持可见
        if (principal.getIsAdmin() < 3) {
            adminList.forEach(e -> e.setExportTaskLimit(null));
        }
        // 设置用户角色信息
        adminUserRoleService.setUserRoleInfo(shId, adminList);
        return ResponseUtil.ok(adminList);
    }

    @PostMapping("updateAdmin")
    public Object updateAdmin(@RequestShId Integer shId, @RequestBody XhyAdmin admin, @LoginInfo XhyPrincipal principal) {
        chamberAdminService.updateAdmin(admin, shId, principal);
        return ResponseUtil.ok();
    }

    @PostMapping("refreshAppKey")
    public Object refreshAppKey(@RequestUser Long userId) {
        return ResponseUtil.ok(adminService.refreshAppKey(userId));
    }
}
