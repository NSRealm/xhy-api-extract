package com.shy.db.pay.util;

import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.http.HttpRequest;
import com.shy.common.util.HttpTimeout;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.shy.common.util.Md5Util;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TkPayMch;
import com.shy.db.entity.TkPayNotify;
import com.shy.db.entity.XhyPayLog;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * @author lxl
 * @Description 移领支付
 * @createTime 2024年08月15日 17:32:00
 */
public class YiLingPayUtil {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(YiLingPayUtil.class);

    public static Object getPayResult(String openId, BigDecimal fee, String outTradeNo, TkPayMch payMch, String notifyUrl) {
        Map<String, String> param = new HashMap<>();
        param.put("version", "2.0");
        param.put("service", "pay.weixin.jspay");
        param.put("merchant_num", payMch.getMchId());
        param.put("total_fee", fee.toString());
        param.put("is_minipg", "1");
        param.put("external_num", outTradeNo);
        param.put("outTradeNo", outTradeNo);
        param.put("terminal_unique_no", "shy");
        param.put("cashier_num", "秘书处");
        param.put("sub_appid", payMch.getAppid());
        param.put("client_type", "miniprogram");
        param.put("sub_openid", openId);
        param.put("notify_url", notifyUrl);
        String res = sendRequest(payMch, param);
        JSONObject jsonObject = JSON.parseObject(res);
        JSONObject payInfo = jsonObject.getJSONObject("pay_info");
        if (payInfo == null) {
            log.error("支付返回res: {}", res);
            return ResponseUtil.fail(456, "支付发起失败，请检查支付配置是否正确！");
        }
        return ResponseUtil.ok(payInfo);
    }

    public static String getRefundResult(TkPayNotify notify, TkPayMch payMch, String notifyUrlThird) {
        Map<String, String> param = new HashMap<>();
        param.put("version", "2.0");
        param.put("service", "unipay.acquire.refund");
        param.put("merchant_num", payMch.getMchId());
        param.put("trace_num", notify.getTransactionId());
        param.put("external_num", notify.getOutTradeNo());
        param.put("refund_amount", notify.getTotalFee().toString());
        param.put("is_minipg", "1");
        param.put("notify_url", notifyUrlThird);
        param.put("terminal_unique_no", "shy");
        String res = sendRequest(payMch, param);
        log.info("订单id：{}, 移领支付退款调用结果：{}", notify.getId(), res);
        JSONObject obj = JSON.parseObject(res);
        if (obj == null) {
            throw new ValidateException("发起退款失败！");
        }
        if ("FAIL".equals(obj.getString("result_code"))) {
            throw new ValidateException(obj.getString("result_msg"));
        }
        return obj.getString("refund_id");
    }

    public static String getPartRefundResult(XhyPayLog payLog, TkPayNotify notify, TkPayMch payMch, String notifyUrlThird) {
        Map<String, String> param = new HashMap<>();
        param.put("version", "2.0");
        param.put("service", "unipay.acquire.refund");
        param.put("merchant_num", payMch.getMchId());
        param.put("trace_num", notify.getTransactionId());
        param.put("external_num", notify.getOutTradeNo());
        param.put("refund_amount", payLog.getTotalFee().toString());
        param.put("is_minipg", "1");
        param.put("notify_url", notifyUrlThird);
        param.put("terminal_unique_no", "shy");
        String res = sendRequest(payMch, param);
        log.info("订单id：{}, 移领支付退款调用结果：{}", notify.getId(), res);
        JSONObject obj = JSON.parseObject(res);
        if (obj == null) {
            throw new ValidateException("发起退款失败！");
        }
        if ("FAIL".equals(obj.getString("result_code"))) {
            throw new ValidateException(obj.getString("result_msg"));
        }
        return obj.getString("refund_id");
    }

    private static String sendRequest(TkPayMch payMch, Map<String, String> param) {
        Map<String, String> paraFilter = Md5Util.paraFilter(param);
        String linkString = Md5Util.createLinkString(paraFilter, "");
        linkString = linkString + "&key=" + payMch.getMchKey();
        String sign = Md5Util.encoder32ByMd5(linkString).toUpperCase();
        paraFilter.put("sign", sign);
        // 支付网关必须带超时：否则网关不响应会把支付回调线程挂死
        return HttpRequest.post("https://mapi.020leader.com/").timeout(HttpTimeout.SHORT_API_MS).formStr(paraFilter).execute().body();
    }
}
