package com.shy.qr.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import java.util.Base64;

/**
 * @author jwb
 * @date 2021/9/03 10:31 上午
 */
@Component
public final class DesUtils4Mnp {

    private static final Logger logger = LoggerFactory.getLogger(DesUtils4Mnp.class);

    /**
     * 加密方式
     */
    private final static String DES_CBC = "DES/CBC/PKCS5Padding";

    private final static String DES = "DES";
    /**
     * 编码
     */
    private final static String ENCODE = "UTF-8";
    /**
     * 8的倍数加密秘钥
     */
    private static String desKey = "VZ#gwwx8xqNZWe0i";

    private static final String IV_STR = "77kX1RCz";

    @Value("${anti.key:VZ#gwwx8xqNZWe0i}")
    private void setDesKey(String desKey) {
        DesUtils4Mnp.desKey = desKey;
    }

    public static String encrypt(String data) {
        byte[] bt;
        try {
            bt = encrypt(data.getBytes(ENCODE), desKey.getBytes(ENCODE));
        } catch (Exception ignored) {
            return null;
        }
        return Base64.getEncoder().encodeToString(bt);
    }

    public static String encrypt(String data, String key) {
        byte[] bt;
        try {
            bt = encrypt(data.getBytes(ENCODE), key.getBytes(ENCODE));
        } catch (Exception ignored) {
            return null;
        }
        return Base64.getEncoder().encodeToString(bt);
    }

    /**
     * DES加密
     *
     * @param data 加密数据
     * @return 返回加密后的数据
     */
    public static byte[] encrypt(byte[] data, byte[] key) {
        try {
            Cipher cipher = Cipher.getInstance(DES_CBC);
            SecretKey secretKey = SecretKeyFactory.getInstance(DES).generateSecret(new DESKeySpec(key));
            byte[] iv = IV_STR.getBytes(ENCODE);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, new IvParameterSpec(iv));
            return cipher.doFinal(data);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            return null;
        }
    }

    public static String decrypt(String data) {
        if (data == null) {
            return null;
        }
        try {
            byte[] buf = Base64.getDecoder().decode(data);
            byte[] bt;
            bt = decrypt(buf, desKey.getBytes(ENCODE));
            if (bt != null) {
                return new String(bt, ENCODE);
            } else {
                return null;
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            return null;
        }
    }

    public static String decrypt(String data, String key) {
        if (data == null) {
            return null;
        }
        byte[] buf = Base64.getDecoder().decode(data);
        byte[] bt;
        try {
            bt = decrypt(buf, key.getBytes(ENCODE));
            if (bt != null) {
                return new String(bt, ENCODE);
            } else {
                return null;
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    /**
     * DES解密
     *
     * @param data 解密数据
     * @return 返回解密后的数据
     */
    public static byte[] decrypt(byte[] data, byte[] key) {
        try {
            Cipher cipher = Cipher.getInstance(DES_CBC);
            byte[] iv = IV_STR.getBytes(ENCODE);
            cipher.init(Cipher.DECRYPT_MODE, SecretKeyFactory.getInstance(DES).generateSecret(new DESKeySpec(key)),
                    new IvParameterSpec(iv));
            return cipher.doFinal(data);
        } catch (Exception e) {
            logger.error(e.getMessage() + ",desKey:" + desKey, e);
            return null;
        }
    }
}
