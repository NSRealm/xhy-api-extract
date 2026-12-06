package com.shy.superAdmin.controller;

import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.json.JSONUtil;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.request.AlipayTradeRefundRequest;
import com.alipay.api.response.AlipayTradeRefundResponse;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyChamberOrder;
import com.shy.db.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/9/11
 */
@RestController
@RequestMapping("/superAdmin/pay")
@Tag(name = "平台支付api")
public class SuperAdminPayController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private OrderService orderService;
    @Autowired
    private AlipayClient alipayClient;

    @PostMapping("/ali/refund")
    @Operation(summary = "支付退款")
    public Object aliPayRefund(@RequestParam String orderSn) {
        XhyChamberOrder order = orderService.getByOrderSn(orderSn);
        if (order == null) {
            throw new ValidateException("订单不存在");
        }
        String outTradeNo = order.getOrderSn();
        BigDecimal refundAmount = order.getTotalFee();
        // 验证参数完整性
        if (StringUtils.isBlank(outTradeNo) || refundAmount == null || refundAmount.equals(BigDecimal.ZERO)) {
            throw new ValidateException("订单号或退款金额不能为空");
        }

        // 调用支付宝退款接口
        Map<String, Object> refundParams = new HashMap<>();
        refundParams.put("out_trade_no", outTradeNo); // 商户订单号
        refundParams.put("refund_amount", refundAmount); // 退款金额

        // 构造退款请求
        AlipayTradeRefundRequest refundRequest = new AlipayTradeRefundRequest();
        refundRequest.setBizContent(JSONUtil.toJsonStr(refundParams));

        // 执行退款请求
        AlipayTradeRefundResponse refundResponse = null;
        try {
            refundResponse = alipayClient.certificateExecute(refundRequest);
        } catch (AlipayApiException e) {
            logger.error("退款失败，订单号：{}，错误信息：", outTradeNo, e);
            throw new ValidateException("退款失败");
        }

        // 验证退款结果
        if (refundResponse.isSuccess()) {
            order.setRefundStatus(1);
            orderService.updateOrder(order, true);
            logger.info("退款成功，订单号：{}", outTradeNo);
            return ResponseUtil.ok("退款成功");
        } else {
            logger.error("退款失败，订单号：{}，错误信息：{}", outTradeNo, refundResponse.getSubMsg());
            throw new ValidateException("退款失败：" + refundResponse.getSubMsg());
        }
    }

}
