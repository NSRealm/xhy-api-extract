package com.shy.db.service.impl;

import com.shy.db.dao.XhyMemberOfferMapper;
import com.shy.db.entity.TKJob;
import com.shy.db.entity.XhyMemberOffer;
import com.shy.db.service.JobService;
import com.shy.db.service.MemberOfferWriteService;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class MemberOfferWriteServiceImpl implements MemberOfferWriteService {

    @Autowired
    private XhyMemberOfferMapper memberOfferMapper;
    @Autowired
    private JobService jobService;

    @Override
    public void deleteByBranchId(Integer shId, Integer branchId) {
        ZPExample example = new ZPExample(XhyMemberOffer.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0)
                .andEqualTo("branchId", branchId);
        XhyMemberOffer record = new XhyMemberOffer();
        record.setDeleted(true);
        memberOfferMapper.updateByExampleSelective(record, example);
    }

    @Override
    public void batchUpdate(List<XhyMemberOffer> updateOffers) {
        if (updateOffers == null || updateOffers.isEmpty()) {
            return;
        }
        memberOfferMapper.batchUpdateSelective(updateOffers);
    }

    @Override
    public void cleanMcId(Integer shId) {
        ZPExample example = new ZPExample(XhyMemberOffer.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        XhyMemberOffer member = new XhyMemberOffer();
        member.setMcId(0L);
        member.setUpdateTime(new Date());
        memberOfferMapper.updateByExampleSelective(member, example);
    }

    @Override
    public void updateJob(Long offerId, Integer jobId) {
        XhyMemberOffer offer = memberOfferMapper.selectByPrimaryKey(offerId);
        int count = getForwardCountByJobId(offer.getShId(), jobId, offer.getBranchId());
        offer.setSortOrder(count + 1);
        offer.setJobId(jobId);
        memberOfferMapper.updateByPrimaryKeySelective(offer);
    }

    @Override
    public void updateMemberNo(Integer shId, Long offerId, String memberNo) {
        if (shId == null || offerId == null) {
            return;
        }
        // 不能走 updateByPrimaryKeySelective：selective 会忽略 null，清空编号时列清不掉
        memberOfferMapper.updateMemberNo(shId, offerId, StringUtils.isBlank(memberNo) ? null : memberNo);
    }

    private int getForwardCountByJobId(Integer shId, Integer jobId, Integer branchId) {
        TKJob job = jobService.findById(jobId);
        List<Integer> jobIds = jobService.getJobIdsByLessOrEqSort(shId, 0, job.getSortOrder(), job.getType(), job.getBranchType());
        return getCountByJobIds(shId, jobIds, branchId);
    }

    private int getCountByJobIds(Integer shId, List<Integer> jobIds, Integer branchId) {
        if (jobIds.isEmpty()) {
            return 0;
        }
        ZPExample example = new ZPExample(XhyMemberOffer.class);
        example.or().andEqualTo("shId", shId).andIn("jobId", jobIds)
                .andEqualTo("branchId", branchId).andEqualTo("deleted", 0);
        return memberOfferMapper.selectCountByExample(example);
    }
}
