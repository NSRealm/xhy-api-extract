package com.shy.db.process.callback;

import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.db.entity.XhyMemberApply;
import com.shy.db.entity.XhyProcess;
import com.shy.db.entity.TKJob;
import com.shy.db.process.pipeline.spi.FeeCheckSpi;
import com.shy.db.service.JobService;
import com.shy.db.service.MemberService;
import com.shy.db.service.UserApplyService;

import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;

/**
 * 入会/任职流程缴费判断。
 *
 * @author lxl
 * @since 2026-06-16
 */
@Component
public class MemberFeeCheckSpi implements FeeCheckSpi {

    @Resource
    private UserApplyService userApplyService;

    @Resource
    private JobService jobService;

    @Resource
    private MemberService memberService;

    @Override
    public int processType() {
        return ProcessTypeEnum.MEMBER_APPLY.getType();
    }

    @Override
    public boolean isPayNeeded(XhyProcess process) {
        XhyMemberApply memberApply = userApplyService.getById(process.getSubjectId());
        if (memberApply == null || memberApply.getApplyJob() == null) {
            return false;
        }
        TKJob job = jobService.findById(memberApply.getApplyJob());
        BigDecimal fee = memberService.getMembershipFeeByMemberApply(memberApply, job);
        return fee != null && fee.compareTo(BigDecimal.ZERO) > 0;
    }
}


/**
 * 任职申请缴费判断（复用入会逻辑）。
 */
@Component
class OfferFeeCheckSpi implements FeeCheckSpi {

    @Resource
    private UserApplyService userApplyService;

    @Resource
    private JobService jobService;

    @Resource
    private MemberService memberService;

    @Override
    public int processType() {
        return ProcessTypeEnum.OFFER_APPLY.getType();
    }

    @Override
    public boolean isPayNeeded(XhyProcess process) {
        XhyMemberApply memberApply = userApplyService.getById(process.getSubjectId());
        if (memberApply == null || memberApply.getApplyJob() == null) {
            return false;
        }
        TKJob job = jobService.findById(memberApply.getApplyJob());
        BigDecimal fee = memberService.getMembershipFeeByMemberApply(memberApply, job);
        return fee != null && fee.compareTo(BigDecimal.ZERO) > 0;
    }
}
