package com.shy.login.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.auth.entity.AccessToken;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.enums.Constants;
import com.shy.common.exception.BizException;
import com.shy.common.exception.NoAuthorityException;
import com.shy.common.util.AESUtil;
import com.shy.common.util.DescribeCaptchaResult;
import com.shy.common.util.Md5Util;
import com.shy.common.util.RedisUtil;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.service.AdminService;
import com.shy.db.service.AdminUserRoleService;
import com.shy.db.service.ChamberService;
import com.shy.db.util.TokenGenerator;
import com.shy.db.vo.AdminIdentityVo;
import com.shy.db.vo.ChamberInfo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 管理员登录：console 与管理小程序共用一套 checkMobile / 短信登录 / 密码登录 / ticket 登录 / 切换身份，
 * 以及管理员身份签发（QR 登录复用）。
 *
 * <p>两端差异只通过 {@link AdminChannel} 控制：默认身份策略、mina 权限校验、switchIdentity 的 shId 字段。</p>
 */
@Service
public class AdminLoginService {

    public enum AdminChannel {
        CONSOLE,
        MINA_CONSOLE
    }

    @Resource
    private LoginGuardService loginGuardService;
    @Resource
    private AdminService adminService;
    @Resource
    private AdminUserRoleService adminUserRoleService;
    @Resource
    private ChamberService chamberService;
    @Resource
    private TokenGenerator tokenGenerator;
    @Resource
    private RedisUtil redisUtil;
    @Resource
    private DescribeCaptchaResult describeCaptchaResult;

    /**
     * 管理员验证码登录前置校验：协会必须存在，手机号必须是该协会管理员或超管/销售。
     */
    public void checkMobile(String mobile, String chamberName) {
        TkChamber chamber = chamberService.getByName(chamberName);
        if (chamber == null) {
            throw new BizException(456, "请输入正确的协会名或手机号！");
        }
        Boolean isAdmin = adminService.checkMobileIsAdmin(chamber.getId(), mobile);
        if (!Boolean.TRUE.equals(isAdmin)) {
            isAdmin = adminService.checkMobileIsAdmin(0, mobile);
            if (!Boolean.TRUE.equals(isAdmin)) {
                throw new BizException(433, "请输入正确的协会名或手机号！");
            }
        }
    }

    /**
     * 管理员短信验证码登录；console 与 mina 共用，渠道只影响身份策略。
     */
    public Map<String, Object> loginByVerifyCode(AdminChannel channel, String mobile,
                                                 String verifyCode, String chamberName) {
        loginGuardService.verifySms(SmsCodeScene.ADMIN_LOGIN, mobile, verifyCode);

        TkChamber chamber = chamberService.getByName(chamberName);
        if (chamber == null) {
            throw new BizException(447, "请输入正确的协会名或手机号！");
        }

        Map<String, Object> result = new HashMap<>(8);
        Boolean checkAdmin = false;
        // 超管/销售：先按手机号查 sh_id=0 的管理员，再校验是否可管理当前协会
        XhyAdmin admin = adminService.getAdminByMobile(0, mobile, 2);
        if (admin != null) {
            checkAdmin = adminService.checkAdmin(admin, chamber);
        }

        // 非超管登录：当前协会已停用则拒绝
        if (admin == null && DateUtil.offsetDay(chamber.getExpireTime(), 0).before(new Date())) {
            throw new ValidateException("无法登录，抱歉您的产品已停用！");
        }

        // 普通管理员：按当前协会查手机号
        if (admin == null) {
            admin = adminService.getAdminByMobile(chamber.getId(), mobile, 1);
            if (admin == null) {
                throw new BizException(456, "请输入正确的协会名或手机号！");
            }
            checkAdmin = true;
        }
        if (!Boolean.TRUE.equals(checkAdmin)) {
            throw new NoAuthorityException();
        }

        AdminIdentityVo currentIdentity = channel == AdminChannel.MINA_CONSOLE
                ? applyMinaConsoleIdentity(result, admin, chamber.getId())
                : applyDefaultAdminIdentity(result, admin, chamber.getId());
        result.put("chamberInfo", chamber);
        result.put("z-token", AESUtil.aesEncrypt(chamber.getId().toString()));
        putBranchName(result, currentIdentity);

        loginGuardService.clearSms(SmsCodeScene.ADMIN_LOGIN, mobile);
        return result;
    }

    /**
     * 控制台密码登录；只保留 console 入口，不新增 mina 密码端点。
     */
    public Map<String, Object> loginByPassword(String mobile, String username, String password) throws NoSuchAlgorithmException {
        String newPassword = Md5Util.encoderByMd5(password);
        loginGuardService.checkAdminPassword(mobile);
        Integer shId = chamberService.selectShIdByName(username);
        if (null == shId) {
            throw new BizException(-1, "请输入正确的协会名");
        }

        XhyAdmin admin = adminService.getSuperAdminByMobileAndPassword(mobile, newPassword);
        if (null == admin) {
            loginGuardService.failAdminPassword(mobile);
            throw new BizException(-1, "用户名或密码错误，超过5次账号将被锁定！");
        }

        Map<String, Object> shInfo = assembleShInfo(admin, shId);
        loginGuardService.clearAdminPassword(mobile);
        return shInfo;
    }

    /**
     * 管理小程序 ticket 登录。
     */
    public Map<String, Object> loginByTicket(String ticket) {
        Object aId = redisUtil.get(Constants.WX_ADMIN_TICKET + ticket);
        if (aId == null) {
            throw new ValidateException("非法请求！");
        }
        long adminId = Long.parseLong(aId.toString());
        XhyAdmin admin = adminService.getById(adminId);
        if (admin == null || admin.getIsAdmin() == 0) {
            throw new BizException(567, "当前账号非管理员，无法登陆！");
        }

        Map<String, Object> result = new HashMap<>(4);
        result.put("shId", admin.getShId());
        AdminIdentityVo currentIdentity = applyMinaConsoleIdentity(result, admin, admin.getShId());
        result.put("z-token", AESUtil.aesEncrypt(admin.getShId().toString()));
        putBranchName(result, currentIdentity);
        return result;
    }

    /**
     * 切换身份：console/mina 共用；差异由 channel/loginShId 控制。
     */
    public Map<String, Object> switchIdentity(AdminChannel channel, Integer shId, Integer branchId,
                                              Long userId, Integer loginShId) {
        XhyAdmin admin = adminService.getByUserId(userId);
        if (admin == null) {
            throw new BizException(456, "无访问权限！");
        }
        checkSwitchIdentityAuthority(admin, shId);

        Map<String, Object> result = new HashMap<>(8);
        List<AdminIdentityVo> identityList = adminUserRoleService.getAdminIdentities(shId, admin);
        AdminIdentityVo currentIdentity = identityList.stream()
                .filter(e -> Objects.equals(e.getBranchId(), branchId == null ? 0 : branchId))
                .findFirst().orElse(null);
        if (currentIdentity == null) {
            throw new BizException(456, "无此管理员身份！");
        }
        if (channel == AdminChannel.MINA_CONSOLE && !canUseMinaConsole(admin)) {
            throw new BizException(568, "没有权限！");
        }

        // 切身份不是登录：console 传当前 token 的 shId（通常非 0，不会覆盖）；mina 明确传 null。
        applyAdminIdentity(result, admin, identityList, currentIdentity,
                channel == AdminChannel.MINA_CONSOLE ? null : loginShId);
        if (channel == AdminChannel.MINA_CONSOLE) {
            result.put("shId", shId);
        }
        result.put("z-token", AESUtil.aesEncrypt(shId.toString()));
        putBranchName(result, currentIdentity);
        return result;
    }

    /**
     * 控制台默认身份：取身份列表第一个；登录入口把选定协会作为 loginShId 传入。
     */
    public AdminIdentityVo applyDefaultAdminIdentity(Map<String, Object> result, XhyAdmin admin, Integer loginShId) {
        List<AdminIdentityVo> identityList = adminUserRoleService.getAdminIdentities(loginShId, admin);
        if (identityList == null) {
            identityList = new ArrayList<>();
        }
        AdminIdentityVo currentIdentity = identityList.isEmpty() ? new AdminIdentityVo() : identityList.get(0);
        if (currentIdentity.getBranchId() == null) {
            currentIdentity.setBranchId(0);
        }
        applyAdminIdentity(result, admin, identityList, currentIdentity, loginShId);
        return currentIdentity;
    }

    /**
     * 管理小程序默认身份：优先总会（branchId 为空/0），否则取第一个；同时校验管理小程序权限。
     */
    public AdminIdentityVo applyMinaConsoleIdentity(Map<String, Object> result, XhyAdmin admin, Integer loginShId) {
        List<AdminIdentityVo> identityList = adminUserRoleService.getAdminIdentities(loginShId, admin);
        AdminIdentityVo currentIdentity = getMinaConsoleIdentity(identityList);
        if (!canUseMinaConsole(admin) || currentIdentity == null) {
            throw new BizException(568, "没有权限！");
        }
        applyAdminIdentity(result, admin, identityList, currentIdentity, loginShId);
        return currentIdentity;
    }

    /**
     * 签发管理员令牌并回填响应；不负责 branchName。
     *
     * @param loginShId 登录时选定的协会；超管（DB sh_id=0）必须写入令牌，否则业务数据会落到 sh_id=0。
     *                  切换身份不是登录，传 null，避免反复改写商会 shId。
     */
    public void applyAdminIdentity(Map<String, Object> result, XhyAdmin admin,
                                   List<AdminIdentityVo> identityList, AdminIdentityVo currentIdentity,
                                   Integer loginShId) {
        if (identityList == null) {
            identityList = new ArrayList<>();
        }
        if (currentIdentity == null) {
            currentIdentity = identityList.isEmpty() ? new AdminIdentityVo() : identityList.get(0);
        }
        if (currentIdentity.getBranchId() == null) {
            currentIdentity.setBranchId(0);
        }

        XhyPrincipal principal = adminService.getPrincipal(admin.getId());
        if (principal == null) {
            throw new BizException(466, "管理员信息异常！");
        }
        principal.setAdminBranch(currentIdentity.getBranchId());
        principal.setIsAdmin(currentIdentity.getIsAdmin());
        // 超管登录：把登录时选定的协会写进令牌；普通管理员/切换身份不受影响。
        if (principal.getShId() != null && principal.getShId() == 0
                && principal.getIsAdmin() != null && principal.getIsAdmin() >= 2
                && loginShId != null) {
            principal.setShId(loginShId);
        }
        AccessToken token = tokenGenerator.getToken(principal);

        admin.setAdminBranch(currentIdentity.getBranchId());
        admin.setIsAdmin(currentIdentity.getIsAdmin());
        admin.setAdminRoleIds(currentIdentity.getAdminRoleIds());
        admin.setBranchIds(identityList.stream().map(AdminIdentityVo::getBranchId).collect(Collectors.toList()));
        admin.setIdentityList(identityList);

        result.put("token", token.getTokenValue());
        result.put("admin", admin);
        result.put("identityList", identityList);
        result.put("currentIdentity", currentIdentity);
    }

    /**
     * 各入口对 branchName 的写法一致：有分支机构才返回名称。
     */
    public void putBranchName(Map<String, Object> result, AdminIdentityVo currentIdentity) {
        result.put("branchName", currentIdentity != null && currentIdentity.getBranchId() != null
                && currentIdentity.getBranchId() > 0 ? currentIdentity.getBranchName() : null);
    }

    private Map<String, Object> assembleShInfo(XhyAdmin admin, Integer shId) {
        ChamberInfo chamber = chamberService.getDetail(shId);
        if (DateUtil.offsetDay(chamber.getExpireTime(), 0).before(new Date())) {
            throw new ValidateException("无法登录，抱歉您的产品已停用！");
        }
        chamber.setAppid(null);
        chamber.setSecret(null);

        Map<String, Object> map = new HashMap<>();
        map.put("chamber", chamber);
        map.put("haveBranch", chamber.getHaveBranch());
        map.put("admin", admin);
        applyDefaultAdminIdentity(map, admin, shId);
        map.put("z-token", AESUtil.aesEncrypt(chamber.getId().toString()));
        return map;
    }

    private void checkSwitchIdentityAuthority(XhyAdmin admin, Integer shId) {
        if (admin.getShId() != 0) {
            if (!Objects.equals(admin.getShId(), shId)) {
                throw new BizException(456, "无访问权限！");
            }
            return;
        }
        TkChamber chamber = chamberService.findById(shId);
        if (chamber == null || !adminService.checkAdmin(admin, chamber)) {
            throw new BizException(456, "无访问权限！");
        }
    }

    private AdminIdentityVo getMinaConsoleIdentity(List<AdminIdentityVo> identityList) {
        if (identityList == null || identityList.isEmpty()) {
            return null;
        }
        return identityList.stream()
                .filter(e -> e.getBranchId() == null || e.getBranchId() == 0)
                .findFirst()
                .orElse(identityList.get(0));
    }

    private boolean canUseMinaConsole(XhyAdmin admin) {
        return admin.getCanMinaConsole() == null || admin.getCanMinaConsole();
    }
}
