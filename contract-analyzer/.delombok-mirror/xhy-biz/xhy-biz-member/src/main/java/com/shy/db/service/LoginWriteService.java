package com.shy.db.service;

import java.util.List;

/**
 * 登录写操作（member 域内，zp_login）。
 */
public interface LoginWriteService {

    void bindingMember(Integer shId, String openId, Long memberId, Long userId);

    void bindingMemberByUserId(Long userId, Long memberId);

    void cleanMemberId(Long userId);

    void cleanMemberIdByUserId(Long userId, Long memberId);

    /**
     * 把登录记录（zp_login）的身份更新为指定会员，且仅当当前身份仍等于旧值时生效（CAS）。
     * 用于登录身份悬空（member_id 已不在用户当前关联会员列表里）后的自愈修复：
     * 带上旧值条件是为了不覆盖并发场景下用户主动切换出的新身份。
     *
     * @param userId      用户id
     * @param oldMemberId 期望的旧会员id（悬空值），不匹配则不更新
     * @param newMemberId 目标会员id（0 表示无会籍）
     */
    void updateMemberIdByUserId(Long userId, Long oldMemberId, Long newMemberId);

    void cleanMemberIdByUserIds(List<Long> userIds, Long memberId);

    /**
     * 按用户清登录记录：物理删除该用户在 zp_login 里的记录，下次 wxLogin 会重新插入一条游客态记录。
     * 小程序自助注销（WxMyInfoService#cancelAccount）与删除用户共用这一份实现。
     * 注意：本方法只清库、不作废 Redis 会话，要让已签发的凭证失效需配合 {@link #revokeMinaToken(Long)}。
     * userId<=0 直接忽略，避免误删游客的登录记录（游客 user_id 都是 0）。
     */
    void logout(Long userId);

    /**
     * 作废该用户当前已签发的小程序登录凭证：只删登录记录不会让 Redis 里的会话失效，
     * 必须同时踢掉 access token，否则旧凭证在过期前仍能通过鉴权。
     * 属进程外调用（Redis），调用方必须放在本地事务提交之后，不要在 @Transactional 方法体内直接调用。
     */
    void revokeMinaToken(Long userId);
}
