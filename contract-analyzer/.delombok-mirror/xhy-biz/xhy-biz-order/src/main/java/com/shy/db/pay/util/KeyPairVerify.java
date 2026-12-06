package com.shy.db.pay.util;

import java.nio.charset.Charset;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * 富友支付公私钥配对验证
 * 用法：修改 PRIVATE_KEY_B64 和 PUBLIC_KEY_B64 后，javac KeyPairVerify.java && java KeyPairVerify
 */
public class KeyPairVerify {

    // ========== 把 Nacos 里 pay.fuYou.private 的值贴到这里（纯Base64，一行）==========
    private static final String PRIVATE_KEY_B64 = "";

    // ========== 把富友平台给的公钥贴到这里（纯Base64，删掉PEM头尾）==========
//    private static final String PUBLIC_KEY_B64 = "";
    private static final String PUBLIC_KEY_B64 = "";

    private static final String ALGORITHM = "MD5withRSA";
    private static final Charset GBK = Charset.forName("GBK");

    public static void main(String[] args) throws Exception {
        System.out.println("========== 富友公私钥配对验证 ==========\n");

        // 1. 加载私钥
        PrivateKey privateKey;
        try {
            byte[] keyBytes = Base64.getDecoder().decode(PRIVATE_KEY_B64.trim());
            PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            privateKey = keyFactory.generatePrivate(spec);
            System.out.println("✅ 私钥加载成功");
        } catch (Exception e) {
            System.out.println("❌ 私钥加载失败：" + e.getMessage());
            return;
        }

        // 2. 加载公钥
        PublicKey publicKey;
        try {
            byte[] keyBytes = Base64.getDecoder().decode(PUBLIC_KEY_B64.trim());
            X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            publicKey = keyFactory.generatePublic(spec);
            System.out.println("✅ 公钥加载成功\n");
        } catch (Exception e) {
            System.out.println("❌ 公钥加载失败：" + e.getMessage());
            return;
        }

        // 3. 用私钥签名
        String data = "test";
        Signature signer = Signature.getInstance(ALGORITHM);
        signer.initSign(privateKey);
        signer.update(data.getBytes(GBK));
        byte[] signBytes = signer.sign();
        String signBase64 = Base64.getEncoder().encodeToString(signBytes);
        System.out.println("待签数据   : " + data);
        System.out.println("签名值     : " + signBase64 + "\n");

        // 4. 用公钥验签
        Signature verifier = Signature.getInstance(ALGORITHM);
        verifier.initVerify(publicKey);
        verifier.update(data.getBytes(GBK));
        boolean valid = verifier.verify(signBytes);

        // 5. 结果
        if (valid) {
            System.out.println("========== ✅ 公私钥配对！ ==========");
            System.out.println("问题不在密钥，请检查：URL、ins_cd、mchnt_cd、sub_appid 等配置");
        } else {
            System.out.println("========== ❌ 公私钥不匹配！ ==========");
            System.out.println("私钥和公钥不是一对，请确认：");
            System.out.println("  1. Nacos中pay.fuYou.private是否对应这个公钥");
            System.out.println("  2. 富友商户平台上传的公钥是否和Nacos私钥是同一对");
        }
    }
}
