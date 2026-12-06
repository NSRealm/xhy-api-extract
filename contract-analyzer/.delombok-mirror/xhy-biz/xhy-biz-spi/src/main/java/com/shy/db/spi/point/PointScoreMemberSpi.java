package com.shy.db.spi.point;

/**
 * 自动积分所需的身份解析能力（会员 / 专家）。
 */
public interface PointScoreMemberSpi {

    Integer getMemberJobId(Long memberId);

    Long resolveCompanyEmployeeMemberId(Integer shId, Long userId);

    /**
     * 自动积分时解析 memberId（0 表示需按 userId 查找个人或单位会员）
     */
    Long resolveMemberIdForAutoPoint(Integer shId, Long userId, Long memberId);

    /**
     * 当前用户在指定商会是否为正常状态专家
     */
    boolean isValidExpert(Integer shId, Long userId);
}
