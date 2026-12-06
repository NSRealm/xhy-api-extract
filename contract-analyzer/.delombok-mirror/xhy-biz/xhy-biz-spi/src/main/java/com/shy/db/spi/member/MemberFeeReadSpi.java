package com.shy.db.spi.member;

import java.math.BigDecimal;
import java.util.List;

/**
 * 会员会费只读 SPI（封装职务档位等计算逻辑，供消息域替换模板变量）。
 */
public interface MemberFeeReadSpi {

    /**
     * @param memberId 会员主键
     * @return 当前会费标准金额，无法计算时可为 null
     */
    BigDecimal getMembershipFeeByMemberId(Long memberId);

    /**
     * @return 欠费的 companyId 列表
     */
    List<Long> getOweFeeCompanyIds(Integer shId, List<Long> companyIds);

    /**
     * @return 欠费的 userId 列表
     */
    List<Long> getOweFeeUserIds(Integer shId, List<Long> userIds);

    /**
     * 当前用户/单位是否欠费（会费过期不展示证书场景）
     */
    boolean isOweFee(Integer shId, Long userId, Long companyId);
}
