package com.shy.db.pay.util;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.NumberUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.huifu.bspay.sdk.opps.client.BasePayClient;
import com.huifu.bspay.sdk.opps.core.BasePay;
import com.huifu.bspay.sdk.opps.core.config.MerConfig;
import com.huifu.bspay.sdk.opps.core.exception.BasePayException;
import com.huifu.bspay.sdk.opps.core.request.V2TradePaymentJspayRequest;
import com.huifu.bspay.sdk.opps.core.request.V2TradePaymentScanpayRefundRequest;
import com.huifu.bspay.sdk.opps.core.utils.DateTools;
import com.shy.db.entity.TkPayNotify;
import com.shy.db.entity.XhyPayLog;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Map;

/**
 * 文档地址 https://paas.huifu.com/partners/guide#/zffssm/guide_zffssm_wxxcx
 * @author lxl
 * @Description 汇付天下支付工具类
 * @createTime 2024年08月13日 18:40:00
 */
public class HfPayUtil {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(HfPayUtil.class);

    public static MerConfig getMerchantConfig() {
        /** debug 模式，开启后有详细的日志
         */
        BasePay.debug = false;
        /**
         * prodMode 模式，默认为生产模式，false可以使用集成测试环境
         */
        BasePay.prodMode = "prod";
        /**
         * 单商户模式
         */
        MerConfig merConfig = new MerConfig();
        merConfig.setProcutId("XLSISV");
        merConfig.setSysId("6666000152275888");
        merConfig.setRsaPrivateKey("REDACTED");
        merConfig.setRsaPublicKey("MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAwIIGpAyMABONRQjrUSqn6iF0ocuRvNOWsi9jx+JsrqDa6HDeUW4w5NMj5bc+G57QJ950w6Oe708zOHMttmiKa2IGf1vU3PXDh652b2glh+4ogYRF7YETdKACcDFvlfVumS8FmASwoUhI85/ZGDxwKi7VGUBF8Nh81YKn2Fzp9JMYcmsmjwiHly6pH1xxOGZQR4zapRAcaczOCINa2nJrftySLz6DTqrSrlVXhUE+n5LopF4RnFoy27cylacuHTG1uabZucPtu+OsqpPQG+52gZFx/X3PRCwAkPrSgt4KI1Lmz0AW1GqdBlvVhlj6R668/SUB642UGkU2UiLHp5N7/QIDAQAB");
        return merConfig;
    }

    static {
        try {
            BasePay.initWithMerConfig(getMerchantConfig());
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    /**
     * 使用汇付RSA公钥验签
     * @param data 待签名字符串
     * @return 验签结果
     * @throws Exception
     */
    public static boolean verify(String data, String sign) {
        // Base64 --> Key
        try {
            byte[] bytes = Base64.getDecoder().decode(getMerchantConfig().getRsaPublicKey());
            X509EncodedKeySpec keySpec = new X509EncodedKeySpec(bytes);
            KeyFactory keyFactory;
            keyFactory = KeyFactory.getInstance("RSA");
            PublicKey publicKey = keyFactory.generatePublic(keySpec);
            // verify
            Signature signature = Signature.getInstance("SHA256WithRSA");
            signature.initVerify(publicKey);
            signature.update(data.getBytes(StandardCharsets.UTF_8));
            return signature.verify(Base64.getDecoder().decode(sign));
        } catch (Exception e) {
            log.error("Exception", e);
            return false;
        }
    }

    public static JSONObject prePay(BigDecimal fee, String desc, String mchId, String notifyUrl, String appId, String openId, String outTradeNo, Integer notifyId) {
        // 2. 组装交易参数
        V2TradePaymentJspayRequest request = new V2TradePaymentJspayRequest();
        //请求日期
        request.setReqDate(DateTools.getCurrentDateYYYYMMDD());
        //请求流水号（保证唯一）
        request.setReqSeqId(outTradeNo);
        //交易金额（单位元）
        request.setTransAmt(NumberUtil.decimalFormat("0.00", fee));
        //商品描述
        request.setGoodsDesc(desc);
        request.setTradeType("T_MINIAPP");
        //商户id
        request.setHuifuId(mchId);
        // 3.拓展参数 (可选)
        // 该笔交易的异步通知地址（http/https异步通知地址，必须以virgo://开头）
        request.addExtendInfo("notify_url", "virgo://" + notifyUrl);
        JSONObject wxData = new JSONObject();
        wxData.put("sub_appid", appId);
        wxData.put("openid", openId);
        wxData.put("attach", notifyId.toString());
        request.addExtendInfo("wx_data", wxData);
        // 3. 发起API调用
        Map<String, Object> response;
        try {
            response = BasePayClient.request(request);
            Object payInfo = response.get("pay_info");
            if (payInfo == null) {
                log.error("hf发起支付失败：{}", response);
                return new JSONObject();
            }
            return JSON.parseObject(payInfo.toString());
        } catch (BasePayException | IllegalAccessException e) {
            log.error(e.getMessage(), e);
            return new JSONObject();
        }
    }

    public static void refund(TkPayNotify notify, String mchId, String notifyUrl) {
        V2TradePaymentScanpayRefundRequest refundRequest = new V2TradePaymentScanpayRefundRequest();
        //请求日期
        refundRequest.setReqDate(DateTools.getCurrentDateYYYYMMDD());
        //请求流水号（保证唯一）
        refundRequest.setReqSeqId(notify.getOutTradeNo());
        refundRequest.setHuifuId(mchId);
        refundRequest.setOrdAmt(notify.getTotalFee().toString());
        refundRequest.setOrgReqDate(DateUtil.format(notify.getCreateTime(), "yyyyMMdd"));
        refundRequest.addExtendInfo("org_req_seq_id", notify.getOutTradeNo());
        refundRequest.addExtendInfo("notify_url", notifyUrl);
        Map<String, Object> response;
        try {
            response = BasePayClient.request(refundRequest);
            if ("F".equals(response.get("trans_stat"))) {
                throw new ValidateException(response.get("resp_desc").toString());
            }
        } catch (BasePayException | IllegalAccessException e) {
            log.error(e.getMessage(), e);
        }
    }

    public static void partRefund(XhyPayLog payLog, TkPayNotify notify, String mchId, String notifyUrl) {
        V2TradePaymentScanpayRefundRequest refundRequest = new V2TradePaymentScanpayRefundRequest();
        //请求日期
        refundRequest.setReqDate(DateTools.getCurrentDateYYYYMMDD());
        //请求流水号（保证唯一）
        refundRequest.setReqSeqId(notify.getOutTradeNo());
        refundRequest.setHuifuId(mchId);
        refundRequest.setOrdAmt(payLog.getTotalFee().toString());
        refundRequest.setOrgReqDate(DateUtil.format(notify.getCreateTime(), "yyyyMMdd"));
        refundRequest.addExtendInfo("org_req_seq_id", notify.getOutTradeNo());
        refundRequest.addExtendInfo("notify_url", notifyUrl);
        Map<String, Object> response;
        try {
            response = BasePayClient.request(refundRequest);
            if ("F".equals(response.get("trans_stat"))) {
                throw new ValidateException(response.get("resp_desc").toString());
            }
        } catch (BasePayException | IllegalAccessException e) {
            log.error(e.getMessage(), e);
        }
    }
}
