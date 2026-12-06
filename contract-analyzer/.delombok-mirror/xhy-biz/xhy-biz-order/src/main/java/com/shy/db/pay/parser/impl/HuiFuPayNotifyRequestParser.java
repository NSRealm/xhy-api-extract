package com.shy.db.pay.parser.impl;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.shy.db.pay.util.HfPayUtil;
import com.shy.db.pay.bo.PayNotifyRequestBo;
import com.shy.db.pay.parser.PayNotifyRequestParser;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * @author lxl
 * @Description 微信支付(汇付天下)回调请求解析
 * @createTime 2023年12月06日 10:33:00
 */
@Component
public class HuiFuPayNotifyRequestParser implements PayNotifyRequestParser {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(HuiFuPayNotifyRequestParser.class);

    @Override
    public PayNotifyRequestBo parse(HttpServletRequest request) throws IOException {
        log.info("=====开始尝试----微信支付(汇付天下)回调请求解析");
        Map<String, String> paramMap = getRequestData(request);
        log.info("=====汇付天下回调参数:{}", paramMap);
        if (!paramMap.containsKey("resp_data")) {
            return null;
        }
        String decryptBody = paramMap.get("resp_data");
        String sign = paramMap.get("sign");
        boolean verify = HfPayUtil.verify(decryptBody, sign);
        if (!verify) {
            log.error("=====汇付天下回调验签失败");
        }
        JSONObject response = JSON.parseObject(decryptBody);
        JSONObject wxResponse = response.getJSONObject("wx_response");
        return PayNotifyRequestBo.builder().type(1).transactionId(response.getString("out_trans_id")).outTradeNo(response.getString("req_seq_id")).trueTotalFee(new BigDecimal(response.getString("trans_amt"))).resultCode(verify && "S".equals(response.getString("trans_stat")) ? "SUCCESS" : "FAIL").subOpenId(wxResponse.getString("sub_openid")).notifyId(wxResponse.getInteger("attach")).build();
    }

    @Override
    public PayNotifyRequestBo parseRefund(HttpServletRequest request, String mchKey) throws IOException {
        Map<String, String> paramMap = getRequestData(request);
        String respCode = paramMap.get("resp_code");
        if (StringUtils.isBlank(respCode)) {
            return null;
        }
        String respData = paramMap.get("resp_data");
        if (StringUtils.isBlank(respData)) {
            return null;
        }
        boolean verify = HfPayUtil.verify(respData, paramMap.get("sign"));
        if (!verify) {
            log.error("=====汇付天下退款回调验签失败");
        }
        JSONObject data = JSON.parseObject(respData);
        String outTradeNo = data.getString("req_seq_id");
        return PayNotifyRequestBo.builder().resultCode(verify && "00000000".equals(respCode) ? "SUCCESS" : "FAIL").type(1).outTradeNo(outTradeNo).build();
    }
}
