package com.shy.db.service;

import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.XhyAdminUserRole;
import com.shy.db.vo.AdminIdentityVo;

import java.util.List;

public interface AdminUserRoleService {
    List<XhyAdminUserRole> getAdminUserRoles(Integer shId, Integer adminRoleId);

    List<XhyAdminUserRole> getAdminUserRoles(Integer shId, List<Long> userIds);

    List<XhyAdminUserRole> getAdminUserRoles(Integer shId, List<Long> userIds, Integer branchId);

    List<XhyAdminUserRole> getAdminUserRolesByBranches(Integer shId, List<Integer> branchIds);

    List<Long> getAdminUserIdsByBranches(Integer shId, List<Integer> branchIds);

    void updateAdminUserRole(Integer shId, Long userId, List<Integer> adminRoleIds);

    void updateAdminUserRole(Integer shId, Long userId, List<Integer> branchIds, List<Integer> adminRoleIds);

    void updateAdminUserRoleByIdentities(Integer shId, Long userId, List<AdminIdentityVo> identityList);

    void setUserRoleInfo(Integer shId, List<XhyAdmin> adminList);

    void setAdminLevel(Integer shId, XhyAdmin admin);

    List<AdminIdentityVo> getAdminIdentities(Integer shId, XhyAdmin admin);
}
