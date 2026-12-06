package com.shy.db.service;

import com.shy.common.dto.MemberFormInfo;

/**
 * 会员详情 {@link MemberFormInfo} 组装（member 域）。
 */
public interface MemberFormInfoService {

    MemberFormInfo buildMemberFormInfo(Integer shId, Long memberId, MemberFormInfoComposeHandler composeHandler);

    /**
     * 任职详情表单信息（供证书权限字段填充等）。
     */
    MemberFormInfo buildOfferFormInfo(Integer shId, Long offerId);

    /**
     * 根据已组装的表单页判断会员信息是否待完善（位标志：1 会籍 2 个人 4 单位）。
     */
    int checkNeedImprove(MemberFormInfo memberFormInfo);
}
