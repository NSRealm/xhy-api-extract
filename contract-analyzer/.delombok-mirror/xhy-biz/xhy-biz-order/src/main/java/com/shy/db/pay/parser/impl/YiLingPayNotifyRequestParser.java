package com.shy.db.pay.parser.impl;

import com.shy.common.enums.Constants;
import com.shy.common.util.Md5Util;
import com.shy.common.util.RedisUtil;
import com.shy.db.entity.TkPayMch;
import com.shy.db.pay.bo.PayNotifyRequestBo;
import com.shy.db.pay.parser.PayNotifyRequestParser;
import com.shy.db.service.PayMchService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description 微信支付(移领)回调请求解析
 * @createTime 2023年12月06日 10:33:00
 */
@Component
public class YiLingPayNotifyRequestParser implements PayNotifyRequestParser {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(YiLingPayNotifyRequestParser.class);
    @Autowired
    private PayMchService payMchService;
    @Autowired
    private RedisUtil redisUtil;

    @Override
    public PayNotifyRequestBo parse(HttpServletRequest request) throws IOException {
        log.info("=====开始尝试----微信支付(移领)回调请求解析");
        Map<String, String> params = getRequestData(request);
        ;
        String outTradeNo = params.get("external_num");
        if (outTradeNo == null) {
            return null;
        }
        String transactionId = params.get("trace_num");
        String fee = params.get("total_fee");
        return PayNotifyRequestBo.builder().outTradeNo(outTradeNo).transactionId(transactionId).resultCode(params.get("result_code")).trueTotalFee(new BigDecimal(fee)).type(2).build();
    }

    @Override
    public PayNotifyRequestBo parseRefund(HttpServletRequest request, String mchKey) {
        Map<String, String> params = getRequestData(request);
        String mchId = params.get("merchant_num");
        if (StringUtils.isBlank(mchId)) {
            return null;
        }
        TkPayMch payMch = payMchService.getByMchId(mchId);
        if (payMch == null) {
            log.error("退款回调未找到商户信息，mchId:{}", mchId);
            return null;
        }
        //回调参数中的空格被转码成了+号，需要替换回来
        params = params.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().replace("+", " ")));
        Map<String, String> paraFilter = Md5Util.paraFilter(params);
        String linkString = Md5Util.createLinkString(paraFilter, "");
        linkString = linkString + "&key=" + payMch.getMchKey();
        String sign = Md5Util.encoder32ByMd5(linkString).toUpperCase();
        if (!sign.equalsIgnoreCase(params.get("sign"))) {
            log.error("退款回调验签失败，请求签名：{}，生成签名：{}", params.get("sign"), sign);
            return null;
        }
        String refundId = params.get("trace_num");
        Object outTradeNoObj = redisUtil.get(Constants.THIRD_REFUND_ID + refundId);
        if (outTradeNoObj == null || StringUtils.isBlank(outTradeNoObj.toString())) {
            // 发起退款时写入的「渠道退款号 → 我方订单号」关联失效（过期/Redis 丢失）时，
            // 退回用回调自带的商户订单号（external_num）兜底，避免直接丢弃回执导致订单永久停在「退款中」。
            // 兜底值若查不到订单，仍走原有失败路径（上层记 error 并回执失败），不会比原行为更差。
            String externalNum = params.get("external_num");
            if (StringUtils.isBlank(externalNum)) {
                log.error("退款回调未找到订单号！refundId：{}", refundId);
                return null;
            }
            log.warn("退款回调 Redis 关联已失效，改用回调订单号兜底，refundId：{}，external_num：{}", refundId, externalNum);
            outTradeNoObj = externalNum;
        }
        redisUtil.del(Constants.THIRD_REFUND_ID + refundId);
        String outTradeNo = outTradeNoObj.toString();
        return PayNotifyRequestBo.builder().type(2).resultCode(params.get("result_code")).outTradeNo(outTradeNo).build();
    }
}
