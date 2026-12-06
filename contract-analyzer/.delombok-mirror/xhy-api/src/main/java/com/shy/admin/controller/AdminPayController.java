package com.shy.admin.controller;

import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.json.JSONUtil;
import com.alipay.api.AlipayClient;
import com.alipay.api.domain.AlipayTradePagePayModel;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.response.AlipayTradePagePayResponse;
import com.shy.common.annotation.RequestShId;
import com.shy.common.annotation.RequestUser;
import com.shy.common.config.AliPayConfig;
import com.shy.common.dto.AliPayOrderInfo;
import com.shy.common.dto.ChamberOrderDto;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyChamberOrder;
import com.shy.db.enums.GoodsEnum;
import com.shy.db.service.ChamberProductChargeService;
import com.shy.db.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/9/11
 */
@RestController
@RequestMapping("/admin/pay")
@Tag(name = "平台支付api")
public class AdminPayController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private OrderService orderService;
    @Autowired
    private ChamberProductChargeService chamberProductChargeService;
    @Autowired
    private AlipayClient alipayClient;
    @Autowired
    private AliPayConfig aliPayConfig;
    @Autowired
    private ApplicationContext context;

    @GetMapping("goodsList")
    @Operation(summary = "商品列表")
    public Object goodsList(@RequestParam Integer type) {
        return ResponseUtil.ok(GoodsEnum.getByType(type));
    }

    @PostMapping("create")
    @Operation(summary = "创建订单")
    public Object createOrder(@RequestBody ChamberOrderDto orderDto, @RequestUser Long userId,
                              @RequestShId Integer shId) {
        // 租户只取登录态，忽略请求体里的协会 ID，防止给其他协会建单
        orderDto.setShId(shId);
        //处理购买类型为新购还是续费
        dealPurchaseType(orderDto);
        //保存订单
        XhyChamberOrder order = orderService.insertOrder(orderDto, userId);
        return ResponseUtil.ok(order);
    }

    /**
     * 处理购买类型为新购还是续费：依据协会首次合同开始时间推断；未配置则留空，落库时默认续费。
     */
    private void dealPurchaseType(ChamberOrderDto orderDto) {
        if (orderDto == null || orderDto.getPurchaseType() != null) {
            return;
        }
        Integer purchaseType = chamberProductChargeService.resolvePurchaseTypeByFirstContractStart(orderDto.getShId());
        if (purchaseType != null) {
            orderDto.setPurchaseType(purchaseType);
        }
    }

    @PostMapping("ali-prePay")
    @Operation(summary = "发起支付")
    public Object aliPrePay(@RequestParam String orderSn, @RequestUser Long userId,
                            @RequestShId Integer shId) throws Exception {
        XhyChamberOrder order = orderService.getByOrderSn(orderSn);
        // 只允许支付当前登录协会的订单，且只允许待支付订单
        if (order == null || !Objects.equals(order.getShId(), shId) || Objects.equals(order.getDeleted(), 1)) {
            throw new ValidateException("订单不存在");
        }
        if (Objects.equals(order.getPayStatus(), 1)) {
            throw new ValidateException("订单已支付，请勿重复支付");
        }
        if (Objects.equals(order.getRefundStatus(), 1)) {
            throw new ValidateException("订单已退款，不能支付");
        }

        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
        /** 设置业务参数  **/
        AlipayTradePagePayModel model = new AlipayTradePagePayModel();

        /** 商户订单号，商户自定义，需保证在商户端不重复，如：20200612000001 **/
        model.setOutTradeNo(order.getOrderSn());

        /** 销售产品码，固定值：FAST_INSTANT_TRADE_PAY **/
        model.setProductCode("FAST_INSTANT_TRADE_PAY");
        Integer firstGoodsId = orderService.getFirstGoodsId(order.getId());
        if (firstGoodsId == null) {
            throw new Exception("订单商品信息缺失：" + orderSn);
        }
        GoodsEnum.GoodsInfo goodsInfo = GoodsEnum.getByGoodsId(String.valueOf(firstGoodsId));
        /**订单标题 **/
        model.setSubject(goodsInfo.getGoodsName());

        /** 订单金额，精确到小数点后两位 **/
        model.setTotalAmount(goodsInfo.getGoodsPrice().toString());

        if ("dep".equals(context.getEnvironment().getActiveProfiles()[0])) {
            model.setTotalAmount("0.01");
        }
        /** 订单描述 **/
        model.setBody(goodsInfo.getDesc());
        /** 订单附加信息（在回调中原样返回） **/
        AliPayOrderInfo orderInfo = new AliPayOrderInfo();
        orderInfo.setOptUserId(userId);
        model.setBody(JSONUtil.toJsonStr(orderInfo));

        request.setBizModel(model);
        /** 注：支付结果以异步通知为准，不能以同步返回为准，因为如果实际支付成功，但因为外力因素，如断网、断电等导致页面没有跳转，则无法接收到同步通知；**/
        /** 同步通知地址，以http或者https开头，支付完成后跳转的地址，用于用户视觉感知支付已成功，传值外网可以访问的地址，如果同步未跳转可参考该文档进行确认：https://opensupport.alipay.com/support/helpcenter/193/201602474937 **/
        request.setReturnUrl(aliPayConfig.getReturnUrl());

        /** 异步通知地址，以http或者https开头，商户外网可以post访问的异步地址，用于接收支付宝返回的支付结果，如果未收到该通知可参考该文档进行确认：https://opensupport.alipay.com/support/helpcenter/193/201602475759 **/
        request.setNotifyUrl(aliPayConfig.getNotifyUrl());

        AlipayTradePagePayResponse response = alipayClient.pageExecute(request);

        String[] strings = response.getBody().split("method=\"post\"");
        String html = strings[0] + " method=\"post\" target=\"_blank\"" + strings[1];

        return ResponseUtil.ok(html);
    }

    @PostMapping("/ali/pay-notify")
    @Operation(summary = "支付回调")
    public Object aliPayNotify(HttpServletRequest request) {
        Map<String, String[]> requestParams = request.getParameterMap();
        //获取支付宝POST过来反馈信息
        Map<String, String> params = new HashMap<>(requestParams.size());
        for (Map.Entry<String, String[]> param : requestParams.entrySet()) {
            String[] values = param.getValue();
            String valueStr = String.join(",", Arrays.asList(values));
            params.put(param.getKey(), valueStr);
        }
        try {
            //商户订单号
            String outTradeNo = new String(request.getParameter("out_trade_no").getBytes(StandardCharsets.ISO_8859_1), StandardCharsets.UTF_8);
            //交易状态
            String tradeStatus = new String(request.getParameter("trade_status").getBytes(StandardCharsets.ISO_8859_1), StandardCharsets.UTF_8);
            //交易号
            String tradeNo = new String(request.getParameter("trade_no").getBytes(StandardCharsets.ISO_8859_1), StandardCharsets.UTF_8);
            logger.info("tradeNo: {}", tradeNo);
            //订单附加信息
            /*AliPayOrderInfo aliPayOrderInfo = null;
            if(StringUtils.isNotBlank(request.getParameter("body"))){
                String orderInfoStr = new String(request.getParameter("body").getBytes(StandardCharsets.ISO_8859_1), StandardCharsets.UTF_8);
                logger.info("订单附加信息: {}", orderInfoStr);
                aliPayOrderInfo = JSONUtil.toBean(orderInfoStr, AliPayOrderInfo.class);
            }*/

            String publicKey = AlipaySignature.getAlipayPublicKey(aliPayConfig.getAliPayCertPath());

            boolean check = AlipaySignature.rsaCheckV1(params, publicKey, StandardCharsets.UTF_8.name(), "RSA2");
            //验证成功
            if (check) {
                if ("TRADE_SUCCESS".equals(tradeStatus)) {
                    // 订单置为已支付 + 订单业务处理，收口在 service 事务内（Controller 不持事务）；
                    // 校验失败由 service 抛异常，仍走下面的 catch 回执 fail，与原实现一致
                    orderService.handleAliPaySuccess(outTradeNo, tradeNo);
                    return "success";
                }
            } else {
                logger.error("验签失败！");
            }
            return "fail";
        } catch (Exception e) {
            logger.error("支付宝回调失败！", e);
            return "fail";
        }
    }

}
