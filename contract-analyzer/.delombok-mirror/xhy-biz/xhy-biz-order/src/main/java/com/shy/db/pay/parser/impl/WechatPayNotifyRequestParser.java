package com.shy.db.pay.parser.impl;

import com.github.binarywang.wxpay.bean.notify.WxPayOrderNotifyResult;
import com.github.binarywang.wxpay.bean.notify.WxPayRefundNotifyResult;
import com.github.binarywang.wxpay.bean.result.BaseWxPayResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.util.SignUtils;
import com.shy.common.prop.WxPayProperties;
import com.shy.db.entity.TkPayMch;
import com.shy.db.pay.bo.PayNotifyRequestBo;
import com.shy.db.pay.parser.PayNotifyRequestParser;
import com.shy.db.service.PayMchService;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * @author lxl
 * @Description 微信退款回调请求解析
 * @createTime 2023年12月06日 10:33:00
 */
@Component
public class WechatPayNotifyRequestParser implements PayNotifyRequestParser {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(WechatPayNotifyRequestParser.class);
    @Autowired
    private PayMchService payMchService;
    @Autowired
    private WxPayProperties wxPayProperties;

    @Override
    public PayNotifyRequestBo parse(HttpServletRequest request) throws IOException {
        String paramString = IOUtils.toString(request.getInputStream(), request.getCharacterEncoding());
        log.info("=====开始尝试----微信支付回调请求解析");
        WxPayOrderNotifyResult result = WxPayOrderNotifyResult.fromXML(paramString);
        // 回调接口对公网开放且不走登录，报文里的每个字段都可能被伪造：
        // 未通过验签的通知一律不采信，直接返回失败态让链路停下，避免被其它渠道解析器兜底后误处理
        if (!verifySign(result)) {
            log.error("微信支付回调验签失败，outTradeNo:{}，mchId:{}，subMchId:{}", result.getOutTradeNo(), result.getMchId(), result.getSubMchId());
            return PayNotifyRequestBo.builder().outTradeNo(result.getOutTradeNo()).transactionId(result.getTransactionId()).resultCode("SIGN_FAIL").type(1).build();
        }
        PayNotifyRequestBo requestBo = 
        // 回调金额单位是分，订单金额单位是元，这里统一换算成元交给上层核对
        PayNotifyRequestBo.builder().outTradeNo(result.getOutTradeNo()).notifyId(StringUtils.isNotBlank(result.getAttach()) ? Integer.parseInt(result.getAttach()) : null).transactionId(result.getTransactionId()).trueTotalFee(result.getTotalFee() == null ? null : BigDecimal.valueOf(result.getTotalFee()).multiply(BigDecimal.valueOf(0.01))).resultCode(result.getResultCode()).subOpenId(result.getSubOpenid()).type(1).build();
        log.info("=====回调的xml订单号为：{}=========", requestBo.getOutTradeNo());
        // 交易回调状态
        return requestBo;
    }

    /**
     * 校验微信支付回调签名。
     * 服务商模式下 sub_mch_id 才是商户平台登记的商户号，验签密钥取服务商 API 密钥；
     * 独立商户用自己配置的密钥。与下单、退款回调的取 key 口径保持一致。
     * 任一环节缺配置都按失败处理：宁可拒绝，也不在密钥缺失时放行。
     */
    private boolean verifySign(WxPayOrderNotifyResult result) {
        String mchId = StringUtils.isNotBlank(result.getSubMchId()) ? result.getSubMchId() : result.getMchId();
        if (StringUtils.isBlank(mchId)) {
            return false;
        }
        TkPayMch payMch = payMchService.getByMchId(mchId);
        if (payMch == null) {
            log.error("微信支付回调未找到商户配置，mchId:{}", mchId);
            return false;
        }
        String signKey = Objects.equals(payMch.getType(), 2) ? wxPayProperties.getMchKey() : payMch.getMchKey();
        if (StringUtils.isBlank(signKey)) {
            log.error("微信支付回调缺少验签密钥，mchId:{}，商户类型:{}", mchId, payMch.getType());
            return false;
        }
        // 微信只在成功通知里带签名，无签名的成功通知按伪造处理
        if (StringUtils.isBlank(result.getSign())) {
            return false;
        }
        String signType = StringUtils.defaultIfBlank(result.getSignType(), "MD5");
        return SignUtils.checkSign(result.toMap(), signType, signKey);
    }

    @Override
    public PayNotifyRequestBo parseRefund(HttpServletRequest request, String mchKey) throws IOException {
        String paramString = IOUtils.toString(request.getInputStream(), request.getCharacterEncoding());
        WxPayRefundNotifyResult notifyResult = BaseWxPayResult.fromXML(paramString, WxPayRefundNotifyResult.class);
        String mchId = notifyResult.getMchId();
        String subMchId = notifyResult.getSubMchId();
        if (StringUtils.isBlank(subMchId)) {
            TkPayMch payMch = payMchService.getByMchId(mchId);
            mchKey = payMch.getMchKey();
        }
        String outTradeNo;
        String outRefundNo;
        try {
            notifyResult = WxPayRefundNotifyResult.fromXML(paramString, mchKey);
            outTradeNo = notifyResult.getReqInfo().getOutTradeNo();
            outRefundNo = notifyResult.getReqInfo().getOutRefundNo();
        } catch (WxPayException e) {
            log.error("======解析微信退款回调失败", e);
            return null;
        }
        return PayNotifyRequestBo.builder().type(1).resultCode(notifyResult.getReturnCode()).outTradeNo(outTradeNo).outRefundNo(outRefundNo).build();
    }
}
