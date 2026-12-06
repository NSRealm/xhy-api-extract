package com.shy.common.util;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.Base64.Encoder;

public class Md5Util {

    private static final Logger logger = LoggerFactory.getLogger(Md5Util.class);

    public static void main(String[] args) throws NoSuchAlgorithmException {
        System.out.println(encoderByMd5("zwb18070038420"));
    }

    /**
     * 利用MD5进行加密
     */
    public static String encoderByMd5(String str) throws NoSuchAlgorithmException {
        //确定计算方法
        MessageDigest md5 = MessageDigest.getInstance("MD5");
        Encoder base64en = Base64.getEncoder();
        //加密后的字符串
        return base64en.encodeToString(md5.digest(str.getBytes(StandardCharsets.UTF_8)));
    }

    public static String encoder32ByMd5(String str) {
        MessageDigest md5;
        try {
            md5 = MessageDigest.getInstance("MD5");
            byte[] digest = md5.digest(str.getBytes(StandardCharsets.UTF_8));
            StringBuilder buf = new StringBuilder();
            int i;
            for (byte b : digest) {
                i = b;
                if (i < 0) {
                    i += 256;
                }
                if (i < 16) {
                    buf.append("0");
                }
                buf.append(Integer.toHexString(i));
            }
            return buf.toString();
        } catch (NoSuchAlgorithmException e) {
            logger.error(e.getMessage(), e);
        }
        return "";
    }

    /**
     * 除去数组中的空值和签名参数
     *
     * @param sArray 签名参数组
     * @return 去掉空值与签名参数后的新签名参数组
     */
    public static Map<String, String> paraFilter(Map<String, String> sArray) {
        Map<String, String> result = new HashMap<>(8);

        if (sArray == null || sArray.size() <= 0) {
            return result;
        }

        for (String key : sArray.keySet()) {
            String value = sArray.get(key);
            if (value == null || "".equals(value) || "sign".equalsIgnoreCase(key)
                    || "sign_type".equalsIgnoreCase(key)) {
                continue;
            }
            result.put(key, value);
        }

        return result;
    }

    /**
     * 把数组所有元素排序，并按照“参数=参数值”的模式用“&”字符拼接成字符串
     *
     * @param params       需要排序并参与字符拼接的参数组
     * @param ignorePrefix
     * @return 拼接后字符串
     */
    public static String createLinkString(Map<String, String> params, String ignorePrefix) {
        List<String> keys = new ArrayList<>(params.keySet());
        Collections.sort(keys);

        StringBuilder linkString = new StringBuilder();

        for (int i = 0; i < keys.size(); i++) {
            String key = keys.get(i);
            if (StringUtils.isNotBlank(ignorePrefix) && key.startsWith(ignorePrefix)) {
                continue;
            }
            String value = params.get(key);
            //拼接时，不包括最后一个&字符
            if (i == keys.size() - 1) {
                linkString.append(key).append("=").append(value);
            } else {
                linkString.append(key).append("=").append(value).append("&");
            }
        }

        return linkString.toString();
    }

}
