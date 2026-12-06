package com.shy.db.pay.parser.impl;

import com.alibaba.fastjson.JSONObject;
import com.shy.db.pay.util.HuaXiaPayUtil;
import com.shy.db.pay.bo.PayNotifyRequestBo;
import com.shy.db.pay.parser.PayNotifyRequestParser;
import org.springframework.stereotype.Component;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Map;

/**
 * @author lxl
 * @Description 微信支付(华夏银行)回调请求解析
 * @createTime 2023年12月06日 10:33:00
 */
@Component
public class HuaXiaPayNotifyRequestParser implements PayNotifyRequestParser {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(HuaXiaPayNotifyRequestParser.class);

    @Override
    public PayNotifyRequestBo parse(HttpServletRequest request) throws IOException {
        log.info("=====开始尝试----微信支付(华夏银行)回调请求解析");
        Map<String, String> requestData = getRequestData(request);
        log.info("=====json:{}", requestData);
        if (!requestData.containsKey("body")) {
            return null;
        }
        String bodies = requestData.get("body");
        JSONObject decryptBody = HuaXiaPayUtil.decryptBody(bodies);
        log.info("=====开始尝试----华夏银行回调请求解析结果：{}", decryptBody);
        return 
        //100-支付成功
        PayNotifyRequestBo.builder().type(3).transactionId(decryptBody.getString("tradeNo")).outTradeNo(decryptBody.getString("orderNo")).trueTotalFee(new BigDecimal(decryptBody.getString("amount"))).resultCode(decryptBody.getString("status")).subOpenId(decryptBody.getString("subOpenId")).build();
    }

    @Override
    public PayNotifyRequestBo parseRefund(HttpServletRequest request, String mchKey) throws IOException {
        return null;
    }
}
