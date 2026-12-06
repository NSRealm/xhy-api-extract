package com.shy.common.util;

import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.AlgorithmParameters;
import java.security.Security;
import java.util.Arrays;
import java.util.Base64;

/**
 * @author jwb
 * @date 2020/5/21 3:02 下午
 */
public class WXUtils {

    private static final Logger logger = LoggerFactory.getLogger(WXUtils.class);

    private static final String AUTH_URL = "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code";

    private static final String GET_USER_PHONE_NUMBER = "https://api.weixin.qq.com/wxa/business/getuserphonenumber?access_token=%s";

    private static final int WX_AUTH_TIMEOUT = 10000;

    public static JSONObject getUserInfo(String encryptedData, String sessionKey, String iv) {
        String result = null;
        // 被加密的数据
        byte[] dataByte = Base64.getDecoder().decode(encryptedData);
        // 加密秘钥
        byte[] keyByte = Base64.getDecoder().decode(sessionKey);
        // 偏移量
        byte[] ivByte = Base64.getDecoder().decode(iv);
        try {
            // 如果密钥不足16位，那么就补足. 这个if 中的内容很重要
            int base = 16;
            if (keyByte.length % base != 0) {
                int groups = keyByte.length / base + 1;
                byte[] temp = new byte[groups * base];
                Arrays.fill(temp, (byte) 0);
                System.arraycopy(keyByte, 0, temp, 0, keyByte.length);
                keyByte = temp;
            }
            // 初始化
            Security.addProvider(new BouncyCastleProvider());
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS7Padding", "BC");
            SecretKeySpec spec = new SecretKeySpec(keyByte, "AES");
            AlgorithmParameters parameters = AlgorithmParameters.getInstance("AES");
            parameters.init(new IvParameterSpec(ivByte));
            // 初始化
            cipher.init(Cipher.DECRYPT_MODE, spec, parameters);
            byte[] resultByte = cipher.doFinal(dataByte);
            if (null != resultByte && resultByte.length > 0) {
                result = new String(resultByte, StandardCharsets.UTF_8);
            }
        } catch (Exception e) {
            logger.error("encryptedData:{},sessionKey:{},iv:{}", encryptedData, sessionKey, iv);
            logger.error(e.getMessage(), e);
        }
        logger.info("=======根据加密数据获取手机号结果：{}", result);

        if (result != null) {
            return JSON.parseObject(result);
        }
        return null;
    }

    public static String getOpenId(String appId, String secret, String jsCode) {
        int retry = 3;
        RuntimeException lastException = null;
        for (int i = 0; i < retry; i++) {
            // 请求获取微信openid
            String url = String.format(AUTH_URL, appId, secret, jsCode);

            try {
                return HttpUtil.createGet(url).timeout(WX_AUTH_TIMEOUT).execute().body();
            } catch (RuntimeException e) {
                lastException = e;
                if (i == 2) {
                    logger.error("获取openId失败，重试耗尽，attempt:{}, appId:{}", 3, appId, e);
                }
            }
        }
        throw lastException;
    }

    public static String getPhoneNumber(String code, String appid, String secret, WxQrCodeUtil qrCodeUtil) {
        String accessToken = qrCodeUtil.getAccessToken(appid, secret);
        JSONObject body = new JSONObject();
        body.put("code", code);

        // 获取手机号同样补超时（原 HttpUtil.post 无超时入口，微信不响应会挂住调用线程）
        String res = HttpRequest.post(String.format(GET_USER_PHONE_NUMBER, accessToken))
                .timeout(HttpTimeout.SHORT_API_MS).body(body.toJSONString()).execute().body();

        if (res == null) {
            throw new ValidateException("获取用户授权手机号失败！");
        }
        JSONObject result = JSONObject.parseObject(res);
        if (result.getInteger("errcode") != 0) {
            throw new ValidateException(result.getString("errmsg"));
        }

        return result.getJSONObject("phone_info").getString("phoneNumber");
    }

}
