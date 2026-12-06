package com.shy.db.spi.signup;

import java.util.List;

/**
 * 活动参会代表 SPI —— 供**不依赖报名域**的模块使用（目前是 election 的投票资格校验）。
 * <p>活动域本身依赖报名域，**直接调用 `SignUpDelegateService`**，不走本 SPI；
 * 实现类为 `SignUpDelegateServiceImpl`（同时 implements 本接口），口径只有一处。</p>
 * <p>
 * 口径固定在这里（报名域是唯一权威）：有效报名（registration_status=1/6）+ 两类人之一，且都要在活动限定的组织架构内：
 * ① 单位代表（`company_delegate_sign_up=1`，须能定位到单位会籍）；② 个人会员（报名行无单位，且该用户名下有 `member_type=1` 的个人会籍）。
 * **以报名为准，不要求签到**；身份不依赖报名行 `member_id`（它只是展示用会籍线索）。
 * 去重键由实现方算好（个人会员按会员、单位会员按单位），调用方按去重键与 userId 去重。
 */
public interface ActivityVoteParticipantSpi {

    /**
     * 查询某场活动已报名的参会代表（未去重，调用方按 {@link ActivityVoteAttendeeBo#getDedupeKey()} 去重）。
     *
     * @param shId       协会 ID
     * @param activityId 活动 ID
     * @return 参会代表行；活动未配置报名或无人报名时返回空列表
     */
    List<ActivityVoteAttendeeBo> listRegisteredAttendees(Integer shId, Long activityId);

    /**
     * 判断某用户此刻是否仍为该活动已报名的参会代表（投票时二次校验用：报名被取消/驳回后不能再投）。
     *
     * @param shId       协会 ID
     * @param activityId 活动 ID
     * @param userId     用户 ID
     * @return true=仍是有效报名的参会代表，false=未报名/报名已取消/不是代表
     */
    boolean isRegisteredAttendee(Integer shId, Long activityId, Long userId);

    /**
     * 该活动是否配置了报名（活动表决任务的名单来自报名，没有报名配置属异常数据）。
     */
    boolean hasSignUpConfig(Integer shId, Long activityId);

    /**
     * 按 userId 批量取本活动有效报名行（任务详情页回填单位名称/会员等级/手机号）。
     * <p>返回顺序即优先级：单位代表优先、报名时间倒序；调用方取每个 userId 的第一条。</p>
     */
    List<ActivityVoteAttendeeBo> listAttendeesByUserIds(Integer shId, Long activityId, List<Long> userIds);

    /**
     * 按关键字（姓名/报名时单位名称）匹配本活动已报名参会代表的 userId，供执行人列表搜索用。
     */
    List<Long> listAttendeeUserIdsByKeyword(Integer shId, Long activityId, String keyword);
}
