package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.util.AssertUtils;
import com.shy.db.entity.*;
import com.shy.db.enums.OrderTypeEnum;
import com.shy.db.enums.PayTypeEnum;
import com.shy.db.enums.RefundStatusEnum;
import com.shy.db.service.*;
import com.shy.db.vo.MemberDepartRefundOrderVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class MemberDepartRefundServiceImpl implements MemberDepartRefundService {

    @Autowired
    private UserDepartService userDepartService;
    @Autowired
    private PayNotifyService payNotifyService;
    @Autowired
    private UserApplyService userApplyService;
    @Autowired
    private JobService jobService;
    @Autowired
    private MembershipPaymentService membershipPaymentService;

    @Override
    public List<MemberDepartRefundOrderVo> getOrderList(Integer shId, Integer departId) {
        TkUserDepart depart = getValidDepart(shId, departId);
        List<XhyMemberApply> applies = getPassedApplyList(shId, depart.getMemberId());
        if (CollUtil.isEmpty(applies)) {
            return new ArrayList<>(0);
        }
        List<Integer> payIds = applies.stream()
                .map(XhyMemberApply::getPayId)
                .filter(Objects::nonNull)
                .filter(id -> id > 0)
                .distinct()
                .collect(Collectors.toList());
        // getByIds 已改为按支付单 id 返回 Map，无需再自行 toMap
        Map<Integer, TkPayNotify> notifyMap = payNotifyService.getByIds(payIds);
        Map<Integer, TKJob> jobMap = getApplyJobMap(applies);

        return applies.stream()
                .map(apply -> buildOrderVo(shId, depart.getMemberId(), apply, notifyMap.get(apply.getPayId()), jobMap))
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(MemberDepartRefundOrderVo::getPayTime,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.toList());
    }

    @Override
    public void departRefund(Integer shId, Integer departId, Integer payId) {
        // 本方法不做本地写库（只读校验 + 发起退款），刻意不加 @Transactional：
        // initiateOrderRefund 会调支付网关（微信/华夏等外部 HTTP），包在事务里就是「持锁等第三方」。
        // 退会相关的业务写（会员状态等）由退会流程自己的事务负责，退款先发起、失败直接抛出让调用方重试。
        TkUserDepart depart = getValidDepart(shId, departId);
        MemberDepartRefundOrderVo order = checkCanRefund(shId, depart.getMemberId(), payId);
        AssertUtils.error(!Boolean.TRUE.equals(order.getCanRefund()), order.getDisabledReason());

        TkPayNotify notify = payNotifyService.getById(payId);
        payNotifyService.initiateOrderRefund(notify);
    }

    @Override
    public String getRecoverDisabledReason(Integer shId, Integer departId) {
        for (MemberDepartRefundOrderVo order : getOrderList(shId, departId)) {
            Integer refundStatus = order.getRefundStatus();
            if (Objects.equals(refundStatus, RefundStatusEnum.REFUND_SUCCESS.getStatus())) {
                return "该会员已退费成功，不能恢复会员！";
            }
            if (Objects.equals(refundStatus, RefundStatusEnum.WAIT_REFUND.getStatus())
                    || Objects.equals(refundStatus, RefundStatusEnum.REFUNDING.getStatus())) {
                return "该会员订单退款中，不能恢复会员！";
            }
        }
        return "";
    }

    private MemberDepartRefundOrderVo checkCanRefund(Integer shId, Long memberId, Integer payId) {
        TkPayNotify notify = payNotifyService.getById(payId);
        XhyMemberApply apply = getPassedApplyList(shId, memberId).stream()
                .filter(e -> Objects.equals(e.getPayId(), payId))
                .findFirst()
                .orElse(null);
        MemberDepartRefundOrderVo order = buildOrderVo(shId, memberId, apply, notify,
                getApplyJobMap(apply == null ? new ArrayList<>(0) : Collections.singletonList(apply)));
        AssertUtils.error(order == null, "未找到可退费订单！");
        return order;
    }

    private MemberDepartRefundOrderVo buildOrderVo(Integer shId, Long memberId, XhyMemberApply apply,
                                                   TkPayNotify notify, Map<Integer, TKJob> jobMap) {
        if (apply == null || apply.getPayId() == null || apply.getPayId() <= 0) {
            return null;
        }
        if (notify == null || notify.getOrderType() == null
                || !notify.getOrderType().equals(OrderTypeEnum.MEMBER_APPLY.getOrderType())) {
            return null;
        }
        MemberDepartRefundOrderVo vo = new MemberDepartRefundOrderVo();
        vo.setPayId(apply.getPayId());
        vo.setPayTime(notify.getPayTime());
        vo.setTotalFee(notify.getTotalFee());
        vo.setRefundFee(notify.getRefundFee());
        vo.setPayResult(notify.getPayResult());
        vo.setPayStatus(notify.getPayStatus());
        vo.setRefundStatus(notify.getRefundStatus());
        vo.setPayType(notify.getPayType());
        TKJob job = jobMap == null ? null : jobMap.get(apply.getApplyJob());
        vo.setJobName(job == null ? null : job.getJobName());

        String disabledReason = getDisabledReason(shId, memberId, apply, notify);
        vo.setCanRefund(disabledReason == null);
        vo.setDisabledReason(disabledReason);
        return vo;
    }

    private String getDisabledReason(Integer shId, Long memberId, XhyMemberApply apply, TkPayNotify notify) {
        if (apply == null || !Objects.equals(apply.getMemberId(), memberId)) {
            return "订单不属于当前退会会员";
        }
        if (notify.getShId() == null || !notify.getShId().equals(shId)) {
            return "订单不属于当前协会";
        }
        if (!Objects.equals(notify.getId(), apply.getPayId())) {
            return "订单不属于当前入会申请";
        }
        if (notify.getDeleted() != null && notify.getDeleted() == 1) {
            return "订单已删除";
        }
        Integer refundStatus = notify.getRefundStatus();
        if (refundStatus != null && refundStatus == RefundStatusEnum.REFUND_SUCCESS.getStatus()) {
            return "订单已退款";
        }
        if (refundStatus != null && refundStatus == RefundStatusEnum.REFUNDING.getStatus()) {
            return "订单退款中";
        }
        if (refundStatus != null && refundStatus != 0) {
            return "当前退款状态不支持自动退费";
        }
        if (notify.getPayStatus() == null || notify.getPayStatus() != 1) {
            return "订单未到账，无法退费";
        }
        if (notify.getPayType() == null
                || (!notify.getPayType().equals(PayTypeEnum.MINA_PAY.getPayType())
                && !notify.getPayType().equals(PayTypeEnum.WECHAT_PAY.getPayType()))) {
            return "当前支付方式不支持自动退费";
        }
        List<XhyMembershipPayment> payments = membershipPaymentService.getListByPayId(notify.getId());
        if (CollUtil.isEmpty(payments)) {
            return "未找到会费缴纳记录";
        }
        List<Long> memberIds = payments.stream()
                .map(XhyMembershipPayment::getMemberId)
                .filter(Objects::nonNull)
                .filter(id -> id > 0)
                .distinct()
                .collect(Collectors.toList());
        if (memberIds.size() != 1) {
            return "该订单包含多人缴费，暂不支持自动退费";
        }
        if (!memberIds.get(0).equals(memberId)) {
            return "订单不属于当前会员";
        }
        return null;
    }

    private TkUserDepart getValidDepart(Integer shId, Integer departId) {
        AssertUtils.error(shId == null || departId == null, "参数错误！");
        TkUserDepart depart = userDepartService.getDetailById(shId, departId);
        AssertUtils.error(depart == null || !Objects.equals(depart.getShId(), shId)
                || (depart.getDeleted() != null && depart.getDeleted() == 1), "未找到退会记录！");
        return depart;
    }

    private List<XhyMemberApply> getPassedApplyList(Integer shId, Long memberId) {
        AssertUtils.error(shId == null || memberId == null, "参数错误！");
        return userApplyService.findPassedByMemberId(shId, memberId);
    }

    private Map<Integer, TKJob> getApplyJobMap(List<XhyMemberApply> applies) {
        if (CollUtil.isEmpty(applies)) {
            return new HashMap<>();
        }
        List<Integer> jobIds = applies.stream()
                .map(XhyMemberApply::getApplyJob)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        return CollUtil.isEmpty(jobIds) ? new HashMap<>() : jobService.getByIds(jobIds);
    }
}
