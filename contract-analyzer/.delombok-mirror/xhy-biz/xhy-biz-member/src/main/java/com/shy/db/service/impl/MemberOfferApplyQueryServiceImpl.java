package com.shy.db.service.impl;

import cn.hutool.core.date.DateUtil;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.AssertUtils;
import com.shy.db.entity.TKJob;
import com.shy.db.entity.XhyGlobalConfig;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyMemberOffer;
import com.shy.db.service.ChamberConfigService;
import com.shy.db.service.JobService;
import com.shy.db.service.MemberOfferApplyQueryService;
import com.shy.db.service.MemberOfferQueryService;
import com.shy.db.service.MemberQueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 任职申请只读查询实现（member 域）。
 *
 * <p>方法体整段搬自 MemberOfferServiceImpl（原处改为转发，不在两边各留一份实现），
 * 使 MemberOfferApplySpiImpl 不必再注入承担写路径的 MemberOfferService
 * （xhy Bean 循环依赖治理 #4049 环1）。方法名与拆分前一致，读写库路由不变
 * （count 与 get 前缀 → 读库；countOfferLimit 上原有的 @DataSource(READ) 一并保留）。</p>
 */
@Service
public class MemberOfferApplyQueryServiceImpl implements MemberOfferApplyQueryService {

    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private MemberOfferQueryService memberOfferQueryService;
    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private JobService jobService;

    @Override
    @DataSource(DataSourceType.READ)
    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    public void countOfferLimit(Integer shId, Long memberId) {
        if (shId == null || memberId == null || memberId <= 0) {
            return;
        }
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        Integer maxCommitteeOffer = globalConfig == null ? null : globalConfig.getMaxCommitteeOffer();
        if (maxCommitteeOffer == null || maxCommitteeOffer <= 0) {
            return;
        }
        List<XhyMemberOffer> activeOffers = memberOfferQueryService.getByMemberId(shId, memberId);
        int occupied = activeOffers == null ? 0 : activeOffers.size();
        AssertUtils.error(occupied >= maxCommitteeOffer,
                "您的任职申请已达到上限，请联系秘书处");
    }

    @Override
    public void checkOfferApplyPayedTo(Integer shId, Long memberId) {
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        Date limit = globalConfig == null ? null : globalConfig.getOfferApplyPayedTo();
        if (limit == null) {
            // 未配置限制：与改造前一致，直接放行
            return;
        }
        // 按日期比较（忽略时分秒）：已缴费至 >= 配置日期即达标，等于当天算达标
        Date limitDay = DateUtil.beginOfDay(limit);
        String limitText = DateUtil.formatDate(limitDay);
        XhyMember member = memberId == null || memberId <= 0 ? null : memberQueryService.getMemberById(memberId);
        AssertUtils.error(member == null, "申请任职需先成为会员，请先申请入会");
        Date payedTo = member.getPayedTo();
        AssertUtils.error(payedTo == null,
                String.format("您的会籍尚未缴费，需缴费至 %s 后才能申请任职", limitText));
        AssertUtils.error(DateUtil.beginOfDay(payedTo).before(limitDay),
                String.format("您的会籍已缴费至 %s，需缴费至 %s 后才能申请任职",
                        DateUtil.formatDate(DateUtil.beginOfDay(payedTo)), limitText));
    }

    @Override
    public List<TKJob> getApplyJobList(Integer shId, Long memberId, Integer jobId, Integer branchId) {
        XhyMember member = memberId != null && memberId > 0 ? memberQueryService.getMemberById(memberId) : null;
        if (jobId == null && member != null) {
            jobId = member.getJobId();
        }
        return jobService.getOfferApplyJobs(shId, jobId, branchId);
    }
}
