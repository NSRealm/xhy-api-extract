package com.shy.db.service;

import com.shy.common.enums.UserPointEnum;

import java.util.Date;

/**
 * 业务触发的自动积分写入（异步）
 */
public interface UserPointAutoGrantService {

    Integer getPointRuleId(Integer shId, Long subjectId, UserPointEnum pointEnum);

    void addUserPoint(Integer shId, Long memberId, Long userId, Long subjectId, UserPointEnum pointEnum);

    /**
     * 报名单位会籍已确定时仅将会员积分归入该会籍；null 沿用历史解析，0 表示不发会员积分。
     * 用户积分和专家积分仍按原用户身份发放。
     */
    void addUserPoint(Integer shId, Long memberId, Long userId, Long subjectId, UserPointEnum pointEnum,
                      Long companyMemberId);

    void addMemberFeePoint(Integer shId, Long memberId, Long userId, Long paymentId, Date payStartTime, Date payTime);
}
