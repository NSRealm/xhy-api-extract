package com.shy.db.service;

import com.shy.db.spi.signup.ActivityVoteAttendeeBo;

import java.util.List;

/**
 * 报名委托表决子服务：校验单位代表表决权限、查询单位委托状态，以及活动表决的参会代表读取。
 * 从 SignUpUserService 拆出；election 域经 VoteSignUpCheckSpi 调用（避免 election -> signup 反向），
 * 活动域本身依赖本模块，可直接调用本 Service。
 */
public interface SignUpDelegateService {

    /**
     * 校验是否为可表决的单位代表（活动关联组织架构时，仅限组织架构内会员/任职人员表决）。
     */
    void checkIsCompanyDelegate(Integer shId, Long voteGroup, Long userId, Long memberId);

    /**
     * 查询单位是否已委托（存在该单位的有效报名记录即为已委托）。
     */
    Boolean getCompanyDelegated(Integer shId, Long suId, Long companyId);

    /**
     * 活动是否配置了报名（活动表决名单来自报名，缺配置属异常数据）。
     */
    boolean hasSignUpConfig(Integer shId, Long activityId);

    /**
     * 查询活动已报名的参会代表（有效报名 + 单位代表或个人会员本人，不要求签到）。
     * <p>个人会员还需落在活动限定的组织架构内（活动未限定则不限制）。</p>
     */
    List<ActivityVoteAttendeeBo> listRegisteredAttendees(Integer shId, Long activityId);

    /**
     * 判断某用户此刻是否仍为该活动已报名的参会代表（投票时二次校验）。
     */
    boolean isRegisteredAttendee(Integer shId, Long activityId, Long userId);

    /**
     * 按 userId 批量取本活动有效报名行（执行人列表回填单位名称/会员等级/手机号）。
     * <p>返回顺序即优先级：单位代表优先、报名时间倒序。</p>
     */
    List<ActivityVoteAttendeeBo> listAttendeesByUserIds(Integer shId, Long activityId, List<Long> userIds);

    /**
     * 按关键字（姓名/报名时单位名称）匹配本活动已报名参会代表的 userId。
     */
    List<Long> listAttendeeUserIdsByKeyword(Integer shId, Long activityId, String keyword);
}
