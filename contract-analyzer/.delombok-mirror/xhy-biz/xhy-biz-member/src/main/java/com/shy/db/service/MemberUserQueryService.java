package com.shy.db.service;

import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyUser;

import java.util.List;
import java.util.Map;

/**
 * 用户 + 会籍信息只读查询（member 域内，xhy_user / xhy_member / xhy_member_offer）。
 * <p>
 * 用户「会籍信息装配」（memberId、jobName、userType 归一到当前有效会员）原先只存在于 MemberUserService，
 * 环内调用方（LoginWriteService 取 memberId、MemberUserSpi 取用户）只能注入整个 MemberUserService；
 * 集中到本接口后，调用方只依赖只读能力，写侧服务不再被迫互注
 * （xhy Bean 循环依赖治理 #4049 环1）。
 */
public interface MemberUserQueryService {

    /**
     * 按 id 查用户并装配会籍信息（memberId 取当前未过期会员，无会员则置 0）
     */
    XhyUser getByIdWithMemberInfo(Long userId);

    /**
     * 按 id 批量查用户并装配会籍信息
     */
    Map<Long, XhyUser> getByIdsWithMemberInfo(List<Long> userIds);

    /**
     * 给单个用户装配会籍信息（会员列表、任职、memberId/jobName/userType）
     */
    void setMemberInfos(XhyUser user);

    /**
     * 批量装配会籍信息（一次查会员与任职，不在循环里查）
     */
    void setMemberInfos(List<XhyUser> users);

    /**
     * 查用户关联的会员（memberType 非空时按类型过滤）
     */
    List<XhyMember> getMemberInfoByUserId(Long userId, Integer memberType);

    /**
     * 批量查用户关联的会员，按 userId 分组
     */
    Map<Long, List<XhyMember>> getMemberInfoByUserIds(List<Long> userIds);
}
