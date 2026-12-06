package com.shy.db.service.support;

import cn.hutool.core.collection.CollUtil;
import com.shy.db.dao.XhyMemberOfferMapper;
import com.shy.db.entity.XhyMemberOffer;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 任职（xhy_member_offer）只读查询支撑：只依赖 XhyMemberOfferMapper，不注入任何 Service。
 * <p>
 * MemberOfferQueryService 与环内调用方（JobService、MemberUserQueryService）共用本类，
 * 同一套查询条件只维护一份，避免调用方各自复制条件后漂移（xhy Bean 循环依赖治理 #4049 环1）。
 */
@Component
public class MemberOfferQuerySupport {

    @Autowired
    private XhyMemberOfferMapper memberOfferMapper;

    /**
     * 按用户查有效任职（offerStatus=1）；shId 为空时不限定协会，与 MemberOfferQueryService.getByUserId 口径一致
     */
    public List<XhyMemberOffer> getByUserId(Integer shId, Long userId) {
        ZPExample example = new ZPExample(XhyMemberOffer.class);
        ZPExample.Criteria criteria = example.or().andEqualTo("userId", userId)
                .andEqualTo("offerStatus", 1)
                .andEqualTo("deleted", 0);
        if (shId != null) {
            criteria.andEqualTo("shId", shId);
        }
        return memberOfferMapper.selectByExample(example);
    }

    /**
     * 按用户批量查有效任职（offerStatus=1）：批量装配会员信息时一次查完，不在循环里逐个查
     */
    public List<XhyMemberOffer> getByUserIds(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(XhyMemberOffer.class);
        example.or().andIn("userId", userIds)
                .andEqualTo("offerStatus", 1)
                .andEqualTo("deleted", 0);
        return memberOfferMapper.selectByExample(example);
    }

    /**
     * 查某分会下已被任职使用的岗位 id（去重），供岗位列表标记「已被使用」
     */
    public List<Integer> getJobsWithUsed(Integer shId, Integer branchId) {
        ZPExample example = new ZPExample(XhyMemberOffer.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0)
                .andEqualTo("branchId", branchId);
        List<XhyMemberOffer> members = memberOfferMapper.selectByExample(example);
        return members.stream().map(XhyMemberOffer::getJobId).filter(j -> j != null && j > 0)
                .distinct().collect(Collectors.toList());
    }

    /**
     * 按岗位批量查任职（按 sort_order 排序）
     */
    public List<XhyMemberOffer> getByJobIds(Integer shId, List<Integer> jobIds) {
        if (CollUtil.isEmpty(jobIds)) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(XhyMemberOffer.class);
        example.or().andEqualTo("shId", shId).andIn("jobId", jobIds)
                .andEqualTo("deleted", 0);
        example.setOrderByClause("sort_order");
        return memberOfferMapper.selectByExample(example);
    }
}
