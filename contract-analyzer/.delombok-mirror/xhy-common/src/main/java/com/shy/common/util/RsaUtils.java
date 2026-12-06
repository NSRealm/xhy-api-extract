/**
 * 汇付天下有限公司
 * Copyright (c) 2006-2021 ChinaPnR,Inc.All Rights Reserved.
 */
package com.shy.common.util;

import javax.crypto.Cipher;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

public class RsaUtils {
	private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(RsaUtils.class);
	/**
	 * RSA算法
	 */
	private static final String RSA_ALGORITHM = "RSA";
	/**
	 * RSA2签名算法
	 */
	private static final String RSA_SIGNATURE_ALGORITHM = "SHA256WithRSA";
	/**
	 * MD5WithRSA签名算法
	 */
	public static final String MD5_WITH_RSA = "MD5withRSA";

	/**
	 * RSA公钥验签
	 *
	 * @param data            待签名字符串
	 * @param publicKeyBase64 公钥（Base64编码）
	 * @return 验签结果
	 * @throws Exception
	 */
	public static boolean verify(String data, String publicKeyBase64, String sign, Charset charset) {
		return verify(data, publicKeyBase64, sign, charset, RSA_SIGNATURE_ALGORITHM);
	}

	/**
	 * RSA公钥验签
	 *
	 * @param data            待签名字符串
	 * @param publicKeyBase64 公钥（Base64编码）
	 * @param sign            签名（Base64编码）
	 * @param charset         字符集
	 * @param algorithm       签名算法（如 SHA256WithRSA、MD5withRSA）
	 * @return 验签结果
	 */
	public static boolean verify(String data, String publicKeyBase64, String sign, Charset charset, String algorithm) {
		// Base64 --> Key
		try {
			byte[] bytes = Base64.getDecoder().decode(publicKeyBase64);
			X509EncodedKeySpec keySpec = new X509EncodedKeySpec(bytes);
			KeyFactory keyFactory;
			keyFactory = KeyFactory.getInstance(RSA_ALGORITHM);
			PublicKey publicKey = keyFactory.generatePublic(keySpec);
			// verify
			Signature signature = Signature.getInstance(algorithm);
			signature.initVerify(publicKey);
			signature.update(data.getBytes(charset));
			return signature.verify(Base64.getDecoder().decode(sign));
		} catch (Exception e) {
			return false;
		}
	}

	/**
	 * RSA私钥签名：签名方式SHA256WithRSA
	 *
	 * @param data             待签名字符串
	 * @param privateKeyBase64 私钥（Base64编码）
	 * @return 签名byte[]
	 * @throws Exception
	 */
	public static String sign(String data, String privateKeyBase64, Charset charset) {
		return sign(data, privateKeyBase64, charset, RSA_SIGNATURE_ALGORITHM);
	}

	/**
	 * RSA私钥签名
	 *
	 * @param data             待签名字符串
	 * @param privateKeyBase64 私钥（Base64编码）
	 * @param charset          字符集
	 * @param algorithm        签名算法（如 SHA256WithRSA、MD5withRSA）
	 * @return 签名Base64字符串
	 */
	public static String sign(String data, String privateKeyBase64, Charset charset, String algorithm) {
		// Base64 --> Key
		try {
			byte[] bytes = Base64.getDecoder().decode(privateKeyBase64);
			PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(bytes);
			KeyFactory keyFactory;
			keyFactory = KeyFactory.getInstance(RSA_ALGORITHM);
			PrivateKey privateKey = keyFactory.generatePrivate(keySpec);
			// Sign
			Signature signature = Signature.getInstance(algorithm);
			signature.initSign(privateKey);
			signature.update(data.getBytes(charset));
			return Base64.getEncoder().encodeToString(signature.sign());
		} catch (Exception e) {
			log.error("rsa生成签名失败", e);
			return null;
		}
	}

	/**
	 * RSA公钥加密
	 * @param content   待加密字符串
	 * @param publicKey 公钥(调用方公钥)
	 * @return 密文
	 */
	public static String encrypt(String content, String publicKey, Charset charset) throws Exception {
		String outStr;
		byte[] decoded = Base64.getDecoder().decode(publicKey);
		RSAPublicKey pubKey = (RSAPublicKey) KeyFactory.getInstance(RSA_ALGORITHM).generatePublic(new X509EncodedKeySpec(decoded));
		Cipher cipher = Cipher.getInstance(RSA_ALGORITHM);
		cipher.init(Cipher.ENCRYPT_MODE, pubKey);
		outStr = Base64.getEncoder().encodeToString(cipher.doFinal(content.getBytes(charset)));
		return outStr;
	}
}
