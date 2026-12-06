package com.shy.db.service.impl;

import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.exception.BizException;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.XhyAdminRole;
import com.shy.db.entity.XhyAdminUserRole;
import com.shy.db.service.AdminService;
import com.shy.db.service.AdminUserRoleService;
import com.shy.db.service.ChamberAdminService;
import com.shy.db.service.ChamberRoutingService;
import com.shy.db.service.ChamberService;
import com.shy.db.service.XhyAdminRoleService;
import com.shy.db.vo.AdminIdentityVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 协会管理员管理实现。
 */
@Service
public class ChamberAdminServiceImpl implements ChamberAdminService {

    @Autowired
    private AdminService adminService;
    @Autowired
    private ChamberService chamberService;
    @Autowired
    private XhyAdminRoleService adminRoleService;
    @Autowired
    private AdminUserRoleService adminUserRoleService;
    @Autowired
    private ChamberRoutingService chamberRoutingService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAdmin(XhyAdmin admin, Integer shId, XhyPrincipal principal) {
        if (admin == null || admin.getUserId() == null) {
            throw new BizException(456, "参数错误！");
        }
        // 管理员归属只认登录令牌，请求体里的 shId 不参与目标租户判定
        admin.setShId(shId);
        checkUpdateAdminAuthority(admin, principal, shId);

        // 导出任务数只有超管/技术支持可配置，其余操作人提交的值丢弃（null 不更新；新增走库默认值 1）
        if (principal.getIsAdmin() < 3) {
            admin.setExportTaskLimit(null);
        } else if (admin.getExportTaskLimit() != null && admin.getExportTaskLimit() < 1) {
            throw new BizException(456, "导出任务数不能小于1！");
        }
        chamberRoutingService.updateAdmin(admin);
    }

    @Override
    public XhyAdmin getMemberUserById(Integer shId, Long userId, Long currentUserId) {
        XhyAdmin admin = adminService.getByUserId(userId);
        // 平台账号自身 shId=0，允许在当前登录协会下查看自己的管理员信息；其他账号必须属于当前租户
        boolean selfPlatformAdmin = admin != null && Objects.equals(admin.getShId(), 0)
                && Objects.equals(admin.getUserId(), currentUserId);
        if (admin == null || (!Objects.equals(admin.getShId(), shId) && !selfPlatformAdmin)) {
            throw new BizException(456, "当前账号非管理员！");
        }

        // 设置用户角色 id 用于显示用户管理员角色信息
        List<XhyAdminUserRole> adminUserRoles = adminUserRoleService.getAdminUserRoles(shId,
                Collections.singletonList(userId));
        admin.setAdminRoleIds(adminUserRoles.stream().map(XhyAdminUserRole::getAdminRoleId).collect(Collectors.toList()));
        admin.setBranchIds(adminUserRoles.stream()
                .map(e -> e.getBranchId() == null ? 0 : e.getBranchId())
                .distinct().collect(Collectors.toList()));
        admin.setIdentityList(adminUserRoleService.getAdminIdentities(shId, admin));
        return admin;
    }

    /**
     * 校验当前操作人是否有权编辑目标管理员。
     */
    private void checkUpdateAdminAuthority(XhyAdmin admin, XhyPrincipal principal, Integer shId) {
        // 目标租户只能来自当前登录令牌，请求体 shId 已由控制器覆盖
        XhyAdmin currentAdmin = adminService.getByUserId(principal.getUserId());
        if (currentAdmin == null) {
            throw new BizException(456, "无访问权限！");
        }
        // xhy_admin.id 即 user_id，一个 userId 只有一条管理员行；软删行也必须属于当前租户，避免被跨租户接管/复活
        XhyAdmin targetAdmin = adminService.getByUserIdWithDeleted(admin.getUserId());
        if (targetAdmin != null && !Objects.equals(targetAdmin.getShId(), shId)) {
            throw new BizException(456, "无访问权限！");
        }
        boolean superAdmin = Objects.equals(currentAdmin.getShId(), 0);
        boolean seniorSelfUpdate = false;
        if (superAdmin) {
            TkChamber chamber = chamberService.findById(shId);
            if (chamber == null || !adminService.checkAdmin(currentAdmin, chamber)) {
                throw new BizException(456, "无访问权限！");
            }
        } else {
            if (!Objects.equals(currentAdmin.getShId(), shId) || principal.getIsAdmin() < 2) {
                throw new BizException(456, "无访问权限！");
            }
            seniorSelfUpdate = principal.getIsAdmin() == 2 && Objects.equals(principal.getUserId(), admin.getUserId());
            if (!seniorSelfUpdate && targetAdmin != null && targetAdmin.getIsAdmin() != null
                    && targetAdmin.getIsAdmin() >= principal.getIsAdmin()) {
                throw new BizException(456, "无访问权限！");
            }
        }

        Map<Integer, XhyAdminRole> roleMap = adminRoleService.getAllAdminRole(admin.getShId(), null)
                .stream().collect(Collectors.toMap(XhyAdminRole::getId, e -> e, (a, b) -> a));
        if (seniorSelfUpdate) {
            checkSeniorSelfUpdate(admin, targetAdmin, roleMap);
            return;
        }

        if (admin.getIsAdmin() != null && admin.getIsAdmin() == 0) {
            return;
        }
        List<Integer> adminRoleIds = getSubmitAdminRoleIds(admin);
        if (adminRoleIds.isEmpty()) {
            throw new BizException(456, "请选择管理角色！");
        }
        for (Integer adminRoleId : adminRoleIds) {
            XhyAdminRole role = roleMap.get(adminRoleId);
            if (role == null) {
                throw new BizException(456, "管理角色不存在！");
            }
            if (!superAdmin && role.getRoleLevel() != null && role.getRoleLevel() >= principal.getIsAdmin()) {
                throw new BizException(456, "无权设置该管理角色！");
            }
        }
    }

    /**
     * 高级管理员自更新时只允许追加分支机构身份，不能修改总会身份。
     */
    private void checkSeniorSelfUpdate(XhyAdmin admin, XhyAdmin targetAdmin, Map<Integer, XhyAdminRole> roleMap) {
        if (targetAdmin == null || (admin.getIsAdmin() != null && admin.getIsAdmin() == 0)
                || admin.getIdentityList() == null || admin.getIdentityList().isEmpty()) {
            throw new BizException(456, "高级管理员只能给自己追加分支机构身份！");
        }

        Map<Integer, Set<Integer>> submittedIdentityMap = new HashMap<>();
        for (AdminIdentityVo identity : admin.getIdentityList()) {
            if (identity == null || identity.getAdminRoleIds() == null || identity.getAdminRoleIds().isEmpty()) {
                throw new BizException(456, "每个身份至少包含一个管理角色！");
            }
            Integer branchId = identity.getBranchId() == null ? 0 : identity.getBranchId();
            Set<Integer> roleIds = identity.getAdminRoleIds().stream()
                    .filter(Objects::nonNull).collect(Collectors.toSet());
            if (roleIds.isEmpty() || submittedIdentityMap.put(branchId, roleIds) != null) {
                throw new BizException(456, "分支机构身份不能重复！");
            }
        }

        Map<Integer, Set<Integer>> currentIdentityMap = adminUserRoleService.getAdminIdentities(
                        admin.getShId(), targetAdmin).stream()
                .collect(Collectors.toMap(
                        identity -> identity.getBranchId() == null ? 0 : identity.getBranchId(),
                        identity -> new HashSet<>(identity.getAdminRoleIds() == null
                                ? Collections.emptyList() : identity.getAdminRoleIds()),
                        (first, second) -> first
                ));
        Set<Integer> currentHeadRoleIds = currentIdentityMap.get(0);
        if (currentHeadRoleIds == null || !Objects.equals(currentHeadRoleIds, submittedIdentityMap.get(0))) {
            throw new BizException(456, "总会高级管理员身份不能修改或删除！");
        }

        for (Map.Entry<Integer, Set<Integer>> submittedIdentity : submittedIdentityMap.entrySet()) {
            Set<Integer> currentRoleIds = currentIdentityMap.getOrDefault(submittedIdentity.getKey(),
                    Collections.emptySet());
            for (Integer roleId : submittedIdentity.getValue()) {
                XhyAdminRole role = roleMap.get(roleId);
                if (role == null) {
                    throw new BizException(456, "管理角色不存在！");
                }
                if (submittedIdentity.getKey() > 0 && role.getRoleLevel() != null
                        && role.getRoleLevel() >= 2 && !currentRoleIds.contains(roleId)) {
                    throw new BizException(456, "分支机构身份不能选择高级管理员角色！");
                }
            }
        }

        admin.setIsAdmin(targetAdmin.getIsAdmin());
        admin.setAppKey(null);
        admin.setKeyGenTime(null);
        admin.setCreateTime(null);
        admin.setUpdateTime(null);
        admin.setDeleted(null);
    }

    private List<Integer> getSubmitAdminRoleIds(XhyAdmin admin) {
        if (admin.getIdentityList() != null && !admin.getIdentityList().isEmpty()) {
            return admin.getIdentityList().stream()
                    .filter(Objects::nonNull)
                    .filter(e -> e.getAdminRoleIds() != null)
                    .flatMap(e -> e.getAdminRoleIds().stream())
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.toList());
        }
        if (admin.getAdminRoleIds() == null) {
            return new ArrayList<>();
        }
        return admin.getAdminRoleIds().stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
    }
}
