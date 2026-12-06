package com.shy.db.pay.util;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.http.HttpRequest;
import com.shy.common.util.HttpTimeout;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.shy.common.util.IpUtil;
import com.shy.common.util.Md5Util;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TkPayMch;
import com.shy.db.entity.TkPayNotify;
import com.shy.db.entity.XhyPayLog;
import com.shy.db.enums.RefundStatusEnum;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @author lxl
 * @Description 富友支付工具类（2.6 前置体系·商户直联：JSON + MD5竖线拼接签名）
 * @createTime 2026年07月21日 10:00:00
 */
public class FuiouPayUtil {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(FuiouPayUtil.class);
    /**
     * 2.6 前置体系 - 测试环境
     */
    private static final String TEST_BASE_URL = "https://aipaytest.fuioupay.com/aggregatePay";
    /**
     * 2.6 前置体系 - 生产环境
     */
    private static final String PROD_BASE_URL = "https://aipay-cloud.fuioupay.com/aggregatePay";
    private static final String orderSnPrefix = "10556";
    /**
     * 2.6 wxPreCreate 签名顺序（固定，参照富友2.6文档）：
     * mchnt_cd|trade_type|order_amt|mchnt_order_no|txn_begin_ts|goods_des|term_id|term_ip|notify_url|random_str|version|mchnt_key
     */
    private static final String[] PREPAY_SIGN_ORDER = {"mchnt_cd", "trade_type", "order_amt", "mchnt_order_no", "txn_begin_ts", "goods_des", "term_id", "term_ip", "notify_url", "random_str", "version"};
    /**
     * 退款签名顺序（参照2.4文档，去除了ins_cd）：
     * version|mchnt_cd|order_type|mchnt_order_no|refund_order_no|refund_amt|transaction_id|notify_url|term_id|random_str|txn_begin_ts|curr_type|addn_inf|mchnt_key
     */
    private static final String[] REFUND_SIGN_ORDER = {"mchnt_cd", "order_type", "mchnt_order_no", "refund_order_no", "total_amt", "refund_amt", "term_id", "random_str", "version"};
    /**
     * 支付回调验签字段顺序（2.5回调，按字段名固定顺序）
     */
    public static final String[] NOTIFY_SIGN_ORDER = {"mchnt_cd", "mchnt_order_no", "settle_order_amt", "order_amt", "txn_fin_ts", "reserved_fy_settle_dt", "random_str"};
    /**
     * 退款回调验签字段顺序（2.5退款回调）
     */
    public static final String[] REFUND_NOTIFY_SIGN_ORDER = {"version", "mchnt_cd", "order_no", "refund_result", "refund_amt", "transaction_id", "random_str"};

    private static String getBaseUrl() {
//        return Constants.isProd() ? PROD_BASE_URL : TEST_BASE_URL;
        return PROD_BASE_URL;
    }

    // ==================== MD5 签名 ====================
    /**
     * MD5竖线拼接签名（UTF-8）
     * @param params   参数字典
     * @param mchntKey 商户密钥
     * @param keyOrder 字段拼接顺序
     * @return 32位小写MD5
     */
    public static String md5Sign(Map<String, String> params, String mchntKey, String[] keyOrder) {
        StringBuilder raw = new StringBuilder();
        for (String key : keyOrder) {
            raw.append(params.getOrDefault(key, ""));
            raw.append("|");
        }
        raw.append(mchntKey);
        log.debug("富友签名原文：{}", raw);
        return Md5Util.encoder32ByMd5(raw.toString());
    }

    // ==================== 预支付 ====================
    /**
     * 发起小程序支付（2.6 wxPreCreate）
     *
     * @param openId     用户在商户小程序下的openid
     * @param fee        金额（元）
     * @param outTradeNo 商户订单号
     * @param payMch     商户配置
     * @param notifyUrl  异步回调地址
     * @return SDK六件套（appId/timeStamp/nonceStr/package/signType/paySign/outTradeNo）
     */
    public static Object prePay(String openId, BigDecimal fee, String outTradeNo, TkPayMch payMch, String notifyUrl) {
        Map<String, String> param = new LinkedHashMap<>();
        param.put("version", "1.0");
        param.put("mchnt_cd", payMch.getMchId());
        param.put("random_str", RandomUtil.randomString(32));
        param.put("order_amt", String.valueOf(fee.multiply(BigDecimal.valueOf(100)).intValue()));
        param.put("mchnt_order_no", orderSnPrefix + outTradeNo);
        param.put("txn_begin_ts", DateUtil.format(new Date(), "yyyyMMddHHmmss"));
        param.put("goods_des", "协会易缴费");
        param.put("term_id", "88888888");
        param.put("term_ip", IpUtil.getClientIp());
        param.put("notify_url", notifyUrl);
        param.put("trade_type", "LETPAY");
        param.put("sub_appid", payMch.getAppid());
        param.put("sub_openid", openId);
        // MD5签名
        String sign = md5Sign(param, payMch.getMchKey(), PREPAY_SIGN_ORDER);
        param.put("sign", sign);
        JSONObject resJson = sendJsonRequest(param, getBaseUrl() + "/wxPreCreate");
        if (resJson == null) {
            return ResponseUtil.fail(456, "支付发起失败，未获取到返回！");
        }
        String resultCode = resJson.getString("result_code");
        log.info("富友支付下单返回result_code：{}", resultCode);
        if (!"000000".equals(resultCode)) {
            log.error("富友支付发起失败，result_code：{}，result_msg：{}", resultCode, resJson.getString("result_msg"));
            return ResponseUtil.fail(456, "支付发起失败，" + resJson.getString("result_msg"));
        }
        // 构建前端 wx.requestPayment 所需参数（SDK六件套）
        JSONObject payInfo = new JSONObject();
        payInfo.put("appId", resJson.getString("sdk_appid"));
        payInfo.put("timeStamp", resJson.getString("sdk_timestamp"));
        payInfo.put("nonceStr", resJson.getString("sdk_noncestr"));
        payInfo.put("package", resJson.getString("sdk_package"));
        payInfo.put("signType", resJson.getString("sdk_signtype"));
        payInfo.put("paySign", resJson.getString("sdk_paysign"));
        payInfo.put("outTradeNo", outTradeNo.replace(orderSnPrefix, ""));
        return ResponseUtil.ok(payInfo);
    }

    // ==================== 全额退款 ====================
    /**
     * 全额退款
     */
    public static void refund(TkPayNotify notify, TkPayMch payMch, String notifyUrl) {
        Map<String, String> param = new LinkedHashMap<>();
        param.put("version", "1.0");
        param.put("mchnt_cd", payMch.getMchId());
        param.put("term_id", "88888888");
        param.put("random_str", RandomUtil.randomString(32));
        param.put("order_type", "WECHAT");
        param.put("mchnt_order_no", orderSnPrefix + notify.getOutTradeNo());
        param.put("refund_order_no", orderSnPrefix + "R" + notify.getOutTradeNo());
        param.put("refund_amt", String.valueOf(notify.getTotalFee().multiply(BigDecimal.valueOf(100)).intValue()));
        param.put("total_amt", String.valueOf(notify.getTotalFee().multiply(BigDecimal.valueOf(100)).intValue()));
        String sign = md5Sign(param, payMch.getMchKey(), REFUND_SIGN_ORDER);
        param.put("sign", sign);
        JSONObject resJson = sendJsonRequest(param, getBaseUrl() + "/commonRefund");
        log.info("订单id：{}, 富友支付退款调用结果：{}", notify.getId(), resJson);
        if (resJson == null) {
            throw new ValidateException("发起退款失败！");
        }
        String respCode = resJson.getString("result_code");
        if (!"000000".equals(respCode)) {
            throw new ValidateException(resJson.getString("result_msg"));
        }
        notify.setRefundStatus(RefundStatusEnum.REFUND_SUCCESS.getStatus());
        notify.setRefundTime(new Date());
    }

    // ==================== 部分退款 ====================
    /**
     * 部分退款
     */
    public static void partRefund(XhyPayLog payLog, TkPayNotify notify, TkPayMch payMch) {
        Map<String, String> param = new LinkedHashMap<>();
        param.put("version", "1.0");
        param.put("mchnt_cd", payMch.getMchId());
        param.put("term_id", "88888888");
        param.put("random_str", RandomUtil.randomString(32));
        param.put("order_type", "WECHAT");
        param.put("mchnt_order_no", orderSnPrefix + notify.getOutTradeNo());
        param.put("refund_order_no", orderSnPrefix + "PR" + payLog.getId());
        param.put("refund_amt", String.valueOf(payLog.getTotalFee().multiply(BigDecimal.valueOf(100)).intValue()));
        param.put("total_amt", String.valueOf(notify.getTotalFee().multiply(BigDecimal.valueOf(100)).intValue()));
        String sign = md5Sign(param, payMch.getMchKey(), REFUND_SIGN_ORDER);
        param.put("sign", sign);
        JSONObject resJson = sendJsonRequest(param, getBaseUrl() + "/commonRefund");
        log.info("订单id：{}, 富友支付部分退款调用结果：{}", notify.getId(), resJson);
        if (resJson == null) {
            throw new ValidateException("发起退款失败！");
        }
        String respCode = resJson.getString("result_code");
        if (!"000000".equals(respCode)) {
            throw new ValidateException(resJson.getString("result_msg"));
        }
        notify.setRefundStatus(RefundStatusEnum.REFUND_SUCCESS.getStatus());
        notify.setRefundTime(new Date());
    }

    // ==================== 内部工具方法 ====================
    /**
     * 发送JSON POST请求
     */
    private static JSONObject sendJsonRequest(Object body, String url) {
        String jsonStr = JSON.toJSONString(body);
        log.info("富友请求URL：{}，请求JSON：{}", url, jsonStr);
        String responseBody;
        try {
            responseBody = 
            // 支付网关必须带超时：否则网关不响应会把支付回调线程挂死
            HttpRequest.post(url).body(jsonStr).contentType("application/json").charset(StandardCharsets.UTF_8).timeout(HttpTimeout.SHORT_API_MS).execute().body();
        } catch (Exception e) {
            log.error("富友HTTP请求失败", e);
            return null;
        }
        log.info("富友返回原始报文：{}", responseBody);
        if (responseBody == null || responseBody.isEmpty()) {
            log.error("富友返回为空");
            return null;
        }
        try {
            return JSON.parseObject(responseBody);
        } catch (Exception e) {
            log.error("富友返回JSON解析失败：{}", responseBody, e);
            return null;
        }
    }
}
