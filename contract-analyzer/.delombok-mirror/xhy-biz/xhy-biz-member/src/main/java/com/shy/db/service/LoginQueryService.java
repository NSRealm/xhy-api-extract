package com.shy.db.service;

import com.shy.db.entity.ZpLogin;

import java.util.List;

/**
 * 登录只读查询（member 域内，zp_login）。
 */
public interface LoginQueryService {

    ZpLogin getByOpenId(Integer shId, String openId);

    ZpLogin getByUserId(Long userId);

    /**
     * 按租户 + 用户取登录记录（当前登录身份所在行：`zp_login.member_id` 即"当前身份"的会籍 id）。
     * 比只按 userId 查更确定：同一用户可能因换微信号存在多条登录记录。
     */
    ZpLogin getByUserId(Integer shId, Long userId);

    List<Long> getMembersByShId(Integer shId);

    List<Long> getUserIdsByShId(Integer shId);
}
