package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.shy.db.dao.XhyMemberOfferMapper;
import com.shy.db.entity.XhyMemberOffer;
import com.shy.db.service.MemberOfferQueryService;
import com.shy.db.service.support.MemberOfferJobNameSupport;
import com.shy.db.service.support.MemberOfferQuerySupport;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class MemberOfferQueryServiceImpl implements MemberOfferQueryService {

    @Autowired
    private XhyMemberOfferMapper memberOfferMapper;
    // 任职只读查询已下沉到 MemberOfferQuerySupport（只依赖 mapper），本类与环内调用方共用（#4049 环1）
    @Autowired
    private MemberOfferQuerySupport memberOfferQuerySupport;
    // 岗位名补全走 MemberOfferJobNameSupport（见其类注释：为何不与 MemberOfferQuerySupport 合并）
    @Autowired
    private MemberOfferJobNameSupport memberOfferJobNameSupport;

    @Override
    public List<XhyMemberOffer> getByUserId(Integer shId, Long userId) {
        List<XhyMemberOffer> memberOffers = memberOfferQuerySupport.getByUserId(shId, userId);
        memberOfferJobNameSupport.fillJobName(memberOffers);
        return memberOffers;
    }

    @Override
    public List<XhyMemberOffer> getByUserIds(List<Long> userIds) {
        List<XhyMemberOffer> memberOffers = memberOfferQuerySupport.getByUserIds(userIds);
        memberOfferJobNameSupport.fillJobName(memberOffers);
        return memberOffers;
    }

    @Override
    public List<Integer> getJobsWithUsed(Integer shId, Integer branchId) {
        return memberOfferQuerySupport.getJobsWithUsed(shId, branchId);
    }

    @Override
    public List<Integer> getBranchIdsByShId(Integer shId) {
        return memberOfferMapper.getBranchIdsByShId(shId);
    }

    @Override
    public List<XhyMemberOffer> getByJobIds(Integer shId, List<Integer> jobIds) {
        return memberOfferQuerySupport.getByJobIds(shId, jobIds);
    }

    @Override
    public List<XhyMemberOffer> getByBranchId(Integer shId, Integer branchId) {
        ZPExample example = new ZPExample(XhyMemberOffer.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0)
                .andEqualTo("branchId", branchId);
        List<XhyMemberOffer> memberOffers = memberOfferMapper.selectByExample(example);
        memberOfferJobNameSupport.fillJobName(memberOffers);
        return memberOffers;
    }

    @Override
    public List<XhyMemberOffer> getByIds(Integer shId, List<Long> offerIds) {
        if (CollUtil.isEmpty(offerIds)) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(XhyMemberOffer.class);
        example.and().andIn("id", offerIds).andEqualTo("shId", shId).andEqualTo("deleted", 0);
        List<XhyMemberOffer> list = memberOfferMapper.selectByExample(example);
        memberOfferJobNameSupport.fillJobName(list);
        return list;
    }

    @Override
    public XhyMemberOffer getById(Long offerId) {
        if (offerId == null) {
            return null;
        }
        return memberOfferMapper.selectByPrimaryKey(offerId);
    }

    @Override
    public List<XhyMemberOffer> getByMemberId(Integer shId, Long memberId) {
        ZPExample example = new ZPExample(XhyMemberOffer.class);
        example.or().andEqualTo("shId", shId)
                .andEqualTo("memberId", memberId)
                .andEqualTo("offerStatus", 1)
                .andEqualTo("deleted", 0);
        List<XhyMemberOffer> memberOffers = memberOfferMapper.selectByExample(example);
        memberOfferJobNameSupport.fillJobName(memberOffers);
        return memberOffers;
    }

}
