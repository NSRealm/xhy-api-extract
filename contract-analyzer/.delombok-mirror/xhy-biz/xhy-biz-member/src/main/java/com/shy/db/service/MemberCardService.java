package com.shy.db.service;

import com.shy.db.vo.MemberCardInfoVo;

/**
 * 会员名片信息与小程序二维码。
 */
public interface MemberCardService {

    MemberCardInfoVo getMemberCardInfo(Integer shId, Long memberId);

    String genUserCardInfoQrCode(Integer shId, Long memberId, Integer cardType);

    String genMemberCardQrCode(Integer shId, Long userId, Long companyId, Integer cardType);

    String genUserCardInfoQrCodeByOffer(Integer shId, Long offerId);

    String genUserCardInfoQrCode(Integer shId, Long memberCertId);
}
