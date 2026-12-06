package com.shy.db.spi.signup;

/**
 * 表决单位代表校验 SPI——表决模块校验「单位代表且已报名」的投票资格。
 * 用于解除 election -> signup 的编译期依赖（实现依赖报名数据，留在 signup/装配层）。
 * <p>
 * 实现类位于 xhy-db 的 SignUpUserServiceImpl，随 signup 拆分迁入 xhy-biz-signup。
 */
public interface VoteSignUpCheckSpi {

    /**
     * 校验用户是否为表决分组对应活动的单位代表且已报名，不满足时抛业务异常。
     *
     * @param shId       商会 ID
     * @param voteGroup  表决分组 ID（xhy_vote_group.id）
     * @param userId     用户 ID
     * @param memberId   会员 ID
     */
    void checkIsCompanyDelegate(Integer shId, Long voteGroup, Long userId, Long memberId);
}
