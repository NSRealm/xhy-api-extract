package com.shy.db.pay.parser.impl;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.shy.db.entity.TkPayMch;
import com.shy.db.pay.bo.PayNotifyRequestBo;
import com.shy.db.pay.parser.PayNotifyRequestParser;
import com.shy.db.pay.util.FuiouPayUtil;
import com.shy.db.service.PayMchService;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @author lxl
 * @Description 微信支付(富友2.6前置体系)回调请求解析 — JSON + MD5验签
 * @createTime 2026年07月21日 10:00:00
 * {curr_type=[Ljava.lang.String;@434a90b5, full_sign=[Ljava.lang.String;@52852729, mchnt_cd=[Ljava.lang.String;@5cab8115, mchnt_order_no=[Ljava.lang.String;@7ac9414, order_amt=[Ljava.lang.String;@1074736c, order_type=[Ljava.lang.String;@6b33b224, random_str=[Ljava.lang.String;@6b90357e, reserved_addn_inf=[Ljava.lang.String;@87f002c, reserved_bank_type=[Ljava.lang.String;@3ba3ed5c, reserved_buyer_logon_id=[Ljava.lang.String;@4df7ca9e, reserved_channel_order_id=[Ljava.lang.String;@27263d9b, reserved_coupon_fee=[Ljava.lang.String;@57283733, reserved_fund_bill_list=[Ljava.lang.String;@7345e987, reserved_fund_state=[Ljava.lang.String;@157e4b, reserved_fy_settle_dt=[Ljava.lang.String;@16494137, reserved_fy_trace_no=[Ljava.lang.String;@4e7d62, reserved_is_credit=[Ljava.lang.String;@5c1bb53d, reserved_promotion_detail=[Ljava.lang.String;@77d76fd3, reserved_settlement_amt=[Ljava.lang.String;@2bcbc8e7, result_code=[Ljava.lang.String;@589d1591, result_msg=[Ljava.lang.String;@592ef1e2, settle_order_amt=[Ljava.lang.String;@15cba4e3, sign=[Ljava.lang.String;@60b2da4d, term_id=[Ljava.lang.String;@50336a57, transaction_id=[Ljava.lang.String;@7ebc2052, txn_fin_ts=[Ljava.lang.String;@36187fda, user_id=[Ljava.lang.String;@400eabe6}
 */
@Component
public class FuiouPayNotifyRequestParser implements PayNotifyRequestParser {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(FuiouPayNotifyRequestParser.class);
    @Autowired
    private PayMchService payMchService;
    private static final String orderSnPrefix = "10556";

    @Override
    public PayNotifyRequestBo parse(HttpServletRequest request) throws IOException {
        log.info("=====开始尝试----微信支付(富友2.6)回调请求解析");
        Map<String, String> params = readJsonParams(request);
        if (params == null || params.isEmpty()) {
            return null;
        }
        if (!params.containsKey("mchnt_order_no")) {
            return null;
        }
        // MD5验签
        String mchntCd = params.get("mchnt_cd");
        if (StringUtils.isBlank(mchntCd)) {
            log.error("富友支付回调缺少mchnt_cd");
            return null;
        }
        TkPayMch payMch = payMchService.getByMchId(mchntCd);
        if (payMch == null) {
            log.error("富友支付回调未找到商户信息，mchntCd:{}", mchntCd);
            return null;
        }
        String sign = params.get("sign");
        if (!verifySign(params, sign, payMch.getMchKey(), FuiouPayUtil.NOTIFY_SIGN_ORDER)) {
            log.error("富友支付回调验签失败，请求签名：{}", sign);
            return null;
        }
        String outTradeNo = params.get("mchnt_order_no");
        String transactionId = params.get("transaction_id");
        String orderAmt = params.get("order_amt");
        String respCode = params.get("result_code");
        // 兼容 "00" 和 "000000" 两种成功码
        String resultCode = ("00".equals(respCode) || "000000".equals(respCode)) ? "SUCCESS" : "FAIL";
        BigDecimal trueTotalFee;
        try {
            // 富友金额单位：分 → 元
            trueTotalFee = new BigDecimal(orderAmt).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        } catch (Exception e) {
            log.error("富友回调金额解析失败：{}", orderAmt, e);
            return null;
        }
        return PayNotifyRequestBo.builder().outTradeNo(outTradeNo.replace(orderSnPrefix, "")).transactionId(transactionId).trueTotalFee(trueTotalFee).resultCode(resultCode).type(1).build();
    }

    @Override
    public PayNotifyRequestBo parseRefund(HttpServletRequest request, String mchKey) throws IOException {
        log.info("=====开始尝试----微信支付(富友2.6)退款回调请求解析");
        Map<String, String> params = readJsonParams(request);
        if (params == null || params.isEmpty()) {
            return null;
        }
        if (!params.containsKey("refund_result")) {
            return null;
        }
        // 退款回调验签
        String mchntCd = params.get("mchnt_cd");
        if (StringUtils.isBlank(mchntCd)) {
            log.error("富友退款回调缺少mchnt_cd");
            return null;
        }
        TkPayMch payMch = payMchService.getByMchId(mchntCd);
        if (payMch == null) {
            log.error("富友退款回调未找到商户信息，mchntCd:{}", mchntCd);
            return null;
        }
        String sign = params.get("sign");
        if (!verifySign(params, sign, payMch.getMchKey(), FuiouPayUtil.REFUND_NOTIFY_SIGN_ORDER)) {
            log.error("富友退款回调验签失败，请求签名：{}", sign);
            return null;
        }
        String outTradeNo = params.get("order_no");
        String refundResult = params.get("refund_result");
        // refund_result: 1-退款成功, 2-退款失败, 0-未处理
        String resultCode = "1".equals(refundResult) ? "SUCCESS" : "FAIL";
        return PayNotifyRequestBo.builder().type(1).resultCode(resultCode).outTradeNo(outTradeNo).build();
    }

    /**
     * MD5验签：按指定字段顺序重新计算签名，与回调sign比对
     */
    private boolean verifySign(Map<String, String> params, String receivedSign, String mchntKey, String[] signOrder) {
        if (StringUtils.isBlank(receivedSign) || StringUtils.isBlank(mchntKey)) {
            return false;
        }
        // 用signOrder中的字段重新计算签名
        Map<String, String> signParams = new LinkedHashMap<>();
        for (String key : signOrder) {
            signParams.put(key, params.getOrDefault(key, ""));
        }
        String computedSign = FuiouPayUtil.md5Sign(signParams, mchntKey, signOrder);
        boolean match = computedSign.equalsIgnoreCase(receivedSign);
        if (!match) {
            log.warn("富友验签不匹配，计算值：{}，收到值：{}", computedSign, receivedSign);
        }
        return match;
    }

    /**
     * 从request body读取JSON参数
     */
    private Map<String, String> readJsonParams(HttpServletRequest request) {
        Map<String, String[]> parameterMap = request.getParameterMap();
        if (CollUtil.isEmpty(parameterMap)) {
            return null;
        }
        Map<String, String> params = new LinkedHashMap<>();
        for (String key : parameterMap.keySet()) {
            String[] value = parameterMap.get(key);
            params.put(key, value != null && value.length > 0 ? value[0] : "");
        }
        log.info("富友回调原始JSON报文：{}", params);
        return params;
    }
}
