package com.shy.common.util;

import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/12/8
 */
public class SHA1 {

    private static final Logger logger = LoggerFactory.getLogger(SHA1.class);

    public static String gen(String... arr) {
        if (StringUtils.isAnyEmpty(arr)) {
            throw new IllegalArgumentException("非法请求参数，有部分参数为空 : " + Arrays.toString(arr));
        } else {
            Arrays.sort(arr);
            StringBuilder sb = new StringBuilder();

            for (String a : arr) {
                sb.append(a);
            }

            return DigestUtils.sha1Hex(sb.toString());
        }
    }

    public static String genWithAmple(String... arr) {
        if (StringUtils.isAnyEmpty(arr)) {
            throw new IllegalArgumentException("非法请求参数，有部分参数为空 : " + Arrays.toString(arr));
        } else {
            Arrays.sort(arr);
            StringBuilder sb = new StringBuilder();

            for (int i = 0; i < arr.length; ++i) {
                String a = arr[i];
                sb.append(a);
                if (i != arr.length - 1) {
                    sb.append('&');
                }
            }
            return DigestUtils.sha1Hex(sb.toString());
        }
    }

    public static boolean checkSignature(String token, String timestamp, String nonce, String signature) {
        try {
            return SHA1.gen(token, timestamp, nonce).equals(signature);
        } catch (Exception var5) {
            logger.error("Checking signature failed, and the reason is :" + var5.getMessage());
            return false;
        }
    }
}
