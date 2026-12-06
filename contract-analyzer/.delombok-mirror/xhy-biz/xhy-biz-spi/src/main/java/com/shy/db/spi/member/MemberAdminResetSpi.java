package com.shy.db.spi.member;

/**
 * 取消管理员身份时清理会员 adminId 挂载（实现在 xhy-db-member）。
 */
public interface MemberAdminResetSpi {

    void resetAdminId(Integer shId, Long userId);
}
