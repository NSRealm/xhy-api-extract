package com.shy.db.service;

import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.XhyAdmin;

import java.security.NoSuchAlgorithmException;
import java.util.List;

/**
 * 协会管理员扩展（xhy_admin）读写，与 xhy_user 按 sh_id + user_id 关联。
 */
public interface AdminService {

    /**
     * 按协会与用户查询管理员扩展记录（未删除）
     *
     * @param userId 用户 id（xhy_user.id）
     * @return 无记录时返回 null
     */
    XhyAdmin getByUserId(Long userId);

    /**
     * 按企业微信成员 UserId 查询未删除的管理员（优先 sh_id=0 的平台账号）
     */
    XhyAdmin getByWechatWorkId(String wechatWorkId);

    Boolean getIsAdminByUserId(Long userId);

    Boolean checkMobileIsAdmin(Integer shId, String mobile);

    /**
     * 获取管理员账号列表
     * @param type 管理员身份标识 0普通用户 1普通管理员 2高级管理员(销售) 3超级管理员 4技术支持
     * @return
     */
    List<XhyAdmin> getAdminListByType(Integer type);

    /**
     * @param isAdmin     管理员等级 1获取所有管理员 2获取高管
     * @return
     */
    List<XhyAdmin> getAdminList(Integer shId, int isAdmin);

    XhyAdmin getAdminByMobile(Integer shId, String mobile, Integer adminLevel);

    List<XhyAdmin> getAdminMobile(Integer shId, int receiveType, Integer branchId);

    List<XhyAdmin> findAdminByBranch(Integer shId, List<Integer> branchIds);

    XhyAdmin getSuperAdminByMobileAndPassword(String mobile, String password);

    String getAdminRegion(Integer shId, Long userId);

    String getAdminRegion(Integer shId, Long userId, Integer adminBranch);

    XhyAdmin getById(Long id);

    void updateById(XhyAdmin admin);

    void addSuperAdmin(XhyAdmin admin) throws NoSuchAlgorithmException;

    void updateSuperAdmin(XhyAdmin admin) throws NoSuchAlgorithmException;

    XhyPrincipal getPrincipal(Long id);

    void addAdmin(XhyAdmin admin);

    void deleteById(Long adminId);

    String refreshAppKey(Long userId);

    XhyAdmin getByAppKey(String appKey);

    XhyAdmin getByUserIdWithDeleted(Long userId);

    Boolean checkAdmin(XhyAdmin admin, TkChamber chamber);
}
