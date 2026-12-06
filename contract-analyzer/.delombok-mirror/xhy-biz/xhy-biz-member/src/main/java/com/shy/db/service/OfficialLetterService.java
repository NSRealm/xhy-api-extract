package com.shy.db.service;

import com.shy.db.entity.XhyOfficialLetter;

public interface OfficialLetterService {

    void saveOrUpdate(XhyOfficialLetter officialLetter);

    XhyOfficialLetter findByType(Integer shId, Integer type);

    XhyOfficialLetter findByMemberApply(Integer shId, Long applyId, String memberFeeOptionKey, Integer payYear);

    /** memberId 为本次缴费目标；未传套餐/年限的旧客户端沿用基础会费口径。 */
    XhyOfficialLetter findMemberFeeOfficialLetter(Integer shId, Long userId, Long memberId,
                                                  Integer orderSn, String memberFeeOptionKey, Integer payYear);
}
