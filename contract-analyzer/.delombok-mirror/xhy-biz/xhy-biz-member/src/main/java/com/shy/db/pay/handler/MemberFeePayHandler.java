package com.shy.db.pay.handler;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.StrUtil;
import com.shy.common.annotation.TaskExecute;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.MemberFeePriceConfig;
import com.shy.common.enums.Constants;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.DateUtils;
import com.shy.db.dto.MinaPreOrderDto;
import com.shy.db.dto.MemberFeePaymentPlan;
import com.shy.db.entity.*;
import com.shy.db.enums.OrderTypeEnum;
import com.shy.db.enums.RefundStatusEnum;
import com.shy.db.notice.VarReplaceBo;
import com.shy.db.pay.annotation.PayHandler;
import com.shy.db.service.*;
import com.shy.db.service.UserPointAutoGrantService;
import com.shy.db.vo.ZpMyJobMemShipList;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 入会申请缴费逻辑 可在 3.0.4之后去除
 * @author lxl
 * @date 2022/2/15
 * @desc
 */
@Component
@PayHandler(type = OrderTypeEnum.MEMBER_FEE)
public class MemberFeePayHandler extends AbstractPayHandler {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MemberFeePayHandler.class);
    private static final String MEMBER_FEE_PRICE_MIN_MINA_VERSION = "5.6.3";
    private static final String BACK_PAY_MIN_MINA_VERSION = "5.8.0";
    @Autowired
    private JobService jobService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private CertService certService;
    @Autowired
    private StatisticsReportTemporaryService statisticsReportService;
    @Autowired
    private UserService userService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private AdminService adminService;
    @Autowired
    private UserPointAutoGrantService userPointAutoGrantService;
    @Autowired
    private MessageService messageService;
    @Autowired
    private SubscribeTemplateService subscribeTemplateService;
    @Autowired
    private MembershipPaymentService membershipPaymentService;
    @Autowired
    private MemberFeeService memberFeeService;
    @Autowired
    private FormService formService;

    @Override
    public TkPayNotify doSelf(MinaPreOrderDto order, ZpLogin login) {
        TkPayNotify payNotify = buildPayNotify(login, order);
        XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(payNotify.getShId());
        //多人缴费
        if (order.getMultiMemberIds() != null) {
            doMultiPay(order, payNotify, chamberSetting);
            return payNotify;
        }
        addPayment(order.getOrderSn().intValue(), payNotify.getMemberId(), order, chamberSetting, payNotify, payNotify.getTotalFee());
        return payNotify;
    }

    private void addPayment(Integer jobId, Long memberId, MinaPreOrderDto order, XhyGlobalConfig chamberSetting, TkPayNotify payNotify, BigDecimal totalFee) {
        XhyMember member = memberService.getMemberById(memberId);
        if (order.getBackPayYear() != null) {
            // 往年会费：强制自然年区间，不走续费起点/套餐起止
            addBackPayPayment(jobId, member, order, payNotify, totalFee);
            return;
        }
        Date expireTime;
        Date startTime;
        TKJob job = jobService.findById(jobId);
        ZpRole role = memberService.getRoleByMemberId(member.getId(), member.getShId());
        boolean isLevelJob = !Objects.equals(member.getJobId(), job.getId());
        Integer targetBranchId = resolveTargetBranchId(order.getUrgeBranchId(), member.getBranchId());
        MemberFeePaymentPlan paymentPlan = null;
        if (hasMemberFeePriceOption(order)) {
            paymentPlan = memberFeeService.resolveMemberFeePaymentPlan(member, job, chamberSetting, order.getMemberFeeOptionKey(), isLevelJob);
            BigDecimal payableAmount = calculatePayableAmount(member, chamberSetting, paymentPlan.getAmount(), isLevelJob);
            if (totalFee == null || totalFee.compareTo(payableAmount) != 0) {
                throw new ValidateException("会费套餐金额有误，请重新选择！");
            }
            totalFee = payableAmount;
        }
        // 会员缴费订单归属与本次选择的推荐机构保持一致，避免订单和缴费记录口径分裂
        if (!Objects.equals(targetBranchId, payNotify.getBranchId())) {
            payNotify.setBranchId(targetBranchId);
            payNotifyService.updateById(payNotify);
        }
        if (paymentPlan != null) {
            startTime = paymentPlan.getStartTime();
            expireTime = paymentPlan.getEndTime();
        } else {
            if (role.getMemberModel().equals(1)) {
                //固定期限  任期内有效 从上次欠费截止日算起
                startTime = member.getPayedTo() == null ? new Date() : DateUtil.offsetDay(member.getPayedTo(), 1);
            } else if (role.getMemberModel().equals(3)) {
                //自然年模式，如果缴费至是空的/设置了只允许缴费当年会费，起始时间为当年，否则为已缴费至的年份+1
                startTime = member.getPayedTo() == null || chamberSetting.getMemberFeeNaturalYearCurrentOnly() ? DateUtil.beginOfYear(new Date()) : DateUtil.beginOfYear(DateUtil.offset(member.getPayedTo(), DateField.YEAR, 1));
            } else {
                //动态会费 欠费立即失效 从当前日期/有效期取最大值
                startTime = member.getExpireTime() == null || member.getExpireTime().before(new Date()) ? new Date() : DateUtil.offsetDay(member.getExpireTime(), 1);
                //如果开启了缴费可选职务，startTime必定为当前时间
                if (chamberSetting.getMemberFeeChosen() && job.getFeeType() == 1) {
                    Integer userJobId = member.getJobId();
                    //缴费职务无变动，续期
                    if (Objects.equals(userJobId, job.getId())) {
                        startTime = member.getPayedTo() == null || member.getPayedTo().before(new Date()) ? new Date() : member.getPayedTo();
                    } else {
                        startTime = new Date();
                    }
                }
            }
            if (job.getFeeType() == 2) {
                expireTime = DateUtils.addYears(startTime, chamberSetting.getSessionYears());
            } else if (job.getFeeType() == 4) {
                expireTime = DateUtils.addYears(startTime, job.getPayYear());
            } else if (job.getFeeType() == 1) {
                expireTime = DateUtils.addYears(startTime, order.getPayYear());
            } else {
                expireTime = Constants.FOREVER;
            }
            if (totalFee == null) {
                totalFee = memberService.getMembershipPayFeeByMember(member, job, order.getPayYear(), isLevelJob, chamberSetting);
            }
            expireTime = DateUtils.addDay(expireTime, -1);
        }
        XhyMembershipPayment membershipPayment = new XhyMembershipPayment();
        membershipPayment.setStartTime(startTime);
        membershipPayment.setEndTime(expireTime);
        membershipPayment.setEffectiveTime(expireTime);
        membershipPayment.setPayment(totalFee);
        membershipPayment.setEffective(false);
        membershipPayment.setCreateTime(new Date());
        membershipPayment.setMemberId(memberId);
        membershipPayment.setShId(order.getShId());
        membershipPayment.setJobId(job.getId());
        membershipPayment.setPayId(payNotify.getId());
        membershipPayment.setUrgeBranchId(targetBranchId);
        if (paymentPlan != null) {
            membershipPayment.setMemberFeeTermType(paymentPlan.getTermType());
            membershipPayment.setMemberFeeOptionKey(paymentPlan.getOptionKey());
            membershipPayment.setMemberFeePayYear(paymentPlan.getPayYear());
        }
        membershipPaymentService.add(membershipPayment);
    }

    /**
     * 写入往年会费明细：区间固定 backPayYear 的 1/1～12/31（与按年缴费截止日期口径一致）。
     * 不写 supplementFee——往年缴费是正常会费，等级变更补差价才用该标记。
     */
    private void addBackPayPayment(Integer jobId, XhyMember member, MinaPreOrderDto order, TkPayNotify payNotify, BigDecimal totalFee) {
        if (member == null) {
            throw new ValidateException("未找到会员信息！");
        }
        Date startTime = DateUtil.beginOfYear(DateUtil.parse(order.getBackPayYear() + "-01-01"));
        // 与现有按年缴费一致：结束日为下一年同日前一天（即该年 12-31 0 点）
        Date expireTime = DateUtils.addDay(DateUtils.addYears(startTime, 1), -1);
        Integer targetBranchId = resolveTargetBranchId(order.getUrgeBranchId(), member.getBranchId());
        XhyMembershipPayment membershipPayment = new XhyMembershipPayment();
        membershipPayment.setStartTime(startTime);
        membershipPayment.setEndTime(expireTime);
        membershipPayment.setEffectiveTime(expireTime);
        membershipPayment.setPayment(totalFee);
        membershipPayment.setEffective(false);
        membershipPayment.setCreateTime(new Date());
        membershipPayment.setMemberId(member.getId());
        membershipPayment.setShId(order.getShId());
        membershipPayment.setJobId(jobId);
        membershipPayment.setPayId(payNotify.getId());
        membershipPayment.setUrgeBranchId(targetBranchId);
        // 订单归属与催缴机构保持一致，避免分会会员订单落在总会
        if (!Objects.equals(targetBranchId, payNotify.getBranchId())) {
            payNotify.setBranchId(targetBranchId);
            payNotifyService.updateById(payNotify);
        }
        // v2 快照只记 YEAR_1，金额在校验阶段已与 annualFee 对齐
        if (hasMemberFeePriceOption(order)) {
            membershipPayment.setMemberFeeTermType(MemberFeePriceConfig.TERM_TYPE_YEAR);
            membershipPayment.setMemberFeeOptionKey(order.getMemberFeeOptionKey());
            membershipPayment.setMemberFeePayYear(1);
        }
        membershipPaymentService.add(membershipPayment);
    }

    /**
     * 往年会费下单门闸：版本、本人、职务存在性；业务规则进 validateBackPayOrder。
     */
    private void validBackPay(MinaPreOrderDto order, ZpLogin login) {
        if (StrUtil.isBlank(order.getMinaVersion()) || StrUtil.compareVersion(order.getMinaVersion(), BACK_PAY_MIN_MINA_VERSION) < 0) {
            throw new ValidateException("请升级小程序版本！");
        }
        if (order.getMultiMemberIds() != null) {
            throw new ValidateException("往年会费不支持批量缴费！");
        }
        if (order.getMemberId() != null && order.getMemberId() > 0) {
            throw new ValidateException("往年会费仅支持本人缴费！");
        }
        if (login.getMemberId() == null || login.getMemberId() <= 0) {
            throw new ValidateException("请先登录会员");
        }
        TKJob job = jobService.findById(order.getOrderSn().intValue());
        if (job == null || Objects.equals(job.getForbidden(), 1)) {
            throw new ValidateException("创建订单失败，请确认职务是否存在！");
        }
        XhyMember member = memberService.getMemberById(login.getMemberId());
        if (member == null) {
            throw new ValidateException("未找到会员信息！");
        }
        order.setPayYear(1);
        // 按年校验处理中（含对公待审），不沿用全局 checkNeedAuditPay，避免 A 年待审挡住 B 年缴费
        memberFeeService.validateBackPayOrder(member, job.getId(), order.getBackPayYear(), order.getFee(), order.getMemberFeeOptionKey());
    }

    private void doMultiPay(MinaPreOrderDto order, TkPayNotify payNotify, XhyGlobalConfig chamberSetting) {
        List<XhyMember> memberList = memberService.getByIds(order.getMultiMemberIds());
        memberList.forEach(e -> {
            addPayment(e.getJobId(), e.getId(), order, chamberSetting, payNotify, null);
        });
    }

    @Override
    protected void valid(MinaPreOrderDto order, ZpLogin login) {
        if (order.getBackPayYear() != null) {
            validBackPay(order, login);
            return;
        }
        boolean memberFeePriceOption = hasMemberFeePriceOption(order);
        //多人缴费
        if (order.getMultiMemberIds() != null) {
            if (memberFeePriceOption) {
                throw new ValidateException("会费套餐不支持批量缴费！");
            }
            validMultiPay(order);
            return;
        }
        if (!memberFeePriceOption && order.getPayYear() == null) {
            order.setPayYear(1);
        }
        //单人缴费
        TKJob job = jobService.findById(order.getOrderSn().intValue());
        if (job == null || Objects.equals(job.getForbidden(), 1)) {
            throw new ValidateException("创建订单失败，请确认职务是否存在！");
        }
        //不再兼容入会申请走缴纳会费的流程
        if (order.getApplyId() != null && order.getApplyId() > 0) {
            throw new ValidateException("请升级小程序版本！");
        }
        XhyMember member = getPayMember(order, login);
        //校验是否有未审核的会费订单
        checkNeedAuditPay(order, login);
        //检验费用
        checkJobFee(order, job, member);
    }

    private XhyMember getPayMember(MinaPreOrderDto order, ZpLogin login) {
        //会费缴纳可以让所有人都能代缴
        if (order.getMemberId() != null && order.getMemberId() > 0) {
            login.setMemberId(order.getMemberId());
        }
        XhyMember member = memberService.getMemberById(login.getMemberId());
        if (member == null) {
            throw new ValidateException("未找到会员信息！");
        }
        return member;
    }

    private void checkJobFee(MinaPreOrderDto order, TKJob job, XhyMember member) {
        if (Constants.isForever(member.getPayedTo())) {
            throw new ValidateException("已终身缴费，无需重复缴纳！");
        }
        //判断是否升职
        boolean isLevelJob = !member.getJobId().equals(job.getId());
        boolean memberFeePriceOption = hasMemberFeePriceOption(order);
        XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(job.getShId());
        boolean customV2MemberFeePricing = !isLevelJob && memberFeeService.hasV2CustomMemberFeePriceConfig(member);
        boolean useV2MemberFeePricing = canUseV2MemberFeePricing(order, job, member, isLevelJob, chamberSetting);
        if (useV2MemberFeePricing || memberFeePriceOption) {
            if (!order.isMemberFeePricingV2Supported()) {
                throw new ValidateException("请升级小程序版本后重新选择会费套餐！");
            }
            if (isLevelJob && !Boolean.TRUE.equals(chamberSetting.getMemberFeeChosen())) {
                throw new ValidateException("当前商会未开启会费职务选择！");
            }
            if (!isLevelJob && member.getCustomFee() != null && member.getCustomFee().intValue() != -1 && !customV2MemberFeePricing) {
                throw new ValidateException("自定义会费会员暂不支持会费套餐！");
            }
            if (!customV2MemberFeePricing && !memberFeeService.hasV2MemberFeePriceConfig(job)) {
                throw new ValidateException("会费套餐已变更，请重新选择！");
            }
            if (!memberFeePriceOption) {
                throw new ValidateException("请选择会费套餐！");
            }
            MemberFeePaymentPlan paymentPlan = memberFeeService.resolveMemberFeePaymentPlan(member, job, chamberSetting, order.getMemberFeeOptionKey(), isLevelJob);
            BigDecimal payableAmount = calculatePayableAmount(member, chamberSetting, paymentPlan.getAmount(), isLevelJob);
            if (order.getFee() == null || order.getFee().compareTo(payableAmount) != 0) {
                throw new ValidateException("会费套餐金额有误，请重新选择！");
            }
            return;
        }
        //升职不打折
        BigDecimal fee = !isLevelJob ? memberService.getMembershipFeeByMemberId(member, job) : job.getMembershipFees();
        if (fee == null || fee.compareTo(BigDecimal.ZERO) == 0) {
            throw new ValidateException("无需缴纳会费！");
        }
        if (Arrays.asList(2, 3, 4).contains(job.getFeeType())) {
            //按届、终身或者多年缴费，校验一次性缴费金额
            if (order.getFee().compareTo(fee) != 0) {
                throw new ValidateException("缴费金额有误！");
            }
        } else if (job.getFeeType() == 1) {
            //按年缴费
            checkFeeByYear(order, job, member, isLevelJob, fee);
        }
    }

    private void validMultiPay(MinaPreOrderDto order) {
        if (order.getMultiMemberIds().isEmpty()) {
            throw new ValidateException("请选择需要缴纳的会员！");
        }
        if (order.getPayYear() == null) {
            order.setPayYear(1);
        }
        if (order.getPayYear() != 1) {
            throw new ValidateException("批量缴费仅支持缴纳1年会费！");
        }
        List<XhyMember> memberList = memberService.getByIds(order.getMultiMemberIds());
        List<Integer> jobIds = memberList.stream().map(XhyMember::getJobId).distinct().collect(Collectors.toList());
        List<TKJob> jobList = jobService.findByIds(jobIds);
        Map<Integer, TKJob> jobMap = jobList.stream().collect(Collectors.toMap(TKJob::getId, e -> e));
        XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(order.getShId());
        BigDecimal totalFee = memberList.stream().map(e -> {
            if (Constants.isForever(e.getPayedTo())) {
                throw new ValidateException("已终身缴费，无需重复缴纳！");
            }
            TKJob job = jobMap.get(e.getJobId());
            BigDecimal fee = memberService.getMembershipPayFeeByMember(e, job, 1, false, chamberSetting);
            if (fee.doubleValue() == 0) {
                throw new ValidateException("列表存在无需缴费的人员！");
            }
            return fee;
        }).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
        order.setFee(totalFee);
    }

    private void checkFeeByYear(MinaPreOrderDto order, TKJob job, XhyMember member, boolean isLevelJob, BigDecimal baseFee) {
        XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(job.getShId());
        BigDecimal needPay = useLegacyMemberFeePrice(order) ? baseFee.multiply(BigDecimal.valueOf(order.getPayYear())) : memberService.getMembershipPayFeeByMember(member, job, order.getPayYear(), isLevelJob, chamberSetting);
        //可动态选择缴费职务,需计算会费结余
        if (Boolean.TRUE.equals(chamberSetting.getMemberFeeChosen()) && isLevelJob) {
            //职务升级不考虑一人一费和折扣，并沿用原有的结余直接相减规则。
            ZpMyJobMemShipList jobMembership = memberService.getJobMembership(member.getId(), member.getShId());
            needPay = jobMembership.getRemainFee() == null ? needPay : needPay.subtract(jobMembership.getRemainFee());
        }
        //无需计算会费结余
        if (order.getFee().compareTo(needPay) != 0) {
            throw new ValidateException("缴费金额有误！");
        }
    }

    private boolean useLegacyMemberFeePrice(MinaPreOrderDto order) {
        return StrUtil.isNotBlank(order.getMinaVersion()) && StrUtil.compareVersion(order.getMinaVersion(), MEMBER_FEE_PRICE_MIN_MINA_VERSION) < 0;
    }

    private boolean hasMemberFeePriceOption(MinaPreOrderDto order) {
        return StrUtil.isNotBlank(order.getMemberFeeOptionKey());
    }

    private boolean canUseV2MemberFeePricing(MinaPreOrderDto order, TKJob job, XhyMember member, boolean isLevelJob, XhyGlobalConfig chamberSetting) {
        boolean hasCustomFee = member.getCustomFee() != null && member.getCustomFee().intValue() != -1;
        boolean customV2MemberFeePricing = !isLevelJob && memberFeeService.hasV2CustomMemberFeePriceConfig(member);
        boolean jobV2MemberFeePricing = memberFeeService.hasV2MemberFeePriceConfig(job);
        return order.isMemberFeePricingV2Supported() && (isLevelJob ? hasMemberFeePriceOption(order) && Boolean.TRUE.equals(chamberSetting.getMemberFeeChosen()) && jobV2MemberFeePricing : (!hasCustomFee || customV2MemberFeePricing) && (customV2MemberFeePricing || jobV2MemberFeePricing));
    }

    private BigDecimal calculatePayableAmount(XhyMember member, XhyGlobalConfig chamberSetting, BigDecimal originalAmount, boolean isLevelJob) {
        if (!isLevelJob || !Boolean.TRUE.equals(chamberSetting.getMemberFeeChosen())) {
            return originalAmount;
        }
        // 职务变更仍按原业务规则抵扣当前职务剩余会费。
        ZpMyJobMemShipList jobMembership = memberService.getJobMembership(member.getId(), member.getShId());
        BigDecimal remainFee = jobMembership == null ? null : jobMembership.getRemainFee();
        if (remainFee == null) {
            return originalAmount;
        }
        return originalAmount.subtract(remainFee).max(BigDecimal.ZERO);
    }

    private void checkNeedAuditPay(MinaPreOrderDto order, ZpLogin login) {
        TkPayNotify exist = payNotifyService.getNeedAuditMemberFeeOrder(order.getShId(), login.getMemberId(), login.getWxOpenId());
        if (exist != null) {
            throw new ValidateException("您有一笔待审核的会费支付订单，暂无法提交订单！");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditOfflinePay(TkPayNotify payNotify, Integer auditStatus) {
        payNotify.setUpdateTime(new Date());
        payNotifyService.updateById(payNotify);
        if (auditStatus != 1) {
            return;
        }
        handlerAfterNotify(payNotify);
    }

    @Override
    public void deleteRecord(TkPayNotify notify) {
        notify.setDeleted(1);
        payNotifyService.updateById(notify);
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public void refund(TkPayNotify notify) {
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
    @TaskExecute(taskType = SystemMessageTypeEnum.MEMBER_FEE_NOTICE)
    public void doAfterOfflinePayRec(TkPayNotify notify) {
        auditOfflinePay(notify, 1);
    }

    @Override
    public void refundRefuse(TkPayNotify notify) {
        notify.setRefundStatus(RefundStatusEnum.REFUND_REJECT.getStatus());
        payNotifyService.updateById(notify);
    }

    /**
     * 会费缴纳
     * @param notify
     * @return
     */
    @Override
    public List<?> getOrderDetail(TkPayNotify notify) {
        return membershipPaymentService.getDetailListByPayId(notify.getId());
    }

    @Override
    public Long getPaySettingSubjectId(Long orderSn) {
        return 0L;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void freePay(MinaPreOrderDto order, ZpLogin login) {
        boolean memberFeePriceOption = hasMemberFeePriceOption(order);
        if (order.getFee() == null || order.getFee().compareTo(BigDecimal.ZERO) != 0) {
            throw new ValidateException("缴费金额不为0，创建订单失败！");
        }
        TKJob job = jobService.findById(order.getOrderSn().intValue());
        if (job == null || Objects.equals(job.getForbidden(), 1)) {
            throw new ValidateException("创建订单失败，请确认职务是否存在！");
        }
        XhyMember member = resolveFreePayMember(order, login, job, memberFeePriceOption);
        XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(job.getShId());
        TkPayNotify payNotify = buildPayNotify(login, order);
        payNotify.setPayStatus(1);
        payNotify.setPayTime(new Date());
        boolean customFeeZero = member.getCustomFee() != null && member.getCustomFee().compareTo(BigDecimal.ZERO) == 0;
        boolean jobFeeZero = job.getMembershipFees() != null && job.getMembershipFees().compareTo(BigDecimal.ZERO) == 0;
        payNotify.setNote(memberFeePriceOption ? "会费套餐实付0元" : (customFeeZero ? "自定义费用为0" : (jobFeeZero ? "职务费用为0" : "会员折扣为0")));
        payNotifyService.updateById(payNotify);
        addPayment(order.getOrderSn().intValue(), payNotify.getMemberId(), order, chamberSetting, payNotify, payNotify.getTotalFee());
        handlerAfterNotify(payNotify);
    }

    private XhyMember resolveFreePayMember(MinaPreOrderDto order, ZpLogin login, TKJob job, boolean memberFeePriceOption) {
        if (order.getBackPayYear() != null) {
            validBackPay(order, login);
            XhyMember member = memberService.getMemberById(login.getMemberId());
            if (member == null) {
                throw new ValidateException("未找到会员信息！");
            }
            return member;
        }
        //会费缴纳可以让所有人都能代缴
        XhyMember member = getPayMember(order, login);
        boolean isLevelJob = !member.getJobId().equals(job.getId());
        XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(job.getShId());
        if (canUseV2MemberFeePricing(order, job, member, isLevelJob, chamberSetting) || memberFeePriceOption) {
            checkNeedAuditPay(order, login);
            checkJobFee(order, job, member);
            return member;
        }
        if (Constants.isForever(member.getPayedTo())) {
            throw new ValidateException("已终身缴费，无需重复缴纳！");
        }
        BigDecimal fee = memberService.getMembershipFeeByMemberId(member, job);
        if (fee == null || fee.compareTo(BigDecimal.ZERO) != 0) {
            throw new ValidateException("缴费金额不为0，创建订单失败！");
        }
        return member;
    }

    @DataSource(DataSourceType.WRITE)
    @TaskExecute(taskType = SystemMessageTypeEnum.MEMBER_FEE_NOTICE)
    @Override
    public void handlerAfterNotify(TkPayNotify payNotify) {
        Integer shId = payNotify.getShId();
        List<XhyMembershipPayment> paymentList = membershipPaymentService.getListByPayId(payNotify.getId());
        validateMemberFeePricePayment(payNotify, paymentList);
        // 缴费统计表增加记录
        statisticsReportService.addStatisticsReportTemporaryByShId(shId, 4);
        XhyUser user = userService.getById(payNotify.getUserId());
        ZpMessageConfig config = messageService.findByType(shId, 3);
        paymentList.forEach(e -> {
            XhyMember member = memberService.getMemberById(e.getMemberId());
            // 往年会费：endTime 在过去自然年，不参与会员证有效期更新（与等级变更补差价 supplementFee 无关）
            boolean pastYearFee = isPastYearMembershipPayment(e);
            if (pastYearFee && isDuplicatePastYearAlreadyEffective(e)) {
                log.warn("往年会费已入账，跳过重复生效 payId={} paymentId={} memberId={}", payNotify.getId(), e.getId(), e.getMemberId());
                return;
            }
            e.setEffective(true);
            membershipPaymentService.update(e);
            TKJob job = jobService.findById(member.getJobId());
            BigDecimal memberShip = memberService.getMembershipFeeByMemberId(member, job);
            // 开始发送通知短信给秘书
            String memberName = member.getMemberType() == 1 ? user.getUsername() : user.getCompanyName();
            try {
                sendMemShipSms(payNotify.getTotalFee(), shId, memberName, member.getJobName(), memberShip, member.getBranchId());
            } catch (Exception ex) {
                log.error(ex.getMessage(), ex);
            }
            userPointAutoGrantService.addMemberFeePoint(e.getShId(), e.getMemberId(), e.getUserId(), e.getId().longValue(), e.getStartTime(), e.getCreateTime());
            //发送支付成功通知
            if (config != null && config.getAutoSend() != null && config.getAutoSend()) {
                try {
                    List<XhyUser> users = memberUserService.getByMemberIdAndUserType(e.getMemberId(), null);
                    if (!users.isEmpty()) {
                        VarReplaceBo replaceBo = VarReplaceBo.builder().content(config.getMsgTemplate()).username(memberName).jobName(member.getJobName()).build();
                        for (XhyUser item : users) {
                            subscribeTemplateService.push(shId, item.getId(), null, SystemMessageTypeEnum.MEMBER_SHIP_SUCCESS, replaceBo, null);
                        }
                    }
                } catch (Exception ex) {
                    log.error("支付成功短信发送失败：{}", ex.getMessage());
                }
            }
            //职务有可能变更，此时的职务需要取订单的orderSn，多人缴费不存在职务变更
            if (StringUtils.isNotBlank(payNotify.getOrderSn())) {
                changeJobIfNecessary(shId, member, payNotify.getOrderSn());
            }
            memberService.updateMemberPayedToAndExpireTime(e.getMemberId(), e.getEndTime(), e.getEffectiveTime());
            memberService.updateMemberBranchId(e.getMemberId(), e.getUrgeBranchId());
            if (!Objects.equals(payNotify.getBranchId(), e.getUrgeBranchId())) {
                payNotify.setBranchId(e.getUrgeBranchId());
                payNotify.setUpdateTime(new Date());
                payNotifyService.updateById(payNotify);
            }
            // 自动更新会员证书有效期（往年会费跳过，避免证书有效期被设为过去时间）
            if (!pastYearFee && member.getMcId() > 0) {
                try {
                    certService.updateExpireTime(member.getMcId(), e.getEndTime());
                } catch (Exception ex) {
                    log.error("会费缴纳，自动更新证书有效期失败", ex);
                }
            }
        });
    }

    private void validateMemberFeePricePayment(TkPayNotify payNotify, List<XhyMembershipPayment> paymentList) {
        boolean hasV2Payment = paymentList.stream().anyMatch(payment -> StrUtil.isNotBlank(payment.getMemberFeeTermType()));
        if (!hasV2Payment) {
            return;
        }
        BigDecimal paymentTotal = paymentList.stream().map(XhyMembershipPayment::getPayment).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (payNotify.getTotalFee() == null || paymentTotal.compareTo(payNotify.getTotalFee()) != 0) {
            throw new ValidateException("订单金额与会费套餐快照不一致，无法确认到账！");
        }
    }

    /**
     * 缴费结束日早于今年，视为往年会费（正常缴费，非等级变更补差价）。
     */
    private boolean isPastYearMembershipPayment(XhyMembershipPayment payment) {
        if (payment == null || payment.getEndTime() == null) {
            return false;
        }
        return DateUtil.year(payment.getEndTime()) < DateUtil.thisYear();
    }

    /**
     * 同年已有已生效缴费时，后到账的往年会费单不再生效、不加积分。
     */
    private boolean isDuplicatePastYearAlreadyEffective(XhyMembershipPayment payment) {
        if (payment == null || payment.getEndTime() == null) {
            return false;
        }
        String year = String.valueOf(DateUtil.year(payment.getEndTime()));
        return Boolean.TRUE.equals(membershipPaymentService.existsPaymentCoveringYear(payment.getShId(), payment.getMemberId(), year, true));
    }

    private Integer resolveTargetBranchId(Integer urgeBranchId, Integer memberBranchId) {
        if (urgeBranchId != null && urgeBranchId >= 0) {
            return urgeBranchId;
        }
        return memberBranchId;
    }

    private void changeJobIfNecessary(Integer shId, XhyMember member, String jobId) {
        XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(shId);
        if (chamberSetting.getMemberFeeChosen()) {
            TKJob job = jobService.findById(Integer.parseInt(jobId));
            if (!job.getBranchId().equals(member.getBranchId()) && chamberSetting.getIndependentBranch()) {
                throw new ValidateException("无法选择与当前会员所属机构不一致的职务！");
            }
            //会员职务没变化，直接返回
            Integer oldJob = member.getJobId();
            if (oldJob.equals(job.getId())) {
                return;
            }
            //处理会员职务变更逻辑
            memberService.setMemberSort(member, Collections.singletonList(job.getId()), oldJob);
            // Console 列表和详情读取会员表单答案，主表职务变更后需要同步静态字段。
            formService.upsertSingleFieldAnswer(shId, StaticFieldPool.JOB_ID, SubjectEnum.MEMBER_FIELD_FORM, member.getId(), new FormAnswerItem(job.getJobName(), job.getId().toString()));
        }
    }

    private void sendMemShipSms(BigDecimal totalFee, Integer shId, String username, String jobName, BigDecimal memberShip, Integer branchId) {
        List<XhyAdmin> adminUsers = adminService.getAdminMobile(shId, 2, branchId);
        VarReplaceBo varReplaceBo = VarReplaceBo.builder().username(username).jobName(jobName).realPay(totalFee.toString()).needPay(memberShip.toString()).build();
        if (!adminUsers.isEmpty()) {
            for (XhyAdmin admin : adminUsers) {
                subscribeTemplateService.push(shId, admin.getUserId(), null, SystemMessageTypeEnum.MEMBER_SHIP_PAYED, varReplaceBo, null);
            }
        }
    }
}
