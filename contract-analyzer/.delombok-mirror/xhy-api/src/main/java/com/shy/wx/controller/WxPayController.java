package com.shy.wx.controller;

import com.github.binarywang.wxpay.bean.notify.WxPayNotifyResponse;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestUser;
import com.shy.common.exception.AuthorityExpiredException;
import com.shy.common.exception.PayBizException;
import com.shy.common.util.JsonUtils;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.MinaPreOrderDto;
import com.shy.db.entity.*;
import com.shy.db.pay.bo.PayNotifyRequestBo;
import com.shy.db.pay.context.PayHandlerContext;
import com.shy.db.pay.context.PayNotifyRequestParserChain;
import com.shy.db.pay.event.PayNotifyEvent;
import com.shy.db.pay.handler.AbstractPayHandler;
import com.shy.db.service.*;
import io.swagger.v3.oas.annotations.Operation;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author tanglc 微信支付服务类
 */
@RestController
@RequestMapping("${minaCp.name}/wx/pay")
public class WxPayController {

    private final Logger logger = LoggerFactory.getLogger(WxPayController.class);

    /**
     * 回调报文体积上限：微信回调体量通常不到 1KB，超过 1MB 的报文不做解析，
     * 避免匿名接口被大报文占满解析资源
     */
    private static final long MAX_NOTIFY_BODY_BYTES = 1024 * 1024L;

    @Autowired
    private ApplicationEventPublisher eventPublisher;
    @Autowired
    private PayNotifyService payNotifyService;
    @Autowired
    private LoginService loginService;
    @Autowired
    private InvoiceService invoiceService;
    @Autowired
    private PayHandlerContext payHandlerContext;
    @Autowired
    private PayInvoiceSettingService payInvoiceSettingService;
    @Autowired
    private PayNotifyRequestParserChain payNotifyRequestParserChain;
    @Autowired
    private PayMchService payMchService;
    @Autowired
    private CompanyBusinessQueryService companyBusinessQueryService;
    @Autowired
    private RedisUtil redisUtil;

    @GetMapping("companyBusiness")
    @Operation(summary = "获取单位的工商信息")
    @Idempotent(uniqSufIdx = {0})
    public Object companyBusiness(@RequestParam String companyName) {
        List<XhyCompanyBusiness> companyBusiness = companyBusinessQueryService.getCompanyBusiness(companyName);
        return ResponseUtil.ok(companyBusiness);
    }

    @GetMapping("checkInvoiceHeader")
    @Operation(summary = "校验发票抬头税号")
    public Object companyBusiness(@RequestParam Integer shId, @RequestParam String companyName, @RequestParam String taxNo) {
        // bug 7569  开票后台校验的问题 关闭小程序提交发票抬头校验
//        companyBusinessQueryService.checkInvoiceHeader(shId, companyName, taxNo);
        return ResponseUtil.ok();
    }

    @GetMapping("invoiceInfo")
    public Object invoiceInfo(@RequestParam Integer pyId){
        TkPayNotify notify = payNotifyService.getById(pyId);
        if (notify == null || notify.getInvoiceId() == null || notify.getInvoiceId() == 0) {
            return ResponseUtil.ok();
        }
        ZpInvoiceRecord record = invoiceService.getByIdWithForm(notify.getInvoiceId());
        return ResponseUtil.ok(record);
    }

    @PostMapping("saveInvoiceInfo")
    public Object saveInvoiceInfo(@RequestBody @Validated ZpInvoiceRecord invoiceRecord){
        payNotifyService.saveInvoiceRecord(invoiceRecord, invoiceRecord.getNotifyId());
        return ResponseUtil.ok();
    }

    @GetMapping("paySetting")
    public Object paySetting(@RequestParam Integer shId, @RequestParam(defaultValue = "0") Long subjectId, @RequestParam Integer type) {
        ZpPayInvoiceSetting detail = payInvoiceSettingService.getClientDetail(shId, subjectId, type);
        return ResponseUtil.ok(detail);
    }

    @PostMapping("offlinePay")
    @Idempotent
    public Object offlinePay(@Validated @RequestBody MinaPreOrderDto order, @RequestParam String minaVersion) {
        ZpLogin login = loginService.getByOpenId(order.getShId(), order.getOpenId());
        if (login == null) {
            throw new AuthorityExpiredException();
        }
        order.setMinaVersion(minaVersion);
        AbstractPayHandler payHandler = payHandlerContext.getPayHandler(order.getOrderType());
        payHandler.offlinePay(order, login, true);
        return ResponseUtil.ok();
    }

    @PostMapping("/preOrder")
    @Idempotent
    // 不持事务：写库段由 AbstractPayHandler.preOrder 内部的 TransactionTemplate 包住，微信下单必须在其提交后执行
    public Object preOrder(@Validated @RequestBody MinaPreOrderDto preOrderDto,@RequestParam String minaVersion) {
        return preOrderPost(preOrderDto, minaVersion);
    }

    @PostMapping("/freePay")
    @Idempotent
    public Object freePay(@Validated @RequestBody MinaPreOrderDto preOrderDto) {
        Integer shId = preOrderDto.getShId();
        String openId = preOrderDto.getOpenId();
        ZpLogin login = loginService.getByOpenId(shId, openId);
        if (login == null) {
            throw new AuthorityExpiredException();
        }
        AbstractPayHandler payHandler = payHandlerContext.getPayHandler(preOrderDto.getOrderType());
        if (payHandler == null) {
            return ResponseUtil.badArgument();
        }
        payHandler.freePay(preOrderDto, login);
        return ResponseUtil.ok();
    }

    /**
     * 参见官方接口文档：https://pay.weixin.qq.com/wiki/doc/api/jsapi.php?chapter=9_1
     *
     * @return
     */
    @PostMapping("/preOrder_post")
    @Idempotent
    // 不持事务：同 preOrder，写库段在 AbstractPayHandler.preOrder 内部，网关下单在后
    public Object preOrderPost(@Validated @RequestBody MinaPreOrderDto preOrderDto,@RequestParam String minaVersion) {
        Integer shId = preOrderDto.getShId();
        String openId = preOrderDto.getOpenId();
        preOrderDto.setMinaVersion(minaVersion);

        ZpLogin login = loginService.getByOpenId(shId, openId);
        if (login == null) {
            throw new AuthorityExpiredException();
        }

        AbstractPayHandler payHandler = payHandlerContext.getPayHandler(preOrderDto.getOrderType());
        if (payHandler == null) {
            return ResponseUtil.badArgument();
        }

        return payHandler.preOrder(preOrderDto, login, false);
    }

    @GetMapping("payStatus")
    @Operation(summary = "轮询订单支付状态")
    public Object payStatus(@RequestUser Long userId, @RequestParam String outTradeNo) {
        TkPayNotify payNotify = payNotifyService.getByTradeNo(outTradeNo);
        return ResponseUtil.ok(payNotify != null && payNotify.getPayStatus() != null && payNotify.getPayStatus() == 1);
    }

    @RequestMapping("pay-notify")
    public Object payNotify(HttpServletRequest request) throws IOException {
        // 匿名接口，先挡掉超大报文再读流
        if (request.getContentLengthLong() > MAX_NOTIFY_BODY_BYTES) {
            logger.error("======微信回调报文过大，contentLength：{}", request.getContentLengthLong());
            return WxPayNotifyResponse.fail("回调报文过大");
        }
        long start = System.currentTimeMillis();
        PayNotifyEvent event = new PayNotifyEvent();
        try {
            logger.info("=====微信支付回调接口=========");
            PayNotifyRequestBo requestBo = payNotifyRequestParserChain.parse(request, event);
            logger.info("========微信支付回调解析后的参数：{}", requestBo);

            if (requestBo == null) {
                logger.error("======微信回调请求解析失败，未获取到回调参数！");
                event.setResultStatus(-1);
                event.setErrorMsg("回调请求解析失败，未获取到回调参数");
                return WxPayNotifyResponse.fail("回调失败，未获取到参数！");
            }

            event.setParsedBody(JsonUtils.objectToJson(requestBo));
            event.setOutTradeNo(requestBo.getOutTradeNo());
            event.setTransactionId(requestBo.getTransactionId());
            event.setTotalFee(requestBo.getTrueTotalFee());
            event.setPayType(requestBo.getType());

            if (!requestBo.getPaySuccess()) {
                logger.error("======微信回调失败，请求statusCode：{}！", requestBo.getResultCode());
                event.setResultStatus(-2);
                event.setErrorMsg("支付未成功，resultCode=" + requestBo.getResultCode());
                return requestBo.getFailMsg();
            }

            if (StringUtils.isBlank(requestBo.getOutTradeNo()) || StringUtils.isBlank(requestBo.getTransactionId())
                    || requestBo.getTrueTotalFee() == null) {
                event.setResultStatus(-3);
                event.setErrorMsg("核心参数缺失");
                return requestBo.getFailMsg();
            }
            //防止微信毫秒级别的重复回调
            String redisKey = "payNotify:" + requestBo.getTransactionId();
            if(redisUtil.tryLock(redisKey, 5 * 60 * 1000)){
                TkPayNotify payNotify;
                if (requestBo.getNotifyId() != null) {
                    payNotify = payNotifyService.getById(requestBo.getNotifyId());
                } else {
                    payNotify = payNotifyService.getByTradeNo(requestBo.getOutTradeNo());
                }
                if (payNotify == null) {
                    logger.error("微信支付回调未找到订单：{}", JsonUtils.objectToJson(requestBo));
                    event.setResultStatus(-4);
                    event.setErrorMsg("未找到对应订单");
                    return requestBo.getFailMsg();
                }

                event.setNotifyId(payNotify.getId());
                event.setShId(payNotify.getShId());

                // 处理重复回调
                if (payNotify.getPayStatus() == 1) {
                    event.setResultStatus(0);
                    event.setErrorMsg("重复回调，订单已支付");
                    return requestBo.getSuccessMsg();
                }

                // 验签之外的第二层防御：回调金额必须与下单时的应付金额一致，
                // 防止密钥泄露或人为构造报文把低价订单按高价（或反过来）结算
                if (!checkNotifyFee(payNotify, requestBo)) {
                    event.setResultStatus(-6);
                    event.setErrorMsg("回调金额与订单金额不一致");
                    return requestBo.getFailMsg();
                }

                AbstractPayHandler payHandler = payHandlerContext.getPayHandler(payNotify.getOrderType());

                try {
                    // 修改订单支付状态
                    payNotify.setTotalFee(requestBo.getTrueTotalFee());
                    payNotify.setTransactionId(requestBo.getTransactionId());
                    payNotify.setOutTradeNo(requestBo.getOutTradeNo());
                    payNotify.setPayStatus(1);
                    payNotify.setPayTime(new Date());
                    payNotifyService.updateById(payNotify);
                    //创建支付流水
                    payNotifyService.createPayLog(payNotify.getShId(), payNotify.getId(), payNotify.getTotalFee(), null, 1, 1);
                    //处理业务逻辑
                    payHandler.handlerAfterNotify(payNotify);

                    event.setResultStatus(1);
                } catch (Exception e) {
                    event.setResultStatus(-5);
                    event.setErrorMsg("业务处理异常: " + e.getMessage());
                    throw new PayBizException(requestBo.getFailMsg(), e);
                } finally {
                    redisUtil.del(redisKey);
                }
            } else {
                event.setResultStatus(0);
                event.setErrorMsg("重复回调，Redis锁未获取到");
            }

            // 返回处理信息给微信端
            return requestBo.getSuccessMsg();
        } finally {
            event.setCostMs(System.currentTimeMillis() - start);
            eventPublisher.publishEvent(event);
        }
    }

    /**
     * 校验微信回调金额与订单应付金额是否一致。
     * 只对微信商户（独立商户/特约商户）生效：其它渠道的金额单位口径不同，不纳入本校验；
     * 存量订单没有应付金额时只告警放行，避免历史数据把回调卡死。
     */
    private boolean checkNotifyFee(TkPayNotify payNotify, PayNotifyRequestBo requestBo) {
        if (payNotify.getPayAccountId() == null || payNotify.getPayAccountId() <= 0) {
            return true;
        }
        TkPayMch payMch = payMchService.getById(payNotify.getPayAccountId());
        if (payMch == null || (!Objects.equals(payMch.getType(), 1) && !Objects.equals(payMch.getType(), 2))) {
            return true;
        }
        BigDecimal orderFee = payNotify.getTotalFee();
        BigDecimal notifyFee = requestBo.getTrueTotalFee();
        if (orderFee == null) {
            logger.warn("微信回调金额校验跳过：订单无应付金额，outTradeNo:{}", payNotify.getOutTradeNo());
            return true;
        }
        if (notifyFee == null || notifyFee.compareTo(orderFee) != 0) {
            logger.error("微信回调金额与订单金额不一致，shId:{}，outTradeNo:{}，订单金额:{}，回调金额:{}",
                    payNotify.getShId(), payNotify.getOutTradeNo(), orderFee, notifyFee);
            return false;
        }
        return true;
    }

}
