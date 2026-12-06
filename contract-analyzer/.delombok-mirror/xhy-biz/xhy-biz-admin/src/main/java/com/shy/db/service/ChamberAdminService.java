package com.shy.db.service;

import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.db.entity.XhyAdmin;

/**
 * 协会管理员管理。
 *
 * <p>控制器只负责参数绑定；管理员编辑的权限判断、角色校验和落库编排都在本服务内。</p>
 */
public interface ChamberAdminService {

    /**
     * 新增、编辑或取消当前协会的管理员。
     *
     * @param admin     管理员提交数据，shId 以登录令牌为准
     * @param shId      当前登录租户
     * @param principal 当前登录管理员
     */
    void updateAdmin(XhyAdmin admin, Integer shId, XhyPrincipal principal);

    /**
     * 查询指定用户在当前协会的管理员信息。
     *
     * @param shId          当前登录租户
     * @param userId        目标用户
     * @param currentUserId 当前登录用户，用于平台账号查看自己
     * @return 管理员信息（含角色、分支机构身份）
     */
    XhyAdmin getMemberUserById(Integer shId, Long userId, Long currentUserId);
}
