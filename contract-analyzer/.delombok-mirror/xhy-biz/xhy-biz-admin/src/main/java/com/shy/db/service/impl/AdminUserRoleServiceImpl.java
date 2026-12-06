package com.shy.db.service.impl;

import com.shy.common.bo.ChamberBranchBo;

import com.shy.db.dao.XhyAdminUserRoleMapper;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.XhyAdminRole;
import com.shy.db.entity.XhyAdminUserRole;
import com.shy.db.service.AdminRoleQueryService;
import com.shy.db.service.AdminUserRoleService;
import com.shy.db.spi.member.ChamberBranchReadSpi;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.AdminIdentityVo;
import com.shy.common.util.AssertUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AdminUserRoleServiceImpl implements AdminUserRoleService {

    @Autowired
    private XhyAdminUserRoleMapper adminUserRoleMapper;
    // 管理端角色读查询走 AdminRoleQueryService（只依赖 mapper），不再在调用方复制查询条件：
    // 断开 AdminUserRoleService ⇄ XhyAdminRoleService 环（xhy Bean 循环依赖治理 #4049 环4）
    @Autowired
    private AdminRoleQueryService adminRoleQueryService;
    @Autowired
    private ChamberBranchReadSpi chamberBranchReadSpi;

    /**
     * 根据商会id 和 角色id在 管理角色和用户映射表中查询记录
     *
     * @param shId        商会id
     * @param adminRoleId 角色id
     */
    @Override
    public List<XhyAdminUserRole> getAdminUserRoles(Integer shId, Integer adminRoleId) {
        ZPExample example = new ZPExample(XhyAdminUserRole.class);
        example.and().andEqualTo("shId", shId).andEqualTo("adminRoleId", adminRoleId).andEqualTo("deleted", 0);
        return adminUserRoleMapper.selectByExample(example);
    }

    /**
     * 根据商会id 和 用户id在 管理角色和用户映射表中查询记录
     *
     * @param shId    商会id
     * @param userIds 用户id
     */
    @Override
    public List<XhyAdminUserRole> getAdminUserRoles(Integer shId, List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return new ArrayList<>();
        }
        ZPExample example = new ZPExample(XhyAdminUserRole.class);
        example.and().andEqualTo("shId", shId).andIn("userId", userIds).andEqualTo("deleted", 0);
        return adminUserRoleMapper.selectByExample(example);
    }

    @Override
    public List<XhyAdminUserRole> getAdminUserRoles(Integer shId, List<Long> userIds, Integer branchId) {
        if (userIds == null || userIds.isEmpty()) {
            return new ArrayList<>();
        }
        ZPExample example = new ZPExample(XhyAdminUserRole.class);
        example.and().andEqualTo("shId", shId).andIn("userId", userIds)
                .andEqualTo("branchId", branchId == null ? 0 : branchId).andEqualTo("deleted", 0);
        return adminUserRoleMapper.selectByExample(example);
    }

    @Override
    public List<XhyAdminUserRole> getAdminUserRolesByBranches(Integer shId, List<Integer> branchIds) {
        if (branchIds == null || branchIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<Integer> normalizedBranchIds = branchIds.stream().map(e -> e == null ? 0 : e).distinct().collect(Collectors.toList());
        ZPExample example = new ZPExample(XhyAdminUserRole.class);
        example.and().andEqualTo("shId", shId).andIn("branchId", normalizedBranchIds).andEqualTo("deleted", 0);
        return adminUserRoleMapper.selectByExample(example);
    }

    @Override
    public List<Long> getAdminUserIdsByBranches(Integer shId, List<Integer> branchIds) {
        return getAdminUserRolesByBranches(shId, branchIds).stream()
                .map(XhyAdminUserRole::getUserId).distinct().collect(Collectors.toList());
    }

    /**
     * 根据管理角色设置管理员等级
     */
    @Override
    public void setAdminLevel(Integer shId, XhyAdmin admin) {
        // 没绑定管理角色
        if (admin.getAdminRoleIds() == null || admin.getAdminRoleIds().isEmpty()) {
            return;
        }

        // 绑定了角色的情况 至少是管理员
        admin.setIsAdmin(1);
        // 找出该协会高管角色id
        List<Integer> highLevelAdminRoleIds = adminRoleQueryService.getAllAdminRole(shId)
                .stream().filter(e -> 2 == e.getRoleLevel()).map(XhyAdminRole::getId).collect(Collectors.toList());
        // 如果这个用户绑定了高级管理员 isAdmin就是 2
        for (Integer eachRoleId : admin.getAdminRoleIds()) {
            if (highLevelAdminRoleIds.contains(eachRoleId)) {
                admin.setIsAdmin(2);
                break;
            }
        }
    }

    /**
     * 更新 用户角色关系映射表
     *
     * @param shId         商会id
     * @param userId       用户id
     * @param adminRoleIds 角色id
     */
    @Override
    public void updateAdminUserRole(Integer shId, Long userId, List<Integer> adminRoleIds) {
        updateAdminUserRole(shId, userId, Collections.singletonList(0), adminRoleIds);
    }

    @Override
    public void updateAdminUserRole(Integer shId, Long userId, List<Integer> branchIds, List<Integer> adminRoleIds) {
        // 移除旧的用户角色映射
        removeAdminUserRoles(shId, userId);

        // 新增用户角色映射
        addAdminUserRoles(shId, userId, branchIds, adminRoleIds);
    }

    @Override
    public void updateAdminUserRoleByIdentities(Integer shId, Long userId, List<AdminIdentityVo> identityList) {
        List<AdminIdentityVo> normalizedIdentities = normalizeIdentities(identityList);
        if (normalizedIdentities.isEmpty()) {
            return;
        }
        removeAdminUserRoles(shId, userId);

        ArrayList<XhyAdminUserRole> newAdminUserRoles = new ArrayList<>();
        for (AdminIdentityVo identity : normalizedIdentities) {
            Integer branchId = identity.getBranchId() == null ? 0 : identity.getBranchId();
            for (Integer adminRoleId : identity.getAdminRoleIds()) {
                XhyAdminUserRole adminUserRole = new XhyAdminUserRole();
                adminUserRole.setShId(shId);
                adminUserRole.setAdminRoleId(adminRoleId);
                adminUserRole.setBranchId(branchId);
                adminUserRole.setUserId(userId);
                newAdminUserRoles.add(adminUserRole);
            }
        }
        adminUserRoleMapper.batchInsertSelective(newAdminUserRoles);
    }

    /**
     * 新增用户角色映射
     *
     * @param shId         商会id
     * @param userId       用户id
     * @param adminRoleIds 管理角色id
     */
    private void addAdminUserRoles(Integer shId, Long userId, List<Integer> branchIds, List<Integer> adminRoleIds) {
        if (adminRoleIds == null || adminRoleIds.isEmpty()) {
            return;
        }
        List<Integer> normalizedBranchIds = normalizeBranchIds(branchIds, 0);

        // 根据角色id 生成映射记录
        ArrayList<XhyAdminUserRole> newAdminUserRoles = new ArrayList<>();
        for (Integer branchId : normalizedBranchIds) {
            for (Integer adminRoleId : adminRoleIds) {
                XhyAdminUserRole adminUserRole = new XhyAdminUserRole();
                adminUserRole.setShId(shId);
                adminUserRole.setAdminRoleId(adminRoleId);
                adminUserRole.setBranchId(branchId);
                adminUserRole.setUserId(userId);
                newAdminUserRoles.add(adminUserRole);
            }
        }

        adminUserRoleMapper.batchInsertSelective(newAdminUserRoles);
    }

    /**
     * 根据商会id和 用户id 移除用户角色映射记录
     *
     * @param shId   商会id
     * @param userId 用户id
     */
    private void removeAdminUserRoles(Integer shId, Long userId) {
        // 先根据 商会id 和 用户 id 查询用户角色映射记录
        List<XhyAdminUserRole> adminUserRoles = getAdminUserRoles(shId, Collections.singletonList(userId));
        if (adminUserRoles.isEmpty()) {
            return;
        }
        for (XhyAdminUserRole eachOne : adminUserRoles) {
            eachOne.setDeleted(true);
        }
        adminUserRoleMapper.batchUpdateSelective(adminUserRoles);
    }

    /**
     * 给管理员用户列表设置角色id
     *
     * @param shId      商会id
     * @param adminList 管理员用户列表
     */
    @Override
    public void setUserRoleInfo(Integer shId, List<XhyAdmin> adminList) {
        if (adminList == null || adminList.isEmpty()) {
            return;
        }

        // 获取 用户id 映射角色
        List<Long> userIds = adminList.stream().map(XhyAdmin::getUserId).collect(Collectors.toList());
        List<XhyAdminUserRole> adminUserRoles = getAdminUserRoles(shId, userIds);
        Map<Long, List<Integer>> userIdMapAdminRoleIds = adminUserRoles.stream()
                .collect(Collectors.groupingBy(XhyAdminUserRole::getUserId,
                        Collectors.mapping(XhyAdminUserRole::getAdminRoleId, Collectors.collectingAndThen(Collectors.toList(), e -> e.stream().distinct().collect(Collectors.toList())))));
        Map<Long, List<Integer>> userIdMapBranchIds = adminUserRoles.stream()
                .collect(Collectors.groupingBy(XhyAdminUserRole::getUserId,
                        Collectors.mapping(e -> e.getBranchId() == null ? 0 : e.getBranchId(), Collectors.collectingAndThen(Collectors.toList(), e -> e.stream().distinct().collect(Collectors.toList())))));

        // 给用户设置角色信息
        for (XhyAdmin eachUser : adminList) {
            eachUser.setAdminRoleIds(userIdMapAdminRoleIds.getOrDefault(eachUser.getUserId(), null));
            eachUser.setBranchIds(userIdMapBranchIds.getOrDefault(eachUser.getUserId(), normalizeBranchIds(null, eachUser.getAdminBranch())));
            eachUser.setIdentityList(getAdminIdentities(shId, eachUser));
        }
    }

    @Override
    public List<AdminIdentityVo> getAdminIdentities(Integer shId, XhyAdmin admin) {
        if (admin == null || admin.getUserId() == null) {
            return new ArrayList<>();
        }
        List<XhyAdminUserRole> adminUserRoles = getAdminUserRoles(shId, Collections.singletonList(admin.getUserId()));
        if (adminUserRoles.isEmpty()) {
            return Collections.singletonList(buildIdentity(shId, admin.getAdminBranch(), new ArrayList<>(), admin.getIsAdmin()));
        }

        Map<Integer, List<Integer>> branchRoleIdsMap = adminUserRoles.stream()
                .collect(Collectors.groupingBy(e -> e.getBranchId() == null ? 0 : e.getBranchId(),
                        Collectors.mapping(XhyAdminUserRole::getAdminRoleId, Collectors.collectingAndThen(Collectors.toList(), e -> e.stream().distinct().collect(Collectors.toList())))));

        List<AdminIdentityVo> identities = branchRoleIdsMap.entrySet().stream()
                .map(e -> buildIdentity(shId, e.getKey(), e.getValue(), getAdminLevelByRoleIds(shId, e.getValue(), admin.getIsAdmin())))
                .sorted(Comparator.comparing((AdminIdentityVo e) -> e.getBranchId() == null || e.getBranchId() == 0 ? 0 : 1)
                        .thenComparing(e -> e.getBranchId() == null ? 0 : e.getBranchId()))
                .collect(Collectors.toList());
        return identities;
    }

    private AdminIdentityVo buildIdentity(Integer shId, Integer branchId, List<Integer> adminRoleIds, Integer fallbackAdminLevel) {
        Integer normalizedBranchId = branchId == null ? 0 : branchId;
        AdminIdentityVo identity = new AdminIdentityVo();
        identity.setBranchId(normalizedBranchId);
        identity.setBranchName("总会");
        identity.setBranchType(0);
        identity.setAdminRoleIds(adminRoleIds == null ? new ArrayList<>() : adminRoleIds);
        identity.setIsAdmin(fallbackAdminLevel == null ? 1 : fallbackAdminLevel);
        if (normalizedBranchId > 0) {
            ChamberBranchBo branch = chamberBranchReadSpi.getById(normalizedBranchId);
            if (branch != null) {
                identity.setBranchName(branch.getBranchName());
                identity.setBranchType(branch.getBranchType());
            }
        }
        return identity;
    }

    private Integer getAdminLevelByRoleIds(Integer shId, List<Integer> adminRoleIds, Integer fallbackAdminLevel) {
        if (adminRoleIds == null || adminRoleIds.isEmpty()) {
            return fallbackAdminLevel == null ? 1 : fallbackAdminLevel;
        }
        List<Integer> highLevelAdminRoleIds = adminRoleQueryService.getAllAdminRole(shId)
                .stream().filter(e -> 2 == e.getRoleLevel()).map(XhyAdminRole::getId).collect(Collectors.toList());
        for (Integer eachRoleId : adminRoleIds) {
            if (highLevelAdminRoleIds.contains(eachRoleId)) {
                return 2;
            }
        }
        return 1;
    }

    private List<Integer> normalizeBranchIds(List<Integer> branchIds, Integer fallbackBranchId) {
        if (branchIds == null || branchIds.isEmpty()) {
            return Collections.singletonList(fallbackBranchId == null ? 0 : fallbackBranchId);
        }
        return branchIds.stream().map(e -> e == null ? 0 : e).distinct().collect(Collectors.toList());
    }

    private List<AdminIdentityVo> normalizeIdentities(List<AdminIdentityVo> identityList) {
        if (identityList == null || identityList.isEmpty()) {
            return new ArrayList<>();
        }
        List<Integer> branchIds = new ArrayList<>();
        List<AdminIdentityVo> normalizedIdentities = new ArrayList<>();
        for (AdminIdentityVo identity : identityList) {
            if (identity == null) {
                continue;
            }
            Integer branchId = identity.getBranchId() == null ? 0 : identity.getBranchId();
            AssertUtils.error(branchIds.contains(branchId), "分支机构身份不能重复");
            AssertUtils.error(identity.getAdminRoleIds() == null || identity.getAdminRoleIds().isEmpty(), "每个身份至少包含一个管理角色");

            AdminIdentityVo normalizedIdentity = new AdminIdentityVo();
            normalizedIdentity.setBranchId(branchId);
            normalizedIdentity.setAdminRoleIds(identity.getAdminRoleIds().stream().distinct().collect(Collectors.toList()));
            normalizedIdentities.add(normalizedIdentity);
            branchIds.add(branchId);
        }
        return normalizedIdentities;
    }
}
