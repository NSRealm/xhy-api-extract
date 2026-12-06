package com.shy.db.pay.handler;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.StrUtil;
import com.shy.common.bo.MemberFeePriceConfig;
import com.shy.common.enums.Constants;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.db.dto.MinaPreOrderDto;
import com.shy.db.entity.*;
import com.shy.db.enums.ApplyStatusEnum;
import com.shy.db.enums.OrderTypeEnum;
import com.shy.db.enums.RefundStatusEnum;
import com.shy.db.pay.annotation.PayHandler;
import com.shy.db.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.shy.db.service.MemberUserService;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @date 2022/2/15
 * @desc
 */
@Component
@PayHandler(type = OrderTypeEnum.MEMBER_APPLY)
public class MemberApplyPayHandler extends AbstractPayHandler {

    @Autowired
    private JobService jobService;
    @Autowired
    private MemberUserService MemberUserService;
    @Autowired
    private RoleService roleService;
    @Autowired
    private StatisticsReportTemporaryService statisticsReportService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private UserApplyService userApplyService;
    @Autowired
    private MembershipPaymentService membershipPaymentService;
    @Resource
    private MemberService memberService;
    @Resource
    private MemberFeeService memberFeeService;

    @Override
    public TkPayNotify doSelf(MinaPreOrderDto order, ZpLogin login) {
        List<XhyMemberApply> applies = userApplyService.getByIds(order.getApplyIds());
        TkPayNotify notify = checkPayOrder(order, applies, login);
        applies.forEach(e -> {
            e.setPayId(notify.getId());
            //对公转账才改状态为待确认到账，防止微信支付取消的情况
            if (e.getAuditStatus() != null && e.getAuditStatus() == 1) {
                e.setApplyStatus(order.getOffline() ? ApplyStatusEnum.PASS_CONFIRM_PAY.getStatus() : ApplyStatusEnum.PASS_WAIT_PAY.getStatus());
            } else {
                e.setApplyStatus(order.getOffline() ? ApplyStatusEnum.WAIT_CONFIRM_PAY.getStatus() : ApplyStatusEnum.WAIT_PAY.getStatus());
            }
        });
        userApplyService.batchUpdate(applies);

        XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(order.getShId());
        boolean memberFeePriceOption = hasMemberFeePriceOption(order);
        boolean reuseV2Payment = memberFeePriceOption && applies.size() == 1
                && validateExistingV2PaymentSnapshot(order, applies.get(0), notify.getId());
        if (!reuseV2Payment) {
            // 复用订单重新发起支付时先清理旧快照，保证一个订单只有一条快照（旧版无套餐时同样适用）
            membershipPaymentService.logicDeleteByPayId(notify.getId());
            applies.forEach(e -> {
                TKJob job = jobService.findById(e.getApplyJob());
                ZpRole role = roleService.getByRoleCode(order.getShId(), job.getRoleCode());
                MemberFeePriceConfig.PriceOption selectedOption = memberFeePriceOption
                        ? memberFeeService.validateMemberFeePriceOption(
                        e, job, chamberSetting, role.getMemberModel(),
                        order.getMemberFeeOptionKey(), order.getFee())
                        : null;
                BigDecimal paymentFee = selectedOption == null
                        ? memberService.getMembershipPayFeeByApply(e, job, order.getPayYear(), chamberSetting)
                        : selectedOption.getAmount();
                addSinglePaymentRecord(order, notify, chamberSetting, job, paymentFee, selectedOption);
            });
        }

        if (CommonUtil.collectionIsNotNull(applies) && !applies.get(0).getBranchId().equals(notify.getBranchId())) {
            notify.setBranchId(applies.get(0).getBranchId());
            payNotifyService.updateById(notify);
        }
        return notify;
    }

    private TkPayNotify checkPayOrder(MinaPreOrderDto order, List<XhyMemberApply> applies, ZpLogin login) {
        List<Integer> payIds = applies.stream().map(XhyMemberApply::getPayId).filter(e -> e != null && e > 0)
                .collect(Collectors.toList());
        if (payIds.isEmpty()) {
            return buildPayNotify(login, order);
        }
        // getByIds 已改为按支付单 id 返回 Map；此处只需判空/取一条，故取 values
        List<TkPayNotify> notifyList = new ArrayList<>(payNotifyService.getByIds(payIds).values());
        if (notifyList.isEmpty()) {
            return buildPayNotify(login, order);
        }
        if (notifyList.size() == 1) {
            TkPayNotify notify = notifyList.get(0);
            notify.setTotalFee(order.getFee());
            return notify;
        }
        applies.stream().filter(e -> e.getMemberType() == 2).findAny().ifPresent(e -> {
            throw new ValidateException("单位会员申请不支持批量缴费！");
        });

        //多人支付只有mms单位员工列表，所以这里的申请主体必须是个人
        List<Long> userIds = applies.stream().map(XhyMemberApply::getSubjectId).collect(Collectors.toList());
        Map<Long, XhyUser> userMap = MemberUserService.getByIds(userIds);
        applies.stream().filter(e -> !userMap.containsKey(e.getSubjectId())).findAny().ifPresent(e -> {
            throw new ValidateException("支付失败，勾选记录中{}未找到用户信息！", e.getId());
        });
        Map<Integer, List<XhyMemberApply>> map = applies.stream().collect(Collectors.groupingBy(XhyMemberApply::getPayId));
        List<String> groupUser = map.values().stream().map(e -> e.stream()
                        .map(a -> userMap.get(a.getSubjectId()))
                        .collect(Collectors.toList()))
                .map(e -> e.stream().map(XhyUser::getUsername)
                        .collect(Collectors.joining(","))).collect(Collectors.toList());
        throw new ValidateException("请按首次发起支付的分组：{}分批支付，或联系系统管理员删除订单重新支付", String.join("/", groupUser));
    }


    private void addSinglePaymentRecord(MinaPreOrderDto order, TkPayNotify notify, XhyGlobalConfig chamberSetting,
                                        TKJob job, BigDecimal paymentFee,
                                        MemberFeePriceConfig.PriceOption selectedOption) {
        Date startTime = new Date();
        // 职务是按年缴费
        ZpRole role = roleService.getByRoleCode(order.getShId(), job.getRoleCode());
        //如果是自然年模式，起始日期为当年开始时间
        if (role.getMemberModel() == 3) {
            startTime = DateUtil.beginOfYear(startTime);
        }

        Date expireTime = selectedOption == null
                ? memberService.getJobExpireTime(startTime, order.getPayYear(), chamberSetting, job)
                : memberFeeService.getJobExpireTime(startTime, selectedOption.getPayYear(),
                selectedOption.getTermType(), chamberSetting, job);

        XhyMembershipPayment payment = new XhyMembershipPayment();
        payment.setPayment(paymentFee);
        payment.setStartTime(startTime);
        payment.setEndTime(expireTime);
        payment.setEffectiveTime(expireTime);
        payment.setCreateTime(new Date());
        payment.setShId(order.getShId());
        payment.setJobId(job.getId());
        payment.setEffective(false);
        payment.setPayId(notify.getId());
        if (selectedOption != null) {
            payment.setMemberFeeTermType(selectedOption.getTermType());
            payment.setMemberFeeOptionKey(selectedOption.getOptionKey());
            payment.setMemberFeePayYear(selectedOption.getPayYear());
        }
        membershipPaymentService.add(payment);
    }

    @Override
    protected void valid(MinaPreOrderDto order, ZpLogin login) {
        if (CollUtil.isEmpty(order.getApplyIds())) {
            throw new ValidateException("请传入申请记录id");
        }
        List<XhyMemberApply> applies = userApplyService.getByIds(order.getApplyIds());
        if (applies.isEmpty()) {
            throw new ValidateException("未找到申请记录！");
        }
        applies.stream().filter(e -> !ApplyStatusEnum.needPay(e.getApplyStatus()) && e.getProcessId() == null)
                .findAny().ifPresent(e -> {
                    throw new ValidateException("申请记录不合法");
                });
        XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(order.getShId());
        boolean memberFeePriceOption = hasMemberFeePriceOption(order);
        boolean useV2MemberFeePricing = applies.size() == 1 && order.isMemberFeePricingV2Supported()
                && memberFeeService.hasV2MemberFeePriceConfig(jobService.findById(applies.get(0).getApplyJob()));
        if (useV2MemberFeePricing || memberFeePriceOption) {
            // 单位员工代缴只开放首年全免费批次；每条申请仍按当前套餐核价并生成独立会费记录。
            if (applies.size() > 1 && (!MemberFeePriceConfig.yearOptionKey(1).equals(order.getMemberFeeOptionKey())
                    || order.getFee() == null || order.getFee().compareTo(BigDecimal.ZERO) != 0)) {
                throw new ValidateException("会费套餐仅支持批量0元首年入会缴费！");
            }
            for (XhyMemberApply apply : applies) {
                if (!order.isMemberFeePricingV2Supported()) {
                    throw new ValidateException("请升级小程序版本后重新选择会费套餐！");
                }
                AssertUtils.error(!Objects.equals(apply.getShId(), order.getShId())
                        || !Boolean.FALSE.equals(apply.getDeleted()), "申请记录不合法");
                TKJob job = jobService.findById(apply.getApplyJob());
                if (!memberFeeService.hasV2MemberFeePriceConfig(job)) {
                    throw new ValidateException("会费套餐已变更，请重新选择！");
                }
                XhyMember existingMember = resolveExistingMember(apply);
                if (existingMember != null && Constants.isForever(existingMember.getPayedTo())) {
                    throw new ValidateException("已终身缴费，无需重复缴纳！");
                }
                if (!memberFeePriceOption) {
                    throw new ValidateException("请选择会费套餐！");
                }
                ZpRole role = roleService.getByRoleCode(order.getShId(), job.getRoleCode());
                boolean annualMemberFeeOption = order.getMemberFeeOptionKey()
                        .startsWith(MemberFeePriceConfig.TERM_TYPE_YEAR + "_");
                if (existingMember != null && annualMemberFeeOption
                        && Objects.equals(role.getMemberModel(), 3)
                        && Boolean.TRUE.equals(chamberSetting.getMemberFeeNaturalYearCurrentOnly())
                        && Boolean.TRUE.equals(membershipPaymentService.checkPaymentYear(
                        existingMember.getShId(), existingMember.getId(),
                        String.valueOf(DateUtil.year(new Date()))))) {
                    throw new ValidateException("该会员已缴纳本年度会费！");
                }
                if (applies.size() == 1 && validateExistingV2PaymentSnapshot(order, apply, apply.getPayId())) {
                    continue;
                }
                memberFeeService.validateMemberFeePriceOption(
                        apply, job, chamberSetting, role.getMemberModel(),
                        order.getMemberFeeOptionKey(), order.getFee());
            }
            order.setOrderSn(applies.get(0).getApplyJob().longValue());
            return;
        }
        BigDecimal fee = applies.stream().map(e -> {
            TKJob job = jobService.findById(e.getApplyJob());
            return memberService.getMembershipPayFeeByApply(
                    e, job, order.getPayYear(), chamberSetting);
        }).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
        AssertUtils.error(fee.doubleValue() == 0, "支付金额错误！");

        order.setFee(fee);
        order.setOrderSn(applies.get(0).getApplyJob().longValue());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditOfflinePay(TkPayNotify payNotify, Integer auditStatus) {
        payNotify.setUpdateTime(new Date());
        payNotifyService.updateById(payNotify);
        if (auditStatus != 1) {
            return;
        }
        validateMemberFeePricePayment(payNotify);
        //判断是否需要审核，如果不需要审核则将入会申请自动通过
        userApplyService.autoAudit(payNotify.getShId(), payNotify.getId());

        // 缴费统计表增加记录
        statisticsReportService.addStatisticsReportTemporaryByShId(payNotify.getShId(), 4);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRecord(TkPayNotify notify) {
        List<XhyMemberApply> apply = userApplyService.getByPayId(notify.getShId(), notify.getId());
        AssertUtils.error(apply.isEmpty(), "删除失败，未找到订单对应的申请记录！");
        apply.stream().filter(e -> !canDeleteOrder(e)).findAny().ifPresent(e -> {
            throw new ValidateException("无法删除，订单关联的入会申请记录已进入审核流程或审核已通过！");
        });
        apply.forEach(e -> {
            if (e.getAuditStatus() != -1) {
                if (needRollbackPayStatus(e)) {
                    e.setApplyStatus(e.getApplyStatus() - 1);
                }
                e.setPayId(0);
                userApplyService.update(e);
            }
        });


        notify.setDeleted(1);
        payNotifyService.updateById(notify);
    }

    private boolean canDeleteOrder(XhyMemberApply apply) {
        return needRollbackPayStatus(apply)
                || apply.getAuditStatus() == -1
                || (apply.getApplyStatus() == ApplyStatusEnum.COMPLETE.getStatus() && apply.getAuditStatus() == 2);
    }

    private boolean needRollbackPayStatus(XhyMemberApply apply) {
        return apply.getApplyStatus() == ApplyStatusEnum.WAIT_CONFIRM_PAY.getStatus()
                || apply.getApplyStatus() == ApplyStatusEnum.PASS_CONFIRM_PAY.getStatus();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refund(TkPayNotify notify) {
        AssertUtils.error(notify == null, "退款订单不能为空！");
        // 退会流程负责会员信息，退费仅由通用退款流程更新资金与订单状态。
    }

    /**
     * 退款回调可能重复到达：订单已标记已退款时跳过 updateRefundStatus，避免重复写流水。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void doRefund(TkPayNotify notify) {
        AssertUtils.error(notify == null, "退款订单不能为空！");
        if (Objects.equals(notify.getRefundStatus(), RefundStatusEnum.REFUND_SUCCESS.getStatus())) {
            return;
        }
        refund(notify);
        updateRefundStatus(notify, payNotifyService, false, null);
    }

    @Override
    public void partRefund(XhyPayLog payLog) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean supportRefund() {
        return true;
    }

    @Override
    public boolean supportPartRefund() {
        return false;
    }

    @Override
    public void doAfterOfflinePayRec(TkPayNotify notify) {
        auditOfflinePay(notify, 1);
    }

    @Override
    public void refundRefuse(TkPayNotify notify) {
        notify.setRefundStatus(RefundStatusEnum.REFUND_REJECT.getStatus());
        payNotifyService.updateById(notify);
    }

    /**
     * 入会申请
     * @param notify
     * @return
     */
    @Override
    public List<?> getOrderDetail(TkPayNotify notify) {
        return userApplyService.getOrderDetail(notify.getShId(), notify.getId());
    }

    @Override
    public Long getPaySettingSubjectId(Long orderSn) {
        return 0L;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void freePay(MinaPreOrderDto preOrderDto, ZpLogin login) {
        if (!hasMemberFeePriceOption(preOrderDto)) {
            throw new ValidateException("旧版入会申请不支持0元支付！");
        }
        valid(preOrderDto, login);
        if (preOrderDto.getFee() == null || preOrderDto.getFee().compareTo(BigDecimal.ZERO) != 0) {
            throw new ValidateException("缴费金额不为0，创建订单失败！");
        }
        preOrderDto.setOffline(false);
        TkPayNotify payNotify = doSelf(preOrderDto, login);
        if (Objects.equals(payNotify.getPayStatus(), 1)) {
            throw new ValidateException("订单已支付，请刷新页面查看！");
        }
        payNotify.setPayStatus(1);
        payNotify.setPayTime(new Date());
        payNotify.setNote("会费套餐实付0元");
        payNotifyService.updateById(payNotify);
        handlerAfterNotify(payNotify);
    }

    @Override
    public void handlerAfterNotify(TkPayNotify payNotify) {
        validateMemberFeePricePayment(payNotify);
        // 缴费统计表增加记录
        statisticsReportService.addStatisticsReportTemporaryByShId(payNotify.getShId(), 4);

        //判断是否需要审核，如果不需要审核则将申请自动通过
        userApplyService.autoAudit(payNotify.getShId(), payNotify.getId());
    }

    private boolean hasMemberFeePriceOption(MinaPreOrderDto order) {
        return StrUtil.isNotBlank(order.getMemberFeeOptionKey());
    }

    private boolean validateExistingV2PaymentSnapshot(MinaPreOrderDto order, XhyMemberApply apply,
                                                       Integer payId) {
        if (payId == null || payId <= 0) {
            return false;
        }
        List<XhyMembershipPayment> paymentList = membershipPaymentService.getListByPayId(payId);
        if (paymentList.isEmpty()) {
            return false;
        }
        // 仅单条、V2 计价且与本次请求完全一致时，才视为可复用的快照
        boolean snapshotMatches = paymentList.size() == 1
                && StrUtil.isNotBlank(paymentList.get(0).getMemberFeeTermType())
                && Objects.equals(paymentList.get(0).getJobId(), apply.getApplyJob())
                && Objects.equals(paymentList.get(0).getMemberFeeOptionKey(), order.getMemberFeeOptionKey())
                && paymentList.get(0).getPayment() != null && order.getFee() != null
                && paymentList.get(0).getPayment().compareTo(order.getFee()) == 0;
        if (snapshotMatches) {
            return true;
        }
        // 旧快照与本次请求不一致（换套餐/金额、旧版计价或多条脏数据）：
        // 逻辑删除旧快照并返回 false 走重建，而不是抛异常让用户删单重试；
        // logicDeleteByPayId 为写库操作（落主库），配合外层事务与后续 addSinglePaymentRecord 保持一致。
        membershipPaymentService.logicDeleteByPayId(payId);
        return false;
    }

    private XhyMember resolveExistingMember(XhyMemberApply apply) {
        if (apply.getMemberId() != null && apply.getMemberId() > 0) {
            return memberService.getMemberById(apply.getMemberId());
        }
        if (Objects.equals(apply.getMemberType(), 1) && apply.getSubjectId() != null) {
            List<XhyMember> members = MemberUserService.getMemberInfoByUserId(apply.getSubjectId(), 1);
            if (CollUtil.isNotEmpty(members)) {
                return members.stream()
                        .filter(member -> Objects.equals(member.getShId(), apply.getShId())
                                && Objects.equals(member.getBranchId(), apply.getBranchId()))
                        .findFirst()
                        .orElse(null);
            }
        }
        if (Objects.equals(apply.getMemberType(), 2) && apply.getSubjectId() != null) {
            return memberService.getByCompanyId(apply.getSubjectId(), apply.getBranchId());
        }
        return null;
    }

    private void validateMemberFeePricePayment(TkPayNotify payNotify) {
        List<XhyMembershipPayment> paymentList = membershipPaymentService.getListByPayId(payNotify.getId());
        boolean hasV2Payment = paymentList.stream()
                .anyMatch(payment -> StrUtil.isNotBlank(payment.getMemberFeeTermType()));
        if (!hasV2Payment) {
            return;
        }
        BigDecimal paymentTotal = paymentList.stream()
                .map(XhyMembershipPayment::getPayment)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (payNotify.getTotalFee() == null || paymentTotal.compareTo(payNotify.getTotalFee()) != 0) {
            throw new ValidateException("订单金额与会费套餐快照不一致，无法确认到账！");
        }
    }

}
