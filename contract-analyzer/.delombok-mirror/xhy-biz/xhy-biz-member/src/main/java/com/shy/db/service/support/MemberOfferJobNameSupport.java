package com.shy.db.service.support;

import com.shy.db.entity.TKJob;
import com.shy.db.entity.XhyMemberOffer;
import com.shy.db.service.ChamberBranchService;
import com.shy.db.service.MemberJobQueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 任职岗位名补全支撑：xhy_member_offer.jobName 是 {@code @Transient}（库里不存），
 * 必须按「分支名 + 职务」现算，未补全时前端会直接显示 null。
 * <p>
 * 为什么不放进 {@link MemberOfferQuerySupport}：补全依赖 MemberJobQueryService / ChamberBranchService，
 * 而 JobService 反向依赖 MemberOfferQuerySupport（取岗位下的任职）——若合成一个类，会形成
 * {@code MemberOfferQuerySupport → MemberJobQueryService → JobService → MemberOfferQuerySupport} 的构造期环
 * （xhy Bean 循环依赖治理 #4049）。故：mapper 级查询留在 MemberOfferQuerySupport（JobService 也用它），
 * 需要补全 jobName 的调用方（MemberOfferQueryService、MemberUserQueryService）统一用本类。
 */
@Component
public class MemberOfferJobNameSupport {

    @Autowired
    private MemberJobQueryService memberJobQueryService;
    @Autowired
    private ChamberBranchService chamberBranchService;

    /**
     * 批量补全任职的 jobName：总会取职务，分支取「分支名 + 职务」（与原 MemberOfferQueryService.fillJobName 口径一致）
     */
    public void fillJobName(List<XhyMemberOffer> memberOffers) {
        if (memberOffers == null || memberOffers.isEmpty()) {
            return;
        }
        List<Integer> jobIds = memberOffers.stream().map(XhyMemberOffer::getJobId).distinct().collect(Collectors.toList());
        List<Integer> branchIds = memberOffers.stream().map(XhyMemberOffer::getBranchId).distinct().collect(Collectors.toList());
        Map<Integer, String> branchMap = chamberBranchService.getByIds(branchIds);
        Map<Integer, TKJob> jobMap = memberJobQueryService.getByIds(jobIds);
        memberOffers.forEach(e ->
                e.setJobName(branchMap.getOrDefault(e.getBranchId(), "")
                        + jobMap.getOrDefault(e.getJobId(), new TKJob()).getJobName()));
    }
}
