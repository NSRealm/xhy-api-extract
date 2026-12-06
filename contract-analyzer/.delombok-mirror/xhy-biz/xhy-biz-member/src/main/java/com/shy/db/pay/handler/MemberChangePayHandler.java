package com.shy.db.pay.handler;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import com.shy.common.bo.MemberFeePriceConfig;
import com.shy.common.enums.Constants;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.util.AssertUtils;
import com.shy.db.dto.MinaPreOrderDto;
import com.shy.db.entity.*;
import com.shy.db.enums.OrderTypeEnum;
import com.shy.db.enums.RefundStatusEnum;
import com.shy.db.pay.annotation.PayHandler;
import com.shy.db.process.pipeline.ProcessApplicationService;
import com.shy.db.service.ChangeApplyService;
import com.shy.db.service.JobService;
import com.shy.db.service.MemberService;
import com.shy.db.service.MembershipPaymentService;
import com.shy.db.service.ProcessService;
import com.shy.db.service.StatisticsReportTemporaryService;
import com.shy.db.service.UserPointAutoGrantService;
import com.shy.db.service.impl.ChangeApplyServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 会员变更缴费支付处理器
 *
 * <p>当前仅会员等级变更（JOB 类型）使用，金额取自 {@link ChangeApplyService#calcJobChangePayFee} 动态补差价。
 * orderSn = changeApplyId（变更申请主键），bizId = 流程缴费节点 nodeId。</p>
 *
 * <p>订单<strong>支付成功</strong>后（微信支付回调 {@link #handlerAfterNotify}、对公转账审核到账 {@link #doAfterOfflinePayRec}）
 * 统一写入 {@code xhy_membership_payment} 并记统计；积分在明细生效时发放。本会费为补差价，不延长已缴费至/有效期。
 * 不支持后台「现场缴费」确认（{@code adminPayLive}）。同一 {@code pay_id} 幂等。</p>
 */
@Component
@PayHandler(type = OrderTypeEnum.MEMBER_CHANGE_FEE)
public class MemberChangePayHandler extends AbstractPayHandler {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MemberChangePayHandler.class);
    @Resource
    private ChangeApplyService changeApplyService;
    @Resource
    private ProcessService processService;
    @Resource
    private ProcessApplicationService processApplicationService;
    @Resource
    private MemberService memberService;
    @Resource
    private JobService jobService;
    @Resource
    private MembershipPaymentService membershipPaymentService;
    @Resource
    private StatisticsReportTemporaryService statisticsReportTemporaryService;
    @Autowired
    private UserPointAutoGrantService userPointAutoGrantService;

    @Override
    protected void valid(MinaPreOrderDto order, ZpLogin login) {
        AssertUtils.error(order.getOrderSn() == null, "参数错误");
        AssertUtils.error(order.getBizId() == null, "缴费节点信息缺失");
        XhyChangeApply apply = changeApplyService.getById(Math.toIntExact(order.getOrderSn()));
        AssertUtils.error(apply == null, "未找到变更申请");
        AssertUtils.error(apply.getProcessId() == null, "申请尚未发起流程，无法缴费");
        AssertUtils.error(apply.getAuditStatus() != null && apply.getAuditStatus() != 0, "申请已处理，无法缴费");
        // 校验流程当前节点 = 提交的节点
        XhyProcess process = processService.findProcessById(apply.getProcessId());
        AssertUtils.error(process == null, "流程不存在");
        AssertUtils.error(!order.getBizId().equals(process.getNodeId()), "当前节点已变更，请刷新页面后重试");
        // 校验未支付（优先按 py_id 关联的订单判断，兼容历史无 py_id）
        if (apply.getPyId() != null) {
            TkPayNotify linked = payNotifyService.getById(apply.getPyId());
            boolean hasPaid = linked != null && linked.getPayStatus() != null && linked.getPayStatus() == 1 && (linked.getDeleted() == null || linked.getDeleted() == 0);
            AssertUtils.error(hasPaid, "该缴费节点已支付，请勿重复支付");
        } else {
            boolean hasPaid = payNotifyService.getByShIdAndOrderType(order.getShId(), order.getOrderSn(), order.getOrderType(), null, order.getBizId()).stream().anyMatch(e -> e.getPayStatus() != null && e.getPayStatus() == 1);
            AssertUtils.error(hasPaid, "该缴费节点已支付，请勿重复支付");
        }
        // 金额校验：动态补差价
        BigDecimal feeAmount = changeApplyService.calcJobChangePayFee(order.getShId(), apply.getId());
        AssertUtils.error(feeAmount == null || feeAmount.compareTo(BigDecimal.ZERO) <= 0, "无需缴费");
        AssertUtils.error(order.getFee().compareTo(feeAmount) != 0, "支付金额错误");
    }

    @Override
    public TkPayNotify doSelf(MinaPreOrderDto order, ZpLogin login) {
        TkPayNotify payNotify = buildPayNotify(login, order);
        if (payNotify != null && payNotify.getId() != null && order.getOrderSn() != null) {
            changeApplyService.updateChangeApplyPyId(Math.toIntExact(order.getOrderSn()), payNotify.getId());
        }
        return payNotify;
    }

    /**
     * 支付成功落库会费明细：先 insert effective=false（避免 {@link MembershipPaymentService#add} 触发延长会期），再 update 为 effective=true；
     * 时段起点取支付成功日（自然日），终点取当前已缴费至；职务为目标职务。
     */
    private void insertMembershipPaymentAfterPaid(TkPayNotify payNotify, XhyChangeApply apply) {
        List<XhyMembershipPayment> existed = membershipPaymentService.getListByPayId(payNotify.getId());
        if (!existed.isEmpty()) {
            for (XhyMembershipPayment e : existed) {
                if (!Boolean.TRUE.equals(e.getEffective())) {
                    e.setEffective(true);
                    membershipPaymentService.update(e);
                    userPointAutoGrantService.addMemberFeePoint(e.getShId(), e.getMemberId(), e.getUserId(), e.getId().longValue(), e.getStartTime(), e.getCreateTime());
                }
            }
            return;
        }
        String jobIdStr = apply.getAfterInfoMap().get(ChangeApplyServiceImpl.CHANGE_JOB_ID);
        AssertUtils.error(StrUtil.isBlank(jobIdStr), "目标职务信息缺失");
        AssertUtils.error(!NumberUtil.isInteger(jobIdStr), "目标职务参数无效");
        Integer targetJobId = Integer.parseInt(jobIdStr);
        TKJob targetJob = jobService.findById(targetJobId);
        AssertUtils.error(targetJob == null, "目标职务不存在");
        if (!Objects.equals(targetJob.getBranchId(), payNotify.getBranchId())) {
            payNotify.setBranchId(targetJob.getBranchId());
            payNotifyService.updateById(payNotify);
        }
        XhyMember member = memberService.getMemberById(apply.getMemberId());
        AssertUtils.error(member == null, "会员信息不存在");
        Date anchor = payNotify.getPayTime() != null ? payNotify.getPayTime() : new Date();
        Date startTime = DateUtil.beginOfDay(anchor);
        Date endTime = member.getPayedTo() != null ? member.getPayedTo() : startTime;
        if (endTime.before(startTime)) {
            endTime = startTime;
        }
        XhyMembershipPayment payment = new XhyMembershipPayment();
        payment.setStartTime(startTime);
        payment.setEndTime(endTime);
        payment.setEffectiveTime(endTime);
        payment.setPayment(payNotify.getTotalFee());
        payment.setEffective(false);
        payment.setCreateTime(new Date());
        payment.setMemberId(apply.getMemberId());
        payment.setShId(payNotify.getShId());
        payment.setJobId(targetJobId);
        payment.setPayId(payNotify.getId());
        payment.setSupplementFee(1);
        if (Constants.isForever(endTime)) {
            payment.setMemberFeeTermType(MemberFeePriceConfig.TERM_TYPE_LIFETIME);
            payment.setMemberFeeOptionKey(MemberFeePriceConfig.OPTION_KEY_LIFETIME);
            payment.setMemberFeePayYear(null);
        }
        membershipPaymentService.add(payment);
        payment.setEffective(true);
        membershipPaymentService.update(payment);
        userPointAutoGrantService.addMemberFeePoint(payment.getShId(), payment.getMemberId(), payment.getUserId(), payment.getId().longValue(), payment.getStartTime(), payment.getCreateTime());
    }

    /**
     * 支付已成功前提下：统计 + 会费明细 + 推动变更流程（线上回调与线下到账等均走此处）。
     */
    private void afterMemberChangePaymentSuccess(TkPayNotify payNotify) {
        AssertUtils.error(payNotify.getPayStatus() == null || payNotify.getPayStatus() != 1, "订单未支付成功");
        statisticsReportTemporaryService.addStatisticsReportTemporaryByShId(payNotify.getShId(), 4);
        Integer applyId = Math.toIntExact(Long.parseLong(payNotify.getOrderSn()));
        XhyChangeApply apply = changeApplyService.getById(applyId);
        AssertUtils.error(apply == null, "未找到变更申请");
        insertMembershipPaymentAfterPaid(payNotify, apply);
        if (apply.getProcessId() != null) {
            processApplicationService.audit(new ProcessAuditDto(apply.getProcessId(), payNotify.getUserId(), 1, "支付费用"));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handlerAfterNotify(TkPayNotify payNotify) {
        afterMemberChangePaymentSuccess(payNotify);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditOfflinePay(TkPayNotify payNotify, Integer auditStatus) {
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRecord(TkPayNotify notify) {
        notify.setDeleted(1);
        notify.setUpdateTime(new Date());
        payNotifyService.updateById(notify);
    }

    @Override
    public void refund(TkPayNotify payNotify) {
        // 职务补差不开放主动退款；已发起的退款回调仍需完成订单状态收口。
    }

    @Override
    public void partRefund(XhyPayLog payLog) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean supportRefund() {
        return false;
    }

    @Override
    public boolean supportPartRefund() {
        return false;
    }

    /**
     * 对公转账审核到账等非小程序回调的成功路径（与 {@link #handlerAfterNotify} 同一套后置逻辑）。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void doAfterOfflinePayRec(TkPayNotify notify) {
        afterMemberChangePaymentSuccess(notify);
    }

    @Override
    public void refundRefuse(TkPayNotify notify) {
        notify.setRefundStatus(RefundStatusEnum.REFUND_REJECT.getStatus());
        payNotifyService.updateById(notify);
    }

    @Override
    public List<?> getOrderDetail(TkPayNotify notify) {
        return membershipPaymentService.getDetailListByPayId(notify.getId());
    }

    @Override
    public Long getPaySettingSubjectId(Long orderSn) {
        return orderSn;
    }

    @Override
    public void freePay(MinaPreOrderDto preOrderDto, ZpLogin login) {
        throw new UnsupportedOperationException();
    }
}
