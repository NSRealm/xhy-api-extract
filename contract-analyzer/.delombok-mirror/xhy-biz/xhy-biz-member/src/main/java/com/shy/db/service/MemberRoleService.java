package com.shy.db.service;

import com.shy.db.entity.ZpRole;

/**
 * 会员角色服务（member 域）。
 */
public interface MemberRoleService {

    /**
     * 根据会员ID获取角色信息
     *
     * @param memberId 会员ID
     * @param shId     商会ID
     * @return 角色信息，未找到时返回默认访客角色
     */
    ZpRole getRoleByMemberId(Long memberId, Integer shId);

    /**
     * 根据会员ID获取角色编码
     *
     * @param memberId 会员ID
     * @param shId     商会ID
     * @return 角色编码
     */
    Integer getRoleCode(Integer shId, Long memberId, Long userId);
}
