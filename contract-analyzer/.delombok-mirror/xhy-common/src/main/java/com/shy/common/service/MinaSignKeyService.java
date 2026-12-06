package com.shy.common.service;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.prop.RequestSignProperties;
import com.shy.common.vo.MinaSignSecretKeyVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;

/**
 * 小程序签名密钥下发（RSA 私钥加密，客户端公钥解密）
 */
@Service
@RefreshScope
public class MinaSignKeyService {

    private static final String RSA_ALGORITHM = "RSA/ECB/PKCS1Padding";

    @Resource
    private RequestSignProperties requestSignProperties;

    /**
     * 构建密钥下发响应
     */
    public MinaSignSecretKeyVo buildSecretKeyResponse() {
        String secretKey = requestSignProperties.getMinaSecretKey();
        if (StringUtils.isBlank(secretKey)) {
            throw new ValidateException("小程序签名密钥未配置");
        }
        String privateKey = requestSignProperties.getMinaRsaPrivateKey();
        if (StringUtils.isBlank(privateKey)) {
            throw new ValidateException("小程序签名 RSA 私钥未配置");
        }

        MinaSignSecretKeyVo vo = new MinaSignSecretKeyVo();
        vo.setEncryptedSecret(encryptByPrivateKey(secretKey, privateKey));
        long expireSeconds = requestSignProperties.getMinaKeyExpireSeconds();
        if (expireSeconds <= 0) {
            expireSeconds = 86400L;
        }
        vo.setExpireAt(System.currentTimeMillis() + expireSeconds * 1000L);
        vo.setKeyVersion(requestSignProperties.getKeyVersion());
        return vo;
    }

    /**
     * RSA 私钥加密（PKCS1），小程序用公钥解密
     */
    public String encryptByPrivateKey(String plainText, String privateKeyPem) {
        try {
            PrivateKey privateKey = loadPrivateKey(privateKeyPem);
            Cipher cipher = Cipher.getInstance(RSA_ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, privateKey);
            byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            return Base64.encode(encrypted);
        } catch (Exception e) {
            throw new ValidateException("小程序签名密钥加密失败");
        }
    }

    private PrivateKey loadPrivateKey(String base64) throws Exception {
        byte[] keyBytes = java.util.Base64.getDecoder().decode(base64);
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
        return KeyFactory.getInstance("RSA").generatePrivate(spec);
    }

}
