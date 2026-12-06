package com.shy.common.sms;

import cn.hutool.http.HttpRequest;
import com.shy.common.util.HttpTimeout;
import com.alibaba.fastjson.JSONObject;
import com.shy.common.enums.Constants;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.JsonUtils;
import com.shy.common.util.Md5Util;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import java.util.List;

/**
 * @see <a href="https://help.dahantc.com/docs/oss/1apkb3jmcqlm9.html">...</a>
 */
public class SMSUtil {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SMSUtil.class);
    private static final String ACCOUNT = "dh45799";
    private static final String PASSWORD = "REDACTED";
    public static String SIGN = Constants.SMS_SIGN;
    public static String BATCH_SUBMIT = "http://www.dh3t.com/json/sms/BatchSubmit";
    public static String SUBMIT = "http://www.dh3t.com/json/sms/SubmitWithSign";

    public static SMSResponse sendSms(String telephone, String content, String smsSign) {
        try {
            log.info("短信内容：{}", content);
            SmsRequest request = new SmsRequest();
            request.setAccount(ACCOUNT);
            request.setPassword(Md5Util.encoder32ByMd5(PASSWORD));
            request.setPhones(telephone);
            String sign = SIGN.equals(smsSign) || CommonUtil.isEmpty(smsSign) ? SIGN : smsSign;
            request.setSign(sign);
            if (!Constants.isProd()) {
                request.setCallbackurl("https://www.zhipingtech.net/admin/sms/dhNotify");
            }
            request.setContent(content);
            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Type", "application/json;charset=UTF-8");
            HttpEntity<SmsRequest> req = new HttpEntity<>(request, headers);
            // 短信通道必须带超时：原 HttpUtil.post 无超时入口，通道不响应会把通知线程挂死（线上"线程池被占满"的常见来源）
            String res = HttpRequest.post(SUBMIT).timeout(HttpTimeout.SHORT_API_MS).body(JsonUtils.objectToJson(request)).execute().body();
            if (res == null) {
                return null;
            }
            log.info("提交单条普通短信:{},响应：{}", telephone, res);
            return JSONObject.parseObject(res, SMSResponse.class);
        } catch (Exception e) {
            log.error("sendSMS异常", e);
        }
        return null;
    }

    public static SMSResponse batchSendSms(List<SmsSendData> smsSendData, String smsSign) {
        try {
            SmsRequest request = new SmsRequest();
            request.setAccount(ACCOUNT);
            request.setPassword(Md5Util.encoder32ByMd5(PASSWORD));
            request.setData(smsSendData);
            String sign = SIGN.equals(smsSign) || CommonUtil.isEmpty(smsSign) ? SIGN : smsSign;
            smsSendData.forEach(e -> {
                e.setSign(sign);
            });
            if (!Constants.isProd()) {
                request.setCallbackurl("https://www.zhipingtech.net/admin/sms/dhNotify");
            }
            String res = HttpRequest.post(BATCH_SUBMIT).timeout(HttpTimeout.SHORT_API_MS).body(JsonUtils.objectToJson(request)).execute().body();
            if (res == null) {
                return null;
            }
            log.info("批量提交短信响应：{}", res);
            return JSONObject.parseObject(res, SMSResponse.class);
        } catch (Exception e) {
            log.error("sendSMS异常", e);
        }
        return null;
    }
}
