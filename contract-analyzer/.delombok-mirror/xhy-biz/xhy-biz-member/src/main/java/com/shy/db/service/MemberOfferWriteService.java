package com.shy.db.service;

import com.shy.db.entity.XhyMemberOffer;

import java.util.List;

/**
 * 任职写操作（member 域内）。
 */
public interface MemberOfferWriteService {

    void deleteByBranchId(Integer shId, Integer branchId);

    void batchUpdate(List<XhyMemberOffer> updateOffers);

    void cleanMcId(Integer shId);

    void updateJob(Long offerId, Integer jobId);

    /**
     * 同步任职编号到任职表列；编号为空（行内清空）时把列置空
     */
    void updateMemberNo(Integer shId, Long offerId, String memberNo);
}
