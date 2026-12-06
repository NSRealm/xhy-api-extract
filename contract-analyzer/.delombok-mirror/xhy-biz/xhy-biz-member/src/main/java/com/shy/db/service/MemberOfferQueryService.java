package com.shy.db.service;

import com.shy.db.entity.TKJob;
import com.shy.db.entity.XhyMemberOffer;

import java.util.List;

/**
 * 任职只读查询（member 域内，避免依赖 xhy-db 的 MemberOfferService）。写操作见 {@link MemberOfferWriteService}。
 */
public interface MemberOfferQueryService {

    List<XhyMemberOffer> getByUserId(Integer shId, Long userId);

    List<XhyMemberOffer> getByUserIds(List<Long> userIds);

    List<Integer> getJobsWithUsed(Integer shId, Integer branchId);

    List<Integer> getBranchIdsByShId(Integer shId);

    List<XhyMemberOffer> getByJobIds(Integer shId, List<Integer> jobIds);

    List<XhyMemberOffer> getByBranchId(Integer shId, Integer branchId);

    List<XhyMemberOffer> getByIds(Integer shId, List<Long> offerIds);

    XhyMemberOffer getById(Long offerId);

    List<XhyMemberOffer> getByMemberId(Integer shId, Long memberId);
}
