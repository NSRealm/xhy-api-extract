package com.shy.db.pay.handler;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.enums.*;
import com.shy.common.event.ActivityUserScanCodeEvent;
import com.shy.common.event.SignUpAgentSmsEvent;
import com.shy.common.event.SignUpOfflinePayConfirmedEvent;
import com.shy.common.event.SignUpQrCodeEvent;
import com.shy.common.event.TrainingStudentChangedEvent;
import com.shy.common.exception.BizException;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.RedisUtil;
import com.shy.db.dto.MinaPreOrderDto;
import com.shy.db.entity.*;
import com.shy.db.enums.OrderTypeEnum;
import com.shy.db.enums.PayTypeEnum;
import com.shy.db.enums.RefundStatusEnum;
import com.shy.db.enums.RegistrationStatusEnum;
import com.shy.db.enums.SignUpTypeEnum;
import com.shy.db.notice.VarReplaceBo;
import com.shy.db.pay.annotation.PayHandler;
import com.shy.db.service.*;
import com.shy.db.spi.activity.ActivityPayInfo;
import com.shy.db.spi.activity.ActivityResourceReadSpi;
import com.shy.db.util.RegPayTimeUtils;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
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
@PayHandler(type = OrderTypeEnum.SIGN_FEE)
public class SignUpPayHandler extends AbstractPayHandler {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SignUpPayHandler.class);
    @Autowired
    private SubscribeTemplateService subscribeTemplateService;
    @Autowired
    private SignUpRequestService signUpRequestService;
    @Autowired
    private SignUpUserService signUpUserService;
    // 人数上限校验用叶子服务（培训要按「有效报名」口径统计，见 getEffectiveRegisterAlreadyNum）
    @Autowired
    private SignUpUserBasicService signUpUserBasicService;
    @Autowired
    private SignUpInfoService signUpInfoService;
    // ObjectProvider 注入：缺失 activity 域实现时 getActivityPayInfo 返回 null，由既有 AssertUtils 校验兜底
    @Autowired
    private ObjectProvider<ActivityResourceReadSpi> activityResourceReadSpiProvider;
    @Resource
    private UserAttendWriteService userAttendWriteService;
    @Autowired
    private ApplicationContext applicationContext;
    @Autowired
    private UserService userService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private VoucherService voucherService;

    @Override
    protected void valid(MinaPreOrderDto order, ZpLogin login) {
        if (login.getUserId() == 0) {
            throw new ValidateException("请先登录后再参与活动！");
        }
        if (order.getCodeNum() > 0 && CollUtil.isEmpty(order.getMultiFees())) {
            throw new ValidateException("请选择购买的费用项！");
        }
        //小程序3.1.8以后必须传requestId，此处不再兼容
        if (order.getRequestId() == null) {
            throw new BizException("请升级小程序版本！");
        }
        XhySignUpRequest signUpRequest = signUpRequestService.getRequestById(order.getRequestId());
        AssertUtils.error(signUpRequest == null || Boolean.TRUE.equals(signUpRequest.getDeleted()), "未找到报名记录！");
        assertRequestOwnership(order, login, signUpRequest);
        // 取消审核中或已取消的报名不能再支付：旧支付单可能已被逻辑删除，继续下单会把报名重新激活。
        AssertUtils.error(signUpRequest.getCancelStatus() != null && signUpRequest.getCancelStatus() >= 0, "报名已取消或取消审核中，无法支付！");
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(signUpRequest.getSuId());
        AssertUtils.error(signUpInfo == null, "未找到报名配置！");
        order.setSignType(signUpInfo.getType());
        if (signUpInfo.getPayAfterAudit()) {
            if (signUpRequest.getAuditStatus() != SignUpAuditStatusEnum.APPROVE.getType()) {
                throw new ValidateException("报名审核未通过，无法支付！");
            }
        }
        // 报名缴费时段：微信 / 对公 / 现场支付共用本方法，时段外统一拒绝；
        // 放在审核校验之后，让"审核未通过"这类更具体的原因优先提示；
        // 培训、考试、展会等未配置该时段的行自动放行。
        // 只豁免报名单上已经落下的现场扫码来源。补缴请求不会再带 isLive，
        // 线上单也不能在支付时临时改成现场来绕过每天时段。
        if (!Boolean.TRUE.equals(signUpRequest.getIsLive())) {
            RegPayTimeUtils.assertCanPay(signUpInfo);
        }
        order.setFee(signUpUserService.getSignUpFee(order.getRequestId()));
        validSignUser(signUpRequest, signUpInfo);
        if (order.getFee().doubleValue() == 0) {
            throw new ValidateException("费用不能为0！");
        }
    }

    private void validSignUser(XhySignUpRequest signUpRequest, XhySignUpInfo signUpInfo) {
        List<XhySignUpUser> signUpUserList = signUpUserService.getListByRequestId(signUpRequest.getId());
        //检验人数限制，后台代报名的不校验人数
        if (signUpInfo.getRegistrationLimit() != null && signUpRequest.getMemberId() != -1) {
            // 已报名人数：培训扣掉「报名人都已过期」的历史报名占位，口径与提交报名（validRegistration）保持一致，
            // 否则培训过期后重新报名会出现「提交成功、支付被判人数已满」；此处统计已包含本次报名的人数
            int registrationAlready = signUpUserBasicService.getEffectiveRegisterAlreadyNum(signUpInfo.getShId(), signUpInfo.getId(), signUpInfo.getType());
            // 判断人数是否超出
            if (registrationAlready > signUpInfo.getRegistrationLimit()) {
                throw new ValidateException("现有报名人数已满");
            }
        }
        for (XhySignUpUser signUpUser : signUpUserList) {
            if (signUpUser.getRegistrationStatus() == 1 && !signUpUser.expired()) {
                XhyUser user = userService.getById(signUpUser.getUserId());
                throw new ValidateException("提交失败，" + user.getUsername() + "已报名，请勿重复操作！");
            }
            XhySignUpUser exist = signUpUserService.getUserLastSignUp(signUpUser.getShId(), signUpUser.getSuId(), signUpUser.getUserId());
            if (exist != null && !exist.getId().equals(signUpUser.getId())) {
                XhyUser user = userService.getById(exist.getUserId());
                if (exist.getRegistrationStatus() == 1 && !exist.expired()) {
                    throw new ValidateException("提交失败，" + user.getUsername() + "已报名，请勿重复操作！");
                }
                if (exist.getRegistrationStatus() == 3) {
                    throw new ValidateException("提交失败，" + user.getUsername() + "已提交报名信息等待支付中，请勿重复提交！");
                }
                if (exist.getRegistrationStatus() == -1) {
                    throw new ValidateException("提交失败，" + user.getUsername() + "已报名，请耐心等待秘书处审核！");
                }
                // 对公待复核(4)尚未落成已报名，同样不能重复提交，否则会出现两条并行报名单
                if (exist.getRegistrationStatus() == RegistrationStatusEnum.WAIT_PAY_AUDIT.getStatus()) {
                    throw new ValidateException("提交失败，" + user.getUsername() + "已提交报名并上传转账凭证，请等待财务确认到账！");
                }
            }
//                if (exist.getRegistrationStatus() == -2) {
//                    throw new ValidateException("提交失败，" + user.getUsername() + "的报名审核未通过，请勿重复报名，详情可咨询秘书处！");
//                }
        }
    }

    @Override
    public TkPayNotify doSelf(MinaPreOrderDto order, ZpLogin login) {
        XhySignUpRequest request = signUpRequestService.getRequestById(order.getRequestId());
        AssertUtils.error(request == null, "未找到报名记录！");
        assertRequestOwnership(order, login, request);
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(request.getSuId());
        TkPayNotify notify;
        if (request.getPyId() != null && request.getPyId() > 0) {
            notify = payNotifyService.getById(request.getPyId());
            order.setFee(notify.getTotalFee());
        } else {
            order.setOrderType(SignUpTypeEnum.getByType(signUpInfo.getType()).getOrderType());
            notify = buildPayNotify(login, order);
            request.setPyId(notify.getId());
            signUpRequestService.updateRequest(request);
        }
        resetRejectedOfflinePayForWxPay(order, request, notify);
        setPayTimer(request, order);
        //统计orderFee
        List<XhySignRequestFee> requestFees = signUpRequestService.getRequestFeeByRequestId(request.getId());
        notify.setOrderFee(requestFees.stream().map(XhySignRequestFee::getTotalFee).reduce(BigDecimal.ZERO, BigDecimal::add));
        //保存所属
        if (signUpInfo.getType().equals(SignUpTypeEnum.ACTIVITY.getType())) {
            // 活动信息经 activity 域 SPI 读取，避免 signup 反向依赖 activity 域服务；缺失实现时返回 null 由下方校验兜底
            ActivityResourceReadSpi activityResourceReadSpi = activityResourceReadSpiProvider.getIfAvailable();
            ActivityPayInfo activity = activityResourceReadSpi != null ? activityResourceReadSpi.getActivityPayInfo(notify.getShId(), signUpInfo.getSubjectId().intValue()) : null;
            AssertUtils.error(activity == null, "未找到活动信息！");
            if (!Objects.equals(activity.getBranchId(), notify.getBranchId())) {
                notify.setBranchId(activity.getBranchId());
            }
            //bug 7279 活动结束后，待支付订单应该不能在继续支付了
            if (activity.getActivityEndTime() != null && activity.getActivityEndTime().before(new Date())) {
                throw new BizException("无法支付，活动已结束！");
            }
        }
        //如果是线下支付方式需要特殊处理报名人员状态
        if (order.isLivePay() || order.getOffline()) {
            RegistrationStatusEnum registrationStatusEnum;
            //如果是现场支付，修改报名人员的状态为已报名（现场支付）
            if (order.isLivePay()) {
                registrationStatusEnum = request.getAuditStatus() == 1 ? RegistrationStatusEnum.SUCCESS_LIVE_PAY : RegistrationStatusEnum.WAIT_AUDIT_LIVE_PAY;
            } else {
                // 对公转账统一置「对公待复核」：后置缴费(payAfterAudit)在 valid 里已强制报名审核通过，
                // 再置待审核(-1)会让参会者列表显示成「待审核」，与前置缴费的「待对公审核」不一致（bug 8250）
                registrationStatusEnum = RegistrationStatusEnum.WAIT_PAY_AUDIT;
            }
            signUpUserService.updateRegisterStatusByRequestId(request.getId(), registrationStatusEnum.getStatus());
            if (registrationStatusEnum == RegistrationStatusEnum.SUCCESS_LIVE_PAY) {
                publishTrainingStudentEvent(signUpInfo, signUpUserService.getListByRequestId(request.getId()));
            }
        }
        //代金券记录埋点 存在代金券则更新订单号
        try {
            voucherService.updateNotifyIdByRequestId(request.getId(), notify.getId());
        } catch (Exception e) {
            log.error("代金券记录埋点失败！", e);
        }
        return notify;
    }

    /**
     * 报名支付必须同时绑定协会与参与身份：MMS 已在入口用 Principal 限定仅发起人支付，这里再次以数据库中的报名请求为准，
     * 防止历史 orderType 别名或其它支付入口绕过控制器校验；除报名提交人外，允许本单未删除的被报名人本人支付
     * （如小程序被代报名人在入场码页将现场支付转为微信支付）。
     */
    private void assertRequestOwnership(MinaPreOrderDto order, ZpLogin login, XhySignUpRequest request) {
        AssertUtils.error(!Objects.equals(request.getShId(), order.getShId()), "报名记录与支付协会不匹配！");
        Long loginUserId = login.getUserId();
        if (loginUserId != null && Objects.equals(request.getUserId(), loginUserId)) {
            return;
        }
        List<XhySignUpUser> signUpUsers = signUpUserService.getListByRequestId(request.getId());
        boolean isParticipant = loginUserId != null && CollUtil.isNotEmpty(signUpUsers) && signUpUsers.stream().filter(user -> user != null && !Objects.equals(user.getDeleted(), 1)).anyMatch(user -> Objects.equals(user.getUserId(), loginUserId));
        AssertUtils.error(!isParticipant, "只能支付本人提交或本人参与的报名！");
    }

    private void resetRejectedOfflinePayForWxPay(MinaPreOrderDto order, XhySignUpRequest request, TkPayNotify notify) {
        if (order.isLivePay() || Boolean.TRUE.equals(order.getOffline()) || notify == null) {
            return;
        }
        if (!Objects.equals(notify.getPayStatus(), -4)) {
            return;
        }
        notify.setPayStatus(-2);
        notify.setPayTicket(null);
        notify.setPayTime(null);
        notify.setTips(null);
        notify.setNote(null);
        signUpUserService.updateRegisterStatusByRequestId(request.getId(), RegistrationStatusEnum.AFTER_TO_PAY.getStatus());
    }

    private void setPayTimer(XhySignUpRequest request, MinaPreOrderDto order) {
        String key = Constants.SIGN_REQUEST + request.getId();
        if (order.isLivePay() || order.getOffline()) {
            redisUtil.del(key);
        } else {
            long expire = redisUtil.getExpire(key);
            if (expire > 0) {
                return;
            }
            int time = Constants.isProd() ? 24 * 60 * 60 : 60;
            redisUtil.set(key, 1, time);
        }
    }

    @DataSource(DataSourceType.WRITE)
    @Override
    public void handlerAfterNotify(TkPayNotify payNotify) {
        XhySignUpRequest request = signUpRequestService.getRequestByPyId(payNotify.getId());
        //处理正常报名逻辑
        // 是否是企业码报名 codeId为 0 是正常报名 分销码也需要 走这条分支
        boolean isCompanyCode = signUpRequestService.checkIsCompanyCode(request.getCodeId());
        if (request.getCodeId() == 0 || !isCompanyCode) {
            doNotify(payNotify, request);
        } else if (request.getAuditStatus() == SignUpAuditStatusEnum.APPROVE.getType()) {
            //如果报名审核已通过，而且是企业码报名，则生成企业码
            applicationContext.publishEvent(new SignUpQrCodeEvent(request.getCodeId(), Long.parseLong(payNotify.getOrderSn()), SignUpTypeEnum.getByOrderType(payNotify.getOrderType()).getType()));
        }
        //如果报名审核已通过，触发自动开票
        if (request.getAuditStatus() == SignUpAuditStatusEnum.APPROVE.getType()) {
            payNotifyService.autoInvoice(payNotify);
        }
        request.setAuditTime(new Date());
        signUpRequestService.updateRequest(request);
        redisUtil.del(Constants.SIGN_REQUEST + request.getId());
        // 支付到账后只给「多人报名单」整单补签（含提交人本人）：本人报名单的本人由详情页 /sign 自己签，
        // 这里不签（签了会和详情页的自动签到重复）。多人的提交人回详情页会按返回值跳过本人自动签到。
        // 对公在 doAfterOfflinePayRec 里发，现场支付走 confirmLivePay 逐人签，这里排除，避免两处各签一次。
        // 审核还没通过时报名状态不是已报名，等审核通过那条链路再签。
        if (Boolean.TRUE.equals(request.getIsLive()) && Objects.equals(request.getAuditStatus(), SignUpAuditStatusEnum.APPROVE.getType()) && !Objects.equals(payNotify.getPayType(), PayTypeEnum.OFFLINE_PAY.getPayType()) && !Objects.equals(payNotify.getPayType(), PayTypeEnum.LIVE_PAY.getPayType())) {
            applicationContext.publishEvent(new SignUpOfflinePayConfirmedEvent(payNotify.getShId(), request.getId(), payNotify.getId(), request.getUserId(), SignUpOfflinePayConfirmedEvent.SCENE_PAY));
        }
    }

    public void doNotify(TkPayNotify payNotify, XhySignUpRequest request) {
        //筛选出报名人员
        List<XhySignUpUser> userList = signUpUserService.getListByRequestId(request.getId());
        if (userList.isEmpty()) {
            log.error("=============requestId未找到报名人员信息：{}", request.getId());
            return;
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(request.getSuId());
        //算出人均费用----
        for (XhySignUpUser signUpUser : userList) {
            signUpUser.setUpdateTime(new Date());
            Integer orderType = payNotify.getOrderType();
            //当前仅活动使用到这个字段 --2.8.3添加
            if (signUpInfo.getType() == 1) {
                signUpUser.setActivityId(signUpInfo.getSubjectId().intValue());
            }
            //如果报名无需审核，用户直接报名成功
            if (request.getAuditStatus() == SignUpAuditStatusEnum.APPROVE.getType()) {
                signUpUser.setRegistrationStatus(1);
                signUpUser.setExpireTime(signUpInfo.getValidDays() == -1 ? null : DateUtil.offsetDay(new Date(), signUpInfo.getValidDays()));
                //异步生成签到码
                applicationContext.publishEvent(new ActivityUserScanCodeEvent(signUpUser.getId()));
                if (!signUpUser.getUserId().equals(payNotify.getUserId())) {
                    applicationContext.publishEvent(new SignUpAgentSmsEvent(signUpUser.getId(), SystemMessageTypeEnum.getOtherRegisterMsgByOrderType(orderType)));
                }
            } else {
                signUpUser.setRegistrationStatus(-1);
            }
            if (signUpUser.getCheckStatus() != null && signUpUser.getCheckStatus() == 1) {
                signUpUserService.addCheckRecord(signUpUser, 1);
            }
        }
        signUpUserService.batchUpdate(userList);
        if (request.getAuditStatus() == SignUpAuditStatusEnum.APPROVE.getType()) {
            publishTrainingStudentEvent(signUpInfo, userList);
            List<Long> signUpUserIds = userList.stream().map(XhySignUpUser::getId).collect(Collectors.toList());
            userAttendWriteService.syncRegistrationAttendsByIds(signUpUserIds);
            userList.forEach(e -> signUpUserService.addToCertAward(signUpInfo, e));
        }
    }

    /**
     * 支付路径确认报名成功后只发布事件，由培训域在提交后幂等维护学员表。
     */
    private void publishTrainingStudentEvent(XhySignUpInfo signUpInfo, List<XhySignUpUser> signUpUsers) {
        if (signUpInfo == null || CollUtil.isEmpty(signUpUsers) || (!Objects.equals(signUpInfo.getType(), SignUpTypeEnum.TRAINING.getType()) && !Objects.equals(signUpInfo.getType(), SignUpTypeEnum.EXAM.getType()))) {
            return;
        }
        List<Long> userIds = signUpUsers.stream().map(XhySignUpUser::getUserId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (!userIds.isEmpty()) {
            applicationContext.publishEvent(TrainingStudentChangedEvent.registrationSucceeded(signUpInfo.getShId(), userIds, signUpInfo.getType()));
        }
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
        XhySignUpRequest signUpRequest = signUpRequestService.getRequestByPyId(notify.getId());
        if (signUpRequest != null) {
            //取消报名成功的人员
            signUpUserService.signUpCancel(signUpRequest, null);
        }
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    @Transactional(rollbackFor = Exception.class)
    public void refund(TkPayNotify payNotify) {
        XhySignUpRequest signUpRequest = signUpRequestService.getRequestByPyId(payNotify.getId());
        signUpUserService.signUpCancel(signUpRequest, null);
    }

    @Override
    public void partRefund(XhyPayLog payLog) {
        List<Long> signUpUserIds = Arrays.stream(payLog.getPartSubjectIds().split(",")).map(Long::parseLong).collect(Collectors.toList());
        //更新signUpRequest信息
        XhySignUpRequest signUpRequest = signUpRequestService.getRequestByPyId(payLog.getPayNotifyId());
        List<XhySignUpUser> signUpUserList = signUpUserService.getByIds(signUpUserIds);
        // 返回值只表示报名单是否还有人（决定 cancel_status）；退到最后一人时它必然为 false，
        // 但本次退款仍只是这一批人的金额，对应流水是 payLog 自己，不能当全额退款再补一条流水
        boolean isPart = signUpUserService.signUpCancel(signUpUserList, signUpRequest, true);
        //更新payNotify信息
        TkPayNotify payNotify = payNotifyService.getById(payLog.getPayNotifyId());
        payNotify.setRefundFee(payNotify.getRefundFee().add(payLog.getTotalFee()));
        updateRefundStatus(payNotify, payNotifyService, isPart, payLog);
        //删除锁
        for (Long signUpUserId : signUpUserIds) {
            if (redisUtil.hasKey(Constants.REFUND_KEY + signUpUserId)) {
                redisUtil.del(Constants.REFUND_KEY + signUpUserId);
            }
        }
    }

    @Override
    public boolean supportRefund() {
        return true;
    }

    @Override
    public boolean supportPartRefund() {
        return true;
    }

    @Override
    public void doAfterOfflinePayRec(TkPayNotify notify) {
        XhySignUpRequest signUpRequest = signUpRequestService.getRequestByPyId(notify.getId());
        if (signUpRequest.getAuditStatus() == SignUpAuditStatusEnum.AUDITING.getType()) {
            // 现场单按现场审核规则（liveAudit）。传 false 会套用线上免审，把「现场要审」直接改成通过并触发整单签到
            Boolean needAudit = signUpInfoService.getNeedAudit(signUpRequest.getSuId(), notify.getUserId(), Boolean.TRUE.equals(signUpRequest.getIsLive()));
            signUpRequest.setAuditStatus(needAudit ? SignUpAuditStatusEnum.AUDITING.getType() : SignUpAuditStatusEnum.APPROVE.getType());
        }
        // 查询码的类型 企业码 分销码
        boolean isCompanyCode = signUpRequestService.checkIsCompanyCode(signUpRequest.getCodeId());
        // 企业码的处理
        if (signUpRequest.getCodeId() > 0 && isCompanyCode) {
            //报名是否无需审核
            if (signUpRequest.getAuditStatus() == SignUpAuditStatusEnum.APPROVE.getType()) {
                applicationContext.publishEvent(new SignUpQrCodeEvent(signUpRequest.getCodeId(), Long.parseLong(notify.getOrderSn()), SignUpTypeEnum.getByOrderType(notify.getOrderType()).getType()));
            }
        } else {
            doNotify(notify, signUpRequest);
        }
        if (signUpRequest.getAuditStatus() == SignUpAuditStatusEnum.APPROVE.getType()) {
            SystemMessageTypeEnum messageTypeEnum = OrderTypeEnum.getSignAuditMsgByOrderType(notify.getOrderType());
            XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(signUpRequest.getSuId());
            VarReplaceBo replaceBo = VarReplaceBo.builder().activityName(signUpInfo.getTitle()).auditResult("已通过").build();
            //发送审核结果通知
            subscribeTemplateService.push(signUpRequest.getShId(), notify.getUserId(), Long.parseLong(notify.getOrderSn()), messageTypeEnum, replaceBo, null);
            payNotifyService.autoInvoice(notify);
        }
        signUpRequest.setAuditTime(new Date());
        signUpRequestService.updateRequest(signUpRequest);
        redisUtil.del(Constants.SIGN_REQUEST + signUpRequest.getId());
        // 对公转账确认到账：事务提交后通知活动域，只有「扫现场签到码提交」的报名单才自动签到。
        // 现场支付(pay_type=7)走自己的 confirmLivePay 链路，这里不处理，避免两处各自签一次；
        // 先在这里按 is_live 拦一道：培训/考试/展会的对公单量很大，不必要每次都触发一次异步监听。
        // 对公确认到账：不区分本人报名/多人报名，整单签（含提交人本人）。
        // 财务确认多在几小时后，扫码人往往已离场，整单签掉才不漏签。
        if (Objects.equals(notify.getPayType(), PayTypeEnum.OFFLINE_PAY.getPayType()) && Boolean.TRUE.equals(signUpRequest.getIsLive())) {
            // 审核人取支付单上的 auditUserId（doOfflinePayAudit 刚写入的财务审核人），不是报名单的报名审核人
            applicationContext.publishEvent(new SignUpOfflinePayConfirmedEvent(notify.getShId(), signUpRequest.getId(), notify.getId(), notify.getAuditUserId(), SignUpOfflinePayConfirmedEvent.SCENE_OFFLINE));
        }
    }

    @Override
    public void refundRefuse(TkPayNotify notify) {
        TkPayNotify dbNotify = payNotifyService.getById(notify.getId());
        AssertUtils.error(dbNotify.getRefundStatus() == 3, "订单已退款，请刷新页面后在操作！");
        notify.setRefundStatus(RefundStatusEnum.REFUND_REJECT.getStatus());
        payNotifyService.updateById(notify);
        signUpUserService.signUpRecover(notify.getId());
    }

    /**
     * 活动报名 培训费用
     * @param notify
     * @return
     */
    @Override
    public List<?> getOrderDetail(TkPayNotify notify) {
        XhySignUpRequest request = signUpRequestService.getRequestByPyId(notify.getId());
        AssertUtils.error(request == null, "未找到报名信息！");
        return signUpUserService.getOrderDetail(request.getId(), notify.getShId());
    }

    @Override
    public Long getPaySettingSubjectId(Long orderSn) {
        return orderSn;
    }

    @Override
    public void freePay(MinaPreOrderDto preOrderDto, ZpLogin login) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void curCanInvoice(TkPayNotify notify) {
        XhySignUpRequest request = signUpRequestService.getRequestByPyId(notify.getId());
        AssertUtils.error(request == null, "未找到报名信息！");
        AssertUtils.error(request.getAuditStatus() != 1, "当前订单报名审核未通过，请报名审核后开票！");
    }
}
