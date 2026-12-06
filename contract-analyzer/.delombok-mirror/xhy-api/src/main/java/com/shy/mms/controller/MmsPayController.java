package com.shy.mms.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.auth.AuthContext;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.exception.NeedLoginException;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.MinaPreOrderDto;
import com.shy.db.entity.*;
import com.shy.db.enums.InvoiceStatusEnum;
import com.shy.db.enums.OrderTypeEnum;
import com.shy.db.pay.context.PayHandlerContext;
import com.shy.db.pay.handler.AbstractPayHandler;
import com.shy.db.service.*;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author lxl
 * @Description mms端api
 * @createTime 2023年03月24日 10:40:00
 */
@RestController
@RequestMapping("/mms/pay")
public class MmsPayController {

    @Resource
    private PayMchService payMchService;
    @Autowired
    private PayInvoiceSettingService payInvoiceSettingService;
    @Autowired
    private PayHandlerContext payHandlerContext;
    @Autowired
    private PayNotifyService payNotifyService;
    @Autowired
    private LoginService loginService;
    @Autowired
    private UserService userService;
    @Autowired
    private UserApplyService userApplyService;
    @Autowired
    private CompanyBusinessQueryService companyBusinessQueryService;
    @Autowired
    private MembershipPaymentService membershipPaymentService;
    @Autowired
    private SignUpRequestService signUpRequestService;
    @Autowired
    private InvoiceService invoiceService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private MemberEligibilityService memberEligibilityService;

    @GetMapping("companyBusiness")
    @Operation(summary = "获取单位的工商信息")
    @Idempotent(uniqSufIdx = {0})
    public Object companyBusiness(@RequestParam String companyName) {
        List<XhyCompanyBusiness> companyBusiness = companyBusinessQueryService.getCompanyBusiness(companyName);
        return ResponseUtil.ok(companyBusiness);
    }

    @PostMapping("/uploadPayTicket")
    public Object uploadPayTicket(@RequestParam Integer notifyId, @RequestParam String payTicket,
                                  @LoginInfo XhyPrincipal principal) {
        requireEditablePayTicket(notifyId, principal);
        payNotifyService.uploadPayTicket(notifyId, payTicket);
        return ResponseUtil.ok();
    }

    @GetMapping("queryByOutTradeNo")
    @Operation(summary="根据outTradeNo查询支付信息")
    public Object queryByOutTradeNo(@RequestParam String outTradeNo) {
        TkPayNotify payNotify = payNotifyService.getByTradeNo(outTradeNo);
        if (payNotify == null) {
            return ResponseUtil.fail(-1, "订单已过期！");
        }
        return ResponseUtil.ok(payNotify.getPayStatus());
    }

    @GetMapping("getWechatPayEnable")
    @Operation(summary="获取当前协会是否开通了微信支付")
    public Object getWechatPayEnable(@RequestParam Integer shId) {
        TkPayMch payMch = payMchService.getByShId(shId, 1);
        if (payMch == null) {
            // 默认账户为空 查询分账收款账户是否存在
            payMch = payMchService.getByShId(shId, 3);
        }
        return ResponseUtil.ok(payMch != null);
    }

    @GetMapping("getCorporateAccount")
    public Object getCorporateAccount(@RequestParam(defaultValue = "0") Integer offlineAccountId,
                                      @LoginInfo XhyPrincipal principal) {
        List<ZpCorporateAccount> corporateAccount = payMchService.getCorporateAccountById(requirePrincipalShId(principal), offlineAccountId);
        return ResponseUtil.ok(corporateAccount);
    }

    @GetMapping("/orderList")
    public Object orderList(@RequestParam(defaultValue = "0") Long memberId, @RequestParam Integer page, Integer size,
                            @LoginInfo XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        Long userId = requirePrincipalUserId(principal);
        requireMemberVisible(shId, memberId, principal);
        Map<String, Object> map = payNotifyService.getPayOrderList(shId, userId, memberId, page, size);
        return ResponseUtil.ok(map);
    }

    @GetMapping("orderDetail")
    @Operation(summary = "获取订单详情列表")
    public Object orderDetail(@RequestParam Integer notifyId, @LoginInfo XhyPrincipal principal) {
        requireVisiblePayNotify(notifyId, principal);
        return ResponseUtil.ok(payNotifyService.getOrderDetail(principal.getShId(), notifyId));
    }

    @PostMapping("updateTicket")
    public Object updateTicket(@RequestParam Integer notifyId, @RequestParam String payTicket,
                               @LoginInfo XhyPrincipal principal) {
        requireEditablePayTicket(notifyId, principal);
        payNotifyService.updatePayTicket(notifyId, null, payTicket);
        return ResponseUtil.ok();
    }

    @PostMapping("getApplyInfo")
    public Object getApplyInfo(@RequestParam List<Long> applyIds, @RequestParam Integer shId) {
        BigDecimal fee = userApplyService.getApplyInfoByIds(shId, applyIds);
        return ResponseUtil.ok(fee);
    }

    @PostMapping("offlinePay")
    @Idempotent
    public Object offlinePay(@Validated @RequestBody MinaPreOrderDto order, @LoginInfo XhyPrincipal principal) {
        order.setMemberFeePricingV2Supported(true);
        boolean signUpOrder = applySignUpOrderPrincipal(order, principal);
        ZpLogin login = new ZpLogin();
        login.setUserId(order.getUserId());
        login.setMemberId(normalizeMemberId(order.getMemberId()));
        if (signUpOrder) {
            login.setShId(order.getShId());
        }
        AbstractPayHandler payHandler = payHandlerContext.getPayHandler(order.getOrderType());
        if (payHandler == null) {
            return ResponseUtil.badArgument();
        }

        payHandler.offlinePay(order, login, true);
        return ResponseUtil.ok();
    }

    @PostMapping("freePay")
    @Idempotent
    public Object freePay(@Validated @RequestBody MinaPreOrderDto preOrderDto, @LoginInfo XhyPrincipal principal) {
        preOrderDto.setMemberFeePricingV2Supported(true);
        boolean signUpOrder = applySignUpOrderPrincipal(preOrderDto, principal);
        if (!signUpOrder) {
            preOrderDto.setShId(requirePrincipalShId(principal));
            if (principal.getUserId() != null && principal.getUserId() > 0) {
                preOrderDto.setUserId(principal.getUserId());
            }
            preOrderDto.setMemberId(normalizeMemberId(preOrderDto.getMemberId()));
        }
        ZpLogin login = new ZpLogin();
        login.setShId(preOrderDto.getShId());
        login.setUserId(preOrderDto.getUserId());
        login.setMemberId(normalizeMemberId(preOrderDto.getMemberId()));
        AbstractPayHandler payHandler = payHandlerContext.getPayHandler(preOrderDto.getOrderType());
        if (payHandler == null) {
            return ResponseUtil.badArgument();
        }
        payHandler.freePay(preOrderDto, login);
        return ResponseUtil.ok();
    }

    @PostMapping("wxPrePay")
    @Operation(summary="微信支付")
    @Idempotent
    // 不持事务：写库段由 AbstractPayHandler.preOrder 内部事务包住，微信(Native)下单在其提交后执行
    public Object wxPrePay(@Validated @RequestBody MinaPreOrderDto preOrderDto, @LoginInfo XhyPrincipal principal) {
        preOrderDto.setMemberFeePricingV2Supported(true);
        boolean signUpOrder = applySignUpOrderPrincipal(preOrderDto, principal);
        Integer orderType = preOrderDto.getOrderType();
        Integer shId = preOrderDto.getShId();
        Long userId = preOrderDto.getUserId();

        if (userId == null || userId <= 0) {
            throw new NeedLoginException();
        }

        ZpLogin login = loginService.getByUserId(userId);

        if (login == null) {
            //处理从没登录过小程序的会员
            login = new ZpLogin();
            login.setUserId(userId);
            login.setShId(shId);
            XhyUser user = userService.getById(userId);
            if (user == null) {
                throw new NeedLoginException();
            }
        }
        if (signUpOrder) {
            login.setShId(preOrderDto.getShId());
            login.setMemberId(normalizeMemberId(preOrderDto.getMemberId()));
        } else if (preOrderDto.getMemberId() != null && preOrderDto.getMemberId() > 0) {
            login.setMemberId(preOrderDto.getMemberId());
        } else if (login.getMemberId() == null) {
            login.setMemberId(0L);
        }

        AbstractPayHandler payHandler = payHandlerContext.getPayHandler(orderType);
        if (payHandler == null) {
            return ResponseUtil.badArgument();
        }
        preOrderDto.setOpenId(login.getWxOpenId());

        return payHandler.preOrder(preOrderDto, login, true);
    }

    @GetMapping("invoiceInfo")
    @Operation(summary = "查询支付单发票信息")
    public Object invoiceInfo(@RequestParam Integer pyId, @LoginInfo XhyPrincipal principal) {
        // 只读查询不强求已支付到账，允许对公待审核随单查看开票信息，与微信端一致。
        TkPayNotify notify = requireUserPayNotify(pyId, principal);
        if (notify.getInvoiceId() == null || notify.getInvoiceId() == 0) {
            return ResponseUtil.ok();
        }
        return ResponseUtil.ok(invoiceService.getByIdWithForm(notify.getInvoiceId()));
    }

    @PostMapping("saveInvoiceInfo")
    @Idempotent
    @Operation(summary = "保存支付单发票信息")
    public Object saveInvoiceInfo(@Validated @RequestBody ZpInvoiceRecord invoiceRecord,
                                  @LoginInfo XhyPrincipal principal) {
        Integer notifyId = invoiceRecord.getNotifyId();
        AssertUtils.error(notifyId == null, "支付单ID不能为空！");
        TkPayNotify notify = requireUserPayNotify(notifyId, principal);
        Long invoiceId = invoiceRecord.getId();
        if (invoiceId != null && invoiceId > 0) {
            // 修改已有待开发票资料：允许已到账(1)及对公待审/未到账/驳回(0/-3/-4)期间更正，禁止已退款(-1)等终态。
            AssertUtils.error(!isInvoiceUpdateAllowedPayStatus(notify.getPayStatus()),
                    "当前支付状态不可修改发票信息！");
            AssertUtils.error(!Objects.equals(invoiceId, notify.getInvoiceId()), "发票记录不属于当前支付单！");
            ZpInvoiceRecord existing = invoiceService.getById(invoiceId);
            AssertUtils.error(existing == null || Boolean.TRUE.equals(existing.getDeleted())
                            || !Objects.equals(existing.getShId(), principal.getShId()),
                    "发票记录不属于当前协会！");
            Integer existingStatus = existing.getStatus();
            AssertUtils.error(existingStatus == null
                            || (existingStatus != InvoiceStatusEnum.TODO.getInvoiceStatus()
                            && existingStatus != InvoiceStatusEnum.FAIL.getInvoiceStatus()),
                    "当前发票状态不可修改！");
        } else {
            // 首次补开发票仍须支付到账，未到账订单不允许凭空新建发票记录。
            AssertUtils.error(!Objects.equals(notify.getPayStatus(), 1), "支付单未完成支付，无法申请发票！");
            AssertUtils.error(notify.getInvoiceId() != null && notify.getInvoiceId() > 0,
                    "当前支付单已存在发票记录！");
        }
        sanitizeInvoiceRecord(invoiceRecord, notify);
        payNotifyService.saveInvoiceRecord(invoiceRecord, notifyId);
        return ResponseUtil.ok();
    }

    @GetMapping("paySetting")
    public Object paySetting(@RequestParam(defaultValue = "0") Long subjectId, @RequestParam Integer type,
                             @LoginInfo XhyPrincipal principal) {
        ZpPayInvoiceSetting detail = payInvoiceSettingService.getClientDetail(requirePrincipalShId(principal), subjectId, type);
        return ResponseUtil.ok(detail);
    }

    /**
     * 校验用户是否缴纳了某个年度的会费
     *
     * @param memberId 会员id
     * @param year   年度
     * @param principal 当前登录主体，协会取 Principal
     * @return 用户是否缴纳了该年会费
     */
    @GetMapping("checkPaymentYear")
    @Operation(summary="校验用户是否缴纳了某个年度的会费")
    public Object checkPaymentYear(@RequestParam Long memberId, @RequestParam String year,
                                   @LoginInfo XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        requireMemberVisible(shId, memberId, principal);
        return ResponseUtil.ok(membershipPaymentService.checkPaymentYear(shId, memberId, year));
    }

    @GetMapping("/getRecordByMemberId")
    @Operation(summary = "根据会员id获取会费缴纳记录")
    public Object getRecordByMemberId(@RequestParam Long memberId, @RequestParam(defaultValue = "1") Integer page,
                                      @RequestParam(defaultValue = "10") Integer size, @LoginInfo XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        requireMemberVisible(shId, memberId, principal);
        Map<String, Object> map = membershipPaymentService.getRecordByMemberId(shId, memberId, page, size);
        return ResponseUtil.ok(map);
    }

    private boolean isInvoiceUpdateAllowedPayStatus(Integer payStatus) {
        return Objects.equals(payStatus, 1)
                || Objects.equals(payStatus, 0)
                || Objects.equals(payStatus, -3)
                || Objects.equals(payStatus, -4);
    }

    private TkPayNotify requireUserPayNotify(Integer payId, XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        Long userId = requirePrincipalUserId(principal);
        TkPayNotify notify = payNotifyService.getById(payId);
        AssertUtils.error(notify == null || Objects.equals(notify.getDeleted(), 1)
                        || !Objects.equals(notify.getShId(), shId)
                        || !Objects.equals(notify.getUserId(), userId),
                "未找到当前用户的支付单！");
        return notify;
    }

    /**
     * 订单详情按支付单主体校验；会费订单还允许查看同一单位会员的订单，与 MMS 会费列表的会员维度一致。
     */
    private TkPayNotify requireVisiblePayNotify(Integer payId, XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        Long userId = requirePrincipalUserId(principal);
        TkPayNotify notify = payNotifyService.getById(payId);
        AssertUtils.error(notify == null || Objects.equals(notify.getDeleted(), 1)
                        || !Objects.equals(notify.getShId(), shId),
                "未找到当前用户的支付单！");
        boolean ownOrder = Objects.equals(notify.getUserId(), userId);
        if (!ownOrder && Objects.equals(notify.getOrderType(), OrderTypeEnum.MEMBER_FEE.getOrderType())
                && notify.getMemberId() != null && notify.getMemberId() > 0) {
            requireMemberVisible(notify.getShId(), notify.getMemberId(), principal);
            return notify;
        }
        AssertUtils.error(!ownOrder, "未找到当前用户的支付单！");
        return notify;
    }

    /**
     * 支付凭证需沿用订单可见边界（本人或同单位会费订单有资格管理员）：
     * 对公待审核 0、审核未到账 -3、驳回修改 -4 三种未完成状态可改，已到账或退款中的订单不能再覆盖凭证。
     */
    private TkPayNotify requireEditablePayTicket(Integer payId, XhyPrincipal principal) {
        TkPayNotify notify = requireVisiblePayNotify(payId, principal);
        Integer payStatus = notify.getPayStatus();
        AssertUtils.error(!Objects.equals(payStatus, 0) && !Objects.equals(payStatus, -3) && !Objects.equals(payStatus, -4),
                "当前支付状态不可修改支付凭证！");
        return notify;
    }

    private Integer requirePrincipalShId(XhyPrincipal principal) {
        AssertUtils.error(principal == null || principal.getShId() == null, "未找到当前登录协会！");
        return principal.getShId();
    }

    private Long requirePrincipalUserId(XhyPrincipal principal) {
        if (principal == null || principal.getUserId() == null || principal.getUserId() <= 0) {
            throw new NeedLoginException();
        }
        return principal.getUserId();
    }

    /**
     * 订单列表的会员维度不能只信任客户端 memberId：允许本人多个会员身份，单位会员按现有会费缴费资格判定，
     * 其它会员 ID 一律拒绝。userId 维度仍由 Principal 固定。
     */
    private void requireMemberVisible(Integer shId, Long memberId, XhyPrincipal principal) {
        Long userId = requirePrincipalUserId(principal);
        if (memberId == null || memberId <= 0 || Objects.equals(memberId, principal.getMemberId())) {
            return;
        }
        XhyMember member = memberService.getMemberById(memberId);
        AssertUtils.error(member == null || Boolean.TRUE.equals(member.getDeleted())
                || !Objects.equals(member.getShId(), shId), "未找到会员信息！");
        if (Objects.equals(member.getUserId(), userId)) {
            return;
        }
        if (Integer.valueOf(2).equals(member.getMemberType())) {
            XhyUser user = memberUserService.getByIdWithMemberInfo(userId);
            boolean companyAuthorized = principal.getPrincipalType() == 5
                    && Objects.equals(principal.getId(), member.getCompanyId());
            if (user != null && memberEligibilityService.canPayCompanyMemberFee(
                    member.getShId(), user, member, companyAuthorized)) {
                return;
            }
        }
        AssertUtils.error(true, "无权查看该会员订单！");
    }

    /**
     * 发票自助入口只允许修改表单与抬头字段，状态、金额、票号、关联订单等服务端字段一律清空后由后端维护。
     */
    private void sanitizeInvoiceRecord(ZpInvoiceRecord invoiceRecord, TkPayNotify notify) {
        boolean existing = invoiceRecord.getId() != null && invoiceRecord.getId() > 0;
        invoiceRecord.setShId(notify.getShId());
        invoiceRecord.setOrderId(null);
        invoiceRecord.setInvoiceNum(null);
        invoiceRecord.setDownloadUrl(null);
        invoiceRecord.setInvoiceTime(null);
        invoiceRecord.setInvoiceOperator(null);
        invoiceRecord.setRedInvoiceNum(null);
        invoiceRecord.setRedReqBillNo(null);
        invoiceRecord.setRedReqTime(null);
        invoiceRecord.setAutoInvoiceReason(null);
        invoiceRecord.setNotified(null);
        invoiceRecord.setPayTicket(null);
        invoiceRecord.setCreateTime(null);
        invoiceRecord.setUpdateTime(null);
        if (existing) {
            invoiceRecord.setStatus(null);
            invoiceRecord.setInvoiceValue(null);
            invoiceRecord.setDeleted(null);
        } else {
            invoiceRecord.setId(null);
            invoiceRecord.setStatus(InvoiceStatusEnum.TODO.getInvoiceStatus());
            invoiceRecord.setInvoiceValue(notify.getActualFee() != null
                    ? notify.getActualFee() : notify.getTotalFee());
            invoiceRecord.setDeleted(false);
        }
    }

    /**
     * 报名订单在 MMS 由登录主体支付：所有最终落到 SignUpPayHandler 的类型（10 及历史别名 3/5/6/9/13）
     * 都覆盖 body 中的身份字段并校验 requestId 归属；若传了 signType 但 orderType 非报名订单则直接拒绝，
     * 防止 AbstractPayHandler 按 signType 覆写 orderType 绕过主体绑定。其它订单类型保留原有入参语义。
     * 个人普通账号（PrincipalType.USER）principal.memberId 为 null，统一规整为 0L 以满足 tk_pay_notify.member_id 非空与下游比较。
     */
    private boolean applySignUpOrderPrincipal(MinaPreOrderDto order, XhyPrincipal principal) {
        boolean signUpOrder = payHandlerContext.isSignUpOrderType(order.getOrderType());
        AssertUtils.error(order.getSignType() != null && !signUpOrder, "订单类型与报名类型不匹配！");
        if (!signUpOrder) {
            return false;
        }
        Integer shId = requirePrincipalShId(principal);
        Long userId = requirePrincipalUserId(principal);
        AssertUtils.error(order.getRequestId() == null, "报名请求ID不能为空！");
        XhySignUpRequest request = signUpRequestService.getRequestById(order.getRequestId());
        AssertUtils.error(request == null || Boolean.TRUE.equals(request.getDeleted())
                || !Objects.equals(request.getShId(), shId)
                || !Objects.equals(request.getUserId(), userId),
                "未找到当前用户的报名记录！");
        order.setShId(shId);
        order.setUserId(userId);
        order.setMemberId(normalizeMemberId(principal.getMemberId()));
        return true;
    }

    private Long normalizeMemberId(Long memberId) {
        return memberId != null ? memberId : 0L;
    }

}
