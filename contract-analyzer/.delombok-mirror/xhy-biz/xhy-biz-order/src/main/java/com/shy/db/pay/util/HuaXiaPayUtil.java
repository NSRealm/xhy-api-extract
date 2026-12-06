package com.shy.db.pay.util;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.shy.common.util.HttpTimeout;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.kayak.enve.EnvApplication;
import com.kayak.sign.*;
import com.shy.common.util.JsonUtils;
import com.shy.common.util.UUIDGen;
import com.shy.db.entity.TkPayNotify;
import com.shy.db.entity.XhyPayLog;
import com.shy.db.enums.RefundStatusEnum;
import com.shy.db.pay.util.huaXiaBank.*;
import org.springframework.http.ResponseEntity;
import java.io.File;
import java.io.File;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.util.Date;
import java.util.Objects;

/**
 * @author lxl
 * @Description
 * @createTime 2023年11月02日 16:01:00
 */
public class HuaXiaPayUtil {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(HuaXiaPayUtil.class);
    public static String url_test = "https://payprod.95577.com.cn/trans/OPC103040202000100002800";
    public static String url_prod = "https://pay.hxb.com.cn/trans/OPC103040202000100002800";
    public static String url_refund = "https://pay.hxb.com.cn/trans/OPC103040202000100002900";
    public static String skey = "/opt/huaXiaBank/jssyyxh.jks";
    public static String hxkey = "/opt/huaXiaBank/zhzfpro.cer";
    public static String password = "REDACTED";

    //本地调试使用这种方式读取证书文件
//    static {
//        skey = Objects.requireNonNull(HuaXiaPayUtil.class.getClassLoader().getResource("huaXiaBank/prod/jssyyxh.jks")).getPath();
//        hxkey = Objects.requireNonNull(HuaXiaPayUtil.class.getClassLoader().getResource("huaXiaBank/prod/zhzfpro.cer")).getPath();
//    }
    public static String sign(String body) {
        try {
            return SignVer.signJson(body, skey, password);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return "";
        }
    }

    public static JSONObject pay(String openId, BigDecimal fee, String notifyUrl, String outTradeNo, String title) {
        title = title.replace("=", "").replace("+", "").replace("-", "");
        HuaXiaWxPayRequest request = new HuaXiaWxPayRequest();
        request.setAmount(fee.doubleValue());
        request.setSubject(title);
        request.setMerchantNo("304301086410007");
        request.setSubAppid("wx52b66a53e4576a56");
        request.setSubOpenId(openId);
        request.setOrderNo(outTradeNo);
        request.setNotifyUrl(notifyUrl);
        String envelope = makeEnvelope(request);
        log.info("=========huaXia makeEnvelope 结果(前200):{}", StrUtil.sub(envelope, 0, 200));
        ResponseEntity<BizResponse> post = sendRequest(envelope, JsonUtils.objectToJson(request), url_prod);
        log.info("=========huaXiaPost raw body:{}", post.getBody());
        if (post.getBody() == null) {
            log.info("=========huaXiaPost:{}", post);
            throw new ValidateException("发起支付失败！");
        }
        JSONObject decryptBody = decryptBody(post.getBody().getBody());
        JSONObject wxPayInfo = decryptBody.getJSONObject("wxPayInfo");
        if (wxPayInfo == null) {
            log.info("=========huaXia decryptBody:{}", decryptBody);
            throw new ValidateException("发起支付失败！");
        }
        return wxPayInfo;
    }

    private static ResponseEntity<BizResponse> sendRequest(String envelope, String requestBody, String url) {
        BizRequest bizRequest = new BizRequest();
        bizRequest.setBody(envelope);
        bizRequest.setSignature(sign(requestBody));
        String responseStr = 
        // 银行支付网关必须带超时：对方不响应时不能无限挂住调用线程
        HttpUtil.createPost(url).header("Content-Type", "application/json;charset=UTF-8").body(JsonUtils.objectToJson(bizRequest)).timeout(HttpTimeout.SHORT_API_MS).execute().body();
        log.info("=========huaXia 银行原始响应 responseStr(前500):{}", StrUtil.sub(responseStr, 0, 500));
        if (StrUtil.isBlank(responseStr)) {
            return ResponseEntity.ok(null);
        }
        return ResponseEntity.ok(JSON.parseObject(responseStr, BizResponse.class));
    }

    public static JSONObject decryptBody(String body) {
        log.info("=========huaXia decryptBody 原始响应 body(前200):{}", StrUtil.sub(body, 0, 200));
        EnvApplication envApplication = new EnvApplication();
        byte[] decryption = envApplication.openEnvelope(skey, password, body);
        if (decryption == null) {
            throw new ValidateException("华夏银行响应解密失败");
        }
        String s = new String(decryption, StandardCharsets.UTF_8);
        log.info("=========huaXia decry:{}", s);
        return JSON.parseObject(s);
    }

    private static String makeEnvelope(HuaXiaApiRequest bizRequest) {
        EnvApplication envApplication = new EnvApplication();
        String cert = envApplication.getCert(hxkey);
        log.info("=========huaXia getCert(hxkey) 结果(前200):{}", StrUtil.sub(cert, 0, 200));
        String envelope = envApplication.makeEnvelope(cert, KKAES2.AES, JsonUtils.objectToJson(bizRequest).getBytes(StandardCharsets.UTF_8));
        log.info("=========huaXia makeEnvelope 结果(前200):{}", StrUtil.sub(envelope, 0, 200));
        return envelope;
    }

    public static boolean verifyJson(String digest, String signed) throws Exception {
        digest = SerialUtils.fromJson(digest);
        String publicKey = CertUtil.getPublicKey(hxkey, password);
        try {
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            byte[] encodedKey = Base64.decode(publicKey);
            PublicKey pubKey = keyFactory.generatePublic(new X509EncodedKeySpec(encodedKey));
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initVerify(pubKey);
            signature.update(digest.getBytes(StandardCharsets.UTF_8));
            return signature.verify(Base64.decode(signed));
        } catch (Exception var9) {
            var9.printStackTrace();
            return false;
        }
    }

    public static BizRequest fail() {
        BizRequest request = new BizRequest();
        JSONObject json = new JSONObject();
        json.put("status", "FAIL");
        request.setBody(json.toJSONString());
        request.setSignature(sign(request.getBody()));
        return request;
    }

    public static Object success() {
        BizRequest request = new BizRequest();
        JSONObject json = new JSONObject();
        json.put("status", "SUCCESS");
        request.setBody(json.toJSONString());
        request.setSignature(sign(request.getBody()));
        return request;
    }

    public static void refund(TkPayNotify notify) {
        HuaXiaRefundRequest refundRequest = new HuaXiaRefundRequest();
        refundRequest.setMerchantNo("304301086410007");
        refundRequest.setRefundOrderNo(UUIDGen.getUUID());
        refundRequest.setAmount(notify.getTotalFee().toString());
        refundRequest.setOrgPcsDate(DateUtil.format(notify.getPayTime(), "yyyyMMdd"));
        refundRequest.setOrigOrderNo(notify.getOutTradeNo());
        ResponseEntity<BizResponse> post = sendRequest(makeEnvelope(refundRequest), JsonUtils.objectToJson(refundRequest), url_refund);
        if (post.getBody() == null) {
            // 华夏退款既没有回调、也没有退款查询接口：请求无响应时必须抛出，
            // 否则上层会把订单置为「退款中」并永久卡住（用户以为在退、实际没退）。
            log.error("=========华夏银行退款请求无响应：{}", post);
            throw new ValidateException("华夏银行退款请求无响应，请稍后重试！");
        }
        JSONObject decryptBody = decryptBody(post.getBody().getBody());
        log.info("========华夏银行退款：{}", decryptBody);
        String respCode = decryptBody.getString("respCode");
        if ("000000".equals(respCode)) {
            notify.setRefundStatus(RefundStatusEnum.REFUND_SUCCESS.getStatus());
            notify.setRefundTime(new Date());
        } else {
            throw new ValidateException(decryptBody.getString("respMsg"));
        }
    }

    public static void partRefund(XhyPayLog payLog, TkPayNotify notify) {
        HuaXiaRefundRequest refundRequest = new HuaXiaRefundRequest();
        refundRequest.setMerchantNo("304301086410007");
        refundRequest.setRefundOrderNo(UUIDGen.getUUID());
        refundRequest.setAmount(payLog.getTotalFee().toString());
        refundRequest.setOrgPcsDate(DateUtil.format(notify.getPayTime(), "yyyyMMdd"));
        refundRequest.setOrigOrderNo(notify.getOutTradeNo());
        ResponseEntity<BizResponse> post = sendRequest(makeEnvelope(refundRequest), JsonUtils.objectToJson(refundRequest), url_refund);
        if (post.getBody() == null) {
            // 同上：部分退款也没有回调通道，无响应必须抛出，让调用方（部分退款入口）回滚流水并提示重试
            log.error("=========华夏银行部分退款请求无响应：{}", post);
            throw new ValidateException("华夏银行退款请求无响应，请稍后重试！");
        }
        JSONObject decryptBody = decryptBody(post.getBody().getBody());
        log.info("========华夏银行退款：{}", decryptBody);
        String respCode = decryptBody.getString("respCode");
        if ("000000".equals(respCode)) {
            notify.setRefundStatus(RefundStatusEnum.REFUND_SUCCESS.getStatus());
            notify.setRefundTime(new Date());
        } else {
            // 渠道明确失败：原实现静默忽略，会导致部分退款流水一直停在「待退款」且无回调可纠正
            throw new ValidateException(decryptBody.getString("respMsg"));
        }
    }
}
