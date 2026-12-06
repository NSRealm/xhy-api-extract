package com.shy.db.spi.signup;

/**
 * 展会报名校验 SPI——报名模块调用展会模块校验报名资格。
 * 用于解除 signup → exhibition 的编译期循环依赖。
 * <p>
 * 实现类位于 xhy-db，委托给 ExhibitionService。
 */
public interface ExhibitionSignUpReadSpi {

    /**
     * 校验展会报名资格。
     *
     * @param shId         商会 ID
     * @param userId       用户 ID
     * @param memberId     会员 ID
     * @param signUpUserId 报名用户 ID 列表
     * @param signUpInfoId 报名信息 ID
     */
    void validExhibitionRegistration(Integer shId, Long userId, Long memberId,
                                      java.util.List<Long> signUpUserIds, Long signUpInfoId);
}