package com.shy.wx.controller;

import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.StrUtil;
import com.shy.common.annotation.Idempotent;
import com.shy.common.exception.AuthorityExpiredException;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.MinaPreOrderDto;
import com.shy.db.entity.ZpLogin;
import com.shy.db.pay.context.PayHandlerContext;
import com.shy.db.pay.handler.AbstractPayHandler;
import com.shy.db.service.LoginService;
import com.shy.db.service.MemberFeeService;
import com.shy.db.service.MemberService;
import com.shy.db.service.UserApplyService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 5.8.0 及以上小程序会费缴纳接口。
 */
@RestController
@RequestMapping("${minaCp.name}/wx/member_fee")
public class WxMemberFeeController {

    private static final String MIN_MINA_VERSION = "5.8.0";

    @Autowired
    private UserApplyService userApplyService;

    @Autowired
    private MemberService memberService;

    @Autowired
    private LoginService loginService;

    @Autowired
    private PayHandlerContext payHandlerContext;

    @Autowired
    private MemberFeeService memberFeeService;

    @GetMapping("backPayInfo")
    @Operation(summary = "往年会费缴费信息（本届历史年已缴/处理中/未缴）")
    public Object backPayInfo(@RequestParam Integer shId,
                              @RequestParam(required = false) String openId,
                              @RequestParam(name = "wx_user_openid", required = false) String wxUserOpenid,
                              @RequestParam String minaVersion) {
        // 与同 Controller 会费接口一致：低于 5.8.0 引导升级
        if (!supportsCurrentVersion(minaVersion)) {
            return ResponseUtil.levelUp();
        }
        // 兼容 openId / wx_user_openid 两种传参
        String loginOpenId = StrUtil.blankToDefault(openId, wxUserOpenid);
        ZpLogin login = loginService.getByOpenId(shId, loginOpenId);
        if (login == null) {
            throw new AuthorityExpiredException();
        }
        // 往年会费仅会员本人，登录态 memberId 必须有效
        if (login.getMemberId() == null || login.getMemberId() <= 0) {
            throw new ValidateException("请先登录会员");
        }
        return ResponseUtil.ok(memberFeeService.getBackPayInfo(shId, login.getMemberId()));
    }

    @GetMapping("applyPaymentInfo")
    public Object applyPaymentInfo(@RequestParam Integer shId,
                                   @RequestParam Long applyId,
                                   @RequestParam String minaVersion) {
        if (!supportsCurrentVersion(minaVersion)) {
            return ResponseUtil.levelUp();
        }
        return ResponseUtil.ok(userApplyService.getApplyJobInfo(shId, applyId));
    }

    @GetMapping("renewalPaymentInfo")
    public Object renewalPaymentInfo(@RequestParam Integer shId,
                                     @RequestParam Long memberId,
                                     @RequestParam String minaVersion) {
        if (!supportsCurrentVersion(minaVersion)) {
            return ResponseUtil.levelUp();
        }
        return ResponseUtil.ok(memberService.getJobMembership(memberId, shId));
    }

    @PostMapping("preOrder")
    @Idempotent
    // 不持事务：写库段由 AbstractPayHandler.preOrder 内部事务包住，微信下单在其提交后执行
    public Object preOrder(@Validated @RequestBody MinaPreOrderDto order,
                           @RequestParam String minaVersion) {
        if (!supportsCurrentVersion(minaVersion)) {
            return ResponseUtil.levelUp();
        }
        enableMemberFeePricing(order, minaVersion);
        ZpLogin login = getLogin(order);
        return getPayHandler(order).preOrder(order, login, false);
    }

    @PostMapping("offlinePay")
    @Idempotent
    public Object offlinePay(@Validated @RequestBody MinaPreOrderDto order,
                             @RequestParam String minaVersion) {
        if (!supportsCurrentVersion(minaVersion)) {
            return ResponseUtil.levelUp();
        }
        enableMemberFeePricing(order, minaVersion);
        ZpLogin login = getLogin(order);
        getPayHandler(order).offlinePay(order, login, true);
        return ResponseUtil.ok();
    }

    @PostMapping("freePay")
    @Idempotent
    public Object freePay(@Validated @RequestBody MinaPreOrderDto order,
                          @RequestParam String minaVersion) {
        if (!supportsCurrentVersion(minaVersion)) {
            return ResponseUtil.levelUp();
        }
        enableMemberFeePricing(order, minaVersion);
        ZpLogin login = getLogin(order);
        getPayHandler(order).freePay(order, login);
        return ResponseUtil.ok();
    }

    private boolean supportsCurrentVersion(String minaVersion) {
        return StrUtil.isNotBlank(minaVersion)
                && StrUtil.compareVersion(minaVersion, MIN_MINA_VERSION) >= 0;
    }

    private void enableMemberFeePricing(MinaPreOrderDto order, String minaVersion) {
        order.setMinaVersion(minaVersion);
        order.setMemberFeePricingV2Supported(true);
    }

    private ZpLogin getLogin(MinaPreOrderDto order) {
        ZpLogin login = loginService.getByOpenId(order.getShId(), order.getOpenId());
        if (login == null) {
            throw new AuthorityExpiredException();
        }
        return login;
    }

    private AbstractPayHandler getPayHandler(MinaPreOrderDto order) {
        return payHandlerContext.getPayHandler(order.getOrderType());
    }
}
