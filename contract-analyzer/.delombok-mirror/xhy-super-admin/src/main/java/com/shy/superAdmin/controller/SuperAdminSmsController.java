package com.shy.superAdmin.controller;

import cn.hutool.core.util.PhoneUtil;
import com.shy.common.annotation.RequestUser;
import com.shy.common.enums.Constants;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.ResponseUtil;
import com.shy.db.service.OrderService;
import com.shy.db.service.SmsService;
import com.shy.db.vo.ChamberChargeReqVo;
import com.shy.superAdmin.service.SuperChamberPaymentService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

@RestController
@RequestMapping("/superAdmin")
public class SuperAdminSmsController {

    @Resource
    private SmsService smsService;
    @Autowired
    private OrderService orderService;
    @Resource
    private RedisUtil redisUtil;
    @Resource
    private SuperChamberPaymentService paymentService;

    /**
     * 短信充值 直接到账 生成订单为已到账状态
     */
    @PostMapping("/sms_recharge")
    public Object smsRechargeByShId(@RequestBody @Validated ChamberChargeReqVo recharge, @RequestUser Long userId) {
        if (null == recharge) {
            return ResponseUtil.badArgument();
        }
        paymentService.chamberCharge(recharge, userId, true);
        return ResponseUtil.ok();
    }

    /**
     * 给技术支持提供验证码查询
     */
    @PostMapping("/smsCode")
    public Object smsCode(String mobile) {
        if (CommonUtil.isBlank(mobile) || !PhoneUtil.isMobile(mobile)) {
            return ResponseUtil.badArgument();
        }

        Object code = redisUtil.get(Constants.REDIS_SMS_CODE_PREFIX + mobile);
        if(code == null){
            code = redisUtil.get(Constants.VERIFY_CODE + mobile);
        }

        return ResponseUtil.ok(code);
    }

    /**
     * 获取充值短信记录（所有客户）
     * @param page 页码
     * @param limit 页码大小
     * @param saleId 销售id
     * @param month 月份
     * @return
     */
    @GetMapping("/recharge_list")
    @Operation(summary="获取充值短信记录")
    public Object getList(@RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer limit,
                          @RequestParam(required = false) Long saleId,
                          @RequestParam(required = false) String month) {
        Map<String, Object> map = orderService.getSmSRechargeList4Super(page, limit, saleId, month);
        return ResponseUtil.ok(map);
    }

}
